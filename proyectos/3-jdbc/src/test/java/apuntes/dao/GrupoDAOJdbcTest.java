package apuntes.dao;

import apuntes.dao.jdbc.ContactoDAOJdbc;
import apuntes.dao.jdbc.GrupoDAOJdbc;
import apuntes.model.Contacto;
import apuntes.model.Grupo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/*  TESTS de GrupoDAOJdbc, sobre todo la TRANSACCIÓN  */
class GrupoDAOJdbcTest {

    private DataSource ds;
    private GrupoDAO grupoDAO;
    private ContactoDAO contactoDAO;

    @BeforeEach
    void setUp() throws SQLException {
        ds = ContactoDAOJdbcTest.crearBaseDeDatosH2();       // grupos Clase(1) y Familia(2)
        grupoDAO = new GrupoDAOJdbc(ds);
        contactoDAO = new ContactoDAOJdbc(ds);
    }

    @AfterEach
    void tearDown() throws SQLException {
        ContactoDAOJdbcTest.borrarTodo(ds);
    }

    @Test
    @DisplayName("crearConPrimerContacto: todo bien -> se crean los dos")
    void crearConPrimerContacto_ok_creaGrupoYContacto() {
        Contacto c = new Contacto("Pablo Gil", "pablo@mail.com", LocalDate.of(2026, 11, 5), null);

        Grupo g = grupoDAO.crearConPrimerContacto(new Grupo("Trabajo"), c);

        assertNotNull(g.getId());
        assertEquals(1, contactoDAO.listarPorGrupo(g.getId()).size());
        assertEquals(3, grupoDAO.listarTodos().size());
    }

    @Test
    @DisplayName("crearConPrimerContacto: email repetido -> ROLLBACK, el grupo tampoco se crea")
    void crearConPrimerContacto_emailRepetido_haceRollback() {
        contactoDAO.insertar(new Contacto("Ana", "ana@mail.com", LocalDate.of(2026, 9, 15), 1));
        Contacto repetido = new Contacto("Otra Ana", "ana@mail.com", LocalDate.of(2026, 9, 15), null);

        assertThrows(RestriccionVioladaException.class,
                () -> grupoDAO.crearConPrimerContacto(new Grupo("Trabajo"), repetido));

        assertTrue(grupoDAO.buscarPorNombre("Trabajo").isEmpty());   // el rollback deshizo el grupo
        assertEquals(1, contactoDAO.listarTodos().size());
    }

    @Test
    @DisplayName("eliminar: grupo con contactos -> la clave foránea lo impide")
    void eliminar_conContactos_lanzaRestriccion() {
        contactoDAO.insertar(new Contacto("Ana", "ana@mail.com", LocalDate.of(2026, 9, 15), 1));

        assertThrows(RestriccionVioladaException.class, () -> grupoDAO.eliminar(1));
    }

    @Test
    @DisplayName("buscarPorNombre: no distingue mayúsculas")
    void buscarPorNombre_mayusculas_loEncuentra() {
        assertTrue(grupoDAO.buscarPorNombre("CLASE").isPresent());
    }
}
