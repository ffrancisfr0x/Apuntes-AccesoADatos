package apuntes.teoria;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

/*
 * ==========================================================================
 *  TEORÍA 1 · File (java.io) y Path + Files (java.nio)
 * ==========================================================================
 *  (Los archivos de "teoria" son ejemplos sueltos para entender cada clase.
 *   No siguen las capas: la app de verdad es Main + service + dao + model.)
 *
 *  java.io  (clásico): clase File + flujos (InputStream/OutputStream, Reader/Writer).
 *           Secuencial, sencillo.
 *  java.nio (moderno): Path + Files + canales y buffers. Más eficiente, permite
 *           E/S no bloqueante y trae utilidades (Files.copy, Files.walkFileTree...).
 *
 *  Ruta ABSOLUTA: desde la raíz del sistema (C:\Users\... o /home/...).
 *  Ruta RELATIVA: desde el directorio de trabajo. En IntelliJ, la raíz del proyecto.
 * ==========================================================================
 */
public class T1_FileYPath {

    public static void main(String[] args) throws IOException {
        // ---------------- File (java.io) ----------------
        File carpeta = new File("data/salida/teoria");
        carpeta.mkdirs();                                   // crea la carpeta y las de encima

        File f = new File(carpeta, "prueba.txt");
        boolean creado = f.createNewFile();                 // false si ya existía
        System.out.println("File");
        System.out.println("  getName()      " + f.getName());
        System.out.println("  getPath()      " + f.getPath());
        System.out.println("  absoluta       " + f.getAbsolutePath());
        System.out.println("  exists/isFile  " + f.exists() + " / " + f.isFile() + " (creado ahora: " + creado + ")");
        System.out.println("  isDirectory    " + carpeta.isDirectory());
        System.out.println("  length()       " + f.length() + " bytes");
        System.out.println("  list()         " + String.join(", ", carpeta.list()));
        Path desdeFile = f.toPath();                        // File -> Path para usar Files

        // ---------------- Path + Files (java.nio) ----------------
        Path p = Path.of("data", "salida", "teoria", "nio.txt");   // también Paths.get(...)
        System.out.println("\nPath");
        System.out.println("  getFileName()  " + p.getFileName());
        System.out.println("  getParent()    " + p.getParent());
        System.out.println("  isAbsolute()   " + p.isAbsolute());
        System.out.println("  resolve()      " + p.getParent().resolve("otro.txt"));

        Files.writeString(p, "hola");
        System.out.println("\nFiles");
        System.out.println("  exists/size    " + Files.exists(p) + " / " + Files.size(p) + " bytes");

        Path copia = p.resolveSibling("nio-copia.txt");
        Files.copy(p, copia, StandardCopyOption.REPLACE_EXISTING);   // sin REPLACE falla si existe
        Files.move(copia, p.resolveSibling("nio-movido.txt"), StandardCopyOption.REPLACE_EXISTING);

        try (Stream<Path> contenido = Files.list(p.getParent())) {    // Stream: se cierra
            System.out.print("  list()         ");
            contenido.forEach(x -> System.out.print(x.getFileName() + "  "));
            System.out.println();
        }

        Files.deleteIfExists(p.resolveSibling("nio-movido.txt"));    // delete() falla si no existe
        Files.deleteIfExists(desdeFile);
        System.out.println("  borrados nio-movido.txt y prueba.txt");
    }
}
