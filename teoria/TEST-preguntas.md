# Banco de preguntas tipo test

76 preguntas agrupadas por tema. Intenta responder **antes** de abrir la solución.
La versión interactiva (con nota, examen aleatorio y repaso de fallos) está en `guia-interactiva.html` → *Test*.


## Tema 1 · Arquitectura

**1. Una clase `Pedido` calcula el total, lo guarda en la BD y envía un email. ¿Qué principio incumple?**

- a) LSP
- b) ISP
- c) SRP
- d) OCP

<details><summary>Solución</summary>

**c)** SRP. SRP: tiene tres razones para cambiar (el cálculo, la persistencia y el envío de emails)

</details>

**2. "Las clases deben estar abiertas a la extensión y cerradas a la modificación" es:**

- a) DIP
- b) DRY
- c) OCP
- d) SRP

<details><summary>Solución</summary>

**c)** OCP. Es la definición del OCP

</details>

**3. `Pinguino extends Ave`, y su `volar()` lanza una excepción. ¿Qué principio rompe?**

- a) LSP
- b) OCP
- c) SRP
- d) ISP

<details><summary>Solución</summary>

**a)** LSP. LSP: el subtipo no puede sustituir al tipo base sin romper el comportamiento

</details>

**4. El principio de inversión de dependencias dice que:**

- a) ambas dependen de abstracciones
- b) las clases de alto nivel dependen de las de bajo nivel
- c) hay que usar herencia siempre
- d) cada clase debe tener un solo método

<details><summary>Solución</summary>

**a)** ambas dependen de abstracciones. DIP: tanto alto como bajo nivel dependen de interfaces

</details>

**5. ¿Qué diferencia hay entre capa (*layer*) y nivel (*tier*)?**

- a) Son lo mismo
- b) La capa es una separación lógica y el nivel, física
- c) El nivel solo existe en microservicios
- d) La capa es una separación física y el nivel, lógica

<details><summary>Solución</summary>

**b)** La capa es una separación lógica y el nivel, física. Capa = lógica (mismo proceso); nivel = física (máquinas distintas)

</details>

**6. ¿Qué patrón garantiza una única instancia con un acceso global, como `HibernateUtil`?**

- a) Singleton
- b) Builder
- c) Observer
- d) Factory

<details><summary>Solución</summary>

**a)** Singleton. Singleton: como `HibernateUtil` con su `SessionFactory`

</details>

**7. El patrón Builder resuelve sobre todo:**

- a) la serialización
- b) el *telescoping constructor*
- c) la concurrencia
- d) la herencia múltiple

<details><summary>Solución</summary>

**b)** el *telescoping constructor*. El Builder evita constructores con montones de parámetros

</details>

**8. ¿Cuál es la forma de inyección de dependencias más recomendada?**

- a) Por constructor
- b) Por setter
- c) Variables estáticas
- d) Service Locator

<details><summary>Solución</summary>

**a)** Por constructor. Por constructor: dependencias obligatorias, explícitas e inmutables

</details>

**9. ¿Qué arquitectura aísla el núcleo de negocio con *puertos* y *adaptadores*?**

- a) Hexagonal
- b) Capas
- c) Monolito
- d) Microservicios

<details><summary>Solución</summary>

**a)** Hexagonal. Hexagonal: puertos (interfaces) y adaptadores (implementaciones)

</details>

**10. Según el tema, ¿cuánto tiempo del sprint conviene dedicar a reducir la deuda técnica?**

- a) 20 %
- b) 5 %
- c) Nada: la deuda se evita siempre
- d) 50 %

<details><summary>Solución</summary>

**a)** 20 %. El tema recomienda un 20 % del sprint

</details>


## Tema 1.5 · Git e IA

**11. Los tres estados de un archivo en Git son:**

- a) *main*, *develop* y *feature*
- b) nuevo, editado y borrado
- c) local, remoto y fusionado
- d) *working directory*, *staging area* y *repository*

<details><summary>Solución</summary>

**d)** *working directory*, *staging area* y *repository*. Modificado → preparado (`add`) → confirmado (`commit`)

</details>

**12. `git pull` equivale a:**

- a) `git fetch` + `git merge`
- b) `git push` + `git merge`
- c) `git add` + `git commit`
- d) `git clone`

<details><summary>Solución</summary>

**a)** `git fetch` + `git merge`. `pull` = `fetch` + `merge`

</details>

