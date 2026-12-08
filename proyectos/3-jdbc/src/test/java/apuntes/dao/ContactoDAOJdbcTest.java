package apuntes.dao;

import apuntes.dao.jdbc.ContactoDAOJdbc;
import apuntes.model.Contacto;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/*
 * ==========================================================================
 *  TESTS del DAO con H2 en memoria   (botón verde de la clase, o: mvn test)
 * ==========================================================================
 *  ¿Por qué no contra MySQL? Los tests se ensuciarían entre sí, dependerían de
 *  que MySQL esté arrancado, irían lentos y podrían tocar datos reales.
 *  H2 es una BD escrita en Java: se crea en memoria al empezar y desaparece.
 *
 *  Funciona porque el DAO RECIBE el DataSource (inyección por constructor):
 *  en la app le pasamos MySQL; aquí, H2.
 *
 *  Ciclo de vida:
 *   @BeforeEach  antes de CADA test: BD nueva con tablas y 2 grupos
 *   @Test        la comprobación (assertEquals, assertTrue, assertThrows...)
 *   @AfterEach   después de cada test: borrar todo
 *
 *  Nombre de los tests: metodo_situacion_resultadoEsperado
 * ==========================================================================
 */
class ContactoDAOJdbcTest {

    static final String CREATE_GRUPO = """
            CREATE TABLE grupo (
                id INT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(50) NOT NULL UNIQUE)""";
    static final String CREATE_CONTACTO = """
            CREATE TABLE contacto (
                id INT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(100) NOT NULL,
                email VARCHAR(100) NOT NULL UNIQUE,
                fecha_alta DATE NOT NULL,
                grupo_id INT NULL,
                FOREIGN KEY (grupo_id) REFERENCES grupo (id))""";

    private DataSource ds;
    private ContactoDAO dao;

    // Crea una BD H2 nueva (nombre aleatorio) con las tablas y los grupos Clase(1) y Familia(2)
    static DataSource crearBaseDeDatosH2() throws SQLException {
        JdbcDataSource h2 = new JdbcDataSource();
        h2.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        h2.setUser("sa");
        h2.setPassword("");
        try (Connection con = h2.getConnection(); Statement st = con.createStatement()) {
            st.execute(CREATE_GRUPO);
            st.execute(CREATE_CONTACTO);
            st.execute("INSERT INTO grupo (nombre) VALUES ('Clase'), ('Familia')");
        }
        return h2;
    }

    static void borrarTodo(DataSource ds) throws SQLException {
        try (Connection con = ds.getConnection(); Statement st = con.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        }
    }

    @BeforeEach
    void setUp() throws SQLException {
        ds = crearBaseDeDatosH2();
        dao = new ContactoDAOJdbc(ds);
    }

    @AfterEach
    void tearDown() throws SQLException {
        borrarTodo(ds);
    }

    private Contacto ana() {
        return new Contacto("Ana López", "ana@mail.com", LocalDate.of(2026, 9, 15), 1);
    }

    // ------------------------------------------------------------ insertar

    @Test
    @DisplayName("insertar: devuelve el contacto con el id generado")
    void insertar_casoNormal_devuelveIdGenerado() {
        Contacto guardado = dao.insertar(ana());

        assertNotNull(guardado.getId());
        assertEquals(1, guardado.getId());
    }

    @Test
    @DisplayName("insertar: email repetido -> RestriccionVioladaException")
    void insertar_emailRepetido_lanzaRestriccion() {
        dao.insertar(ana());

        assertThrows(RestriccionVioladaException.class, () -> dao.insertar(ana()));
    }

    // ------------------------------------------------------------ buscarPorId

    @Test
    @DisplayName("buscarPorId: existe -> lo devuelve con el nombre del grupo (JOIN)")
    void buscarPorId_existe_loDevuelve() {
        int id = dao.insertar(ana()).getId();

        Optional<Contacto> encontrado = dao.buscarPorId(id);

        assertTrue(encontrado.isPresent());
        assertEquals("Ana López", encontrado.get().getNombre());
        assertEquals("Clase", encontrado.get().getNombreGrupo());
    }

    @Test
    @DisplayName("buscarPorId: no existe -> Optional vacío")
    void buscarPorId_noExiste_devuelveVacio() {
        assertTrue(dao.buscarPorId(99).isEmpty());
    }

    // ------------------------------------------------------------ listarTodos

    @Test
    @DisplayName("listarTodos: tabla vacía -> lista vacía")
    void listarTodos_vacia_devuelveListaVacia() {
        assertTrue(dao.listarTodos().isEmpty());
    }

    @Test
    @DisplayName("listarTodos: con contactos -> todos, y el que no tiene grupo con grupoId null")
    void listarTodos_conElementos_devuelveTodos() {
        dao.insertar(ana());
        dao.insertar(new Contacto("Sara Mena", "sara@mail.com", LocalDate.of(2026, 11, 20), null));

        List<Contacto> todos = dao.listarTodos();

        assertEquals(2, todos.size());
        assertNull(todos.get(1).getGrupoId());
        assertNull(todos.get(1).getNombreGrupo());
    }

    // ------------------------------------------------------------ actualizar

    @Test
    @DisplayName("actualizar: los datos cambian en la BD")
    void actualizar_existe_cambiaLosDatos() {
        Contacto c = dao.insertar(ana());
        c.setEmail("ana.nueva@mail.com");
        c.setGrupoId(2);

        assertTrue(dao.actualizar(c));

        Contacto leido = dao.buscarPorId(c.getId()).orElseThrow();
        assertEquals("ana.nueva@mail.com", leido.getEmail());
        assertEquals("Familia", leido.getNombreGrupo());
    }

    // ------------------------------------------------------------ eliminar

    @Test
    @DisplayName("eliminar: existe -> ya no se encuentra y la lista se reduce")
    void eliminar_existe_yaNoEsta() {
        int id = dao.insertar(ana()).getId();

        assertTrue(dao.eliminar(id));
        assertTrue(dao.buscarPorId(id).isEmpty());
        assertEquals(0, dao.listarTodos().size());
    }

    @Test
    @DisplayName("eliminar: no existe -> false")
    void eliminar_noExiste_devuelveFalse() {
        assertFalse(dao.eliminar(99));
    }

    // ------------------------------------------------------------ consultas propias

    @Test
    @DisplayName("buscarPorNombre: sin distinguir mayúsculas, texto parcial")
    void buscarPorNombre_parcial_encuentra() {
        dao.insertar(ana());

        assertEquals(1, dao.buscarPorNombre("lópez").size());
        assertEquals(0, dao.buscarPorNombre("pérez").size());
    }
}
