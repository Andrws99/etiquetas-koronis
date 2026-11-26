# Contexto del proyecto — refactor del prototipo a Angular

> Documento de continuidad. Si vuelves a empezar la sesión, lee esto primero:
> recoge el estado actual, las decisiones tomadas, lo verificado y lo que queda.

---

## 1. Objetivo

Dividir `index.html` (1752 líneas, monolítico) en componentes manteniendo que
**todo funcione igual**, usando **Angular + TypeScript** en la carpeta `frontend/`.

Reglas del encargo:

- `index.html` de la raíz **no se toca**: es la referencia de comportamiento.
- `backend/` **no se toca** (`route.ts` y `vistas-erp.sql`), es un borrador
  Next.js descartado.
- El backend real es `backend-java/` (Spring Boot + JDBC contra el ERP Cosmos,
  puerto 8200). Es ajeno al refactor, pero el frontend ya consume sus
  endpoints `/articulos` y `/albaranes`.

> **Nuevo rumbo (2026-11-20): implementado `PLAN-PLANTILLAS.md`.** Se han puesto
> las 6 plantillas fijas, se imprimen solo barras/lote/ref/desc (logo, extra,
> marca y `meta` quedan en el código pero filtrados por `visibles`) y el
> selector entra directamente en catálogo (albaranes ocultos, no se pide
> `/albaranes`). `index.html`, `backend/` y `backend-java/` siguen intactos.
> Verificado: 56/56 tests, typecheck y build.

---

## 2. Estado actual: TAREAS COMPLETADAS ✅

| Paso | Estado |
|---|---|
| Scaffold Angular 22.2 en `frontend/` (sin router, vitest, strict) | ✅ |
| Motor portable en `core/` (barcode, compose, svg, zpl, raster, data) | ✅ |
| `EtiquetaStore` (signals) + `CatalogoService` (RxJS debounce+switchMap) | ✅ |
| Componentes `alert`, `stepper` | ✅ |
| `step-datos` (+ `article-search`, `logo-upload`) | ✅ |
| `step-tamano`, `step-comprobar`, `step-imprimir` | ✅ |
| `preview` (ts/html/css) con drag & drop y Alt+flechas | ✅ |
| `conexion` (ts/html/css) | ✅ |
| `app.*`, `styles.css` global, `index.html` | ✅ |
| Errores de compilación (llaves ICU, rutas de import, tipos) | ✅ |
| Paridad CSS: **197/197** reglas del prototipo presentes | ✅ |
| Tablas de barras contrastadas 1:1 con `index.html` | ✅ |
| README actualizado (`frontend/`, árbol, pendientes) | ✅ |
| **Selector de artículo previo** contra `backend-java` (ahora solo catálogo) | ✅ |
| `ORIGEN` como signal (`api` por defecto, base `http://localhost:8200`) | ✅ |
| **Listado de albaranes en tabla + paginador (5/10 filas)** — oculto, código conservado | ✅ |
| **6 plantillas fijas** (`core/data/plantillas.ts`) + `elegirPlantilla`/`girar` | ✅ |
| **Campos ocultos por `visibles`** + bloque `lote` manual | ✅ |
| Tests: **56/56 en verde** (8 archivos) | ✅ |

### Verificación ejecutada

```bash
cd frontend
npx ng build        # ✅ 238 kB, sin avisos de presupuesto
npx tsc --noEmit -p tsconfig.app.json   # ✅
npx tsc --noEmit -p tsconfig.spec.json  # ✅
npx ng test         # ✅ 8 archivos, 56 tests
```

- `src/app/app.spec.ts` (10): creación, cabecera, stepper, cambio de paso,
  bloqueo de paso 2, vista previa, arranque en selector, elegir artículo,
  volver al selector, artículo sin código → Code 39 con la referencia.
- `src/app/features/seleccion/seleccion.spec.ts` (4): entra en catálogo, tabla de
  albaranes oculta, no pide `/albaranes` ni en modo api, buscador presente.
- `src/app/core/data/plantillas.spec.ts` (5): 6 entradas, medidas exactas,
  `100x148` → 148×100 H, visibles/orden compartidos, fallback.
