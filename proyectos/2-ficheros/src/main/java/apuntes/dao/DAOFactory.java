package apuntes.dao;

import java.nio.file.Path;

/*
 *  CAPA DAO · Factoría
 *  Devuelve el DAO que corresponde a un formato ("csv", "json"...).
 *  Gracias a esto el formato se elige en config.properties.
 */
public class DAOFactory {

    public static ContactoDAO crear(String formato, Path ruta) {
        return switch (formato.toLowerCase()) {
            case "csv" -> new ContactoCsvDAO(ruta);
            case "commonscsv" -> new ContactoCommonsCsvDAO(ruta);
            case "json" -> new ContactoJsonDAO(ruta);
            case "xml" -> new ContactoXmlDAO(ruta);
            case "dat" -> new ContactoBinDAO(ruta);
            default -> throw new IllegalArgumentException("Formato no soportado: " + formato);
        };
    }
}
