package apuntes.teoria;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.time.LocalDate;

/*
 * ==========================================================================
 *  TEORÍA 5 · Transacciones
 * ==========================================================================
 *  Transacción: conjunto de sentencias como unidad ATÓMICA e indivisible.
 *  O se completan todas (COMMIT) o ninguna tiene efecto (ROLLBACK).
 *
 *  ACID
 *   Atomicidad    todo o nada
 *   Consistencia  de un estado válido a otro válido
 *   Aislamiento   las transacciones concurrentes no se interfieren
 *   Durabilidad   lo confirmado persiste aunque se caiga el sistema
 *
 *  Por defecto autoCommit = true: cada sentencia se confirma sola.
 *    con.setAutoCommit(false)  -> modo manual (empieza la transacción)
 *    con.commit()              -> confirmar
 *    con.rollback()            -> deshacer (siempre en el catch)
 *    con.setSavepoint() / rollback(savepoint) -> deshacer solo hasta un punto
 *
 *  Ejemplo: crear el grupo "Gimnasio" y un contacto con un email que YA existe.
 *  El segundo INSERT falla (UNIQUE) -> rollback -> el grupo tampoco se crea.
 * ==========================================================================
 */
public class T5_Transacciones {

    public static void main(String[] args) {
        try (Connection con = Conexion.abrir()) {
            System.out.println("Grupos antes: " + contarGrupos(con));

            con.setAutoCommit(false);                                    // empieza
            try (PreparedStatement psGrupo = con.prepareStatement(
                         "INSERT INTO grupo (nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psContacto = con.prepareStatement(
                         "INSERT INTO contacto (nombre, email, fecha_alta, grupo_id) VALUES (?, ?, ?, ?)")) {

                psGrupo.setString(1, "Gimnasio");
                psGrupo.executeUpdate();
                int idGrupo;
                try (ResultSet k = psGrupo.getGeneratedKeys()) {
                    k.next();
                    idGrupo = k.getInt(1);
                }
                System.out.println("1) Grupo Gimnasio insertado (id " + idGrupo + "), aún SIN confirmar");

                psContacto.setString(1, "Ana Repetida");
                psContacto.setString(2, "ana@mail.com");                  // ya existe -> UNIQUE falla
                psContacto.setDate(3, Date.valueOf(LocalDate.now()));
                psContacto.setInt(4, idGrupo);
                psContacto.executeUpdate();                               // aquí salta la excepción

                con.commit();
                System.out.println("Confirmado (no debería llegar aquí)");

            } catch (SQLException e) {
                System.out.println("2) Falló el contacto: " + e.getClass().getSimpleName());
                con.rollback();                                           // deshace TAMBIÉN el grupo
                System.out.println("3) ROLLBACK hecho");
            } finally {
                con.setAutoCommit(true);
            }

            System.out.println("Grupos después: " + contarGrupos(con) + "  <- igual que antes: Gimnasio no existe");

            // ---------- Savepoint ----------
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement("INSERT INTO grupo (nombre) VALUES (?)")) {
                ps.setString(1, "TempA");
                ps.executeUpdate();
                Savepoint punto = con.setSavepoint();
                ps.setString(1, "TempB");
                ps.executeUpdate();
                con.rollback(punto);                     // deshace solo TempB
                System.out.println("\nSavepoint: TempA se queda, TempB se deshace. Grupos: " + contarGrupos(con));
                con.rollback();                          // y ahora deshacemos todo para dejarlo limpio
            } finally {
                con.setAutoCommit(true);
            }
            System.out.println("Tras rollback total: " + contarGrupos(con));

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static int contarGrupos(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM grupo")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
