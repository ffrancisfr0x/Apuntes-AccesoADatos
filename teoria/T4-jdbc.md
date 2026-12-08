# T4 · Bases de datos relacionales con JDBC

> Proyecto con todo esto funcionando: `proyectos/3-jdbc`. Es la misma agenda con MySQL (`docker compose up -d`), con 3 capas, una transacción, tests con H2 y la carpeta `teoria/` con un ejemplo de cada cosa.

## 1. ¿Qué es y para qué sirve?

**JDBC** (*Java Database Connectivity*) es la API estándar de Java, en el paquete `java.sql`, para trabajar con **cualquier base de datos relacional** (MySQL, PostgreSQL, Oracle, H2...).

- Tú programas contra **interfaces** (`Connection`, `PreparedStatement`, `ResultSet`).
- Cada base de datos trae su **driver** (una dependencia Maven, por ejemplo `mysql-connector-j`), que traduce esas llamadas a su protocolo.
- Cambiar de base de datos = cambiar el driver y la URL. El código casi no cambia.

Frente a los ficheros: la base de datos gestiona la concurrencia, las búsquedas rápidas (índices), las relaciones (claves foráneas), las restricciones (`UNIQUE`, `NOT NULL`) y las transacciones.

## 2. Conceptos clave

### 2.1. Conexión: DriverManager y DataSource

```java
Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/agenda", "usuario", "clave");
```

- **URL**: `jdbc:<subprotocolo>:<subnombre>`, por ejemplo `jdbc:mysql://localhost:3306/agenda`, `jdbc:postgresql://...` o `jdbc:h2:mem:test`.
- Desde JDBC 4.0 (Java 6) **ya no hace falta `Class.forName(...)`**: los drivers se cargan solos.
- **`DriverManager`** abre una conexión **nueva** cada vez, lo que cuesta entre 10 y 500 ms. Sirve para aprender y para pruebas.
- **`DataSource`** es una "fábrica de conexiones". Con un **pool** (HikariCP) mantiene varias conexiones abiertas y las **reutiliza**: `con.close()` no cierra la conexión, la **devuelve** al pool. Además, se puede sustituir por H2 en los tests.
- **Credenciales fuera del código**: en un fichero `db.properties` que no se sube a Git, o en variables de entorno.

### 2.2. Statement frente a PreparedStatement

| | Statement | PreparedStatement |
|---|---|---|
| SQL | Fijo, sin parámetros | Con marcadores `?` |
| Seguridad | **Vulnerable a inyección SQL** si concatenas | Imposible inyectar: los valores van **separados** del SQL |
| Rendimiento | Sin precompilar | Se **precompila** y se reutiliza |
| Uso | DDL o SQL fijo | **Siempre que haya datos del usuario** |

**Inyección SQL**: si concatenas `"... WHERE nombre = '" + entrada + "'"` y alguien escribe `' OR '1'='1`, la condición siempre es cierta y la consulta devuelve **todas** las filas. Con `?` + `setString`, ese texto se busca literalmente.

### 2.3. Ejecutar

| Método | Para | Devuelve |
|---|---|---|
| `executeQuery()` | SELECT | Un `ResultSet` |
| `executeUpdate()` | INSERT, UPDATE, DELETE (y DDL) | El **número de filas afectadas** (0 = el WHERE no encontró ninguna) |
| `execute()` | Cualquiera | `true` si hay `ResultSet` |

### 2.4. ResultSet

- Tiene un **cursor que empieza ANTES de la primera fila**: hay que llamar a `next()`, que devuelve `false` cuando no hay más filas.
- Getters por nombre (`rs.getString("nombre")`) o por índice **desde 1** (`rs.getInt(1)`).
- **NULL**: `getInt` devuelve 0; justo después, `rs.wasNull()` dice si era NULL.
- **Tipos**: `TYPE_FORWARD_ONLY` (el de por defecto, solo `next`), `TYPE_SCROLL_INSENSITIVE` y `SCROLL_SENSITIVE` (`previous`, `first`, `last`, `absolute(n)`). Además, `CONCUR_READ_ONLY` o `CONCUR_UPDATABLE`.
- **Metadatos**: `rs.getMetaData()` (columnas, nombres y tipos de una consulta) y `con.getMetaData()` (datos de la base de datos).

### 2.5. Transacciones

Una **transacción** es un conjunto de sentencias que forman una unidad: **o todas, o ninguna**. Cumple las propiedades **ACID**:

- **Atomicidad**: todo o nada.
- **Consistencia**: se pasa de un estado válido a otro válido.
- **Aislamiento**: las transacciones simultáneas no se pisan.
- **Durabilidad**: lo confirmado no se pierde.

Por defecto, `autoCommit = true`: cada sentencia se confirma sola.

