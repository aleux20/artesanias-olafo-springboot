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
 * Datos de entrada para registrar la salida de un producto terminado por venta
 * (RF-07).
 * Los productos se cuentan en unidades enteras (se valida que no tenga
 * decimales). La fecha es
 * opcional (hoy por defecto). El idUsuario saldrá de la sesión cuando exista la
 * autenticación.
 */
public record SalidaProductoRequest(
                @NotNull(message = "El producto es obligatorio") Integer idProducto,

                @NotNull(message = "La cantidad es obligatoria") @DecimalMin(value = "1", message = "La cantidad debe ser al menos 1") @Digits(integer = 8, fraction = 0, message = "La cantidad debe ser un número entero de hasta 8 dígitos") BigDecimal cantidad,

                @PastOrPresent(message = "La fecha no puede ser futura") LocalDate fecha,

                @NotBlank(message = "El vendedor responsable es obligatorio") @Size(max = 100, message = "El vendedor responsable no puede superar 100 caracteres") String vendedorResponsable,

                String observaciones,

                @NotNull(message = "El usuario que registra es obligatorio") Integer idUsuario) {
}
