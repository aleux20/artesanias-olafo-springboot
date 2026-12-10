package com.olafo.artesaniasOlafoBackend.dto;

import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

/**
 * Datos para crear un conteo físico. La fecha es opcional (hoy por defecto).
 */
public record ConteoFisicoRequest(
                @PastOrPresent(message = "La fecha no puede ser futura") LocalDate fecha) {
}
