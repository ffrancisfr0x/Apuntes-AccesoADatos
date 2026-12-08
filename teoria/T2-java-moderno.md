# T2 · Java moderno

> Proyecto con ejemplos ejecutables de todo este tema: `proyectos/1-java-moderno` (carpeta `teoria/`).

## 1. Maven

- **GAV**: `groupId` (organización, en dominio inverso), `artifactId` (proyecto) y `version`. El corazón del proyecto es el `pom.xml`.
- **Ciclo de vida**: `validate → compile → test → package → verify → install → deploy`. Cada fase ejecuta **todas las anteriores**: `mvn package` compila y pasa los tests. `clean` borra `target/`. El comando estándar de reconstrucción completa es **`mvn clean install`**.
- **Ámbitos (*scope*)** de las dependencias: `compile` (por defecto), **`provided`** (solo para compilar, como Lombok), **`test`** (solo en los tests, como JUnit, H2 o Mockito) y `runtime`.
- **Maven frente a Gradle**: Maven es **declarativo** (XML, ciclo de vida fijo y fácil de aprender). Gradle es **imperativo** (Groovy o Kotlin DSL, `build.gradle`): más flexible y rápido en proyectos grandes (*daemon* y *build cache*), y el que se usa en Android.

**Modificadores de acceso:** `public` (todos) > `protected` (paquete + subclases) > *por defecto* (solo el paquete) > `private` (solo la clase).

## 2. Lambdas e interfaces funcionales

Una lambda es una **función anónima**: `(parámetros) -> expresión` o `(parámetros) -> { cuerpo }`. Las variables de fuera que usa tienen que ser ***effectively final*** (no se pueden modificar después).

Una **interfaz funcional** (`@FunctionalInterface`) tiene **un solo método abstracto**. Puede tener además métodos `default` y `static`.

| Interfaz | Método | Recibe → devuelve | Ejemplo |
|---|---|---|---|
| `Predicate<T>` | `test` | T → `boolean` | `p -> p.stock() == 0` |
| `Function<T, R>` | `apply` | T → R | `p -> p.nombre()` |
| `Consumer<T>` | `accept` | T → nada | `s -> System.out.println(s)` |
| `Supplier<T>` | `get` | nada → T | `() -> LocalDate.now()` |

**Referencias a métodos:** `Producto::nombre`, `System.out::println`, `String::toUpperCase`, `ArrayList::new`.

## 3. Records

```java
public record Producto(String nombre, String categoria, double precio, int stock) {
    public Producto {                                    // constructor COMPACTO: solo valida
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("nombre vacío");
        if (precio < 0) throw new IllegalArgumentException("precio negativo");
    }
    public double valor() { return precio * stock; }     // puede tener métodos
}
```

- Son **inmutables**: atributos `final` y sin setters. La clase también es `final`.
- Generan solos el constructor, los **getters sin "get"** (`p.nombre()`, no `p.getNombre()`), `equals`, `hashCode` y `toString`.
- ⚠ **No pueden ser entidades de Hibernate**, porque no tienen constructor vacío ni setters. Sí sirven como **DTO**, por ejemplo para exportar a JSON o para mostrar datos.

## 4. Streams

```java
lista.stream()
     .filter(p -> p.stock() > 0)                         // intermedias: devuelven otro stream
     .map(Producto::nombre)
     .sorted()
     .toList();                                          // terminal: produce el resultado
```

| Operación | Qué hace |
|---|---|
| `filter(pred)` / `map(func)` / `sorted()` / `sorted(Comparator)` / `distinct()` / `limit(n)` / `skip(n)` | Intermedias |
| `toList()` / `collect(Collectors.toList())` | Lista |
| `count()` / `sum()` / `average()` (con `mapToInt` o `mapToDouble`) | Números |
| `min(comp)` / `max(comp)` / `findFirst()` | Devuelven un `Optional` |
| `anyMatch` / `allMatch` / `noneMatch` | Devuelven un `boolean` |
| `Collectors.groupingBy(clave)` | `Map<clave, List<T>>` |
| `Collectors.groupingBy(clave, Collectors.counting())` | `Map<clave, Long>` |
| `Collectors.groupingBy(clave, Collectors.averagingDouble(f))` | `Map<clave, Double>` |
| `Collectors.joining(", ")` | Une textos |
| `forEach(consumer)` | Recorre (terminal) |

Comparadores: `Comparator.comparing(Producto::nombre)`, `Comparator.comparingDouble(Producto::precio).reversed()` y `.thenComparing(...)`.

## 5. Colecciones

| Interfaz | Implementaciones | Características |
|---|---|---|
| **List** | `ArrayList` (acceso por índice O(1), inserción O(n)) · `LinkedList` (inserción y borrado rápidos en los extremos) | Ordenada, **admite duplicados** |
| **Set** | `HashSet` (rápido, sin orden) · `LinkedHashSet` (**orden de inserción**) · `TreeSet` (**ordenado**: `Comparable` o `Comparator`) | **Sin duplicados** |
| **Map** | `HashMap` (rápido, sin orden) · `LinkedHashMap` · `TreeMap` (ordenado por clave) | Pares clave-valor con **claves únicas** |