**13. Según Conventional Commits, el mensaje de un commit que corrige un error empieza por:**

- a) `docs:`
- b) `fix:`
- c) `feat:`
- d) `chore:`

<details><summary>Solución</summary>

**b)** `fix:`. `fix:` para errores; `feat:` para funcionalidades

</details>

**14. ¿Qué **no** se debe subir nunca al repositorio?**

- a) `README.md`
- b) `pom.xml`
- c) credenciales y la carpeta `target/`
- d) `.gitignore`

<details><summary>Solución</summary>

**c)** credenciales y la carpeta `target/`. Credenciales, compilados (`target/`), dependencias y logs

</details>

**15. ¿Qué diferencia hay entre una *skill* y un MCP?**

- a) La skill solo existe en Git
- b) El MCP es un tipo de commit
- c) Ninguna
- d) La skill aporta instrucciones y el MCP aporta capacidades (herramientas y datos externos)

<details><summary>Solución</summary>

**d)** La skill aporta instrucciones y el MCP aporta capacidades (herramientas y datos externos). La skill son instrucciones y el MCP, conexiones a herramientas y datos

</details>

**16. ¿Qué modo de un agente de IA analiza y propone sin modificar nada?**

- a) Debug
- b) Build
- c) Plan
- d) Merge

<details><summary>Solución</summary>

**c)** Plan. Plan = solo lectura; Build = modifica

</details>


## Tema 2 · Java moderno

**17. Las variables locales que se usan dentro de una lambda tienen que ser:**

- a) *effectively final*
- b) públicas
- c) `static`
- d) `volatile`

<details><summary>Solución</summary>

**a)** *effectively final*. *Effectively final*: no se reasignan después

</details>

**18. En `record Producto(String nombre, double precio)`, el nombre se obtiene con:**

- a) `Producto.nombre(p)`
- b) `p.getNombre()`
- c) `p.nombre`
- d) `p.nombre()`

<details><summary>Solución</summary>

**d)** `p.nombre()`. Los records generan accesores sin "get"

</details>

**19. ¿Por qué un record **no** puede ser una entidad de Hibernate?**

- a) Porque no puede tener anotaciones
- b) Porque es inmutable y no tiene constructor vacío ni setters
- c) Sí puede
- d) Porque no tiene `toString`

<details><summary>Solución</summary>

**b)** Porque es inmutable y no tiene constructor vacío ni setters. Hibernate necesita un constructor vacío y poder modificar los atributos

</details>

**20. ¿Qué colección no admite duplicados y **mantiene el orden de inserción**?**

- a) `LinkedHashSet`
- b) `TreeSet`
- c) `ArrayList`
- d) `HashSet`

<details><summary>Solución</summary>

**a)** `LinkedHashSet`. `LinkedHashSet` = sin duplicados y con orden de inserción

</details>

**21. Para meter objetos de una clase tuya en un `HashSet` y que no se repitan, la clase necesita:**

- a) `Serializable`
- b) `Comparable`
- c) `Cloneable`
- d) `equals` y `hashCode`

<details><summary>Solución</summary>

**d)** `equals` y `hashCode`. `HashSet` usa `hashCode` y `equals` para detectar repetidos

</details>

**22. `mvn package` ejecuta:**

- a) solo `package`
- b) `clean` y `package`
- c) `validate`, `compile`, `test` y `package`
- d) `install`

<details><summary>Solución</summary>

**c)** `validate`, `compile`, `test` y `package`. Cada fase ejecuta todas las anteriores

</details>

**23. El `scope` adecuado para Lombok es ___ y para JUnit, ___:**

- a) `provided` / `test`
- b) `runtime` / `provided`
- c) `test` / `provided`
- d) `compile` / `compile`

<details><summary>Solución</summary>

**a)** `provided` / `test`. Lombok solo hace falta para compilar (`provided`); JUnit, solo en los tests (`test`)

</details>

**24. ¿Cuál es una excepción *checked*?**

- a) `NumberFormatException`
- b) `NullPointerException`
- c) `SQLException`
- d) `IllegalArgumentException`

<details><summary>Solución</summary>

**c)** `SQLException`. `SQLException` es *checked*; las otras tres son `RuntimeException`

</details>

**25. `lista.stream().collect(Collectors.groupingBy(Producto::categoria, Collectors.counting()))` devuelve:**

- a) `Map<String, Long>`
- b) `long`
- c) `List<Long>`
- d) `Map<String, List<Producto>>`

