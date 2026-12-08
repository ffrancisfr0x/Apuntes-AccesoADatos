package apuntes.repository;

import apuntes.model.Mascota;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * ==========================================================================
 *  PATRÓN REPOSITORY · Interfaz de Mascota
 * ==========================================================================
 *  Repository = el DAO de los apuntes de JDBC con otro nombre: la capa que
 *  habla con la BD. El service solo conoce la INTERFAZ (así se puede probar
 *  con Mockito sin base de datos). La implementación está en
 *  repository/hibernate/MascotaRepositoryHibernate.
 * ==========================================================================
 */
public interface MascotaRepository {

    List<Mascota> listarConDuenio();                     // join fetch

    List<Mascota> buscarPorNombre(String texto);

    Optional<Mascota> buscarPorId(int id);

    Optional<Mascota> buscarConVacunas(int id);          // join fetch de la N-M

    Mascota guardar(Mascota mascota, int duenioId);      // persist

    boolean actualizarPeso(int id, double peso);         // dirty checking

    boolean eliminar(int id);                            // remove

    Map<String, Long> contarPorEspecie();                // group by

    void vacunar(int mascotaId, int vacunaId);           // añadir a la N-M
}
