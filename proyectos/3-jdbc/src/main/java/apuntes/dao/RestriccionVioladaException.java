package apuntes.dao;

/*
 *  Caso concreto: la BD ha rechazado el dato por una RESTRICCIÓN
 *  (UNIQUE repetido, clave foránea que no existe, NOT NULL...).
 *  Viene de SQLIntegrityConstraintViolationException. Se separa porque el
 *  usuario sí puede arreglarlo (cambiar el email, elegir otro grupo...).
 */
public class RestriccionVioladaException extends PersistenciaException {

    private static final long serialVersionUID = 1L;

    public RestriccionVioladaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
