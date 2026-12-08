package apuntes.teoria;

import apuntes.config.DatabaseConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/*
 * ==========================================================================
 *  TEORÍA 7 · DataSource y pool de conexiones (HikariCP)
 * ==========================================================================
 *  Crear una conexión es CARO (10-500 ms: TCP + autenticación).
 *  Un POOL mantiene varias conexiones abiertas y las presta:
 *    ds.getConnection() -> te da una libre
 *    con.close()        -> NO la cierra: la devuelve al pool
 *
 *  DataSource (interfaz javax.sql) frente a DriverManager:
 *   - Separa la configuración: cambiar de BD sin recompilar
 *   - Pool integrado de forma transparente
 *   - Transacciones distribuidas (XADataSource)
 *   - Testabilidad: se cambia por H2 en memoria en los tests
 *
 *  HikariCP: el pool más rápido y recomendado. Se configura con URL, usuario,
 *  contraseña, tamaño del pool y timeout; luego se usa como cualquier DataSource.
 * ==========================================================================
 */
public class T7_DataSourceYPool {

    public static void main(String[] args) throws SQLException {
        Properties p = DatabaseConfig.leerPropiedades();
        String url = p.getProperty("db.url");
        String user = p.getProperty("db.user");
        String pass = p.getProperty("db.password");
        int veces = 20;

        // ---------- DriverManager: conexión nueva cada vez ----------
        long t0 = System.nanoTime();
        for (int i = 0; i < veces; i++) {
            try (Connection con = DriverManager.getConnection(url, user, pass)) {
                con.isValid(1);
            }
        }
        long msDriver = (System.nanoTime() - t0) / 1_000_000;

        // ---------- HikariCP: las conexiones se reutilizan ----------
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setMaximumPoolSize(3);                 // como mucho 3 conexiones abiertas
        cfg.setConnectionTimeout(5000);            // esperar 5 s como máximo por una libre
        try (HikariDataSource ds = new HikariDataSource(cfg)) {
            long t1 = System.nanoTime();
            for (int i = 0; i < veces; i++) {
                try (Connection con = ds.getConnection()) {   // prestada del pool
                    con.isValid(1);
                }                                             // devuelta al pool
            }
            long msPool = (System.nanoTime() - t1) / 1_000_000;

            System.out.println(veces + " conexiones con DriverManager: " + msDriver + " ms");
            System.out.println(veces + " conexiones con el pool:       " + msPool + " ms");
        }
    }
}
