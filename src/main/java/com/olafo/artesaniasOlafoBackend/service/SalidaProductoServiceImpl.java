package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.SalidaProductoRequest;
import com.olafo.artesaniasOlafoBackend.dto.SalidaProductoResponse;
import com.olafo.artesaniasOlafoBackend.model.ProductoTerminado;
import com.olafo.artesaniasOlafoBackend.model.SalidaProducto;
import com.olafo.artesaniasOlafoBackend.model.Usuario;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.ProductoTerminadoRepository;
import com.olafo.artesaniasOlafoBackend.repository.SalidaProductoRepository;
import com.olafo.artesaniasOlafoBackend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de SalidaProductoService.
 * Reglas: el usuario y el producto deben existir y estar activos, y la cantidad
 * vendida
 * no puede superar el stock disponible (el stock nunca queda negativo).
 */
@Service
@Transactional
public class SalidaProductoServiceImpl implements SalidaProductoService {
    private final SalidaProductoRepository salidaRepository;
    private final ProductoTerminadoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public SalidaProductoServiceImpl(SalidaProductoRepository salidaRepository,
            ProductoTerminadoRepository productoRepository,
            UsuarioRepository usuarioRepository) {
        this.salidaRepository = salidaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public SalidaProductoResponse registrar(SalidaProductoRequest datos) {
        Usuario usuario = usuarioRepository.findById(datos.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con id " + datos.idUsuario()));
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ReglaNegocioException("El usuario '" + usuario.getUsername() + "' está inactivo");
        }

        // Se bloquea el producto hasta terminar la transacción para que el stock no se
        // pise
        ProductoTerminado producto = productoRepository.buscarParaActualizar(datos.idProducto())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el producto con id " + datos.idProducto()));
        if (!Boolean.TRUE.equals(producto.getActivo())) {
            throw new ReglaNegocioException(
                    "El producto '" + producto.getNombre() + "' está inactivo y no admite salidas");
        }

        // validarStockDisponible (diagrama de clases): no se puede vender más de lo que
        // hay
        int unidades = datos.cantidad().intValueExact();
        if (unidades > producto.getStockActual()) {
            throw new ReglaNegocioException(
                    "Stock insuficiente de '" + producto.getNombre() + "': disponible "
                            + producto.getStockActual() + ", solicitado " + unidades);
        }

        SalidaProducto salida = new SalidaProducto();
        salida.setUsuario(usuario);
        salida.setProducto(producto);
        salida.setCantidad(datos.cantidad());
        salida.setFecha(datos.fecha() != null ? datos.fecha() : LocalDate.now());
        salida.setVendedorResponsable(datos.vendedorResponsable().trim());
        salida.setObservaciones(datos.observaciones());

        // El stock se descuenta en la misma transacción que el registro de la salida
        producto.setStockActual(producto.getStockActual() - unidades);
        productoRepository.save(producto);

        return SalidaProductoResponse.desde(salidaRepository.save(salida));
    }

    @Override
    @Transactional(readOnly = true)
    public SalidaProductoResponse obtener(Integer id) {
        return SalidaProductoResponse.desde(salidaRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la salida de producto con id " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SalidaProductoResponse> listar(Integer idProducto, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }
        return salidaRepository.buscar(idProducto, desde, hasta).stream()
                .map(SalidaProductoResponse::desde)
                .toList();
    }
}
