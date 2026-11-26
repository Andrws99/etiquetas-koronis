# Contexto — eliminación de Marca, Lote y Unidades por caja

> Documento de traspaso para otra sesión. Fecha: 2026-10-30.
> Estado: cambios aplicados en `frontend/`; `backend-java/`, `backend/` e
> `index.html` **no se han tocado**.
>
> **Actualización (2026-11-20):** con `PLAN-PLANTILLAS.md` se han restaurado
> `marca`, `meta` (uds) y `lote` en el modelo y en el motor, pero sus bloques
> están filtrados por `visibles` (solo se imprimen barras, lote, ref y desc).
> `lote` ahora es manual del paso 1, no viene del ERP.

---

## 1. Decisión tomada

- **No tocar el backend.** `backend-java/` sigue devolviendo `uds` y `lote` en
  las líneas de albarán, pero el frontend ya no los usa para componer la
  etiqueta.
- La limpieza se hace **solo en el frontend Angular**.
- `LineaAlbaran` conserva `uds` y `lote` porque forman parte del contrato actual
  de la API. `uds` se sigue mostrando como etiqueta informativa en la lista de
  líneas del albarán; no se imprime.
- `index.html` sigue siendo la referencia del prototipo y no se modifica.

---

## 2. Qué se ha eliminado

### Del modelo y del estado

- `core/types.ts`
  - `CampoOrden` ahora es `logo | ref | desc | extra | barcode`.
  - `Articulo` ya no tiene `marca`, `uds` ni `lote`.
  - `Estado` ya no tiene `marca`, `uds` ni `lote`.
  - `LineaAlbaran` mantiene `uds` y `lote` por compatibilidad con el backend.
- `state/etiqueta.store.ts`
  - `ORDEN_INICIAL` = `['logo','ref','desc','extra','barcode']`.
  - `ESTADO_INICIAL` ya no precarga `newmop`, `72` ni `1123B9110526`.
  - `setCampo` ya no tiene la rama especial de `uds`.
  - `elegirArticulo` y `elegirLinea` ya no copian `marca`, `uds` ni `lote`.

### Del formulario y de la impresión

- `features/pasos/step-datos/step-datos.html`: eliminados los inputs de Marca,
  Unidades por caja y Lote.
- `features/pasos/step-datos/article-search/article-search.html`: la nota ya no
  menciona el lote.
- `features/pasos/step-imprimir/step-imprimir.ts`: eliminada la fila “Lote” del
  resumen.
- `features/conexion/conexion.html`: eliminados `marca`, `uds` y `lote` del
  ejemplo de artículo y del texto explicativo.

### Del motor de etiqueta

- `core/label/compose.ts`: eliminado el bloque `marca`, el bloque `meta`
  (“Unidades y lote”), su aviso de ancho y su condición en `fits`.
- `core/label/svg.ts`: `marca` y `meta` ya no se centran.
- `core/label/nombres.ts`: eliminadas las entradas `Marca` y `Unidades y lote`.
- `zpl.ts` no necesitó cambios: consume `compose()`.

### De la capa de datos

- `core/data/normaliza.ts`: ya no devuelve `marca`, `uds` ni `lote`.
- `core/data/mapa-campos.ts`: eliminados los alias de `marca`, `uds` y `lote`.
- `core/data/seed-demo.ts`: eliminados `marca` y `uds` de los artículos demo.
- `core/data/erp.ts`: la búsqueda en demo ya no busca por marca.

### Tests y documentación

- `core/label/label.spec.ts`: estado y orden actualizados; los bloques esperados
  ahora son `ref`, `desc`, `barcode`.
- `features/seleccion/seleccion.spec.ts`: eliminada la comprobación de `st.lote`.
- `README.md`: contrato de ejemplo, tabla de Cosmos, propiedad de datos y
  pendientes actualizados.
- Incidencia encontrada al ejecutar tests: `app.html` había perdido
  `<app-conexion/>` en cambios sin commitear. Se ha restaurado para que el panel
  de conexión vuelva a renderizarse y el test vuelva a pasar.

---

## 3. Cómo se obtiene hoy el código de barras y su tipo

### Backend (`backend-java`, sin cambios)

- `ArticuloEtiqueta` solo expone `ref`, `desc` y `code`. **No expone `sym`**
  (`backend-java/src/main/java/com/prueba/model/ArticuloEtiqueta.java:15-18`).
- El código sale de `ARTCODBAR.codbar_acb`, no de `ARTICULOS.EAN`
  (`AlbaranService.java:499-539`).
