package com.olafo.artesaniasOlafoBackend.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Asignación de un permiso a un rol (RF-20).
 *
 * Corresponde a la tabla rol_permiso.
 * Almacena la relación entre Rol y Permiso,
 * junto con la fecha en que se realizó la asignación.
 */
@Entity
@Table(name = "rol_permiso")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class RolPermiso {

    @EmbeddedId
    private RolPermisoId id;

    @NotNull(message = "El rol es obligatorio")
    @MapsId("idRol")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @NotNull(message = "El permiso es obligatorio")
    @MapsId("idPermiso")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_permiso", nullable = false)
    private Permiso permiso;

    @Column(name = "fecha_asignacion", nullable = false, updatable = false)
    private LocalDateTime fechaAsignacion;

    /**
     * Constructor para crear una asignación entre un rol y un permiso.
     */
    public RolPermiso(Rol rol, Permiso permiso) {
        if (rol == null || permiso == null) {
            throw new IllegalArgumentException("El rol y el permiso son obligatorios");
        }

        this.rol = rol;
        this.permiso = permiso;

        this.id = new RolPermisoId(
                rol.getIdRol(),
                permiso.getIdPermiso());

        this.fechaAsignacion = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof RolPermiso otro)) {
            return false;
        }

        return id != null && id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