```java
try (Connection con = ds.getConnection()) {
    con.setAutoCommit(false);              // 1. empieza
    try {
        // ... varias sentencias con ESTA MISMA con ...
        con.commit();                      // 2. todo bien
    } catch (SQLException e) {
        con.rollback();                    // 3. algo falló: se deshace todo
        throw e;
    } finally {
        con.setAutoCommit(true);           // 4. dejar la conexión como estaba (pool)
    }
}
```

Tras un rollback, el `AUTO_INCREMENT` **no recupera** el id que se gastó.

### 2.6. Excepciones

`SQLException` es **checked**. Subclases importantes:

| Excepción | Cuándo |
|---|---|
| `SQLSyntaxErrorException` | SQL mal escrito, tabla o columna que no existe (error de programación) |
| `SQLIntegrityConstraintViolationException` | UNIQUE repetido, FK que no existe, NOT NULL (se captura para avisar al usuario) |
| `SQLTimeoutException` | Se ha superado `setQueryTimeout` |
| `SQLNonTransientConnectionException` | No se puede conectar |

Datos útiles: `getMessage()`, `getSQLState()` y `getErrorCode()`.

**Buena práctica: la `SQLException` no sale del DAO.** Se traduce a una excepción propia unchecked (`PersistenciaException`), guardando la original como causa.

### 2.7. Tipos de SQL

- **DDL** (estructura): CREATE, ALTER, DROP.
- **DML** (datos): SELECT, INSERT, UPDATE, DELETE.
- **DCL** (permisos): GRANT, REVOKE.
- **TCL** (transacciones): COMMIT, ROLLBACK, SAVEPOINT.

## 3. Cómo se hace cada cosa

### 3.1. El patrón de TODOS los métodos del DAO

```java
try (Connection con = ds.getConnection();                       // 1. conexión
     PreparedStatement ps = con.prepareStatement(SQL)) {         // 2. SQL con ?
    ps.setString(1, valor);                                      // 3. parámetros, desde 1
    try (ResultSet rs = ps.executeQuery()) {                     // 4. ejecutar
        while (rs.next()) lista.add(mapRow(rs));                 // 5. fila -> objeto
    }
} catch (SQLException e) {
    throw new PersistenciaException("Error al ...", e);          // 6. traducir
}                                                                // 7. todo se cierra solo
```

### 3.2. Chuleta

| Quiero... | Código |
|---|---|
| Convertir una fila en un objeto | `private Contacto mapRow(ResultSet rs)` con `rs.getXxx("columna")` |
| El id generado | `con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)` + `ps.getGeneratedKeys()` |
| Guardar un `LocalDate` | `ps.setDate(i, Date.valueOf(fecha))` |
| Leer un `LocalDate` | `rs.getDate("col").toLocalDate()` |
| Un enum | `ps.setString(i, e.name())` y `MiEnum.valueOf(rs.getString("col"))` |
| Guardar un null | `ps.setNull(i, Types.INTEGER)` |
| Leer un NULL | `getInt` + `rs.wasNull()` |
| Buscar texto parcial | `WHERE LOWER(nombre) LIKE ?` + `"%" + texto.toLowerCase() + "%"` |
| El dato de otra tabla | `LEFT JOIN grupo g ON c.grupo_id = g.id` + alias `g.nombre AS nombre_grupo` |
| Contar por categoría | `SELECT g.nombre, COUNT(*) ... GROUP BY g.nombre` |
| ¿Existía? (update/delete) | `return ps.executeUpdate() > 0;` |
| Procedimiento almacenado | `CallableStatement cs = con.prepareCall("{call nombre(?, ?)}")` + `registerOutParameter` |

### 3.3. DAO genérico

```java
public interface DAO<T, ID> {
    List<T> listarTodos();
    Optional<T> buscarPorId(ID id);
    T insertar(T entidad);           // devuelve la entidad con su id
    boolean actualizar(T entidad);   // false si no existía
    boolean eliminar(ID id);
}
public interface ContactoDAO extends DAO<Contacto, Integer> { List<Contacto> buscarPorNombre(String t); }
public class ContactoDAOJdbc implements ContactoDAO { public ContactoDAOJdbc(DataSource ds) { ... } }
```

El DAO **recibe el `DataSource` por el constructor** (inyección de dependencias): en la aplicación se le pasa el de MySQL y en los tests, uno de H2.

### 3.4. Tests con H2

H2 es una base de datos **en memoria** escrita en Java. Se crea al empezar cada test y desaparece al terminar. Así los tests no dependen de MySQL, no se ensucian entre sí y van rápido.
`@BeforeEach` crea las tablas, `@Test` comprueba (`assertEquals`, `assertTrue`, `assertThrows`) y `@AfterEach` lo borra todo.
URL: `jdbc:h2:mem:test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1`.

