package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.SalidaMateriaPrimaRequest;
import com.olafo.artesaniasOlafoBackend.dto.SalidaMateriaPrimaResponse;
import com.olafo.artesaniasOlafoBackend.model.MateriaPrima;
import com.olafo.artesaniasOlafoBackend.model.SalidaMateriaPrima;
import com.olafo.artesaniasOlafoBackend.model.Usuario;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.MateriaPrimaRepository;
import com.olafo.artesaniasOlafoBackend.repository.SalidaMateriaPrimaRepository;
import com.olafo.artesaniasOlafoBackend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de SalidaMateriaPrimaService.
 * Reglas: el usuario y la materia prima deben existir y estar activos, y la
 * cantidad retirada
 * no puede superar el stock disponible (el stock nunca queda negativo).
 */
@Service
@Transactional
public class SalidaMateriaPrimaServiceImpl implements SalidaMateriaPrimaService {
    private final SalidaMateriaPrimaRepository salidaRepository;
    private final MateriaPrimaRepository materiaRepository;
    private final UsuarioRepository usuarioRepository;

    public SalidaMateriaPrimaServiceImpl(SalidaMateriaPrimaRepository salidaRepository,
            MateriaPrimaRepository materiaRepository,
            UsuarioRepository usuarioRepository) {
        this.salidaRepository = salidaRepository;
        this.materiaRepository = materiaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public SalidaMateriaPrimaResponse registrar(SalidaMateriaPrimaRequest datos) {
        Usuario usuario = usuarioRepository.findById(datos.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con id " + datos.idUsuario()));
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ReglaNegocioException("El usuario '" + usuario.getUsername() + "' está inactivo");
        }

        // Se bloquea la materia prima hasta terminar la transacción para que el stock
        // no se pise
        MateriaPrima materia = materiaRepository.buscarParaActualizar(datos.idMateriaPrima())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la materia prima con id " + datos.idMateriaPrima()));
        if (!Boolean.TRUE.equals(materia.getActivo())) {
            throw new ReglaNegocioException(
                    "La materia prima '" + materia.getNombre() + "' está inactiva y no admite salidas");
        }

        // validarStockDisponible (diagrama de clases): no se puede retirar más de lo
        // que hay
        if (datos.cantidad().compareTo(materia.getStockActual()) > 0) {
            throw new ReglaNegocioException(
                    "Stock insuficiente de '" + materia.getNombre() + "': disponible "
                            + materia.getStockActual() + " " + materia.getUnidadMedida()
                            + ", solicitado " + datos.cantidad());
        }

        SalidaMateriaPrima salida = new SalidaMateriaPrima();
        salida.setUsuario(usuario);
        salida.setMateriaPrima(materia);
        salida.setCantidad(datos.cantidad());
        salida.setFecha(datos.fecha() != null ? datos.fecha() : LocalDate.now());
        salida.setMotivo(datos.motivo().trim());
        salida.setSolicitante(datos.solicitante().trim());
        salida.setObservaciones(datos.observaciones());

        // El stock se descuenta en la misma transacción que el registro de la salida
        materia.setStockActual(materia.getStockActual().subtract(datos.cantidad()));
        materiaRepository.save(materia);

        return SalidaMateriaPrimaResponse.desde(salidaRepository.save(salida));
    }

    @Override
    @Transactional(readOnly = true)
    public SalidaMateriaPrimaResponse obtener(Integer id) {
        return SalidaMateriaPrimaResponse.desde(salidaRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la salida de materia prima con id " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SalidaMateriaPrimaResponse> listar(Integer idMateriaPrima, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }
        return salidaRepository.buscar(idMateriaPrima, desde, hasta).stream()
                .map(SalidaMateriaPrimaResponse::desde)
                .toList();
    }
}