- `src/app/core/label/visibilidad.spec.ts` (5): campos ocultos fuera de compose,
  SVG y ZPL; lote presente; alineación; giro.
- `src/app/state/etiqueta.store.spec.ts` (6): elegirPlantilla, girar, resetOrder,
  lote no deducido del ERP, setCampo.
- `src/app/core/data/normaliza.spec.ts` (4): ref/desc obligatorios, deducción
  de `sym`, artículo sin `code`, alias de columnas del ERP.
- `src/app/core/barcode/encode.spec.ts` (12): goldens EAN-13, ITF-14, Code 39,
  Code 128, dígito GTIN, `normalize`, `checkOk`.
- `src/app/core/label/label.spec.ts` (10): `compose` (orden, giro, escala,
  avisos), `svgLabel`, `zpl`.
- Tablas (`EAN_L/G/R/P`, `ITF_P`, `C128`, `C39`) comparadas automáticamente
  contra `index.html`: idénticas.
- Paridad CSS: script propio que extrae los 197 selectores del `<style>` del
  prototipo y los busca en los `.css` del proyecto → **0 faltantes**
  (contando los renombrados `#labelBox→.labelBox`, `#hits→.hits`,
  `#dropline→.dropline`).
- `git status`: `index.html` y `backend/` intactos; lo nuevo/modificado es
  `frontend/` (más `backend-java/` sin commitear, ajeno a este refactor).

---

## 3. Decisiones tomadas (y por qué)

- **Angular última estable** (v22.2) instalado con
  `npx -y @angular/cli@latest new frontend --directory frontend --style=css
  --ssr=false --skip-git --defaults --package-manager=npm`.
- **App en `frontend/`** (hermana de `backend/`).
- **Estilos encapsulados por componente** (equivale a CSS Modules) +
  `src/styles.css` para tokens, modo oscuro y primitivas.
- **Convenciones Angular 22**: archivos **sin sufijo `.component`**
  (`app.ts/app.html/app.css`), `ng test` = **vitest + jsdom**, strict TS.
- **Sin router**: se borró `app.routes.ts`; el paso se cambia con `@switch` en
  `app.html`.
- **Motor portable** (`src/app/core/**`) sin imports de Angular:
  `compose(st, scale)`, `svgLabel(L, zoom, dither)`, `zpl(st)` reciben el estado
  como parámetro (el README pedía `compose()` portable).
- **Signals** en `EtiquetaStore` sustituyen a `st` + `render()`.
- **Búsqueda** con `debounceTime(220) + switchMap` (RxJS) en vez de
  `setTimeout` + `AbortController`.
- **Delegación global de eventos → handlers** por componente.
- **`textW`/canvas defensivos** (`mCanvasFallado`): jsdom no da contexto 2D,
  así que en tests el motor no revienta.
- **Elegir grupo** (`EtiquetaStore.elegirGrupo(id, sizes)`) selecciona la medida
  mayor del grupo si la actual no está en él (equivale a `data-act="grupo"`).
- **Presupuesto** `anyComponentStyle` en `angular.json`: 4kB warn / 8kB error;
  subirlo si un CSS de componente pasa de 8kB.
- **Selector previo sin router**: `Estado.fase: 'selector' | 'diseno'` y un
  `@if` en `app.html`. El stepper y `previewCol` solo se pintan en `'diseno'`.
  `elegirArticulo()`/`elegirLinea()` ponen `fase:'diseno'`; `volverSelector()`
  vuelve. Alternativa descartada: meterlo como paso 0 (tocaba `STEPS`,
  `irAPaso`, todos los botones y los tests).
- **`ORIGEN` es un signal** (`{modo, base, token}`); por defecto `api` con
  base `http://localhost:8200`. Al cambiar de modo, `conexion.ts` sincroniza
  `fase` (`api` → selector si no hay artículo; `demo` → diseñador).
