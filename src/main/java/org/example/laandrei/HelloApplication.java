package org.example.laandrei;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.laandrei.service.ServiceContainer;
import org.example.laandrei.view.LoginView;

/**
 * Aplicație principală pentru Restaurant La Andrei - Iterația 7.
 * Pornește cu ecranul de Login care redirecționează către view-ul corespunzător rolului.
 */
public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        // Inițializare ServiceContainer (singleton)
        ServiceContainer services = ServiceContainer.getInstance();


        // Afișare ecran Login
        LoginView loginView = new LoginView(stage);
        loginView.show();

        // Cleanup la închidere
        stage.setOnCloseRequest(e -> {
            services.shutdown();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}

