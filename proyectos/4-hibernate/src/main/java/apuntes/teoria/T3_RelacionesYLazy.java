package apuntes.teoria;

import apuntes.config.HibernateUtil;
import apuntes.model.Duenio;
import apuntes.model.Especie;
import apuntes.model.Mascota;
import org.hibernate.LazyInitializationException;
import org.hibernate.SessionFactory;

import java.time.LocalDate;

/*
 * ==========================================================================
 *  TEORÍA 3 · Relaciones 1-N / N-1, CASCADE, FETCH y LazyInitializationException
 * ==========================================================================
 *  Duenio (1) ──── (N) Mascota
 *   - Lado N (Mascota): @ManyToOne + @JoinColumn(name = "dueno_id")  -> tiene la FK,
 *     es el lado DUEÑO de la relación: lo que manda es mascota.setDuenio(...)
 *   - Lado 1 (Duenio):  @OneToMany(mappedBy = "duenio") List<Mascota> mascotas
 *     -> lado inverso. Se usa addMascota() para mantener los DOS lados a la vez.
 *
 *  CASCADE (en el lado contenedor): propaga operaciones a las entidades hijas
 *    PERSIST  persist(dueño) guarda también sus mascotas
 *    MERGE    merge(dueño) propaga el merge
 *    REMOVE   remove(dueño) borra también sus mascotas
 *    ALL      todas (PERSIST, MERGE, REMOVE, REFRESH, DETACH)
 *  orphanRemoval = true: quitar una mascota de la lista la BORRA de la BD.
 *
 *  FETCH: cuándo se cargan las entidades relacionadas
 *    LAZY   cuando se accede a ellas (por defecto en @OneToMany y @ManyToMany)
 *    EAGER  junto con la entidad principal (por defecto en @ManyToOne y @OneToOne)
 *
 *  LazyInitializationException: acceder a algo LAZY con la sesión YA CERRADA.
 *  Soluciones: "join fetch" en la consulta (la buena), o usarlo dentro de la sesión.
 *  (Cambiar todo a EAGER "funciona" pero carga datos de más: mala práctica.)
 * ==========================================================================
 */
public class T3_RelacionesYLazy {

    public static void main(String[] args) {
        SessionFactory sf = HibernateUtil.getSessionFactory();

        // ---------------- 1. LazyInitializationException ----------------
        Duenio laura = sf.fromSession(s -> s.find(Duenio.class, 1));   // las mascotas NO se cargan (LAZY)
        try {
            System.out.println("Mascotas de Laura: " + laura.getMascotas().size());
        } catch (LazyInitializationException e) {
            System.out.println("1) LazyInitializationException: la sesión ya estaba cerrada");
        }

        // ---------------- 2. Solución: join fetch ----------------
        Duenio lauraConMascotas = sf.fromSession(s -> s.createSelectionQuery(
                        "select d from Duenio d left join fetch d.mascotas where d.id = :id", Duenio.class)
                .setParameter("id", 1)
                .getSingleResult());
        System.out.println("2) Con join fetch: " + lauraConMascotas.getNombre() + " tiene " + lauraConMascotas.getMascotas());

        // ---------------- 3. Navegar N-1 dentro de la sesión ----------------
        sf.inSession(s -> {
            Mascota rocky = s.find(Mascota.class, 3);
            System.out.println("3) Dentro de la sesión, Rocky es de " + rocky.getDuenio().getNombre()
                    + " (aquí Hibernate hace el SELECT del dueño al acceder)");
        });

        // ---------------- 4. CASCADE PERSIST: un persist guarda dueño + mascotas ----------------
        Duenio pepe = new Duenio("Pepe Sanz", "611000000");
        pepe.addMascota(new Mascota("Bolt", Especie.PERRO, LocalDate.of(2022, 5, 1), 9.0));
        pepe.addMascota(new Mascota("Kiwi", Especie.OTRO, LocalDate.of(2023, 8, 9), 0.3));
        sf.inTransaction(s -> s.persist(pepe));                 // 3 INSERT: dueño + 2 mascotas
        System.out.println("4) Cascade: dueño " + pepe.getId() + " con mascotas "
                + pepe.getMascotas().get(0).getId() + " y " + pepe.getMascotas().get(1).getId());

        // ---------------- 5. orphanRemoval: quitar de la lista = borrar ----------------
        sf.inTransaction(s -> {
            Duenio d = s.find(Duenio.class, pepe.getId());
            Mascota kiwi = d.getMascotas().stream().filter(x -> x.getNombre().equals("Kiwi")).findFirst().orElseThrow();
            d.removeMascota(kiwi);                              // Kiwi -> DELETE
        });
        long quedan = sf.fromSession(s -> s.createSelectionQuery(
                "select count(m) from Mascota m where m.duenio.id = :id", Long.class).setParameter("id", pepe.getId()).getSingleResult());
        System.out.println("5) orphanRemoval: a Pepe le quedan " + quedan + " mascota(s)");

        // ---------------- 6. CASCADE REMOVE: borrar el dueño borra sus mascotas ----------------
        sf.inTransaction(s -> s.remove(s.find(Duenio.class, pepe.getId())));
        System.out.println("6) Cascade remove: Pepe y Bolt borrados");

        HibernateUtil.cerrar();
    }
}
