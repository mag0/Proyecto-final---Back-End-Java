
package com.techlab.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techlab.exception.RecursoNoEncontradoException;
import com.techlab.exception.SolicitudInvalidaException;
import com.techlab.model.ItemCarrito;
import com.techlab.model.ItemPedido;
import com.techlab.model.Pedido;
import com.techlab.model.Producto;
import com.techlab.model.Usuario;
import com.techlab.repository.ItemCarritoRepository;
import com.techlab.repository.PedidoRepository;
import com.techlab.repository.ProductoRepository;
import com.techlab.repository.UsuarioRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ItemCarritoRepository itemCarritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ItemCarritoRepository itemCarritoRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.itemCarritoRepository = itemCarritoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Pedido> obtenerPedidos() {
        return pedidoRepository.findAll();
    }

    public Pedido obtenerPedidoPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el pedido con ID: " + id));
    }

    public List<Pedido> obtenerPedidosPorCliente(String cliente) {
        return pedidoRepository.findByClienteIgnoreCase(cliente);
    }

    public List<Pedido> obtenerPedidosPorUsuario(Long usuarioId) {

        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el usuario con ID: " + usuarioId));

        return pedidoRepository.findByUsuario_Id(usuarioId);
    }

    @Transactional
    public Pedido crearPedido(Long usuarioId) {

        Usuario usuario = obtenerUsuario(usuarioId);

        List<ItemCarrito> itemsCarrito = obtenerItemsCarrito();

        Pedido pedido = new Pedido(
                usuario.getNombre(),
                LocalDateTime.now(),
                "PENDIENTE",
                BigDecimal.ZERO
        );

        pedido.setUsuario(usuario);

        BigDecimal total = crearItemsPedido(pedido, itemsCarrito);

        pedido.setTotal(total);

        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        vaciarCarrito();

        return pedidoGuardado;
    }

    private Usuario obtenerUsuario(Long usuarioId) {

        if (usuarioId == null) {
            throw new SolicitudInvalidaException(
                    "Debe indicar el ID del usuario");
        }

        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el usuario con ID: " + usuarioId));
    }

    private List<ItemCarrito> obtenerItemsCarrito() {

        List<ItemCarrito> itemsCarrito = itemCarritoRepository.findAll();

        if (itemsCarrito.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "No se puede crear un pedido con el carrito vacío");
        }

        return itemsCarrito;
    }

    private BigDecimal crearItemsPedido(
            Pedido pedido,
            List<ItemCarrito> itemsCarrito) {

        BigDecimal total = BigDecimal.ZERO;

        for (ItemCarrito item : itemsCarrito) {

            Producto producto = obtenerProducto(
                    item.getProducto().getId());

            validarStock(producto, item.getCantidad());

            BigDecimal precioUnitario = producto.getPrecio();

            BigDecimal subtotal = precioUnitario.multiply(
                    BigDecimal.valueOf(item.getCantidad()));

            total = total.add(subtotal);

            ItemPedido itemPedido = new ItemPedido(
                    pedido,
                    producto,
                    item.getCantidad(),
                    precioUnitario
            );

            pedido.getItems().add(itemPedido);
        }

        return total;
    }

    private Producto obtenerProducto(Long productoId) {

        return productoRepository.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el producto con ID: " + productoId));
    }

    private void validarStock(Producto producto, int cantidad) {

        if (cantidad > producto.getStock()) {
            throw new SolicitudInvalidaException(
                    "No hay stock suficiente del producto: "
                            + producto.getNombre());
        }
    }

    private void vaciarCarrito() {
        itemCarritoRepository.deleteAll();
    }

    @Transactional
    public Pedido actualizarEstado(Long id, String nuevoEstado) {

        Pedido pedido = obtenerPedidoPorId(id);

        validarNuevoEstado(nuevoEstado);

        nuevoEstado = nuevoEstado.trim().toUpperCase();

        validarTransicionEstado(pedido.getEstado(), nuevoEstado);

        if (pedido.getEstado().equals("PENDIENTE")
                && nuevoEstado.equals("CONFIRMADO")) {

            confirmarPedido(pedido);

        } else if (pedido.getEstado().equals("CONFIRMADO")
                && nuevoEstado.equals("CANCELADO")) {

            devolverStock(pedido);
        }

        pedido.setEstado(nuevoEstado);

        return pedidoRepository.save(pedido);
    }

    private void validarNuevoEstado(String nuevoEstado) {

        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new SolicitudInvalidaException(
                    "Debe indicar un estado");
        }
    }

    private void validarTransicionEstado(
            String estadoActual,
            String nuevoEstado) {

        if (estadoActual.equals("PENDIENTE")) {

            if (!nuevoEstado.equals("CONFIRMADO")
                    && !nuevoEstado.equals("CANCELADO")) {

                throw new SolicitudInvalidaException(
                        "Un pedido pendiente solo puede confirmarse o cancelarse");
            }

        } else if (estadoActual.equals("CONFIRMADO")) {

            if (!nuevoEstado.equals("ENVIADO")
                    && !nuevoEstado.equals("CANCELADO")) {

                throw new SolicitudInvalidaException(
                        "Un pedido confirmado solo puede enviarse o cancelarse");
            }

        } else if (estadoActual.equals("ENVIADO")) {

            if (!nuevoEstado.equals("ENTREGADO")) {
                throw new SolicitudInvalidaException(
                        "Un pedido enviado solo puede pasar a entregado");
            }

        } else {

            throw new SolicitudInvalidaException(
                    "No se puede modificar un pedido finalizado");
        }
    }

    private void confirmarPedido(Pedido pedido) {

        // Primero verificamos todos los productos
        for (ItemPedido item : pedido.getItems()) {

            validarStock(item.getProducto(), item.getCantidad());
        }

        // Si todos tienen stock, lo descontamos
        for (ItemPedido item : pedido.getItems()) {

            Producto producto = item.getProducto();

            producto.setStock(
                    producto.getStock() - item.getCantidad());

            productoRepository.save(producto);
        }
    }

    private void devolverStock(Pedido pedido) {

        for (ItemPedido item : pedido.getItems()) {

            Producto producto = item.getProducto();

            producto.setStock(
                    producto.getStock() + item.getCantidad());

            productoRepository.save(producto);
        }
    }
}
