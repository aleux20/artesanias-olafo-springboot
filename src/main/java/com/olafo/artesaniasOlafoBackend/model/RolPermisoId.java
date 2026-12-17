package com.olafo.artesaniasOlafoBackend.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Llave primaria compuesta de la tabla rol_permiso.
 *
 * Está conformada por los identificadores de rol y permiso:
 * (id_rol, id_permiso).
 */
@Embeddable
@Getter
@NoArgsConstructor
public class RolPermisoId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "id_rol")
    private Integer idRol;

    @Column(name = "id_permiso")
    private Integer idPermiso;

    /**
     * Constructor para inicializar la llave compuesta.
     */
    public RolPermisoId(Integer idRol, Integer idPermiso) {
        this.idRol = idRol;
        this.idPermiso = idPermiso;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof RolPermisoId otro)) {
            return false;
        }

        return Objects.equals(idRol, otro.idRol)
                && Objects.equals(idPermiso, otro.idPermiso);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRol, idPermiso);
    }
}