- **Artículos sin `code`**: `normalizaArticulo` ya no lo exige (solo `ref` y
  `desc`). Al elegir el artículo, `EtiquetaStore.elegirArticulo` sustituye el
  código vacío por la referencia del artículo y fuerza `sym:'code39'` (único
  punto por el que pasan catálogo y líneas de albarán). `step1Valid` sigue
  exigiendo un código válido antes de avanzar.

---

## 4. Reparto de CSS

- **Global (`src/styles.css`)**: tokens, dark mode, `.panel*`,
  `.field/.grid2/.hint`, `.alert*/.alerts/.fixes`, `.btn*/.nav`,
  `.summary`, `.routes`, `.route*`, `.codewrap/pre`, `.row-inline`,
  `input[type=range]`, `body.dragging-on`, `*` reduced-motion, y el
  `display:block` de los custom elements.
- **Componente**: bloques específicos — header, stepper, stage/hit,
  sizes/rollo, src/results, imgsec, conn, foot, y el selector
  (`seleccion.css`: tabs, lista de albaranes y líneas).

---

## 5. Errores que aparecieron y cómo se resolvieron (no volver a tropezar)

1. **NG5002 "Unexpected character EOF" / "Invalid ICU message"** en
   `conexion.html` → había `{` literales en los `<pre>` de rutas y JSON.
   Solución: `&#123;` / `&#125;` (Angular interpreta `{...}` como ICU).
2. **TS2307 Cannot find module** → profundidad de `..` mal contada por archivo:
   - `features/preview`, `features/conexion`, `shared/stepper` → 2 niveles (`../../`).
   - `features/pasos/<step>/` → 3 niveles (`../../../`).
   - `features/pasos/step-datos/<sub>/` → 4 niveles (`../../../../`).
3. **TS4111 `noPropertyAccessFromIndexSignature`** en `normaliza.ts` → acceso
   por índice (`a['ref']`).
4. **TS2322 en `conexion.ts`** → `ORIGEN.modo` es `'demo'|'api'`: asignar con
   rama (`if(clave==='modo') ORIGEN.modo = valor as 'demo'|'api'`), no con
   `ORIGEN[clave]`.
5. **`DomSanitizer` no está en `@angular/core`** en Angular 22 → importar de
   `@angular/platform-browser`.
6. **El `[innerHTML]` del SVG se sanearía** → usar
   `this.dom.bypassSecurityTrustHtml(svgLabel(...))` en `preview.ts` (nosotros
   generamos el SVG, ya escapamos el texto con `esc()`).
7. **Tests que dependen de canvas**: en jsdom `textW` devuelve 0, así que
   `wrap()` nunca corta → no testear el issue `desc`; usar el issue `bcw`
   (depende solo de mm) con `sizeId:'10x30'`.
8. **dither sin logo no cambia el SVG** → el test solo puede comprobar que sigue
   siendo SVG válido y que con logo sin canvas conserva el `href`.
9. **`copiar($event)`** llega como `PointerEvent`: firmar `copiar(e: Event)` y
   hacer `e.currentTarget as HTMLButtonElement`.
10. **`Estado` es exhaustivo**: al añadir campos (`fase`, `albaranes`…) hay que
   rellenarlos también en el literal de `label.spec.ts` o falla el build.
11. **`ORIGEN` ahora es signal**: usar `ORIGEN()` para leer y
   `ORIGEN.update(o => ({...o, campo}))` para escribir; en templates
   `origen().modo`. Ya no vale `ORIGEN.modo` ni `ORIGEN[clave]`.
12. **El modo api arranca en selector**: si un test crea `App` sin más, no verá
   el stepper; hay que hacer `store.patch({fase:'diseno'})` (y en el test del
   selector, poner `ORIGEN` en demo para no disparar el fetch de albaranes).
13. **El CSS de componente tiene presupuesto** (`anyComponentStyle`: 4kB warn /
   8kB error). Al añadir la tabla + paginador a `seleccion.css` se pasó de 4kB:
   se recortó (se quitó `font-family`, `letter-spacing` y `background` en `td`)
   en vez de subir el umbral. Antes de tocar el presupuesto, intentar recortar.

---

## 6. PENDIENTE (próximos pasos, en orden)

