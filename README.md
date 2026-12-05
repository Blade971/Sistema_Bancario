# Guía de Estudio: Sistema Bancario (`Java`, `JavaFX`, `XML/FXML` y `SQL`)

Guía técnica sobre cómo interactúan las capas de interfaz, lógica de negocio y persistencia dentro de un sistema bancario de escritorio.

---

## 1. Arquitectura general del sistema

El proyecto separa responsabilidades en cuatro capas principales:

- **Capa de presentación (`FXML` + `CSS`)**: Define la estructura visual de las pantallas (inicio de sesión, panel principal, gestión de clientes y cuentas, depósitos, retiros, transferencias e historial) y su estilo.
- **Capa de controladores (`JavaFX Controllers`)**: Gestiona los eventos de la interfaz (clics en botones, selección de filas en tablas y envío de formularios), valida entradas y comunica la vista con la lógica de datos.
- **Capa de dominio / modelos (`Java` POJOs)**: Representa las entidades del sistema (`Cliente`, `Cuenta`, `Transaccion`) con sus atributos, constructores, *getters* y *setters*.
- **Capa de acceso a datos (`DAO` / `Service` + `JDBC` + `SQL`)**: Ejecuta sentencias SQL parametrizadas, administra las conexiones y mantiene la integridad de saldos y movimientos.

---

## 2. Java: Lógica, POO y conexión con la base de datos

- **Programación Orientada a Objetos (POO)**: Uso de encapsulamiento (`private` en atributos y acceso mediante métodos públicos), composición entre entidades y manejo de excepciones (`try-catch`).
- **Tipos numéricos**: Uso de `BigDecimal` en Java (equivalente a `DECIMAL` en SQL) para operaciones monetarias con precisión decimal exacta.
- **JDBC (`Connection`, `PreparedStatement`, `ResultSet`)**:
  - `Connection`: Establece y administra la sesión con el motor de base de datos.
  - `PreparedStatement`: Ejecuta consultas SQL con parámetros (`?`), evitando inyección SQL y asignando tipos de datos de forma segura.
  - `ResultSet`: Recorre fila por fila los registros devueltos por una consulta `SELECT`.
- **Control de transacciones (`setAutoCommit(false)`, `commit()`, `rollback()`)**: Agrupa múltiples operaciones SQL como una sola unidad atómica (por ejemplo, descontar saldo en una cuenta origen, sumar en destino y registrar el movimiento), revirtiendo los cambios si ocurre algún error.

---

## 3. JavaFX: Ciclo de vida, escenas y componentes

- **`Application`, `Stage` y `Scene`**:
  - `Application`: Punto de entrada de la aplicación JavaFX mediante el método `start(Stage primaryStage)`.
  - `Stage`: Ventana principal o secundaria de la aplicación.
  - `Scene`: Contenedor raíz de los nodos visuales que se muestran dentro de un `Stage`.
- **Controles de interfaz**:
  - `TextField`, `PasswordField`, `ComboBox` / `ChoiceBox`: Captura de datos y selección de opciones (tipo de movimiento, estado o cuenta).
  - `TableView` y `TableColumn`: Visualización tabular de registros enlazados mediante `ObservableList` y fábricas de valores de celda.
  - `Alert`: Cuadros de diálogo modales para informar resultados, confirmaciones o errores de validación.
- **Hilo de interfaz (`JavaFX Application Thread`)**: Hilo encargado de renderizar y actualizar los nodos gráficos; `Platform.runLater` permite ejecutar actualizaciones de interfaz desde hilos secundarios.

---

## 4. XML y FXML: Declaración de vistas e inyección

- **XML (`eXtensible Markup Language`)**: Lenguaje de marcado basado en etiquetas jerárquicas para estructurar información y configuraciones (como `pom.xml` en proyectos Maven y archivos de interfaz).
- **FXML**: Lenguaje declarativo basado en XML propio de JavaFX que define la jerarquía de contenedores (`VBox`, `HBox`, `BorderPane`, `GridPane`, `AnchorPane`) y controles visuales separados de la lógica en Java.
- **`FXMLLoader`**: Lee el archivo `.fxml`, instancia los elementos gráficos declarados y los vincula con la clase indicada en el atributo `fx:controller`.
- **`fx:id` y `@FXML`**: El atributo `fx:id` asigna un identificador único a un nodo en el `.fxml`, mientras que la anotación `@FXML` en el controlador inyecta esa instancia en una variable Java.
- **Manejadores de eventos (`onAction="#..."`)**: Asocian eventos de los controles visuales con métodos marcados con `@FXML` dentro del controlador correspondiente.

---

## 5. SQL: Modelado, integridad y consultas

-
