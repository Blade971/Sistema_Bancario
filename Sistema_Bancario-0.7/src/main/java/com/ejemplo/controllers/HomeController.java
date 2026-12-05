package com.ejemplo.controllers;

import com.ejemplo.dao.*;
import com.ejemplo.models.Usuario;
import com.ejemplo.tools.*;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;

public class HomeController {
    @FXML
    private Label numero, saldo, nombre;
    private Usuario cuenta;

    @FXML
    public void initialize() {
        try {
            cuenta = new ClienteDAO().getCuenta(Session.clienteId);
            if (cuenta == null)
                throw new Exception("Cuenta no disponible");
            saldo.setText("$" + cuenta.getSaldo());
            nombre.setText(cuenta.getNombre());
        } catch (Exception e) {
            alert(e.getMessage());
        }
    }

    @FXML
    public void eye() {
        if (cuenta != null)
            numero.setText(numero.getText().equals("**** ****") ? cuenta.getNumCuenta() : "**** ****");
    }

    @FXML
    public void movements(ActionEvent e) throws Exception {
        if (cuenta != null)
            Navigator.goTo(e, "UserMovement", c -> ((MovementController) c).setUsuario(cuenta));
    }

    @FXML
    public void transfer(ActionEvent e) throws Exception {
        Navigator.goTo(e, "Transfer");
    }

    @FXML
    public void deposit(ActionEvent e) throws Exception {
        Navigator.goTo(e, "Deposit");
    }

    @FXML
    public void profile(ActionEvent e) throws Exception {
        Navigator.goTo(e, "Profile");
    }

    @FXML
    public void back(ActionEvent e) throws Exception {
        Session.clear();
        Navigator.goTo(e, "Login");
    }

    @FXML
    public void delete(ActionEvent e) throws Exception {
        if (cuenta == null)
            return;
        if (cuenta.getSaldo().signum() != 0) {
            alert("La cuenta debe estar en cero");
            return;
        }
        if (new Alert(Alert.AlertType.CONFIRMATION, "¿Desactivar la cuenta?", ButtonType.YES, ButtonType.NO)
                .showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            if (new CuentaDAO().desactivar(cuenta.getIdCuenta()))
                back(e);
            else
                alert("No se pudo desactivar");
        }
    }

    private void alert(String s) {
        new Alert(Alert.AlertType.INFORMATION, s).showAndWait();
    }
}