# Apuntes de ficheros (Tema 3) · versión con 3 capas

Este proyecto es **una app de agenda completa** hecha por capas, más una carpeta
`teoria/` con ejemplos sueltos de cada clase del temario.
Ejecuta `Main` para usar la app y cada archivo de `teoria/` para ver una clase concreta.

Si algo sale en rojo (Jackson, Commons CSV): pestaña **Maven → Reload**.
Si estropeas `data/contactos.csv`, copia `data/contactos-original.csv` encima.

---

## 1. Las 3 capas

```
            ┌──────────────────────────────┐
 PRESENTACIÓN│ Main + ui/Consola           │  pide datos e imprime. Solo usa el SERVICE
            └──────────────┬───────────────┘
                           ▼
            ┌──────────────────────────────┐
 SERVICE    │ service/ContactoService      │  reglas y validaciones. Usa el DAO
            └──────────────┬───────────────┘
                           ▼
            ┌──────────────────────────────┐
 DAO        │ dao/ContactoDAO (interfaz)   │  ÚNICA capa que toca ficheros
            │  ├ ContactoCsvDAO            │
            │  ├ ContactoCommonsCsvDAO     │
            │  ├ ContactoJsonDAO           │
            │  ├ ContactoXmlDAO            │
            │  └ ContactoBinDAO            │
            └──────────────┬───────────────┘
                           ▼
                    data/contactos.csv
 MODEL: model/Contacto (+ Agenda para XML) · lo usan todas las capas
```

| Capa | Puede | No puede |
|---|---|---|
| `Main`, `ui` | leer del teclado, imprimir, llamar al service | tocar ficheros, usar un DAO o validar reglas |
| `service` | validar, decidir, lanzar `IllegalArgumentException`/`IllegalStateException`, llamar al DAO | imprimir ni leer del teclado |
| `dao` | leer y escribir ficheros | validar reglas, imprimir |
| `model` | guardar datos | nada más |

**Cambiar de formato sin tocar código:** en `config.properties` cambia `almacen.formato`
(`csv`, `commonscsv`, `json`, `xml` o `dat`) y `almacen.ruta`. El service y el Main no cambian.
En JDBC será igual: un `ContactoDAO` más que por dentro usa SQL.

### Cómo adaptar esto a un ejercicio

1. `model/`: tu clase (constructor vacío, getters y setters) y tus enum.
2. `dao/`: copia el DAO del formato que pidan y cambia la conversión línea ↔ objeto.
3. `service/`: un método por historia de usuario, con sus validaciones.
4. `Main`: un `case` por historia de usuario, que llama al service e imprime.

---

## 2. Qué clase enseña cada cosa

| Tema del temario | Dónde está |
|---|---|
| File, Path, rutas absolutas/relativas | `teoria/T1_FileYPath` |
| Flujos de bytes y de caracteres, try-with-resources | `teoria/T2_FlujosBytesYTexto` |
| BufferedReader/Writer, leer y escribir a la vez | `teoria/T3_Buffered` |
| Files (NIO), Files.lines, Scanner sobre fichero | `teoria/T4_NioLinesYScanner` |
| Acceso aleatorio | `teoria/T5_RandomAccessFile` |
| URL | `teoria/T6_Url` |
| transient vs @JsonIgnore | `teoria/T7_TransientYJsonIgnore` |
| Properties | `config/Config` + `config.properties` |
| CSV a mano | `dao/ContactoCsvDAO` |
| CSV con Apache Commons CSV | `dao/ContactoCommonsCsvDAO` |
| JSON con Jackson | `dao/ContactoJsonDAO` + anotaciones en `model/Contacto` |
| XML con Jackson | `dao/ContactoXmlDAO` + `model/Agenda` |
| Serialización binaria (ObjectStreams) | `dao/ContactoBinDAO` |
| Importar todo o nada | `service/ContactoService.importarCsv` |
| Excepciones | Los `catch` del `Main` y los `throw` del service |

---

## 3. Anotaciones de Jackson (serialización JSON/XML)

Van en la clase del modelo y deciden cómo queda el JSON o el XML:

| Anotación | Efecto | Ejemplo en `Contacto` |
|---|---|---|
| `@JsonProperty("correo")` | Cambia el nombre del campo en el JSON | `email` sale como `"correo"` |
| `@JsonIgnore` | El campo no sale en el JSON | `notasPrivadas` |
| `@JsonFormat(pattern = "dd/MM/yyyy")` | Formato de una fecha | `"fechaAlta" : "15/09/2026"` |
| `@JsonPropertyOrder({"id", "nombre"})` | Orden de los campos | `id` primero |
| `@JacksonXmlProperty(isAttribute = true)` | En XML va como atributo | `<contacto id="1">` |
| `@JacksonXmlRootElement(localName = "agenda")` | Nombre del elemento raíz del XML | `<agenda>` |
| `@JacksonXmlElementWrapper(localName = "contactos")` | Etiqueta que envuelve una lista | `<contactos>...</contactos>` |

