package apuntes.teoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

/*
 * ==========================================================================
 *  TEORÍA 3 · ResultSet: leer filas, navegar y metadatos
 * ==========================================================================
 *  El ResultSet es el resultado de un SELECT. Tiene un CURSOR que empieza
 *  ANTES de la primera fila: hay que llamar a next() para llegar a ella.
 *  next() devuelve false cuando no hay más filas.
 *
 *  Leer columnas: por NOMBRE (legible) rs.getString("nombre")
 *                 o por ÍNDICE desde 1 (más rápido) rs.getString(2)
 *  getInt, getString, getDouble, getDate, getBoolean, getObject...
 *  NULL: getInt devuelve 0 -> usar rs.wasNull() justo después.
 *
 *  TIPOS (segundo y tercer parámetro de prepareStatement):
 *   TYPE_FORWARD_ONLY        solo next() (por defecto, el más eficiente)
 *   TYPE_SCROLL_INSENSITIVE  moverse libremente; no ve cambios de otros
 *   TYPE_SCROLL_SENSITIVE    moverse libremente; ve cambios de otros
 *   CONCUR_READ_ONLY         solo lectura (por defecto)
 *   CONCUR_UPDATABLE         modificar filas desde el ResultSet (updateXxx + updateRow)
 *  Desplazables: previous(), first(), last(), absolute(n), relative(n), getRow()
 *
 *  getMetaData(): estructura del resultado (nº columnas, nombres, tipos) sin
 *  conocerla de antemano. Útil para exportadores genéricos (p. ej. a CSV).
 * ==========================================================================
 */
public class T3_ResultSet {

    public static void main(String[] args) {
        String sql = "SELECT id, nombre, email, fecha_alta, grupo_id FROM contacto ORDER BY id";

        try (Connection con = Conexion.abrir()) {

            // ---------- 1. Recorrido normal (forward only) ----------
            System.out.println("== Recorrido con next() ==");
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt(1);                          // por índice
                    String nombre = rs.getString("nombre");         // por nombre
                    int grupo = rs.getInt("grupo_id");
                    String textoGrupo = rs.wasNull() ? "NULL" : String.valueOf(grupo);
                    System.out.println(id + " " + nombre + " -> grupo_id " + textoGrupo);
                }
            }

            // ---------- 2. ResultSet desplazable ----------
            System.out.println("\n== Desplazable (TYPE_SCROLL_INSENSITIVE) ==");
            try (PreparedStatement ps = con.prepareStatement(sql,
                    ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                 ResultSet rs = ps.executeQuery()) {
                rs.last();
                System.out.println("last()        -> fila " + rs.getRow() + ": " + rs.getString("nombre") + " (= total de filas)");
                rs.absolute(2);
                System.out.println("absolute(2)   -> " + rs.getString("nombre"));
                rs.previous();
                System.out.println("previous()    -> " + rs.getString("nombre"));
                rs.relative(2);
                System.out.println("relative(2)   -> " + rs.getString("nombre"));
                rs.first();
                System.out.println("first()       -> " + rs.getString("nombre"));
            }

            // ---------- 3. Metadatos: imprimir CUALQUIER consulta como tabla ----------
            System.out.println("\n== ResultSetMetaData ==");
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int columnas = md.getColumnCount();
                for (int i = 1; i <= columnas; i++) {
                    System.out.println("Columna " + i + ": " + md.getColumnLabel(i)
                            + " (" + md.getColumnTypeName(i) + ")");
                }
                // Exportador genérico a CSV: no sabe qué columnas hay
                System.out.println("\nComo CSV:");
                while (rs.next()) {
                    StringBuilder linea = new StringBuilder();
                    for (int i = 1; i <= columnas; i++) {
                        if (i > 1) linea.append(';');
                        linea.append(rs.getString(i));
                    }
                    System.out.println(linea);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
