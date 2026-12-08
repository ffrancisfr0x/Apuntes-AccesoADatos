# T5 · ORM con Hibernate

> Proyecto con todo esto funcionando: `proyectos/4-hibernate`. Es la clínica veterinaria con Hibernate, con relaciones 1-N y N-M, `@Formula`, la carpeta `teoria/` (ciclo de vida, LazyInitializationException, HQL, Criteria) y tests con Mockito.
> **Aviso:** ese proyecto no se ha podido ejecutar al prepararlo (solo se ha comprobado que compila). Si te da un error, es fácil de arreglar.

## 1. ¿Qué es y para qué sirve?

**ORM** (*Object-Relational Mapping*) es una técnica que convierte automáticamente entre **objetos Java** y **filas de tablas**.

Resuelve el **desajuste objeto-relacional**: en Java hay objetos con referencias entre sí (un `Juego` tiene un `Estudio`), listas y herencia. En la base de datos hay tablas, filas y claves foráneas (`estudio_id`).

|  | JDBC | Hibernate (ORM) |
|---|---|---|
| Escribes | Todo el SQL y el `mapRow` | Anotaciones en las clases y consultas sobre objetos |
| Leer por id | SELECT + ResultSet + mapRow | `session.find(Juego.class, id)` |
| Insertar | INSERT + `getGeneratedKeys` | `session.persist(juego)` |
| Modificar | UPDATE | Cambiar el objeto dentro de una transacción |
| Relaciones | `estudio_id` y JOIN a mano | `juego.getEstudio().getNombre()` |

- **Ventajas**: mucho menos código, independencia de la base de datos (dialectos), relaciones como objetos y caché.
- **Inconvenientes**: curva de aprendizaje, menos control del SQL y problemas de rendimiento si se usa mal (problema N+1, LAZY).

### JPA frente a Hibernate

- **JPA** (*Jakarta Persistence*) es la **especificación** estándar: anotaciones (`@Entity`...), `EntityManager` y JPQL.
- **Hibernate** es una **implementación** de JPA (la más usada) y añade cosas propias: `Session`, HQL, `@Formula`...
- `Session` (Hibernate) y `EntityManager` (JPA) hacen lo mismo. `Session` tiene métodos propios de Hibernate; `EntityManager` es portable.

## 2. Las piezas de Hibernate

| Pieza | Qué es | Cuántas |
|---|---|---|
| `hibernate.cfg.xml` | Configuración: conexión, dialecto y lista de entidades | 1 |
| `SessionFactory` | Configura Hibernate y **fabrica sesiones**. Crearla es caro | **1 por aplicación** (Singleton en `HibernateUtil`) |
| `Session` | Una "conversación" con la base de datos: CRUD, consultas y caché de primer nivel | Se abre y cierra por operación |
| `Transaction` | `commit()` / `rollback()` | Una por grupo de cambios |
| Entidad | Clase anotada con `@Entity` = una tabla | Una por tabla |
| Query | Consulta HQL | Las que hagan falta |

**Flujo clásico:** inicializar Hibernate → abrir sesión → empezar transacción → operar → commit (o rollback) → cerrar sesión.
**Flujo moderno:** `sf.inTransaction(s -> ...)` hace todo lo anterior solo.

## 3. Configuración

### 3.1. `pom.xml`

`hibernate-core` (trae Jakarta Persistence) + el driver (`mysql-connector-j`) + Lombok (opcional, con scope `provided`).

### 3.2. `src/main/resources/hibernate.cfg.xml`

```xml
<hibernate-configuration>
  <session-factory>
    <property name="hibernate.connection.driver_class">com.mysql.cj.jdbc.Driver</property>
    <property name="hibernate.connection.url">jdbc:mysql://localhost:3306/tienda</property>
    <property name="hibernate.connection.username">dam</property>
    <property name="hibernate.connection.password">dam</property>
    <property name="hibernate.dialect">org.hibernate.dialect.MySQLDialect</property>
    <property name="hibernate.show_sql">true</property>
    <property name="hibernate.hbm2ddl.auto">validate</property>
    <mapping class="tienda.model.Estudio"/>        <!-- TODAS las entidades -->
    <mapping class="tienda.model.Juego"/>
  </session-factory>
</hibernate-configuration>
```

