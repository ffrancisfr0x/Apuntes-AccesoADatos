package apuntes.teoria;

import apuntes.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/*
 * ==========================================================================
 *  TEORÍA 1 · Conexión con DriverManager
 * ==========================================================================
 *  JDBC = API estándar de Java (paquete java.sql) para hablar con cualquier BD
 *  relacional. Programas contra INTERFACES (Connection, PreparedStatement,
 *  ResultSet...) y cada BD trae su DRIVER, que traduce a su protocolo.
 *  Dependencia: mysql-connector-j (PostgreSQL: org.postgresql:postgresql; H2: com.h2database:h2)
 *
 *  DriverManager: registro de drivers. Desde Java 6 (JDBC 4.0) se cargan solos
 *  (SPI): ya NO hace falta Class.forName("com.mysql.cj.jdbc.Driver").
 *  Prueba cada driver hasta encontrar el que acepta la URL.
 *
 *  getConnection(url) · getConnection(url, Properties) · getConnection(url, user, pass)
 *
 *  URL:  jdbc:<subprotocolo>:<subnombre>
 *    MySQL      jdbc:mysql://localhost:3306/agenda?serverTimezone=UTC
 *    PostgreSQL jdbc:postgresql://localhost:5432/agenda
 *    H2 memoria jdbc:h2:mem:test;MODE=MySQL
 *    SQLite     jdbc:sqlite:agenda.db
 *  Parámetros extra tras ? separados por & (en otras BD con ;)
 *
 *  NUNCA credenciales en el código: fichero de configuración o variables de entorno.
 *  Connection es AutoCloseable: SIEMPRE en try-with-resources.
 * ==========================================================================
 */
public class T1_DriverManager {

    public static void main(String[] args) {
        Properties p = DatabaseConfig.leerPropiedades();

        try (Connection con = DriverManager.getConnection(
                p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"))) {

            System.out.println("Conectado a " + p.getProperty("db.url"));
            System.out.println("¿Conexión válida? " + con.isValid(2));     // espera 2 s como máximo

            // Metadatos de la BASE DE DATOS (no de una consulta)
            DatabaseMetaData meta = con.getMetaData();
            System.out.println("SGBD:    " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("Driver:  " + meta.getDriverName() + " " + meta.getDriverVersion());
            System.out.println("Usuario: " + meta.getUserName());
            System.out.println("AutoCommit por defecto: " + con.getAutoCommit());

        } catch (SQLException e) {
            System.out.println("No se pudo conectar: " + e.getMessage());
            System.out.println("¿Has hecho 'docker compose up -d'?");
        }
    }
}
