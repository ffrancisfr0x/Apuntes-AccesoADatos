package apuntes.dao;

import apuntes.model.Contacto;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/*  CAPA DAO · Interfaz de Contacto: CRUD heredado + consultas propias  */
public interface ContactoDAO extends DAO<Contacto, Integer> {

    Optional<Contacto> buscarPorEmail(String email);

    List<Contacto> buscarPorNombre(String texto);        // LIKE '%texto%'

    List<Contacto> listarPorGrupo(int grupoId);

    Map<String, Integer> contarPorGrupo();               // GROUP BY
}
