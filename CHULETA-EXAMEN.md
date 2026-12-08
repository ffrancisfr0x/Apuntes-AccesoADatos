# Chuleta para el examen práctico (2 horas)

Tenla abierta durante el examen. Aquí está **dónde va cada cosa** y **qué escribir** para cada tecnología, sin teoría de relleno. La explicación larga de cada punto está en `teoria/`.

---

## 0. Antes de escribir una línea (10 min)

1. **Lee todas las HU** y subraya en cada una:
   - **Datos**: los sustantivos se convierten en clases y atributos (*"un juego tiene título, precio y estudio"*).
   - **Acción**: los verbos se convierten en métodos del service (*"quiero dar de alta…"* → `alta(...)`).
   - **Reglas**: las condiciones se convierten en validaciones del service (*"el precio no puede ser negativo"*).
   - **Salida esperada**: es lo que imprime el Main.
2. **¿Dónde se guardan los datos?** Fichero, JDBC o Hibernate. Lo dice el enunciado o te dan la BD.
3. Haz el **esqueleto de paquetes**: `model`, `dao` (o `repository`), `service` y `Main`. Opcionales: `config` y `ui`.
4. Orden de trabajo: **model → dao → service → Main**, y prueba cada HU nada más acabarla.

### Traductor HU → código

| La HU dice… | En el service / DAO | Con streams (listas) | Con SQL / HQL |
|---|---|---|---|
| "ver / listar todos" | `listar()` | la lista tal cual | `SELECT … ORDER BY` / `from X order by` |
| "ordenados por precio de mayor a menor" | — | `sorted(comparing(X::precio).reversed())` | `ORDER BY precio DESC` |
| "buscar por nombre (que contenga)" | `buscar(texto)` y validar que no esté vacío | `filter(x -> x.nombre().toLowerCase().contains(t))` | `LIKE ?` con `"%"+t+"%"` / `like :t` |
| "buscar por id" | devuelve `Optional` → `orElseThrow` | `filter(...).findFirst()` | `WHERE id = ?` / `s.find(X.class, id)` |
| "cuántos hay de cada X" | `Map<X, Long>` | `groupingBy(X::cat, counting())` | `GROUP BY` → `Object[]` |
| "el más caro / barato" | `Optional` | `max(comparing(...))` | `ORDER BY … LIMIT 1` / `setMaxResults(1)` |
| "total / media" | `double` | `mapToDouble(...).sum() / average()` | `SUM()` / `AVG()` |
| "dar de alta" | validar → `dao.insertar` | `lista.add` y `guardar` | `INSERT` / `persist` |
| "no puede repetirse X" | `if (dao.buscarPorX(x).isPresent()) throw …` | `anyMatch` | `SELECT … WHERE x = ?` antes de insertar |
| "modificar X" | comprobar que existe → `dao.actualizar` | buscar y `set`, luego `guardar` | `UPDATE … WHERE id = ?` / `find` + `set` (dirty checking) |
| "borrar / dar de baja" | si `false` → "no existe" | `removeIf` | `DELETE … WHERE id = ?` / `find` + `remove` |
| "si falla uno, no se guarda ninguno" | **transacción** | validar todo antes (todo o nada) | `setAutoCommit(false)` / `inTransaction` |

### Qué excepción lanza el service

- `IllegalArgumentException`: **un dato no vale**. Por ejemplo: nombre vacío, precio negativo, fecha futura.
- `IllegalStateException`: **no existe** algo o **no se cumple una regla**. Por ejemplo: id inexistente, sin stock, repetido.
- El **Main** las captura y hace `System.out.println("Error: " + e.getMessage())`.

---

## 1. Las 3 capas: qué va y qué NO va en cada una

| Capa | Qué hace | Lo que SÍ va | Lo que NUNCA va |
|---|---|---|---|
| `model` | Representa los datos | atributos, constructores, getters/setters, `toString`; en Hibernate, las anotaciones | `println`, SQL, ficheros |
| `dao` / `repository` | Lee y guarda **sin pensar** | ficheros, SQL, HQL, `mapRow` | validaciones de negocio, `println`, `Scanner` |
| `service` | Las **reglas** de las HU | validar, comprobar que existe, calcular, combinar varios DAO | `println`, `Scanner`, SQL o HQL |
| `Main` (+ `ui/Consola`) | Habla con el usuario | menú, `Scanner`, `println`, `try/catch` de errores | acceso a datos (ni `Files`, ni `Connection`, ni `Session`) |

> **Regla de oro:** el Main solo conoce al **service**. El service solo conoce **interfaces** DAO/Repository. Solo el DAO sabe *cómo* se guarda.

---

## 2. FICHEROS: receta

