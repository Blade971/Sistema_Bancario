package com.ejemplo.controllers;

import com.ejemplo.tools.*;
import com.ejemplo.dao.ClienteDAO;
import com.ejemplo.models.Cliente;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;

public class MainController {
    @FXML
    private TextField txtName;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private TextField txtVisible;

    @FXML
    private void onEye() {
        boolean show = !txtVisible.isVisible();
        txtVisible.setText(txtPassword.getText());
        txtVisible.setVisible(show);
        txtVisible.setManaged(show);
        txtPassword.setVisible(!show);
        txtPassword.setManaged(!show);
    }

    @FXML
    public void login(ActionEvent e) {
        try {
            String name = txtName.getText().trim(), password = txtPassword.getText();
            if (name.equals(System.getenv("ADMIN_USER")) && !password.isBlank()
                    && password.equals(System.getenv("ADMIN_PASSWORD"))) {
                String code = System.getenv("ADMIN_CODE");
                if (code == null || code.isBlank())
                    throw new Exception("Configura ADMIN_CODE para la prueba local");
                TextInputDialog d = new TextInputDialog();
                d.setHeaderText("Cuenta de administrador: ingresa el código de verificación local");
                if (!d.showAndWait().orElse("").equals(code))
                    throw new Exception("Código incorrecto");
                Session.clear();
                Session.admin = true;
                Navigator.goTo(e, "Movements_User");
                return;
            }
            int id = LocalAccess.login(name, password);
            if (id == 0 && !name.isBlank() && !password.isBlank()) {
                for (Cliente cliente : new ClienteDAO().getClientesPorNombre(name)) {
                    int acceso = LocalAccess.login(cliente.correo(), password);
                    if (acceso != 0 && acceso == cliente.id()) {
                        if (id != 0)
                            throw new Exception("Hay cuentas con el mismo nombre. Ingresa tu correo electrónico.");
                        id = acceso;
                    }
                }
            }
            if (id == 0)
                throw new Exception("Datos incorrectos");
            if (new ClienteDAO().getCuenta(id) == null
                    || !"ACTIVO".equalsIgnoreCase(new ClienteDAO().getCuenta(id).getEstatus()))
                throw new Exception("Cuenta no disponible");
            Session.clear();
            Session.clienteId = id;
            Navigator.goTo(e, "Home");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(ex.getMessage());
        }
    }

    @FXML
    public void register(ActionEvent e) throws Exception {
        Navigator.goTo(e, "Register");
    }

    @FXML
    public void initialize() {
        txtVisible.textProperty().bindBidirectional(txtPassword.textProperty());
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
}