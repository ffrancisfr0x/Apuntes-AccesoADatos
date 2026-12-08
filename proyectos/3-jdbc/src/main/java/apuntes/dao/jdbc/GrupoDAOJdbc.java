package apuntes.dao.jdbc;

import apuntes.dao.GrupoDAO;
import apuntes.model.Contacto;
import apuntes.model.Grupo;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/*
 * ==========================================================================
 *  CAPA DAO · GrupoDAO con JDBC  (+ ejemplo de TRANSACCIÓN)
 * ==========================================================================
 *  Mismo patrón que ContactoDAOJdbc. Lo nuevo es crearConPrimerContacto():
 *
 *  TRANSACCIÓN = varias sentencias como una unidad: o TODAS (commit) o NINGUNA
 *  (rollback). Por defecto JDBC tiene autoCommit = true: cada sentencia se
 *  confirma sola. Para agrupar:
 *
 *    con.setAutoCommit(false);     empieza la transacción
 *    ... sentencias con ESA MISMA conexión ...
 *    con.commit();                 todo bien: se confirma
 *    con.rollback();               (en el catch) algo falló: se deshace todo
 *    con.setAutoCommit(true);      (en el finally) dejar la conexión como estaba,
 *                                  importante con pool: se reutiliza
 *
 *  ACID: Atomicidad (todo o nada), Consistencia (de estado válido a válido),
 *        aIslamiento (no se pisan), Durabilidad (lo confirmado no se pierde).
 * ==========================================================================
 */
public class GrupoDAOJdbc implements GrupoDAO {

    private static final String SELECT = "SELECT id, nombre FROM grupo ";
    private static final String INSERT = "INSERT INTO grupo (nombre) VALUES (?)";

    private final DataSource ds;

    public GrupoDAOJdbc(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public List<Grupo> listarTodos() {
        List<Grupo> lista = new ArrayList<>();
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw ContactoDAOJdbc.traducir("Error al listar grupos", e);
        }
        return lista;
    }

    @Override
    public Optional<Grupo> buscarPorId(Integer id) {
        return buscarUno(SELECT + "WHERE id = ?", id);
    }

    @Override
    public Optional<Grupo> buscarPorNombre(String nombre) {
        return buscarUno(SELECT + "WHERE LOWER(nombre) = LOWER(?)", nombre);
    }

    @Override
    public Grupo insertar(Grupo g) {
        try (Connection con = ds.getConnection()) {
            g.setId(insertar(con, g));
            return g;
        } catch (SQLException e) {
            throw ContactoDAOJdbc.traducir("Error al insertar el grupo", e);
        }
    }

    @Override
    public boolean actualizar(Grupo g) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE grupo SET nombre = ? WHERE id = ?")) {
            ps.setString(1, g.getNombre());
            ps.setInt(2, g.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw ContactoDAOJdbc.traducir("Error al actualizar el grupo", e);
        }
    }

    // Si el grupo tiene contactos, la clave foránea lo impide -> RestriccionVioladaException
    @Override
    public boolean eliminar(Integer id) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM grupo WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw ContactoDAOJdbc.traducir("Error al eliminar el grupo " + id, e);
        }
    }

    // ------------------------------------------------------------------ TRANSACCIÓN

    @Override
    public Grupo crearConPrimerContacto(Grupo grupo, Contacto contacto) {
        try (Connection con = ds.getConnection()) {
            con.setAutoCommit(false);                            // 1. empieza la transacción
            try {
                int idGrupo = insertar(con, grupo);              // 2. INSERT grupo
                contacto.setGrupoId(idGrupo);
                int idContacto = ContactoDAOJdbc.insertar(con, contacto);   // 3. INSERT contacto (misma con)

                con.commit();                                    // 4. todo bien -> confirmar

                grupo.setId(idGrupo);                            // los ids solo se ponen si se confirmó
                contacto.setId(idContacto);
                return grupo;
            } catch (SQLException e) {
                con.rollback();                                  // 5. algo falló -> deshacer TODO
                contacto.setGrupoId(null);
                throw e;                                         // lo traduce el catch de fuera
            } finally {
                con.setAutoCommit(true);                         // 6. dejar la conexión como estaba
            }
        } catch (SQLException e) {
            throw ContactoDAOJdbc.traducir("No se creó el grupo ni el contacto", e);
        }
    }

    // ------------------------------------------------------------------ PRIVADOS

    private static int insertar(Connection con, Grupo g) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, g.getNombre());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    private Optional<Grupo> buscarUno(String sql, Object parametro) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ContactoDAOJdbc.traducir("Error al buscar el grupo", e);
        }
    }

    private Grupo mapRow(ResultSet rs) throws SQLException {
        return new Grupo(rs.getInt("id"), rs.getString("nombre"));
    }
}
