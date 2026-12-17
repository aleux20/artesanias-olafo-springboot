package com.olafo.artesaniasOlafoBackend.model;

import java.math.BigDecimal;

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
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Línea de un conteo físico (RF-13): cantidad registrada en el sistema
 * y cantidad realmente contada de un ítem.
 *
 * Corresponde a la tabla conteo_fisico_detalle.
 * Exactamente una de las referencias al ítem debe ser diferente de nula.
 */
@Entity
@Table(name = "conteo_fisico_detalle")
@Getter
@Setter
@NoArgsConstructor
public class ConteoFisicoDetalle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Integer idDetalle;

    @NotNull(message = "El conteo físico es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_conteo", nullable = false)
    private ConteoFisico conteo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_materia_prima")
    private MateriaPrima materiaPrima;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto")
    private ProductoTerminado producto;

    @NotNull(message = "La cantidad registrada en el sistema es obligatoria")
    @DecimalMin(value = "0.00", message = "La cantidad del sistema no puede ser negativa")
    @Digits(integer = 8, fraction = 2, message = "La cantidad del sistema debe tener máximo 8 enteros y 2 decimales")
    @Column(name = "cantidad_sistema", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidadSistema;

    @NotNull(message = "La cantidad contada es obligatoria")
    @DecimalMin(value = "0.00", message = "La cantidad contada no puede ser negativa")
    @Digits(integer = 8, fraction = 2, message = "La cantidad contada debe tener máximo 8 enteros y 2 decimales")
    @Column(name = "cantidad_contada", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidadContada;

    /**
     * Verifica que se haya seleccionado exactamente un tipo de ítem.
     */
    @AssertTrue(message = "Debe especificar una materia prima o un producto terminado, pero no ambos")
    public boolean isReferenciaItemValida() {
        return (materiaPrima != null) != (producto != null);
    }

    /**
     * Obtiene el tipo de ítem asociado al detalle.
     */
    public TipoItem getTipoItem() {
        if (materiaPrima != null) {
            return TipoItem.MATERIA_PRIMA;
        }

        if (producto != null) {
            return TipoItem.PRODUCTO;
        }

        return null;
    }

    /**
     * Obtiene el identificador del ítem asociado.
     */
    public Integer getIdItem() {
        if (materiaPrima != null) {
            return materiaPrima.getIdMaterial();
        }

        return producto != null ? producto.getIdProducto() : null;
    }

    /**
     * Obtiene el nombre del ítem asociado.
     */
    public String getNombreItem() {
        if (materiaPrima != null) {
            return materiaPrima.getNombre();
        }

        return producto != null ? producto.getNombre() : null;
    }
}
