# Tareas v2.0 — JDBC + JavaFX

Reparto de la v2.0 entre los dos miembros. Los commits se **alternan**: cada uno hace su commit,
lo sube (`git push`) y el otro hace `git pull` antes de empezar el siguiente.

| # | Quién | Commit | Depende de | Hecho |
|:-:|:--|:--|:-:|:-:|
| 1 | Fernando | `chore`: pom v2 (Java 24, JavaFX, MySQL, JUnit/Mockito/H2), limpieza del repo y modelo de datos | — | ✅ |
| 2 | Pedro | `feat(ui)`: ventana principal, navegación y hoja de estilos | 1 | ✅ |
| 3 | Fernando | `feat(bd)`: `schema.sql`, `config.properties`, conexión JDBC y DAOs con JOIN y filtros | 1 | ✅ |
| 4 | Fernando | `feat`: servicios con transacciones e importación del CSV | 3 | ✅ |
| 5 | Pedro | `feat(ui)`: pantalla de gestión de empresas + formulario | 2, 4 | ✅ |
| 6 | Fernando | `feat(ui)`: listado de ofertas con filtros, cambio de estado y formulario de oferta | 4, 5 | ✅ |
| 7 | Pedro | `feat(ui)`: detalle de oferta + panel de entrevistas + formulario de entrevista | 6 | ✅ |
| 8 | Pedro | `test`: pruebas JUnit 5 + Mockito + H2 de servicios | 7 | ✅ |
| 9 | Pedro | `feat(ui)`: validación visual de formularios, colores de estado y atajos de teclado | 7 | ✅ |
| 10 | Fernando | `docs`: README v2 y tag `v2.0` | 9 | ✅ |

Los servicios (4) se adelantaron a la pantalla de empresas para que las pantallas usaran ya
`EmpresaService` en lugar de llamar directamente a los DAOs.

---

## Tareas de Pedro (detalle)

### 2 · Ventana principal, navegación y estilos
- `src/main/java/com/tracker/MainApp.java`: clase `Application` que carga `view/main.fxml` con `FXMLLoader`.
- `src/main/resources/com/tracker/view/main.fxml` (Scene Builder): `BorderPane` con cabecera
  (título de la app + botones **Ofertas** y **Empresas**) y un `StackPane` central con `fx:id="contenido"`.
- `controller/MainController.java`: al pulsar cada botón carga el FXML de esa pantalla en `contenido`.
- `util/Navegador.java`: métodos `mostrar(String fxml)` (cambia la vista central) y
  `abrirDialogo(String fxml, String titulo)` (ventana modal) para reutilizarlos en todas las pantallas.
- `styles.css` con la paleta del Manual de estilo de Figma (colores de estado: pendiente, entrevista,
  rechazado, aceptado).

### 4 · Gestión de empresas (HU-10)
- `empresas.fxml`: `TableView` (nombre, sector, web, fecha de registro, nº de ofertas), campo de búsqueda
  y botones **Nueva**, **Editar**, **Eliminar**. Debajo, una segunda tabla con las ofertas de la empresa
  seleccionada.
- `empresa-form.fxml` (diálogo): nombre (obligatorio, no repetido), sector, web (debe empezar por
  `http://` o `https://`), fecha de registro. Mostrar los errores en un `Label` rojo.
- Controladores `EmpresasController` y `EmpresaFormController` que usen `EmpresaService` (commit 5)
  o, mientras tanto, `EmpresaDAO`.
- Al eliminar, pedir confirmación con `Alert` avisando de que también se borran sus ofertas.

### 6 · Detalle de oferta y entrevistas (HU-11)
- `oferta-detalle.fxml`: todos los datos de la oferta, bloque con la empresa asociada y un
  `TitledPane` (panel expandible) con la tabla de entrevistas (fecha, tipo, resultado, notas).
- Botones **Añadir / Editar / Eliminar entrevista** y **Volver** al listado.
- `entrevista-form.fxml` (diálogo): fecha (`DatePicker`, obligatoria), tipo (`ComboBox`:
  telefónica, técnica, presencial, online), resultado (pendiente, positivo, negativo), notas.
- Al guardar se llama a `EntrevistaService`; si la oferta estaba en `pendiente` pasa a `entrevista`
  (lo hace el servicio en una transacción).

### 8 · Pruebas
- Tests con JUnit 5 en `src/test/java/com/tracker`.
- Base de datos H2 en memoria (`jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1`) inicializada con
  `InicializadorEsquema`.
- Probar: filtros combinados (empresa + estado + salario, fecha + empresa), importación del CSV,
  borrado de empresa en cascada (transacción) y cambio de estado.
- Al menos un test con Mockito (por ejemplo, simular el DAO en un servicio).
