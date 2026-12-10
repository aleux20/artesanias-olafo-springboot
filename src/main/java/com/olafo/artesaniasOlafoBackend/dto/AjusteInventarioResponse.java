package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.AjusteInventario;
import com.olafo.artesaniasOlafoBackend.enums.TipoItem;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de salida de un ajuste de inventario. diferencia = cantidadNueva -
 * cantidadAnterior.
 */
public record AjusteInventarioResponse(
        Integer idAjuste,
        TipoItem tipoItem,
        Integer idItem,
        String nombreItem,
        BigDecimal cantidadAnterior,
        BigDecimal cantidadNueva,
        BigDecimal diferencia,
        String motivo,
        LocalDate fecha,
        String responsable,
        Integer idUsuario) {

    public static AjusteInventarioResponse desde(AjusteInventario a) {
        boolean esMateria = a.getTipoItem() == TipoItem.MATERIA_PRIMA;
        return new AjusteInventarioResponse(
                a.getIdAjuste(),
                a.getTipoItem(),
                esMateria ? a.getMateriaPrima().getIdMaterial() : a.getProducto().getIdProducto(),
                esMateria ? a.getMateriaPrima().getNombre() : a.getProducto().getNombre(),
                a.getCantidadAnterior(),
                a.getCantidadNueva(),
                a.getCantidadNueva().subtract(a.getCantidadAnterior()),
                a.getMotivo(),
                a.getFecha(),
                a.getResponsable(),
                a.getUsuario().getIdUsuario());
    }
}
