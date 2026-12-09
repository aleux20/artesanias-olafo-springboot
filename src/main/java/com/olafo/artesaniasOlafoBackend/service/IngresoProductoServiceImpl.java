package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.IngresoProductoRequest;
import com.olafo.artesaniasOlafoBackend.dto.IngresoProductoResponse;
import com.olafo.artesaniasOlafoBackend.model.IngresoProducto;
import com.olafo.artesaniasOlafoBackend.model.ProductoTerminado;
import com.olafo.artesaniasOlafoBackend.model.Usuario;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.IngresoProductoRepository;
import com.olafo.artesaniasOlafoBackend.repository.ProductoTerminadoRepository;
import com.olafo.artesaniasOlafoBackend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de IngresoProductoService.
 * Reglas: el usuario y el producto deben existir y estar activos, y el stock
 * resultante
 * no puede exceder lo que admite la columna INT.
 */
@Service
@Transactional
public class IngresoProductoServiceImpl implements IngresoProductoService {
    private final IngresoProductoRepository ingresoRepository;
    private final ProductoTerminadoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public IngresoProductoServiceImpl(IngresoProductoRepository ingresoRepository,
            ProductoTerminadoRepository productoRepository,
            UsuarioRepository usuarioRepository) {
        this.ingresoRepository = ingresoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public IngresoProductoResponse registrar(IngresoProductoRequest datos) {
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
                    "El producto '" + producto.getNombre() + "' está inactivo y no admite ingresos");
        }

        int unidades = datos.cantidad().intValueExact();
        long nuevoStock = (long) producto.getStockActual() + unidades;
        if (nuevoStock > Integer.MAX_VALUE) {
            throw new ReglaNegocioException(
                    "El ingreso supera el stock máximo permitido (" + Integer.MAX_VALUE + ")");
        }

        IngresoProducto ingreso = new IngresoProducto();
        ingreso.setUsuario(usuario);
        ingreso.setProducto(producto);
        ingreso.setCantidad(datos.cantidad());
        ingreso.setFecha(datos.fecha() != null ? datos.fecha() : LocalDate.now());
        ingreso.setArtesanoResponsable(datos.artesanoResponsable().trim());
        ingreso.setObservaciones(datos.observaciones());

        // El stock se actualiza en la misma transacción que el registro del ingreso
        producto.setStockActual((int) nuevoStock);
        productoRepository.save(producto);

        return IngresoProductoResponse.desde(ingresoRepository.save(ingreso));
    }

    @Override
    @Transactional(readOnly = true)
    public IngresoProductoResponse obtener(Integer id) {
        return IngresoProductoResponse.desde(ingresoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el ingreso de producto con id " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IngresoProductoResponse> listar(Integer idProducto, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }
        return ingresoRepository.buscar(idProducto, desde, hasta).stream()
                .map(IngresoProductoResponse::desde)
                .toList();
    }
}
