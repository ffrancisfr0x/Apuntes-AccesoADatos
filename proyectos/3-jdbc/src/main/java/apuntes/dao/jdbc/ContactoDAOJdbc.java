package apuntes.dao.jdbc;

import apuntes.dao.ContactoDAO;
import apuntes.dao.PersistenciaException;
import apuntes.dao.RestriccionVioladaException;
import apuntes.model.Contacto;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/*
 * ==========================================================================
 *  CAPA DAO · ContactoDAO implementado con JDBC
 * ==========================================================================
 *  - Recibe el DataSource por el CONSTRUCTOR (inversión de dependencias):
 *    en la app es el pool de MySQL; en los tests, una BD H2 en memoria.
 *  - TODOS los métodos siguen el mismo patrón:
 *
 *      try (Connection con = ds.getConnection();               1. conexión
 *           PreparedStatement ps = con.prepareStatement(SQL)) {  2. sentencia con ?
 *          ps.setXxx(1, valor);                                 3. parámetros (desde 1)
 *          try (ResultSet rs = ps.executeQuery()) {             4. ejecutar
 *              while (rs.next()) lista.add(mapRow(rs));         5. mapear filas
 *          }
 *      } catch (SQLException e) {                               6. traducir el error
 *          throw traducir("...", e);
 *      }                                                        7. todo se cierra solo
 *
 *  - SIEMPRE PreparedStatement: nada de concatenar datos en el SQL.
 *  - executeQuery()  -> SELECT, devuelve ResultSet
 *    executeUpdate() -> INSERT/UPDATE/DELETE, devuelve nº de filas afectadas
 * ==========================================================================
 */
public class ContactoDAOJdbc implements ContactoDAO {

    // SELECT común: LEFT JOIN para traer el nombre del grupo (y los que no tienen grupo)
    private static final String SELECT_BASE = """
            SELECT c.id, c.nombre, c.email, c.fecha_alta, c.grupo_id, g.nombre AS nombre_grupo
            FROM contacto c
            LEFT JOIN grupo g ON c.grupo_id = g.id
            """;

    private static final String INSERT =
            "INSERT INTO contacto (nombre, email, fecha_alta, grupo_id) VALUES (?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE contacto SET nombre = ?, email = ?, fecha_alta = ?, grupo_id = ? WHERE id = ?";
    private static final String DELETE =
            "DELETE FROM contacto WHERE id = ?";

    private final DataSource ds;

    public ContactoDAOJdbc(DataSource ds) {
        this.ds = ds;
    }

    // ------------------------------------------------------------------ SELECT

    @Override
    public List<Contacto> listarTodos() {
        List<Contacto> lista = new ArrayList<>();
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY c.id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {                    // el cursor empieza ANTES de la primera fila
                lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw traducir("Error al listar contactos", e);
        }
        return lista;
    }

    @Override
    public Optional<Contacto> buscarPorId(Integer id) {
        return buscarUno(SELECT_BASE + "WHERE c.id = ?", id);
    }

    @Override
    public Optional<Contacto> buscarPorEmail(String email) {
        return buscarUno(SELECT_BASE + "WHERE LOWER(c.email) = LOWER(?)", email);
    }

    @Override
    public List<Contacto> buscarPorNombre(String texto) {
        // El % va en el VALOR, no en el SQL:  LIKE ?   con  "%lopez%"
        return buscarVarios(SELECT_BASE + "WHERE LOWER(c.nombre) LIKE ? ORDER BY c.nombre",
                "%" + texto.toLowerCase() + "%");
    }

    @Override
    public List<Contacto> listarPorGrupo(int grupoId) {
        return buscarVarios(SELECT_BASE + "WHERE c.grupo_id = ? ORDER BY c.nombre", grupoId);
    }

