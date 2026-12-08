package apuntes.dao;

import apuntes.model.Contacto;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*
 * ==========================================================================
 *  CAPA DAO · Binario con ObjectStreams  ("persistencia de objetos")
 * ==========================================================================
 *  Serializar   = convertir el estado de un objeto en BYTES
 *  Deserializar = reconstruir el objeto a partir de esos bytes
 *
 *  Requisitos:
 *   - La clase implements Serializable (interfaz MARCADORA: no tiene métodos)
 *     y TODOS sus atributos también (String, LocalDate, ArrayList... lo son).
 *     Si no -> NotSerializableException.
 *   - Atributos transient: no se guardan (al leer valen null / 0 / false).
 *   - serialVersionUID: si cambia la clase y no coincide -> InvalidClassException.
 *
 *  Excepciones que hay que tratar (temario):
 *   IOException, ClassNotFoundException, ObjectStreamException
 *
 *  Frente a CSV/JSON: una línea guarda la lista entera con todo dentro, pero
 *  el fichero no lo lee una persona, solo sirve para Java y se rompe si cambias
 *  la clase. Uso típico: copias de seguridad (.dat).
 * ==========================================================================
 */
public class ContactoBinDAO implements ContactoDAO {

    private final Path ruta;

    public ContactoBinDAO(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    @SuppressWarnings("unchecked")          // el cast de Object a List no se puede comprobar
    public List<Contacto> leerTodos() throws IOException {
        if (!Files.exists(ruta)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(ruta.toFile()))) {
            return (List<Contacto>) entrada.readObject();      // devuelve Object -> cast
        } catch (ClassNotFoundException e) {
            throw new IOException("El fichero " + ruta + " no contiene contactos", e);
        }
    }

    @Override
    public void guardarTodos(List<Contacto> contactos) throws IOException {
        if (ruta.getParent() != null) {
            Files.createDirectories(ruta.getParent());
        }
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(ruta.toFile()))) {
            salida.writeObject(new ArrayList<>(contactos));    // ArrayList es Serializable
        }
    }
}
