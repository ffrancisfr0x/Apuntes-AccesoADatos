package apuntes.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/*
 * ==========================================================================
 *  CONFIGURACIÓN · Properties
 * ==========================================================================
 *  Lee un fichero clave=valor (config.properties, en la raíz del proyecto).
 *  Así las rutas, el formato o los datos de la base de datos se cambian sin
 *  tocar el código (y las contraseñas no se suben a Git).
 *
 *  Del temario:
 *     Properties p = new Properties();
 *     p.load(new FileInputStream("archivo.cfg"));
 *     String valor = p.getProperty("clave");
 *
 *  Aquí con InputStreamReader en UTF-8 para que las tildes no salgan raras.
 *  getProperty devuelve SIEMPRE String (o null si no existe la clave).
 *
 *  Si el fichero estuviera en src/main/resources se leería así:
 *     InputStream in = Config.class.getResourceAsStream("/config.properties");
 * ==========================================================================
 */
public class Config {

    private final Properties props = new Properties();

    public Config(String fichero) {
        try (InputStream in = new FileInputStream(fichero)) {
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            // Si no existe, props se queda vacío y get() devuelve los valores por defecto
            System.out.println("Aviso: no se pudo leer " + fichero + ". Se usan valores por defecto.");
        }
    }

    // Valor de la clave o, si no está, el valor por defecto
    public String get(String clave, String porDefecto) {
        return props.getProperty(clave, porDefecto).trim();
    }

    // Igual pero como número
    public int getInt(String clave, int porDefecto) {
        try {
            return Integer.parseInt(get(clave, String.valueOf(porDefecto)));
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
