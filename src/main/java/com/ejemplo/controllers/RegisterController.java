package com.ejemplo.controllers;

import com.ejemplo.dao.ClienteDAO;
import com.ejemplo.tools.LocalAccess;
import com.ejemplo.tools.Navigator;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;

public class RegisterController {
    @FXML
    private TextField nombre, telefono, correo;
    @FXML
    private PasswordField password, confirmacion;

    @FXML
    public void register(ActionEvent e) {
        try {
            String email = correo.getText().trim();
            if (nombre.getText().isBlank() || nombre.getText().length() > 120 || telefono.getText().length() > 20
                    || email.length() > 120 || !email.contains("@") || password.getText().length() < 8
                    || !password.getText().equals(confirmacion.getText()))
                throw new Exception("Revisa los datos y las contraseñas (mínimo 8 caracteres)");
            if (LocalAccess.exists(email))
                throw new Exception("Correo ya registrado localmente");
            int id = new ClienteDAO().registrar(nombre.getText().trim(), email, telefono.getText().trim());
            LocalAccess.save(email, id, password.getText());
            new Alert(Alert.AlertType.INFORMATION, "Se registró con éxito").showAndWait();
            Navigator.goTo(e, "Login");
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    @FXML
    public void back(ActionEvent e) throws Exception {
        Navigator.goTo(e, "Login");
    }
}