| `hbm2ddl.auto` | Qué hace con las tablas al arrancar |
|---|---|
| `validate` | **Comprueba** que coinciden con las entidades, sin tocarlas (lo normal si te dan la base de datos hecha) |
| `update` | Crea o añade lo que falte, sin borrar datos |
| `create` | **Borra y crea** las tablas, y ejecuta `import.sql` |
| `create-drop` | Como `create`, y además las borra al cerrar |
| `none` | No hace nada |

### 3.3. `HibernateUtil` (patrón Singleton)

```java
public class HibernateUtil {
    private static SessionFactory sessionFactory;
    private HibernateUtil() { }
    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            sessionFactory = new Configuration().configure().buildSessionFactory();  // lee el cfg.xml
        }
        return sessionFactory;
    }
    public static void cerrar() { if (sessionFactory != null) sessionFactory.close(); }
}
```

La contraseña se puede pasar con una variable de entorno: `cfg.setProperty("hibernate.connection.password", System.getenv("DB_PASSWORD"))`.

## 4. Mapear entidades: las 5 preguntas

Para guardar una clase, Hibernate necesita respuesta a cinco preguntas. **Cada anotación es una respuesta.**

| Pregunta | Anotación |
|---|---|
| 1. ¿Esta clase va a una tabla? ¿Cuál? | `@Entity` + `@Table(name = "juego")` **encima de la clase** |
| 2. ¿Cuál es la clave primaria? ¿Quién la genera? | `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)` (= AUTO_INCREMENT) |
| 3. ¿Alguna columna tiene otro nombre o reglas? | `@Column(name = "fecha_alta", nullable = false, unique = true, length = 50)`. Si coincide y no tiene reglas, no hace falta |
| 4. ¿Cómo guardo un enum? | `@Enumerated(EnumType.STRING)`: como texto (nunca `ORDINAL`) |
| 5. ¿Apunta a otra clase? ¿Dónde está la clave foránea? | En el lado que **tiene** la FK: `@ManyToOne` + `@JoinColumn(name = "estudio_id")`. En el otro lado: `@OneToMany(mappedBy = "estudio")` |

Además, una entidad necesita:

- **Constructor vacío.**
- **Getters y setters.**
- `implements Serializable`, como pide el temario.
- Un `id` de tipo `Integer` o `Long` (no `int`, para que pueda ser `null` antes de guardarse).
- **Un `toString` sin las relaciones**: si no, salta un `StackOverflowError` o una `LazyInitializationException`.

Con Lombok: `@Data @NoArgsConstructor` y `@ToString.Exclude` / `@EqualsAndHashCode.Exclude` en las listas. **Los records no sirven como entidades.**

Otras anotaciones del temario:

| Anotación | Para qué |
|---|---|
| `@Transient` | El atributo **no se guarda** (solo vive en memoria) |
| `@Formula("expresión SQL")` | Campo **calculado** por la base de datos al cargar; de solo lectura |
| `@Temporal` | Solo con el antiguo `java.util.Date`. **Con `LocalDate` no se usa** |

Todas son de `jakarta.persistence`, salvo `@Formula`, que es de `org.hibernate.annotations`.

## 5. Relaciones

### 5.1. 1-N / N-1 (la que más cae)

```java
@Entity @Table(name = "juego")
public class Juego {                               // lado N: TIENE la columna estudio_id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudio_id")               // nombre de la columna FK
    private Estudio estudio;
}

@Entity @Table(name = "estudio")
public class Estudio {                             // lado 1: la lista
    @OneToMany(mappedBy = "estudio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Juego> juegos = new ArrayList<>();       // inicializada vacía

    public void addJuego(Juego j) {                // método de mantenimiento: los DOS lados
        juegos.add(j);
        j.setEstudio(this);
    }
}
```

- **`mappedBy = "estudio"`**: "la relación ya está definida en el atributo `estudio` de Juego". Va en el lado **inverso** (la lista).
- **`@JoinColumn` va solo en el lado con la FK** (el `@ManyToOne`). **Nunca junto a `mappedBy`.**
- El lado que manda es el `@ManyToOne`: lo que se guarda es `juego.setEstudio(...)`.

### 5.2. N-M

Necesita una **tabla intermedia** (por ejemplo `mascota_vacuna`).

