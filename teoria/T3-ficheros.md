# T3 · Persistencia en archivos

> Proyecto con todo esto funcionando: `proyectos/2-ficheros`. Es una agenda con 3 capas que guarda en CSV, JSON, XML o binario según `config.properties`, y la carpeta `teoria/` tiene un ejemplo de cada clase.

## 1. ¿Qué es y para qué sirve?

**Persistir** es guardar los datos para que sobrevivan al cierre del programa. Sin persistencia, todo lo que hay en una `List` se pierde al terminar.
La forma más sencilla de persistir es en **ficheros**: texto plano, CSV, JSON, XML o binario.

| Formato | Cómo es | Ventajas | Inconvenientes | Uso típico |
|---|---|---|---|---|
| **Texto plano** | Líneas sin estructura | Lo lee cualquiera | Sin estructura | Logs, notas |
| **CSV** | Una fila por línea, campos separados por `;` | Tabular, lo abre Excel | Sin tipos ni objetos anidados | Importar/exportar tablas |
| **JSON** | `{"clave": valor}` | Estructurado, anidado, cualquier lenguaje | Más verboso que CSV | API web, configuración, exportar |
| **XML** | `<etiqueta>valor</etiqueta>` | Estructurado, validable | Muy verboso | Sistemas antiguos, configuración |
| **Binario** (serialización) | Bytes | Guarda cualquier objeto Java en una línea | Solo Java, ilegible, se rompe si cambias la clase | Copias de seguridad |
| **Properties** | `clave=valor` | Simple | Solo texto plano | Configuración |

## 2. Conceptos clave

### 2.1. Rutas: `File` y `Path`

- **Ruta absoluta**: desde la raíz del sistema (`C:\Users\...` o `/home/...`).
- **Ruta relativa**: desde el directorio de trabajo. **En IntelliJ, es la raíz del proyecto** (donde está el `pom.xml`). Por eso `data/contactos.csv` funciona si la carpeta `data/` está al lado del `pom.xml`, no dentro de `src`.
- `File` (java.io, clásica): `exists()`, `isFile()`, `isDirectory()`, `mkdirs()`, `length()`, `list()`, `delete()`.
- `Path` + `Files` (java.nio, moderna): `Path.of("data", "x.csv")`, `Files.exists(p)`, `Files.createDirectories(p)`, `Files.copy`, `Files.move`, `Files.deleteIfExists`, `Files.size`, `Files.list`.

### 2.2. java.io frente a java.nio

| | java.io (clásica) | java.nio (moderna) |
|---|---|---|
| Rutas | `File` | `Path` + `Files` |
| Modelo | Flujos (*streams*) secuenciales | Canales y *buffers*; E/S no bloqueante |
| Uso | `FileReader`, `BufferedReader`, `FileInputStream`... | `Files.readAllLines`, `Files.write`, `Files.lines`... |

### 2.3. Flujos (streams de E/S)

Un **flujo** es un intermediario entre el programa y el origen o destino de los datos. El programa lee o escribe en él sin preocuparse de dónde vienen ni a dónde van.

|  | Leer | Escribir | Para |
|---|---|---|---|
| **Bytes** | `InputStream` → `FileInputStream` | `OutputStream` → `FileOutputStream` | Binario: imágenes, `.dat`, serialización |
| **Caracteres** | `Reader` → `FileReader` | `Writer` → `FileWriter` | Texto |

- `read()` devuelve el siguiente byte o carácter como `int`, o **-1 al llegar al final**.
- **Buffered** (`BufferedReader`/`BufferedWriter`): envuelve a otro flujo y lee o escribe **por bloques**, lo que es mucho más rápido. Su patrón de lectura es: `while ((linea = br.readLine()) != null)`.
- `readAllLines` carga **todo** el fichero en memoria; `BufferedReader` y `Files.lines` leen **línea a línea**, así que valen para ficheros enormes. `Files.lines` es **perezoso** y hay que cerrarlo.
- **`RandomAccessFile`**: acceso **aleatorio**. Trata el fichero como un array de bytes y con `seek(posición)` salta a donde quieras. Los flujos normales son secuenciales.
- **`Scanner`** también lee ficheros con formato: `hasNextInt()`, `nextInt()`...

### 2.4. try-with-resources

```java
try (BufferedReader br = Files.newBufferedReader(ruta)) {   // se cierra SOLO al salir,
    ...                                                       // aunque haya excepción
}
```

Vale para cualquier clase que implemente `AutoCloseable`. Un fichero sin cerrar puede quedar bloqueado o a medio escribir.

### 2.5. Excepciones

`IOException` es **checked**: hay que capturarla (`try/catch`) o declararla (`throws IOException`). Sus hijas más típicas son `FileNotFoundException` y `NoSuchFileException`.

## 3. Cómo se hace cada cosa

### 3.1. Texto con NIO (lo más directo)

