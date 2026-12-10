package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.enums.TipoItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Datos para registrar la cantidad contada de un ítem dentro de un conteo
 * (RF-13).
 */
public record ConteoDetalleRequest(
                @NotNull(message = "El tipo de ítem es obligatorio (MATERIA_PRIMA o PRODUCTO)") TipoItem tipoItem,

                @NotNull(message = "El ítem es obligatorio") Integer idItem,

                @NotNull(message = "La cantidad contada es obligatoria") @DecimalMin(value = "0", message = "La cantidad contada no puede ser negativa") @Digits(integer = 8, fraction = 2, message = "La cantidad contada admite hasta 8 enteros y 2 decimales") BigDecimal cantidadContada) {
}
