package apuntes.teoria;

import apuntes.config.HibernateUtil;
import apuntes.model.Especie;
import apuntes.model.Mascota;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.hibernate.SessionFactory;

import java.util.ArrayList;
import java.util.List;

/*
 * ==========================================================================
 *  TEORÍA 6 · Criteria API (consultas con objetos en vez de texto)
 * ==========================================================================
 *  La misma consulta que en HQL, pero construida con métodos Java:
 *   CriteriaBuilder cb    fábrica de condiciones (equal, gt, like, and, desc...)
 *   CriteriaQuery<T> cq   la consulta
 *   Root<T> m             el "from Mascota m"
 *  Ventaja: consultas DINÁMICAS (filtros opcionales) sin concatenar cadenas,
 *  y errores de tipos en compilación. Inconveniente: más larga que el HQL.
 * ==========================================================================
 */
public class T6_CriteriaApi {

    public static void main(String[] args) {
        SessionFactory sf = HibernateUtil.getSessionFactory();

        // HQL equivalente: from Mascota m where m.especie = PERRO and m.peso > 10 order by m.peso desc
        List<Mascota> perrosGrandes = sf.fromSession(s -> {
            CriteriaBuilder cb = s.getCriteriaBuilder();
            CriteriaQuery<Mascota> cq = cb.createQuery(Mascota.class);
            Root<Mascota> m = cq.from(Mascota.class);
            cq.select(m)
                    .where(cb.and(
                            cb.equal(m.get("especie"), Especie.PERRO),
                            cb.gt(m.<Double>get("peso"), 10.0)))
                    .orderBy(cb.desc(m.get("peso")));
            return s.createQuery(cq).getResultList();
        });
        System.out.println("1) Perros de más de 10 kg: " + perrosGrandes);

        // Filtros opcionales: solo se añaden los que vienen con valor
        System.out.println("2) Solo especie GATO: " + buscar(sf, Especie.GATO, null));
        System.out.println("3) Solo nombre con 'o': " + buscar(sf, null, "o"));
        System.out.println("4) Sin filtros: " + buscar(sf, null, null).size() + " mascotas");

        HibernateUtil.cerrar();
    }

    static List<Mascota> buscar(SessionFactory sf, Especie especie, String texto) {
        return sf.fromSession(s -> {
            CriteriaBuilder cb = s.getCriteriaBuilder();
            CriteriaQuery<Mascota> cq = cb.createQuery(Mascota.class);
            Root<Mascota> m = cq.from(Mascota.class);
            List<Predicate> condiciones = new ArrayList<>();
            if (especie != null) {
                condiciones.add(cb.equal(m.get("especie"), especie));
            }
            if (texto != null) {
                condiciones.add(cb.like(cb.lower(m.get("nombre")), "%" + texto.toLowerCase() + "%"));
            }
            cq.select(m).where(condiciones.toArray(new Predicate[0])).orderBy(cb.asc(m.get("nombre")));
            return s.createQuery(cq).getResultList();
        });
    }
}
