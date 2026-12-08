package apuntes.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.ArrayList;
import java.util.List;

/*
 *  CAPA MODELO · Agenda  (solo para XML)
 *
 *  Un XML necesita UN elemento raíz que lo envuelva todo. Esta clase es ese
 *  "envoltorio" de la lista. Resultado:
 *
 *    <agenda>
 *      <contactos>
 *        <contacto id="1">
 *          <nombre>Ana López</nombre>
 *          <correo>ana@mail.com</correo>
 *          <fechaAlta>15/09/2026</fechaAlta>
 *        </contacto>
 *        ...
 *      </contactos>
 *    </agenda>
 */
@JacksonXmlRootElement(localName = "agenda")
public class Agenda {

    @JacksonXmlElementWrapper(localName = "contactos")   // la etiqueta que envuelve la lista
    @JacksonXmlProperty(localName = "contacto")          // la etiqueta de cada elemento
    private List<Contacto> contactos = new ArrayList<>();

    public Agenda() {
    }

    public Agenda(List<Contacto> contactos) {
        this.contactos = new ArrayList<>(contactos);
    }

    public List<Contacto> getContactos() { return contactos; }
    public void setContactos(List<Contacto> contactos) { this.contactos = contactos; }
}
