package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.AjusteInventario;
import com.olafo.artesaniasOlafoBackend.model.EntradaMateriaPrima;
import com.olafo.artesaniasOlafoBackend.model.IngresoProducto;
import com.olafo.artesaniasOlafoBackend.model.SalidaMateriaPrima;
import com.olafo.artesaniasOlafoBackend.model.SalidaProducto;
import com.olafo.artesaniasOlafoBackend.enums.TipoItem;
import com.olafo.artesaniasOlafoBackend.enums.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Fila del histórico de movimientos (RF-11). Unifica entradas, salidas y
 * ajustes.
 * id es el id del movimiento (o del ajuste cuando tipo = AJUSTE); en un ajuste,
 * cantidad es
 * la diferencia aplicada (puede ser negativa) y observaciones trae el motivo.
 */
public record HistoricoMovimientoResponse(
        Integer id,
        TipoMovimiento tipo,
        TipoItem tipoItem,
        Integer idItem,
        String nombreItem,
        BigDecimal cantidad,
        LocalDate fecha,
        String responsable,
        String observaciones) {

    public static HistoricoMovimientoResponse desde(EntradaMateriaPrima e) {
        return new HistoricoMovimientoResponse(e.getIdMovimiento(), TipoMovimiento.ENTRADA_MP,
                TipoItem.MATERIA_PRIMA, e.getMateriaPrima().getIdMaterial(), e.getMateriaPrima().getNombre(),
                e.getCantidad(), e.getFecha(), e.getResponsable(), e.getObservaciones());
    }

    public static HistoricoMovimientoResponse desde(SalidaMateriaPrima s) {
        return new HistoricoMovimientoResponse(s.getIdMovimiento(), TipoMovimiento.SALIDA_MP,
                TipoItem.MATERIA_PRIMA, s.getMateriaPrima().getIdMaterial(), s.getMateriaPrima().getNombre(),
                s.getCantidad(), s.getFecha(), s.getSolicitante(), s.getObservaciones());
    }

    public static HistoricoMovimientoResponse desde(IngresoProducto i) {
        return new HistoricoMovimientoResponse(i.getIdMovimiento(), TipoMovimiento.INGRESO_PT,
                TipoItem.PRODUCTO, i.getProducto().getIdProducto(), i.getProducto().getNombre(),
                i.getCantidad(), i.getFecha(), i.getArtesanoResponsable(), i.getObservaciones());
    }

    public static HistoricoMovimientoResponse desde(SalidaProducto s) {
        return new HistoricoMovimientoResponse(s.getIdMovimiento(), TipoMovimiento.SALIDA_PT,
                TipoItem.PRODUCTO, s.getProducto().getIdProducto(), s.getProducto().getNombre(),
                s.getCantidad(), s.getFecha(), s.getVendedorResponsable(), s.getObservaciones());
    }

    public static HistoricoMovimientoResponse desde(AjusteInventario a) {
        boolean materia = a.getTipoItem() == TipoItem.MATERIA_PRIMA;
        return new HistoricoMovimientoResponse(a.getIdAjuste(), TipoMovimiento.AJUSTE, a.getTipoItem(),
                materia ? a.getMateriaPrima().getIdMaterial() : a.getProducto().getIdProducto(),
                materia ? a.getMateriaPrima().getNombre() : a.getProducto().getNombre(),
                a.getCantidadNueva().subtract(a.getCantidadAnterior()), a.getFecha(),
                a.getResponsable(), a.getMotivo());
    }
}
