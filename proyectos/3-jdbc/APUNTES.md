# Apuntes de JDBC (Tema 4) · la agenda con MySQL y 3 capas

La misma agenda que en los apuntes de ficheros, pero guardando en **MySQL**.
`model`, `service` y `Main` funcionan igual; lo que cambia es el **DAO**, que ahora usa SQL.
La carpeta `teoria/` tiene un ejemplo suelto de cada cosa del temario.

---

## 0. Arrancar (5 minutos)

1. Arranca MySQL con Docker desde la carpeta del proyecto: `docker compose up -d`.
   - Usa el puerto **3310**, la base de datos `agenda` y el usuario y contraseña `dam`/`dam`.
   - La primera vez ejecuta solo `sql/schema.sql`: crea las tablas, mete 5 contactos y 3 grupos, y crea el procedimiento almacenado.
   - Para empezar de cero: `docker compose down -v` y después `docker compose up -d`.
2. Abre el proyecto en IntelliJ y dale a **Maven → Reload**.
3. Ejecuta `teoria/T1_DriverManager`. Si sale "Conectado", todo está bien.
4. Ejecuta `Main` para usar la app.

¿Prefieres usar tu MySQL de siempre? Ejecuta `sql/schema.sql` en él y cambia `db.url` en
`src/main/resources/db.properties`.

---

## 1. Las 3 capas con JDBC

```
 Main + ui/Consola         pide e imprime. Solo usa el SERVICE
        │
        ▼
 service/AgendaService     reglas y validaciones. Usa las INTERFACES ContactoDAO y GrupoDAO
        │
        ▼
 dao/DAO<T,ID>             interfaz CRUD genérica
   ├ ContactoDAO           + consultas propias        ──►  dao/jdbc/ContactoDAOJdbc
   └ GrupoDAO              + transacción              ──►  dao/jdbc/GrupoDAOJdbc
        │                                                    (reciben un DataSource)
        ▼
 config/DatabaseConfig     DataSource con pool (HikariCP) a partir de db.properties
        │
        ▼
      MySQL
```

| Capa | Puede | No puede |
|---|---|---|
| `Main` | leer del teclado, imprimir, llamar al service | usar `Connection`, escribir SQL, usar un DAO |
| `service` | validar, decidir, llamar al DAO | escribir SQL, imprimir |
| `dao` | SQL, `Connection`, `ResultSet`, transacciones | imprimir, dejar salir una `SQLException` |
| `model` | guardar datos (es un POJO) | nada más |

### Comparado con los apuntes de ficheros

| | Ficheros | JDBC |
|---|---|---|
| DAO | `ContactoCsvDAO` (lee y escribe la lista entera) | `ContactoDAOJdbc` (una sentencia SQL por operación) |
| Configuración | `config.properties` con rutas | `db.properties` con URL, usuario y contraseña |
| Id | Lo calcula el service (máximo + 1) | Lo genera MySQL (`AUTO_INCREMENT`) y se recupera con `getGeneratedKeys` |
| Lista en memoria | Sí (el service la guarda) | No: se consulta siempre a la BD |
| Errores | `IOException` | `SQLException`, traducida a `PersistenciaException` |

---

## 2. El patrón de TODOS los métodos del DAO

```java
try (Connection con = ds.getConnection();                       // 1. conexión (del pool)
     PreparedStatement ps = con.prepareStatement(SQL)) {         // 2. SQL con ?
    ps.setString(1, valor);                                      // 3. parámetros, desde 1
    try (ResultSet rs = ps.executeQuery()) {                     // 4. ejecutar
        while (rs.next()) lista.add(mapRow(rs));                 // 5. fila -> objeto
    }
} catch (SQLException e) {
    throw traducir("Error al ...", e);                           // 6. no sale SQLException
}                                                                // 7. todo se cierra solo
```

## 3. Chuleta: ¿qué uso para...?

| Quiero... | Uso |
|---|---|
| Un SELECT | `ps.executeQuery()` → `ResultSet` |
| INSERT, UPDATE o DELETE | `ps.executeUpdate()` → número de filas (0 = no existía) |
| DDL (CREATE, ALTER, DROP) | `Statement.execute(sql)` |
| El id generado | `prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)` + `ps.getGeneratedKeys()` |
| Guardar un `LocalDate` | `ps.setDate(i, Date.valueOf(fecha))` |
| Leer un `LocalDate` | `rs.getDate("col").toLocalDate()` |
| Guardar un null | `ps.setNull(i, Types.INTEGER)` |
| Saber si una columna era NULL | `rs.getInt("col")` y justo después `rs.wasNull()` |
| Buscar por texto parcial | `WHERE LOWER(nombre) LIKE ?` + `ps.setString(1, "%" + texto.toLowerCase() + "%")` |
| Leer un dato de otra tabla | `LEFT JOIN` + un alias: `g.nombre AS nombre_grupo` |
| Contar por categoría | `SELECT g.nombre, COUNT(*) ... GROUP BY g.nombre` |
| Varias sentencias, todo o nada | Transacción (abajo) |

### Plantilla de transacción

```java
try (Connection con = ds.getConnection()) {
    con.setAutoCommit(false);              // empieza
    try {
        // ... varias sentencias con ESTA MISMA con ...
        con.commit();                      // todo bien
    } catch (SQLException e) {
        con.rollback();                    // algo falló: se deshace todo
        throw e;
    } finally {
        con.setAutoCommit(true);           // dejar la conexión como estaba (pool)
    }
}
```

Ojo: tras un rollback, el `AUTO_INCREMENT` **no devuelve** el id que se gastó. Por eso pueden quedar huecos en los ids.

---

## 4. Qué archivo enseña cada cosa del temario

