package com.prueba.model;

/**
 * Artículo del catálogo con la forma mínima que espera el frontend
 * (ver el contrato documentado en el panel "Conexión con el ERP").
 *
 * <p>{@code ref} y {@code desc} son obligatorios; {@code code} puede venir
 * vacío si el artículo no tiene código de barras asignado en ARTCODBAR —
 * en ese caso el operario lo teclea a mano en el paso 1.
 *
 * @param ref  codigo_art
 * @param desc descrip_art
 * @param code artcodbar.codbar_acb (vacío si no hay)
 */
public record ArticuloEtiqueta(
        String ref,
        String desc,
        String code) {
}
