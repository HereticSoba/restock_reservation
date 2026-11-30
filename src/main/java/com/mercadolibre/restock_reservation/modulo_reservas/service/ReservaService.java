package com.mercadolibre.restock_reservation.modulo_reservas.service;

import com.mercadolibre.restock_reservation.shared.dto.ListaEsperaRequestDTO;
import com.mercadolibre.restock_reservation.shared.model.ListaEspera;
import com.mercadolibre.restock_reservation.shared.model.Producto;
import com.mercadolibre.restock_reservation.shared.model.Reserva;
import com.mercadolibre.restock_reservation.shared.repository.ListaEsperaRepository;
import com.mercadolibre.restock_reservation.shared.repository.ProductoRepository;
import com.mercadolibre.restock_reservation.shared.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservaService {

    private final ProductoRepository productoRepository;
    private final ListaEsperaRepository listaEsperaRepository;
    private final ReservaRepository reservaRepository;
    private final EventPublisher eventPublisher;

    public ReservaService(ProductoRepository productoRepository,
                          ListaEsperaRepository listaEsperaRepository,
                          ReservaRepository reservaRepository,
                          EventPublisher eventPublisher) {
        this.productoRepository = productoRepository;
        this.listaEsperaRepository = listaEsperaRepository;
        this.reservaRepository = reservaRepository;
        this.eventPublisher = eventPublisher;
    }

    // 1. Anotar comprador en la lista de espera
    public ListaEspera anotarEnListaEspera(Long productoId, ListaEsperaRequestDTO request) {
        ListaEspera lista = new ListaEspera();
        lista.setProductoId(productoId);
        lista.setCompradorId(request.getCompradorId());
        lista.setCantidadSolicitada(request.getCantidad());
        lista.setCantidadPendiente(request.getCantidad());
        lista.setEstado("ESPERANDO");
        return listaEsperaRepository.save(lista);
    }

    @Transactional
    public void reponerStock(Long productoId, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        if (productoRepository.incrementarStock(productoId, cantidad) == 0) {
            throw new RuntimeException("Producto no encontrado");
        }

        eventPublisher.publicarEvento("stock.repuesto", "Producto ID: " + productoId + " - Cantidad: " + cantidad);
        procesarListaEspera(productoId);
    }

    @Transactional
    public void expirarReserva(Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId).orElseThrow();
        if (!"PENDIENTE_PAGO".equals(reserva.getEstado())) return; // ya fue pagada o expirada

        reserva.setEstado("EXPIRADA");
        reservaRepository.save(reserva);

        productoRepository.liberarStock(reserva.getProductoId(), reserva.getCantidad());
        eventPublisher.publicarEvento("reserva.expirada", "Reserva ID: " + reservaId);

        procesarListaEspera(reserva.getProductoId());
    }

    // 3. Procesar la lista FIFO (El que pidió primero, se lleva lo que pueda)
    private void procesarListaEspera(Long productoId) {
        List<ListaEspera> lista = listaEsperaRepository.findByProductoIdAndEstadoOrderByFechaSolicitud(productoId, "ESPERANDO");

        for (ListaEspera comprador : lista) {
            Producto producto = productoRepository.findById(productoId).orElseThrow();

            if (producto.getStockDisponible() <= 0) break;

            int cantidadAAsignar = Math.min(producto.getStockDisponible(), comprador.getCantidadPendiente());

            if (cantidadAAsignar <= 0) continue;

            int filasAfectadas = productoRepository.descontarStock(productoId, cantidadAAsignar);
            if (filasAfectadas == 0) break;

            Reserva reserva = new Reserva();
            reserva.setProductoId(productoId);
            reserva.setCompradorId(comprador.getCompradorId());
            reserva.setCantidad(cantidadAAsignar);
            reserva.setMonto(producto.getPrecio().multiply(BigDecimal.valueOf(cantidadAAsignar)));
            reserva.setEstado("PENDIENTE_PAGO");
            reserva.setFechaVencimiento(LocalDateTime.now().plusMinutes(producto.getTiempoReservaMinutos()));
            reservaRepository.save(reserva);

            comprador.setCantidadPendiente(comprador.getCantidadPendiente() - cantidadAAsignar);
            if (comprador.getCantidadPendiente() == 0) {
                comprador.setEstado("RESERVADO");
            }
            listaEsperaRepository.save(comprador);

            eventPublisher.publicarEvento("reserva.creada", "Reserva ID: " + reserva.getId());
        }
    }

    // 4. Consultas
    public Optional<Reserva> consultarReserva(Long id) {
        return reservaRepository.findById(id);
    }

    public List<ListaEspera> consultarListaEspera(Long productoId) {
        return listaEsperaRepository.findByProductoIdOrderByFechaSolicitud(productoId);
    }

    public long consultarDemanda(Long productoId) {
        return listaEsperaRepository.countByProductoIdAndEstado(productoId, "ESPERANDO");
    }

    // 5. Reserva directa (si alguien compra sin lista de espera)
    @Transactional
    public Reserva crearReservaDirecta(Long productoId, Integer cantidad) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        int filasAfectadas = productoRepository.descontarStock(productoId, cantidad);
        if (filasAfectadas == 0) {
            throw new RuntimeException("Stock insuficiente");
        }

        Reserva reserva = new Reserva();
        reserva.setProductoId(productoId);
        reserva.setCompradorId(1L);
        reserva.setCantidad(cantidad);
        reserva.setMonto(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        reserva.setEstado("PENDIENTE_PAGO");
        reserva.setFechaVencimiento(LocalDateTime.now().plusMinutes(producto.getTiempoReservaMinutos()));

        Reserva guardada = reservaRepository.save(reserva);
        eventPublisher.publicarEvento("reserva.creada", "Reserva Directa ID: " + guardada.getId());
        return guardada;
    }
}