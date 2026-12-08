# T1 · Arquitectura de software

## 1. Conceptos básicos

| Concepto | Idea clave |
|---|---|
| **Arquitectura** | La estructura fundamental del sistema: componentes, relaciones y principios. Decisiones **estratégicas, globales y difíciles de cambiar**. Responde al **qué** |
| **Diseño** | Decisiones **locales y tácticas**, más fáciles de cambiar. Responde al **cómo** |
| **Atributos de calidad** | Mantenibilidad, escalabilidad, rendimiento (latencia y *throughput*), seguridad, disponibilidad, usabilidad, testabilidad, portabilidad. **Son *trade-offs***: no se pueden maximizar todos a la vez |

## 2. SOLID (Robert C. Martin, "Uncle Bob")

| Letra | Principio | En una frase | Ejemplo del tema |
|---|---|---|---|
| **S** | Responsabilidad única (SRP) | Una clase tiene **una sola razón para cambiar** | El camarero toma nota: no cocina, ni cobra, ni limpia |
| **O** | Abierto/Cerrado (OCP) | **Abierta a extensión, cerrada a modificación** | Instalas una app nueva en el móvil sin tocar el sistema operativo |
| **L** | Sustitución de Liskov (LSP) | Si B hereda de A, todo lo que funciona con A **funciona con B** | Un `Pingüino extends Ave` con `volar()` rompe el principio |
| **I** | Segregación de interfaces (ISP) | Mejor **varias interfaces pequeñas** que una grande | El mando de la tele: casi todo el mundo usa solo volumen, canal y encendido |
| **D** | Inversión de dependencias (DIP) | Alto y bajo nivel dependen de **abstracciones (interfaces)** | El móvil se carga por USB sin saber de dónde viene la corriente |

**En tus proyectos:** el **DIP** es tu `DAO<T>`: el controlador depende de la interfaz, no de `LibroJdbcDAO`. El **SRP** es separar el controlador (interfaz), el DAO (datos) y el servicio (reglas).

## 3. Otros principios

