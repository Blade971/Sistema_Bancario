package com.ejemplo.controllers;

import com.ejemplo.dao.ClienteDAO;
import com.ejemplo.models.Cliente;
import com.ejemplo.tools.*;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;

public class ProfileController {
    @FXML
    private Label nombre, correo, telefono;
    private Cliente cliente;
    private final ClienteDAO dao = new ClienteDAO();

    @FXML
    public void initialize() {
        try {
            if (Session.admin) {
                nombre.setText(System.getenv("ADMIN_USER"));
                correo.setText("No disponible");
                telefono.setText("No disponible");
                return;
            }
            cliente = dao.getCliente(Session.clienteId);
            if (cliente != null) {
                nombre.setText(cliente.nombre());
                correo.setText(cliente.correo());
                telefono.setText(cliente.telefono());
            }
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    public void changeName() {
        edit(true);
    }

    @FXML
    public void changePhone() {
        edit(false);
    }

    private void edit(boolean name) {
        if (cliente == null) {
            alert("Perfil administrador configurado por entorno");
            return;
        }
        try {
            TextInputDialog d = new TextInputDialog(name ? cliente.nombre() : cliente.telefono());
            d.setHeaderText(name ? "Nuevo nombre" : "Nuevo teléfono");
            String value = d.showAndWait().orElse("").trim();
            if (value.isEmpty())
                return;
            if (value.length() > (name ? 120 : 20))
                throw new Exception("Dato demasiado largo");
            dao.actualizar(new Cliente(cliente.id(), name ? value : cliente.nombre(), cliente.correo(),
                    name ? cliente.telefono() : value));
            initialize();
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    public void changeEmail() {
        if (cliente == null) {
            alert("Perfil administrador configurado por entorno");
            return;
        }
        try {
            TextInputDialog d = new TextInputDialog(cliente.correo());
            d.setHeaderText("Nuevo correo");
            String email = d.showAndWait().orElse("").trim();
            if (email.isEmpty() || email.equalsIgnoreCase(cliente.correo()))
                return;
            if (!email.contains("@") || email.length() > 120 || LocalAccess.exists(email))
                throw new Exception("Correo inválido o en uso");
            dao.actualizar(new Cliente(cliente.id(), cliente.nombre(), email, cliente.telefono()));
            LocalAccess.rename(cliente.correo(), email);
            initialize();
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    public void changePassword() {
        if (cliente == null) {
            alert("Cambia ADMIN_PASSWORD en el entorno");
            return;
        }
        try {
            TextInputDialog d = new TextInputDialog();
            d.setHeaderText("Nueva contraseña local (mínimo 8 caracteres)");
            String s = d.showAndWait().orElse("");
            if (s.length() < 8)
                return;
            LocalAccess.save(cliente.correo(), cliente.id(), s);
            alert("Contraseña local actualizada");
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    public void back(ActionEvent e) throws Exception {
        Navigator.goTo(e, Session.admin ? "Movements_User" : "Home");
    }

    @FXML
    public void logout(ActionEvent e) throws Exception {
        if (new Alert(Alert.AlertType.CONFIRMATION, "¿Cerrar sesión?", ButtonType.YES, ButtonType.NO).showAndWait()
                .orElse(ButtonType.NO) == ButtonType.YES) {
            Session.clear();
            Navigator.goTo(e, "Login");
        }
    }

    private void alert(String s) {
        new Alert(Alert.AlertType.INFORMATION, s).showAndWait();
    }
}