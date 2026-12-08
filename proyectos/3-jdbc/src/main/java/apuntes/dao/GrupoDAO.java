package apuntes.dao;

import apuntes.model.Contacto;
import apuntes.model.Grupo;

import java.util.Optional;

/*  CAPA DAO · Interfaz de Grupo  */
public interface GrupoDAO extends DAO<Grupo, Integer> {

    Optional<Grupo> buscarPorNombre(String nombre);

    // TRANSACCIÓN: crea el grupo y su primer contacto. O las dos cosas, o ninguna.
    Grupo crearConPrimerContacto(Grupo grupo, Contacto contacto);
}
