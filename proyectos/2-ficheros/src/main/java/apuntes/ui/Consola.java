package apuntes.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/*
 * ==========================================================================
 *  CAPA PRESENTACIÓN · leer del teclado sin que el programa se rompa
 * ==========================================================================
 *  Cada método repite la pregunta hasta que el dato tenga el FORMATO correcto
 *  (número, fecha...). Si el dato es válido para el negocio (email repetido,
 *  etc.) lo decide el service, no esta clase.
 *
 *  Regla de oro: usa siempre nextLine() y convierte tú. Mezclar nextInt() con
 *  nextLine() deja un salto de línea colgado y la siguiente lectura sale vacía.
 * ==========================================================================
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

    // Acepta 8.5 y 8,5
    public static double decimal(String msg) {
        while (true) {
            try {
                return Double.parseDouble(texto(msg).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("  Tiene que ser un número (ej. 8.5)");
            }
        }
    }

    // dd/MM/yyyy; vacío = hoy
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

    // Uso: Genero g = Consola.opcionEnum("Género", Genero.class);
    public static <E extends Enum<E>> E opcionEnum(String msg, Class<E> tipo) {
        while (true) {
            String t = texto(msg + " " + java.util.Arrays.toString(tipo.getEnumConstants()) + ": ").toUpperCase();
            try {
                return Enum.valueOf(tipo, t);
            } catch (IllegalArgumentException e) {
                System.out.println("  Valor no válido (" + t + ")");
            }
        }
    }

    public static boolean confirmar(String msg) {
        return texto(msg + " (s/n): ").equalsIgnoreCase("s");
    }

    // Para el menú: letras -> -1, que el switch trata como "Opción no válida"
    public static int opcion() {
        try {
            return Integer.parseInt(texto("Opción: "));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
