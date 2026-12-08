package apuntes.repository.hibernate;

import apuntes.model.Duenio;
import apuntes.model.Especie;
import apuntes.model.Mascota;
import apuntes.model.Vacuna;
import apuntes.repository.MascotaRepository;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/*
 * ==========================================================================
 *  REPOSITORY de Mascota con Hibernate
 * ==========================================================================
 *  Compara con MascotaDAOJdbc: no hay Connection, ni PreparedStatement, ni
 *  ResultSet, ni mapRow. Hibernate convierte filas <-> objetos solo.
 *
 *  Los 4 métodos de la SessionFactory (abren y CIERRAN la sesión solos):
 *    sf.inSession(s -> ...)            sesión sin transacción, no devuelve nada
 *    sf.fromSession(s -> ...)          sesión sin transacción, DEVUELVE algo   (consultas)
 *    sf.inTransaction(s -> ...)        con transacción: commit al acabar, rollback si
 *                                      hay excepción; no devuelve nada         (cambios)
 *    sf.fromTransaction(s -> ...)      con transacción y DEVUELVE algo
 *
 *  HQL: se consulta sobre CLASES y ATRIBUTOS (Mascota, m.nombre), no sobre
 *  tablas y columnas (mascota, fecha_nacimiento). Parámetros con :nombre.
 * ==========================================================================
 */
public class MascotaRepositoryHibernate implements MascotaRepository {

    private final SessionFactory sf;

    public MascotaRepositoryHibernate(SessionFactory sf) {
        this.sf = sf;
    }

    // "join fetch": trae el dueño en la MISMA consulta. Sin él, al imprimir m.getDuenio().getNombre()
    // fuera de la sesión saltaría LazyInitializationException (duenio es LAZY).
    @Override
    public List<Mascota> listarConDuenio() {
        return sf.fromSession(s -> s.createSelectionQuery(
                        "select m from Mascota m join fetch m.duenio order by m.nombre", Mascota.class)
                .getResultList());
    }

    @Override
    public List<Mascota> buscarPorNombre(String texto) {
        return sf.fromSession(s -> s.createSelectionQuery(
                        "from Mascota m where lower(m.nombre) like :texto order by m.nombre", Mascota.class)
                .setParameter("texto", "%" + texto.toLowerCase() + "%")
                .getResultList());
    }

    // find: busca por clave primaria. Devuelve null si no existe -> Optional.ofNullable
    @Override
    public Optional<Mascota> buscarPorId(int id) {
        return sf.fromSession(s -> Optional.ofNullable(s.find(Mascota.class, id)));
    }

    // "left join fetch": trae las vacunas aunque no tenga ninguna
    @Override
    public Optional<Mascota> buscarConVacunas(int id) {
        return sf.fromSession(s -> s.createSelectionQuery(
                        "select m from Mascota m join fetch m.duenio left join fetch m.vacunas where m.id = :id",
                        Mascota.class)
                .setParameter("id", id)
                .uniqueResultOptional());
    }

    // persist: TRANSITORIO -> PERSISTENTE. Al hacer commit se lanza el INSERT y se rellena el id.
    // getReference: "un Duenio con este id" sin hacer SELECT (solo hace falta su id para la FK).
    @Override
    public Mascota guardar(Mascota mascota, int duenioId) {
        sf.inTransaction(s -> {
            mascota.setDuenio(s.getReference(Duenio.class, duenioId));
            s.persist(mascota);
        });
        return mascota;                     // ya tiene id
    }

    // DIRTY CHECKING: la mascota que devuelve find está "vigilada" por la sesión.
    // Basta con cambiarla: al hacer commit Hibernate ve el cambio y lanza el UPDATE.
    // No hace falta llamar a ningún update() ni merge().
    @Override
    public boolean actualizarPeso(int id, double peso) {
        return sf.fromTransaction(s -> {
            Mascota m = s.find(Mascota.class, id);
            if (m == null) {
                return false;
            }
            m.setPeso(peso);
            return true;
        });
    }

    // remove: PERSISTENTE -> ELIMINADO. Para borrar hay que tenerla cargada (find) en ESTA sesión.
    // Las filas de mascota_vacuna se borran solas (Mascota es el lado dueño de la N-M).
    @Override
    public boolean eliminar(int id) {
        return sf.fromTransaction(s -> {
            Mascota m = s.find(Mascota.class, id);
            if (m == null) {
                return false;
            }
            s.remove(m);
            return true;
        });
    }

    // Proyección con agregado: cada fila es un Object[] {Especie, Long}
    @Override
    public Map<String, Long> contarPorEspecie() {
        List<Object[]> filas = sf.fromSession(s -> s.createSelectionQuery(
                        "select m.especie, count(m) from Mascota m group by m.especie", Object[].class)
                .getResultList());
        Map<String, Long> resultado = new TreeMap<>();
        for (Object[] fila : filas) {
            resultado.put(((Especie) fila[0]).name(), (Long) fila[1]);
        }
        return resultado;
    }

    // N-M: se añade al Set del lado DUEÑO (Mascota.vacunas); al hacer commit -> INSERT en mascota_vacuna
    @Override
    public void vacunar(int mascotaId, int vacunaId) {
        sf.inTransaction(s -> {
            Mascota m = s.find(Mascota.class, mascotaId);
            Vacuna v = s.find(Vacuna.class, vacunaId);
            m.getVacunas().add(v);
        });
    }
}
