package apuntes.service;

import apuntes.config.Config;
import apuntes.dao.ContactoBinDAO;
import apuntes.dao.ContactoCsvDAO;
import apuntes.dao.ContactoDAO;
import apuntes.dao.ContactoJsonDAO;
import apuntes.dao.ContactoXmlDAO;
import apuntes.dao.DAOFactory;
import apuntes.model.Contacto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/*
 * ==========================================================================
 *  CAPA SERVICE · las REGLAS del programa
 * ==========================================================================
 *  - Es lo ÚNICO que usa el Main. El Main no sabe si hay CSV, JSON o MySQL.
 *  - Valida (campos obligatorios, email, no repetidos...) y lanza:
 *       IllegalArgumentException -> un dato no es válido
 *       IllegalStateException    -> una regla no se cumple / algo no existe
 *  - Pide al DAO leer y guardar. Las IOException del DAO suben hasta el Main.
 *
 *  Mantiene la lista en memoria y, tras cada cambio, la guarda con el DAO.
 *
 *     Main ──► ContactoService ──► ContactoDAO ──► fichero
 * ==========================================================================
 */
public class ContactoService {

    private final ContactoDAO almacen;      // donde se guarda la agenda (formato según config)
    private final Config config;
    private final List<Contacto> contactos;

    /*
     *  El Main crea el service así, sin saber nada de ficheros:
     *     ContactoService service = ContactoService.desdeConfig("config.properties");
     */
    public static ContactoService desdeConfig(String ficheroConfig) throws IOException {
        Config config = new Config(ficheroConfig);
        String formato = config.get("almacen.formato", "csv");
        Path ruta = Path.of(config.get("almacen.ruta", "data/contactos.csv"));
        return new ContactoService(DAOFactory.crear(formato, ruta), config);
    }

    public ContactoService(ContactoDAO almacen, Config config) throws IOException {
        this.almacen = almacen;
        this.config = config;
        this.contactos = new ArrayList<>(almacen.leerTodos());    // carga al arrancar
    }

    // ----------------------------------------------------------- CONSULTAS

    // List.copyOf = copia que NO se puede modificar: el Main solo puede mirar
    public List<Contacto> listar() {
        return List.copyOf(contactos);
    }

    public Optional<Contacto> buscarPorId(int id) {
        return contactos.stream().filter(c -> c.getId() == id).findFirst();
    }

    public List<Contacto> buscarPorNombre(String texto) {
        String t = texto.toLowerCase();
        return contactos.stream().filter(c -> c.getNombre().toLowerCase().contains(t)).toList();
    }

    // ----------------------------------------------------------- CAMBIOS

