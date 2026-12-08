package apuntes.teoria;

import apuntes.model.Contacto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;

/*
 * ==========================================================================
 *  TEORÍA 7 · Las DOS serializaciones y cómo excluir un campo
 * ==========================================================================
 *                         BINARIA (ObjectStreams)      JSON / XML (Jackson)
 *  Requisito              implements Serializable       constructor vacío + get/set
 *  Excluir un campo       transient                     @JsonIgnore
 *  Renombrar un campo     (no se puede)                 @JsonProperty("nuevo")
 *  Formato de fecha       (no aplica)                   @JsonFormat(pattern=...)
 *  Resultado              bytes, solo Java              texto, cualquier lenguaje
 *
 *  Ojo: transient NO afecta a Jackson (sigue usando el getter). Por eso
 *  notasPrivadas lleva las DOS cosas en Contacto.
 * ==========================================================================
 */
public class T7_TransientYJsonIgnore {

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Contacto c = new Contacto(1, "Ana López", "ana@mail.com", LocalDate.of(2026, 9, 15));
        c.setNotasPrivadas("le debo 20 euros");
        System.out.println("Original:        " + c);

        // ---- Binario: a un array de bytes en memoria (igual que a un fichero) ----
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(c);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            Contacto leido = (Contacto) in.readObject();
            System.out.println("Tras binario:    " + leido + "   <- transient: notas = null");
        }

        // ---- JSON ----
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        System.out.println("\nComo JSON (sin notasPrivadas por @JsonIgnore, email como \"correo\"):");
        System.out.println(mapper.writeValueAsString(c));
    }
}
