package apuntes.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/*
 *  CAPA PRESENTACIÓN · leer del teclado sin que el programa se rompa
 *  (la misma que en los apuntes de ficheros)
 *  Comprueba el FORMATO (número, fecha). Si el dato vale para el negocio lo
 *  decide el service.
 */
public class Consola {

    private static final Scanner SC = new Scanner(System.in);
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String texto(String msg) {
        System.out.print(msg);
        return SC.nextLine().trim();
    }

    public static int entero(String msg) {
        while (true) {
            try {
                return Integer.parseInt(texto(msg));
            } catch (NumberFormatException e) {
                System.out.println("  Tiene que ser un número entero");
            }
        }
    }

    public static double decimal(String msg) {
        while (true) {
            try {
                return Double.parseDouble(texto(msg).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("  Tiene que ser un número (ej. 8.5)");
            }
        }
    }

    public static LocalDate fechaOHoy(String msg) {
        while (true) {
            String t = texto(msg + " (dd/MM/yyyy, vacío = hoy): ");
            if (t.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(t, FECHA);
            } catch (DateTimeParseException e) {
                System.out.println("  Fecha no válida");
            }
        }
    }

    public static boolean confirmar(String msg) {
        return texto(msg + " (s/n): ").equalsIgnoreCase("s");
    }

    public static int opcion() {
        try {
            return Integer.parseInt(texto("Opción: "));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
