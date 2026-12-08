package apuntes.teoria;

import apuntes.config.HibernateUtil;
import apuntes.model.Especie;
import apuntes.model.Mascota;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/*
 * ==========================================================================
 *  TEORÍA 5 · HQL (Hibernate Query Language)
 * ==========================================================================
 *  Parecido a SQL, pero sobre CLASES y ATRIBUTOS:
 *     SQL:  SELECT * FROM mascota WHERE fecha_nacimiento > ...
 *     HQL:  from Mascota m where m.fechaNacimiento > ...
 *  El "select m" se puede omitir si devuelves la entidad entera.
 *  Las relaciones se recorren con puntos (m.duenio.nombre) -> JOIN implícito.
 *
 *  Métodos (Hibernate 6/7):
 *   s.createSelectionQuery(hql, Tipo.class)   para SELECT
 *   s.createMutationQuery(hql)                para UPDATE / DELETE masivos
 *   .setParameter("nombre", valor)            parámetros :nombre (nunca concatenar)
 *   .getResultList()                          lista
 *   .getSingleResult()                        exactamente uno (si no, excepción)
 *   .uniqueResultOptional()                   cero o uno -> Optional
 *   .setFirstResult(n) / .setMaxResults(n)    paginación (LIMIT/OFFSET)
 *   .executeUpdate()                          nº de filas afectadas (UPDATE/DELETE)
 *  (En el temario sale session.createQuery(...).list(): es la forma antigua.)
 * ==========================================================================
 */
public class T5_Hql {

    public static void main(String[] args) {
        SessionFactory sf = HibernateUtil.getSessionFactory();

        sf.inSession(s -> {
            // 1. Filtro con parámetro y orden
            List<Mascota> perros = s.createSelectionQuery(
                            "from Mascota m where m.especie = :esp order by m.peso desc", Mascota.class)
                    .setParameter("esp", Especie.PERRO)
                    .getResultList();
            System.out.println("1) Perros por peso: " + perros);

            // 2. Varias condiciones, between y like
            List<Mascota> medianas = s.createSelectionQuery(
                            "from Mascota m where m.peso between :min and :max and lower(m.nombre) like :t", Mascota.class)
                    .setParameter("min", 2.0).setParameter("max", 15.0).setParameter("t", "%a%")
                    .getResultList();
            System.out.println("2) Entre 2 y 15 kg con 'a': " + medianas);

            // 3. JOIN implícito recorriendo la relación
            List<String> deLaura = s.createSelectionQuery(
                            "select m.nombre from Mascota m where m.duenio.nombre = :n order by m.nombre", String.class)
                    .setParameter("n", "Laura Gómez")
                    .getResultList();
            System.out.println("3) Mascotas de Laura: " + deLaura);

            // 4. Funciones de agregado: un solo resultado
            Long total = s.createSelectionQuery("select count(m) from Mascota m", Long.class).getSingleResult();
            Double media = s.createSelectionQuery("select avg(m.peso) from Mascota m", Double.class).getSingleResult();
            Double maximo = s.createSelectionQuery("select max(m.peso) from Mascota m", Double.class).getSingleResult();
            System.out.printf("4) Total %d · peso medio %.2f kg · máximo %.2f kg%n", total, media, maximo);

            // 5. group by + having: cada fila es un Object[]
            List<Object[]> porDuenio = s.createSelectionQuery(
                    "select m.duenio.nombre, count(m) from Mascota m group by m.duenio.nombre having count(m) > 1 order by m.duenio.nombre",
                    Object[].class).getResultList();
            System.out.print("5) Dueños con más de 1 mascota:");
            porDuenio.forEach(f -> System.out.print(" " + f[0] + "=" + f[1]));
            System.out.println();

            // 6. Proyección a un DTO con "select new"
            List<ResumenMascota> resumen = s.createSelectionQuery(
                    "select new apuntes.teoria.ResumenMascota(m.nombre, m.duenio.nombre, m.peso) from Mascota m order by m.nombre",
                    ResumenMascota.class).getResultList();
            System.out.println("6) DTO: " + resumen.get(0));

            // 7. Cero o uno
            Optional<Mascota> nadie = s.createSelectionQuery("from Mascota m where m.nombre = :n", Mascota.class)
                    .setParameter("n", "Inventada").uniqueResultOptional();
            System.out.println("7) ¿Existe 'Inventada'? " + nadie.isPresent());

            // 8. Paginación: página 2 de 2 en 2
            List<Mascota> pagina2 = s.createSelectionQuery("from Mascota m order by m.id", Mascota.class)
                    .setFirstResult(2).setMaxResults(2).getResultList();
            System.out.println("8) Página 2 (de 2 en 2): " + pagina2);
        });

        // 9. UPDATE masivo: necesita transacción. Ojo: NO pasa por el dirty checking
        int filas = sf.fromTransaction(s -> s.createMutationQuery(
                        "update Mascota m set m.peso = m.peso + 0.5 where m.especie = :esp")
                .setParameter("esp", Especie.GATO)
                .executeUpdate());
        System.out.println("9) Gatos engordados 0.5 kg: " + filas + " filas");
        sf.inTransaction(s -> s.createMutationQuery("update Mascota m set m.peso = m.peso - 0.5 where m.especie = :esp")
                .setParameter("esp", Especie.GATO).executeUpdate());      // lo dejamos como estaba

        HibernateUtil.cerrar();
    }
}
