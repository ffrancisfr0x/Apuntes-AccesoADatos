package apuntes.config;

import apuntes.dao.PersistenciaException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/*
 * ==========================================================================
 *  CONFIGURACIÓN · De dónde salen las conexiones
 * ==========================================================================
 *  1. Lee src/main/resources/db.properties (classpath).
 *  2. La contraseña se puede sobrescribir con la variable de entorno DB_PASSWORD
 *     (lo más recomendado para credenciales: no acaban en Git ni en los logs).
 *  3. Crea UN DataSource con pool de conexiones (HikariCP) para toda la app.
 *
 *  DriverManager vs DataSource (pregunta de teoría):
 *   - DriverManager.getConnection(url, user, pass): abre una conexión NUEVA cada
 *     vez (TCP + autenticación: 10-500 ms). Vale para pruebas y aprender.
 *   - DataSource: "fábrica de conexiones". Con pool, mantiene varias abiertas y
 *     las reutiliza: con.close() NO cierra, la DEVUELVE al pool.
 *     Además se puede cambiar por H2 en los tests (inyección de dependencias).
 *
 *  El temario lo hace en un bloque static. Aquí se crea la primera vez que se
 *  pide (getDataSource), para poder dar un mensaje claro si MySQL está apagado.
 * ==========================================================================
 */
public class DatabaseConfig {

    private static HikariDataSource dataSource;

    private DatabaseConfig() {
    }

    public static synchronized DataSource getDataSource() {
        if (dataSource == null) {
            Properties p = leerPropiedades();
            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(p.getProperty("db.url"));
            cfg.setUsername(p.getProperty("db.user"));
            cfg.setPassword(System.getenv().getOrDefault("DB_PASSWORD", p.getProperty("db.password")));
            cfg.setMaximumPoolSize(Integer.parseInt(p.getProperty("db.pool.max", "5")));
            cfg.setConnectionTimeout(5000);                 // 5 s esperando una conexión como máximo
            cfg.setPoolName("agenda-pool");
            try {
                dataSource = new HikariDataSource(cfg);      // aquí ya intenta conectar
            } catch (RuntimeException e) {
                throw new PersistenciaException("No se puede conectar con " + p.getProperty("db.url")
                        + ". ¿Está arrancado MySQL (docker compose up -d)?", e);
            }
        }
        return dataSource;
    }

    // Lo usan también los ejemplos de teoría que conectan con DriverManager
    public static Properties leerPropiedades() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConfig.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new PersistenciaException("Falta src/main/resources/db.properties (copia db.properties.example)");
            }
            p.load(in);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer db.properties", e);
        }
        return p;
    }

    // Cerrar el pool al salir del programa
    public static synchronized void cerrar() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }
}
