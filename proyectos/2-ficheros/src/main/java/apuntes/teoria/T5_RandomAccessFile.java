package apuntes.teoria;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;

/*
 * ==========================================================================
 *  TEORÍA 5 · Acceso aleatorio: RandomAccessFile
 * ==========================================================================
 *  Los flujos son SECUENCIALES (de principio a fin). RandomAccessFile trata el
 *  fichero como un ARRAY DE BYTES: con seek(posición) saltas a cualquier
 *  posición y lees o escribes ahí. Modo "r" (lectura) o "rw" (lectura y escritura).
 *
 *  Útil con registros de tamaño fijo: un int ocupa 4 bytes, así que el
 *  registro n empieza en la posición n * 4.
 * ==========================================================================
 */
public class T5_RandomAccessFile {

    public static void main(String[] args) throws IOException {
        Path p = Path.of("data/salida/teoria/aleatorio.dat");
        Files.createDirectories(p.getParent());

        try (RandomAccessFile raf = new RandomAccessFile(p.toFile(), "rw")) {
            raf.setLength(0);                          // vaciar por si ya existía
            for (int i = 1; i <= 5; i++) {
                raf.writeInt(i * 100);                 // 100 200 300 400 500 (4 bytes cada uno)
            }
            System.out.println("Tamaño: " + raf.length() + " bytes");

            raf.seek(2 * 4);                           // saltar al 3er número (índice 2)
            System.out.println("Tercer número: " + raf.readInt());

            raf.seek(2 * 4);
            raf.writeInt(999);                         // sobrescribir SOLO ese número

            raf.seek(0);                               // volver al principio
            System.out.print("Ahora: ");
            for (int i = 0; i < 5; i++) {
                System.out.print(raf.readInt() + " ");
            }
            System.out.println();
        }
    }
}
