# Tracker de Candidaturas Laborales - v3.0

Aplicación de escritorio para gestionar y seguir candidaturas de empleo: ofertas, empresas, entrevistas,
contactos y notas. La v3.0 sustituye el acceso JDBC por **Hibernate (JPA)** con entidades anotadas y consultas
**HQL**, añade la gestión de **contactos** y **notas**, un **panel de estadísticas** y refina la interfaz
**JavaFX** siguiendo el manual de estilo y criterios de accesibilidad.

## Tecnologías utilizadas

* Java 24
* Maven
* MySQL 8 + Hibernate ORM 6.6 (JPA, `persistence.xml`, HQL)
* JavaFX 21 + FXML (Scene Builder)
* JUnit 5, Mockito y H2 en memoria para las pruebas
* Git y GitHub
* Figma (prototipo y Manual de estilo)

## Estructura del proyecto

```
src/main/java/com/tracker
├── MainApp.java / Launcher.java   Arranque de la aplicación JavaFX
├── controller/                    Controladores de las pantallas FXML
├── service/                       Lógica de negocio, validaciones, transacciones y estadísticas
├── dao/                           Consultas HQL con EntityManager (filtros, join fetch, agrupaciones)
├── db/                            Configuración de JPA y gestor de EntityManager/transacciones
├── model/                         Entidades JPA: Empresa, Oferta, Entrevista, Contacto, Nota
└── util/                          Navegación entre pantallas, alertas y formatos
src/main/resources
├── META-INF/persistence.xml       Unidad de persistencia "tracker" (Hibernate + MySQL)
├── schema.sql                     Script equivalente al esquema que genera Hibernate
├── config.properties              Configuración de conexión por defecto
└── com/tracker/view/              Pantallas .fxml y hoja de estilos styles.css
```

## Base de datos y Hibernate

Las tablas se generan a partir de las entidades JPA (`hibernate.hbm2ddl.auto=update`). El script
`src/main/resources/schema.sql` contiene el esquema equivalente:

* `empresa (id, nombre, sector, web, fechaRegistro)`
* `contacto (id, id_empresa FK, nombre, cargo, email, telefono, linkedin)`
* `oferta (id, id_empresa FK, titulo, descripcion, estado, fechaPostulacion, enlace, salario)`
* `entrevista (id, id_oferta FK, fecha, tipo, notas, resultado)`
* `nota (id, id_oferta FK, texto, fecha)`

Relaciones mapeadas con anotaciones:

| Relación | Anotaciones |
|:--|:--|
| Empresa → Oferta | `@OneToMany(mappedBy = "empresa", cascade = ALL, orphanRemoval = true)` / `@ManyToOne` |
| Empresa → Contacto | `@OneToMany(mappedBy = "empresa", cascade = ALL, orphanRemoval = true)` / `@ManyToOne` |
| Oferta → Entrevista | `@OneToMany(mappedBy = "oferta", cascade = ALL, orphanRemoval = true)` / `@ManyToOne` |
| Oferta → Nota | `@OneToMany(mappedBy = "oferta", cascade = ALL, orphanRemoval = true)` / `@ManyToOne` |

El estado de la oferta se guarda en minúsculas con un `AttributeConverter` y los recuentos de ofertas,
contactos, entrevistas y notas se calculan con `@Formula`.

Consultas HQL destacadas:

* Listado de ofertas con `join fetch o.empresa` y filtros combinables construidos de forma dinámica
  (título, empresa, estado, rango de salario y rango de fechas).
* Nº de ofertas por empresa: `select e.nombre, count(o) from Empresa e left join e.ofertas o group by e.id, e.nombre`.
* Porcentaje de éxito por estado: `select o.estado, count(o) from Oferta o group by o.estado` sobre el total.
* Ofertas por mes de postulación: `group by year(o.fechaPostulacion), month(o.fechaPostulacion)`.

Todas las operaciones de escritura se ejecutan en una transacción (`GestorJpa.enTransaccion`): borrar una
empresa elimina en cascada sus ofertas, entrevistas, notas y contactos; la primera entrevista cambia el estado
de la oferta a `entrevista`; la importación del CSV crea las empresas que falten y convierte la columna de notas
en entidades `Nota`.

## Configuración

1. Tener un servidor MySQL 8 en marcha. La base de datos `tracker_candidaturas` y las tablas se crean o
   actualizan solas al arrancar (`db.ddl=update`); también se puede ejecutar `schema.sql` a mano.
2. Copiar `config.properties.example` como `config.properties` en la raíz del proyecto y poner el usuario y la
   contraseña de MySQL. Este archivo no se sube a Git.
3. También se pueden usar variables de entorno, que tienen prioridad: `TRACKER_DB_URL`, `TRACKER_DB_USER` y
   `TRACKER_DB_PASSWORD`.

## Compilar y ejecutar

```bash
mvn clean javafx:run     # arranca la aplicación
mvn test                 # ejecuta las pruebas (no necesita MySQL, Hibernate usa H2 en memoria)
```

