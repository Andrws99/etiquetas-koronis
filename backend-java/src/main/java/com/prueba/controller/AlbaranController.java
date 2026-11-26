package com.prueba.controller;

import com.prueba.model.Albaran;
import com.prueba.model.LineaAlbaran;
import com.prueba.service.AlbaranService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Albaranes de proveedor: cabeceras (ALBPROV) y líneas (LALBPROV + ARTICULOS
 * + ARTCODBAR), en solo lectura.
 */
@Validated
@RestController
@RequestMapping("/albaranes")
public class AlbaranController {

    private static final int LIMITE_MAX = 500;

    private final AlbaranService service;

    public AlbaranController(AlbaranService service) {
        this.service = service;
    }

    /**
     * GET /albaranes?q=&limit=50 — lista de albaranes, del más reciente al más
     * antiguo. {@code q} filtra por n.º de albarán, proveedor u observaciones.
     */
    @GetMapping
    public List<Albaran> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "50")
            @Min(value = 1, message = "limit debe ser mayor o igual a 1")
            @Max(value = LIMITE_MAX, message = "limit debe ser menor o igual a 500") Integer limit) {
        return service.listarAlbaranes(q, limit);
    }

    /**
     * GET /albaranes/{numero}/lineas — líneas del albarán ya enriquecidas con
     * el artículo y su código de barras (forma de la etiqueta).
     */
    @GetMapping("/{numero}/lineas")
    public List<LineaAlbaran> lineas(@PathVariable int numero) {
        return service.listarLineas(numero);
    }
}
