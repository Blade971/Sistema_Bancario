package com.ejemplo.controllers;

import com.ejemplo.dao.MovementDAO;
import com.ejemplo.models.*;
import com.ejemplo.tools.Navigator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.math.BigDecimal;

public class MovementController {
    @FXML
    private TableView<Movement> table;
    @FXML
    private TableColumn<Movement, String> colDestinario, colFecha, colMetodoPago;
    @FXML
    private TableColumn<Movement, BigDecimal> colPago;
    @FXML
    private Label lblNumber, lblAmount, lblName, lblTitle;
    private final MovementDAO dao = new MovementDAO();
    private Usuario usuario;

    @FXML
    public void initialize() {
        colDestinario.setCellValueFactory(new PropertyValueFactory<>("destinario"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colMetodoPago.setCellValueFactory(new PropertyValueFactory<>("metodoPago"));
        colPago.setCellValueFactory(new PropertyValueFactory<>("pago"));
    }

    public void setUsuario(Usuario u) {
        usuario = u;
        lblName.setText(u.getNombre());
        lblAmount.setText(String.format("$%,.2f", u.getSaldo()));
        colDestinario.setText("Contraparte");
        colMetodoPago.setText("Tipo movimiento");
        lblTitle.setText("Transacciones de la cuenta");
        loadData();
    }

    public void loadData() {
        if (usuario == null)
            return;
        try {
            table.setItems(FXCollections.observableArrayList(
                    dao.getMovements(usuario.getIdCuenta())));
        } catch (Exception e) {
            showAlert("No se pudieron cargar los movimientos: " + e.getMessage());
        }
    }

    @FXML
    public void onEye() {
        if (usuario != null)
            lblNumber.setText(lblNumber.getText().equals("**** ****") ? usuario.getNumCuenta() : "**** ****");
    }

    @FXML
    public void onBack(ActionEvent e) {
        try {
            Navigator.goTo(e, com.ejemplo.tools.Session.admin ? "Movements_User" : "Home");
        } catch (Exception ex) {
            showAlert(ex.getMessage());
        }
    }

    @FXML
    public void onDelete(ActionEvent e) {
        try {
            if (usuario == null)
                return;
            if (usuario.getSaldo().signum() != 0) {
                showAlert("La cuenta debe estar en cero");
                return;
            }
            if (new Alert(Alert.AlertType.CONFIRMATION, "¿Desactivar cuenta?", ButtonType.YES, ButtonType.NO)
                    .showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                if (new com.ejemplo.dao.CuentaDAO().desactivar(usuario.getIdCuenta())) {
                    if (com.ejemplo.tools.Session.admin)
                        onBack(e);
                    else {
                        com.ejemplo.tools.Session.clear();
                        Navigator.goTo(e, "Login");
                    }
                } else
                    showAlert("No se pudo desactivar");
            }
        } catch (Exception ex) {
            showAlert(ex.getMessage());
        }
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
}
