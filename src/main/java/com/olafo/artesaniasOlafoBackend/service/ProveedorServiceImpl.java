package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.ProveedorRequest;
import com.olafo.artesaniasOlafoBackend.dto.ProveedorResponse;
import com.olafo.artesaniasOlafoBackend.model.Proveedor;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.ProveedorRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación de ProveedorService.
 * Regla: un proveedor con entradas de materia prima registradas no se puede
 * eliminar
 * (la llave foránea fk_emp_proveedor de la base de datos usa ON DELETE
 * RESTRICT).
 */
@Service
@Transactional
public class ProveedorServiceImpl implements ProveedorService {
    private final ProveedorRepository proveedorRepository;

    public ProveedorServiceImpl(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProveedorResponse> listar(String nombre) {
        List<Proveedor> proveedores = (nombre == null || nombre.isBlank())
                ? proveedorRepository.findAllByOrderByNombreAsc()
                : proveedorRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(nombre.trim());
        return proveedores.stream().map(ProveedorResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProveedorResponse obtener(Integer id) {
        return ProveedorResponse.desde(buscarEntidad(id));
    }

    @Override
    public ProveedorResponse crear(ProveedorRequest datos) {
        Proveedor proveedor = new Proveedor();
        copiarDatos(proveedor, datos);
        return ProveedorResponse.desde(proveedorRepository.save(proveedor));
    }

    @Override
    public ProveedorResponse actualizar(Integer id, ProveedorRequest datos) {
        Proveedor proveedor = buscarEntidad(id);
        copiarDatos(proveedor, datos);
        return ProveedorResponse.desde(proveedorRepository.save(proveedor));
    }

    @Override
    public void eliminar(Integer id) {
        Proveedor proveedor = buscarEntidad(id);
        try {
            proveedorRepository.delete(proveedor);
            // flush fuerza el DELETE ahora, para detectar aquí el rechazo de la llave
            // foránea
            proveedorRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException(
                    "No se puede eliminar el proveedor '" + proveedor.getNombre()
                            + "' porque tiene entradas de materia prima asociadas");
        }
    }

    /**
     * Copia los datos del request a la entidad; los textos vacíos opcionales se
     * guardan como null.
     */
    private void copiarDatos(Proveedor proveedor, ProveedorRequest datos) {
        proveedor.setNombre(datos.nombre().trim());
        proveedor.setTelefono(limpiar(datos.telefono()));
        proveedor.setDireccion(limpiar(datos.direccion()));
        proveedor.setPersonaContacto(limpiar(datos.personaContacto()));
    }

    private String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    /** Busca la entidad o lanza 404 si no existe. */
    private Proveedor buscarEntidad(Integer id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el proveedor con id " + id));
    }
}