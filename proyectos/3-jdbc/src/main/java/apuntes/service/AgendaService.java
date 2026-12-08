package apuntes.service;

import apuntes.config.DatabaseConfig;
import apuntes.dao.ContactoDAO;
import apuntes.dao.GrupoDAO;
import apuntes.dao.jdbc.ContactoDAOJdbc;
import apuntes.dao.jdbc.GrupoDAOJdbc;
import apuntes.model.Contacto;
import apuntes.model.Grupo;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * ==========================================================================
 *  CAPA SERVICE · reglas de la agenda
 * ==========================================================================
 *  - Valida ANTES de llamar a la BD ("validar datos antes de insertar o
 *    actualizar", buena práctica del temario). Lanza:
 *       IllegalArgumentException -> dato no válido
 *       IllegalStateException    -> algo que no existe / regla que no se cumple
 *  - Trabaja con las INTERFACES ContactoDAO y GrupoDAO: no sabe que hay JDBC.
 *    (Por eso se pueden probar con DAOs falsos / Mockito.)
 *  - No contiene ni una línea de SQL.
 *
 *     Main ──► AgendaService ──► ContactoDAO / GrupoDAO ──► MySQL
 * ==========================================================================
 */
public class AgendaService {

    private final ContactoDAO contactoDAO;
    private final GrupoDAO grupoDAO;

    // El Main lo crea así, sin saber nada de JDBC
    public static AgendaService crear() {
        DataSource ds = DatabaseConfig.getDataSource();
        return new AgendaService(new ContactoDAOJdbc(ds), new GrupoDAOJdbc(ds));
    }

    public AgendaService(ContactoDAO contactoDAO, GrupoDAO grupoDAO) {
        this.contactoDAO = contactoDAO;
        this.grupoDAO = grupoDAO;
    }

    // ================================================================ CONTACTOS

    public List<Contacto> listarContactos() {
        return contactoDAO.listarTodos();
    }

    public Optional<Contacto> buscarContacto(int id) {
        return contactoDAO.buscarPorId(id);
    }

    public List<Contacto> buscarPorNombre(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("escribe algo para buscar");
        }
        return contactoDAO.buscarPorNombre(texto.trim());
    }

    // nombreGrupo vacío = sin grupo
    public Contacto altaContacto(String nombre, String email, LocalDate fechaAlta, String nombreGrupo) {
        List<String> errores = validar(nombre, email, fechaAlta);
        if (contactoDAO.buscarPorEmail(email.trim()).isPresent()) {
            errores.add("ya existe un contacto con el email " + email.trim());
        }
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }
        Integer grupoId = idDeGrupo(nombreGrupo);
        return contactoDAO.insertar(new Contacto(nombre.trim(), email.trim(), fechaAlta, grupoId));
    }

    public void cambiarEmail(int id, String nuevoEmail) {
        Contacto c = obtener(id);
        if (nuevoEmail == null || !nuevoEmail.contains("@")) {
            throw new IllegalArgumentException("email no válido (" + nuevoEmail + ")");
        }
        Optional<Contacto> otro = contactoDAO.buscarPorEmail(nuevoEmail.trim());
        if (otro.isPresent() && !otro.get().getId().equals(id)) {
            throw new IllegalArgumentException("ese email ya lo tiene " + otro.get().getNombre());
        }
        c.setEmail(nuevoEmail.trim());
        contactoDAO.actualizar(c);
    }

    public void cambiarGrupo(int id, String nombreGrupo) {
        Contacto c = obtener(id);
        c.setGrupoId(idDeGrupo(nombreGrupo));
        contactoDAO.actualizar(c);
    }

    public void borrarContacto(int id) {
        if (!contactoDAO.eliminar(id)) {
            throw new IllegalStateException("No existe el contacto " + id);
        }
    }

    // ================================================================ GRUPOS

    public List<Grupo> listarGrupos() {
        return grupoDAO.listarTodos();
    }

    public List<Contacto> contactosDeGrupo(String nombreGrupo) {
        Grupo g = grupoDAO.buscarPorNombre(nombreGrupo.trim())
                .orElseThrow(() -> new IllegalStateException("No existe el grupo " + nombreGrupo));
        return contactoDAO.listarPorGrupo(g.getId());
    }

    public Grupo crearGrupo(String nombre) {
        validarNombreGrupoNuevo(nombre);
        return grupoDAO.insertar(new Grupo(nombre.trim()));
    }

    // Transacción: el grupo no se crea si el contacto falla
    public Grupo crearGrupoConContacto(String nombreGrupo, String nombre, String email, LocalDate fecha) {
        validarNombreGrupoNuevo(nombreGrupo);
        List<String> errores = validar(nombre, email, fecha);
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }
        // OJO: aquí NO se comprueba el email repetido a propósito, para que veas el
        // rollback: lo rechaza la BD (UNIQUE) y la transacción deshace el grupo.
        return grupoDAO.crearConPrimerContacto(new Grupo(nombreGrupo.trim()),
                new Contacto(nombre.trim(), email.trim(), fecha, null));
    }

    public void borrarGrupo(String nombre) {
        Grupo g = grupoDAO.buscarPorNombre(nombre.trim())
                .orElseThrow(() -> new IllegalStateException("No existe el grupo " + nombre));
        int n = contactoDAO.listarPorGrupo(g.getId()).size();
        if (n > 0) {
            throw new IllegalStateException("El grupo " + g.getNombre() + " tiene " + n + " contactos: muévelos antes");
        }
        grupoDAO.eliminar(g.getId());
    }

    public Map<String, Integer> resumenPorGrupo() {
        return contactoDAO.contarPorGrupo();
    }

    // ================================================================ PRIVADOS

    private Contacto obtener(int id) {
        return contactoDAO.buscarPorId(id)
                .orElseThrow(() -> new IllegalStateException("No existe el contacto " + id));
    }

    private Integer idDeGrupo(String nombreGrupo) {
        if (nombreGrupo == null || nombreGrupo.isBlank()) {
            return null;                                          // sin grupo
        }
        return grupoDAO.buscarPorNombre(nombreGrupo.trim())
                .orElseThrow(() -> new IllegalStateException("No existe el grupo " + nombreGrupo))
                .getId();
    }

    private void validarNombreGrupoNuevo(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("el nombre del grupo es obligatorio");
        }
        if (grupoDAO.buscarPorNombre(nombre.trim()).isPresent()) {
            throw new IllegalArgumentException("ya existe el grupo " + nombre.trim());
        }
    }

    private List<String> validar(String nombre, String email, LocalDate fecha) {
        List<String> errores = new ArrayList<>();
        if (nombre == null || nombre.isBlank()) {
            errores.add("el nombre es obligatorio");
        }
        if (email == null || !email.contains("@") || email.contains(" ")) {
            errores.add("email no válido (" + email + ")");
        }
        if (fecha == null) {
            errores.add("la fecha es obligatoria");
        } else if (fecha.isAfter(LocalDate.now())) {
            errores.add("la fecha no puede ser futura");
        }
        return errores;
    }
}