- **Separación de responsabilidades (SoC)**: la lógica de negocio no se mezcla con el acceso a datos ni con la interfaz.
- **Bajo acoplamiento**: los módulos dependen poco unos de otros y se pueden cambiar por separado.
- **Alta cohesión**: lo que hay dentro de un módulo está muy relacionado entre sí; el módulo tiene un propósito claro.
- **DRY** (*Don't Repeat Yourself*): cada conocimiento tiene una única representación. Por ejemplo, un solo `mapper` y no el mismo código copiado en cada `find`.

## 4. Arquitectura en capas

- **Capa (*layer*)**: separación **lógica**, dentro del mismo proceso.
- **Nivel (*tier*)**: separación **física**, en máquinas distintas. Tres capas pueden ir en 1, 2 o 3 niveles.

**Tres capas:** **Presentación** (interacción con el usuario) → **Negocio** (reglas de dominio) → **Datos** (persistencia y sistemas externos). La información fluye de arriba abajo y cada capa solo habla con la de debajo.

**N capas** añade capas como: servicios (expone una API REST o SOAP), aplicación (orquesta), integración (sistemas externos) e infraestructura (logging, caché, seguridad).

**Ventajas:** responsabilidades separadas, equipos que trabajan en paralelo, reutilización y poder probar cada capa por separado.

**Paquetes típicos:** `model` (entidades), `dao` o `repository`, `service` y `controller` o `ui`.

## 5. Patrones de diseño

Un patrón es una **solución reutilizable a un problema recurrente**. No es código para copiar, sino una plantilla conceptual. Los formalizó la *Gang of Four* (Gamma, Helm, Johnson y Vlissides) en 1994.

| Grupo | Qué resuelve | Ejemplos |
|---|---|---|
| **Creacionales** | Cómo se crean los objetos | Factory, Singleton, Builder |
| **Estructurales** | Cómo se componen clases y objetos | Adapter, Facade, Proxy |
| **De comportamiento** | Cómo interactúan los objetos | Observer, Strategy, Template |

**Singleton**: garantiza **una única instancia** y un punto de acceso global. Es tu `HibernateUtil`. Ojo, el tema le pone pegas: dificulta los tests, viola el DIP y, si no se hace con cuidado, no es seguro entre hilos.

```java
public class HibernateUtil {
    private static final SessionFactory sessionFactory;      // la única instancia
    static {
        sessionFactory = new Configuration().configure().buildSessionFactory();
    }
    private HibernateUtil() { }                               // nadie más puede crearla
    public static SessionFactory getSessionFactory() { return sessionFactory; }
}
```

**Factory**: un método decide **qué clase concreta** se instancia, y quien lo usa solo conoce la interfaz.

```java
public class DaoFactory {
    public static DAO<Libro> crearLibroDAO(String tipo) {
        return switch (tipo) {
            case "jdbc"      -> new LibroJdbcDAO();
            case "hibernate" -> new LibroHibernateDAO();
            default          -> throw new IllegalArgumentException("Tipo desconocido: " + tipo);
        };
    }
}
```

**Builder**: construye objetos complejos **paso a paso**, con una API fluida. Resuelve el problema del ***telescoping constructor*** (muchos constructores con muchos parámetros). Solo configuras lo que te interesa, y `build()` valida antes de crear el objeto. Ejemplos de la JDK: `StringBuilder`, `Stream.builder()`, `HttpClient.Builder`. Con Lombok: `@Builder`.

```java
Pelicula p = Pelicula.builder().titulo("Origen").anio(2010).build();   // con @Builder de Lombok
```

## 6. Inversión de control e inyección de dependencias

- **IoC**: el **framework controla el flujo** y llama a tu código. El contenedor crea los objetos y gestiona su ciclo de vida. Por ejemplo, JavaFX llama a tu `initialize`.
- **Inyección de dependencias (DI)**: el objeto **recibe** sus dependencias desde fuera, en vez de crearlas él.
  - **Por constructor**: la más recomendada. Las dependencias son obligatorias, explícitas e inmutables.
  - **Por setter**: para dependencias opcionales o que cambian en ejecución.
- **Service Locator**: el objeto **pide** activamente las dependencias a un registro central. DI es más explícita y facilita los tests.
- **Spring**: el framework de DI más usado en Java. Su `ApplicationContext` gestiona los *beans* con anotaciones.

```java
public class ProductoService {
    private final ProductoRepository repo;              // depende de la INTERFAZ (DIP)
    public ProductoService(ProductoRepository repo) {    // inyección por constructor
        this.repo = repo;
    }
}
// En producción:  new ProductoService(new ProductoHibernateRepository());
// En un test:     new ProductoService(mockDelRepositorio);
```

## 7. Arquitecturas modernas

| Arquitectura | Idea | Cuándo |
|---|---|---|
| **Monolito** | Todo en una sola unidad desplegable. Sencillo, pero el acoplamiento crece hasta el ***big ball of mud***. Tendencia actual: **monolito modular** | Lo habitual al empezar |
| **Capas** | Presentación, negocio y datos | Proyecto pequeño, equipo reducido |
| **Hexagonal** | El núcleo de negocio, aislado. **Puertos** (interfaces) y **adaptadores** (implementaciones técnicas: JPA, REST) | Lógica de negocio compleja |
| **Clean Architecture** | Capas concéntricas: entidades → casos de uso → controladores → frameworks. **Las dependencias apuntan hacia dentro**: lo interno no conoce lo externo | Lógica de negocio compleja |
| **Microservicios** | Servicios pequeños, autónomos, desplegables por separado, **cada uno con su propia BD**. Escalado selectivo | Sistema grande con varios equipos |

Contrapartidas de los microservicios: complejidad de red, consistencia de datos entre BD separadas, pruebas distribuidas y necesidad de un DevOps maduro (CI/CD, monitorización). En una *startup*: empezar con capas y evolucionar si hace falta.

## 8. Deuda técnica

Es la metáfora de **Ward Cunningham**: un atajo hoy genera "intereses" (coste) mañana. No es mala si es **consciente y temporal**.

| Tipo | Ejemplos |
|---|---|
| **Técnica** | Código sin refactorizar y parcheado, arquitectura inadecuada, librerías obsoletas, copiar y pegar sin entender |
| **Cognitiva** | Nombres poco descriptivos, métodos largos, anidamiento profundo, efectos secundarios inesperados |
| **De documentación** | Documentación desactualizada, decisiones sin documentar, o documentación excesiva que nadie lee |
| **De testing** | Poca cobertura, tests frágiles o lentos, sin pruebas de integración |
| **De infraestructura** | Servidores configurados a mano, *build* y despliegue manuales, entornos distintos a producción, sin CI/CD |

**Gestión:** visibilizarla (registrarla con su impacto), priorizarla, **dedicarle un 20 % del sprint**, prevenirla (revisiones, estándares, automatización) y comunicarla. La idea es **gestionarla, no pretender evitarla**.