## 4. Dónde va cada cosa en un proyecto JDBC

```text
mi-proyecto/
├── pom.xml                         mysql-connector-j, HikariCP (+ h2 y junit con scope test)
├── docker-compose.yml              MySQL en Docker
├── sql/schema.sql                  CREATE TABLE + INSERT de ejemplo
└── src/main/
    ├── resources/db.properties     db.url, db.user, db.password (fuera de Git)
    └── java/paquete/
        ├── config/DatabaseConfig   lee db.properties y crea el DataSource (pool)
        ├── model/                  POJOs: una clase por tabla (id Integer, columna_x -> atributoX)
        ├── dao/                    interfaces DAO<T,ID>, ContactoDAO + PersistenciaException
        │   └── jdbc/               ContactoDAOJdbc: el SQL, mapRow, transacciones
        ├── service/                reglas y validaciones: usa las INTERFACES del DAO
        ├── ui/Consola              leer del teclado
        └── Main                    menú: solo habla con el service
```

**Orden para construirlo:**

1. `schema.sql` y Docker.
2. `db.properties` y `DatabaseConfig`. Pruébalo con un `main` que haga un `COUNT(*)`.
3. Los modelos.
4. Las interfaces DAO.
5. Las clases JDBC, método a método, probando cada uno.
6. El service.
7. El `Main`.

## 5. Errores típicos

| Error | Causa | Solución |
|---|---|---|
| `Communications link failure` | MySQL apagado o puerto incorrecto | `docker compose up -d`; revisa el puerto de la URL |
| `Access denied for user` | Usuario o contraseña | Revisa `db.properties` |
| `No suitable driver found` | Falta la dependencia del driver o la URL está mal | `mysql-connector-j` en el `pom.xml`; la URL empieza por `jdbc:mysql://` |
| `SQLSyntaxErrorException ... near 'WHERE'` | SQL mal escrito (p. ej. `DELETE juego WHERE` sin `FROM`) | Lee el `Caused by` de la traza: dice cerca de qué palabra está el fallo |
| `Table 'x' doesn't exist` | No se ejecutó el script o el nombre es incorrecto | `sql/schema.sql`; `docker compose down -v` y `up -d` |
| `Duplicate entry ... for key` | UNIQUE repetido | Comprobar antes en el service, o capturar `SQLIntegrityConstraintViolationException` |
| `Cannot add or update a child row: a foreign key constraint fails` | FK que no existe | Comprobar que el padre existe |
| `Column 'x' not found` | El alias o el nombre en `rs.getXxx("x")` no coincide con el SELECT | Usa el mismo nombre o alias |
| `Parameter index out of range` | Más `setXxx` que `?`, o empezar en 0 | Los parámetros empiezan en **1** |
| El update no cambia nada | Falta el `WHERE` o el id no existe | `executeUpdate()` devuelve 0 |

## 6. Preguntas de examen

- **¿Qué es JDBC?** La API estándar de Java para trabajar con bases de datos relacionales. Se programa contra interfaces y cada base de datos aporta su driver.
- **¿Hace falta `Class.forName`?** No, desde JDBC 4.0.
- **¿Qué formato tiene una URL?** `jdbc:subprotocolo:subnombre`.
- **¿DriverManager o DataSource?** DriverManager abre una conexión por llamada; DataSource es una fábrica con pool, configurable y sustituible en los tests.
- **¿Qué es un pool?** Un conjunto de conexiones reutilizables. Con `close()` la conexión vuelve al pool.
- **¿Statement o PreparedStatement?** PreparedStatement: evita la inyección SQL, se precompila y se lee mejor.
- **¿Qué es la inyección SQL?** Concatenar lo que escribe el usuario dentro del SQL. Por ejemplo, `' OR '1'='1` devuelve todas las filas.
- **¿Qué devuelven `executeQuery`, `executeUpdate` y `execute`?** Un ResultSet, el número de filas afectadas y un boolean, respectivamente.
- **¿Dónde empieza el cursor del ResultSet?** Antes de la primera fila; `next()` devuelve `false` al final.
- **¿Qué es una transacción?** Una unidad atómica: commit o rollback. Por defecto, autoCommit vale `true`.
- **¿Qué significa ACID?** Atomicidad, Consistencia, aIslamiento y Durabilidad.
- **¿Por qué no sacar la `SQLException` del DAO?** Para que las demás capas no dependan de JDBC.
- **¿Por qué H2 en los tests?** Porque es rápido, va aislado y no necesita servidor. Funciona porque el DAO recibe el DataSource.
- **DDL, DML, DCL y TCL:** estructura, datos, permisos y transacciones.