```java
Path p = Path.of("data/notas.txt");
Files.createDirectories(p.getParent());                    // crea data/ si no existe
Files.write(p, List.of("uno", "dos"));                      // escribe (SOBRESCRIBE)
Files.write(p, List.of("tres"), StandardOpenOption.APPEND); // añade al final
List<String> lineas = Files.readAllLines(p);                // lee todo
String todo = Files.readString(p);
```

### 3.2. Properties (configuración)

```java
Properties props = new Properties();
try (InputStream in = new FileInputStream("config.properties")) {   // raíz del proyecto
    props.load(in);
}
String ruta = props.getProperty("ruta.csv", "data/contactos.csv");   // con valor por defecto
// En src/main/resources:  getClass().getResourceAsStream("/config.properties")
```

`getProperty` devuelve **siempre** un `String`: los números se convierten con `Integer.parseInt`.

### 3.3. CSV a mano: el DAO de CSV

```java
// LEER: fichero -> lista
List<String> lineas = Files.readAllLines(ruta);
for (int i = 1; i < lineas.size(); i++) {               // i = 1: se salta la CABECERA
    String[] p = lineas.get(i).split(";");                // "1;Ana;ana@mail.com;2026-09-15"
    lista.add(new Contacto(Integer.parseInt(p[0]), p[1], p[2], LocalDate.parse(p[3])));
}

// GUARDAR: lista -> fichero (se reescribe entero)
List<String> salida = new ArrayList<>();
salida.add("id;nombre;email;fechaAlta");                 // primero la cabecera
for (Contacto c : contactos) {
    salida.add(c.getId() + ";" + c.getNombre() + ";" + c.getEmail() + ";" + c.getFechaAlta());
}
Files.write(ruta, salida);
```

- Usa `;` como separador: un dato puede llevar comas.
- Fechas en formato ISO (`2026-09-15`): `LocalDate.parse` y `toString()` lo usan directamente.
- Decimales con punto (`8.5`) para `Double.parseDouble`.
- **Apache Commons CSV** (el que recomienda el temario) gestiona comillas y separadores dentro de un dato, y permite leer por nombre de columna (`fila.get("nombre")`). Al leer hace falta `setSkipHeaderRecord(true)`; al escribir, `CSVPrinter.printRecord(...)`.

### 3.4. Importar "todo o nada"

Si **una sola** línea está mal, no entra **ninguna**. Se hacen dos pasadas:

1. **Revisar** todas las líneas: las buenas van a una lista `nuevos` y los fallos a una lista `errores` (`"Línea 4: fecha no válida"`). No se toca nada.
2. Si `errores` no está vacía, se muestran y se sale. Si está vacía, `addAll(nuevos)` y se guarda.

La cabecera es la línea 1, así que el índice `i` corresponde a la línea `i + 1`.

### 3.5. JSON con Jackson

```java
ObjectMapper mapper = new ObjectMapper();
mapper.registerModule(new JavaTimeModule());                        // para LocalDate
mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);     // fecha como "2026-09-15"
mapper.enable(SerializationFeature.INDENT_OUTPUT);                  // con sangría

mapper.writeValue(new File("data/contactos.json"), lista);                       // SERIALIZAR
List<Contacto> leidos = mapper.readValue(new File("data/contactos.json"),
                                         new TypeReference<List<Contacto>>() {});  // DESERIALIZAR
String json = mapper.writeValueAsString(contacto);                               // a un String
```

- **Listas**: hace falta `TypeReference`, porque `List<Contacto>.class` no existe en Java (por el borrado de tipos).
- **Clases normales**: necesitan constructor vacío y getters/setters. Los **records** funcionan directamente (Jackson 2.12+).
- **Anotaciones para personalizar la serialización**:

| Anotación | Efecto |
|---|---|
| `@JsonProperty("correo")` | El campo se llama distinto en el JSON |
| `@JsonIgnore` | El campo no sale en el JSON |
| `@JsonFormat(pattern = "dd/MM/yyyy")` | Formato de una fecha |
| `@JsonPropertyOrder({"id", "nombre"})` | Orden de los campos |

- Dependencias: `jackson-databind` y `jackson-datatype-jsr310` (para las fechas).

### 3.6. XML

- **Jackson XML** (`XmlMapper`, hijo de `ObjectMapper`): mismos métodos que en JSON. Necesita un elemento raíz (una clase que envuelva la lista) y usa anotaciones como `@JacksonXmlRootElement`, `@JacksonXmlElementWrapper` y `@JacksonXmlProperty(isAttribute = true)`.
- **DOM**: carga el XML entero como un árbol de nodos. Es muy flexible, pero requiere más código y más memoria.
- **JAXB**: mapea XML a objetos con anotaciones (`@XmlRootElement`...). Más sencillo que DOM.

### 3.7. Serialización binaria (ObjectStreams)

