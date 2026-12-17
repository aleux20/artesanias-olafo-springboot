package com.olafo.artesaniasOlafoBackend.model;

import com.olafo.artesaniasOlafoBackend.enums.TipoItem;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Ajuste manual del stock de una materia prima o de un producto (RF-10).
 * Corresponde a la tabla ajuste_inventario. Las columnas id_material,
 * id_producto e id_usuario las agrega el script 03_ajuste_inventario_item.sql,
 * porque la tabla original no indicaba qué ítem se ajustó.
 * Exactamente una de las dos referencias a ítem debe ser no nula.
 */
@Entity
@Table(name = "ajuste_inventario")
@Getter
@Setter
@NoArgsConstructor
public class AjusteInventario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ajuste")
    private Integer idAjuste;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_material")
    private MateriaPrima materiaPrima;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto")
    private ProductoTerminado producto;

    @NotNull(message = "El usuario responsable del ajuste es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @NotNull(message = "La cantidad anterior es obligatoria")
    @DecimalMin(value = "0.00", message = "La cantidad anterior no puede ser negativa")
    @Digits(integer = 8, fraction = 2, message = "La cantidad anterior debe tener máximo 8 enteros y 2 decimales")
    @Column(name = "cantidad_anterior", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidadAnterior;

    @NotNull(message = "La cantidad nueva es obligatoria")
    @DecimalMin(value = "0.00", message = "La cantidad nueva no puede ser negativa")
    @Digits(integer = 8, fraction = 2, message = "La cantidad nueva debe tener máximo 8 enteros y 2 decimales")
    @Column(name = "cantidad_nueva", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidadNueva;

    @NotBlank(message = "El motivo del ajuste es obligatorio")
    @Size(max = 255, message = "El motivo no puede superar los 255 caracteres")
    @Column(name = "motivo", nullable = false, length = 255)
    private String motivo;

    @NotNull(message = "La fecha del ajuste es obligatoria")
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @NotBlank(message = "El responsable del ajuste es obligatorio")
    @Size(max = 100, message = "El responsable no puede superar los 100 caracteres")
    @Column(name = "responsable", nullable = false, length = 100)
    private String responsable;

    /**
     * Verifica que el ajuste esté asociado exactamente a un tipo de ítem:
     * materia prima o producto terminado.
     */
    @AssertTrue(message = "El ajuste debe estar asociado a una materia prima o a un producto, pero no a ambos")
    public boolean isReferenciaItemValida() {
        return (materiaPrima != null) != (producto != null);
    }

    /**
     * Identifica el tipo de ítem asociado al ajuste.
     */
    public TipoItem getTipoItem() {
        if (materiaPrima != null && producto == null) {
            return TipoItem.MATERIA_PRIMA;
        }

        if (producto != null && materiaPrima == null) {
            return TipoItem.PRODUCTO;
        }

        return null;
    }
}
