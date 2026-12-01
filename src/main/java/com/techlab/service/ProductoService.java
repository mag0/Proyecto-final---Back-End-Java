
package com.techlab.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.exception.RecursoNoEncontradoException;
import com.techlab.model.Categoria;
import com.techlab.model.Producto;
import com.techlab.repository.CategoriaRepository;
import com.techlab.repository.ProductoRepository;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public Producto buscarProductoPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el producto con ID: " + id));
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    public Producto crearProducto(Producto producto) {
        Categoria categoria = categoriaRepository.findById(
                producto.getCategoria().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la categoría indicada"));

        producto.setCategoria(categoria);

        return productoRepository.save(producto);
    }

    public Producto actualizarProducto(Long id, Producto datosProducto) {
        Producto productoExistente = buscarProductoPorId(id);

        Categoria categoria = categoriaRepository.findById(
                datosProducto.getCategoria().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la categoría indicada"));

        productoExistente.setNombre(datosProducto.getNombre());
        productoExistente.setDescripcion(datosProducto.getDescripcion());
        productoExistente.setPrecio(datosProducto.getPrecio());
        productoExistente.setCategoria(categoria);
        productoExistente.setImagenUrl(datosProducto.getImagenUrl());
        productoExistente.setStock(datosProducto.getStock());

        return productoRepository.save(productoExistente);
    }

    public void eliminarProducto(Long id) {
        Producto producto = buscarProductoPorId(id);
        productoRepository.delete(producto);
    }

    public List<Producto> obtenerStockBajo(int minimo) {
        return productoRepository.findByStockLessThanEqual(minimo);
    }
}
