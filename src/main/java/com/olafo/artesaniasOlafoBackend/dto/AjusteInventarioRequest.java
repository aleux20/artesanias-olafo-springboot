package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.enums.TipoItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de entrada para ajustar manualmente el stock de un ítem (RF-10).
 * cantidadNueva es el stock que debe quedar (no la diferencia). En productos
 * debe ser entera.
 * El responsable del ajuste es el usuario indicado en idUsuario (hasta existir
 * RF-18).
 */
public record AjusteInventarioRequest(
                @NotNull(message = "El tipo de ítem es obligatorio (MATERIA_PRIMA o PRODUCTO)") TipoItem tipoItem,

                @NotNull(message = "El ítem a ajustar es obligatorio") Integer idItem,

                @NotNull(message = "La cantidad nueva es obligatoria") @DecimalMin(value = "0", message = "La cantidad nueva no puede ser negativa") @Digits(integer = 8, fraction = 2, message = "La cantidad nueva admite hasta 8 enteros y 2 decimales") BigDecimal cantidadNueva,

                @NotBlank(message = "El motivo del ajuste es obligatorio") @Size(max = 255, message = "El motivo no puede superar 255 caracteres") String motivo,

                @PastOrPresent(message = "La fecha no puede ser futura") LocalDate fecha,

                @NotNull(message = "El usuario responsable es obligatorio") Integer idUsuario) {
}
