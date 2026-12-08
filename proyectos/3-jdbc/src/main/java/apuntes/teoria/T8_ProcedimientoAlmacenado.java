package apuntes.teoria;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

/*
 * ==========================================================================
 *  TEORÍA 8 · Procedimientos almacenados: CallableStatement
 * ==========================================================================
 *  Un procedimiento almacenado es código SQL guardado EN la base de datos.
 *  Se llama con CallableStatement y la sintaxis  {call nombre(?, ?)}
 *
 *   Parámetro IN   -> setString / setInt ...   (como en PreparedStatement)
 *   Parámetro OUT  -> registerOutParameter(posición, Types.XXX) ANTES de ejecutar,
 *                     y getInt / getString ... DESPUÉS de execute()
 *
 *  El procedimiento contar_por_grupo está en sql/schema.sql.
 * ==========================================================================
 */
public class T8_ProcedimientoAlmacenado {

    public static void main(String[] args) {
        try (Connection con = Conexion.abrir();
             CallableStatement cs = con.prepareCall("{call contar_por_grupo(?, ?)}")) {

            for (String grupo : new String[]{"Clase", "Familia", "Trabajo", "Inventado"}) {
                cs.setString(1, grupo);                         // IN
                cs.registerOutParameter(2, Types.INTEGER);      // OUT
                cs.execute();
                System.out.println(grupo + ": " + cs.getInt(2) + " contactos");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
