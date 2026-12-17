package com.olafo.artesaniasOlafoBackend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad que representa una materia prima del catálogo de materiales.
 * Corresponde a la tabla materia_prima del modelo relacional y a la clase
 * MateriaPrima del diagrama de clases.
 */
@Entity
@Table(name = "materia_prima")
@Getter
@Setter
@NoArgsConstructor
public class MateriaPrima {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_materia_prima")
    private Integer idMaterial;

    @NotBlank(message = "El nombre de la materia prima es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Size(max = 65535, message = "La descripción supera la longitud permitida")
    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @NotBlank(message = "La unidad de medida es obligatoria")
    @Size(max = 20, message = "La unidad de medida no puede superar los 20 caracteres")
    @Column(name = "unidad_medida", nullable = false, length = 20)
    private String unidadMedida;

    @NotNull(message = "El stock actual es obligatorio")
    @DecimalMin(value = "0.00", message = "El stock actual no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El stock actual debe tener máximo 8 enteros y 2 decimales")
    @Column(name = "stock_actual", nullable = false, precision = 10, scale = 2)
    private BigDecimal stockActual = BigDecimal.ZERO;

    @NotNull(message = "El stock mínimo es obligatorio")
    @DecimalMin(value = "0.00", message = "El stock mínimo no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El stock mínimo debe tener máximo 8 enteros y 2 decimales")
    @Column(name = "stock_minimo", nullable = false, precision = 10, scale = 2)
    private BigDecimal stockMinimo = BigDecimal.ZERO;

    @NotNull(message = "El precio referencial es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio referencial no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El precio referencial debe tener máximo 8 enteros y 2 decimales")
    @Column(name = "precio_referencial", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioReferencial = BigDecimal.ZERO;

    @NotNull(message = "El estado de la materia prima es obligatorio")
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Asigna la fecha de creación automáticamente al insertar.
     */
    @PrePersist
    void antesDeGuardar() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

    /**
     * Verifica si el stock actual está por debajo o igual al mínimo configurado.
     * Corresponde al requerimiento funcional RF-05.
     */
    public boolean stockBajoMinimo() {
        return stockActual != null
                && stockMinimo != null
                && stockActual.compareTo(stockMinimo) <= 0;
    }
}
