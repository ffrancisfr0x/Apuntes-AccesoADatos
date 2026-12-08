package apuntes.teoria;

import apuntes.config.HibernateUtil;
import apuntes.model.Mascota;
import apuntes.model.Vacuna;
import org.hibernate.SessionFactory;

import java.util.List;

/*
 * ==========================================================================
 *  TEORÍA 4 · Relación N-M (Mascota <-> Vacuna) y 1-1
 * ==========================================================================
 *  Necesita una TABLA INTERMEDIA (mascota_vacuna) con las dos claves foráneas.
 *   - Lado dueño (Mascota): @ManyToMany + @JoinTable(name, joinColumns, inverseJoinColumns)
 *   - Lado inverso (Vacuna): @ManyToMany(mappedBy = "vacunas")
 *  Se modifica el Set del LADO DUEÑO; Hibernate hace los INSERT/DELETE en la intermedia.
 *  (Si la tabla intermedia tuviera columnas propias, p. ej. fecha de vacunación,
 *   se modela como una entidad nueva con dos @ManyToOne.)
 *
 *  1-1 (no está en este proyecto): @OneToOne + @JoinColumn en un lado y
 *  @OneToOne(mappedBy = ...) en el otro, o compartiendo clave primaria con @MapsId.
 *  Ej.: Mascota 1-1 FichaMedica.
 * ==========================================================================
 */
public class T4_ManyToMany {

    public static void main(String[] args) {
        SessionFactory sf = HibernateUtil.getSessionFactory();

        // Mascotas con sus vacunas (left join fetch: también las que no tienen; distinct por las filas repetidas)
        List<Mascota> mascotas = sf.fromSession(s -> s.createSelectionQuery(
                "select distinct m from Mascota m left join fetch m.vacunas order by m.id", Mascota.class).getResultList());
        System.out.println("1) Vacunas de cada mascota:");
        mascotas.forEach(m -> System.out.println("   " + m.getNombre() + " -> " + m.getVacunas()));

        // Desde el lado inverso: qué mascotas tienen la vacuna de la rabia
        Vacuna rabia = sf.fromSession(s -> s.createSelectionQuery(
                "select v from Vacuna v left join fetch v.mascotas where v.nombre = 'Rabia'", Vacuna.class).getSingleResult());
        System.out.println("2) Con Rabia: " + rabia.getMascotas().stream().map(Mascota::getNombre).sorted().toList());

        // Añadir: Luna (5) se vacuna de Leucemia felina (3) -> INSERT en mascota_vacuna
        sf.inTransaction(s -> s.find(Mascota.class, 5).getVacunas().add(s.find(Vacuna.class, 3)));
        // Quitar: Toby (1) pierde Moquillo (2) -> DELETE en mascota_vacuna
        sf.inTransaction(s -> s.find(Mascota.class, 1).getVacunas().remove(s.find(Vacuna.class, 2)));

        sf.inSession(s -> {
            System.out.println("3) Luna ahora: " + s.find(Mascota.class, 5).getVacunas());
            System.out.println("   Toby ahora: " + s.find(Mascota.class, 1).getVacunas());
        });

        HibernateUtil.cerrar();
    }
}
