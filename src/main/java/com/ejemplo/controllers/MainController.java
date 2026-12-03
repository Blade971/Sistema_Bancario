package com.ejemplo.controllers;

import com.ejemplo.tools.Navigator;

import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class MainController {
    
    public void saludar(){
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Ventanas de prueba");
        alert.setContentText("El que lo lea me debe palomitas");
        alert.showAndWait();
    }

    public void goToProductsView(ActionEvent e){
        Navigator.goTo(e, "products_view");
    }
}
