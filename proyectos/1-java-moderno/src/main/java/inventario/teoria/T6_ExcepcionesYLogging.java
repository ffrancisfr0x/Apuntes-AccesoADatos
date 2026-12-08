package inventario.teoria;

import inventario.model.Categoria;
import inventario.model.Producto;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.logging.Logger;

/*
 * ==========================================================================
 *  TEORÍA 6 · Excepciones y logging
 * ==========================================================================
 *  Throwable
 *   ├── Error                    fallos graves de la JVM (OutOfMemoryError): no se capturan
 *   └── Exception
 *        ├── CHECKED             el compilador OBLIGA a capturarlas o declararlas (throws)
 *        │                       IOException, SQLException
 *        └── RuntimeException    UNCHECKED: no obliga
 *                                NullPointerException, IllegalArgumentException,
 *                                IllegalStateException, NumberFormatException
 *
 *  - try / catch / finally. finally se ejecuta SIEMPRE.
 *  - try-with-resources: try (Recurso r = ...) { } cierra r solo (AutoCloseable).
 *  - multi-catch: catch (IllegalArgumentException | IllegalStateException e)
 *  - Excepción propia: class StockException extends RuntimeException { ... }
 *  - En las capas: el service LANZA (IllegalArgumentException si un dato no vale,
 *    IllegalStateException si una regla no se cumple); el Main CAPTURA e imprime.
 *
 *  LOGGING con java.util.logging (JUL):
 *    private static final Logger LOG = Logger.getLogger(Clase.class.getName());
 *    LOG.info("..."); LOG.warning("..."); LOG.severe("...");
 *  Niveles: SEVERE > WARNING > INFO > CONFIG > FINE > FINER > FINEST
 *  Mejor que System.out para errores: se puede filtrar por nivel y mandar a fichero.
 * ==========================================================================
 */
public class T6_ExcepcionesYLogging {

    private static final Logger LOG = Logger.getLogger(T6_ExcepcionesYLogging.class.getName());

    // Excepción propia (unchecked)
    static class SinStockException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        SinStockException(String mensaje) {
            super(mensaje);
        }
    }

    public static void main(String[] args) {
        // Unchecked lanzada por el constructor compacto del record
        try {
            new Producto("Silla", Categoria.PERIFERICOS, -3, 1);
        } catch (IllegalArgumentException e) {
            LOG.warning("Producto no válido: " + e.getMessage());
        }

        // NumberFormatException al convertir texto
        try {
            Integer.parseInt("doce");
        } catch (NumberFormatException e) {
            System.out.println("parseInt(\"doce\") -> NumberFormatException");
        }

        // Checked (IOException) con try-with-resources + finally
        try (BufferedReader br = new BufferedReader(new StringReader("línea 1\nlínea 2"))) {
            System.out.println("Leído: " + br.readLine());
        } catch (IOException e) {
            LOG.severe("Error de lectura: " + e.getMessage());
        } finally {
            System.out.println("finally: se ejecuta siempre (el reader ya está cerrado)");
        }

        // Excepción propia
        try {
            vender(0, 2);
        } catch (SinStockException e) {
            System.out.println("Excepción propia: " + e.getMessage());
        }
        LOG.info("Fin del ejemplo");
    }

    static void vender(int stock, int unidades) {
        if (stock < unidades) {
            throw new SinStockException("solo quedan " + stock + " unidades");
        }
    }
}
