package com.ucentral.desarrollos.administracionderecursosroundrobin.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/ucentral/desarrollos/administracionderecursosroundrobin/ui/hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 620);
        scene.getStylesheets().add(HelloApplication.class.getResource("/com/ucentral/desarrollos/administracionderecursosroundrobin/ui/styles.css").toExternalForm());
        stage.setTitle("Simulacion Round Robin - Prioridad");
        stage.setScene(scene);
        stage.show();
    }
}

