package com.ejemplo;

import java.io.IOException;
import java.util.ArrayList;

import com.ejemplo.Database.DBConnect;

import java.sql.Connection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Parent;

/**
 * JavaFX App
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        try {
            Connection connection = DBConnect.connect();
            System.out.println("La conexion fue exitos");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("No se logro la conexion");
        }
    
        VBox layout = new VBox();
        layout.setSpacing(15);
        layout.setAlignment(Pos.CENTER);

        Label lblName = new Label();
        lblName.setText("Nombre:");
        TextField inputName = new TextField();

        Label lblEmail = new Label();
        lblEmail.setText("Correo:");
        TextField inputEmail = new TextField();

        Label lblPhone = new Label();
        lblPhone.setText("Telefono:");
        TextField inputPhone = new TextField();

        Label lblPassword = new Label();
        lblPassword.setText("Contraseña:");
        TextField inputPassword = new TextField();

        Label lblPassword2 = new Label();
        lblPassword2.setText("Confirmar contraseña:");
        TextField inputPassword2 = new TextField();
        inputPassword.setMaxWidth(200);
        inputPassword2.setMaxWidth(200);
        inputEmail.setMaxWidth(200);
        inputName.setMaxWidth(200);
        inputPhone.setMaxWidth(200);

        Button btnSave = new Button("Guardar");

        btnSave.setOnAction(e -> {
            btnSave.setDisable(true);
            Alert notification = new Alert(Alert.AlertType.ERROR);
            Alert successNotification = new Alert(Alert.AlertType.INFORMATION);
            String name = inputName.getText().toLowerCase().trim();
            String validate = "^[a-z]+$";
            if (name.length() < 3 || name.length() > 20 || !name.matches(validate)) {
                notification.setTitle("Error en el nombre");
                notification.setContentText("El nombre que ingresaste es invalido," +
                        "recuerda solo se aceptan nombre mayores de 3 caracteres y 20 caracteres");
                notification.showAndWait();
                btnSave.setDisable(false);
                return;
            }

            String email = inputEmail.getText().trim();
            String regexEmail = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\\.(com|mx)$";
            if (!email.matches(regexEmail)) {
                notification.setTitle("Error en el correo");
                notification.setContentText("El correo es invalido.\n" +
                        "Debe tener texto antes del @, un solo @ y terminar en .com o .mx");
                notification.showAndWait();
                btnSave.setDisable(false);
                return;
            }

            String phone = inputPhone.getText().trim();
            String regexPhone = "^\\d{10}$";
            if (!phone.matches(regexPhone)) {
                notification.setTitle("Error en el telefono");
                notification.setContentText("El telefono es invalido.\n" +
                        "Deben ser solo digitos y exactamente 10 numeros");
                notification.showAndWait();
                btnSave.setDisable(false);
                return;
            }

            String password = inputPassword.getText();
            String password2 = inputPassword2.getText();
            String regexpwd = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
            if (!password.matches(regexpwd) || !password.equals(password2)) {
                notification.setTitle("Contraseña invalida:");
                notification
                        .setContentText("La contraseña no cumple con los requerimientos basicos \nMinimo 8 caracteres" +
                                "\nUna minuscula\nUna mayuscula\nUn caracter especial de las siguientes opciones :@$!%*?&\nUn numero. O las contraseñas no coinciden");
                notification.showAndWait();
                btnSave.setDisable(false);
                return;
            }
            // Funcion que almacena de DB
            successNotification.setTitle("Usuario registrado con exito");
            successNotification.setContentText("El usuario se registro, ya puede iniciar sesion");
            successNotification.showAndWait();
            // Redireccionar el login
        });

        layout.getChildren().addAll(lblName, inputName, lblEmail, inputEmail, lblPhone, inputPhone, lblPassword,
                inputPassword, lblPassword2, inputPassword2, btnSave);
        layout.setSpacing(20);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/pages/Login.fxml"));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("No cargo el archivo");
            return;
        }
        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}