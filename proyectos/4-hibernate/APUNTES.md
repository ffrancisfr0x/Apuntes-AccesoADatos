# Apuntes de Hibernate (Tema 5) · la veterinaria con ORM

Es la **misma clínica veterinaria** que hiciste con JDBC, ahora con Hibernate, y con vacunas para tener una relación N-M.
Compara los dos proyectos: `model`, `service` y `Main` casi no cambian, y el acceso a datos se queda en una fracción del código.

---

## 0. Arrancar

1. Arranca MySQL **vacío** desde la carpeta del proyecto: `docker compose up -d`. Usa el puerto **3313**, la base de datos `veterinaria` y el usuario y contraseña `dam`/`dam`.
2. Abre el proyecto en IntelliJ y dale a **Maven → Reload**.
3. Ejecuta `teoria/T1_SessionFactoryYSession`. Si sale "SessionFactory creada", todo funciona.
4. Ejecuta `Main`.

Con `hbm2ddl.auto = create`, **Hibernate crea las tablas solo** a partir de las entidades y mete los datos de `import.sql`.
Cada vez que arrancas, la base de datos vuelve a los datos iniciales. Si quieres que se guarden los cambios entre ejecuciones, pon `update`.

---

## 1. Capas: igual que en JDBC

```
 Main + ui/Consola          pide e imprime (solo usa el service)
        │
 service/ClinicaService     reglas (CASI IGUAL que en JDBC)
        │
 repository/                interfaces MascotaRepository, DuenioRepository, VacunaRepository
   └ hibernate/             implementaciones: usan la SessionFactory (aquí está el HQL)
        │
 config/HibernateUtil       SessionFactory (Singleton) a partir de hibernate.cfg.xml
        │
 model/                     ENTIDADES anotadas (@Entity...)
```

**Repository = DAO.** El temario lo llama "patrón Repository", pero es la misma capa que el DAO de JDBC.

### JDBC frente a Hibernate

| | JDBC | Hibernate |
|---|---|---|
| Configuración | `db.properties` + `DatabaseConfig` (DataSource) | `hibernate.cfg.xml` + `HibernateUtil` (SessionFactory) |
| Tablas | Las creas tú con SQL | Las crea Hibernate (`create`) o las comprueba (`validate`) |
| Modelo | POJO normal | POJO **con anotaciones** (`@Entity`, `@Id`...) |
| Leer | SELECT + ResultSet + `mapRow` | `s.find(Clase, id)` o HQL: **sin `mapRow`** |
| Insertar | INSERT + `RETURN_GENERATED_KEYS` | `s.persist(obj)`: el id aparece solo |
| Modificar | UPDATE | Cambiar el objeto dentro de una transacción (*dirty checking*) |
| Borrar | DELETE | `s.remove(obj)` |
| Relaciones | `grupo_id` + JOIN a mano | `mascota.getDuenio()`, `duenio.getMascotas()` |
| Transacción | `setAutoCommit(false)`, `commit`, `rollback` | `sf.inTransaction(s -> ...)` |
| Errores | `SQLException` (checked) | `HibernateException` (unchecked) |

---

## 2. Chuleta

### Anotaciones de las entidades