<details><summary>Solución</summary>

**a)** `Map<String, Long>`. `groupingBy` + `counting` → `Map<clave, Long>`

</details>

**26. Una historia de usuario pide "cuántos productos hay de cada categoría". ¿Qué usas?**

- a) anyMatch
- b) filter + count
- c) Collectors.groupingBy(Producto::categoria, Collectors.counting())
- d) sorted + limit

<details><summary>Solución</summary>

**c)** Collectors.groupingBy(Producto::categoria, Collectors.counting()). "Por categoría" = groupingBy; para contar, el segundo argumento es Collectors.counting() y da un Map<Categoria, Long>.

</details>

**27. ¿Qué devuelve stream().max(comparador)?**

- a) Un int
- b) Un Optional con el elemento (puede estar vacío)
- c) Una lista ordenada
- d) El elemento directamente

<details><summary>Solución</summary>

**b)** Un Optional con el elemento (puede estar vacío). max, min y findFirst devuelven Optional porque la lista puede estar vacía. Se saca con orElse, orElseThrow, ifPresentOrElse...

</details>

**28. Borras elementos con lista.remove(x) dentro de un for-each sobre esa lista. ¿Qué pasa?**

- a) NullPointerException
- b) Funciona sin problemas
- c) ConcurrentModificationException
- d) No compila

<details><summary>Solución</summary>

**c)** ConcurrentModificationException. No se puede modificar una lista mientras se recorre con for-each. Se usa Iterator.remove() o lista.removeIf(...).

</details>

**29. ¿Qué hace falta para que LocalDate.parse lea "15/09/2026"?**

- a) Ninguna: lo entiende solo
- b) DateTimeFormatter.ofPattern("dd/MM/yyyy")
- c) Integer.parseInt
- d) SimpleDateFormat

<details><summary>Solución</summary>

**b)** DateTimeFormatter.ofPattern("dd/MM/yyyy"). LocalDate.parse sin formateador solo entiende ISO (2026-09-15). Para dd/MM/yyyy: LocalDate.parse(texto, DateTimeFormatter.ofPattern("dd/MM/yyyy")).

</details>


## Tema 3 · Ficheros

**30. ¿Qué diferencia principal hay entre `java.io` y `java.nio`?**

- a) `io` se basa en flujos secuenciales; `nio` en `Path`, `Files`, canales y *buffers*
- b) `nio` no puede leer texto
- c) `io` es más moderno
- d) No hay diferencia

<details><summary>Solución</summary>

**a)** `io` se basa en flujos secuenciales; `nio` en `Path`, `Files`, canales y *buffers*. IO es secuencial y por flujos; NIO, con `Path`/`Files`, canales y *buffers*

</details>

**31. Para leer un fichero de texto **muy grande** línea a línea sin cargarlo entero en memoria:**

- a) `Files.readAllLines`
- b) `Files.readString`
- c) `ObjectInputStream`
- d) `Files.lines` o `BufferedReader.readLine`

<details><summary>Solución</summary>

**d)** `Files.lines` o `BufferedReader.readLine`. `Files.lines` es perezoso y `readLine` va línea a línea; `readAllLines` lo carga todo

</details>

**32. ¿Qué jerarquía de clases es para **caracteres**?**

- a) `File` / `Path`
- b) `InputStream` / `OutputStream`
- c) `Reader` / `Writer`
- d) `Scanner` / `Properties`

<details><summary>Solución</summary>

**c)** `Reader` / `Writer`. `Reader`/`Writer` = caracteres; `InputStream`/`OutputStream` = bytes

</details>

**33. `Serializable` es:**

- a) un tipo de flujo
- b) una clase abstracta con `writeObject`
- c) una anotación de Jackson
- d) una interfaz marcadora, sin métodos

<details><summary>Solución</summary>

**d)** una interfaz marcadora, sin métodos. Interfaz marcadora: no tiene métodos, solo "marca" la clase

</details>

**34. ¿Cómo evitas que un atributo se serialice?**

- a) `transient`
- b) `@JsonIgnore`
- c) `static final`
- d) `private`

<details><summary>Solución</summary>

**a)** `transient`. `transient` (`@JsonIgnore` es para JSON, no para la serialización binaria)

</details>

**35. Al leer objetos con `ObjectInputStream.readObject()`, además de `IOException` hay que tratar:**

