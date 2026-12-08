package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Consulta de usuarios (por ahora solo para validar quién registra un
 * movimiento).
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
}
