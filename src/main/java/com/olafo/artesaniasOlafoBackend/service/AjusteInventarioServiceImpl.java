package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.AjusteInventarioRequest;
import com.olafo.artesaniasOlafoBackend.dto.AjusteInventarioResponse;
import com.olafo.artesaniasOlafoBackend.model.AjusteInventario;
import com.olafo.artesaniasOlafoBackend.model.MateriaPrima;
import com.olafo.artesaniasOlafoBackend.model.ProductoTerminado;
import com.olafo.artesaniasOlafoBackend.enums.TipoItem;
import com.olafo.artesaniasOlafoBackend.model.Usuario;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.AjusteInventarioRepository;
import com.olafo.artesaniasOlafoBackend.repository.MateriaPrimaRepository;
import com.olafo.artesaniasOlafoBackend.repository.ProductoTerminadoRepository;
import com.olafo.artesaniasOlafoBackend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de AjusteInventarioService.
 * Reglas: el usuario y el ítem deben existir y estar activos; el nuevo stock no
 * puede ser
 * negativo ni igual al actual; en productos debe ser un número entero.
 */
@Service
@Transactional
public class AjusteInventarioServiceImpl implements AjusteInventarioService {
    private final AjusteInventarioRepository ajusteRepository;
    private final MateriaPrimaRepository materiaRepository;
    private final ProductoTerminadoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public AjusteInventarioServiceImpl(AjusteInventarioRepository ajusteRepository,
            MateriaPrimaRepository materiaRepository,
            ProductoTerminadoRepository productoRepository,
            UsuarioRepository usuarioRepository) {
        this.ajusteRepository = ajusteRepository;
        this.materiaRepository = materiaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public AjusteInventarioResponse registrar(AjusteInventarioRequest datos) {
        Usuario usuario = usuarioRepository.findById(datos.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con id " + datos.idUsuario()));
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ReglaNegocioException("El usuario '" + usuario.getUsername() + "' está inactivo");
        }

        AjusteInventario ajuste = new AjusteInventario();
        BigDecimal nueva = datos.cantidadNueva();

        if (datos.tipoItem() == TipoItem.MATERIA_PRIMA) {
            MateriaPrima materia = materiaRepository.buscarParaActualizar(datos.idItem())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe la materia prima con id " + datos.idItem()));
            if (!Boolean.TRUE.equals(materia.getActivo())) {
                throw new ReglaNegocioException(
                        "La materia prima '" + materia.getNombre() + "' está inactiva y no admite ajustes");
            }
            validarCambio(materia.getStockActual(), nueva);
            ajuste.setMateriaPrima(materia);
            ajuste.setCantidadAnterior(materia.getStockActual());
            materia.setStockActual(nueva);
            materiaRepository.save(materia);
        } else {
            if (nueva.stripTrailingZeros().scale() > 0) {
                throw new ReglaNegocioException("La cantidad nueva de un producto debe ser un número entero");
            }
            ProductoTerminado producto = productoRepository.buscarParaActualizar(datos.idItem())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe el producto con id " + datos.idItem()));
            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new ReglaNegocioException(
                        "El producto '" + producto.getNombre() + "' está inactivo y no admite ajustes");
            }
            BigDecimal anterior = BigDecimal.valueOf(producto.getStockActual());
            validarCambio(anterior, nueva);
            ajuste.setProducto(producto);
            ajuste.setCantidadAnterior(anterior);
            producto.setStockActual(nueva.intValueExact());
            productoRepository.save(producto);
        }

        ajuste.setCantidadNueva(nueva);
        ajuste.setMotivo(datos.motivo().trim());
        ajuste.setFecha(datos.fecha() != null ? datos.fecha() : LocalDate.now());
        ajuste.setUsuario(usuario);
        ajuste.setResponsable(usuario.getNombre());
        return AjusteInventarioResponse.desde(ajusteRepository.save(ajuste));
    }

    private void validarCambio(BigDecimal anterior, BigDecimal nueva) {
        if (anterior.compareTo(nueva) == 0) {
            throw new ReglaNegocioException(
                    "La cantidad nueva es igual al stock actual (" + anterior.stripTrailingZeros().toPlainString()
                            + "); no hay nada que ajustar");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AjusteInventarioResponse obtener(Integer id) {
        return AjusteInventarioResponse.desde(ajusteRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el ajuste con id " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AjusteInventarioResponse> listar(Integer idMaterial, Integer idProducto,
            LocalDate desde, LocalDate hasta) {
        if (idMaterial != null && idProducto != null) {
            throw new ReglaNegocioException("Filtre por materia prima o por producto, no por ambos");
        }
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }
        return ajusteRepository.buscar(idMaterial, idProducto, desde, hasta).stream()
                .map(AjusteInventarioResponse::desde)
                .toList();
    }
}
