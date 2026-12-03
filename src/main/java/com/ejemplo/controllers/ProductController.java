package com.ejemplo.controllers;

import com.ejemplo.dao.ProductDAO;
import com.ejemplo.models.Product;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class ProductController {
    @FXML
    private TableView<Product> productsTable;
    @FXML
    private TableColumn<Product, Integer> colId;
    @FXML
    private TableColumn<Product, String> colName;
    @FXML
    private TableColumn<Product, Double> colPrice;
    @FXML
    private TableColumn<Product, Integer> colQuantity;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtPrice;
    @FXML
    private TextField txtQuantity;

    private final ProductDAO dao = new ProductDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        productsTable.getSelectionModel().selectedItemProperty().addListener((obs, last, selected) -> {
            if (selected != null) {
                txtName.setText(selected.getName());
                txtPrice.setText(String.valueOf(selected.getPrice()));
                txtQuantity.setText(String.valueOf(selected.getQuantity()));
            }
        });

        // CARGAR DATOS
        loadData();
    }

    public void loadData() {
        productsTable.setItems(FXCollections.observableArrayList(dao.getAllProducts()));
    }

    public void validateFields() {
        // Validar que hay datos
        // Validar que no exceden esos datos de 30
        // Validar las cantidades
        if (txtName.getText().isBlank() ||
                txtPrice.getText().isBlank() ||
                txtQuantity.getText().isBlank()) {
            throw new IllegalArgumentException("Es necesario llenar todos los campos");
        }

        if (txtName.getText().length() > 30 || txtName.getText().length() < 3){
            throw new IllegalArgumentException("Nombre invalido, revisa el tamaño del nombre.");
        }

        Double price = Double.parseDouble(txtPrice.getText());
        Integer quantity = Integer.parseInt(txtQuantity.getText());

        if(price <= 0 || quantity <= 0){
            throw new IllegalArgumentException("No se aceptan cantidades negativas");
        }
    }

    public void showAlert(String msg){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Importante!!!!");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }


    public void create() {
        try {
            validateFields();
            Product prd = new Product(txtName.getText(), Double.parseDouble(txtPrice.getText()),
            Integer.parseInt(txtQuantity.getText()));
            if(!dao.insertProduct(prd)){
                //Lanzar una alerta para decir qeu algo salio mal
                showAlert("Algo salio mal al intentar crear un producto");
                return;
            }
            showAlert("El producto se almaceno con exito");
            loadData();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(e.getMessage());
        }
    }

    public boolean update() {
        Product prd = productsTable.getSelectionModel().getSelectedItem();
        if(prd == null){
            showAlert("Es necesario seleccionar un productor");
            return false;
        }
        try {
            validateFields();
            Product newProduct = new Product(prd.getId(),prd.getName(), Double.parseDouble(txtPrice.getText())
            , Integer.parseInt(txtQuantity.getText()));
            if(dao.updateProduct(newProduct)){
                showAlert("El producto  se almaceno con exito");
                loadData();
                cleanFields();
            } 
            return true;
        } catch (Exception e) {
            showAlert(e.getMessage());  
            return false;
        }
    }

    public void delete() {
        Product prd = productsTable.getSelectionModel().getSelectedItem();
        if(prd == null){
            showAlert("Es necesario seleccionar un productor");
            return;
        }
        if(dao.deleteProduct(prd.getId())){
            showAlert("El producto se elimino con exito!");
            loadData();
            cleanFields();
        }
    }

    public void cleanFields(){
        txtName.clear();
        txtPrice.clear();
        txtQuantity.clear();
    }
}