- a) `InterruptedException`
- b) `ParseException`
- c) `SQLException`
- d) `ClassNotFoundException`

<details><summary>Solución</summary>

**d)** `ClassNotFoundException`. Si la clase del objeto leído no existe, `ClassNotFoundException`

</details>

**36. En Jackson, la clase principal para JSON es ___ y para XML, ___:**

- a) `ObjectMapper` / `XmlMapper`
- b) `JSONObject` / `Document`
- c) `Gson` / `Dom`
- d) `JsonParser` / `XmlParser`

<details><summary>Solución</summary>

**a)** `ObjectMapper` / `XmlMapper`. `ObjectMapper` (JSON) y `XmlMapper` (XML)

</details>

**37. ¿Para qué sirve `new TypeReference<List<Producto>>() {}` en Jackson?**

- a) Para ignorar campos
- b) Para leer una lista genérica, conservando el tipo de sus elementos
- c) Para exportar a XML
- d) Para ordenar

<details><summary>Solución</summary>

**b)** Para leer una lista genérica, conservando el tipo de sus elementos. Por los genéricos, `List.class` no basta para saber que los elementos son `Producto`

</details>

**38. `new FileWriter("log.txt", true)`:**

- a) borra el fichero
- b) añade al final sin borrar
- c) lo abre solo para leer
- d) lo crea oculto

<details><summary>Solución</summary>

**b)** añade al final sin borrar. El `true` es el modo *append*

</details>

**39. `props.getProperty("idioma", "es")` cuando la clave no existe devuelve:**

- a) `""`
- b) `null`
- c) una excepción
- d) `"es"`

<details><summary>Solución</summary>

**d)** `"es"`. El segundo parámetro es el valor por defecto

</details>

**40. En un CSV con cabecera, ¿desde qué índice empiezas a recorrer readAllLines?**

- a) Desde 1, para saltar la cabecera
- b) Da igual
- c) Desde el final
- d) Desde 0

<details><summary>Solución</summary>

**a)** Desde 1, para saltar la cabecera. La línea 0 es la cabecera (nombre;email;...). Si la conviertes a objeto, falla el parseo.

</details>

**41. Importación "todo o nada": la línea 5 de un CSV tiene una fecha mal y las demás están bien. ¿Qué se importa?**

- a) Todas, con la fecha a null
- b) Solo hasta la 4
- c) Todas menos la 5
- d) Ninguna, y se informa del error de la línea 5

<details><summary>Solución</summary>

**d)** Ninguna, y se informa del error de la línea 5. Se revisan TODAS las líneas primero (lista de nuevos + lista de errores) y solo si no hay errores se añaden.

</details>

**42. Jackson no puede escribir un LocalDate y lanza "Java 8 date/time type not supported". ¿Qué falta?**

- a) Poner la fecha como String
- b) Registrar el JavaTimeModule (jackson-datatype-jsr310)
- c) Usar XmlMapper
- d) Hacer la clase Serializable

<details><summary>Solución</summary>

**b)** Registrar el JavaTimeModule (jackson-datatype-jsr310). mapper.registerModule(new JavaTimeModule()) y, para que salga como texto, disable(WRITE_DATES_AS_TIMESTAMPS).

</details>

**43. Para leer con Jackson un JSON que es una LISTA de contactos se usa:**

- a) readValue(f, Contacto.class)
- b) readTree(f)
- c) readValue(f, List.class)
- d) readValue(f, new TypeReference<List<Contacto>>() {})

<details><summary>Solución</summary>

**d)** readValue(f, new TypeReference<List<Contacto>>() {}). List<Contacto>.class no existe (borrado de tipos); TypeReference le dice a Jackson el tipo completo.

</details>

**44. Una ruta relativa como "data/agenda.csv" en IntelliJ se busca desde:**

- a) La raíz del proyecto (donde está el pom.xml)
- b) La carpeta src
- c) La carpeta del usuario
- d) La carpeta target

<details><summary>Solución</summary>

**a)** La raíz del proyecto (donde está el pom.xml). El directorio de trabajo al ejecutar en IntelliJ es la raíz del proyecto: data/ tiene que estar al lado del pom.xml.

</details>


## Tema 4 · JDBC

**45. La "A" de ACID significa:**

- a) Automatización
- b) Atomicidad: todo o nada
- c) Aislamiento
- d) Autenticación

<details><summary>Solución</summary>

**b)** Atomicidad: todo o nada. Atomicidad: todo o nada

</details>

