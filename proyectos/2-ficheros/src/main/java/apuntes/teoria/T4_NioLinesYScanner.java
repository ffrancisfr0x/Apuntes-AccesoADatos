package apuntes.teoria;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

/*
 * ==========================================================================
 *  TEORÍA 4 · Files (NIO) para texto, Files.lines y Scanner sobre ficheros
 * ==========================================================================
 *  Files.writeString / readString      todo el fichero como un String
 *  Files.write(p, lista)               una línea por elemento (sobrescribe)
 *  Files.write(p, lista, APPEND)       añadir al final
 *  Files.readAllLines(p)               List<String>: carga TODO en memoria
 *  Files.lines(p)                      Stream<String> PEREZOSO (lazy): lee según
 *                                      lo necesita -> ideal para ficheros grandes.
 *                                      Hay que cerrarlo (try-with-resources).
 *
 *  Scanner: además de leer el teclado (new Scanner(System.in)), lee ficheros
 *  con datos formateados: nextInt(), nextDouble(), hasNextInt()...
 * ==========================================================================
 */
public class T4_NioLinesYScanner {

    public static void main(String[] args) throws IOException {
        Path p = Path.of("data/salida/teoria/numeros.txt");
        Files.createDirectories(p.getParent());

        Files.write(p, List.of("10 20 30", "error", "40"));
        Files.write(p, List.of("50"), StandardOpenOption.APPEND);
        System.out.println("readAllLines: " + Files.readAllLines(p));

        // Files.lines: filtrar sin cargar el fichero entero
        try (Stream<String> lineas = Files.lines(p)) {
            long conNumeros = lineas.filter(l -> l.matches("[0-9 ]+")).count();
            System.out.println("Líneas solo con números: " + conNumeros);
        }

        // Scanner sobre un fichero: suma los enteros y se salta lo que no lo es
        int suma = 0;
        try (Scanner sc = new Scanner(new File(p.toString()))) {
            while (sc.hasNext()) {
                if (sc.hasNextInt()) {
                    suma += sc.nextInt();
                } else {
                    System.out.println("Saltado: " + sc.next());
                }
            }
        }
        System.out.println("Suma de los números: " + suma);
    }
}
