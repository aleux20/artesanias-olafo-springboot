package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.HistoricoMovimientoResponse;
import com.olafo.artesaniasOlafoBackend.enums.TipoMovimiento;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.AjusteInventarioRepository;
import com.olafo.artesaniasOlafoBackend.repository.EntradaMateriaPrimaRepository;
import com.olafo.artesaniasOlafoBackend.repository.IngresoProductoRepository;
import com.olafo.artesaniasOlafoBackend.repository.SalidaMateriaPrimaRepository;
import com.olafo.artesaniasOlafoBackend.repository.SalidaProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implementación del histórico: consulta cada tipo de movimiento con sus
 * repositorios y
 * une los resultados en una sola lista ordenada por fecha descendente.
 */
@Service
@Transactional(readOnly = true)
public class HistoricoMovimientosServiceImpl implements HistoricoMovimientosService {

    private final EntradaMateriaPrimaRepository entradas;
    private final SalidaMateriaPrimaRepository salidasMp;
    private final IngresoProductoRepository ingresos;
    private final SalidaProductoRepository salidasPt;
    private final AjusteInventarioRepository ajustes;

    public HistoricoMovimientosServiceImpl(EntradaMateriaPrimaRepository entradas,
            SalidaMateriaPrimaRepository salidasMp,
            IngresoProductoRepository ingresos,
            SalidaProductoRepository salidasPt,
            AjusteInventarioRepository ajustes) {
        this.entradas = entradas;
        this.salidasMp = salidasMp;
        this.ingresos = ingresos;
        this.salidasPt = salidasPt;
        this.ajustes = ajustes;
    }

    @Override
    public List<HistoricoMovimientoResponse> listar(TipoMovimiento tipo, Integer idMaterial,
            Integer idProducto, LocalDate desde, LocalDate hasta) {
        if (idMaterial != null && idProducto != null) {
            throw new ReglaNegocioException("Filtre por materia prima o por producto, no por ambos");
        }
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }

        // Un filtro de material excluye los movimientos de producto, y viceversa
        boolean incluirMp = idProducto == null;
        boolean incluirPt = idMaterial == null;

        List<HistoricoMovimientoResponse> todos = new ArrayList<>();
        if (incluirMp && (tipo == null || tipo == TipoMovimiento.ENTRADA_MP)) {
            entradas.buscar(idMaterial, null, desde, hasta)
                    .forEach(e -> todos.add(HistoricoMovimientoResponse.desde(e)));
        }
        if (incluirMp && (tipo == null || tipo == TipoMovimiento.SALIDA_MP)) {
            salidasMp.buscar(idMaterial, desde, hasta)
                    .forEach(s -> todos.add(HistoricoMovimientoResponse.desde(s)));
        }
        if (incluirPt && (tipo == null || tipo == TipoMovimiento.INGRESO_PT)) {
            ingresos.buscar(idProducto, desde, hasta)
                    .forEach(i -> todos.add(HistoricoMovimientoResponse.desde(i)));
        }
        if (incluirPt && (tipo == null || tipo == TipoMovimiento.SALIDA_PT)) {
            salidasPt.buscar(idProducto, desde, hasta)
                    .forEach(s -> todos.add(HistoricoMovimientoResponse.desde(s)));
        }
        if (tipo == null || tipo == TipoMovimiento.AJUSTE) {
            ajustes.buscar(idMaterial, idProducto, desde, hasta)
                    .forEach(a -> todos.add(HistoricoMovimientoResponse.desde(a)));
        }

        todos.sort(Comparator.comparing(HistoricoMovimientoResponse::fecha).reversed()
                .thenComparing(HistoricoMovimientoResponse::id, Comparator.reverseOrder()));
        return todos;
    }
}
