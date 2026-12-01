
package com.techlab.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.techlab.model.ItemCarrito;
import com.techlab.service.CarritoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    public ResponseEntity<List<ItemCarrito>> obtenerCarrito() {
        return ResponseEntity.ok(carritoService.obtenerCarrito());
    }

    @GetMapping("/total")
    public ResponseEntity<BigDecimal> calcularTotal() {
        return ResponseEntity.ok(carritoService.calcularTotal());
    }

    @PostMapping
    public ResponseEntity<List<ItemCarrito>> agregarProducto(
            @Valid @RequestBody ItemCarrito itemCarrito) {

        List<ItemCarrito> carrito = carritoService.agregarProducto(itemCarrito);

        return ResponseEntity.status(HttpStatus.CREATED).body(carrito);
    }

    @PutMapping("/{itemId}")
    public ResponseEntity<List<ItemCarrito>> actualizarCantidad(
            @PathVariable Long itemId,
            @RequestBody Integer cantidad) {

        List<ItemCarrito> carrito = carritoService.actualizarCantidad(
                itemId, cantidad);

        return ResponseEntity.ok(carrito);
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long itemId) {

        carritoService.eliminarProducto(itemId);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> vaciarCarrito() {

        carritoService.vaciarCarrito();

        return ResponseEntity.noContent().build();
    }
}
