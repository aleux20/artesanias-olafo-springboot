package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.Proveedor;

/** Datos de salida de un proveedor (lo que ve el cliente de la API). */
public record ProveedorResponse(
        Integer idProveedor,
        String nombre,
        String telefono,
        String direccion,
        String personaContacto) {

    /** Convierte la entidad en su representación de respuesta. */
    public static ProveedorResponse desde(Proveedor p) {
        return new ProveedorResponse(
                p.getIdProveedor(), p.getNombre(), p.getTelefono(), p.getDireccion(), p.getPersonaContacto());
    }
}
