package apuntes.teoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/*
 * ==========================================================================
 *  TEORÍA 2 · Statement vs PreparedStatement  (y la INYECCIÓN SQL)
 * ==========================================================================
 *  Statement: SQL fijo, sin parámetros. Sin precompilación y VULNERABLE a
 *  inyección SQL si concatenas datos. Uso desaconsejado (solo DDL o SQL fijo).
 *     executeQuery(sql)  -> SELECT, devuelve ResultSet
 *     executeUpdate(sql) -> INSERT/UPDATE/DELETE (y DDL), devuelve filas afectadas
 *     execute(sql)       -> cualquiera; true si devuelve ResultSet, false si recuento
 *
 *  PreparedStatement: SQL con marcadores ?  -> OBLIGATORIO con datos variables.
 *   - Seguridad: los valores viajan SEPARADOS del SQL; se tratan como datos,
 *     nunca como código. Imposible inyectar.
 *   - Rendimiento: se precompila y se reutiliza el plan de ejecución.
 *   - Legibilidad: sin concatenar cadenas.
 *   Parámetros por POSICIÓN, empezando en 1; un setter por tipo:
 *     setString, setInt, setDouble, setDate, setBoolean, setNull, setObject...
 * ==========================================================================
 */
public class T2_StatementVsPreparedStatement {

    public static void main(String[] args) {
        // Lo que escribe un "atacante" en el campo nombre de un formulario:
        String entrada = "nadie' OR '1'='1";

        try (Connection con = Conexion.abrir()) {

            // ---------- MAL: concatenar con Statement ----------
            String sqlConcatenado = "SELECT nombre FROM contacto WHERE nombre = '" + entrada + "'";
            System.out.println("SQL que se ejecuta de verdad:\n  " + sqlConcatenado);
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sqlConcatenado)) {
                int n = 0;
                while (rs.next()) n++;
                System.out.println("Con Statement devuelve " + n + " filas  <- ¡TODOS! '1'='1' siempre es cierto\n");
            }

            // ---------- BIEN: PreparedStatement ----------
            try (PreparedStatement ps = con.prepareStatement("SELECT nombre FROM contacto WHERE nombre = ?")) {
                ps.setString(1, entrada);              // se busca un nombre que sea LITERALMENTE ese texto
                try (ResultSet rs = ps.executeQuery()) {
                    int n = 0;
                    while (rs.next()) n++;
                    System.out.println("Con PreparedStatement devuelve " + n + " filas  <- correcto");
                }
            }

            // ---------- execute(): genérico ----------
            try (Statement st = con.createStatement()) {
                boolean hayResultSet = st.execute("SELECT COUNT(*) FROM contacto");
                System.out.println("\nexecute() con un SELECT devuelve " + hayResultSet + " (hay ResultSet)");
                if (hayResultSet) {
                    try (ResultSet rs = st.getResultSet()) {
                        rs.next();
                        System.out.println("COUNT(*) = " + rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
