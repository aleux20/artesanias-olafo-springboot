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
 * Salida de un producto terminado por concepto de venta (RF-07).
 * Corresponde a la tabla salida_producto y a la clase SalidaProducto del
 * diagrama de
 * clases; hereda de MovimientoInventario (cantidad, fecha, observaciones,
 * usuario).
 */
@Entity
@Table(name = "salida_producto")
@DiscriminatorValue("SALIDA_PT")
@PrimaryKeyJoinColumn(name = "id_movimiento")
@Getter
@Setter
@NoArgsConstructor
public class SalidaProducto extends MovimientoInventario {
    @NotNull(message = "El producto terminado es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private ProductoTerminado producto;

    @NotBlank(message = "El vendedor responsable es obligatorio")
    @Size(max = 100, message = "El nombre del vendedor no puede superar los 100 caracteres")
    @Column(name = "vendedor_responsable", nullable = false, length = 100)
    private String vendedorResponsable;
}
