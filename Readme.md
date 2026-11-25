# Tracker de Candidaturas Laborales - v2.0

Aplicación de escritorio para gestionar y seguir candidaturas de empleo: ofertas, empresas y entrevistas.
La v2.0 sustituye los archivos de texto por una base de datos **MySQL** accedida con **JDBC** y la CLI por una
interfaz gráfica **JavaFX** maquetada con **Scene Builder**.

## Tecnologías utilizadas

* Java 24
* Maven
* MySQL 8 + JDBC (`mysql-connector-j`)
* JavaFX 21 + FXML (Scene Builder)
* JUnit 5, Mockito y H2 en memoria para las pruebas
* Git y GitHub
* Figma (prototipo y Manual de estilo)

## Estructura del proyecto

```
src/main/java/com/tracker
├── MainApp.java / Launcher.java   Arranque de la aplicación JavaFX
├── controller/                    Controladores de las pantallas FXML
├── service/                       Lógica de negocio, validaciones y transacciones
├── dao/                           Acceso JDBC a las tablas (PreparedStatement, JOIN, filtros)
├── db/                            Conexión configurable e inicialización del esquema
├── model/                         Empresa, Oferta, Entrevista, EstadoOferta, FiltroOferta
└── util/                          Navegación entre pantallas, alertas y formatos
src/main/resources
├── schema.sql                     Script de creación del esquema
├── config.properties              Configuración de conexión por defecto
└── com/tracker/view/              Pantallas .fxml y hoja de estilos styles.css
```

## Base de datos

Tablas y relaciones (`src/main/resources/schema.sql`):

* `empresa (id, nombre, sector, web, fechaRegistro)`
* `oferta (id, id_empresa FK, titulo, descripcion, estado, fechaPostulacion, enlace, salario, notas)`
* `entrevista (id, id_oferta FK, fecha, tipo, notas, resultado)`

Operaciones destacadas:

* Consultas con `JOIN` entre `oferta` y `empresa` y recuento de entrevistas por oferta.
* Filtros combinables: título, empresa, estado, rango de salario y rango de fechas.
* Transacciones (commit/rollback) en las operaciones que afectan a varias tablas: borrar una empresa con sus
  ofertas y entrevistas, borrar una oferta con sus entrevistas, importar el CSV y registrar la primera entrevista
  (que cambia el estado de la oferta a `entrevista`).

## Configuración

1. Tener un servidor MySQL 8 en marcha. La base de datos `tracker_candidaturas` y las tablas se crean solas al
   arrancar (`db.initSchema=true`); también se puede ejecutar `schema.sql` a mano.
2. Copiar `config.properties.example` como `config.properties` en la raíz del proyecto y poner el usuario y la
   contraseña de MySQL. Este archivo no se sube a Git.
3. También se pueden usar variables de entorno, que tienen prioridad: `TRACKER_DB_URL`, `TRACKER_DB_USER` y
   `TRACKER_DB_PASSWORD`.

## Compilar y ejecutar

```bash
mvn clean javafx:run     # arranca la aplicación
mvn test                 # ejecuta las pruebas (no necesita MySQL, usan H2 en memoria)
```

Desde IntelliJ también se puede ejecutar la clase `com.tracker.Launcher`.

Al abrir la aplicación por primera vez la tabla está vacía: pulsa **Importar CSV** y elige
[candidaturas.csv](./candidaturas.csv) para cargar los datos de prueba. Si se importa otra vez, las ofertas que ya
existen se omiten.

## Pantallas

| Pantalla | Archivo | Funcionalidad |
|:--|:--|:--|
| Ventana principal | `main.fxml` | Cabecera con navegación entre Ofertas y Empresas |
| Listado de candidaturas | `ofertas.fxml` | TableView ordenable, filtros, cambio de estado en la tabla, importar CSV |
| Formulario de candidatura | `oferta-form.fxml` | Alta y edición con validación |
| Detalle de candidatura | `oferta-detalle.fxml` | Datos completos, empresa asociada y panel expandible de entrevistas |
| Formulario de entrevista | `entrevista-form.fxml` | Fecha, tipo, resultado y notas con validación |
| Gestión de empresas | `empresas.fxml` | Tabla de empresas, búsqueda y ofertas de la empresa seleccionada |
| Formulario de empresa | `empresa-form.fxml` | Alta y edición con validación (nombre único, web) |

Atajos: doble clic o **Intro** abre el detalle o el formulario de edición, **Supr** elimina el elemento
seleccionado y **Alt+O** / **Alt+E** cambian de sección.

## Versiones

* **v1.0** — CLI por argumentos con archivos de texto. El código está disponible en el tag `v1.0`.
* **v2.0** — JDBC + JavaFX (esta versión).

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

## Diseño de interfaces

* **Prototipo de Figma:** [Ver prototipo interactivo en Figma](https://www.figma.com/design/HCP0Uwl6S73VirP3sN0QpV/Tracker-Candidaturas---Prototipo-v1.0?node-id=0-1&t=A6PFzy6epfyatHd2-1)
* **Archivo de datos de prueba:** [candidaturas.csv](./candidaturas.csv)
