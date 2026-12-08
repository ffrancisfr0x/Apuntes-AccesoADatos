package apuntes.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/*
 * ==========================================================================
 *  CAPA MODELO · Contacto
 * ==========================================================================
 *  Solo DATOS: atributos, constructores, getters/setters, equals, toString.
 *  Ni ficheros ni reglas (las reglas van en el service).
 *
 *  Es una clase normal (POJO), no un record, porque:
 *   - Jackson y XML necesitan constructor VACÍO + getters/setters.
 *   - transient solo se puede poner en atributos de una clase.
 *  Con Lombok sería:  @Data @NoArgsConstructor @AllArgsConstructor
 *
 *  ANOTACIONES DE JACKSON  -> personalizan la serialización a JSON/XML
 *  ------------------------------------------------------------------------
 *  @JsonPropertyOrder({...})  orden de los campos en el JSON
 *  @JsonProperty("correo")    en el JSON el campo se llama "correo", no "email"
 *  @JsonFormat(pattern=...)   la fecha sale como "15/09/2026"
 *  @JsonIgnore                ese campo NO aparece en el JSON
 *  @JacksonXmlProperty(isAttribute = true)
 *                             en XML el id va como ATRIBUTO: <contacto id="1">
 *                             (en JSON no tiene ningún efecto)
 *
 *  Serializable + transient   -> para la serialización BINARIA (ObjectStreams)
 * ==========================================================================
 */
@JsonPropertyOrder({"id", "nombre"})
public class Contacto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;   // versión de la clase (binario)

    @JacksonXmlProperty(isAttribute = true)
    private int id;

    private String nombre;

    @JsonProperty("correo")
    private String email;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate fechaAlta;

    // No se guarda NI en binario (transient) NI en JSON/XML (@JsonIgnore)
    @JsonIgnore
    private transient String notasPrivadas;

    // Constructor vacío: OBLIGATORIO para que Jackson pueda crear el objeto al leer
    public Contacto() {
    }

    public Contacto(int id, String nombre, String email, LocalDate fechaAlta) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.fechaAlta = fechaAlta;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(LocalDate fechaAlta) { this.fechaAlta = fechaAlta; }

    public String getNotasPrivadas() { return notasPrivadas; }
    public void setNotasPrivadas(String notasPrivadas) { this.notasPrivadas = notasPrivadas; }

    // Dos contactos son iguales si tienen los mismos datos (las notas no cuentan)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Contacto c)) return false;
        return id == c.id && Objects.equals(nombre, c.nombre)
                && Objects.equals(email, c.email) && Objects.equals(fechaAlta, c.fechaAlta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, email, fechaAlta);
    }

    @Override
    public String toString() {
        return "Contacto{id=" + id + ", nombre='" + nombre + "', email='" + email
                + "', fechaAlta=" + fechaAlta + ", notasPrivadas='" + notasPrivadas + "'}";
    }
}