`ObjectMapper` (JSON) y `XmlMapper` (XML) tienen los mismos métodos:
`writeValue(fichero, obj)`, `writeValueAsString(obj)` y `readValue(fichero, Tipo.class)`.
Para leer listas se usa `new TypeReference<List<Contacto>>() {}`.

---

## 4. Las dos serializaciones

|  | Binaria (ObjectStreams) | JSON/XML (Jackson) |
|---|---|---|
| Qué es | Objeto → **bytes** | Objeto → **texto** |
| Requisito | `implements Serializable` | Constructor vacío + getters y setters |
| Excluir un campo | `transient` | `@JsonIgnore` |
| Escribir / leer | `ObjectOutputStream.writeObject` / `ObjectInputStream.readObject` (con cast) | `writeValue` / `readValue` |
| Excepciones | `IOException`, `ClassNotFoundException`, `ObjectStreamException` | `IOException`, `JsonProcessingException` |
| Lo lee una persona | No | Sí |
| Otros lenguajes | No, solo Java | Sí |

---

## 5. Excepciones

| Excepción | Cuándo |
|---|---|
| `IOException` (checked) | Cualquier fallo de fichero: hay que tratarla o declararla con `throws` |
| `FileNotFoundException` / `NoSuchFileException` | El fichero no existe |
| `NumberFormatException` | `Integer.parseInt("abc")` |
| `DateTimeParseException` | Fecha mal escrita |
| `IllegalArgumentException` | `Enum.valueOf` de un valor que no existe, o un dato no válido (en el service) |
| `ArrayIndexOutOfBoundsException` | `partes[3]` en una línea con menos campos |
| `JsonProcessingException` | JSON mal escrito |
| `NotSerializableException` | Serializar una clase que no implementa `Serializable` |
| `ClassNotFoundException` | `readObject` no encuentra la clase del objeto guardado |
| `InvalidClassException` | El `serialVersionUID` no coincide |

---

## 6. Preguntas típicas de teoría

- **java.io frente a java.nio:** java.io es la API clásica, secuencial, basada en flujos (`InputStream`/`OutputStream`, `Reader`/`Writer`) y la clase `File`. java.nio es la moderna, con `Path`, `Files`, canales y buffers; es más eficiente, permite E/S no bloqueante y trae utilidades como `Files.copy` o `Files.walkFileTree`.
- **¿Qué es un flujo?** Un intermediario entre el programa y el origen o destino de los datos. El programa lee o escribe sin preocuparse de dónde vienen ni a dónde van.
- **Bytes frente a caracteres:** `InputStream`/`OutputStream` trabajan con binario; `Reader`/`Writer`, con texto.
- **¿Para qué sirve el buffering?** Para leer y escribir por bloques en memoria, lo que lo hace mucho más rápido. Se consigue envolviendo un flujo: `new BufferedReader(new FileReader(...))`.
- **try-with-resources:** cierra los recursos automáticamente, aunque haya una excepción. Funciona con cualquier `AutoCloseable`.
- **`Files.lines` frente a `readAllLines`:** `Files.lines` es perezoso (lee bajo demanda, ideal para ficheros grandes); `readAllLines` carga el fichero entero en memoria.
- **RandomAccessFile:** trata el fichero como un array de bytes. Con `seek` lees o escribes en cualquier posición.
- **Properties:** un fichero clave=valor para la configuración. Se usa con `load` y `getProperty(clave, porDefecto)`.
- **¿Por qué Commons CSV y no `split`?** Porque gestiona comillas, separadores dentro de un dato y saltos de línea, y permite leer por nombre de columna.
- **DOM, JAXB y Jackson XML:** DOM carga el XML como un árbol de nodos (flexible, pero más código y más memoria); JAXB mapea el XML a objetos con anotaciones; Jackson XML es como el JSON pero con `XmlMapper`.
- **`Serializable`:** es una interfaz marcadora, sin métodos. Todos los atributos de la clase también tienen que ser serializables.
- **`transient`:** el atributo no se serializa y al leer vale null, 0 o false.
- **`serialVersionUID`:** es la versión de la clase. Si no coincide al leer, salta `InvalidClassException`.
- **¿Por qué capas y DAO?** Para separar responsabilidades: cambiar de CSV a MySQL solo cambia el DAO.
