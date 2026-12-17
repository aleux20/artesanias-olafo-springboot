package com.olafo.artesaniasOlafoBackend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos de entrada para crear o actualizar una materia prima.
 * El stock actual es opcional: al crear queda en 0 y al actualizar se conserva
 * si no se envía
 * (después cambia con las entradas y salidas de inventario).
 */
public record MateriaPrimaRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre no puede superar 100 caracteres") String nombre,

        String descripcion,

        @NotBlank(message = "La unidad de medida es obligatoria") @Size(max = 20, message = "La unidad de medida no puede superar 20 caracteres") String unidadMedida,

        @DecimalMin(value = "0.00", message = "El stock actual no puede ser negativo") @Digits(integer = 8, fraction = 2, message = "El stock actual admite hasta 8 enteros y 2 decimales") BigDecimal stockActual,

        @NotNull(message = "El stock mínimo es obligatorio") @DecimalMin(value = "0.00", message = "El stock mínimo no puede ser negativo") @Digits(integer = 8, fraction = 2, message = "El stock mínimo admite hasta 8 enteros y 2 decimales") BigDecimal stockMinimo,

        @NotNull(message = "El precio referencial es obligatorio") @DecimalMin(value = "0.00", message = "El precio referencial no puede ser negativo") @Digits(integer = 8, fraction = 2, message = "El precio referencial admite hasta 8 enteros y 2 decimales") BigDecimal precioReferencial) {
}