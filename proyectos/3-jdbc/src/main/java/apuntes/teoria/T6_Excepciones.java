package apuntes.teoria;

import apuntes.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.SQLSyntaxErrorException;
import java.util.Properties;

/*
 * ==========================================================================
 *  TEORÍA 6 · Excepciones en JDBC
 * ==========================================================================
 *  SQLException: base de todos los errores de BD. Es CHECKED (hay que
 *  capturarla o declararla). Datos útiles: getMessage(), getSQLState(), getErrorCode().
 *
 *  Subclases que hay que saber:
 *   SQLSyntaxErrorException                  SQL mal escrito, tabla/columna que no existe
 *                                            -> error de programación
 *   SQLIntegrityConstraintViolationException clave duplicada, FK, NOT NULL, UNIQUE
 *                                            -> capturarla para dar un mensaje al usuario
 *   SQLTimeoutException                      supera el tiempo (ps.setQueryTimeout(seg))
 *   SQLNonTransientConnectionException       no se puede conectar (servidor caído, red...)
 *
 *  Buenas prácticas:
 *   - Capturar primero las específicas y luego SQLException.
 *   - No dejar salir SQLException de la capa DAO (traducirla: ver ContactoDAOJdbc).
 *   - En una transacción, rollback ante cualquier SQLException.
 *   - Cerrar recursos con try-with-resources.
 * ==========================================================================
 */
public class T6_Excepciones {

    public static void main(String[] args) {
        try (Connection con = Conexion.abrir()) {

            // 1. Error de sintaxis / tabla inexistente
            try (PreparedStatement ps = con.prepareStatement("SELECT * FROM tabla_que_no_existe")) {
                ps.executeQuery();
            } catch (SQLSyntaxErrorException e) {
                mostrar("SQLSyntaxErrorException", e);
            }

            // 2. Restricción UNIQUE (email repetido)
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO contacto (nombre, email, fecha_alta) VALUES ('X', 'ana@mail.com', CURRENT_DATE)")) {
                ps.executeUpdate();
            } catch (SQLIntegrityConstraintViolationException e) {
                mostrar("SQLIntegrityConstraintViolationException (UNIQUE)", e);
            }

            // 3. Clave foránea (grupo que no existe)
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO contacto (nombre, email, fecha_alta, grupo_id) VALUES ('X', 'nuevo@mail.com', CURRENT_DATE, 999)")) {
                ps.executeUpdate();
            } catch (SQLIntegrityConstraintViolationException e) {
                mostrar("SQLIntegrityConstraintViolationException (FK)", e);
            }

        } catch (SQLException e) {
            System.out.println("Error general: " + e.getMessage());
        }

        // 4. Credenciales incorrectas
        Properties p = DatabaseConfig.leerPropiedades();
        try (Connection con = DriverManager.getConnection(p.getProperty("db.url"), "dam", "malaclave")) {
            System.out.println("Conectado (no debería): " + con.isValid(1));
        } catch (SQLException e) {
            mostrar(e.getClass().getSimpleName() + " (contraseña mal)", e);
        }
    }

    private static void mostrar(String tipo, SQLException e) {
        System.out.println(tipo);
        System.out.println("   mensaje:   " + e.getMessage());
        System.out.println("   SQLState:  " + e.getSQLState() + "   código: " + e.getErrorCode());
    }
}
