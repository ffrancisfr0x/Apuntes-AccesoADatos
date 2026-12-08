package apuntes.dao;

import apuntes.model.Contacto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*
 * ==========================================================================
 *  CAPA DAO · JSON con Jackson (ObjectMapper)
 * ==========================================================================
 *  SERIALIZAR   = objeto Java -> JSON    writeValue(fichero, obj)
 *                                        writeValueAsString(obj)  -> String
 *  DESERIALIZAR = JSON -> objeto Java    readValue(fichero, Tipo.class)
 *
 *  Cómo queda el JSON lo deciden las ANOTACIONES de la clase Contacto
 *  (@JsonProperty, @JsonIgnore, @JsonFormat...).
 *
 *  Configuración del mapper:
 *   - registerModule(new JavaTimeModule())  sin esto, error con LocalDate
 *   - disable(WRITE_DATES_AS_TIMESTAMPS)     fecha como texto, no [2026,9,15]
 *   - enable(INDENT_OUTPUT)                  con sangría, legible
 *
 *  LISTAS: List<Contacto>.class no existe en Java (borrado de tipos), por eso
 *  se usa new TypeReference<List<Contacto>>() {}.
 *
 *  Si el JSON está mal escrito: JsonProcessingException (hija de IOException).
 *
 *  Así queda:
 *   [ {
 *     "id" : 1,
 *     "nombre" : "Ana López",
 *     "correo" : "ana@mail.com",       <- @JsonProperty("correo")
 *     "fechaAlta" : "15/09/2026"       <- @JsonFormat
 *   } ]                                <- notasPrivadas no sale: @JsonIgnore
 * ==========================================================================
 */
public class ContactoJsonDAO implements ContactoDAO {

    private final Path ruta;
    private final ObjectMapper mapper;

    public ContactoJsonDAO(Path ruta) {
        this.ruta = ruta;
        this.mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public List<Contacto> leerTodos() throws IOException {
        if (!Files.exists(ruta)) {
            return new ArrayList<>();
        }
        List<Contacto> leidos = mapper.readValue(ruta.toFile(), new TypeReference<List<Contacto>>() {});
        return new ArrayList<>(leidos);
    }

    @Override
    public void guardarTodos(List<Contacto> contactos) throws IOException {
        if (ruta.getParent() != null) {
            Files.createDirectories(ruta.getParent());
        }
        mapper.writeValue(ruta.toFile(), contactos);
    }

    // Un solo objeto <-> String JSON (sin fichero). Útil para ver cómo queda.
    public String aTexto(Contacto c) throws JsonProcessingException {
        return mapper.writeValueAsString(c);
    }

    public Contacto desdeTexto(String json) throws JsonProcessingException {
        return mapper.readValue(json, Contacto.class);       // un objeto: basta con .class
    }
}