- **List**: `add`, `get(i)`, `set(i, e)`, `remove(i)`, `indexOf`, `subList`, `sort`, `forEach` y `removeIf(pred)`.
- **Set**: `add`, `remove`, `contains`, `addAll` (unión), `retainAll` (intersección) y `removeAll` (diferencia).
- **Map**: `put`, `get`, **`getOrDefault`**, `containsKey`, `remove`, **`merge`**, **`putIfAbsent`**, `forEach`, `keySet`, `values` y `entrySet`.
- **Iterator**: `hasNext()`, `next()` y **`remove()`**, la forma **segura** de borrar mientras recorres. Si borras con `lista.remove(...)` dentro de un `for-each`, salta una `ConcurrentModificationException`.
- Para meter objetos tuyos en un `HashSet` o usarlos como clave de un `HashMap`, tienen que implementar **`equals` y `hashCode`**. Los records y `@Data` de Lombok ya los generan.

```java
Map<String, Integer> stockPorCategoria = new HashMap<>();
for (Producto p : productos) {
    stockPorCategoria.merge(p.categoria(), p.stock(), Integer::sum);   // suma si ya existe
}
```

## 6. Excepciones, logging, Lombok y Javadoc

**Jerarquía:** `Throwable` → `Error` (fallos graves de la JVM) y `Exception`. Dentro de `Exception`:
- ***checked***: el compilador **obliga** a capturarlas o declararlas. Por ejemplo, `IOException` y `SQLException`.
- `RuntimeException` (***unchecked***): no obliga. Por ejemplo, `NullPointerException`, `IllegalArgumentException` y `NumberFormatException`.

`try-with-resources` cierra automáticamente lo que implementa `AutoCloseable`.

**Logging con JUL** (`java.util.logging`):

```java
private static final Logger logger = Logger.getLogger(Main.class.getName());
logger.info("Producto guardado");
logger.warning("Stock bajo: " + nombre);
logger.severe("Error al conectar: " + e.getMessage());
```

Niveles, de mayor a menor gravedad: `SEVERE`, `WARNING`, `INFO`, `CONFIG`, `FINE`, `FINER` y `FINEST`. Los mensajes pueden ir a la consola, a ficheros o a manejadores propios.

**Lombok** (actúa en tiempo de compilación):

| Anotación | Genera |
|---|---|
| `@Data` | Getters, setters, `toString`, `equals`, `hashCode` y un constructor con los campos `final` |
| `@Getter` / `@Setter` | Solo eso |
| `@NoArgsConstructor` / `@AllArgsConstructor` | Constructores |
| `@Builder` | El patrón Builder |
| `@ToString.Exclude` / `@EqualsAndHashCode.Exclude` | Excluyen un campo (**imprescindible en relaciones bidireccionales** de Hibernate) |

**Javadoc**: comentarios `/** … */` con `@param`, `@return` y `@throws`, a partir de los que se genera documentación HTML. Explica el propósito, las precondiciones y las postcondiciones.


## Ejercicios T2 (2 h)

Crea un proyecto Maven de consola con el record `Producto` de la sección 3.3 y esta lista:

```java
List<Producto> ps = List.of(
    new Producto("Teclado",  "PERIFERICOS", 25.0,  10),
    new Producto("Ratón",    "PERIFERICOS", 12.5,   0),
    new Producto("Monitor",  "PANTALLAS",   180.0,  4),
    new Producto("Portátil", "ORDENADORES", 799.0,  2),
    new Producto("Webcam",   "PERIFERICOS", 45.0,   7),
    new Producto("Tablet",   "ORDENADORES", 299.0,  0));
```

Haz cada apartado **con streams**, salvo el E6. Entre corchetes tienes el resultado esperado.

- **E1.** Lista con los nombres de los productos agotados. [`[Ratón, Tablet]`]
- **E2.** El producto más caro, ordenando la lista de mayor a menor precio. [`Portátil`]
- **E3.** El valor total del inventario (suma de `precio × stock`), con 2 decimales. [`2883.00`]
- **E4.** Cuántos productos hay por categoría, y el precio medio por categoría, en un `Map`. [`{ORDENADORES=2, PANTALLAS=1, PERIFERICOS=3}` y `{ORDENADORES=549.0, PANTALLAS=180.0, PERIFERICOS=27.5}`]
- **E5.** (a) Todos los nombres ordenados alfabéticamente y separados por comas. (b) El producto más caro de `PANTALLAS`, usando `Optional`. (c) ¿Hay algún producto de más de 500 €? [(b) `Monitor`; (c) `true`]
- **E6.** **Sin streams**: (a) el stock total por categoría con `HashMap` y `merge`; (b) las categorías sin repetir y ordenadas, con un `Set`; (c) borra de una copia mutable de la lista los productos agotados **usando un `Iterator`**; (d) haz lo mismo que en (c) con `removeIf`. [(a) `{ORDENADORES=2, PANTALLAS=4, PERIFERICOS=17}`; (b) `[ORDENADORES, PANTALLAS, PERIFERICOS]`]
- **Extra.** Intenta crear un `Producto` con nombre vacío, captura la excepción y regístrala con `logger.warning`.