```java
// Lado dueño (Mascota):
@ManyToMany
@JoinTable(name = "mascota_vacuna",
           joinColumns = @JoinColumn(name = "mascota_id"),
           inverseJoinColumns = @JoinColumn(name = "vacuna_id"))
private Set<Vacuna> vacunas = new HashSet<>();

// Lado inverso (Vacuna):
@ManyToMany(mappedBy = "vacunas")
private Set<Mascota> mascotas = new HashSet<>();
```

Se modifica el `Set` del lado dueño, y Hibernate inserta o borra las filas de la tabla intermedia. Si la tabla intermedia tiene columnas propias (por ejemplo una fecha), se convierte en una entidad con dos `@ManyToOne`.

### 5.3. 1-1

`@OneToOne` + `@JoinColumn` en un lado y `@OneToOne(mappedBy = ...)` en el otro, o compartiendo la clave primaria con `@MapsId`.

### 5.4. Cascade y fetch

| CascadeType | Lo que haces al padre se hace a los hijos |
|---|---|
| `PERSIST` | `persist(padre)` guarda también los hijos |
| `MERGE` | Propaga el `merge` |
| `REMOVE` | Borrar el padre borra los hijos |
| `ALL` | Todas (PERSIST, MERGE, REMOVE, REFRESH y DETACH) |

`orphanRemoval = true`: quitar un hijo de la lista lo borra de la base de datos.

| FetchType | Cuándo se carga lo relacionado | Por defecto en |
|---|---|---|
| `LAZY` | Al acceder a ello (necesita la sesión abierta) | `@OneToMany`, `@ManyToMany` |
| `EAGER` | A la vez que la entidad | `@ManyToOne`, `@OneToOne` |

`@Fetch(FetchMode.SELECT/JOIN/SUBSELECT)` es propio de Hibernate e indica **cómo** se carga (con qué SQL). FetchType indica **cuándo**. Para el examen, lo que importa es FetchType y el `join fetch`.

**`LazyInitializationException`** aparece al acceder a algo LAZY **con la sesión ya cerrada**. La solución buena es traerlo en la consulta con **`join fetch`**. Ponerlo todo en EAGER también "funciona", pero carga datos de más.

### 5.5. Herencia

Las tablas no tienen herencia, así que se mapea con `@Inheritance(strategy = ...)` en la clase padre:

- `SINGLE_TABLE`: una sola tabla + una columna discriminadora, y los campos de los hijos admiten NULL. Es la "eliminación de subtipos" del temario.
- `JOINED`: una tabla por clase, unidas por la clave primaria.
- `TABLE_PER_CLASS`: una tabla completa por clase concreta.

## 6. Ciclo de vida de una entidad (pregunta segura)

```text
            new                persist()                cerrar sesión
     ───────────► TRANSITORIO ──────────► PERSISTENTE ──────────────► SEPARADO
                  (sin id,                (la sesión la vigila:        (los cambios
                   sin fila)               dirty checking)              ya no se guardan)
                                      ▲         │ remove()                  │
                        find() / HQL  │         ▼                           │ merge()
                                      │     ELIMINADO ── commit ─► DELETE   │
                                      └─────────────────────────────────────┘
```

| Estado | Qué significa |
|---|---|
| **Transitorio** (*transient*) | Recién creado con `new`. Sin id y sin fila en la base de datos |
| **Persistente** (*persistent*) | Asociado a una sesión abierta: cualquier cambio se guarda solo al hacer commit o flush (**dirty checking**) |
| **Separado** (*detached*) | Su sesión se cerró: los cambios ya no se guardan, salvo que lo vuelvas a asociar con `merge()` |
| **Eliminado** (*removed*) | Marcado con `remove()`: se borra al hacer commit |

`evict(obj)` separa un objeto, `clear()` separa todos y `close()` cierra la sesión.
La **caché de primer nivel** hace que dos `find` del mismo id en la misma sesión devuelvan **el mismo objeto**, con un solo SELECT.

## 7. Operaciones (CRUD)