- Si un artículo tiene varias filas en `ARTCODBAR`, gana:
  1. la activa (`activo_acb = 'S'`);
  2. entre varias activas, la de menor `cantidad_acb` (unidad antes que caja).
- En búsqueda por pistola se resuelve primero el código exacto contra
  `ARTCODBAR` (`AlbaranService.java:385-431`).

### Frontend: catálogo

- `normalizaArticulo` traduce alias de columna:
  - `code`: `code`, `ean`, `ean13`, `codigo_barras`, `gtin`.
  - `sym`: `sym`, `tipo_codigo`, `simbologia`.
  (`core/data/normaliza.ts:5-14`.)
- Como el backend real no manda `sym`, se deduce por la longitud del código
  (`core/data/normaliza.ts:16-21`):
  - 13 dígitos → `ean13`.
  - 14 dígitos → `itf14`.
  - resto, letras o vacío → `code128`.

### Frontend: línea de albarán

- `elegirLinea` vuelve a deducir el tipo con `deduceSym(code)`
  (`state/etiqueta.store.ts:138-148` y `:226-231`):
  - vacío → `code128`.
  - si el código tiene algún carácter no numérico → `code128`.
  - 13 dígitos → `ean13`.
  - 14 dígitos → `itf14`.
  - cualquier otra longitud numérica → `code128`.
- Después pasa por `elegirArticulo`.

### Frontend: artículo sin código

- Si `code` viene vacío, `elegirArticulo` usa la referencia como código y fuerza
  `code39` (`state/etiqueta.store.ts:112-135`). Esto cubre tanto el catálogo
  como las líneas de albarán.
- `step1Valid` sigue exigiendo un código válido para avanzar
  (`state/etiqueta.store.ts:61-66`).

### Validación, composición e impresión

- En el paso 1, `code` y `sym` son editables salvo que el artículo esté bloqueado
  por el ERP (`step-datos.html:30-45`).
- `pistaCodigo` valida longitud, caracteres de Code 39 y dígito de control
  (`state/etiqueta.store.ts:69-90`).
- `compose` normaliza el código y calcula el dígito de control si falta
  (`core/label/compose.ts:94`; `core/barcode/encode.ts:28-42`).
- `barcode` genera los bits de EAN-13, ITF-14, Code 39 o Code 128
  (`core/barcode/encode.ts:104-109`).
- ZPL usa comandos nativos de la impresora según `sym`: `^BEN`, `^BIN`, `^B3`
  o `^BC` (`core/label/zpl.ts:35-38`).
- La pistola del buscador autoelige la coincidencia exacta
  (`state/catalogo.service.ts:45-47`).

### Resumen

**El tipo de código no viene del ERP en modo API: se deduce en el frontend por
la longitud/forma del código.** El código de barras sí viene del backend, pero
de `ARTCODBAR`, no de `ARTICULOS.EAN`.

---

## 4. Verificación ejecutada

```bash
cd frontend
npx tsc --noEmit -p tsconfig.app.json   # OK
npx tsc --noEmit -p tsconfig.spec.json  # OK
npx ng test --watch=false               # 5 archivos, 44/44 tests
npx ng build                            # OK, 237,53 kB
```

- Los avisos de `HTMLCanvasElement.getContext()` y `window.scrollTo()` en los
  tests son de jsdom y ya existían.
- `npx ng build` terminó sin errores ni avisos de presupuesto.

---

## 5. Pendiente / notas para la siguiente sesión

1. **Prueba visual en navegador** (`npm start`): comprobar que el paso 1 muestra
   solo Referencia, Descripción, Texto adicional, Código de barras y Tipo de
   código; que la etiqueta no pinta marca ni “Unidades y lote”; y que el resumen
   de impresión ya no muestra Lote.
2. **Decisión cerrada:** no tocar `backend-java`. Si más adelante se quiere
   limpiar el contrato, habría que quitar `uds`/`lote` de `LineaAlbaran`, del
   `AlbaranService` y del tag informativo de `seleccion.html`.
3. **No tocar `index.html`**: sigue teniendo los campos antiguos porque es la
   referencia del prototipo, no la aplicación Angular.
4. El tag `{{ l.uds }} uds/caja` de la lista de líneas se ha mantenido a
   propósito como información de recepción, no como dato de etiqueta.
5. Si se añade un campo nuevo a `CampoOrden`, hay que actualizar a la vez:
   `types.ts`, `ORDEN_INICIAL`, `NOMBRE`, `compose`, `svg` y los tests de
   `label.spec.ts` (el `Estado` es exhaustivo).
