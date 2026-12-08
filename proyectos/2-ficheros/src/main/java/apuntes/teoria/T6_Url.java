package apuntes.teoria;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;

/*
 * ==========================================================================
 *  TEORÍA 6 · Leer un recurso remoto con URL
 * ==========================================================================
 *  URL representa la dirección de un recurso en Internet. openStream() abre
 *  un InputStream y a partir de ahí es igual que leer un fichero.
 *  (new URL(String) está obsoleto: ahora se crea con URI.create(...).toURL())
 *  Necesita conexión a Internet.
 * ==========================================================================
 */
public class T6_Url {

    public static void main(String[] args) {
        try {
            URL url = URI.create("https://www.example.com").toURL();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(url.openStream()))) {
                String linea;
                int n = 0;
                while ((linea = br.readLine()) != null && n < 5) {   // solo las 5 primeras
                    System.out.println(linea);
                    n++;
                }
            }
        } catch (IOException e) {
            System.out.println("No se pudo leer la URL (¿sin Internet?): " + e.getMessage());
        }
    }
}
