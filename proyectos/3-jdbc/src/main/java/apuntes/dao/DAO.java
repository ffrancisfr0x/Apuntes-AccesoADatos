package apuntes.dao;

import java.util.List;
import java.util.Optional;

/*
 * ==========================================================================
 *  CAPA DAO · Interfaz genérica CRUD   DAO<T, ID>
 * ==========================================================================
 *  T  = la entidad (Contacto, Grupo...)      ID = el tipo de su clave (Integer)
 *
 *  Las operaciones que tiene CUALQUIER entidad. Cada entidad tiene además su
 *  interfaz con sus consultas propias (ContactoDAO, GrupoDAO), y una clase que
 *  la implementa con JDBC (ContactoDAOJdbc...).
 *
 *  Optional: "puede que no haya resultado". Mejor que devolver null.
 *  boolean en actualizar/eliminar: false = no había ninguna fila con ese id.
 *  No declaran SQLException: los fallos salen como PersistenciaException.
 * ==========================================================================
 */
public interface DAO<T, ID> {

    List<T> listarTodos();

    Optional<T> buscarPorId(ID id);

    T insertar(T entidad);              // devuelve la entidad con el id generado

    boolean actualizar(T entidad);

    boolean eliminar(ID id);
}
