package com.mercadolibre.restock_reservation.modulo_reservas.controller;

import com.mercadolibre.restock_reservation.modulo_reservas.service.ReservaService;
import com.mercadolibre.restock_reservation.shared.dto.ListaEsperaRequestDTO;
import com.mercadolibre.restock_reservation.shared.dto.ReponerStockRequestDTO;
import com.mercadolibre.restock_reservation.shared.model.ListaEspera;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {

    private final ReservaService reservaService;

    public ProductoController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping("/{id}/lista-espera")
    public ResponseEntity<List<ListaEspera>> consultarListaEspera(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.consultarListaEspera(id));
    }

    @PostMapping("/{id}/reponer")
    public ResponseEntity<?> reponerStock(@PathVariable Long id, @RequestBody ReponerStockRequestDTO request) {
        try {
            reservaService.reponerStock(id, request.getCantidad());
            return ResponseEntity.ok("Stock repuesto y procesado automáticamente.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/lista-espera")
    public ResponseEntity<?> anotarEnListaEspera(@PathVariable Long id, @RequestBody ListaEsperaRequestDTO request) {
        try {
            ListaEspera lista = reservaService.anotarEnListaEspera(id, request);
            return ResponseEntity.ok(lista);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/demanda")
    public ResponseEntity<?> consultarDemanda(@PathVariable Long id) {
        long cantidad = reservaService.consultarDemanda(id);
        return ResponseEntity.ok(Map.of("productoId", id, "compradoresEnEspera", cantidad));
    }
}