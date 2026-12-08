package apuntes.dao;

import apuntes.model.Contacto;

import java.io.IOException;
import java.util.List;

/*
 * ==========================================================================
 *  CAPA DAO · Interfaz
 * ==========================================================================
 *  DAO = Data Access Object. Es la ÚNICA capa que toca ficheros (o la BD).
 *
 *  La interfaz dice QUÉ se puede hacer; cada clase que la implementa dice
 *  CÓMO (CSV, JSON, XML, binario...). El service solo conoce la interfaz, así
 *  que cambiar de formato = cambiar una línea de config.properties.
 *
 *  En el tema de JDBC será igual: un ContactoDAO que por dentro usa SQL.
 *
 *    ContactoDAO (interfaz)
 *      ├── ContactoCsvDAO         CSV a mano (split)
 *      ├── ContactoCommonsCsvDAO  CSV con Apache Commons CSV
 *      ├── ContactoJsonDAO        JSON con Jackson (ObjectMapper)
 *      ├── ContactoXmlDAO         XML con Jackson (XmlMapper)
 *      └── ContactoBinDAO         binario con ObjectStreams (Serializable)
 * ==========================================================================
 */
public interface ContactoDAO {

    // Lee todos los contactos. Si el fichero no existe, lista vacía (no es un error)
    List<Contacto> leerTodos() throws IOException;

    // Guarda todos los contactos, SUSTITUYENDO el fichero entero
    void guardarTodos(List<Contacto> contactos) throws IOException;
}