| Quiero | Hibernate 7 | Ya NO existe |
|---|---|---|
| Insertar | `s.persist(obj)` (el id se rellena solo) | `save()` |
| Leer por id | `s.find(Clase.class, id)` (devuelve `null` si no existe) | `get()` / `load()` (obsoletos) |
| Referencia sin SELECT | `s.getReference(Clase.class, id)` (para asignar una FK) | |
| Modificar | Cambiar el objeto persistente (dirty checking), o `merge(separado)` | `update()`, `saveOrUpdate()` |
| Borrar | `s.remove(s.find(Clase.class, id))` | `delete()` |

### Los 4 métodos de la SessionFactory (los que usáis en clase)

```java
sf.fromSession(s -> s.find(Juego.class, 1));                 // consulta que DEVUELVE algo
sf.inSession(s -> { ... });                                  // consulta sin devolver nada
sf.inTransaction(s -> s.persist(juego));                     // cambio: commit solo, rollback si hay excepción
sf.fromTransaction(s -> { ...; return true; });              // cambio que devuelve algo
```

Abren y cierran la sesión solos. **Si dentro de `inTransaction` lanzas una excepción, se hace rollback automático.**

## 8. Consultas

### 8.1. HQL

HQL trabaja con **clases y atributos**, no con tablas y columnas: `from Juego j where j.precio > :p`.

```java
s.createSelectionQuery("from Juego j where j.genero = :g order by j.titulo", Juego.class)
 .setParameter("g", Genero.ACCION).getResultList();                                  // lista
s.createSelectionQuery("select count(j) from Juego j", Long.class).getSingleResult();  // uno
s.createSelectionQuery("from Juego j where j.titulo = :t", Juego.class)
 .setParameter("t", "GTA V").uniqueResultOptional();                                 // cero o uno
s.createSelectionQuery("select j from Juego j join fetch j.estudio", Juego.class);    // trae la relación
s.createSelectionQuery("select e.nombre, count(j) from Estudio e left join e.juegos j group by e.nombre",
                       Object[].class);                                              // agregados -> Object[]
s.createMutationQuery("update Juego j set j.precio = :p where j.id = :id")
 .setParameter("p", 9.99).setParameter("id", 3).executeUpdate();                     // UPDATE/DELETE masivo
```

- Parámetros con nombre: `:nombre` + `setParameter`. **Nunca concatenes.**
- `m.duenio.nombre` recorre la relación (hace un JOIN implícito).
- `select new paquete.MiDTO(j.titulo, j.precio)` crea objetos DTO.
- Paginación: `setFirstResult(n)` y `setMaxResults(n)`.
- En el temario aparece `session.createQuery(hql).list()`: es la forma antigua.

### 8.2. Criteria API

La consulta se construye con objetos en vez de texto. Viene bien para **filtros opcionales**.

```java
CriteriaBuilder cb = s.getCriteriaBuilder();
CriteriaQuery<Juego> cq = cb.createQuery(Juego.class);
Root<Juego> j = cq.from(Juego.class);
cq.select(j).where(cb.equal(j.get("genero"), Genero.ROL)).orderBy(cb.asc(j.get("titulo")));
List<Juego> lista = s.createQuery(cq).getResultList();
```

## 9. Dónde va cada cosa en un proyecto Hibernate

```text
mi-proyecto/
├── pom.xml                                hibernate-core + mysql-connector-j (+ junit, mockito)
├── docker-compose.yml                     MySQL
└── src/main/
    ├── resources/
    │   ├── hibernate.cfg.xml              conexión + hbm2ddl + <mapping class=...> de CADA entidad
    │   └── import.sql                     (opcional) datos iniciales con hbm2ddl = create
    └── java/paquete/
        ├── config/HibernateUtil           SessionFactory Singleton
        ├── model/                         ENTIDADES anotadas (@Entity...) + enums
        ├── repository/                    INTERFACES (JuegoRepository...)
        │   └── hibernate/                 implementaciones: aquí van el HQL y sf.inTransaction(...)
        ├── service/                       reglas y validaciones (usa las interfaces)
        ├── ui/Consola                     leer del teclado
        └── Main                           menú: SOLO habla con el service
```

**Repository = DAO.** El temario lo llama "patrón Repository": es la capa que habla con la base de datos, ahora con Hibernate.

**Orden para construirlo:**

