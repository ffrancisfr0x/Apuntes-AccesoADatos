# Apuntes de Acceso a Datos (2º DAM): del tema 1 a Hibernate

Este paquete reúne **todo lo que entra en el examen del viernes 11 de diciembre**, ordenado de lo básico a Hibernate.

## Qué hay dentro

```
Apuntes-AccesoADatos/
├── guia-interactiva.html     ← EMPIEZA AQUÍ. Ábrelo con doble clic (funciona sin internet)
├── CHULETA-EXAMEN.md         ← recetas "dónde va cada cosa" para el práctico + plan de 2 h
├── teoria/
│   ├── T1-arquitectura.md    capas, SOLID, patrones (DAO, Singleton, Factory), inyección
│   ├── T1.5-git-e-ia.md      Git (commit, ramas, merge, .gitignore) y uso responsable de IA
│   ├── T2-java-moderno.md    records, lambdas, streams, Optional, colecciones, excepciones, fechas
│   ├── T3-ficheros.md        NIO, flujos, CSV, JSON/XML con Jackson, serialización, todo o nada
│   ├── T4-jdbc.md            Connection, PreparedStatement, ResultSet, transacciones, DAO, pool
│   ├── T5-hibernate.md       entidades, relaciones, ciclo de vida, HQL, lazy, cascade, repository
│   └── TEST-preguntas.md     76 preguntas tipo test con solución explicada
└── proyectos/                ← proyectos Maven para abrir en IntelliJ (File → Open → carpeta)
    ├── 1-java-moderno/       inventario con records + streams (sin dependencias, ejecuta ya)
    ├── 2-ficheros/           agenda: CSV, Commons CSV, JSON, XML y binario, elegibles en config.properties
    ├── 3-jdbc/               agenda con MySQL (docker compose up -d → puerto 3310)
    └── 4-hibernate/          veterinaria con Hibernate 7 (docker compose up -d → puerto 3313)
```

Todos los proyectos siguen la misma estructura de **3 capas**: `model`, `dao`/`repository`, `service` y `Main`. El Main **nunca** toca los datos directamente. Cada proyecto trae un paquete `teoria/` con ejemplos sueltos que se ejecutan uno a uno (cada clase tiene su `main`) y un `APUNTES.md` propio.

## Qué tiene la guía interactiva

| Pestaña | Para qué sirve |
|---|---|
| **Inicio** | Mapa del temario y plan de estudio |
| **Las 3 capas** | Haz clic en cada capa y sigue paso a paso una petición del Main hasta la BD y de vuelta |
| **Dónde va cada cosa** | Explorador de los 4 proyectos: haz clic en un archivo y verás qué papel tiene y su código |
| **Mapeo Hibernate** | De una tabla SQL a la entidad con anotaciones: pregunta a pregunta |
| **Ciclo de vida** | Simulador de `persist`, `commit`, `close`, `merge` y `remove` con el SQL que lanzaría Hibernate |
| **1 operación, 3 tecnologías** | La misma HU resuelta con ficheros, JDBC e Hibernate, en paralelo |
| **Laboratorio de streams** | Elige operaciones y verás el código y el resultado sobre datos reales |
| **Inyección SQL** | Escribe en un "login" y verás por qué `Statement` es peligroso |
| **Temario** | T1–T5 completos para leer, con buscador |
| **Errores típicos** | Busca un mensaje de error y verás su causa y su solución |
| **Test** | Por tema o examen aleatorio de 20 preguntas, con nota y explicaciones (guarda tu progreso) |

## Plan de estudio hasta el viernes

| Día | Teoría | Práctica |
|---|---|---|
| **Dom 6** | T1 + T1.5 + T2 (guía → Temario) y test de esos temas | Proyecto 1: ejecuta `Main` y las clases de `teoria/` |
| **Lun 7** | T3 Ficheros + test T3 | Proyecto 2: cambia `config.properties` entre csv/json/xml/bin y prueba la importación |
| **Mar 8** | T4 JDBC + test T4 | Proyecto 3: `docker compose up -d`, ejecuta y lee `ContactoDAOJdbc` con la chuleta al lado |
| **Mié 9** | T5 Hibernate (1ª mitad: entidades, relaciones y ciclo de vida) + simuladores de la guía | Proyecto 4: lee las entidades y responde a las "5 preguntas" de cada atributo |
| **Jue 10** | T5 (2ª mitad: HQL, lazy y cascade) + **examen aleatorio** de la guía 2 o 3 veces | Haz de cero una HU pequeña con Hibernate usando solo la CHULETA |
| **Vie 11** | Repaso de fallos del test (la guía los guarda) | **Examen** |

## Requisitos para ejecutar los proyectos

- JDK 21 o superior (tú tienes el 27) y Maven, el que trae IntelliJ.
- Docker Desktop para los proyectos 3 y 4: `docker compose up -d` dentro de la carpeta del proyecto.
- Credenciales: `dam`/`dam` por defecto. En JDBC se cambian copiando `db.properties.example` a `db.properties`. En Hibernate, con la variable de entorno `DB_PASSWORD`.

> Nota: el proyecto 1 se ha ejecutado entero. El código JDBC se probó con una base de datos embebida en lugar de MySQL. El de Hibernate compila, pero no se ha podido ejecutar contra MySQL al prepararlo. Si al arrancar alguno ves un error, busca el mensaje en la pestaña **Errores típicos** de la guía.
