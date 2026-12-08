package apuntes.dao;

import apuntes.model.Agenda;
import apuntes.model.Contacto;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*
 * ==========================================================================
 *  CAPA DAO · XML con Jackson (XmlMapper)
 * ==========================================================================
 *  Funciona IGUAL que el JSON: XmlMapper es hijo de ObjectMapper, mismos
 *  métodos (writeValue, readValue...). Cambian dos cosas:
 *   - Hace falta un elemento raíz -> se guarda un objeto Agenda que envuelve la lista.
 *   - Anotaciones propias de XML: @JacksonXmlRootElement, @JacksonXmlProperty
 *     (isAttribute = true -> <contacto id="1">), @JacksonXmlElementWrapper.
 *
 *  Otras formas de XML que nombra el temario (teoría):
 *   - DOM:  carga el XML entero como un ÁRBOL de nodos. Muy flexible, más código
 *           y más memoria.
 *   - JAXB: mapea XML <-> objetos con anotaciones (@XmlRootElement...). Más
 *           sencillo que DOM, menos flexible.
 *   - Jackson XML: lo de esta clase. Lo más sencillo si ya usas Jackson.
 * ==========================================================================
 */
public class ContactoXmlDAO implements ContactoDAO {

    private final Path ruta;
    private final XmlMapper xml;

    public ContactoXmlDAO(Path ruta) {
        this.ruta = ruta;
        this.xml = new XmlMapper();
        xml.registerModule(new JavaTimeModule());
        xml.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        xml.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public List<Contacto> leerTodos() throws IOException {
        if (!Files.exists(ruta)) {
            return new ArrayList<>();
        }
        Agenda agenda = xml.readValue(ruta.toFile(), Agenda.class);
        return agenda.getContactos() == null ? new ArrayList<>() : new ArrayList<>(agenda.getContactos());
    }

    @Override
    public void guardarTodos(List<Contacto> contactos) throws IOException {
        if (ruta.getParent() != null) {
            Files.createDirectories(ruta.getParent());
        }
        xml.writeValue(ruta.toFile(), new Agenda(contactos));
    }
}