    public Contacto alta(String nombre, String email, LocalDate fechaAlta) throws IOException {
        List<String> errores = validar(nombre, email, fechaAlta, 0);
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }
        Contacto nuevo = new Contacto(siguienteId(), nombre.trim(), email.trim(), fechaAlta);
        contactos.add(nuevo);
        guardar();
        return nuevo;
    }

    public void modificarEmail(int id, String email) throws IOException {
        Contacto c = buscarPorId(id)
                .orElseThrow(() -> new IllegalStateException("No existe el contacto " + id));
        List<String> errores = validar(c.getNombre(), email, c.getFechaAlta(), id);
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errores));
        }
        c.setEmail(email.trim());
        guardar();
    }

    public void borrar(int id) throws IOException {
        boolean borrado = contactos.removeIf(c -> c.getId() == id);   // true si quitó alguno
        if (!borrado) {
            throw new IllegalStateException("No existe el contacto " + id);
        }
        guardar();
    }

    // ----------------------------------------------------------- IMPORTAR (todo o nada)

    /*
     *  PASADA 1: revisar TODAS las filas. Buenas -> "nuevos"; fallos -> "errores".
     *            No se toca ni la lista ni el fichero.
     *  Si hay errores: se devuelven y NO entra ninguno.
     *  PASADA 2: añadir "nuevos" y guardar.
     */
    public ResultadoImportacion importarCsv(Path fichero) throws IOException {
        if (!Files.exists(fichero)) {
            throw new IllegalStateException("No existe el fichero " + fichero);
        }
        List<String[]> filas = ContactoCsvDAO.leerFilas(fichero);     // el DAO lee; el service valida
        List<Contacto> nuevos = new ArrayList<>();
        List<String> errores = new ArrayList<>();
        int id = siguienteId();

        for (int i = 0; i < filas.size(); i++) {
            String[] f = filas.get(i);
            String linea = "Línea " + (i + 2) + ": ";                // fila 0 = línea 2 (la 1 es la cabecera)

            if (f.length < 3) {
                errores.add(linea + "faltan campos");
                continue;
            }
            LocalDate fecha;
            try {
                fecha = LocalDate.parse(f[2].trim());
            } catch (DateTimeParseException e) {
                errores.add(linea + "fecha no válida (" + f[2] + "), usa AAAA-MM-DD");
                continue;
            }
            List<String> fallos = validar(f[0], f[1], fecha, 0);
            boolean repetidoEnFichero = nuevos.stream().anyMatch(n -> n.getEmail().equalsIgnoreCase(f[1].trim()));
            if (repetidoEnFichero) {
                fallos.add("email repetido en el fichero");
            }
            if (!fallos.isEmpty()) {
                errores.add(linea + String.join("; ", fallos));
                continue;
            }
            nuevos.add(new Contacto(id++, f[0].trim(), f[1].trim(), fecha));
        }

        if (!errores.isEmpty()) {
            return new ResultadoImportacion(0, errores);              // no entra NINGUNO
        }
        contactos.addAll(nuevos);
        guardar();
        return new ResultadoImportacion(nuevos.size(), errores);
    }

    // ----------------------------------------------------------- EXPORTAR / COPIAS

    public Path exportarJson() throws IOException {
        Path destino = Path.of(config.get("export.json", "data/salida/contactos.json"));
        new ContactoJsonDAO(destino).guardarTodos(contactos);
        return destino;
    }

    public Path exportarXml() throws IOException {
        Path destino = Path.of(config.get("export.xml", "data/salida/contactos.xml"));
        new ContactoXmlDAO(destino).guardarTodos(contactos);
        return destino;
    }

    public Path copiaSeguridad() throws IOException {
        Path destino = Path.of(config.get("backup.ruta", "data/salida/backup.dat"));
        new ContactoBinDAO(destino).guardarTodos(contactos);
        return destino;
    }

    // Sustituye la agenda por la copia. Devuelve cuántos contactos se han recuperado.
    public int restaurarCopia() throws IOException {
        Path origen = Path.of(config.get("backup.ruta", "data/salida/backup.dat"));
        if (!Files.exists(origen)) {
            throw new IllegalStateException("No hay copia de seguridad en " + origen);
        }
        List<Contacto> copia = new ContactoBinDAO(origen).leerTodos();
        contactos.clear();
        contactos.addAll(copia);
        guardar();
        return contactos.size();
    }

    // ----------------------------------------------------------- PRIVADOS

    // Devuelve la lista de errores (vacía = todo bien). idPropio: para no chocar consigo mismo al modificar
    private List<String> validar(String nombre, String email, LocalDate fecha, int idPropio) {
        List<String> errores = new ArrayList<>();
        if (nombre == null || nombre.isBlank()) {
            errores.add("el nombre es obligatorio");
        }
        if (email == null || !email.contains("@") || email.contains(" ")) {
            errores.add("email no válido (" + email + ")");
        } else {
            boolean repetido = contactos.stream()
                    .anyMatch(c -> c.getId() != idPropio && c.getEmail().equalsIgnoreCase(email.trim()));
            if (repetido) {
                errores.add("ya existe un contacto con el email " + email.trim());
            }
        }
        if (fecha == null) {
            errores.add("la fecha es obligatoria");
        } else if (fecha.isAfter(LocalDate.now())) {
            errores.add("la fecha no puede ser futura");
        }
        return errores;
    }

    private int siguienteId() {
        return contactos.stream().mapToInt(Contacto::getId).max().orElse(0) + 1;
    }

    private void guardar() throws IOException {
        almacen.guardarTodos(contactos);
    }
}