```java
// La clase:  public class Contacto implements Serializable { private static final long serialVersionUID = 1L; ... }
try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("data/backup.dat"))) {
    out.writeObject(new ArrayList<>(contactos));
}
try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("data/backup.dat"))) {
    List<Contacto> copia = (List<Contacto>) in.readObject();     // devuelve Object: CAST
}
```

| Concepto | Qué es |
|---|---|
| `Serializable` | Interfaz **marcadora**: no tiene métodos, solo marca la clase como "se puede guardar". Sus atributos también tienen que serlo |
| `transient` | Ese atributo **no se guarda**: al leer vale `null`, 0 o `false` |
| `serialVersionUID` | Versión de la clase. Si no coincide al leer → `InvalidClassException` |
| Excepciones | `IOException`, `ClassNotFoundException`, `NotSerializableException` |

**Las dos "serializaciones":** la binaria (`Serializable`/`transient`) y la de JSON/XML (Jackson, con `@JsonIgnore`/`@JsonProperty`). Para excluir un campo, `transient` vale en la binaria y `@JsonIgnore` en JSON. `transient` **no afecta a Jackson**.

## 4. Dónde va cada cosa en un proyecto de ficheros

```text
mi-proyecto/
├── pom.xml                    dependencias (jackson-databind, jackson-datatype-jsr310, commons-csv)
├── config.properties          rutas (ruta.csv=..., ruta.json=...)
├── data/                      los ficheros de datos (FUERA de src)
└── src/main/java/paquete/
    ├── model/                 clases de datos (record o clase con get/set) y enums
    ├── dao/                   LA ÚNICA capa que toca ficheros: leer/guardar CSV, JSON...
    ├── service/               reglas: validar, no repetir, importar todo o nada. Llama al DAO
    ├── ui/Consola.java        leer del teclado sin que se rompa
    └── Main.java              menú: pide, llama al service e imprime
```

**Main → Service → DAO → fichero.** El `Main` nunca abre un fichero y el DAO nunca imprime nada.

## 5. Errores típicos

| Error | Causa | Solución |
|---|---|---|
| `NoSuchFileException` / `FileNotFoundException` | El fichero no existe o la ruta es incorrecta | `Files.exists` antes de leer; `data/` en la raíz del proyecto |
| `ArrayIndexOutOfBoundsException` en `partes[3]` | Una línea tiene menos campos | Comprobar `partes.length` antes |
| `NumberFormatException` | `parseInt("abc")` o un decimal con coma | Validar o capturar; decimales con punto en el CSV |
| `DateTimeParseException` | Fecha mal escrita | Capturar y dar un mensaje con el formato esperado |
| La primera "fila" da error | No te has saltado la cabecera | Empezar en `i = 1` |
| `InvalidDefinitionException: Java 8 date/time type not supported` | Falta el `JavaTimeModule` | `mapper.registerModule(new JavaTimeModule())` |
| `MismatchedInputException` | El JSON no tiene la forma esperada | ¿Es una lista? Usa `TypeReference` |
| `NotSerializableException` | La clase o un atributo no es `Serializable` | `implements Serializable` |
| Tildes raras | Codificación | `StandardCharsets.UTF_8` al leer y escribir |

## 6. Preguntas de examen

- **¿Diferencia entre `Reader`/`Writer` e `InputStream`/`OutputStream`?** Los primeros trabajan con caracteres (texto); los segundos, con bytes (binario).
- **¿Para qué sirve un buffer?** Para leer o escribir por bloques en memoria. Es mucho más rápido que hacerlo carácter a carácter.
- **¿`readAllLines` o `BufferedReader`?** `readAllLines` carga todo el fichero en memoria; `BufferedReader` lee línea a línea y sirve para ficheros grandes.
- **¿Qué hace try-with-resources?** Cierra el recurso automáticamente, aunque haya una excepción.
- **¿Qué diferencia hay entre una excepción checked y una unchecked?** El compilador obliga a tratar las checked (`IOException`); las unchecked (`RuntimeException`) no.
- **¿Acceso secuencial o aleatorio?** El secuencial recorre el fichero de principio a fin; el aleatorio (`RandomAccessFile` + `seek`) va directamente a una posición.
- **CSV, JSON y binario:** el CSV es tabular y sencillo; el JSON es estructurado, anidado y portable; el binario guarda cualquier objeto, pero solo vale para Java, no lo lee una persona y se rompe al cambiar la clase.
- **`Serializable`, `transient`, `serialVersionUID`:** el primero es una interfaz marcadora; el segundo excluye un atributo; el tercero es la versión de la clase.
- **¿Cómo se excluye un campo en JSON?** Con `@JsonIgnore`.
- **DOM, JAXB y Jackson XML:** DOM es un árbol en memoria; JAXB usa anotaciones; Jackson XML funciona como el JSON.
- **¿Por qué la configuración va en un `.properties`?** Para cambiar rutas o credenciales sin recompilar y sin subirlas a Git.
- **¿Por qué un DAO?** Para separar el acceso a datos del resto: si pasas de CSV a MySQL, solo cambias el DAO.
