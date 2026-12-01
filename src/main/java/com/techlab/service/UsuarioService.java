
package com.techlab.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.exception.RecursoNoEncontradoException;
import com.techlab.exception.SolicitudInvalidaException;
import com.techlab.model.Usuario;
import com.techlab.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> obtenerUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario obtenerUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el usuario con ID: " + id));
    }

    public Usuario crearUsuario(Usuario usuario) {

        if (usuarioRepository.existsByEmailIgnoreCase(usuario.getEmail())) {
            throw new SolicitudInvalidaException(
                    "Ya existe un usuario con ese email");
        }

        return usuarioRepository.save(usuario);
    }

    public Usuario actualizarUsuario(Long id, Usuario datosUsuario) {

        Usuario usuario = obtenerUsuarioPorId(id);

        if (!usuario.getEmail().equalsIgnoreCase(datosUsuario.getEmail())
                && usuarioRepository.existsByEmailIgnoreCase(datosUsuario.getEmail())) {
            throw new SolicitudInvalidaException(
                    "Ya existe un usuario con ese email");
        }

        usuario.setNombre(datosUsuario.getNombre());
        usuario.setEmail(datosUsuario.getEmail());

        return usuarioRepository.save(usuario);
    }

    public void eliminarUsuario(Long id) {
        Usuario usuario = obtenerUsuarioPorId(id);
        usuarioRepository.delete(usuario);
    }
}