**Estructura**: el proyecto `proyectos/2-ficheros` está organizado así.
```
model/Contacto.java            ← clase normal (Jackson necesita constructor vacío + getters/setters)
dao/ContactoDAO.java           ← interface: List<Contacto> leerTodos(); void guardarTodos(List<Contacto>)
dao/ContactoCsvDAO.java        ← implementación (o Json / Xml / Bin)
service/ContactoService.java   ← carga la lista, aplica reglas, llama a guardarTodos tras cada cambio
Main.java
data/contactos.csv             ← al lado del pom.xml (ruta relativa "data/contactos.csv")
```

**CSV a mano**
```java
List<String> lineas = Files.readAllLines(ruta);
for (int i = 1; i < lineas.size(); i++) {          // 1 = saltar cabecera
    String[] p = lineas.get(i).split(";");
    lista.add(new Contacto(Integer.parseInt(p[0]), p[1], p[2], LocalDate.parse(p[3])));
}
// guardar
List<String> out = new ArrayList<>(List.of("id;nombre;email;fechaAlta"));
for (Contacto c : lista) out.add(c.getId() + ";" + c.getNombre() + ";" + c.getEmail() + ";" + c.getFechaAlta());
Files.write(ruta, out);
```

**JSON con Jackson**
```java
ObjectMapper mapper = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
        .enable(SerializationFeature.INDENT_OUTPUT);
List<Contacto> lista = mapper.readValue(ruta.toFile(), new TypeReference<List<Contacto>>() {});
mapper.writeValue(ruta.toFile(), lista);
```

**Id nuevo en ficheros**: `int nuevoId = lista.stream().mapToInt(Contacto::getId).max().orElse(0) + 1;`

**Importar todo o nada**: recorre **todas** las filas y guarda las válidas en `nuevos` y los fallos en `errores` (con el número de línea). Si `errores` no está vacía, no añades nada y los devuelves. Si está vacía, `lista.addAll(nuevos)` y después `guardarTodos`.

---

## 3. JDBC: receta

**Estructura** (proyecto `proyectos/3-jdbc`)
```
config/DatabaseConfig.java     ← crea el DataSource leyendo db.properties (¡en .gitignore!)
model/Contacto.java
dao/DAO.java                   ← interface genérica: listarTodos, buscarPorId, insertar, actualizar, eliminar
dao/ContactoDAO.java           ← extends DAO<Contacto,Integer> + métodos propios
dao/jdbc/ContactoDAOJdbc.java  ← implementación: recibe DataSource en el constructor
dao/PersistenciaException.java ← RuntimeException que envuelve la SQLException
service/AgendaService.java
Main.java
```

**El patrón de TODOS los métodos**
```java
try (Connection con = ds.getConnection();
     PreparedStatement ps = con.prepareStatement("SELECT * FROM juego WHERE precio < ?")) {
    ps.setDouble(1, max);                          // parámetros desde 1
    try (ResultSet rs = ps.executeQuery()) {       // SELECT → executeQuery
        while (rs.next()) lista.add(mapRow(rs));
    }
} catch (SQLException e) {
    throw new PersistenciaException("Error al listar", e);
}
```
- `INSERT`, `UPDATE` y `DELETE` → `executeUpdate()`. Devuelve el número de filas afectadas; `> 0` significa que existía.
- Id autogenerado: `prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)` y después `ps.getGeneratedKeys()`.
- `mapRow`: `new Juego(rs.getInt("id"), rs.getString("titulo"), rs.getDouble("precio"), rs.getDate("fecha").toLocalDate())`.
- Un `null` en un `Integer`: `setNull(i, Types.INTEGER)`. Al leerlo, `rs.getInt` da 0, así que comprueba `rs.wasNull()`.

**Transacción** (varias sentencias que van juntas)
```java
try (Connection con = ds.getConnection()) {
    con.setAutoCommit(false);
    try {
        // ... varias sentencias con la MISMA con ...
        con.commit();
    } catch (SQLException e) {
        con.rollback();
        throw e;
    } finally {
        con.setAutoCommit(true);
    }
}
```

---

## 4. HIBERNATE: receta (estilo de clase)

**Estructura** (proyecto `proyectos/4-hibernate`)
```
resources/hibernate.cfg.xml           ← conexión + hbm2ddl.auto + <mapping class="..."/> de CADA entidad
config/HibernateUtil.java             ← SessionFactory única (Singleton)
model/Mascota.java                    ← @Entity con anotaciones
repository/MascotaRepository.java     ← interface
repository/hibernate/MascotaRepositoryHibernate.java ← recibe SessionFactory; usa sf.fromSession / inTransaction
service/ClinicaService.java           ← igual que con JDBC
Main.java                             ← HibernateUtil.cerrar() al salir
```

**Mapear una entidad: las 5 preguntas**

