package com.prueba;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Sonda de solo lectura contra el ERP Cosmos / CTSQL.
 *
 * <p>Comprueba qué sintaxis admite el motor antes de escribir el servicio:
 * TOP/LIMIT, LIKE, LEFT JOIN con alias, GROUP BY y el contenido de las
 * tablas albprov, lalbprov, articulos y artcodbar.
 *
 * <p>Ejecución (desde backend-java/):
 * <pre>
 *   mvn -q package -DskipTests
 *   java -cp target/classes;libs/ctsql-driver-4.0.3.jar com.prueba.Probe
 * </pre>
 */
public final class Probe {

    private static final String DB_DRIVER = "com.base100.jdbc.CtsqlJdbcDriver";
    private static final String DB_URL =
            "jdbc:ctsql://10.1.1.16:5555/empres01;DBPATH=d:\\datos\\clientes\\abc";
    private static final String DB_USER = "dspges";
    private static final String DB_PASSWD = "DspGes#2017";

    private Probe() {
    }

    public static void main(String[] args) {
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] Driver no encontrado: " + DB_DRIVER);
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWD)) {
            System.out.println("[OK] Conexion establecida\n");

            prueba(conn, "albprov: LIKE solo sobre CHAR",
                    "SELECT numero_alp, albaran_alp, proveed_alp, fecha_alp, almacen_alp, total_alp "
                            + "FROM albprov "
                            + "WHERE albaran_alp LIKE '%A%' OR proveed_alp LIKE '%A%' "
                            + "ORDER BY fecha_alp DESC, numero_alp DESC LIMIT 5");

            prueba(conn, "albprov: LIKE + numero exacto",
                    "SELECT numero_alp, albaran_alp, proveed_alp, fecha_alp, almacen_alp, total_alp "
                            + "FROM albprov "
                            + "WHERE albaran_alp LIKE '%A%' OR proveed_alp LIKE '%A%' OR numero_alp = 310 "
                            + "ORDER BY fecha_alp DESC, numero_alp DESC LIMIT 5");

            prueba(conn, "albprov: LIMIT como alternativa a TOP",
                    "SELECT numero_alp, albaran_alp, proveed_alp, fecha_alp, almacen_alp, total_alp "
                            + "FROM albprov ORDER BY fecha_alp DESC, numero_alp DESC LIMIT 5");

            prueba(conn, "articulos: contenido",
                    "SELECT codigo_art, descrip_art, unidad_art FROM articulos LIMIT 5");

            prueba(conn, "articulos: conteo",
                    "SELECT COUNT(*) AS cuantos FROM articulos");

            prueba(conn, "articulos: LIKE por codigo",
                    "SELECT codigo_art, descrip_art FROM articulos "
                            + "WHERE codigo_art LIKE '%5005%' LIMIT 5");

            prueba(conn, "articulos: LIKE por descripcion",
                    "SELECT codigo_art, descrip_art FROM articulos "
                            + "WHERE descrip_art LIKE '%PLUMERO%' LIMIT 5");

            prueba(conn, "lalbprov: lineas de un albaran con lineas",
                    "SELECT linea_lap, articulo_lap, descrip_lap, cantidad_lap, refer_lap, "
                            + "       facuni_lap, factor_lap, almacen_lap, color_lap "
                            + "FROM lalbprov WHERE numero_lap = 310 ORDER BY linea_lap");

            prueba(conn, "CRUCE POR COMA: lalbprov + articulos",
                    "SELECT lalbprov.linea_lap, lalbprov.articulo_lap, lalbprov.descrip_lap, "
                            + "       lalbprov.cantidad_lap, lalbprov.facuni_lap, "
                            + "       articulos.descrip_art, articulos.unidad_art "
                            + "FROM lalbprov, articulos "
                            + "WHERE articulos.codigo_art = lalbprov.articulo_lap "
                            + "  AND lalbprov.numero_lap = 310 "
                            + "ORDER BY lalbprov.linea_lap");

            prueba(conn, "CRUCE POR COMA: lalbprov + articulos + artcodbar",
                    "SELECT lalbprov.linea_lap, lalbprov.articulo_lap, articulos.descrip_art, "
                            + "       artcodbar.codbar_acb, artcodbar.cantidad_acb "
                            + "FROM lalbprov, articulos, artcodbar "
                            + "WHERE articulos.codigo_art = lalbprov.articulo_lap "
                            + "  AND artcodbar.articulo_acb = lalbprov.articulo_lap "
                            + "  AND lalbprov.numero_lap = 310 "
                            + "ORDER BY lalbprov.linea_lap");

            prueba(conn, "artcodbar: busqueda de EAN por articulo",
                    "SELECT articulo_acb, codbar_acb, cantidad_acb, activo_acb "
                            + "FROM artcodbar WHERE articulo_acb = '500598'");

            prueba(conn, "artcodbar: articulos con 2 codigos",
                    "SELECT articulo_acb, codbar_acb, cantidad_acb, activo_acb "
                            + "FROM artcodbar WHERE articulo_acb = '4GS16GA616GA4'");

            prueba(conn, "artcodbar: filas por articulo (GROUP BY)",
                    "SELECT articulo_acb, COUNT(*) AS cuantos "
                            + "FROM artcodbar GROUP BY articulo_acb ORDER BY cuantos DESC");

            prueba(conn, "artcodbar: valores de activo_acb",
                    "SELECT activo_acb, COUNT(*) AS cuantos FROM artcodbar GROUP BY activo_acb");

            prueba(conn, "artcodbar: cuantas con codigo informado",
                    "SELECT COUNT(*) AS cuantos FROM artcodbar WHERE codbar_acb IS NOT NULL");

            prueba(conn, "artcodbar: muestras con codigo",
                    "SELECT articulo_acb, codbar_acb, cantidad_acb, activo_acb "
                            + "FROM artcodbar WHERE codbar_acb IS NOT NULL LIMIT 8");

            prueba(conn, "artcodbar: columnas reales",
                    "SELECT * FROM artcodbar LIMIT 1");

            prueba(conn, "articulos: TODAS las columnas reales",
                    "SELECT * FROM articulos LIMIT 1");

            prueba(conn, "articulos: LIKE con subcadena existente",
                    "SELECT codigo_art, descrip_art FROM articulos "
                            + "WHERE descrip_art LIKE '%Marco%' LIMIT 5");

            prueba(conn, "articulos: LIKE prefijo",
                    "SELECT codigo_art, descrip_art FROM articulos "
                            + "WHERE codigo_art LIKE '0001%' LIMIT 5");

            prueba(conn, "articulos: LIKE en medio",
                    "SELECT codigo_art, descrip_art FROM articulos "
                            + "WHERE codigo_art LIKE '%0001%' LIMIT 5");

            prueba(conn, "albprov: una fecha de ejemplo",
                    "SELECT numero_alp, fecha_alp, fecrec_alp FROM albprov LIMIT 3");

            prueba(conn, "artcodbar: TODOS los codbar_acb no nulos",
                    "SELECT articulo_acb, codbar_acb, cantidad_acb FROM artcodbar "
                            + "WHERE codbar_acb IS NOT NULL");

            prueba(conn, "lalbprov: facuni/factor (agrupados)",
                    "SELECT facuni_lap, factor_lap, COUNT(*) AS n "
                            + "FROM lalbprov GROUP BY facuni_lap, factor_lap ORDER BY n DESC LIMIT 15");

            prueba(conn, "articulos: factor_art / desfac_art / unidad_art",
                    "SELECT codigo_art, factor_art, desfac_art, unidad_art, desuni_art "
                            + "FROM articulos WHERE factor_art > 1 LIMIT 8");

            prueba(conn, "articulos: desuni_art frecuentes",
                    "SELECT desuni_art, COUNT(*) AS n FROM articulos "
                            + "GROUP BY desuni_art ORDER BY n DESC LIMIT 10");

            fecha(conn);

            prueba(conn, "articulos: IN con lista",
                    "SELECT codigo_art, descrip_art FROM articulos "
                            + "WHERE codigo_art IN ('0001-0AR', 'FOLIO', 'NO-EXISTE')");

            prueba(conn, "articulos: OR encadenados",
                    "SELECT codigo_art, descrip_art FROM articulos "
                            + "WHERE codigo_art = '0001-0AR' OR codigo_art = 'FOLIO'");

            prueba(conn, "artcodbar: IN con lista",
                    "SELECT articulo_acb, codbar_acb FROM artcodbar "
                            + "WHERE articulo_acb IN ('FOLIO', '4BMM---ENJOYCOR')");

            prueba(conn, "lalbprov: IN de numeros de albaran",
                    "SELECT numero_lap, linea_lap, articulo_lap FROM lalbprov "
                            + "WHERE numero_lap IN (310, 616) ORDER BY numero_lap, linea_lap");

            prueba(conn, "lalbprov: albaran sin lineas (616)",
                    "SELECT linea_lap, articulo_lap FROM lalbprov WHERE numero_lap = 616");

            prueba(conn, "lalbprov: conteo total",
                    "SELECT COUNT(*) AS n FROM lalbprov");

        } catch (SQLException e) {
            System.err.println("[ERROR] Sin conexion: " + e.getMessage());
        }
    }

    /** Compara getString y getDate sobre columnas DATE. */
    private static void fecha(Connection conn) {
        System.out.println("--- fechas: getString vs getDate");
        String sql = "SELECT numero_alp, fecha_alp, fecrec_alp FROM albprov LIMIT 3";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                java.sql.Date d = rs.getDate(2);
                System.out.println("    numero=" + rs.getString(1)
                        + " | getString=" + rs.getString(2)
                        + " | getDate=" + (d == null ? "<null>" : d.toString())
                        + " | recv getString=" + rs.getString(3));
            }
            System.out.println("    [OK]\n");
        } catch (SQLException e) {
            System.out.println("    [FALLO] " + e.getMessage() + "\n");
        }
    }

    private static void prueba(Connection conn, String titulo, String sql) {
        System.out.println("--- " + titulo);
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            StringBuilder cab = new StringBuilder("    cols: ");
            for (int i = 1; i <= cols; i++) {
                cab.append(md.getColumnLabel(i)).append("[").append(md.getColumnTypeName(i)).append("]")
                        .append(i < cols ? " | " : "");
            }
            System.out.println(cab);
            int filas = 0;
            while (rs.next() && filas < 100) {
                StringBuilder f = new StringBuilder("    ");
                for (int i = 1; i <= cols; i++) {
                    String v = rs.getString(i);
                    f.append(v == null ? "<null>" : v.trim());
                    f.append(i < cols ? " | " : "");
                }
                System.out.println(f);
                filas++;
            }
            int total = filas;
            while (rs.next()) {
                total++;
            }
            System.out.println("    [OK] " + total + " fila(s)\n");
        } catch (SQLException e) {
            System.out.println("    [FALLO] " + e.getMessage() + "\n");
        }
    }
}