**46. Desde JDBC 4.0 (Java 6), `Class.forName("com.mysql.cj.jdbc.Driver")`:**

- a) solo se usa con H2
- b) es obligatorio
- c) está prohibido
- d) no es necesario: los drivers se cargan solos

<details><summary>Solución</summary>

**d)** no es necesario: los drivers se cargan solos. Desde JDBC 4.0 se cargan solos por SPI

</details>

**47. Un `ResultSet` por defecto es:**

- a) `TYPE_FORWARD_ONLY` y `CONCUR_READ_ONLY`
- b) `CONCUR_UPDATABLE`
- c) `TYPE_SCROLL_SENSITIVE`
- d) `TYPE_SCROLL_INSENSITIVE`

<details><summary>Solución</summary>

**a)** `TYPE_FORWARD_ONLY` y `CONCUR_READ_ONLY`. Por defecto: solo hacia delante y solo lectura

</details>

**48. ¿Qué ventaja tiene `DataSource` frente a `DriverManager`?**

- a) Solo funciona con MySQL
- b) Separa la configuración y permite un pool de conexiones y sustituirlo por H2 en los tests
- c) Evita tener que escribir SQL
- d) Ninguna

<details><summary>Solución</summary>

**b)** Separa la configuración y permite un pool de conexiones y sustituirlo por H2 en los tests. Configuración separada, pool de conexiones, testable

</details>

**49. Insertar un email duplicado en una columna `UNIQUE` lanza:**

- a) `SQLIntegrityConstraintViolationException`
- b) `NullPointerException`
- c) `SQLTimeoutException`
- d) `SQLSyntaxErrorException`

<details><summary>Solución</summary>

**a)** `SQLIntegrityConstraintViolationException`. Las violaciones de `UNIQUE`, `NOT NULL` y FK son `SQLIntegrityConstraintViolationException`

</details>

**50. ¿Por qué se usa H2 en memoria para los tests del DAO?**

- a) Porque MySQL no admite tests
- b) Porque es más seguro en producción
- c) Porque es rápido, no necesita servidor y cada test empieza con una BD limpia
- d) Porque no usa SQL

<details><summary>Solución</summary>

**c)** Porque es rápido, no necesita servidor y cada test empieza con una BD limpia. Rápido, sin servidor y aislado entre tests

</details>

**51. ¿Qué devuelve executeUpdate() en un DELETE cuyo WHERE no encuentra ninguna fila?**

- a) null
- b) -1
- c) 0
- d) Lanza SQLException

<details><summary>Solución</summary>

**c)** 0. Devuelve el número de filas afectadas. 0 = no existía: por eso los DAO hacen return ps.executeUpdate() > 0.

</details>

**52. ¿Desde qué número se cuentan los parámetros ? de un PreparedStatement?**

- a) Desde -1
- b) Desde 1
- c) Depende del driver
- d) Desde 0

<details><summary>Solución</summary>

**b)** Desde 1. ps.setString(1, ...) es el primer ?. Con 0 salta "Parameter index out of range".

</details>

**53. ¿Dónde está el cursor de un ResultSet recién obtenido?**

- a) En la primera fila
- b) Antes de la primera fila
- c) Fuera: hay que llamar a open()
- d) En la última fila

<details><summary>Solución</summary>

**b)** Antes de la primera fila. Hay que llamar a next() para llegar a la primera fila; devuelve false cuando no hay más.

</details>

**54. Para obtener el id generado por AUTO_INCREMENT tras un INSERT con JDBC:**

- a) rs.getId()
- b) executeQuery("SELECT MAX(id)")
- c) prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) y getGeneratedKeys()
- d) No se puede

<details><summary>Solución</summary>

**c)** prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) y getGeneratedKeys(). Se pide al preparar la sentencia y se lee después del executeUpdate() con getGeneratedKeys().

</details>

**55. Un usuario escribe ' OR '1'='1 en un buscador. ¿Con qué opción NO hay riesgo?**

- a) Statement con trim()
- b) Statement concatenando
- c) PreparedStatement con ? y setString
- d) Statement con toUpperCase()

<details><summary>Solución</summary>

**c)** PreparedStatement con ? y setString. Con PreparedStatement el valor viaja separado del SQL y se trata como dato, nunca como código.

</details>

**56. En una transacción JDBC, ¿dónde va con.rollback()?**

- a) Después del commit
- b) Antes de setAutoCommit(false)
- c) En el finally, siempre
- d) En el catch, si algo falla

