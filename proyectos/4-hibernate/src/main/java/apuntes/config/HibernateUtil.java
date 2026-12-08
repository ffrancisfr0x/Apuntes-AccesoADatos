package apuntes.config;

import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/*
 * ==========================================================================
 *  HibernateUtil · gestión de la SessionFactory (patrón SINGLETON)
 * ==========================================================================
 *  SessionFactory: configura Hibernate y fabrica Sessions. Crearla es CARO
 *                  (lee la config, analiza las entidades, conecta) -> UNA por
 *                  aplicación, reutilizada siempre.
 *  Session:        una "conversación" con la BD: operaciones CRUD, consultas y
 *                  caché de primer nivel. Barata: se abre y se cierra para cada
 *                  operación o grupo de operaciones.
 *
 *  new Configuration().configure() lee src/main/resources/hibernate.cfg.xml
 *  La contraseña se puede sobrescribir con la variable de entorno DB_PASSWORD.
 *
 *  Errores típicos al arrancar (sale en la causa de la excepción):
 *   - Communications link failure     -> MySQL apagado o puerto mal
 *   - Access denied for user          -> usuario/contraseña
 *   - Schema-validation: missing table / wrong column type  -> (con validate) la
 *     entidad no coincide con la tabla: revisa @Table, @Column y los tipos
 *   - Unknown entity / not an entity  -> falta el <mapping class=...> en el cfg.xml
 * ==========================================================================
 */
public class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Configuration cfg = new Configuration().configure();     // lee hibernate.cfg.xml
                String password = System.getenv("DB_PASSWORD");
                if (password != null) {
                    cfg.setProperty("hibernate.connection.password", password);
                }
                sessionFactory = cfg.buildSessionFactory();
            } catch (HibernateException e) {
                throw new HibernateException("No se pudo iniciar Hibernate. ¿Está arrancado MySQL "
                        + "(docker compose up -d)? Causa: " + causaRaiz(e), e);
            }
        }
        return sessionFactory;
    }

    public static synchronized void cerrar() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }

    private static String causaRaiz(Throwable t) {
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getMessage();
    }
}