1. **Comprobación visual en navegador**: `cd frontend && npm start`
   → http://localhost:4200 y contrastar con `index.html` (abrir ambos):
   - 4 pasos, validación del paso 1, stepper bloqueado/desbloqueado.
   - Vista previa: zoom, zonas `.hit` arrastrables, línea de inserción,
     botón "Orden original" solo si se movió algo.
   - Dither on/off (solo visible con logo), panel conexión plegable con estado.
   - Dark mode (`prefers-color-scheme`), responsive a 560/620 px.
   - **Selector**: tabla de albaranes con paginador (5/10), buscador, y artículo
     sin código → barra Code 39 con la referencia.
   - **Nota**: en el prototipo, al re-renderizar el paso 4 se perdía el foco del
     input de copias (bug original); con Angular eso **queda arreglado** —
     documentarlo si el cliente lo echa de menos.
2. **Smoke test en browser**: buscar artículo de `SEED_DEMO`, cambiar de
   plantilla, girar etiqueta, imprimir → ZPL en pantalla.
   - **Con backend**: arrancar `backend-java` (puerto 8200); el selector aparece
     al inicio → elegir albarán → línea → diseñador; probar también el catálogo.
3. **Revisar el README** si se toca algo más (ya actualizado con `frontend/`).
4. **Commit** (solo si lo pide el usuario): añadir `frontend/` completo.
   Antes: `git status`, `git diff` para confirmar que `index.html`/`backend/`
   siguen intactos.
5. **Backend Spring Boot**: `backend-java/` ya sirve `/articulos` y `/albaranes`
   (JDBC contra Cosmos). Pendiente: decidir si se sustituye `backend/route.ts` y
   depurar el acceso real al ERP (`puentesql32`).

---

## 7. Mapa rápido de ficheros

```
frontend/src/app/
  app.ts|html|css            shell: header, stepper, @switch de pasos, previewCol, conexion
  core/types.ts              Estado, Fase, Articulo, AlbaranResumen, LineaAlbaran, Simbologia, CampoOrden, Issue, Logo, Tamanyo, Grupo
  core/barcode/symbols.ts    SYMS, C39_CHARS, SIMBOLOGIAS
  core/barcode/tables.ts     EAN_L/G/R/P, ITF_P, C128, C39   ← no cambiar sin verificar con pistola
  core/barcode/encode.ts     gtinCheck, normalize, checkOk, widthsToBits, ean13/itf/128/39, barcode
  core/data/origen.ts        ORIGEN signal  ← único sitio para conectar el ERP
  core/data/mapa-campos.ts   MAPA_CAMPOS (nombres Cosmos → campos)
  core/data/seed-demo.ts     SEED_DEMO
  core/data/normaliza.ts     normalizaArticulo (code opcional)
  core/data/erp.ts           ERP.buscar/porRef/albaranes/lineas + fetchJson
  core/label/sizes.ts        SIZES, GRUPOS, STEPS, tamanyoDe, grupoDe
  core/label/compose.ts      compose(), autoFit(), wrap(), textW()  ← el motor
  core/label/raster.ts       rasterize() 1 bit Floyd–Steinberg, toGFA
  core/label/svg.ts          svgLabel()
  core/label/zpl.ts          zpl()
  core/label/nombres.ts      NOMBRE (nombre legible por bloque)
  state/etiqueta.store.ts    señales, ORDEN_INICIAL, fase, elegirLinea, volverSelector…
                             (sin `code` → ref en Code 39)
  state/catalogo.service.ts  búsqueda de artículos RxJS
  state/albaranes.service.ts búsqueda de albaranes y líneas RxJS
  shared/alert/ shared/toast.ts shared/stepper/
  features/seleccion/        pantalla previa: pestañas albarán / catálogo;
                             albaranes en tabla + paginador (5/10 filas)
  features/pasos/step-*      los 4 pasos
  features/preview/          vista previa + drag & drop
  features/conexion/         panel "Conexión con el ERP"
```

---

## 8. Comandos

```bash
cd frontend
npm start        # dev server (ng serve)
npm run build    # producción
npm test         # vitest — debe dar 56/56
```