1. `pom.xml` y Docker.
2. Las entidades, respondiendo a las 5 preguntas.
3. `hibernate.cfg.xml` con un `<mapping>` por entidad.
4. `HibernateUtil`. Pruébalo con un `main` que haga `select count(...)`.
5. Las interfaces de los repositorios.
6. Las implementaciones con Hibernate.
7. El service.
8. El `Main`.

## 10. Tests del service con Mockito

Se prueba **solo el service** (sus reglas), sin base de datos: los repositorios son **mocks**.

```java
JuegoRepository repo = mock(JuegoRepository.class);
TiendaService service = new TiendaService(repo, ...);

when(repo.buscarPorId(99)).thenReturn(Optional.empty());           // qué devuelve el mock
when(repo.eliminar(1)).thenThrow(new HibernateException("caída"));  // simular un error
assertThrows(IllegalStateException.class, () -> service.borrar(99));
verify(repo).actualizarPrecio(3, 9.99);                            // comprueba que SE LLAMÓ
verify(repo, never()).insertar(any(), anyInt());                   // comprueba que NO se llamó
```

Cada test sigue el mismo esquema: preparar (`when`) → ejecutar → comprobar (`assert` / `verify`).

## 11. Errores típicos

| Error | Causa | Solución |
|---|---|---|
| `Unknown entity` / `Not an entity` | Falta el `<mapping class=...>` o el `@Entity` | Añádelo |
| IntelliJ: "'One To Many' attribute value type should not be 'X'" | La otra clase todavía no es `@Entity` | Anota la otra clase |
| `Associations marked as mappedBy must not define database mappings like @JoinColumn` | `@JoinColumn` junto a `mappedBy` | El `@JoinColumn` va en el `@ManyToOne` |
| `LazyInitializationException` | Acceder a algo LAZY con la sesión cerrada | `join fetch` en la consulta |
| `StackOverflowError` en `toString` | `toString` con la relación en los dos lados | Quitar la relación del `toString` |
| `Schema-validation: missing table [x]` | `@Table` con otro nombre o la tabla no existe | Nombre exacto de la tabla |
| `Schema-validation: missing column [x]` | El atributo se llama distinto que la columna | `@Column(name = "...")` |
| `wrong column type ... found [decimal] expecting [float(53)]` | `double` en Java y `DECIMAL` en la base de datos | `BigDecimal` + `@Column(precision, scale)` |
| `wrong column type ... found [varchar] expecting [enum(...)]` | Enum guardado en un VARCHAR | `@JdbcTypeCode(SqlTypes.VARCHAR)` junto a `@Enumerated` |
| `could not execute statement ... Duplicate entry` | UNIQUE repetido | Comprobar antes en el service |
| `cannot find symbol: method save/update/delete` | Ya no existen en Hibernate 7 | `persist`, `merge` o *dirty checking*, `remove` |
| Imports de `org.hibernate.annotations.Table`, `Audited`... | Autocompletado erróneo de IntelliJ | Las anotaciones de una entidad son de `jakarta.persistence` |
| `Communications link failure` | MySQL apagado | `docker compose up -d` |

## 12. Preguntas de examen

- **¿Qué es un ORM? Ventajas e inconvenientes.**
- **JPA frente a Hibernate. Session frente a EntityManager.**
- **SessionFactory frente a Session:** una por aplicación (cara de crear) frente a una por operación (barata, con la caché de primer nivel).
- **¿Cuáles son los estados de una entidad y cómo se pasa de uno a otro?**
- **¿Qué es el dirty checking?**
- **¿Qué hace `merge`?** Pasa un objeto separado a persistente y devuelve el objeto gestionado.
- **`inSession` / `inTransaction`:** abren y cierran solos; `inTransaction` además hace commit, o rollback si hay excepción.
- **¿Para qué sirve `mappedBy`?** Indica el lado inverso; el dueño es el que tiene la FK o la `@JoinTable`.
- **CascadeType** y **FetchType**, con sus valores por defecto.
- **¿Qué es la LazyInitializationException y cómo se soluciona?**
- **HQL frente a SQL.** **Criteria API:** para qué sirve.
- **`@Transient` frente a `@Formula`.** **`@Id` + `@GeneratedValue(IDENTITY)`.**
- **¿Cómo se mapea la herencia?**
- **¿Para qué sirve Mockito en el service?** `when`/`thenReturn`, `thenThrow`, `verify` y `never`.
