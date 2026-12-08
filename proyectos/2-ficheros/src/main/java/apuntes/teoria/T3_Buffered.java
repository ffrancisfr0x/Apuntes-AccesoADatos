package apuntes.teoria;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/*
 * ==========================================================================
 *  TEORÍA 3 · BufferedReader / BufferedWriter
 * ==========================================================================
 *  "Envuelven" a otro flujo y leen/escriben por BLOQUES en memoria en vez de
 *  carácter a carácter -> mucho más rápido, sobre todo en ficheros de texto.
 *
 *  BufferedReader bfr = new BufferedReader(new FileReader("f.txt"));
 *
 *  Escritura: write(...), append(...), newLine()
 *  Lectura:   read(), skip(n), readLine()   <- readLine devuelve null al final
 *
 *  Ejemplo del temario: leer un fichero y crear otro con todo en MAYÚSCULAS
 *  (lectura y escritura simultánea).
 * ==========================================================================
 */
public class T3_Buffered {

    public static void main(String[] args) throws IOException {
        Files.createDirectories(Path.of("data/salida/teoria"));
        String origen = "data/salida/teoria/original.txt";
        String destino = "data/salida/teoria/mayusculas.txt";

        // 1. Escribir con BufferedWriter
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(origen))) {
            bw.write("primera línea");
            bw.newLine();
            bw.write("segunda línea");
            bw.newLine();
            bw.append("tercera ").append("línea");
            bw.newLine();
        }

        // 2. Leer uno y escribir otro A LA VEZ (dos recursos en el mismo try)
        int lineas = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(origen));
             BufferedWriter bw = new BufferedWriter(new FileWriter(destino))) {
            String linea;
            while ((linea = br.readLine()) != null) {     // EL patrón de lectura línea a línea
                bw.write(linea.toUpperCase());
                bw.newLine();
                lineas++;
            }
        }
        System.out.println("Copiadas " + lineas + " líneas en mayúsculas:");

        // 3. Comprobar el resultado
        try (BufferedReader br = new BufferedReader(new FileReader(destino))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                System.out.println("  " + linea);
            }
        }
    }
}
