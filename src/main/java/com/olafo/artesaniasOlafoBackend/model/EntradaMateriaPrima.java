package com.olafo.artesaniasOlafoBackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entrada de materia prima al almacén (RF-01).
 * Corresponde a la tabla entrada_materia_prima y a la clase EntradaMateriaPrima
 * del
 * diagrama de clases; hereda de MovimientoInventario (cantidad, fecha,
 * observaciones, usuario)
 * y comparte con ella la llave primaria id_movimiento.
 */
@Entity
@Table(name = "entrada_materia_prima")
@DiscriminatorValue("ENTRADA_MP")
@PrimaryKeyJoinColumn(name = "id_movimiento")
@Getter
@Setter
@NoArgsConstructor
public class EntradaMateriaPrima extends MovimientoInventario {
    @NotNull(message = "La materia prima es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_materia_prima", nullable = false)
    private MateriaPrima materiaPrima;

    @NotNull(message = "El proveedor es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_proveedor", nullable = false)
    private Proveedor proveedor;

    @NotBlank(message = "El responsable es obligatorio")
    @Size(max = 100, message = "El responsable no puede superar los 100 caracteres")
    @Column(name = "responsable", nullable = false, length = 100)
    private String responsable;
}
