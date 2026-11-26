package com.prueba.controller;

import com.prueba.model.ArticuloEtiqueta;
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
 * Catálogo de artículos (ARTICULOS + ARTCODBAR) para el buscador del paso 1:
 * la misma forma que documenta el panel "Conexión con el ERP" del frontend.
 */
@Validated
@RestController
@RequestMapping("/articulos")
public class ArticuloController {

    private static final int LIMITE_MAX = 50;

    private final AlbaranService service;

    public ArticuloController(AlbaranService service) {
        this.service = service;
    }

    /**
     * GET /articulos?q=&limit=8 — si {@code q} es un código de barras se
     * resuelve por ARTCODBAR (pistola); si no, LIKE sobre código y descripción.
     */
    @GetMapping
    public List<ArticuloEtiqueta> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "8")
            @Min(value = 1, message = "limit debe ser mayor o igual a 1")
            @Max(value = LIMITE_MAX, message = "limit debe ser menor o igual a 50") Integer limit) {
        return service.buscarArticulos(q, limit);
    }

    /** GET /articulos/{ref} — artículo por código. */
    @GetMapping("/{ref}")
    public ArticuloEtiqueta get(@PathVariable String ref) {
        return service.articuloPorRef(ref);
    }
}
