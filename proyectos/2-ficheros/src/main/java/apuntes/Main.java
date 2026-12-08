package apuntes;

import apuntes.model.Contacto;
import apuntes.service.ContactoService;
import apuntes.service.ResultadoImportacion;
import apuntes.ui.Consola;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/*
 * ==========================================================================
 *  CAPA PRESENTACIÓN · Main con menú
 * ==========================================================================
 *  REGLAS de esta capa:
 *   - Solo habla con el SERVICE. Ni DAO, ni Files, ni ObjectMapper aquí.
 *   - Pide datos (Consola) e imprime resultados. No calcula ni valida reglas.
 *   - Captura las excepciones UNA vez, alrededor del switch:
 *       IllegalArgumentException / IllegalStateException -> mensaje del service
 *       IOException                                      -> problema con un fichero
 *
 *  Para el examen: copia esta estructura, un "case" por historia de usuario.
 * ==========================================================================
 */
public class Main {

    public static void main(String[] args) {
        ContactoService service;
        try {
            service = ContactoService.desdeConfig("config.properties");
        } catch (IOException | RuntimeException e) {
            System.out.println("No se pudo arrancar: " + e.getMessage());
            return;
        }
        System.out.println("Cargados " + service.listar().size() + " contactos");

        int opcion;
        do {
            mostrarMenu();
            opcion = Consola.opcion();
            try {
                switch (opcion) {
                    case 1 -> listar(service);
                    case 2 -> buscar(service);
                    case 3 -> alta(service);
                    case 4 -> modificarEmail(service);
                    case 5 -> borrar(service);
                    case 6 -> importar(service);
                    case 7 -> System.out.println("Exportado a " + service.exportarJson());
                    case 8 -> System.out.println("Exportado a " + service.exportarXml());
                    case 9 -> System.out.println("Copia guardada en " + service.copiaSeguridad());
                    case 10 -> restaurar(service);
                    case 0 -> System.out.println("Hasta luego");
                    default -> System.out.println("Opción no válida");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Error con el fichero: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu() {
        System.out.println("""

                === AGENDA ===
                1. Listar contactos
                2. Buscar por nombre
                3. Alta
                4. Modificar email
                5. Borrar
                6. Importar CSV (todo o nada)
                7. Exportar a JSON
                8. Exportar a XML
                9. Copia de seguridad (.dat)
                10. Restaurar copia de seguridad
                0. Salir""");
    }

    private static void listar(ContactoService service) {
        List<Contacto> contactos = service.listar();
        if (contactos.isEmpty()) {
            System.out.println("No hay contactos");
            return;
        }
        contactos.forEach(Main::imprimir);
    }

    private static void buscar(ContactoService service) {
        List<Contacto> encontrados = service.buscarPorNombre(Consola.texto("Texto a buscar: "));
        if (encontrados.isEmpty()) {
            System.out.println("Sin resultados");
        } else {
            encontrados.forEach(Main::imprimir);
        }
    }

    private static void alta(ContactoService service) throws IOException {
        String nombre = Consola.texto("Nombre: ");
        String email = Consola.texto("Email: ");
        Contacto nuevo = service.alta(nombre, email, Consola.fechaOHoy("Fecha de alta"));
        System.out.println("Contacto creado con id " + nuevo.getId());
    }

    private static void modificarEmail(ContactoService service) throws IOException {
        int id = Consola.entero("Id del contacto: ");
        service.modificarEmail(id, Consola.texto("Nuevo email: "));
        System.out.println("Email actualizado");
    }

    private static void borrar(ContactoService service) throws IOException {
        int id = Consola.entero("Id del contacto a borrar: ");
        if (Consola.confirmar("¿Seguro?")) {
            service.borrar(id);
            System.out.println("Contacto " + id + " borrado");
        }
    }

    private static void importar(ContactoService service) throws IOException {
        ResultadoImportacion r = service.importarCsv(Path.of(Consola.texto("Ruta del CSV: ")));
        if (r.correcto()) {
            System.out.println("Importados " + r.importados() + " contactos. Ahora hay " + service.listar().size());
        } else {
            System.out.println("No se ha importado ninguno. Errores:");
            r.errores().forEach(e -> System.out.println("  " + e));
        }
    }

    private static void restaurar(ContactoService service) throws IOException {
        if (Consola.confirmar("Se sustituirá la agenda actual. ¿Continuar?")) {
            System.out.println("Restaurados " + service.restaurarCopia() + " contactos");
        }
    }

    private static void imprimir(Contacto c) {
        System.out.println(c.getId() + ". " + c.getNombre() + " <" + c.getEmail() + "> desde "
                + c.getFechaAlta().format(Consola.FECHA));
    }
}
