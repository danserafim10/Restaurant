package org.example.laandrei.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.laandrei.Bautura;
import org.example.laandrei.JsonService;
import org.example.laandrei.Mancare;
import org.example.laandrei.Produs;
import org.example.laandrei.model.*;
import org.example.laandrei.service.AuthService;
import org.example.laandrei.service.ComandaService;
import org.example.laandrei.service.ServiceContainer;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * View pentru modul Manager (ADMIN).
 * CERINTE:
 * - CRUD ospătari cu double confirmation + cascade
 * - CRUD produse + Import/Export JSON
 * - Toggle oferte ON/OFF
 * - Istoric global
 */
public class ManagerView {

    private final Stage stage;
    private final ServiceContainer services;
    private final AuthService authService;
    private final ComandaService comandaService;
    private final JsonService jsonService;

    private User currentUser;

    // Tab Personal
    private TableView<User> tableOspatari;
    private ObservableList<User> ospatariList;

    // Tab Meniu
    private TableView<Produs> tableProduse;
    private ObservableList<Produs> produseList;

    // Tab Oferte
    private CheckBox checkHappyHour;
    private CheckBox checkMealDeal;
    private CheckBox checkPartyPack;

    // Tab Istoric
    private TableView<Comanda> tableIstoric;

    public ManagerView(Stage stage) {
        this.stage = stage;
        this.services = ServiceContainer.getInstance();
        this.authService = services.getAuthService();
        this.comandaService = services.getComandaService();
        this.jsonService = new JsonService();
        this.currentUser = authService.getCurrentUser();
    }

    public void show() {
        BorderPane root = new BorderPane();

        // Header
        VBox header = createHeader();
        root.setTop(header);

        // TabPane central
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // CERINTA: 0.50p - Tab Gestiune Personal
        Tab tabPersonal = new Tab("Personal", createTabPersonal());

        // CERINTA: 0.20p - Tab Gestiune Meniu
        Tab tabMeniu = new Tab("Meniu", createTabMeniu());

        // CERINTA: 0.20p - Tab Control Oferte
        Tab tabOferte = new Tab("Oferte", createTabOferte());

        // CERINTA: 0.10p - Tab Istoric Global
        Tab tabIstoric = new Tab("Istoric", createTabIstoric());

        tabPane.getTabs().addAll(tabPersonal, tabMeniu, tabOferte, tabIstoric);

        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1400, 800);
        stage.setTitle("Restaurant La Andrei - Modul Manager");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #34495e;");

