package com.ejemplo.tools;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class Navigator {
    private static String base_path = "/pages/";

    public static void goTo(ActionEvent ae, String viewName){
        String full_path = base_path + viewName + ".fxml";
        try {
            FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(full_path));
            Parent newView = loader.load();
            Stage stage = (Stage) ((Node) ae.getSource()).getScene().getWindow();
            stage.getScene().setRoot(newView);
        } catch (IOException e) {
            System.out.println("Algo salio mal al cargar" + viewName);
            e.printStackTrace();
        }
    }
}
