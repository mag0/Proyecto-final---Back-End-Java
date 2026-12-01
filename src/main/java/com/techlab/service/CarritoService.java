
package com.techlab.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.exception.RecursoNoEncontradoException;
import com.techlab.exception.SolicitudInvalidaException;
import com.techlab.model.ItemCarrito;
import com.techlab.model.Producto;
import com.techlab.repository.ItemCarritoRepository;
import com.techlab.repository.ProductoRepository;

@Service
public class CarritoService {

    private final ItemCarritoRepository itemCarritoRepository;
    private final ProductoRepository productoRepository;

    public CarritoService(ItemCarritoRepository itemCarritoRepository,
                          ProductoRepository productoRepository) {
        this.itemCarritoRepository = itemCarritoRepository;
        this.productoRepository = productoRepository;
    }

    public List<ItemCarrito> obtenerCarrito() {
        return itemCarritoRepository.findAll();
    }

    public BigDecimal calcularTotal() {

        List<ItemCarrito> items = obtenerCarrito();

        BigDecimal total = BigDecimal.ZERO;

        for (ItemCarrito item : items) {

            BigDecimal subtotal = item.getProducto().getPrecio()
                    .multiply(BigDecimal.valueOf(item.getCantidad()));

            total = total.add(subtotal);
        }

        return total;
    }

    public List<ItemCarrito> agregarProducto(ItemCarrito itemCarrito) {

        if (itemCarrito.getProducto() == null ||
                itemCarrito.getProducto().getId() == null) {
            throw new SolicitudInvalidaException(
                    "Debe indicar un producto válido");
        }

        Long productoId = itemCarrito.getProducto().getId();

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el producto con ID: " + productoId));

        Integer cantidad = itemCarrito.getCantidad();

        if (cantidad == null || cantidad < 1) {
            throw new SolicitudInvalidaException(
                    "La cantidad debe ser como minimo 1");
        }

        ItemCarrito itemExistente = itemCarritoRepository
                .findByProducto_Id(productoId)
                .orElse(null);

        int cantidadActual = 0;

        if (itemExistente != null) {
            cantidadActual = itemExistente.getCantidad();
        }

        int nuevaCantidad = cantidadActual + cantidad;

        if (nuevaCantidad > producto.getStock()) {
            throw new SolicitudInvalidaException(
                    "No hay stock suficiente para agregar esa cantidad");
        }

        if (itemExistente == null) {

            ItemCarrito nuevoItem = new ItemCarrito(producto, cantidad);

            itemCarritoRepository.save(nuevoItem);

        } else {

            itemExistente.setCantidad(nuevaCantidad);

            itemCarritoRepository.save(itemExistente);
        }

        return obtenerCarrito();
    }

    public List<ItemCarrito> actualizarCantidad(Long itemId, Integer cantidad) {

        ItemCarrito item = itemCarritoRepository.findById(itemId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el artículo del carrito con ID: " + itemId));

        if (cantidad == null || cantidad < 1) {
            throw new SolicitudInvalidaException(
                    "La cantidad debe ser como minimo 1");
        }

        Producto producto = item.getProducto();

        if (cantidad > producto.getStock()) {
            throw new SolicitudInvalidaException(
                    "No hay stock suficiente para esa cantidad");
        }

        item.setCantidad(cantidad);

        itemCarritoRepository.save(item);

        return obtenerCarrito();
    }

    public void eliminarProducto(Long itemId) {

        ItemCarrito item = itemCarritoRepository.findById(itemId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el artículo del carrito con ID: " + itemId));

        itemCarritoRepository.delete(item);
    }

    public void vaciarCarrito() {
        itemCarritoRepository.deleteAll();
    }
}
