package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.MateriaPrimaRequest;
import com.olafo.artesaniasOlafoBackend.dto.MateriaPrimaResponse;
import com.olafo.artesaniasOlafoBackend.model.MateriaPrima;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.repository.MateriaPrimaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación de MateriaPrimaService.
 * La eliminación es lógica (activo = 0) para conservar el historial de
 * movimientos.
 */
@Service
@Transactional
public class MateriaPrimaServiceImpl implements MateriaPrimaService {
    private final MateriaPrimaRepository materiaRepository;

    public MateriaPrimaServiceImpl(MateriaPrimaRepository materiaRepository) {
        this.materiaRepository = materiaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MateriaPrimaResponse> listar(String nombre, boolean soloActivas, boolean bajoMinimo) {
        String filtroNombre = (nombre == null || nombre.isBlank()) ? null : nombre.trim();
        return materiaRepository.buscar(filtroNombre, soloActivas, bajoMinimo).stream()
                .map(MateriaPrimaResponse::desde)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MateriaPrimaResponse obtener(Integer id) {
        return MateriaPrimaResponse.desde(buscarEntidad(id));
    }

    @Override
    public MateriaPrimaResponse crear(MateriaPrimaRequest datos) {
        MateriaPrima materia = new MateriaPrima();
        copiarDatos(materia, datos);
        materia.setActivo(true);
        return MateriaPrimaResponse.desde(materiaRepository.save(materia));
    }

    @Override
    public MateriaPrimaResponse actualizar(Integer id, MateriaPrimaRequest datos) {
        MateriaPrima materia = buscarEntidad(id);
        copiarDatos(materia, datos);
        return MateriaPrimaResponse.desde(materiaRepository.save(materia));
    }

    @Override
    public void inactivar(Integer id) {
        MateriaPrima materia = buscarEntidad(id);
        materia.setActivo(false);
        materiaRepository.save(materia);
    }

    @Override
    public MateriaPrimaResponse reactivar(Integer id) {
        MateriaPrima materia = buscarEntidad(id);
        materia.setActivo(true);
        return MateriaPrimaResponse.desde(materiaRepository.save(materia));
    }

    /**
     * Copia los datos del request a la entidad. Si el stock actual no se envía,
     * se conserva el existente (0 en una materia prima nueva).
     */
    private void copiarDatos(MateriaPrima materia, MateriaPrimaRequest datos) {
        materia.setNombre(datos.nombre().trim());
        materia.setDescripcion(datos.descripcion());
        materia.setUnidadMedida(datos.unidadMedida().trim());
        if (datos.stockActual() != null) {
            materia.setStockActual(datos.stockActual());
        }
        materia.setStockMinimo(datos.stockMinimo());
        materia.setPrecioReferencial(datos.precioReferencial());
    }

    /** Busca la entidad o lanza 404 si no existe. */
    private MateriaPrima buscarEntidad(Integer id) {
        return materiaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la materia prima con id " + id));
    }
}
