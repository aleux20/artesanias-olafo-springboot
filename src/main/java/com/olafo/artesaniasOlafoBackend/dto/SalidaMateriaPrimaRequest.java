package com.olafo.artesaniasOlafoBackend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de entrada para registrar una salida de materia prima (RF-02).
 * La fecha es opcional: si no se envía se usa la de hoy. El idUsuario
 * identifica a quien
 * registra el movimiento; cuando exista la autenticación (RF-18) saldrá de la
 * sesión.
 */
public record SalidaMateriaPrimaRequest(
                @NotNull(message = "La materia prima es obligatoria") Integer idMateriaPrima,

                @NotNull(message = "La cantidad es obligatoria") @DecimalMin(value = "0.00", inclusive = false, message = "La cantidad debe ser mayor que cero") @Digits(integer = 8, fraction = 2, message = "La cantidad admite hasta 8 enteros y 2 decimales") BigDecimal cantidad,

                @PastOrPresent(message = "La fecha no puede ser futura") LocalDate fecha,

                @NotBlank(message = "El motivo es obligatorio") @Size(max = 150, message = "El motivo no puede superar 150 caracteres") String motivo,

                @NotBlank(message = "El solicitante es obligatorio") @Size(max = 100, message = "El solicitante no puede superar 100 caracteres") String solicitante,

                String observaciones,

                @NotNull(message = "El usuario que registra es obligatorio") Integer idUsuario) {
}