<details><summary>Solución</summary>

**d)** En el catch, si algo falla. setAutoCommit(false) → sentencias → commit(); en el catch rollback(); en el finally setAutoCommit(true).

</details>

**57. ¿Por qué el DAO recibe el DataSource por el constructor en vez de crearlo él?**

- a) Por rendimiento
- b) Para poder pasarle otro distinto (por ejemplo H2 en los tests): inyección de dependencias
- c) Porque lo exige JDBC
- d) Para no usar try-with-resources

<details><summary>Solución</summary>

**b)** Para poder pasarle otro distinto (por ejemplo H2 en los tests): inyección de dependencias. Inyección de dependencias: en la app recibe MySQL; en los tests, una BD H2 en memoria.

</details>


## Tema 5 · Hibernate

**58. Una entidad cargada con `find` en una sesión que ya se ha cerrado está en estado:**

- a) persistente
- b) transitorio
- c) eliminado
- d) separado (*detached*)

<details><summary>Solución</summary>

**d)** separado (*detached*). Sesión cerrada → separado; para guardar sus cambios, `merge`

</details>

**59. En Hibernate 7, para insertar un objeto nuevo se usa:**

- a) `persist`
- b) `insert`
- c) `saveOrUpdate`
- d) `save`

<details><summary>Solución</summary>

**a)** `persist`. `save` se eliminó en Hibernate 7

</details>

**60. El `FetchType` por defecto de `@OneToMany` es:**

- a) EAGER
- b) BATCH
- c) LAZY
- d) NONE

<details><summary>Solución</summary>

**c)** LAZY. `@OneToMany` y `@ManyToMany` son LAZY por defecto

</details>

**61. En una relación 1-N bidireccional, `mappedBy` se pone en:**

- a) el lado `@ManyToOne`
- b) el lado `@OneToMany` (el que no tiene la clave foránea)
- c) el `hibernate.cfg.xml`
- d) los dos lados

<details><summary>Solución</summary>

**b)** el lado `@OneToMany` (el que no tiene la clave foránea). `mappedBy` va en el lado inverso, el que no tiene la FK

</details>

**62. Con `cascade = CascadeType.REMOVE` en `Estudio.peliculas`, al borrar un estudio:**

- a) no pasa nada
- b) las películas quedan sin estudio
- c) salta siempre una excepción
- d) se borran también sus películas

<details><summary>Solución</summary>

**d)** se borran también sus películas. `REMOVE` propaga el borrado a los hijos

</details>

**63. En HQL, `from Pelicula p where p.fechaAlta > :f` usa:**

- a) nombres de tabla y columna
- b) JSON
- c) SQL nativo
- d) nombres de clase y atributo

<details><summary>Solución</summary>

**d)** nombres de clase y atributo. HQL trabaja con entidades y atributos

</details>

**64. `@Formula` sirve para:**

- a) definir la clave primaria
- b) cifrar contraseñas
- c) un campo calculado con una expresión SQL que no se guarda
- d) validar un campo

<details><summary>Solución</summary>

**c)** un campo calculado con una expresión SQL que no se guarda. Campo calculado con SQL al cargar la entidad

</details>

**65. En un test con Mockito, `verify(repo, never()).update(any())` comprueba que:**

- a) `update` se ha llamado una vez
- b) `update` devuelve `null`
- c) `update` no se ha llamado
- d) `update` lanza una excepción

<details><summary>Solución</summary>

**c)** `update` no se ha llamado. `never()` = cero llamadas

</details>

**66. Con `@Data` de Lombok en las dos entidades de una relación bidireccional, ¿qué problema aparece y cómo se evita?**

- a) No compila; hay que quitar Lombok
- b) Hibernate no detecta las entidades
- c) `toString` o `hashCode` circulares (`StackOverflowError`); se evita con `@ToString.Exclude` y `@EqualsAndHashCode.Exclude`
- d) Ninguno

<details><summary>Solución</summary>

**c)** `toString` o `hashCode` circulares (`StackOverflowError`); se evita con `@ToString.Exclude` y `@EqualsAndHashCode.Exclude`. Cada `toString` o `hashCode` llama al del otro lado sin fin

</details>

**67. ¿Qué relación hay entre JPA e Hibernate?**

- a) JPA es la especificación estándar y Hibernate una implementación
- b) Son la misma librería
- c) Hibernate es la especificación y JPA una implementación
- d) JPA es solo para NoSQL