Desde IntelliJ también se puede ejecutar la clase `com.tracker.Launcher`.

Al abrir la aplicación por primera vez la tabla está vacía: pulsa **Importar CSV** y elige
[candidaturas.csv](./candidaturas.csv) para cargar los datos de prueba. Si se importa otra vez, las ofertas que ya
existen se omiten.

## Pantallas

| Pantalla | Archivo | Funcionalidad |
|:--|:--|:--|
| Ventana principal | `main.fxml` | Cabecera con secciones (Ofertas, Empresas, Contactos, Estadísticas) y barra de estado |
| Listado de candidaturas | `ofertas.fxml` | TableView ordenable, filtros, cambio de estado en la tabla, importar CSV |
| Formulario de candidatura | `oferta-form.fxml` | Alta y edición con validación |
| Detalle de candidatura | `oferta-detalle.fxml` | Datos completos, empresa asociada y pestañas de entrevistas y notas |
| Formulario de entrevista | `entrevista-form.fxml` | Fecha, tipo, resultado y notas con validación |
| Gestión de empresas | `empresas.fxml` | Tabla de empresas, búsqueda y ofertas de la empresa seleccionada |
| Formulario de empresa | `empresa-form.fxml` | Alta y edición con validación (nombre único, web) |
| Gestión de contactos | `contactos.fxml` | Tabla ordenable con búsqueda y filtro por empresa en vivo (`FilteredList`) |
| Formulario de contacto | `contacto-form.fxml` | Alta y edición con validación de email, teléfono y LinkedIn |
| Estadísticas | `estadisticas.fxml` | Indicadores, `BarChart` por estado, por empresa y por mes y tabla con porcentajes |

### Accesibilidad y manual de estilo

* Paleta del manual de estilo en variables CSS (`styles.css`): primario `#1E3A5F`, acción `#1F6FBF`
  (contraste AA con texto blanco) y un color por estado (pendiente, entrevista, rechazado, aceptado) que se
  repite en etiquetas y gráficos.
* Foco visible en todos los controles, etiquetas asociadas a sus campos (`labelFor`) con mnemónicos y
  `accessibleText` en tablas, filtros y botones para lectores de pantalla.
* Los controladores usan `ObservableList`, `FilteredList`/`SortedList` y *bindings*: los botones se
  habilitan según la selección y los contadores y títulos de las pestañas se actualizan solos.

Atajos: **Ctrl+1…4** cambia de sección, **Ctrl+N** crea un elemento en la sección actual, doble clic o
**Intro** abre el detalle o el formulario de edición, **Supr** elimina el elemento seleccionado,
**Ctrl+Intro** guarda una nota y **F5** actualiza las estadísticas.

## Versiones

* **v1.0** — CLI por argumentos con archivos de texto. El código está disponible en el tag `v1.0`.
* **v2.0** — JDBC + JavaFX. El código está disponible en el tag `v2.0`.
* **v3.0** — Hibernate + JavaFX avanzado (esta versión).

## Tabla de contribuciones

### v1.0

| Miembro      | Tareas realizadas |
|:-------------|:--|
| **Fernando** | Estructura CLI, comando `importar`, comando `añadir`, archivo `.gitignore`. |
| **Pedro**    | Dataset inicial, comandos `listar`, `ver`, `borrar` y manual de uso. |

### v2.0

| Miembro      | Tareas realizadas |
|:-------------|:--|
| **Fernando** | `pom.xml` y modelo de datos, `schema.sql`, conexión JDBC configurable y DAOs, servicios con transacciones e importación del CSV, pantalla de listado de candidaturas con filtros y formulario de oferta, README. |
| **Pedro**    | Ventana principal, navegación y hoja de estilos, gestión de empresas, detalle de candidatura con panel de entrevistas y formulario de entrevista, pruebas con JUnit 5/Mockito/H2, validación visual y accesibilidad. |

### v3.0

| Miembro      | Tareas realizadas |
|:-------------|:--|
| **Fernando** | Configuración de Hibernate (`persistence.xml`, `GestorJpa`), entidades JPA y relaciones, migración de los DAOs a HQL, formulario de contactos, pestañas de entrevistas y notas en el detalle de la oferta, manual de estilo, accesibilidad de formularios y tablas y atajos de teclado. |
| **Pedro**    | Servicios de contactos, notas y estadísticas con HQL y sus pruebas, navegación por secciones, listado de contactos con filtros, panel de estadísticas con gráficos, validación de contactos, README. |

## Diseño de interfaces

* **Prototipo de Figma:** [Ver prototipo interactivo en Figma](https://www.figma.com/design/HCP0Uwl6S73VirP3sN0QpV/Tracker-Candidaturas---Prototipo-v1.0?node-id=0-1&t=A6PFzy6epfyatHd2-1)
* **Archivo de datos de prueba:** [candidaturas.csv](./candidaturas.csv)
