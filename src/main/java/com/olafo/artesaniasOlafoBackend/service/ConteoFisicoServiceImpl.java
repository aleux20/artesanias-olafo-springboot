package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.ConteoDetalleRequest;
import com.olafo.artesaniasOlafoBackend.dto.ConteoFisicoRequest;
import com.olafo.artesaniasOlafoBackend.dto.ConteoFisicoResponse;
import com.olafo.artesaniasOlafoBackend.model.ConteoFisico;
import com.olafo.artesaniasOlafoBackend.model.ConteoFisicoDetalle;
import com.olafo.artesaniasOlafoBackend.enums.EstadoConteo;
import com.olafo.artesaniasOlafoBackend.model.MateriaPrima;
import com.olafo.artesaniasOlafoBackend.model.ProductoTerminado;
import com.olafo.artesaniasOlafoBackend.enums.TipoItem;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.ConteoFisicoRepository;
import com.olafo.artesaniasOlafoBackend.repository.MateriaPrimaRepository;
import com.olafo.artesaniasOlafoBackend.repository.ProductoTerminadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Implementación de ConteoFisicoService.
 * Reglas: un conteo finalizado no se modifica; un ítem no puede repetirse en el
 * mismo conteo;
 * los ítems deben existir y estar activos; en productos la cantidad contada es
 * entera.
 */
@Service
@Transactional
public class ConteoFisicoServiceImpl implements ConteoFisicoService {
    private final ConteoFisicoRepository conteoRepository;
    private final MateriaPrimaRepository materiaRepository;
    private final ProductoTerminadoRepository productoRepository;

    public ConteoFisicoServiceImpl(ConteoFisicoRepository conteoRepository,
            MateriaPrimaRepository materiaRepository,
            ProductoTerminadoRepository productoRepository) {
        this.conteoRepository = conteoRepository;
        this.materiaRepository = materiaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    public ConteoFisicoResponse crear(ConteoFisicoRequest datos) {
        ConteoFisico conteo = new ConteoFisico();
        conteo.setFecha(datos != null && datos.fecha() != null ? datos.fecha() : LocalDate.now());
        conteo.setEstado(EstadoConteo.PENDIENTE);
        return ConteoFisicoResponse.desde(conteoRepository.save(conteo));
    }

    @Override
    @Transactional(readOnly = true)
    public ConteoFisicoResponse obtener(Integer id) {
        return ConteoFisicoResponse.desde(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConteoFisicoResponse> listar(EstadoConteo estado) {
        return conteoRepository.buscar(estado).stream().map(ConteoFisicoResponse::desde).toList();
    }

    @Override
    public ConteoFisicoResponse agregarDetalle(Integer idConteo, ConteoDetalleRequest datos) {
        ConteoFisico conteo = buscarAbierto(idConteo);

        boolean repetido = conteo.getDetalles().stream()
                .anyMatch(d -> d.getTipoItem() == datos.tipoItem() && d.getIdItem().equals(datos.idItem()));
        if (repetido) {
            throw new ReglaNegocioException("El ítem " + datos.idItem()
                    + " ya fue registrado en este conteo; elimine la línea para volver a contarlo");
        }

        ConteoFisicoDetalle detalle = new ConteoFisicoDetalle();
        BigDecimal contada = datos.cantidadContada();
        if (datos.tipoItem() == TipoItem.MATERIA_PRIMA) {
            MateriaPrima materia = materiaRepository.findById(datos.idItem())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe la materia prima con id " + datos.idItem()));
            if (!Boolean.TRUE.equals(materia.getActivo())) {
                throw new ReglaNegocioException("La materia prima '" + materia.getNombre() + "' está inactiva");
            }
            detalle.setMateriaPrima(materia);
            detalle.setCantidadSistema(materia.getStockActual());
        } else {
            if (contada.stripTrailingZeros().scale() > 0) {
                throw new ReglaNegocioException("La cantidad contada de un producto debe ser un número entero");
            }
            ProductoTerminado producto = productoRepository.findById(datos.idItem())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe el producto con id " + datos.idItem()));
            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new ReglaNegocioException("El producto '" + producto.getNombre() + "' está inactivo");
            }
            detalle.setProducto(producto);
            detalle.setCantidadSistema(BigDecimal.valueOf(producto.getStockActual()));
        }
        detalle.setCantidadContada(contada);

        conteo.agregarDetalle(detalle);
        conteo.setEstado(EstadoConteo.EN_PROCESO);
        return ConteoFisicoResponse.desde(conteoRepository.saveAndFlush(conteo));
    }

    @Override
    public ConteoFisicoResponse eliminarDetalle(Integer idConteo, Integer idDetalle) {
        ConteoFisico conteo = buscarAbierto(idConteo);
        boolean quitado = conteo.getDetalles().removeIf(d -> d.getIdDetalle().equals(idDetalle));
        if (!quitado) {
            throw new RecursoNoEncontradoException(
                    "El conteo " + idConteo + " no tiene la línea con id " + idDetalle);
        }
        if (conteo.getDetalles().isEmpty()) {
            conteo.setEstado(EstadoConteo.PENDIENTE);
        }
        return ConteoFisicoResponse.desde(conteoRepository.save(conteo));
    }

    @Override
    public ConteoFisicoResponse finalizar(Integer idConteo) {
        ConteoFisico conteo = buscarAbierto(idConteo);
        if (conteo.getDetalles().isEmpty()) {
            throw new ReglaNegocioException("No se puede finalizar un conteo sin ítems contados");
        }
        conteo.setEstado(EstadoConteo.FINALIZADO);
        return ConteoFisicoResponse.desde(conteoRepository.save(conteo));
    }

    private ConteoFisico buscar(Integer id) {
        return conteoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el conteo con id " + id));
    }

    private ConteoFisico buscarAbierto(Integer id) {
        ConteoFisico conteo = buscar(id);
        if (conteo.getEstado() == EstadoConteo.FINALIZADO) {
            throw new ReglaNegocioException("El conteo " + id + " ya está finalizado y no admite cambios");
        }
        return conteo;
    }
}