        HBox titleBox = new HBox(20);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Panou Manager");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: white;");

        Label labelUser = new Label("Manager: " + currentUser.getFullName());
        labelUser.setFont(Font.font("Arial", 14));
        labelUser.setStyle("-fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: white; -fx-text-fill: #34495e;");
        btnLogout.setOnAction(e -> logout());

        titleBox.getChildren().addAll(title, spacer, labelUser, btnLogout);
        header.getChildren().add(titleBox);

        return header;
    }

    /**
     * CERINTA: 0.50p - Gestiune Personal
     * CRUD ospătari + double confirmation + cascade delete
     */
    private VBox createTabPersonal() {
        VBox tab = new VBox(15);
        tab.setPadding(new Insets(20));

        Label title = new Label("Gestionare Personal");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // Tabel ospătari
        tableOspatari = new TableView<>();
        tableOspatari.setPlaceholder(new Label("Nu exista ospatari"));

        TableColumn<User, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<User, String> colUsername = new TableColumn<>("Username");
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colUsername.setPrefWidth(150);

        TableColumn<User, String> colNume = new TableColumn<>("Nume Complet");
        colNume.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colNume.setPrefWidth(200);

        TableColumn<User, String> colRol = new TableColumn<>("Rol");
        colRol.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getRole().toString()));
        colRol.setPrefWidth(100);

        TableColumn<User, String> colCreat = new TableColumn<>("Data Creare");
        colCreat.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getCreatedAt()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        colCreat.setPrefWidth(120);

        TableColumn<User, Void> colActiuni = new TableColumn<>("Actiuni");
        colActiuni.setPrefWidth(150);
        colActiuni.setCellFactory(param -> new TableCell<>() {
            private final HBox buttons = new HBox(5);
            private final Button btnEdit = new Button("Edit");
            private final Button btnDelete = new Button("Delete");

            {
                btnEdit.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

                btnEdit.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    editOspatar(user);
                });

                btnDelete.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    deleteOspatar(user);
                });

                buttons.getChildren().addAll(btnEdit, btnDelete);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    User user = getTableView().getItems().get(getIndex());
                    // Nu permite stergerea propriului cont
                    if (user.getId().equals(currentUser.getId())) {
                        btnDelete.setDisable(true);
                    }
                    setGraphic(buttons);
                }
            }
        });

        tableOspatari.getColumns().addAll(colId, colUsername, colNume, colRol, colCreat, colActiuni);

        VBox.setVgrow(tableOspatari, Priority.ALWAYS);

        // Butoane
        HBox buttonsBox = new HBox(10);
        buttonsBox.setAlignment(Pos.CENTER);

        Button btnAdd = new Button("Adauga Ospatar");
        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAdd.setOnAction(e -> addOspatar());

        Button btnRefresh = new Button("Reincarca");
        btnRefresh.setOnAction(e -> loadOspatari());

        buttonsBox.getChildren().addAll(btnAdd, btnRefresh);

        tab.getChildren().addAll(title, tableOspatari, buttonsBox);

        // Load data
        loadOspatari();

        return tab;
    }

    private void loadOspatari() {
        List<User> users = services.getUserRepository().findAll();
        // Filtrare doar ospătari și manageri
        ospatariList = FXCollections.observableArrayList(
            users.stream().filter(u -> u.getRole() != Role.GUEST).toList()
        );
        tableOspatari.setItems(ospatariList);
    }

    private void addOspatar() {
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Adauga Ospatar");
        dialog.setHeaderText("Completeaza datele ospătarului");

        ButtonType btnSave = new ButtonType("Salveaza", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Username");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Password");

        TextField txtFullName = new TextField();
        txtFullName.setPromptText("Nume Complet");

        ComboBox<Role> comboRole = new ComboBox<>();
        comboRole.getItems().addAll(Role.WAITER, Role.MANAGER);
        comboRole.setValue(Role.WAITER);

        grid.add(new Label("Username:"), 0, 0);
        grid.add(txtUsername, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(txtPassword, 1, 1);
        grid.add(new Label("Nume Complet:"), 0, 2);
        grid.add(txtFullName, 1, 2);
        grid.add(new Label("Rol:"), 0, 3);
        grid.add(comboRole, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnSave) {
                try {
                    authService.registerUser(
                        txtUsername.getText(),
                        txtPassword.getText(),
                        txtFullName.getText(),
                        comboRole.getValue()
                    );
                    return new User(txtUsername.getText(), txtPassword.getText(),
                                  txtFullName.getText(), comboRole.getValue());
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Eroare", e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<User> result = dialog.showAndWait();
        if (result.isPresent()) {
            loadOspatari();
            showAlert(Alert.AlertType.INFORMATION, "Succes", "Ospatar adaugat cu succes!");
        }
    }

    private void editOspatar(User user) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Editeaza Ospatar");
        dialog.setHeaderText("Modifica datele pentru: " + user.getUsername());

        ButtonType btnSave = new ButtonType("Salveaza", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField txtFullName = new TextField(user.getFullName());
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Noua parola (optional)");

        grid.add(new Label("Nume Complet:"), 0, 0);
        grid.add(txtFullName, 1, 0);
        grid.add(new Label("Noua Parola:"), 0, 1);
        grid.add(txtPassword, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnSave) {
                user.setFullName(txtFullName.getText());
                if (!txtPassword.getText().isEmpty()) {
                    user.setPassword(txtPassword.getText());
                }
                services.getUserRepository().save(user);
                loadOspatari();
                showAlert(Alert.AlertType.INFORMATION, "Succes", "Datele au fost actualizate!");
            }
            return null;
        });

        dialog.showAndWait();
    }

    /**
     * CERINTA: Double confirmation + cascade delete
     */
    private void deleteOspatar(User user) {
        // Prima confirmare
        Alert confirm1 = new Alert(Alert.AlertType.CONFIRMATION);
        confirm1.setTitle("Confirmare Stergere");
        confirm1.setHeaderText("Stergi ospătarul: " + user.getFullName() + "?");
        confirm1.setContentText("ATENTIE: Toate comenzile procesate de acest ospatar vor fi sterse!\n\n" +
                               "Esti sigur ca vrei sa continui?");

        if (confirm1.showAndWait().get() != ButtonType.OK) {
            return;
        }

        // A doua confirmare
        Alert confirm2 = new Alert(Alert.AlertType.WARNING);
        confirm2.setTitle("CONFIRMARE FINALA");
        confirm2.setHeaderText("ULTIMA VERIFICARE!");
        confirm2.setContentText("Aceasta actiune este IREVERSIBILA!\n\n" +
                               "Ospatar: " + user.getFullName() + "\n" +
                               "Comenzi asociate vor fi STERSE DEFINITIV!\n\n" +
                               "Continui?");

        if (confirm2.showAndWait().get() == ButtonType.OK) {
            try {
                // Cascade delete e setat in JPA @OneToMany
                services.getUserRepository().delete(user);
                loadOspatari();
                showAlert(Alert.AlertType.INFORMATION, "Succes",
                    "Ospătarul și comenzile asociate au fost șterse!");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Eroare",
                    "Eroare la stergere: " + e.getMessage());
            }
        }
    }

    /**
     * CERINTA: 0.20p - Gestiune Meniu
     * CRUD produse + Import/Export JSON
     */
    private VBox createTabMeniu() {
        VBox tab = new VBox(15);
        tab.setPadding(new Insets(20));

        Label title = new Label("Gestionare Meniu");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // Tabel produse
        tableProduse = new TableView<>();

        TableColumn<Produs, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Produs, String> colNume = new TableColumn<>("Nume");
        colNume.setCellValueFactory(new PropertyValueFactory<>("nume"));
        colNume.setPrefWidth(200);

        TableColumn<Produs, Double> colPret = new TableColumn<>("Pret");
        colPret.setCellValueFactory(new PropertyValueFactory<>("pret"));
        colPret.setPrefWidth(80);

        TableColumn<Produs, String> colCategorie = new TableColumn<>("Categorie");
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colCategorie.setPrefWidth(120);

        TableColumn<Produs, String> colGramaj = new TableColumn<>("Gramaj/Volum");
        colGramaj.setCellValueFactory(new PropertyValueFactory<>("gramajVolum"));
        colGramaj.setPrefWidth(120);

        TableColumn<Produs, String> colTip = new TableColumn<>("Tip");
        colTip.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue() instanceof Mancare ? "Mancare" : "Bautura"));
        colTip.setPrefWidth(100);

        TableColumn<Produs, Void> colActiuni = new TableColumn<>("Actiuni");
        colActiuni.setPrefWidth(150);
        colActiuni.setCellFactory(param -> new TableCell<>() {
            private final HBox buttons = new HBox(5);
            private final Button btnEdit = new Button("Edit");
            private final Button btnDelete = new Button("Delete");

            {
                btnEdit.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

                btnEdit.setOnAction(e -> {
                    Produs produs = getTableView().getItems().get(getIndex());
                    editProdus(produs);
                });

                btnDelete.setOnAction(e -> {
                    Produs produs = getTableView().getItems().get(getIndex());
                    deleteProdus(produs);
                });

                buttons.getChildren().addAll(btnEdit, btnDelete);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });

        tableProduse.getColumns().addAll(colId, colNume, colPret, colCategorie, colGramaj, colTip, colActiuni);
        VBox.setVgrow(tableProduse, Priority.ALWAYS);

        // Butoane
        HBox buttonsBox = new HBox(10);
        buttonsBox.setAlignment(Pos.CENTER);

        Button btnAdd = new Button("Adauga Produs");
        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAdd.setOnAction(e -> addProdus());

        Button btnImport = new Button("Import JSON");
        btnImport.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        btnImport.setOnAction(e -> importJSON());

        Button btnExport = new Button("Export JSON");
        btnExport.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        btnExport.setOnAction(e -> exportJSON());

        Button btnRefresh = new Button("Reincarca");
        btnRefresh.setOnAction(e -> loadProduse());

        buttonsBox.getChildren().addAll(btnAdd, btnImport, btnExport, btnRefresh);

        tab.getChildren().addAll(title, tableProduse, buttonsBox);

        // Load data
        loadProduse();

        return tab;
    }

    private void loadProduse() {
        List<Produs> produse = services.getProdusRepository().findAll();
        produseList = FXCollections.observableArrayList(produse);
        tableProduse.setItems(produseList);
    }

    private void addProdus() {
        Dialog<Produs> dialog = new Dialog<>();
        dialog.setTitle("Adauga Produs");
        dialog.setHeaderText("Completeaza datele produsului");

        ButtonType btnSave = new ButtonType("Salveaza", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField txtNume = new TextField();
        TextField txtPret = new TextField();
        TextField txtCategorie = new TextField();
        TextField txtGramaj = new TextField();
        ComboBox<String> comboTip = new ComboBox<>();
        comboTip.getItems().addAll("Mancare", "Bautura");
        comboTip.setValue("Mancare");

        grid.add(new Label("Nume:"), 0, 0);
        grid.add(txtNume, 1, 0);
        grid.add(new Label("Pret:"), 0, 1);
        grid.add(txtPret, 1, 1);
        grid.add(new Label("Categorie:"), 0, 2);
        grid.add(txtCategorie, 1, 2);
        grid.add(new Label("Gramaj/Volum:"), 0, 3);
        grid.add(txtGramaj, 1, 3);
        grid.add(new Label("Tip:"), 0, 4);
        grid.add(comboTip, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnSave) {
                try {
                    double pret = Double.parseDouble(txtPret.getText());
                    int gramaj = Integer.parseInt(txtGramaj.getText());

                    Produs produs;
                    if (comboTip.getValue().equals("Mancare")) {
                        produs = new Mancare(txtNume.getText(), pret, txtCategorie.getText(), gramaj);
                    } else {
                        produs = new Bautura(txtNume.getText(), pret, txtCategorie.getText(), gramaj);
                    }

                    services.getProdusRepository().save(produs);
                    return produs;
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Eroare", "Date invalide: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Produs> result = dialog.showAndWait();
        if (result.isPresent()) {
            loadProduse();
            showAlert(Alert.AlertType.INFORMATION, "Succes", "Produs adaugat!");
        }
    }

    private void editProdus(Produs produs) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Editeaza Produs");
        dialog.setHeaderText("Modifica: " + produs.getNume());

        ButtonType btnSave = new ButtonType("Salveaza", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField txtNume = new TextField(produs.getNume());
        TextField txtPret = new TextField(String.valueOf(produs.getPret()));
        TextField txtCategorie = new TextField(produs.getCategorie());

        grid.add(new Label("Nume:"), 0, 0);
        grid.add(txtNume, 1, 0);
        grid.add(new Label("Pret:"), 0, 1);
        grid.add(txtPret, 1, 1);
        grid.add(new Label("Categorie:"), 0, 2);
        grid.add(txtCategorie, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnSave) {
                produs.setNume(txtNume.getText());
                produs.setPret(Double.parseDouble(txtPret.getText()));
                produs.setCategorie(txtCategorie.getText());
                services.getProdusRepository().save(produs);
                loadProduse();
                showAlert(Alert.AlertType.INFORMATION, "Succes", "Produs actualizat!");
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void deleteProdus(Produs produs) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare");
        confirm.setHeaderText("Stergi produsul?");
        confirm.setContentText(produs.getNume());

        if (confirm.showAndWait().get() == ButtonType.OK) {
            services.getProdusRepository().delete(produs);
            loadProduse();
            showAlert(Alert.AlertType.INFORMATION, "Succes", "Produs sters!");
        }
    }

    /**
     * CERINTA: Import JSON
     */
    private void importJSON() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Meniu JSON");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            try {
                List<Produs> imported = jsonService.importFromJson(file.getAbsolutePath());
                services.getProdusRepository().saveAll(imported);
                loadProduse();
                showAlert(Alert.AlertType.INFORMATION, "Succes",
                    "Au fost importate " + imported.size() + " produse!");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Eroare",
                    "Eroare la import: " + e.getMessage());
            }
        }
    }

    /**
     * CERINTA: Export JSON
     */
    private void exportJSON() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Meniu JSON");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );
        fileChooser.setInitialFileName("meniu_export_" +
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".json");

        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                List<Produs> produse = services.getProdusRepository().findAll();
                jsonService.exportToJson(produse, file.getAbsolutePath());
                showAlert(Alert.AlertType.INFORMATION, "Succes",
                    "Au fost exportate " + produse.size() + " produse!");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Eroare",
                    "Eroare la export: " + e.getMessage());
            }
        }
    }

    /**
     * CERINTA: 0.20p - Control Oferte
     * Toggle ON/OFF cu checkboxuri + salvare in DB
     */
    private VBox createTabOferte() {
        VBox tab = new VBox(20);
        tab.setPadding(new Insets(20));

        Label title = new Label("Control Oferte");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        Label subtitle = new Label("Activeaza sau dezactiveaza ofertele disponibile:");
        subtitle.setStyle("-fx-text-fill: #7f8c8d;");

        // Load oferte din DB
        List<Oferta> oferte = services.getOfertaRepository().findAll();

        VBox ofertaBox = new VBox(15);
        ofertaBox.setPadding(new Insets(20));
        ofertaBox.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-width: 1;");

        for (Oferta oferta : oferte) {
            VBox ofertaItem = new VBox(5);

            CheckBox check = new CheckBox(oferta.getNumeOferta());
            check.setSelected(oferta.isActiva());
            check.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

            Label descriere = new Label(oferta.getDescriere());
            descriere.setWrapText(true);
            descriere.setStyle("-fx-text-fill: #7f8c8d;");

            check.setOnAction(e -> {
                oferta.setActiva(check.isSelected());
                services.getOfertaRepository().save(oferta);

                String status = check.isSelected() ? "ACTIVATA" : "DEZACTIVATA";
                showAlert(Alert.AlertType.INFORMATION, "Succes",
                    "Oferta \"" + oferta.getNumeOferta() + "\" a fost " + status + "!");
            });

            // Retine referinte pentru refresh
            if (oferta.getCodOferta().equals("HAPPY_HOUR")) {
                checkHappyHour = check;
            } else if (oferta.getCodOferta().equals("MEAL_DEAL")) {
                checkMealDeal = check;
            } else if (oferta.getCodOferta().equals("PARTY_PACK")) {
                checkPartyPack = check;
            }

            Separator sep = new Separator();

            ofertaItem.getChildren().addAll(check, descriere, sep);
            ofertaBox.getChildren().add(ofertaItem);
        }

        tab.getChildren().addAll(title, subtitle, ofertaBox);

        return tab;
    }

    /**
     * CERINTA: 0.10p - Istoric Global
     */
    private VBox createTabIstoric() {
        VBox tab = new VBox(15);
        tab.setPadding(new Insets(20));

        Label title = new Label("Istoric Global Comenzi");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        tableIstoric = new TableView<>();

        TableColumn<Comanda, Long> colId = new TableColumn<>("Nr.");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Comanda, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getDataComanda()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        colData.setPrefWidth(120);

        TableColumn<Comanda, String> colOspatar = new TableColumn<>("Ospatar");
        colOspatar.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getUser().getFullName()));
        colOspatar.setPrefWidth(150);

        TableColumn<Comanda, Integer> colMasa = new TableColumn<>("Masa");
        colMasa.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleIntegerProperty(
                cellData.getValue().getMasa().getNumarMasa()).asObject());
        colMasa.setPrefWidth(60);

        TableColumn<Comanda, Double> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colSubtotal.setPrefWidth(80);

        TableColumn<Comanda, Double> colReduceri = new TableColumn<>("Reduceri");
        colReduceri.setCellValueFactory(new PropertyValueFactory<>("totalReduceri"));
        colReduceri.setPrefWidth(80);

        TableColumn<Comanda, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setPrefWidth(80);

        TableColumn<Comanda, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getStatus().toString()));
        colStatus.setPrefWidth(100);

        tableIstoric.getColumns().addAll(colId, colData, colOspatar, colMasa,
                                        colSubtotal, colReduceri, colTotal, colStatus);

        VBox.setVgrow(tableIstoric, Priority.ALWAYS);

        // Totaluri
        HBox totalBox = new HBox(20);
        totalBox.setAlignment(Pos.CENTER);
        totalBox.setPadding(new Insets(10));
        totalBox.setStyle("-fx-background-color: #ecf0f1;");

        Label labelTotalIncasari = new Label();
        labelTotalIncasari.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        Button btnRefresh = new Button("Reincarca");
        btnRefresh.setOnAction(e -> loadIstoricGlobal(labelTotalIncasari));

        totalBox.getChildren().addAll(labelTotalIncasari, btnRefresh);

        tab.getChildren().addAll(title, tableIstoric, totalBox);

        // Load data
        loadIstoricGlobal(labelTotalIncasari);

        return tab;
    }

    private void loadIstoricGlobal(Label labelTotal) {
        List<Comanda> istoric = comandaService.getIstoricGlobal();
        tableIstoric.setItems(FXCollections.observableArrayList(istoric));

        double totalIncasari = comandaService.getIncasariTotale();
        labelTotal.setText(String.format("Total Incasari Restaurant: %.2f RON", totalIncasari));
    }

    private void logout() {
        authService.logout();
        LoginView loginView = new LoginView(stage);
        loginView.show();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

