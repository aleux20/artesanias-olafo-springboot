package com.olafo.artesaniasOlafoBackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.Immutable;

/**
 * Vista mínima y de solo lectura de la tabla usuario.
 * Por ahora solo sirve para validar y referenciar al usuario que registra un
 * movimiento
 * de inventario (llave foránea fk_mov_usuario). El módulo completo de usuarios
 * (autenticación, roles y contraseñas) se desarrollará aparte y ampliará esta
 * entidad.
 */
@Entity
@Immutable
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {
    @Id
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "username", nullable = false, length = 50)
    private String username;

    @Column(name = "activo", nullable = false)
    private Boolean activo;
}
