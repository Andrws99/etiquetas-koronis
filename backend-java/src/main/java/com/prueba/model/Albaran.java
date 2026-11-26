package com.prueba.model;

import java.math.BigDecimal;

/**
 * Cabecera de un albarán de proveedor (tabla ALBPROV).
 *
 * @param numero       numero_alp (clave del albarán en el ERP)
 * @param albaran      albaran_alp (n.º de albarán del proveedor)
 * @param proveedor    proveed_alp (código de proveedor)
 * @param fecha        fecha_alp en ISO yyyy-MM-dd
 * @param recepcion    fecrec_alp en ISO yyyy-MM-dd
 * @param almacen      almacen_alp
 * @param total        total_alp
 * @param observaciones observ_alp
 */
public record Albaran(
        Integer numero,
        String albaran,
        String proveedor,
        String fecha,
        String recepcion,
        String almacen,
        BigDecimal total,
        String observaciones) {
}
