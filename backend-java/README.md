# Backend Java — Plataforma de Etiquetas

API REST en solo lectura sobre el ERP **Cosmos / CTSQL (BASE100)** para la
plataforma de etiquetas: lista los albaranes de proveedor (`albprov`), sus
líneas (`lalbprov`) con el artículo (`articulos`) y su código de barras
(`artcodbar`), y devuelve la forma exacta que consume el frontend para rellenar
los campos de la etiqueta sin teclearlos.

Es una copia de la base de `C:\demo_pda\backend-Java\api-server` (mismo pom,
mismo driver JDBC, mismo CORS, mismos errores `{"detail": ...}`), adaptada a
estas tablas.

- **Puerto:** 8200
- **Stack:** Spring Boot 3.5.16 · Java 21 · driver `libs/ctsql-driver-4.0.3.jar`
- **Solo lectura:** la API no ejecuta ningún `INSERT`/`UPDATE`/`DELETE`.

---

## Cómo ejecutarla

```bash
cd backend-java
JAVA_HOME="C:/Java/jdk-21" mvn package
java -jar target/etiquetas-api-1.0.0.jar
```

(`mvn spring-boot:run` también vale; `mvn exec:java` **no**, porque no añade
al classpath los drivers de `scope=system`.)

Prueba rápida:

```bash
curl localhost:8200/health
curl "localhost:8200/albaranes?limit=5"
curl "localhost:8200/albaranes/310/lineas"
```

---

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/health` | 200 `{"status":"ok"}` si conecta con el ERP · 503 si no |
| GET | `/albaranes?q=&limit=50` | Cabeceras de albarán, del más reciente al más antiguo |
| GET | `/albaranes/{numero}/lineas` | Líneas ya enriquecidas con artículo y código de barras |
| GET | `/articulos?q=&limit=8` | Buscador del paso 1 (pistola o texto) |
| GET | `/articulos/{ref}` | Artículo por código |

Errores: `{"detail": "..."}` — 404 si no existe el albarán/artículo, 400 si un
parámetro no es válido o supera su límite, 500 si falla el ERP.

### `GET /albaranes?q=`

`q` filtra por n.º de albarán (`numero_alp`, igualdad exacta si es numérico),
n.º de albarán del proveedor, proveedor u observaciones.

```json
[{"numero": 310, "albaran": "593616", "proveedor": "206",
  "fecha": "2026-11-07", "recepcion": "2026-01-07", "almacen": "1",
  "total": 981.34, "observaciones": ""}]
```

### `GET /albaranes/{numero}/lineas`

Cada línea es un objeto con los campos de la etiqueta listos para
`EtiquetaStore.elegirArticulo()`:

```json
{"linea": 1, "articulo": "6-10-4+4SC",
 "ref": "6-10-4+4SC", "desc": "Vidrio 6-10-4+4 Silence, ...",
 "code": "", "uds": "", "lote": "", "extra": "",
 "cantidad": 5.6, "almacen": "1", "color": ""}