| Anotación | Para qué |
|---|---|
| `@Entity` + `@Table(name = "dueno")` | La clase es una tabla |
| `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Clave primaria con AUTO_INCREMENT |
| `@Column(name = "fecha_nacimiento", nullable = false, length = 50, unique = true)` | Columna con otro nombre o con restricciones |
| `@Enumerated(EnumType.STRING)` | Guarda el enum como texto (**siempre STRING**, nunca ORDINAL) |
| `@Transient` | El atributo no se guarda |
| `@Formula("SQL")` | Campo calculado al cargar, de solo lectura |
| `@ManyToOne(fetch = LAZY)` + `@JoinColumn(name = "dueno_id")` | Lado N: el que tiene la clave foránea |
| `@OneToMany(mappedBy = "duenio", cascade = ALL, orphanRemoval = true)` | Lado 1: una lista inicializada vacía + `addX()` |
| `@ManyToMany` + `@JoinTable(name, joinColumns, inverseJoinColumns)` | N-M, en el lado dueño |
| `@ManyToMany(mappedBy = "vacunas")` | N-M, en el lado inverso |

Recuerda en el modelo:

- **Constructor vacío** siempre.
- **Getters y setters** para todos los atributos.
- **`implements Serializable`**, como pide el temario.
- **Un `toString` sin las relaciones**: si no, salta un `StackOverflowError`.

### Los 4 métodos de la SessionFactory

```java
sf.fromSession(s -> s.find(Mascota.class, 1));                 // consulta que devuelve algo
sf.inSession(s -> { ... });                                    // consulta sin devolver nada
sf.inTransaction(s -> s.persist(mascota));                     // cambio: commit/rollback solos
sf.fromTransaction(s -> { ...; return true; });                // cambio que devuelve algo
```

### Session

| Método | Qué hace |
|---|---|
| `persist(obj)` | De transitorio a persistente (INSERT) |
| `find(Clase, id)` | Busca por id; devuelve `null` si no existe |
| `getReference(Clase, id)` | Una referencia sin hacer SELECT; sirve para asignar la clave foránea |
| `merge(obj)` | De separado a persistente; **devuelve** el objeto gestionado |
| `remove(obj)` | Persistente a eliminado (DELETE). Antes hay que hacer `find` |
| `evict(obj)`, `clear()`, `close()` | Separar un objeto, separar todos, cerrar la sesión |
| `createSelectionQuery(hql, Clase.class)` | Consultas SELECT |
| `createMutationQuery(hql)` | UPDATE y DELETE masivos |

**En Hibernate 7 ya no existen `save`, `update`, `saveOrUpdate` ni `delete`.** Si en internet o la IA te los sugieren, usa `persist`, `merge` y `remove`.

### HQL (sobre clases y atributos, no sobre tablas)

```java
s.createSelectionQuery("from Mascota m where m.especie = :esp order by m.nombre", Mascota.class)
 .setParameter("esp", Especie.PERRO).getResultList();
