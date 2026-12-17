package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.EntradaMateriaPrimaRequest;
import com.olafo.artesaniasOlafoBackend.dto.EntradaMateriaPrimaResponse;
import com.olafo.artesaniasOlafoBackend.model.EntradaMateriaPrima;
import com.olafo.artesaniasOlafoBackend.model.MateriaPrima;
import com.olafo.artesaniasOlafoBackend.model.Proveedor;
import com.olafo.artesaniasOlafoBackend.model.Usuario;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.EntradaMateriaPrimaRepository;
import com.olafo.artesaniasOlafoBackend.repository.MateriaPrimaRepository;
import com.olafo.artesaniasOlafoBackend.repository.ProveedorRepository;
import com.olafo.artesaniasOlafoBackend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de EntradaMateriaPrimaService.
 * Reglas: el usuario, el proveedor y la materia prima deben existir; el usuario
 * y la
 * materia prima deben estar activos; el stock resultante no puede exceder lo
 * que admite
 * la columna DECIMAL(10,2).
 */
@Service
@Transactional
public class EntradaMateriaPrimaServiceImpl implements EntradaMateriaPrimaService {
    /** Máximo que admite una columna DECIMAL(10,2). */
    private static final BigDecimal STOCK_MAXIMO = new BigDecimal("99999999.99");

    private final EntradaMateriaPrimaRepository entradaRepository;
    private final MateriaPrimaRepository materiaRepository;
    private final ProveedorRepository proveedorRepository;
    private final UsuarioRepository usuarioRepository;

    public EntradaMateriaPrimaServiceImpl(EntradaMateriaPrimaRepository entradaRepository,
            MateriaPrimaRepository materiaRepository,
            ProveedorRepository proveedorRepository,
            UsuarioRepository usuarioRepository) {
        this.entradaRepository = entradaRepository;
        this.materiaRepository = materiaRepository;
        this.proveedorRepository = proveedorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public EntradaMateriaPrimaResponse registrar(EntradaMateriaPrimaRequest datos) {
        Usuario usuario = usuarioRepository.findById(datos.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con id " + datos.idUsuario()));
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ReglaNegocioException("El usuario '" + usuario.getUsername() + "' está inactivo");
        }

        Proveedor proveedor = proveedorRepository.findById(datos.idProveedor())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el proveedor con id " + datos.idProveedor()));

        // Se bloquea la materia prima hasta terminar la transacción para que el stock
        // no se pise
        MateriaPrima materia = materiaRepository.buscarParaActualizar(datos.idMateriaPrima())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la materia prima con id " + datos.idMateriaPrima()));
        if (!Boolean.TRUE.equals(materia.getActivo())) {
            throw new ReglaNegocioException(
                    "La materia prima '" + materia.getNombre() + "' está inactiva y no admite entradas");
        }

        BigDecimal nuevoStock = materia.getStockActual().add(datos.cantidad());
        if (nuevoStock.compareTo(STOCK_MAXIMO) > 0) {
            throw new ReglaNegocioException(
                    "La entrada supera el stock máximo permitido (" + STOCK_MAXIMO + ")");
        }

        EntradaMateriaPrima entrada = new EntradaMateriaPrima();
        entrada.setUsuario(usuario);
        entrada.setProveedor(proveedor);
        entrada.setMateriaPrima(materia);
        entrada.setCantidad(datos.cantidad());
        entrada.setFecha(datos.fecha() != null ? datos.fecha() : LocalDate.now());
        entrada.setResponsable(datos.responsable().trim());
        entrada.setObservaciones(datos.observaciones());

        // El stock se actualiza en la misma transacción que el registro de la entrada
        materia.setStockActual(nuevoStock);
        materiaRepository.save(materia);

        return EntradaMateriaPrimaResponse.desde(entradaRepository.save(entrada));
    }

    @Override
    @Transactional(readOnly = true)
    public EntradaMateriaPrimaResponse obtener(Integer id) {
        return EntradaMateriaPrimaResponse.desde(entradaRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la entrada de materia prima con id " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EntradaMateriaPrimaResponse> listar(Integer idMateriaPrima, Integer idProveedor,
            LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }
        return entradaRepository.buscar(idMateriaPrima, idProveedor, desde, hasta).stream()
                .map(EntradaMateriaPrimaResponse::desde)
                .toList();
    }
}
