package apuntes.teoria;

import apuntes.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/*
 *  Ayuda para los ejemplos de teoría: abre una conexión con DriverManager
 *  usando los datos de db.properties. (La app de verdad usa DatabaseConfig + pool.)
 *  Los archivos de teoria son ejemplos sueltos: NO siguen las capas a propósito.
 */
class Conexion {

    static Connection abrir() throws SQLException {
        Properties p = DatabaseConfig.leerPropiedades();
        return DriverManager.getConnection(p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
    }
}
