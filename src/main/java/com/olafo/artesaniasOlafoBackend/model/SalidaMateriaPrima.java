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
 * Salida de materia prima del almacén (RF-02).
 * Corresponde a la tabla salida_materia_prima y a la clase SalidaMateriaPrima
 * del
 * diagrama de clases; hereda de MovimientoInventario (cantidad, fecha,
 * observaciones, usuario)
 * y comparte con ella la llave primaria id_movimiento.
 */
@Entity
@Table(name = "salida_materia_prima")
@DiscriminatorValue("SALIDA_MP")
@PrimaryKeyJoinColumn(name = "id_movimiento")
@Getter
@Setter
@NoArgsConstructor
public class SalidaMateriaPrima extends MovimientoInventario {
    @NotNull(message = "La materia prima es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_materia_prima", nullable = false)
    private MateriaPrima materiaPrima;

    @NotBlank(message = "El motivo de la salida es obligatorio")
    @Size(max = 150, message = "El motivo no puede superar los 150 caracteres")
    @Column(name = "motivo", nullable = false, length = 150)
    private String motivo;

    @NotBlank(message = "El solicitante es obligatorio")
    @Size(max = 100, message = "El solicitante no puede superar los 100 caracteres")
    @Column(name = "solicitante", nullable = false, length = 100)
    private String solicitante;
}
