package inventario.teoria;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/*
 * ==========================================================================
 *  TEORÍA 7 · Fechas con java.time (las que usarás en todos los ejercicios)
 * ==========================================================================
 *  LocalDate (fecha) · LocalDateTime (fecha y hora) · inmutables, como los records
 *  - LocalDate.now(), LocalDate.of(2026, 12, 11)
 *  - LocalDate.parse("2026-12-11")          formato ISO (el de CSV, JSON y SQL)
 *  - LocalDate.parse("11/12/2026", fmt)     con DateTimeFormatter.ofPattern("dd/MM/yyyy")
 *  - fecha.format(fmt)                      para MOSTRARLA al usuario
 *  - isBefore / isAfter / plusDays / minusMonths / Period / ChronoUnit.DAYS.between
 *  En JDBC: Date.valueOf(localDate) y rs.getDate(...).toLocalDate()
 *  En Hibernate: se mapea solo (DATE); no hace falta @Temporal
 * ==========================================================================
 */
public class T7_Fechas {

    public static void main(String[] args) {
        DateTimeFormatter es = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate examen = LocalDate.of(2026, 12, 11);
        LocalDate hoy = LocalDate.of(2026, 12, 6);                     // fija para que el ejemplo no cambie

        System.out.println("Examen (ISO): " + examen + " · (español): " + examen.format(es));
        System.out.println("Días que faltan: " + ChronoUnit.DAYS.between(hoy, examen));
        System.out.println("¿El examen es después de hoy? " + examen.isAfter(hoy));
        System.out.println("Una semana después: " + examen.plusWeeks(1).format(es));

        LocalDate nacimiento = LocalDate.parse("2004-03-15");
        System.out.println("Edad el día del examen: " + Period.between(nacimiento, examen).getYears() + " años");

        try {
            LocalDate.parse("32/01/2026", es);
        } catch (DateTimeParseException e) {
            System.out.println("32/01/2026 -> DateTimeParseException (el día 32 no existe)");
        }
        // Ojo: "31/02/2026" NO da error con el formateador normal: lo AJUSTA al último día del mes
        System.out.println("31/02/2026 se convierte en " + LocalDate.parse("31/02/2026", es));

        LocalDateTime ahora = LocalDateTime.of(2026, 12, 11, 9, 30);
        System.out.println("Con hora: " + ahora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
    }
}