| Tema | Dónde |
|---|---|
| DriverManager, URL, metadatos de la BD | `teoria/T1_DriverManager` |
| Statement frente a PreparedStatement, **inyección SQL**, `execute()` | `teoria/T2_StatementVsPreparedStatement` |
| ResultSet: `next`, getters, `wasNull`, desplazables, `ResultSetMetaData` | `teoria/T3_ResultSet` |
| INSERT con clave generada, UPDATE, DELETE, DDL | `teoria/T4_InsertUpdateDeleteDDL` |
| Transacciones, ACID, savepoint | `teoria/T5_Transacciones` + `GrupoDAOJdbc.crearConPrimerContacto` |
| Excepciones específicas, SQLState | `teoria/T6_Excepciones` + `ContactoDAOJdbc.traducir` |
| DataSource y pool HikariCP | `teoria/T7_DataSourceYPool` + `config/DatabaseConfig` |
| Procedimiento almacenado (`CallableStatement`) | `teoria/T8_ProcedimientoAlmacenado` |
| Entidades POJO | `model/Contacto`, `model/Grupo` |
| Patrón DAO, `DAO<T, ID>`, `Optional`, `mapRow` | `dao/` |
| No exponer `SQLException` fuera del DAO | `dao/PersistenciaException`, `RestriccionVioladaException` |
| Configuración (fichero + variable de entorno) | `config/DatabaseConfig`, `db.properties` |
| Tests del DAO con H2 | `src/test/java/apuntes/dao/` |

---

## 5. Tests con H2

Ejecuta `ContactoDAOJdbcTest` o `GrupoDAOJdbcTest` con el botón verde, o lanza `mvn test`.
No hace falta tener MySQL arrancado.

- **H2** es una base de datos en memoria: se crea al empezar cada test y desaparece al terminar.
- Funciona porque el DAO **recibe** el `DataSource` por el constructor: en la app recibe MySQL; en los tests, H2.
- `@BeforeEach` crea las tablas, `@Test` comprueba y `@AfterEach` lo borra todo.
- Casos por método, como en el temario: `insertar` (id generado y email repetido), `buscarPorId` (existe y no existe), `listarTodos` (vacía y con datos), `actualizar`, `eliminar` (existe y no existe) y la transacción (bien y con rollback).

---

## 6. Excepciones

| Excepción | Cuándo | En estos apuntes |
|---|---|---|
| `SQLException` (checked) | Base de todos los errores de BD | Se captura en el DAO |
| `SQLSyntaxErrorException` | SQL mal escrito, tabla o columna que no existe | Error de programación |
| `SQLIntegrityConstraintViolationException` | UNIQUE repetido, FK que no existe, NOT NULL | Se traduce a `RestriccionVioladaException` |
| `SQLTimeoutException` | Se supera `setQueryTimeout` | — |
| `SQLNonTransientConnectionException` | Servidor caído, red, credenciales | `DatabaseConfig` da un mensaje claro |
| `PersistenciaException` (propia, unchecked) | Cualquier otro fallo de BD, ya traducido | La captura el `Main` |

---

## 7. Preguntas típicas de teoría

- **¿Qué es JDBC?** La API estándar de Java (`java.sql`) para trabajar con bases de datos relacionales. Se programa contra interfaces, y cada base de datos aporta su driver.
- **¿Hace falta `Class.forName`?** No, desde Java 6 (JDBC 4.0): los drivers se cargan solos (SPI).
- **Formato de la URL:** `jdbc:<subprotocolo>:<subnombre>`, por ejemplo `jdbc:mysql://localhost:3306/agenda`.
- **DriverManager frente a DataSource:** DriverManager abre una conexión nueva cada vez y sirve para aprender. DataSource es una fábrica de conexiones: separa la configuración, admite pool y se puede cambiar por H2 en los tests.
- **¿Qué es un pool?** Mantiene conexiones abiertas para reutilizarlas, porque crear una cuesta entre 10 y 500 ms. Al hacer `close()`, la conexión vuelve al pool.
- **Statement frente a PreparedStatement:** PreparedStatement usa parámetros `?`, evita la inyección SQL (los valores viajan separados del SQL), va más rápido (se precompila) y se lee mejor.
- **¿Qué es la inyección SQL?** Concatenar lo que escribe el usuario dentro del SQL. Un `' OR '1'='1` devuelve todas las filas.
- **`executeQuery`, `executeUpdate` y `execute`:** el primero es para SELECT y devuelve un ResultSet; el segundo, para modificaciones y devuelve el número de filas; el tercero sirve para cualquier sentencia y devuelve true si hay ResultSet.
- **El cursor del ResultSet:** empieza antes de la primera fila, y `next()` devuelve false cuando no hay más.
- **Tipos de ResultSet:** `TYPE_FORWARD_ONLY` (el de por defecto), `SCROLL_INSENSITIVE`, `SCROLL_SENSITIVE`, `CONCUR_READ_ONLY` y `CONCUR_UPDATABLE`.
- **¿Qué es una transacción?** Una unidad atómica: o commit o rollback. Por defecto `autoCommit` vale true.
- **ACID:** Atomicidad, Consistencia, aIslamiento y Durabilidad.
- **Tipos de SQL:** DDL (CREATE, ALTER, DROP), DML (SELECT, INSERT, UPDATE, DELETE), DCL (GRANT, REVOKE) y TCL (COMMIT, ROLLBACK, SAVEPOINT).
- **¿Por qué DAO y capas?** Por separación de responsabilidades, para poder probar (H2 o mocks) y porque cambiar de base de datos solo afecta al DAO.
- **¿Por qué no sacar la `SQLException` del DAO?** Para que el service y el Main no dependan de JDBC: se traduce a una excepción propia.
- **¿Dónde van las credenciales?** En variables de entorno o en un fichero de configuración fuera de Git, nunca en el código.
