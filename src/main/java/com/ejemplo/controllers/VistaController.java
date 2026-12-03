package com.ejemplo.controllers;

import com.ejemplo.dao.UsuarioDAO;
import com.ejemplo.models.Usuario;
import com.ejemplo.tools.Navigator;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;

public class VistaController {
    @FXML
    private TableView<Usuario> table;
    @FXML
    private TableColumn<Usuario, String> colName, colNumero, colEstatus;
    @FXML
    private TableColumn<Usuario, Void> colMore;
    @FXML
    private TextField inputSearch;
    private final UsuarioDAO dao = new UsuarioDAO();

    @FXML
    public void initialize() {
        colName.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numCuenta"));
        colEstatus.setCellValueFactory(new PropertyValueFactory<>("estatus"));
        colMore.setCellFactory(col -> new TableCell<>() {
            private final Button btnMore = new Button("···");
            {
                btnMore.setOnAction(e -> {
                    Usuario u = getTableRow().getItem();
                    if (u != null)
                        try {
                            Navigator.goTo(e, "UserMovement", c -> ((MovementController) c).setUsuario(u));
                        } catch (Exception ex) {
                            showAlert(ex.getMessage());
                        }
                });
            }

            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnMore);
            }
        });
        loadData();
    }

    public void loadData() {
        try {
            FilteredList<Usuario> data = new FilteredList<>(FXCollections.observableArrayList(dao.getAllUsers()),
                    u -> true);
            inputSearch.textProperty()
                    .addListener((obs, oldValue, newValue) -> data
                            .setPredicate(u -> u.getNombre().toLowerCase().contains(newValue.toLowerCase().trim())
                                    || u.getNumCuenta().contains(newValue.trim())));
            table.setItems(data);
        } catch (Exception e) {
            showAlert("No se pudieron cargar las cuentas: " + e.getMessage());
        }
    }

    @FXML
    public void onBack(ActionEvent e) {
        try {
            com.ejemplo.tools.Session.clear();
            Navigator.goTo(e, "Login");
        } catch (Exception ex) {
            showAlert(ex.getMessage());
        }
    }

    @FXML
    public void onProfile(ActionEvent e) throws Exception {
        Navigator.goTo(e, "Profile");
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
}
