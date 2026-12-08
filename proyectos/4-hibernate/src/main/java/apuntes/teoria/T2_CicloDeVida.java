package apuntes.teoria;

import apuntes.config.HibernateUtil;
import apuntes.model.Duenio;
import apuntes.model.Especie;
import apuntes.model.Mascota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.time.LocalDate;

/*
 * ==========================================================================
 *  TEORÍA 2 · Ciclo de vida de una entidad y DIRTY CHECKING
 * ==========================================================================
 *
 *        new                persist()              commit/close()
 *   ──────────► TRANSITORIO ─────────► PERSISTENTE ─────────────► SEPARADO
 *                (sin id,               (la sesión la vigila:      (detached: los
 *                 sin fila)              los cambios se guardan      cambios ya NO
 *                                        solos al hacer commit)      se guardan)
 *                                  ▲        │ remove()                 │
 *                       find()/HQL │        ▼                          │ merge()
 *                                  │     ELIMINADO ── commit ─► DELETE │
 *                                  └───────────────────────────────────┘
 *
 *  - persist(obj): transitorio -> persistente (INSERT)
 *  - find(Clase, id): devuelve un objeto PERSISTENTE (o null)
 *  - DIRTY CHECKING: al hacer commit/flush, Hibernate compara cada objeto
 *    persistente con cómo estaba al cargarlo y lanza UPDATE de lo que cambió.
 *  - merge(obj): copia el estado de un objeto SEPARADO en uno persistente y
 *    DEVUELVE ese persistente (el que le pasas sigue separado).
 *  - remove(obj): persistente -> eliminado (DELETE al hacer commit)
 *  - evict(obj): separa UN objeto · clear(): separa todos · close(): cierra la sesión
 *
 *  En Hibernate 7 ya NO existen save(), update(), saveOrUpdate() ni delete():
 *  se usan persist(), merge() y remove(). get() y load() están obsoletos: find()
 *  y getReference().
 *
 *  Mira las líneas "Hibernate: ..." para ver cuándo lanza cada SQL.
 * ==========================================================================
 */
public class T2_CicloDeVida {

    public static void main(String[] args) {
        SessionFactory sf = HibernateUtil.getSessionFactory();

        // ---------------- TRANSITORIO ----------------
        Mascota coco = new Mascota("Coco", Especie.OTRO, LocalDate.of(2024, 1, 15), 0.5);
        System.out.println("1) TRANSITORIO: id = " + coco.getId() + " (aún no está en la BD)");

        // ---------------- PERSISTENTE + dirty checking ----------------
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            coco.setDuenio(s.getReference(Duenio.class, 1));
            s.persist(coco);                                     // INSERT (con IDENTITY, inmediato)
            System.out.println("2) PERSISTENTE: id = " + coco.getId() + ", ¿la vigila la sesión? " + s.contains(coco));
            coco.setPeso(0.7);                                   // ningún update()...
            System.out.println("   cambio el peso a 0.7 sin llamar a nada");
            tx.commit();                                         // ...y aquí sale el UPDATE
        }

        // ---------------- SEPARADO ----------------
        coco.setPeso(9.9);                                       // la sesión está cerrada
        double enBD = sf.fromSession(s -> s.find(Mascota.class, coco.getId()).getPeso());
        System.out.println("3) SEPARADO: en memoria 9.9, en la BD " + enBD + "  <- el cambio NO se guardó");

        // ---------------- merge: separado -> persistente ----------------
        Mascota gestionada = sf.fromTransaction(s -> s.merge(coco));
        System.out.println("4) merge: ahora en la BD pesa " + sf.fromSession(s -> s.find(Mascota.class, coco.getId()).getPeso())
                + "  (merge devuelve otra instancia: ¿es la misma? " + (gestionada == coco) + ")");

        // ---------------- evict: sacar un objeto de la vigilancia ----------------
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            Mascota m = s.find(Mascota.class, coco.getId());
            s.evict(m);                                          // ya no la vigila
            m.setPeso(100);
            tx.commit();                                         // no hay UPDATE
        }
        System.out.println("5) evict: peso en la BD sigue " + sf.fromSession(s -> s.find(Mascota.class, coco.getId()).getPeso()));

        // ---------------- ELIMINADO ----------------
        sf.inTransaction(s -> s.remove(s.find(Mascota.class, coco.getId())));   // DELETE
        System.out.println("6) ELIMINADO: ¿existe? " + (sf.fromSession(s -> s.find(Mascota.class, coco.getId())) != null));

        // ---------------- Caché de primer nivel ----------------
        sf.inSession(s -> {
            Mascota a = s.find(Mascota.class, 1);                // SELECT
            Mascota b = s.find(Mascota.class, 1);                // sin SELECT: ya está en la sesión
            System.out.println("7) Caché de primer nivel: dos find del mismo id -> mismo objeto? " + (a == b));
        });

        HibernateUtil.cerrar();
    }
}
