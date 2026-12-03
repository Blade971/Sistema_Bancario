package com.ejemplo.controllers;

import com.ejemplo.dao.*;
import com.ejemplo.tools.*;
import com.ejemplo.models.Usuario;
import java.math.BigDecimal;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;

public class PaymentController {
    @FXML
    private TextField numero, nombre, cantidad, codigo;
    private String demoCode;

    @FXML
    public void resend() {
        demoCode = String.valueOf(100000 + new java.security.SecureRandom().nextInt(900000));
        alert("Código local de demostración: " + demoCode);
    }

    @FXML
    public void submit(ActionEvent e) {
        try {
            Usuario u = new ClienteDAO().getCuenta(Session.clienteId);
            if (u == null || !"ACTIVO".equalsIgnoreCase(u.getEstatus()))
                throw new Exception("Cuenta no activa");
            CuentaDAO dao = new CuentaDAO();
            int destino = dao.buscar(numero.getText().trim(), nombre.getText().trim());
            if (destino == 0)
                throw new Exception("Cuenta o destinatario incorrectos");
            BigDecimal monto = new BigDecimal(cantidad.getText().trim());
            boolean deposito = codigo != null;
            if (deposito && (demoCode == null || !demoCode.equals(codigo.getText())))
                throw new Exception("Código incorrecto; pulsa reenviar");
            if (new Alert(Alert.AlertType.CONFIRMATION, "¿Confirmar operación simulada?", ButtonType.YES, ButtonType.NO)
                    .showAndWait().orElse(ButtonType.NO) != ButtonType.YES)
                return;
            dao.movimiento(deposito ? null : u.getIdCuenta(), destino, monto);
            demoCode = null;
            alert("Operación de prueba realizada correctamente");
            Navigator.goTo(e, "Home");
        } catch (Exception ex) {
            alert(ex.getMessage());
        }
    }

    @FXML
    public void back(ActionEvent e) throws Exception {
        Navigator.goTo(e, "Home");
    }

    private void alert(String s) {
        new Alert(Alert.AlertType.INFORMATION, s).showAndWait();
    }
}