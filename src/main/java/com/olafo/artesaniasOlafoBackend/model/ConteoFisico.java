package com.olafo.artesaniasOlafoBackend.model;

import com.olafo.artesaniasOlafoBackend.enums.EstadoConteo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Conteo físico de inventario (RF-12).
 * Corresponde a la tabla conteo_fisico.
 */
@Entity
@Table(name = "conteo_fisico")
@Getter
@Setter
@NoArgsConstructor
public class ConteoFisico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conteo")
    private Integer idConteo;

    @NotNull(message = "La fecha del conteo es obligatoria")
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @NotNull(message = "El estado del conteo es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoConteo estado = EstadoConteo.PENDIENTE;

    @Valid
    @OneToMany(mappedBy = "conteo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("idDetalle ASC")
    private List<ConteoFisicoDetalle> detalles = new ArrayList<>();

    /**
     * Agrega un detalle al conteo físico y establece la relación bidireccional.
     */
    public void agregarDetalle(ConteoFisicoDetalle detalle) {
        if (detalle == null) {
            throw new IllegalArgumentException("El detalle del conteo no puede ser nulo");
        }

        detalle.setConteo(this);
        detalles.add(detalle);
    }
}
