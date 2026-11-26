package com.prueba.service;

import com.prueba.exception.AlbaranNotFoundException;
import com.prueba.model.Albaran;
import com.prueba.model.ArticuloEtiqueta;
import com.prueba.model.LineaAlbaran;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Acceso al ERP Cosmos / CTSQL (BASE100) en SOLO LECTURA.
 *
 * <p>Restricciones del driver CTSQL 4.0.3, comprobadas experimentalmente
 * contra la base real (ver {@code com.prueba.Probe}):
 *
 * <ul>
 *   <li><b>No admite parámetros con '?'</b>: todo se interpola como literal con
 *       comillas dobladas ({@link #escapeSql(String)}).</li>
 *   <li><b>No admite TOP ni CAST</b> → se usa {@code LIMIT n} y se trunca en Java.</li>
 *   <li><b>No admite JOIN ni alias de tabla</b> ("Table name not declared in the
 *       FROM clause") → los cruces se hacen con varias consultas y un {@code IN},
 *       cruzando en memoria.</li>
 *   <li><b>LIKE solo sobre columnas CHAR</b>: sobre INTEGER/DECIMAL da
 *       "Wildcards not allowed for non-character types" → el número de albarán
 *       se compara en igualdad exacta y solo si es numérico.</li>
 * </ul>
 *
 * <p>Conexión por petición sin pool (CTSQL limita sesiones concurrentes),
 * cerrada con try-with-resources.
 */
@Service
public class AlbaranService {

    private static final String COLS_ALBARAN =
            "numero_alp, albaran_alp, proveed_alp, fecha_alp, fecrec_alp, "
                    + "almacen_alp, total_alp, observ_alp";
    private static final String COLS_LINEA =
            "linea_lap, articulo_lap, descrip_lap, cantidad_lap, refer_lap, "
                    + "facuni_lap, factor_lap, almacen_lap, color_lap";

    /** Tamaño máximo de una lista IN (líneas de un albarán o resultados). */
    private static final int MAX_IN = 200;

    private final String driver;
    private final String url;
    private final String user;
    private final String password;

    public AlbaranService(
            @Value("${erp.driver}") String driver,
            @Value("${erp.url}") String url,
            @Value("${erp.user}") String user,
            @Value("${erp.password}") String password) {
        this.driver = driver;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @PostConstruct
    public void init() {
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el driver JDBC CTSQL: " + driver, e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** El driver no admite '?' → escapado de literales: comillas dobladas. */
    private static String escapeSql(String value) {
        return value == null ? "" : value.replace("'", "''");
    }

    private static String trim(String value) {
        return value == null ? "" : cp1252(value.trim());
    }

    /**
     * El driver devuelve los bytes con acentos bien (ISO-8859-1 comparte los
     * códigos altos con Windows-1252), pero los caracteres propios de 1252 —
     * el euro, comillas y rayas — llegan como controles C1 (U+0080…U+009F).
     * Aquí se traducen a su carácter real.
     */
    private static String cp1252(String v) {
        boolean hay = false;
        for (int i = 0; i < v.length(); i++) {
            char c = v.charAt(i);
            if (c >= 0x80 && c <= 0x9F) {
                hay = true;
                break;
            }
        }
        if (!hay) {
            return v;
        }
        char[] out = v.toCharArray();
        for (int i = 0; i < out.length; i++) {
            char c = out[i];
            if (c >= 0x80 && c <= 0x9F) {
                char m = CP1252[c - 0x80];
                if (m != 0) {
                    out[i] = m;
                }
            }
        }
        return new String(out);
    }

    /** 0x80…0x9F de Windows-1252; 0 = no definido, se deja como está. */
    private static final char[] CP1252 = {
            '€', 0, '‚', 'ƒ', '„', '…', '†', '‡',   // 0x80
            'ˆ', '‰', 'Š', '‹', 'Œ', 0, 'Ž', 0,     // 0x88
            0, '‘', '’', '“', '”', '•', '–', '—',   // 0x90
            '˜', '™', 'š', '›', 'œ', 0, 'ž', 'Ÿ'    // 0x98
    };

    /** Columna DATE a ISO yyyy-MM-dd (getString da '7/11/2026'; getDate es fiable). */
    private static String fecha(ResultSet rs, int col) {
        try {
            java.sql.Date d = rs.getDate(col);
            if (d != null) {
                return d.toLocalDate().toString();
            }
        } catch (SQLException | UnsupportedOperationException ignored) {
            // algún driver antiguo puede no soportar getDate: se parsea el texto
        }
        String texto = trim(raw(rs, col));
        if (texto.isEmpty()) {
            return null;
        }
        try {
            String[] p = texto.split("/");
            if (p.length == 3) {
                int dia = Integer.parseInt(p[0]);
                int mes = Integer.parseInt(p[1]);
                int anio = Integer.parseInt(p[2]);
                if (anio < 100) {
                    anio += 2000;
                }
                return LocalDate.of(anio, mes, dia).toString();
            }
        } catch (RuntimeException ignored) {
            // formato inesperado: se devuelve tal cual
        }
        return texto;
    }

    /** getString defensivo: cualquier tipo a texto recortado. */
    private static String raw(ResultSet rs, int col) {
        try {
            return rs.getString(col);
        } catch (SQLException e) {
            return null;
        }
    }

    private static BigDecimal decimal(ResultSet rs, int col) {
        try {
            return rs.getBigDecimal(col);
        } catch (SQLException e) {
            return null;
        }
    }

    /**
     * Lista IN ('a','b') a partir de códigos ya escapados; null si no queda nada.
     * El driver no admite PreparedStatement, así que las comillas se ponen aquí.
     */
    private static String inClause(Collection<String> escapados) {
        Set<String> uniq = new LinkedHashSet<>(escapados);
        if (uniq.isEmpty() || uniq.size() > MAX_IN) {
            return null;
        }
        List<String> literales = new ArrayList<>(uniq.size());
        for (String v : uniq) {
            literales.add("'" + v + "'");
        }
        return "(" + String.join(",", literales) + ")";
    }

    /**
     * Unidades por caja a partir del factor de conversión de la línea.
     *
     * <p>{@code facuni_lap} es la etiqueta de la medida ('u' = unidades), no una
     * cantidad; lo que convierte es {@code factor_lap}. Si el factor es 1 a 1 no
     * aporta información y se deja vacío para que el operario lo rellene.
     */
    private static String udsDe(BigDecimal factor, String facuni) {
        if (factor != null && factor.compareTo(BigDecimal.ONE) > 0) {
            return factor.stripTrailingZeros().toPlainString();
        }
        String f = trim(facuni);
        if (!f.isEmpty() && f.chars().allMatch(Character::isDigit)) {
            return f;
        }
        return "";
    }

    /** ¿Todo dígitos? (para poder igualar numero_alp, que es INTEGER). */
    private static boolean soloDigitos(String q) {
        return !q.isEmpty() && q.chars().allMatch(Character::isDigit);
    }

    /* ------------------------------------------------------------------ */
    /* Salud                                                              */
    /* ------------------------------------------------------------------ */

    public boolean health() {
        try (Connection conn = connect()) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    /* ------------------------------------------------------------------ */
    /* Albprov                                                            */
    /* ------------------------------------------------------------------ */

    /** Lista de albaranes de proveedor, del más reciente al más antiguo. */
    public List<Albaran> listarAlbaranes(String q, int limite) {
        StringBuilder sql = new StringBuilder("SELECT ").append(COLS_ALBARAN)
                .append(" FROM albprov");

        String texto = q == null ? "" : q.trim();
        if (!texto.isEmpty()) {
            String f = escapeSql(texto);
            sql.append(" WHERE albaran_alp LIKE '%").append(f).append("%'")
                    .append(" OR proveed_alp LIKE '%").append(f).append("%'")
                    .append(" OR observ_alp LIKE '%").append(f).append("%'");
            if (soloDigitos(texto)) {
                // LIKE sobre INTEGER no está permitido: igualdad exacta
                sql.append(" OR numero_alp = ").append(Long.parseLong(texto));
            }
        }
        sql.append(" ORDER BY fecha_alp DESC, numero_alp DESC LIMIT ").append(limite);

        List<Albaran> out = new ArrayList<>();
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {
            while (rs.next()) {
                out.add(new Albaran(
                        rs.getInt(1),
                        trim(raw(rs, 2)),
                        trim(raw(rs, 3)),
                        fecha(rs, 4),
                        fecha(rs, 5),
                        trim(raw(rs, 6)),
                        decimal(rs, 7),
                        trim(raw(rs, 8))));
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los albaranes: " + e.getMessage(), e);
        }
    }

    /** ¿Existe el albarán? (para distinguir 404 de "no tiene líneas"). */
    public boolean existeAlbaran(int numero) {
        String sql = "SELECT numero_alp FROM albprov WHERE numero_alp = " + numero + " LIMIT 1";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar el albarán: " + e.getMessage(), e);
        }
    }

    /**
     * Líneas de un albarán con los datos del artículo y su código de barras.
     *
     * <p>Tres consultas en vez de un JOIN (el driver no los admite):
     * LALBPROV → ARTICULOS (IN de códigos) → ARTCODBAR (IN de códigos),
     * cruzando en memoria.
     */
    public List<LineaAlbaran> listarLineas(int numero) {
        if (!existeAlbaran(numero)) {
            throw new AlbaranNotFoundException("No existe el albarán " + numero);
        }

        String sql = "SELECT " + COLS_LINEA + " FROM lalbprov WHERE numero_lap = "
                + numero + " ORDER BY linea_lap";

        List<LineaAlbaran> out = new ArrayList<>();
        List<String[]> crudas = new ArrayList<>();

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String[] fila = new String[]{
                        String.valueOf(rs.getInt(1)),
                        trim(raw(rs, 2)),
                        trim(raw(rs, 3)),
                        trim(raw(rs, 4)),
                        trim(raw(rs, 5)),
                        trim(raw(rs, 6)),
                        trim(raw(rs, 7)),
                        trim(raw(rs, 8)),
                        trim(raw(rs, 9))
                };
                crudas.add(fila);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar las líneas del albarán: " + e.getMessage(), e);
        }

        if (crudas.isEmpty()) {
            return out;
        }

        Set<String> articulos = new LinkedHashSet<>();
        for (String[] f : crudas) {
            if (!f[1].isEmpty()) {
                articulos.add(escapeSql(f[1]));
            }
        }
        Map<String, String> descripciones = descripcionesDe(articulos);
        Map<String, String> codigos = codigosBarrasDe(articulos);

        for (String[] f : crudas) {
            String articulo = f[1];
            String descLinea = f[2];
            // ref: el código del artículo; si el albarán lo trae vacío, la referencia de la línea
            String ref = !articulo.isEmpty() ? articulo : f[4];
            String desc = !descLinea.isEmpty()
                    ? descLinea
                    : descripciones.getOrDefault(articulo, "");
            out.add(new LineaAlbaran(
                    Integer.valueOf(f[0]),
                    articulo,
                    ref,
                    desc,
                    codigos.getOrDefault(articulo, ""),
                    udsDe(parseDecimal(f[6]), f[5]),
                    "",
                    "",
                    parseDecimal(f[3]),
                    f[7],
                    f[8]));
        }
        return out;
    }

    /* ------------------------------------------------------------------ */
    /* Articulos                                                          */
    /* ------------------------------------------------------------------ */

    /**
     * Buscador del paso 1: si lo que se teclea es un código de barras, se
     * resuelve antes por ARTCODBAR (pistola); si no, LIKE sobre código y
     * descripción.
     */
    public List<ArticuloEtiqueta> buscarArticulos(String q, int limite) {
        String texto = q == null ? "" : q.trim();
        if (texto.isEmpty()) {
            return List.of();
        }
        String f = escapeSql(texto);

        // 1) lectura de pistola: código de barras exacto
        List<ArticuloEtiqueta> out = new ArrayList<>();
        String sqlCodbar = "SELECT articulo_acb FROM artcodbar WHERE codbar_acb = '"
                + f + "' LIMIT 1";
        String refCodbar = null;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlCodbar)) {
            if (rs.next()) {
                refCodbar = trim(raw(rs, 1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar el código de barras: " + e.getMessage(), e);
        }
        // la consulta se cierra antes de abrir la siguiente conexión: el driver
        // no se porta bien con un ResultSet abierto mientras se conecta otra vez
        if (refCodbar != null && !refCodbar.isEmpty()) {
            ArticuloEtiqueta porCodigo = articuloPorRefSilencioso(refCodbar);
            if (porCodigo != null) {
                out.add(porCodigo);
            }
        }

        // 2) búsqueda por referencia o descripción
        String sql = "SELECT codigo_art, descrip_art FROM articulos "
                + "WHERE codigo_art LIKE '%" + f + "%' OR descrip_art LIKE '%" + f + "%' "
                + "ORDER BY codigo_art LIMIT " + limite;
        List<String> refs = new ArrayList<>();
        Map<String, String> desc = new HashMap<>();
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String ref = trim(raw(rs, 1));
                if (out.stream().anyMatch(a -> a.ref().equals(ref))) {
                    continue;
                }
                refs.add(ref);
                desc.put(ref, trim(raw(rs, 2)));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar artículos: " + e.getMessage(), e);
        }

        Map<String, String> codigos = codigosBarrasDe(refs.stream().map(AlbaranService::escapeSql).toList());
        for (String ref : refs) {
            out.add(new ArticuloEtiqueta(ref, desc.getOrDefault(ref, ""), codigos.getOrDefault(ref, "")));
        }
        return out;
    }

    /** Artículo por código de referencia; null si no existe. */
    public ArticuloEtiqueta articuloPorRef(String ref) {
        ArticuloEtiqueta a = articuloPorRefSilencioso(ref);
        if (a == null) {
            throw new AlbaranNotFoundException("No existe el artículo " + ref);
        }
        return a;
    }

    private ArticuloEtiqueta articuloPorRefSilencioso(String ref) {
        String f = escapeSql(ref == null ? "" : ref.trim());
        if (f.isEmpty()) {
            return null;
        }
        String sql = "SELECT codigo_art, descrip_art FROM articulos WHERE codigo_art = '"
                + f + "' LIMIT 1";
        String codigo;
        String descrip;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (!rs.next()) {
                return null;
            }
            codigo = trim(raw(rs, 1));
            descrip = trim(raw(rs, 2));
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar el artículo: " + e.getMessage(), e);
        }
        // consulta cerrada antes de abrir la siguiente conexión
        String code = codigosBarrasDe(List.of(escapeSql(codigo))).getOrDefault(codigo, "");
        return new ArticuloEtiqueta(codigo, descrip, code);
    }

    /* ------------------------------------------------------------------ */
    /* Cruces en memoria (el driver no admite JOIN)                       */
    /* ------------------------------------------------------------------ */

    /** codigo_art -> descrip_art para una lista de códigos. */
    private Map<String, String> descripcionesDe(Collection<String> codigosEscapados) {
        Map<String, String> out = new HashMap<>();
        String in = inClause(codigosEscapados);
        if (in == null) {
            return out;
        }
        String sql = "SELECT codigo_art, descrip_art FROM articulos WHERE codigo_art IN " + in;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                out.put(trim(raw(rs, 1)), trim(raw(rs, 2)));
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar artículos: " + e.getMessage(), e);
        }
    }

    /**
     * articulo -> código de barras (artcodbar.codbar_acb).
     *
     * <p>Un artículo puede tener varias filas: se queda con la activa
     * ({@code activo_acb = 'S'}) y, entre varias, con la de menor
     * {@code cantidad_acb} (la de la unidad frente a la de la caja).
     */
    private Map<String, String> codigosBarrasDe(Collection<String> codigosEscapados) {
        Map<String, String> out = new HashMap<>();
        Map<String, BigDecimal> cantidades = new HashMap<>();
        Map<String, Boolean> activos = new HashMap<>();
        String in = inClause(codigosEscapados);
        if (in == null) {
            return out;
        }
        String sql = "SELECT articulo_acb, codbar_acb, activo_acb, cantidad_acb "
                + "FROM artcodbar WHERE articulo_acb IN " + in;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String articulo = trim(raw(rs, 1));
                String codigo = trim(raw(rs, 2));
                if (articulo.isEmpty() || codigo.isEmpty()) {
                    continue;
                }
                boolean activo = "S".equalsIgnoreCase(trim(raw(rs, 3)));
                BigDecimal cantidad = decimal(rs, 4);

                String codigoActual = out.get(articulo);
                if (codigoActual == null) {
                    poner(out, cantidades, activos, articulo, codigo, activo, cantidad);
                    continue;
                }
                boolean activoActual = Boolean.TRUE.equals(activos.get(articulo));
                BigDecimal cantidadActual = cantidades.get(articulo);
                boolean gana = activo != activoActual
                        ? activo
                        : menor(cantidad, cantidadActual);
                if (gana) {
                    poner(out, cantidades, activos, articulo, codigo, activo, cantidad);
                }
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar códigos de barras: " + e.getMessage(), e);
        }
    }

    private static void poner(Map<String, String> out,
                              Map<String, BigDecimal> cantidades,
                              Map<String, Boolean> activos,
                              String articulo,
                              String codigo,
                              boolean activo,
                              BigDecimal cantidad) {
        out.put(articulo, codigo);
        cantidades.put(articulo, cantidad);
        activos.put(articulo, activo);
    }

    /** ¿nueva cantidad menor que la actual? (null cuenta como mayor). */
    private static boolean menor(BigDecimal nueva, BigDecimal actual) {
        if (nueva == null) {
            return false;
        }
        return actual == null || nueva.compareTo(actual) < 0;
    }

    private static BigDecimal parseDecimal(String texto) {
        if (texto == null || texto.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(texto);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