1. **¿Qué tabla?** `@Entity` + `@Table(name = "juego")`.
2. **¿Cuál es la clave?** `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)` (AUTO_INCREMENT).
3. **¿El atributo se llama distinto de la columna, o tiene restricciones?** `@Column(name = "fecha_lanzamiento", nullable = false, length = 100)`.
4. **¿Es un enum?** `@Enumerated(EnumType.STRING)`.
5. **¿Es otra entidad (FK)?**
   - Lado con la FK (el N): `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name = "estudio_id")`.
   - Lado de la lista (el 1, opcional): `@OneToMany(mappedBy = "estudio")`. **Sin `@JoinColumn`.**
   - N-M: `@ManyToMany` + `@JoinTable(name = "...", joinColumns = @JoinColumn(name = "a_id"), inverseJoinColumns = @JoinColumn(name = "b_id"))`.

Y siempre: **constructor vacío**, getters/setters, imports de `jakarta.persistence.*` y un `toString` **sin** las relaciones.

**Repository: las 4 formas de abrir sesión**
```java
sf.fromSession(s -> ...)       // consultas que DEVUELVEN algo
sf.inTransaction(s -> ...)     // cambios que no devuelven nada
sf.fromTransaction(s -> ...)   // cambios que devuelven algo (boolean, el objeto...)
sf.inSession(s -> ...)         // sin transacción ni retorno (poco usado)
```

| Operación | Código |
|---|---|
| Listar | `sf.fromSession(s -> s.createSelectionQuery("from Juego order by titulo", Juego.class).getResultList())` |
| Por id | `sf.fromSession(s -> Optional.ofNullable(s.find(Juego.class, id)))` |
| Filtro | `... "from Juego j where j.precio < :max", Juego.class).setParameter("max", max).getResultList()` |
| Uno o ninguno | `... .uniqueResultOptional()` |
| Con relación LAZY para usar fuera | `"select j from Juego j join fetch j.estudio"` |
| Insertar | `sf.inTransaction(s -> s.persist(juego));` → después `juego.getId()` ya tiene valor |
| FK sin SELECT | `juego.setEstudio(s.getReference(Estudio.class, estudioId));` |
| Modificar | `sf.fromTransaction(s -> { Juego j = s.find(Juego.class, id); if (j == null) return false; j.setPrecio(p); return true; })` |
| Borrar | igual, pero con `s.remove(j)` |
| Contar por grupo | `createSelectionQuery("select j.genero, count(j) from Juego j group by j.genero", Object[].class)` |
| UPDATE masivo | `sf.fromTransaction(s -> s.createMutationQuery("update Juego set precio = precio * 0.9 where ...").executeUpdate())` |

**HQL usa clases y atributos** (`Juego`, `j.fechaLanzamiento`), no tablas ni columnas.

---

## 5. Main (igual para las 3 tecnologías)

```java
public static void main(String[] args) {
    JuegoService service = JuegoService.crear();     // o new JuegoService(new JuegoDAOJdbc(ds))
    int op;
    do {
        System.out.println("1. Listar  2. Alta  ...  0. Salir");
        op = Consola.opcion();
        try {
            switch (op) {
                case 1 -> service.listar().forEach(System.out::println);
                case 2 -> { Juego j = service.alta(Consola.texto("Título: "), Consola.decimal("Precio: "));
                            System.out.println("Creado con id " + j.getId()); }
                case 0 -> System.out.println("Adiós");
                default -> System.out.println("Opción no válida");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    } while (op != 0);
}
```

---

## 6. Plan para las 2 horas

| Tiempo | Qué hacer |
|---|---|
| 0:00–0:10 | Leer todas las HU, apuntar entidades, reglas y salidas. Crear paquetes. |
| 0:10–0:30 | `model` (+ anotaciones o `mapRow`) y configuración. **Arrancar y listar algo** (HU más fácil). |
| 0:30–1:30 | Una HU cada ~10 min: método DAO → método service → opción del menú → **probar**. |
| 1:30–1:50 | HU difíciles (transacción, importar, estadísticas). |
| 1:50–2:00 | Probar todas las salidas esperadas, quitar código muerto, **commit + push**. |

**Si te atascas en una HU**, déjala con `throw new UnsupportedOperationException("pendiente")` y pasa a la siguiente. Vale más tener 8 HU funcionando que 10 a medias.

## 7. Comprobación antes de entregar

- [ ] El Main no importa nada de `java.sql`, `java.nio.file` ni `org.hibernate.Session`.
- [ ] El service no tiene ningún `println`.
- [ ] Todos los SQL usan `?`; ninguno concatena valores.
- [ ] Cada `@Entity` está en `hibernate.cfg.xml`.
- [ ] Los `toString` no imprimen relaciones (evitas el bucle infinito y la `LazyInitializationException`).
- [ ] Las contraseñas no están en Git (están en un `.properties` del `.gitignore` o en la variable `DB_PASSWORD`).
- [ ] Probado cada caso de error que piden las HU (id que no existe, dato inválido, repetido).