---

## 9. Registro de avances

Notas de las últimas sesiones (lo más reciente arriba), por si se pierde el hilo:

- **Implementado `PLAN-PLANTILLAS.md`** — seis plantillas fijas en
  `core/data/plantillas.ts` (30×30, 33×30, 30×20, 40×30, 80×60 y
  100×148 → 148×100 H); `Estado` pasa a tener `plantillaId`, `ancho`, `alto`,
  `orientacion`, `visibles`, `ordenOriginal`, `lote`, `marca` y `uds`, y ya no
  usa `sizeId`/`landscape`. `compose` filtra por `visibles` y añade el bloque
  `lote`; `svg` respeta `align` por campo; ZPL no genera `^GFA`. Step 2 son 6
  tarjetas, paso 1 tiene Lote y oculta extra/logo, y la selección entra en
  catálogo sin pedir `/albaranes`. `<app-conexion/>` restaurado. Detalle y
  decisiones en `PLAN-PLANTILLAS.md`. Verificado: 56/56 tests, typecheck app y
  spec, build sin avisos de presupuesto.
- **Eliminados Marca, Lote y Unidades por caja del frontend** — se han quitado
  del formulario, del estado, de los bloques de la etiqueta y de la capa de
  datos. Decisión cerrada: **no tocar `backend-java`** (sigue enviando `uds` y
  `lote`, el front los ignora). `LineaAlbaran` conserva ambos campos y la lista
  de líneas mantiene el tag informativo `uds/caja`. Detalle completo, incluido
  cómo se deduce el tipo de código y de dónde sale el código de barras:
  `CONTEXTO-ELIMINACION-CAMPOS.md`. Verificado: 44/44 tests, build y typecheck.
  De paso se restauró `<app-conexion/>` en `app.html`, que se había perdido en
  cambios sin commitear.
- **Listado de albaranes en tabla + paginador (5/10 filas)** — antes era una
  lista de botones en una sola línea. Ficheros:
  - `features/seleccion/seleccion.html`: `<table class="alb-tabla">` (Albarán,
    Proveedor, Fecha, Total) con filas clicables/accesibles (`tabindex`,
    `(keydown.enter)`) y un `.pag` (rango "X–Y de N", `<select>` 5/10,
    Ant./Sig., "página / total").
  - `features/seleccion/seleccion.ts`: signals `pagina` y `porPagina` (10 por
    defecto) + `computed` `paginas`, `paginaActiva` (recorte al rango),
    `albaranesPagina`, `rangoTexto`; `irPagina()`, `onPorPagina()`; la página
    se resetea al buscar (`onQAlbaran`). Paginación **en cliente** sobre el
    array de la última respuesta (`limit=50`); `verLineas()` sigue encontrando
    la cabecera en `state().albaranes`.
  - `features/seleccion/seleccion.css`: estilos de tabla y paginador; en
    `≤540px` se ocultan Fecha y Total. Se recortó para no pasar de 4kB (ver
    error 13).
  - Tests: 2 nuevos en `seleccion.spec.ts` (10→2 al pasar de página; cambio a
    5 filas → 3 páginas).
- **Artículos sin código de barras → Code 39 con la referencia** — el backend
  (`AlbaranService.codigosBarrasDe`) ya lee `artcodbar.codbar_acb` (activa `='S'`,
  menor `cantidad_acb`); si no hay fila, llega `code` vacío. Entonces:
  - `EtiquetaStore.elegirArticulo` (`state/etiqueta.store.ts`): si `code` viene
    vacío, usa `ref` como código y fuerza `sym:'code39'`. Es el único punto por
    el que pasan catálogo (`CatalogoService` → `elegirArticulo`) y líneas de
    albarán (`elegirLinea` → `elegirArticulo`).
  - Tests: `app.spec.ts` (artículo sin código) y `seleccion.spec.ts` (línea sin
    código).
- **Backend `backend-java/`** (ajeno al refactor, sin cargar en git): confirma
  que el código de barras sale de `artcodbar`, no de `ARTICULOS.ART_CODIGOEAN`.
