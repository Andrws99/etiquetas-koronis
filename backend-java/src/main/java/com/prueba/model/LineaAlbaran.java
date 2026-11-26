package com.prueba.model;

import java.math.BigDecimal;

/**
 * Línea de albarán de proveedor ya enriquecida con los datos del artículo,
 * con la forma que espera el frontend de la plataforma de etiquetas.
 *
 * <p>Campos de etiqueta: {@code ref}, {@code desc}, {@code code}, {@code uds},
 * {@code lote} y {@code extra} — los mismos que consume
 * {@code EtiquetaStore.elegirArticulo}. Los demás ({@code linea}, {@code articulo},
 * {@code cantidad}…) son solo para pintar la lista de líneas.
 *
 * @param linea     linea_lap
 * @param articulo  articulo_lap (código tal y como llegó en el albarán)
 * @param ref       referencia para la etiqueta: codigo_art, o en su defecto el artículo del albarán
 * @param desc      descripción para la etiqueta: descrip_lap, o en su defecto descrip_art
 * @param code      código de barras (artcodbar.codbar_acb); vacío si el artículo no tiene
 * @param uds       unidades por caja: factor_lap cuando convierte más de 1 a 1
 * @param lote      lote de la impresión: siempre vacío, lo escribe el operario
 * @param extra     texto adicional: vacío, lo escribe el operario
 * @param cantidad  cantidad_lap (solo informativo)
 * @param almacen   almacen_lap
 * @param color     color_lap
 */
public record LineaAlbaran(
        Integer linea,
        String articulo,
        String ref,
        String desc,
        String code,
        String uds,
        String lote,
        String extra,
        BigDecimal cantidad,
        String almacen,
        String color) {
}