<details><summary>Solución</summary>

**a)** JPA es la especificación estándar y Hibernate una implementación. JPA (Jakarta Persistence) define el estándar; Hibernate lo implementa y añade extras (Session, HQL, @Formula).

</details>

**68. ¿Cuál se crea UNA sola vez por aplicación?**

- a) Query
- b) Session
- c) SessionFactory
- d) Transaction

<details><summary>Solución</summary>

**c)** SessionFactory. La SessionFactory es cara de crear (Singleton en HibernateUtil). Las Session se abren y cierran por operación.

</details>

**69. Dentro de una transacción haces find() de un juego y setPrecio(19.99), sin llamar a nada más. Al hacer commit:**

- a) No pasa nada: falta update()
- b) Excepción: no está guardado
- c) Se inserta otro juego
- d) Hibernate lanza el UPDATE solo (dirty checking)

<details><summary>Solución</summary>

**d)** Hibernate lanza el UPDATE solo (dirty checking). Los objetos persistentes están vigilados por la sesión: al hacer commit se guardan sus cambios.

</details>

**70. ¿Cuándo salta una LazyInitializationException?**

- a) Al acceder a una relación LAZY con la sesión ya cerrada
- b) Cuando no existe la tabla
- c) Al hacer persist sin id
- d) Al usar EAGER

<details><summary>Solución</summary>

**a)** Al acceder a una relación LAZY con la sesión ya cerrada. Lo LAZY se carga al acceder, pero necesita la sesión abierta. Solución: join fetch en la consulta.

</details>

**71. En @OneToMany(mappedBy = "estudio"), "estudio" es:**

- a) El atributo de la otra entidad (la que tiene la FK) que gestiona la relación
- b) El nombre de la columna FK
- c) El nombre de la tabla
- d) El nombre de la clase

<details><summary>Solución</summary>

**a)** El atributo de la otra entidad (la que tiene la FK) que gestiona la relación. mappedBy apunta al atributo de la otra clase (Juego.estudio). La columna va en @JoinColumn, en ese otro lado.

</details>

**72. ¿Dónde se pone @JoinColumn(name = "estudio_id") en una relación 1-N bidireccional?**

- a) En los dos lados
- b) En la lista @OneToMany de Estudio
- c) En el atributo @ManyToOne de Juego, el lado que tiene la FK
- d) En hibernate.cfg.xml

<details><summary>Solución</summary>

**c)** En el atributo @ManyToOne de Juego, el lado que tiene la FK. La columna estudio_id está en la tabla juego. Junto a mappedBy no se puede poner @JoinColumn.

</details>

**73. ¿Qué estrategia de @GeneratedValue corresponde al AUTO_INCREMENT de MySQL?**

- a) SEQUENCE
- b) UUID
- c) IDENTITY
- d) TABLE

<details><summary>Solución</summary>

**c)** IDENTITY. IDENTITY: el id lo genera la base de datos. SEQUENCE usa secuencias (PostgreSQL, Oracle).

</details>

**74. ¿Qué hace verify(repo, never()).insertar(any(), anyInt()) en un test con Mockito?**

- a) Hace que insertar devuelva null
- b) Comprueba que se llamó una vez
- c) Comprueba que insertar lanza excepción
- d) Comprueba que insertar NO se llamó

<details><summary>Solución</summary>

**d)** Comprueba que insertar NO se llamó. verify comprueba llamadas al mock; never() = cero veces. Sirve para ver que con datos malos no se guarda nada.

</details>

**75. En Hibernate 7, ¿con qué se inserta una entidad nueva?**

- a) session.save(obj)
- b) session.persist(obj)
- c) session.insert(obj)
- d) session.saveOrUpdate(obj)

<details><summary>Solución</summary>

**b)** session.persist(obj). save, update, saveOrUpdate y delete ya no existen en Hibernate 7: persist, merge (o dirty checking) y remove.

</details>

**76. hbm2ddl.auto = validate:**

- a) Comprueba que las tablas coinciden con las entidades, sin modificarlas
- b) Borra y crea las tablas
- c) Añade las columnas que falten
- d) No hace nada

<details><summary>Solución</summary>

**a)** Comprueba que las tablas coinciden con las entidades, sin modificarlas. validate es lo normal si te dan la BD hecha: si algo no coincide, Hibernate no arranca y dice qué es.

</details>
