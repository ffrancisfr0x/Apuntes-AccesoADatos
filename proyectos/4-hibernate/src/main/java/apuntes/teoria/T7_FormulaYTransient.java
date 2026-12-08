package apuntes.teoria;

import apuntes.config.HibernateUtil;
import apuntes.model.Mascota;
import org.hibernate.SessionFactory;

/*
 * ==========================================================================
 *  TEORÍA 7 · @Formula, @Transient y herencia
 * ==========================================================================
 *  @Formula("expresión SQL")  campo calculado por la BD AL CARGAR la entidad.
 *                             No se guarda; es de solo lectura. (Mascota.edad)
 *  @Transient                 atributo que Hibernate IGNORA: ni se guarda ni se lee.
 *                             Para cálculos temporales o datos de pantalla. (Mascota.notaTemporal)
 *
 *  HERENCIA (Publicacion -> Libro, Revista). Las tablas no tienen herencia: se mapea con
 *  @Inheritance(strategy = ...) en la clase padre:
 *   SINGLE_TABLE  una tabla para todo + columna discriminadora (@DiscriminatorColumn);
 *                 los campos de los hijos admiten NULL. = "eliminación de subtipos"
 *   JOINED        una tabla por clase; la del hijo comparte la PK con la del padre (JOIN)
 *   TABLE_PER_CLASS una tabla completa por clase concreta
 * ==========================================================================
 */
public class T7_FormulaYTransient {

    public static void main(String[] args) {
        SessionFactory sf = HibernateUtil.getSessionFactory();

        sf.inSession(s -> {
            for (Mascota m : s.createSelectionQuery("from Mascota m order by m.id", Mascota.class).getResultList()) {
                System.out.println(m.getNombre() + ": nacida el " + m.getFechaNacimiento() + " -> edad (@Formula) " + m.getEdad() + " años");
            }
        });

        sf.inTransaction(s -> s.find(Mascota.class, 1).setNotaTemporal("revisar vacunas"));
        Mascota toby = sf.fromSession(s -> s.find(Mascota.class, 1));
        System.out.println("@Transient tras volver a cargar: " + toby.getNotaTemporal() + "  <- no se guardó");

        HibernateUtil.cerrar();
    }
}
