package apuntes.dao;

import apuntes.model.Contacto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * ==========================================================================
 *  CAPA DAO · CSV a mano
 * ==========================================================================
 *  Formato:   id;nombre;email;fechaAlta          <- cabecera (línea 0)
 *             1;Ana López;ana@mail.com;2026-09-15
 *
 *  LEER:    readAllLines -> saltar la cabecera -> split(";") -> convertir cada trozo
 *  GUARDAR: cabecera + una línea por objeto -> Files.write (sobrescribe)
 *
 *  - Separador ";" porque un nombre o dirección puede llevar comas.
 *  - Fecha en ISO (2026-09-15): LocalDate.parse la entiende y toString la escribe así.
 *  - Decimales con punto ("8.5") para Double.parseDouble.
 * ==========================================================================
 */
public class ContactoCsvDAO implements ContactoDAO {

    private static final String SEP = ";";
    private static final String CABECERA = "id;nombre;email;fechaAlta";

    private final Path ruta;

    public ContactoCsvDAO(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    public List<Contacto> leerTodos() throws IOException {
        List<Contacto> contactos = new ArrayList<>();
        if (!Files.exists(ruta)) {
            return contactos;
        }

        List<String> lineas = Files.readAllLines(ruta);
        for (int i = 1; i < lineas.size(); i++) {          // i = 1: saltamos la cabecera
            String linea = lineas.get(i).trim();
            if (linea.isEmpty()) {
                continue;                                  // líneas en blanco: se ignoran
            }
            String[] p = linea.split(SEP);
            contactos.add(new Contacto(
                    Integer.parseInt(p[0]),                // "1"          -> 1
                    p[1],                                  // "Ana López"
                    p[2],                                  // "ana@mail.com"
                    LocalDate.parse(p[3])));               // "2026-09-15" -> LocalDate
        }
        return contactos;
    }

    @Override
    public void guardarTodos(List<Contacto> contactos) throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add(CABECERA);
        for (Contacto c : contactos) {
            lineas.add(c.getId() + SEP + c.getNombre() + SEP + c.getEmail() + SEP + c.getFechaAlta());
        }
        if (ruta.getParent() != null) {
            Files.createDirectories(ruta.getParent());     // crea data/ si no existe
        }
        Files.write(ruta, lineas);                         // sobrescribe el fichero entero
    }

    /*
     *  Para IMPORTAR: devuelve las filas tal cual (texto partido por ";"),
     *  sin convertir ni validar. Validar es trabajo del service, que así puede
     *  decir "Línea 4: fecha no válida". La fila de índice k es la línea k + 2
     *  del fichero (la línea 1 es la cabecera).
     */
    public static List<String[]> leerFilas(Path fichero) throws IOException {
        List<String> lineas = Files.readAllLines(fichero);
        List<String[]> filas = new ArrayList<>();
        for (int i = 1; i < lineas.size(); i++) {
            filas.add(lineas.get(i).split(SEP));
        }
        return filas;
    }
}
