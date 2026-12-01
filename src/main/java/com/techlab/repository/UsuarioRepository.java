
package com.techlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.techlab.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmailIgnoreCase(String email);
}