s.createSelectionQuery("select count(m) from Mascota m", Long.class).getSingleResult();
s.createSelectionQuery("select m from Mascota m join fetch m.duenio", Mascota.class).getResultList();
s.createSelectionQuery("from Mascota m where m.id = :id", Mascota.class).setParameter("id", 3).uniqueResultOptional();
s.createMutationQuery("update Mascota m set m.peso = :p where m.id = :id").setParameter(...).executeUpdate();
```

---

## 3. Qué archivo enseña cada cosa

| Tema del temario | Dónde |
|---|---|
| ORM, JPA frente a Hibernate, Session y SessionFactory, flujo clásico frente a `inTransaction` | `teoria/T1_SessionFactoryYSession` |
| Estados (transitorio, persistente, separado, eliminado), *dirty checking*, `merge`, `evict`, caché | `teoria/T2_CicloDeVida` |
| 1-N y N-1, cascade, orphanRemoval, LAZY y EAGER, **LazyInitializationException** | `teoria/T3_RelacionesYLazy` |
| N-M con tabla intermedia, y 1-1 (comentado) | `teoria/T4_ManyToMany` |
| HQL: parámetros, agregados, GROUP BY, `select new`, paginación, UPDATE masivo | `teoria/T5_Hql` |
| Criteria API y filtros opcionales | `teoria/T6_CriteriaApi` |
| `@Formula`, `@Transient` y herencia | `teoria/T7_FormulaYTransient` |
| `hibernate.cfg.xml` y `HibernateUtil` (Singleton, variable de entorno) | `src/main/resources`, `config/` |
| Patrón Repository | `repository/` |
| Tests del servicio con Mockito | `src/test/java/apuntes/service/ClinicaServiceTest` |

---

## 4. Si en el examen te dan la base de datos ya hecha (`validate`)

Pon `hbm2ddl.auto = validate`: Hibernate **comprueba** que tus entidades coinciden con las tablas, sin tocarlas.
Si algo no coincide, no arranca y te dice qué es. Errores típicos y qué probar:

| Mensaje | Causa | Solución |
|---|---|---|
| `missing table [x]` | `@Table` con otro nombre, o falta la tabla | Pon el nombre exacto de la tabla |
| `missing column [x] in table [y]` | El atributo se llama distinto que la columna | `@Column(name = "nombre_real")` |
| `wrong column type ... found [decimal] but expecting [float(53)]` | La columna es `DECIMAL` y el atributo es `double` | Usa `BigDecimal` con `@Column(precision = 5, scale = 2)` |
| `wrong column type ... found [varchar] but expecting [enum(...)]` | Enum guardado en un VARCHAR | Añade `@JdbcTypeCode(SqlTypes.VARCHAR)` junto a `@Enumerated(EnumType.STRING)` |
| `wrong column type ... found [int] but expecting [bigint]` | `Long` en Java e `INT` en la base de datos | Usa `Integer` |
| `Unknown entity` / `not an entity` | Falta el `<mapping class=...>` | Añádelo en `hibernate.cfg.xml` |
| `Communications link failure` | MySQL apagado o puerto incorrecto | `docker compose up -d` y revisa la URL |

Si te atascas con uno, como último recurso pon `none` para que arranque y sigue con las historias de usuario.

---

## 5. Preguntas típicas de teoría

- **¿Qué es un ORM?** Una técnica que convierte entre objetos y tablas relacionales, y resuelve el desajuste objeto-relacional. Ventajas: menos código, independencia de la base de datos, caché y relaciones como objetos. Desventajas: curva de aprendizaje, menos control del SQL y problemas de rendimiento si se usa mal (N+1, LAZY).
- **JPA frente a Hibernate:** JPA es la especificación estándar; Hibernate es una implementación, con funcionalidades extra.
- **Session frente a SessionFactory:** hay una SessionFactory por aplicación, que es cara de crear, configura Hibernate y fabrica sesiones. La Session se abre y se cierra por operación, hace el CRUD y tiene la caché de primer nivel.
- **Session frente a EntityManager:** la Session es la API propia de Hibernate; el EntityManager es la API estándar de JPA, más portable.
- **Estados de una entidad:** transitorio (con `new`, sin id), persistente (vigilado por la sesión), separado (la sesión se cerró) y eliminado (tras `remove`, se borra al hacer commit).
- **Dirty checking:** Hibernate detecta los cambios de los objetos persistentes y lanza el UPDATE al hacer commit o flush, sin llamar a nada.
- **`merge`:** copia un objeto separado en uno persistente y devuelve este último.
- **`inSession` e `inTransaction`:** abren y cierran la sesión solos; `inTransaction` además hace commit, o rollback si hay excepción.
- **`mappedBy`:** indica el lado inverso de una relación; el lado dueño es el que tiene la clave foránea o la `@JoinTable`.
- **CascadeType:** propaga operaciones del padre a los hijos (PERSIST, MERGE, REMOVE o ALL).
- **LAZY frente a EAGER:** LAZY carga al acceder (es lo de por defecto en `@OneToMany` y `@ManyToMany`); EAGER carga a la vez (por defecto en `@ManyToOne` y `@OneToOne`).
- **LazyInitializationException:** aparece al acceder a algo LAZY con la sesión cerrada. Se soluciona con `join fetch`.
- **HQL frente a SQL:** HQL trabaja con clases y atributos; SQL, con tablas y columnas. Los parámetros van con `:nombre`.
- **Criteria API:** consultas construidas con objetos; útil para filtros dinámicos.
- **`@Transient` frente a `@Formula`:** con `@Transient` el atributo no se persiste; `@Formula` es un valor calculado por SQL al cargar.
- **Herencia:** se elige con `@Inheritance`: SINGLE_TABLE (eliminación de subtipos, con discriminador), JOINED o TABLE_PER_CLASS.
- **¿Por qué Mockito en el service?** Para probar las reglas sin base de datos: los repositorios son falsos (`when`/`thenReturn`) y se comprueba qué se llamó (`verify`).
