package apuntes.teoria;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/*
 * ==========================================================================
 *  TEORÍA 4 · INSERT (con clave generada), UPDATE, DELETE y DDL
 * ==========================================================================
 *  executeUpdate() devuelve el NÚMERO DE FILAS afectadas:
 *   INSERT -> normalmente 1
 *   UPDATE/DELETE -> cuántas cambiaron (0 = el WHERE no encontró ninguna)
 *  ¡Siempre WHERE en UPDATE y DELETE! Sin él afectan a TODA la tabla.
 *  Alternativa al DELETE físico: DELETE lógico (UPDATE ... SET activo = false).
 *
 *  Clave generada (AUTO_INCREMENT):
 *   con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
 *   ps.getGeneratedKeys()  -> ResultSet con el id nuevo
 *
 *  DDL (CREATE, ALTER, DROP): con Statement.execute() o executeUpdate().
 *  No se usa PreparedStatement ni ResultSet para DDL.
 *
 *  SQL: DDL (estructura) · DML (datos: SELECT/INSERT/UPDATE/DELETE)
 *       DCL (permisos: GRANT/REVOKE) · TCL (transacciones: COMMIT/ROLLBACK/SAVEPOINT)
 *
 *  (Este ejemplo deja la BD como estaba: borra lo que crea.)
 * ==========================================================================
 */
public class T4_InsertUpdateDeleteDDL {

    public static void main(String[] args) {
        try (Connection con = Conexion.abrir()) {

            // ---------- INSERT recuperando el id ----------
            int idNuevo;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO contacto (nombre, email, fecha_alta, grupo_id) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "Prueba Temporal");
                ps.setString(2, "temporal@mail.com");
                ps.setDate(3, Date.valueOf(LocalDate.now()));        // LocalDate -> java.sql.Date
                ps.setNull(4, java.sql.Types.INTEGER);               // sin grupo
                int filas = ps.executeUpdate();
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    claves.next();
                    idNuevo = claves.getInt(1);
                }
                System.out.println("INSERT: " + filas + " fila, id generado = " + idNuevo);
            }

            // ---------- UPDATE ----------
            try (PreparedStatement ps = con.prepareStatement("UPDATE contacto SET nombre = ? WHERE id = ?")) {
                ps.setString(1, "Prueba Modificada");
                ps.setInt(2, idNuevo);
                System.out.println("UPDATE id " + idNuevo + ": " + ps.executeUpdate() + " fila(s)");
                ps.setInt(2, 99999);                                 // reutilizar con otro valor
                System.out.println("UPDATE id 99999: " + ps.executeUpdate() + " fila(s)  <- no existe");
            }

            // ---------- DELETE ----------
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM contacto WHERE id = ?")) {
                ps.setInt(1, idNuevo);
                System.out.println("DELETE id " + idNuevo + ": " + ps.executeUpdate() + " fila(s)");
            }

            // ---------- DDL con Statement ----------
            try (Statement st = con.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS prueba_ddl (id INT PRIMARY KEY, texto VARCHAR(20))");
                st.executeUpdate("INSERT INTO prueba_ddl VALUES (1, 'hola')");   // SQL fijo: aquí vale Statement
                st.execute("ALTER TABLE prueba_ddl ADD COLUMN creado DATE");
                st.execute("DROP TABLE prueba_ddl");
                System.out.println("DDL: tabla prueba_ddl creada, modificada y borrada");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
