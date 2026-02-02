package org.example.laandrei.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.example.laandrei.model.Role;
import org.example.laandrei.model.User;
import org.example.laandrei.service.AuthService;
import org.example.laandrei.service.ServiceContainer;

/**
 * View pentru Login și selecție rol (Guest/Staff).
 */
public class LoginView {

    private final Stage stage;
    private final ServiceContainer services;
    private final AuthService authService;

    public LoginView(Stage stage) {
        this.stage = stage;
        this.services = ServiceContainer.getInstance();
        this.authService = services.getAuthService();
    }

    /**
     * Construiește și afișează ecranul de login.
     */
    public void show() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Header
        VBox header = createHeader();
        root.setTop(header);

        // Content - Carduri pentru Guest și Staff
        HBox content = createContent();
        root.setCenter(content);

        Scene scene = new Scene(root, 800, 500);
        stage.setTitle("Restaurant La Andrei - Bine ați venit!");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Creare header cu titlu.
     */
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(30));
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: #2c3e50;");

        Label title = new Label("Restaurant La Andrei");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Selectati modul de acces");
        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setStyle("-fx-text-fill: #ecf0f1;");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    /**
     * Creare content cu carduri pentru Guest și Staff.
     */
    private HBox createContent() {
        HBox content = new HBox(40);
        content.setPadding(new Insets(50));
        content.setAlignment(Pos.CENTER);

        // Card Guest
        VBox guestCard = createGuestCard();

        // Card Staff
        VBox staffCard = createStaffCard();

        content.getChildren().addAll(guestCard, staffCard);
        return content;
    }

    /**
     * Creare card pentru modul Guest.
     */
    private VBox createGuestCard() {
        VBox card = new VBox(20);
        card.setPadding(new Insets(30));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(300);
        card.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 10; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2);"
        );

        Label title = new Label("Mod Client");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        Label description = new Label("Răsfoiți meniul restaurantului\nfără autentificare");
        description.setStyle("-fx-text-fill: #7f8c8d; -fx-text-alignment: center;");
        description.setWrapText(true);
        description.setMaxWidth(250);

        Button btnGuest = new Button("Intră ca Guest");
        btnGuest.setPrefWidth(200);
        btnGuest.setStyle(
            "-fx-background-color: #3498db; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 14px; " +
            "-fx-padding: 10px 20px; " +
            "-fx-background-radius: 5;"
        );
        btnGuest.setOnAction(e -> openGuestView());

        card.getChildren().addAll(title, description, btnGuest);
        return card;
    }

    /**
     * Creare card pentru modul Staff (cu login).
     */
    private VBox createStaffCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(30));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(300);
        card.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 10; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2);"
        );

        Label title = new Label("Mod Staff");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        Label description = new Label("Autentificare pentru\nOspatari si Manager");
        description.setStyle("-fx-text-fill: #7f8c8d; -fx-text-alignment: center;");
        description.setWrapText(true);
        description.setMaxWidth(250);

        // Form login
        GridPane loginForm = new GridPane();
        loginForm.setHgap(10);
        loginForm.setVgap(10);
        loginForm.setAlignment(Pos.CENTER);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefWidth(200);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(200);

        loginForm.add(usernameField, 0, 0);
        loginForm.add(passwordField, 0, 1);

        Button btnLogin = new Button("Autentificare");
        btnLogin.setPrefWidth(200);
        btnLogin.setStyle(
            "-fx-background-color: #e74c3c; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 14px; " +
            "-fx-padding: 10px 20px; " +
            "-fx-background-radius: 5;"
        );
        btnLogin.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText()));

        // Enter key pe password field
        passwordField.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText()));

        // Hint pentru credențiale
        Label hint = new Label("Demo: manager/admin123 sau ion/parola1");
        hint.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 10px;");
        hint.setWrapText(true);
        hint.setMaxWidth(250);

        card.getChildren().addAll(title, description, loginForm, btnLogin, hint);
        return card;
    }

    /**
     * Deschide Guest View (fără autentificare).
     */
    private void openGuestView() {
        GuestView guestView = new GuestView(stage);
        guestView.show();
    }

    /**
     * Handler pentru autentificare Staff.
     */
    private void handleLogin(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            showError("Eroare", "Introduceți username și password!");
            return;
        }

        boolean success = authService.login(username, password);

        if (success) {
            User currentUser = authService.getCurrentUser();

            if (currentUser.getRole() == Role.MANAGER) {
                // Deschide Manager View
                ManagerView managerView = new ManagerView(stage);
                managerView.show();
            } else if (currentUser.getRole() == Role.WAITER) {
                // Deschide Waiter View
                WaiterView waiterView = new WaiterView(stage);
                waiterView.show();
            }
        } else {
            showError("Eroare Autentificare", "Username sau password incorect!");
        }
    }

    /**
     * Afișează dialog de eroare.
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

