package com.ejemplo.tools;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import java.io.IOException;
import java.util.function.Consumer;

public class Navigator {
    public static void goTo(ActionEvent ae, String viewName) throws IOException {
        goTo(ae, viewName, c -> {
        });
    }

    public static void goTo(ActionEvent ae, String viewName, Consumer<Object> configure) throws IOException {
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource("/pages/" + viewName + ".fxml"));
        Parent newView = loader.load();
        configure.accept(loader.getController());
        ((Node) ae.getSource()).getScene().setRoot(newView);
    }
}