package apuntes.dao;

/*
 *  CAPA DAO · Excepción propia de acceso a datos
 *
 *  Buena práctica del temario: "No exponer SQLException fuera de la capa DAO".
 *  El DAO captura la SQLException (checked) y lanza esta (unchecked, hija de
 *  RuntimeException), guardando la original como "causa" para depurar.
 *  Así el service y el Main no dependen de java.sql.
 */
public class PersistenciaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
