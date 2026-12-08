package apuntes.teoria;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/*
 * ==========================================================================
 *  TEORÍA 2 · Flujos (streams): bytes y caracteres
 * ==========================================================================
 *  Un FLUJO es un intermediario entre el programa y el origen/destino de los
 *  datos. El programa lee/escribe en el flujo sin preocuparse de dónde vienen.
 *
 *                 LEER                 ESCRIBIR
 *   BYTES     InputStream          OutputStream       (binario: imágenes, .dat)
 *              FileInputStream      FileOutputStream
 *   TEXTO     Reader               Writer             (caracteres)
 *              FileReader           FileWriter
 *
 *  read() devuelve el siguiente byte/carácter como int, o -1 al llegar al final.
 *
 *  try-with-resources:  try (recurso) { ... }
 *  Cierra el flujo al salir del bloque, aunque haya excepción. Obligatorio en
 *  la práctica: un fichero sin cerrar puede quedar bloqueado o sin escribir.
 * ==========================================================================
 */
public class T2_FlujosBytesYTexto {

    public static void main(String[] args) throws IOException {
        Files.createDirectories(Path.of("data/salida/teoria"));

        // ---------------- BYTES ----------------
        String binario = "data/salida/teoria/bytes.bin";
        try (FileOutputStream out = new FileOutputStream(binario)) {
            out.write(new byte[]{72, 111, 108, 97});      // códigos de H o l a
        }
        System.out.print("Bytes leídos uno a uno: ");
        try (FileInputStream in = new FileInputStream(binario)) {
            int b;
            while ((b = in.read()) != -1) {               // -1 = fin del fichero
                System.out.print(b + " ");
            }
        }
        System.out.println();

        // ---------------- TEXTO ----------------
        String texto = "data/salida/teoria/texto.txt";
        try (FileWriter w = new FileWriter(texto)) {      // new FileWriter(texto, true) = añadir
            w.write("Acceso a Datos");
        }
        System.out.print("Caracteres leídos uno a uno: ");
        try (FileReader r = new FileReader(texto)) {
            int c;
            while ((c = r.read()) != -1) {
                System.out.print((char) c);               // int -> char
            }
        }
        System.out.println();
    }
}
