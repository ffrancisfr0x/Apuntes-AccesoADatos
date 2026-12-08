package apuntes;

import apuntes.config.DatabaseConfig;
import apuntes.dao.PersistenciaException;
import apuntes.dao.RestriccionVioladaException;
import apuntes.model.Contacto;
import apuntes.model.Grupo;
import apuntes.service.AgendaService;
import apuntes.ui.Consola;

import java.util.List;
import java.util.Map;

/*
 * ==========================================================================
 *  CAPA PRESENTACIÓN · Main
 * ==========================================================================
 *  - Solo habla con el SERVICE: aquí no hay Connection, ni SQL, ni DAOs.
 *  - Captura las excepciones una vez, alrededor del switch:
 *      IllegalArgumentException / IllegalStateException -> regla o dato (service)
 *      RestriccionVioladaException -> la BD rechazó el dato (UNIQUE, FK...)
 *      PersistenciaException       -> otro problema con la BD
 *  - Antes de empezar: docker compose up -d  (ver APUNTES.md)
 * ==========================================================================
 */
public class Main {

    public static void main(String[] args) {
        AgendaService service;
        try {
            service = AgendaService.crear();
            System.out.println("Conectado. Hay " + service.listarContactos().size() + " contactos.");
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return;
        }

        int opcion;
        do {
            mostrarMenu();
            opcion = Consola.opcion();
            try {
                switch (opcion) {
                    case 1 -> imprimir(service.listarContactos());
                    case 2 -> imprimir(service.buscarPorNombre(Consola.texto("Texto a buscar: ")));
                    case 3 -> alta(service);
                    case 4 -> cambiarEmail(service);
                    case 5 -> cambiarGrupo(service);
                    case 6 -> borrarContacto(service);
                    case 7 -> listarGrupos(service);
                    case 8 -> imprimir(service.contactosDeGrupo(Consola.texto("Grupo: ")));
                    case 9 -> crearGrupo(service);
                    case 10 -> crearGrupoConContacto(service);
                    case 11 -> borrarGrupo(service);
                    case 12 -> resumen(service);
                    case 0 -> System.out.println("Hasta luego");
                    default -> System.out.println("Opción no válida");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (RestriccionVioladaException e) {
                System.out.println("La base de datos lo ha rechazado: " + e.getMessage());
            } catch (PersistenciaException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (opcion != 0);

        DatabaseConfig.cerrar();
    }

    private static void mostrarMenu() {
        System.out.println("""

                === AGENDA (MySQL) ===
                1. Listar contactos            7. Listar grupos
                2. Buscar por nombre           8. Contactos de un grupo
                3. Alta de contacto            9. Crear grupo
                4. Cambiar email              10. Crear grupo + primer contacto (transacción)
                5. Cambiar de grupo           11. Borrar grupo
                6. Borrar contacto            12. Resumen por grupo
                0. Salir""");
    }

    private static void alta(AgendaService service) {
        String nombre = Consola.texto("Nombre: ");
        String email = Consola.texto("Email: ");
        String grupo = Consola.texto("Grupo (vacío = sin grupo): ");
        Contacto c = service.altaContacto(nombre, email, Consola.fechaOHoy("Fecha de alta"), grupo);
        System.out.println("Contacto creado con id " + c.getId());
    }

    private static void cambiarEmail(AgendaService service) {
        int id = Consola.entero("Id del contacto: ");
        service.cambiarEmail(id, Consola.texto("Nuevo email: "));
        System.out.println("Email actualizado");
    }

    private static void cambiarGrupo(AgendaService service) {
        int id = Consola.entero("Id del contacto: ");
        service.cambiarGrupo(id, Consola.texto("Nuevo grupo (vacío = sin grupo): "));
        System.out.println("Grupo actualizado");
    }

    private static void borrarContacto(AgendaService service) {
        int id = Consola.entero("Id del contacto a borrar: ");
        if (Consola.confirmar("¿Seguro?")) {
            service.borrarContacto(id);
            System.out.println("Contacto " + id + " borrado");
        }
    }

    private static void listarGrupos(AgendaService service) {
        for (Grupo g : service.listarGrupos()) {
            System.out.println(g.getId() + ". " + g.getNombre());
        }
    }

    private static void crearGrupo(AgendaService service) {
        Grupo g = service.crearGrupo(Consola.texto("Nombre del grupo: "));
        System.out.println("Grupo creado con id " + g.getId());
    }

    private static void crearGrupoConContacto(AgendaService service) {
        String grupo = Consola.texto("Nombre del grupo nuevo: ");
        String nombre = Consola.texto("Nombre del primer contacto: ");
        String email = Consola.texto("Email: ");
        Grupo g = service.crearGrupoConContacto(grupo, nombre, email, Consola.fechaOHoy("Fecha de alta"));
        System.out.println("Grupo " + g.getNombre() + " (id " + g.getId() + ") creado con su primer contacto");
    }

    private static void borrarGrupo(AgendaService service) {
        String nombre = Consola.texto("Grupo a borrar: ");
        if (Consola.confirmar("¿Seguro?")) {
            service.borrarGrupo(nombre);
            System.out.println("Grupo borrado");
        }
    }

    private static void resumen(AgendaService service) {
        Map<String, Integer> resumen = service.resumenPorGrupo();
        resumen.forEach((grupo, total) -> System.out.println(grupo + ": " + total));
    }

    private static void imprimir(List<Contacto> contactos) {
        if (contactos.isEmpty()) {
            System.out.println("No hay contactos");
            return;
        }
        for (Contacto c : contactos) {
            String grupo = c.getNombreGrupo() == null ? "sin grupo" : c.getNombreGrupo();
            System.out.println(c.getId() + ". " + c.getNombre() + " <" + c.getEmail() + "> ("
                    + grupo + ") desde " + c.getFechaAlta().format(Consola.FECHA));
        }
    }
}
