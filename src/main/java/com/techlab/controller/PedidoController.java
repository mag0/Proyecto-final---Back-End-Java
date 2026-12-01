
package com.techlab.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.techlab.model.Pedido;
import com.techlab.service.PedidoService;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public ResponseEntity<List<Pedido>> obtenerPedidos() {
        return ResponseEntity.ok(pedidoService.obtenerPedidos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> obtenerPedidoPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerPedidoPorId(id));
    }

    @GetMapping("/cliente/{cliente}")
    public ResponseEntity<List<Pedido>> obtenerPedidosPorCliente(
            @PathVariable String cliente) {
        return ResponseEntity.ok(
                pedidoService.obtenerPedidosPorCliente(cliente));
    }

    @PostMapping
    public ResponseEntity<Pedido> crearPedido(
            @RequestBody CrearPedidoRequest request) {

        Pedido nuevoPedido = pedidoService.crearPedido(
                request.getUsuarioId());

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPedido);
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<Pedido> actualizarEstado(
            @PathVariable Long id,
            @RequestBody String nuevoEstado) {

        nuevoEstado = nuevoEstado.replace("\"", "").trim();

        return ResponseEntity.ok(
                pedidoService.actualizarEstado(id, nuevoEstado));
    }

    public static class CrearPedidoRequest {

        private Long usuarioId;

        public Long getUsuarioId() {
            return usuarioId;
        }

        public void setUsuarioId(Long usuarioId) {
            this.usuarioId = usuarioId;
        }
    }
}