```

### `GET /articulos?q=`

Si `q` es un código de barras se resuelve primero por `artcodbar` (pistola);
si no, `LIKE` sobre código y descripción. Devuelve `{"ref","desc","code"}`.

---

## Cómo se mapean las columnas

| Campo de la etiqueta | Columna | Nota |
|---|---|---|
| `ref` | `lalbprov.articulo_lap` → `articulos.codigo_art` | si el albarán lo trae vacío, `refer_lap` |
| `desc` | `lalbprov.descrip_lap` → `articulos.descrip_art` | manda la descripción de la línea |
| `code` | `artcodbar.codbar_acb` | vacío si el artículo no tiene fila |
| `uds` | `lalbprov.factor_lap` | solo si convierte más de 1 a 1; `facuni_lap` es la etiqueta de la medida (`'u'`), no una cantidad |
| `lote` | — | siempre vacío: es de cada impresión, lo escribe el operario |
| `extra` | — | idem |
| `marca` | — | no hay columna; no se rellena (por ahora) |
| proveedor | `albprov.proveed_alp` | solo el código: no hay tabla de proveedores todavía |

Si un artículo no tiene `codbar_acb`, `code` llega vacío: en el frontend los
campos quedan editables para que el operario teclee el código.

---

## Restricciones del driver CTSQL (comprobadas contra la base real)

El driver 4.0.3 es de ~2002 y no admite SQL moderno. Todo esto se verificó con
consultas de solo lectura antes de programar el servicio:

| Sí | No |
|---|---|
| `LIMIT n` | `TOP n` |
| `LIKE` sobre columnas CHAR | `LIKE` sobre INTEGER/DECIMAL (`Wildcards not allowed for non-character types`) |
| `IN ('a','b')` | `JOIN` y alias de tabla (`Table name ... not declared in the FROM clause`) |
| `GROUP BY`, `ORDER BY`, `COUNT(*)` | `CAST(...)` |
| `=` sobre CHAR relleno (no hace falta `RTRIM`) | parámetros con `?` (`PreparedStatement`) |

Por eso:

- **Sin JOIN**: cada consulta abre su conexión y los cruces se hacen en memoria
  con `IN` (`lalbprov` → `articulos` → `artcodbar`).
- **Sin `PreparedStatement`**: los literales se escapan doblando comillas
  (`escapeSql`). El número de albarán solo se interpola si son todo dígitos.
- **Una consulta a la vez por conexión** y la conexión se cierra antes de abrir
  la siguiente: el driver se comporta mal si hay un `ResultSet` abierto mientras
  se conecta otra vez.
- `java.util.Properties` se come la barra invertida: en `application.properties`
  la `DBPATH` lleva `\\datos\\clientes\\abc`.

También se corrigió la decodificación: el driver devuelve los acentos bien, pero
los caracteres propios de Windows-1252 (`€`, comillas, rayas) llegan como
controles C1 (U+0080…U+009F). `AlbaranService.cp1252()` los traduce.

### Configuración

Todo lo de conexión está en `src/main/resources/application.properties`:

```properties
server.port=8200
erp.driver=com.base100.jdbc.CtsqlJdbcDriver
erp.url=jdbc:ctsql://10.1.1.16:5555/empres01;DBPATH=d:\\datos\\clientes\\abc
erp.user=dspges
erp.password=...
```

---

## Estructura

```
backend-java/
├── pom.xml                         Spring Boot 3.5.16, Java 21, driver system
├── libs/ctsql-driver-4.0.3.jar     driver JDBC local (scope=system)
└── src/main/
    ├── resources/application.properties
    └── java/com/prueba/
        ├── ApiServerApplication.java
        ├── Probe.java                  sonda de sintaxis (solo lectura)
        ├── config/CorsConfig.java      CORS abierto para el frontend
        ├── controller/
        │   ├── HealthController.java   GET /health
        │   ├── AlbaranController.java  GET /albaranes, /albaranes/{n}/lineas
        │   └── ArticuloController.java GET /articulos, /articulos/{ref}
        ├── service/AlbaranService.java JDBC + mapeo (el núcleo)
        ├── model/                      Albaran, LineaAlbaran, ArticuloEtiqueta
        └── exception/                  ApiExceptionHandler + 404
```

### `Probe.java`

Sonda que comprueba qué sintaxis admite el motor y qué datos hay (columnas
reales, `activo_acb`, formatos de fecha). Útil si se toca una consulta nueva:

```bash
mvn -q package -DskipTests
java -cp target/classes;libs/ctsql-driver-4.0.3.jar com.prueba.Probe
```

---

## Pendiente

- Tabla de proveedores (mostrar nombre en vez del código) y columna de marca.
- Confirmar con el cliente que `factor_lap` es realmente "unidades por caja"
  (hoy es lo que llena `uds`; si no lo es, se cambia en `udsDe`).
- `artcodbar` en esta base trae texto descriptivo (`"Folio"`), no EAN: si el ERP
  real guarda EANs ahí, no hay que tocar nada — si no, hay que localizar la
  columna de verdad.
- Autenticación Bearer opcional (paridad con `backend/route.ts`), si se quiere.
