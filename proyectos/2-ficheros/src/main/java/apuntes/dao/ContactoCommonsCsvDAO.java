package apuntes.dao;

import apuntes.model.Contacto;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * ==========================================================================
 *  CAPA DAO · CSV con Apache Commons CSV  (lo que recomienda el temario)
 * ==========================================================================
 *  Ventaja frente al split: entiende comillas, separadores dentro de un dato
 *  ("López, Ana"), saltos de línea... y lees por NOMBRE de columna.
 *
 *  CSVFormat  = cómo es el fichero (separador, cabecera...)
 *  CSVParser  = lee: se recorre con un for, cada fila es un CSVRecord
 *  CSVRecord  = una fila: fila.get("nombre")
 *  CSVPrinter = escribe: printer.printRecord(dato1, dato2, ...)
 *
 *  Ojo: hacen falta DOS formatos. Al leer, la cabecera se SALTA
 *  (setSkipHeaderRecord(true)); al escribir, se tiene que IMPRIMIR.
 * ==========================================================================
 */
public class ContactoCommonsCsvDAO implements ContactoDAO {

    private static final String[] COLUMNAS = {"id", "nombre", "email", "fechaAlta"};

    private static final CSVFormat LECTURA = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader(COLUMNAS)
            .setSkipHeaderRecord(true)          // la primera línea es la cabecera: no es un contacto
            .build();

    private static final CSVFormat ESCRITURA = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader(COLUMNAS)                // la escribe automáticamente al principio
            .build();

    private final Path ruta;

    public ContactoCommonsCsvDAO(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    public List<Contacto> leerTodos() throws IOException {
        List<Contacto> contactos = new ArrayList<>();
        if (!Files.exists(ruta)) {
            return contactos;
        }
        try (Reader r = Files.newBufferedReader(ruta);
             CSVParser parser = CSVParser.parse(r, LECTURA)) {
            for (CSVRecord fila : parser) {
                contactos.add(new Contacto(
                        Integer.parseInt(fila.get("id")),
                        fila.get("nombre"),
                        fila.get("email"),
                        LocalDate.parse(fila.get("fechaAlta"))));
            }
        }
        return contactos;
    }

    @Override
    public void guardarTodos(List<Contacto> contactos) throws IOException {
        if (ruta.getParent() != null) {
            Files.createDirectories(ruta.getParent());
        }
        try (Writer w = Files.newBufferedWriter(ruta);
             CSVPrinter printer = new CSVPrinter(w, ESCRITURA)) {
            for (Contacto c : contactos) {
                printer.printRecord(c.getId(), c.getNombre(), c.getEmail(), c.getFechaAlta());
            }
        }
    }
}
