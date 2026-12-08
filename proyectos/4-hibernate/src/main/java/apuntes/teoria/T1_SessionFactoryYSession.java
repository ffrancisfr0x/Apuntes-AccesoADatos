package apuntes.teoria;

import apuntes.config.HibernateUtil;
import apuntes.model.Mascota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/*
 * ==========================================================================
 *  TEORÍA 1 · ORM, SessionFactory, Session y el flujo de trabajo
 * ==========================================================================
 *  ORM (Object-Relational Mapping): convierte entre objetos Java y tablas.
 *  Resuelve el "desajuste objeto-relacional": objetos con referencias y
 *  herencia frente a tablas con filas y claves foráneas.
 *    + Menos código (sin SQL a mano ni mapRow), independencia de la BD,
 *      caché, relaciones como objetos.
 *    - Curva de aprendizaje, menos control del SQL, puede ser más lento si
 *      se usa mal (problema N+1, cargas LAZY).
 *
 *  JPA (Jakarta Persistence) = la ESPECIFICACIÓN estándar (anotaciones
 *  @Entity..., EntityManager, JPQL). Hibernate = una IMPLEMENTACIÓN de JPA,
 *  con extras propios (Session, HQL, @Formula...).
 *
 *  Session (Hibernate) vs EntityManager (JPA estándar): hacen lo mismo;
 *  Session tiene métodos propios de Hibernate, EntityManager es portable.
 *
 *  FLUJO CLÁSICO:  inicializar Hibernate -> abrir sesión -> empezar transacción
 *                  -> operar -> commit (o rollback) -> cerrar sesión
 *  FLUJO MODERNO:  sf.inTransaction(s -> ...)   hace todo lo anterior solo
 * ==========================================================================
 */
public class T1_SessionFactoryYSession {

    public static void main(String[] args) {
        // 1. Inicializar Hibernate (una vez por aplicación)
        SessionFactory sf = HibernateUtil.getSessionFactory();
        System.out.println("SessionFactory creada: conexión y mapeo correctos");

        // ---------- FLUJO CLÁSICO (el del temario) ----------
        Session session = sf.openSession();                  // 2. obtener la sesión
        Transaction tx = null;
        try {
            tx = session.beginTransaction();                 // 3. iniciar la transacción
            Mascota m = session.find(Mascota.class, 1);      // 4. operar con los datos
            System.out.println("Clásico: " + m);
            tx.commit();                                     // 5. confirmar
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();                               //    o deshacer si algo falla
            }
            throw e;
        } finally {
            session.close();                                 // 6. cerrar SIEMPRE
        }

        // ---------- MISMO RESULTADO con los métodos de la SessionFactory ----------
        Mascota m = sf.fromSession(s -> s.find(Mascota.class, 1));     // abre y cierra solo
        System.out.println("fromSession: " + m);

        // inTransaction: commit automático al acabar, rollback automático si hay excepción
        sf.inTransaction(s -> s.find(Mascota.class, 1).setNotaTemporal("solo en memoria"));
        System.out.println("inTransaction terminado (commit automático)");

        HibernateUtil.cerrar();
    }
}
