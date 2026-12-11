package main.java.org.readbloom;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ReadBloomApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/readbloom/LogInPage.fxml"));
        Scene scene = new Scene(loader.load(), 335, 600);
        stage.setTitle("ReadBloom Application");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

//DIAGNOSTICTestController
// ReadBloomView
// DIAGNOSTIC_Instructions
// LandingPage
// LogInPage
// Results
// MainDashboard