    @Override
    public Map<String, Integer> contarPorGrupo() {
        String sql = """
                SELECT g.nombre AS grupo, COUNT(*) AS total
                FROM contacto c
                LEFT JOIN grupo g ON c.grupo_id = g.id
                GROUP BY g.nombre
                """;
        Map<String, Integer> resultado = new TreeMap<>();        // ordenado por nombre
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String grupo = rs.getString("grupo");
                resultado.put(grupo == null ? "(sin grupo)" : grupo, rs.getInt("total"));
            }
        } catch (SQLException e) {
            throw traducir("Error al contar contactos por grupo", e);
        }
        return resultado;
    }

    // ------------------------------------------------------------------ INSERT / UPDATE / DELETE

    @Override
    public Contacto insertar(Contacto c) {
        try (Connection con = ds.getConnection()) {
            c.setId(insertar(con, c));
            return c;
        } catch (SQLException e) {
            throw traducir("Error al insertar el contacto", e);
        }
    }

    /*
     *  INSERT que usa una conexión que le pasan. Así GrupoDAOJdbc puede meterlo
     *  dentro de SU transacción (misma conexión = misma transacción).
     *  Devuelve el id que ha generado AUTO_INCREMENT.
     */
    static int insertar(Connection con, Contacto c) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getEmail());
            ps.setDate(3, Date.valueOf(c.getFechaAlta()));       // LocalDate -> java.sql.Date
            setIntegerONull(ps, 4, c.getGrupoId());
            ps.executeUpdate();                                  // devuelve 1 (filas insertadas)

            try (ResultSet claves = ps.getGeneratedKeys()) {     // el id que puso MySQL
                if (claves.next()) {
                    return claves.getInt(1);
                }
                throw new SQLException("No se generó el id");
            }
        }
    }

    @Override
    public boolean actualizar(Contacto c) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getEmail());
            ps.setDate(3, Date.valueOf(c.getFechaAlta()));
            setIntegerONull(ps, 4, c.getGrupoId());
            ps.setInt(5, c.getId());                             // ¡siempre WHERE!
            return ps.executeUpdate() > 0;                       // 0 = no existía ese id
        } catch (SQLException e) {
            throw traducir("Error al actualizar el contacto " + c.getId(), e);
        }
    }

    @Override
    public boolean eliminar(Integer id) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);                                    // DELETE sin WHERE borra TODO
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw traducir("Error al eliminar el contacto " + id, e);
        }
    }

    // ------------------------------------------------------------------ PRIVADOS

    /*
     *  mapRow: convierte la fila ACTUAL del ResultSet en un Contacto.
     *  Un solo sitio para el mapeo -> no se repite en cada método.
     */
    private Contacto mapRow(ResultSet rs) throws SQLException {
        Contacto c = new Contacto(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("email"),
                rs.getDate("fecha_alta").toLocalDate(),          // java.sql.Date -> LocalDate
                null);
        int grupoId = rs.getInt("grupo_id");                     // si es NULL, getInt devuelve 0...
        c.setGrupoId(rs.wasNull() ? null : grupoId);             // ...wasNull() dice si era NULL
        c.setNombreGrupo(rs.getString("nombre_grupo"));          // alias del JOIN
        return c;
    }

    private Optional<Contacto> buscarUno(String sql, Object parametro) {
        List<Contacto> lista = buscarVarios(sql, parametro);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    private List<Contacto> buscarVarios(String sql, Object parametro) {
        List<Contacto> lista = new ArrayList<>();
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parametro);                          // setObject vale para cualquier tipo
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw traducir("Error al buscar contactos", e);
        }
        return lista;
    }

    // Un Integer que puede ser null: setInt no admite null, hay que usar setNull
    private static void setIntegerONull(PreparedStatement ps, int posicion, Integer valor) throws SQLException {
        if (valor == null) {
            ps.setNull(posicion, Types.INTEGER);
        } else {
            ps.setInt(posicion, valor);
        }
    }

    // SQLException -> excepción de la aplicación (la SQLException no sale del DAO)
    static PersistenciaException traducir(String mensaje, SQLException e) {
        if (e instanceof SQLIntegrityConstraintViolationException) {
            return new RestriccionVioladaException(mensaje + ": dato repetido o relación que no existe", e);
        }
        return new PersistenciaException(mensaje + " (" + e.getMessage() + ")", e);
    }
}
