# Guía de Estudio: Sistema Bancario (`Java`, `JavaFX`, `XML/FXML` y `SQL`)

Guía de repaso técnico sobre cómo interactúan las capas de interfaz, lógica de negocio y persistencia en un sistema bancario de escritorio, pensada para estudiar y defender el diseño del proyecto.

---

## 1. Arquitectura general del sistema

Un sistema bancario bien estructurado separa responsabilidades en capas para facilitar el mantenimiento y las pruebas:

- **Capa de presentación (`FXML` + `CSS`)**: Define la estructura visual de las pantallas (login, dashboard, alta de clientes/cuentas, depósitos, retiros, transferencias, historial) y su estilo.
- **Capa de controladores (`JavaFX Controllers`)**: Escucha eventos de la interfaz (clics en botones, selección de filas en tablas, envío de formularios), valida entradas básicas y coordina las acciones con los servicios o DAOs.
- **Capa de dominio / modelos (`Java` POJOs / entidades)**: Representa los objetos del negocio (`Cliente`, `Cuenta`, `Transaccion`, etc.) con sus atributos, constructores, *getters* y *setters*.
- **Capa de acceso a datos y lógica (`DAO` / `Service` + `JDBC` + `SQL`)**: Ejecuta sentencias SQL parametrizadas, maneja conexiones y asegura la integridad de saldos y movimientos.

> **Tip de estudio:** Evita poner consultas SQL directas dentro de los controladores de JavaFX; aislarlas en clases DAO hace el código más limpio y fácil de explicar.

---

## 2. Java: Lógica, POO y conexión con la base de datos

### Conceptos clave a repasar
- **Programación Orientada a Objetos (POO)**: Encapsulamiento (`private` en atributos y acceso mediante métodos públicos), herencia/composición según el modelo y manejo claro de excepciones (`try-catch`).
- **Colecciones y tipos numéricos**: Uso de `BigDecimal` en Java (en correspondencia con `DECIMAL` en SQL) para operaciones monetarias sin errores de precisión flotante.
- **JDBC (`Connection`, `PreparedStatement`, `ResultSet`)**:
  - `Connection`: Gestiona la conexión hacia la base de datos.
  - `PreparedStatement`: Permite ejecutar consultas con parámetros (`?`), previniendo inyección SQL y facilitando el paso de valores.
  - `ResultSet`: Recorre las filas devueltas por una consulta `SELECT`.
- **Transacciones (`setAutoCommit(false)`, `commit()`, `rollback()`)**: Fundamental en operaciones bancarias como transferencias entre cuentas: si falla un paso (por ejemplo, actualizar destino o insertar el movimiento), se revierte todo para no dejar saldos inconsistentes.

---

## 3. JavaFX: Ciclo de vida, escenas y componentes

### Conceptos clave a repasar
- **`Application`, `Stage` y `Scene`**:
  - `Stage`: La ventana principal o secundaria.
  - `Scene`: El contenido visual cargado dentro de una ventana, que puede cambiar o actualizarse al navegar entre vistas.
- **Controles habituales en banca**:
  - `TextField`, `PasswordField`, `ComboBox` / `ChoiceBox` (selección de tipo de movimiento, estado o cliente).
  - `TableView` y `TableColumn` con `ObservableList` y `PropertyValueFactory` (o *cell value factories*) para mostrar cuentas y movimientos en tiempo real.
  - `Alert`: Ventanas de confirmación, error o validación ante saldos insuficientes o campos vacíos.
- **Hilos y fluidez de UI**: Las operaciones pesadas o de red/BD no deben bloquear el *JavaFX Application Thread* (`Platform.runLater` cuando se actualiza la interfaz desde otro hilo).

---

## 4. XML y FXML: Declaración de vistas e inyección

### ¿Qué es XML y cómo entra FXML?
- **XML (`eXtensible Markup Language`)**: Formato estructurado de etiquetas jerárquicas usado para configuración, intercambio de datos o definición declarativa.
- **FXML**: Un dialecto de XML propio de JavaFX que describe la jerarquía de nodos de la interfaz (`VBox`, `HBox`, `BorderPane`, `GridPane`, `AnchorPane`, botones, etiquetas, tablas) separando el diseño de la lógica Java.

### Conceptos clave a repasar
- **`FXMLLoader`**: Carga el archivo `.fxml`, instancia los componentes declarados y enlaza el controlador especificado en `fx:controller`.
- **`fx:id` y `@FXML`**: `fx:id` en el archivo `.fxml` identifica un componente visual; `@FXML` en la clase controladora inyecta esa referencia para poder leer texto, llenar tablas o deshabilitar botones.
- **Manejadores de eventos (`onAction="#..."`)**: Vinculan acciones de controles (como pulsar un botón) con métodos (`@FXML private void ...`) dentro del controlador.

---

## 5. SQL: Modelado, integridad y consultas

### Conceptos clave a repasar
- **DDL (`CREATE`, `USE`, restricciones)**:
  - `PRIMARY KEY` y `AUTO_INCREMENT`: Identificadores únicos por registro.
  - `FOREIGN KEY`: Relaciona tablas (por ejemplo, cuentas con clientes y transacciones con cuentas) y protege la integridad referencial.
  - `UNIQUE` y `NOT NULL`: Evitan duplicados (como correo o número de cuenta) y campos obligatorios vacíos.
  - `DECIMAL(p, s)`: Precisión exacta para montos y saldos.
- **DML (`INSERT`, `SELECT`, `UPDATE`, `DELETE`)**:
  - `INSERT` con funciones como `CURDATE()` o `NOW()` para registrar fechas y marcas de tiempo.
  - `SELECT` con `INNER JOIN` / `LEFT JOIN` y `WHERE` para consultar información combinada sin perder registros con valores nulos cuando aplique.
  - Funciones de agregación (`COUNT`, `SUM`, `AVG`) junto con `GROUP BY` para reportes y resúmenes.
  - `UPDATE` y `DELETE` condicionados por `WHERE` para modificar saldos/estados o depurar registros.

---

## 6. Checklist de estudio antes de la exposición

1. **Flujo completo de extremo a extremo**: Saber explicar qué pasa desde que el usuario hace clic en un botón en **FXML** → pasa por el **Controlador JavaFX** → llega a la capa de datos con **JDBC** → se ejecuta en **SQL** → regresa y refresca la vista.
2. **Reglas de negocio bancarias**: Validar montos positivos, verificar estado activo de cuentas y comprobar saldo suficiente antes de retirar o transferir.
3. **Justificación de decisiones**: Poder defender por qué separaste en tablas distintas, por qué usaste ciertos tipos de datos y cómo manejas errores.
