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
import javafx.stage.Stage;
import org.example.laandrei.Produs;
import org.example.laandrei.model.*;
import org.example.laandrei.service.AuthService;
import org.example.laandrei.service.ComandaService;
import org.example.laandrei.service.ServiceContainer;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * View pentru modul Ospatar (WAITER).
 * CERINTE:
 * - Selector mese vizual
 * - Tabel produse + cos split
 * - Aplicare oferte automate
 * - Finalizare comanda
 * - Istoric personal
 */
public class WaiterView {

    private final Stage stage;
    private final ServiceContainer services;
    private final AuthService authService;
    private final ComandaService comandaService;

    private User currentUser;
    private Masa masaSelectata;
    private Comanda comandaCurenta;

    private TableView<Produs> tableProduse;
    private ObservableList<Produs> produseList;
    private TableView<ComandaItem> tableCos;
    private ObservableList<ComandaItem> cosItems;

    private Label labelSubtotal;
    private Label labelReduceri;
    private Label labelTotal;
    private Label labelMasaSelectata;

    public WaiterView(Stage stage) {
        this.stage = stage;
        this.services = ServiceContainer.getInstance();
        this.authService = services.getAuthService();
        this.comandaService = services.getComandaService();
        this.currentUser = authService.getCurrentUser();
    }

    public void show() {
        // Daca nu e selectata masa, arata selector mese
        if (masaSelectata == null) {
            showSelectorMese();
        } else {
            showEcranComanda();
        }
    }

    /**
     * CERINTA: 0.10p - Gestiune vizuala a meselor
     */
    private void showSelectorMese() {
        BorderPane root = new BorderPane();

        // Header
        VBox header = createHeader("Selecteaza Masa", true);
        root.setTop(header);

        // Grid cu mese
        GridPane gridMese = new GridPane();
        gridMese.setPadding(new Insets(30));
        gridMese.setHgap(20);
        gridMese.setVgap(20);
        gridMese.setAlignment(Pos.CENTER);

        List<Masa> mese = services.getMasaRepository().findAll();

        int col = 0;
        int row = 0;
        for (Masa masa : mese) {
            Button btnMasa = new Button("Masa " + masa.getNumarMasa() + "\n" +
                                        masa.getCapacitate() + " pers.\n" +
                                        masa.getStatus().toString());
            btnMasa.setPrefSize(150, 120);

            // Culoare in functie de status
            if (masa.getStatus() == StatusMasa.LIBERA) {
                btnMasa.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
            } else {
                btnMasa.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
            }

            btnMasa.setOnAction(e -> selecteazaMasa(masa));

            gridMese.add(btnMasa, col, row);

            col++;
            if (col > 4) {
                col = 0;
                row++;
            }
        }

        root.setCenter(gridMese);

        Scene scene = new Scene(root, 1200, 800);
        stage.setTitle("Restaurant La Andrei - Selecteaza Masa");
        stage.setScene(scene);
        stage.show();
    }

    private void selecteazaMasa(Masa masa) {
        this.masaSelectata = masa;

        // Creeaza comanda noua
        this.comandaCurenta = comandaService.createComanda(currentUser, masa);
        this.cosItems = FXCollections.observableArrayList();

        showEcranComanda();
    }

    /**
     * CERINTA: 0.60p - Procesarea Comenzii
     */
    private void showEcranComanda() {
        BorderPane root = new BorderPane();

        // Header
        VBox header = createHeaderComanda();
        root.setTop(header);

        // Center: Tabel produse
        tableProduse = createTableProduse();

        // Right: Split panel (Detalii sus + Cos jos)
        VBox rightPanel = createSplitPanel();

        root.setCenter(tableProduse);
        root.setRight(rightPanel);

        // Load produse
        loadProduse();

        Scene scene = new Scene(root, 1400, 800);
        stage.setTitle("Restaurant La Andrei - Comanda Masa " + masaSelectata.getNumarMasa());
        stage.setScene(scene);
        stage.show();
    }

    private VBox createHeader(String title, boolean showLogout) {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #e74c3c;");

        HBox titleBox = new HBox(20);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label labelTitle = new Label(title);
        labelTitle.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        labelTitle.setStyle("-fx-text-fill: white;");

        Label labelUser = new Label("Ospatar: " + currentUser.getFullName());
        labelUser.setFont(Font.font("Arial", 14));
        labelUser.setStyle("-fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        if (showLogout) {
            Button btnLogout = new Button("Logout");
            btnLogout.setStyle("-fx-background-color: white; -fx-text-fill: #e74c3c;");
            btnLogout.setOnAction(e -> logout());
            titleBox.getChildren().addAll(labelTitle, spacer, labelUser, btnLogout);
        } else {
            titleBox.getChildren().addAll(labelTitle, spacer, labelUser);
        }

        header.getChildren().add(titleBox);
        return header;
    }

    private VBox createHeaderComanda() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #e74c3c;");

        HBox titleBox = new HBox(20);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label labelTitle = new Label("Comanda Noua");
        labelTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        labelTitle.setStyle("-fx-text-fill: white;");

        labelMasaSelectata = new Label("Masa " + masaSelectata.getNumarMasa() +
                                      " (" + masaSelectata.getCapacitate() + " pers.)");
        labelMasaSelectata.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        labelMasaSelectata.setStyle("-fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnIstoric = new Button("Istoric");
        btnIstoric.setStyle("-fx-background-color: white; -fx-text-fill: #e74c3c;");
        btnIstoric.setOnAction(e -> showIstoric());

        Button btnSchimbaMasa = new Button("Schimba Masa");
        btnSchimbaMasa.setStyle("-fx-background-color: white; -fx-text-fill: #e74c3c;");
        btnSchimbaMasa.setOnAction(e -> {
            masaSelectata = null;
            comandaCurenta = null;
            showSelectorMese();
        });

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: white; -fx-text-fill: #e74c3c;");
        btnLogout.setOnAction(e -> logout());

        titleBox.getChildren().addAll(labelTitle, labelMasaSelectata, spacer,
                                       btnIstoric, btnSchimbaMasa, btnLogout);

        header.getChildren().add(titleBox);
        return header;
    }

    private TableView<Produs> createTableProduse() {
        TableView<Produs> table = new TableView<>();
        table.setPlaceholder(new Label("Nu exista produse"));

        TableColumn<Produs, String> colNume = new TableColumn<>("Nume");
        colNume.setCellValueFactory(new PropertyValueFactory<>("nume"));
        colNume.setPrefWidth(250);

        TableColumn<Produs, Double> colPret = new TableColumn<>("Pret (RON)");
        colPret.setCellValueFactory(new PropertyValueFactory<>("pret"));
        colPret.setPrefWidth(100);

        TableColumn<Produs, String> colCategorie = new TableColumn<>("Categorie");
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colCategorie.setPrefWidth(120);

        TableColumn<Produs, Void> colActiune = new TableColumn<>("Actiune");
        colActiune.setPrefWidth(100);
        colActiune.setCellFactory(param -> new TableCell<>() {
            private final Button btnAdd = new Button("Adauga");

            {
                btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
                btnAdd.setOnAction(e -> {
                    Produs produs = getTableView().getItems().get(getIndex());
                    adaugaInCos(produs);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnAdd);
            }
        });

        table.getColumns().addAll(colNume, colPret, colCategorie, colActiune);

        return table;
    }

    /**
     * CERINTA: Split panel - Detalii sus + Cos jos
     */
    private VBox createSplitPanel() {
        VBox panel = new VBox(10);
        panel.setPrefWidth(450);
        panel.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-width: 0 0 0 2;");

        // Detalii produs (sus) - read-only
        VBox detaliiPanel = createDetaliiPanel();

        // Separator
        Separator sep = new Separator();

        // Cos (jos) - editable
        VBox cosPanel = createCosPanel();

        panel.getChildren().addAll(detaliiPanel, sep, cosPanel);

        return panel;
    }

    private VBox createDetaliiPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));

        Label title = new Label("Detalii Produs");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        Label infoDetalii = new Label("Selecteaza un produs din tabel pentru a vedea detaliile.");
        infoDetalii.setWrapText(true);
        infoDetalii.setStyle("-fx-text-fill: #7f8c8d;");

        panel.getChildren().addAll(title, infoDetalii);
        panel.setPrefHeight(150);

        // Listener pentru selectie produs
        tableProduse.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                infoDetalii.setText(String.format(
                    "Nume: %s\nPret: %.2f RON\nCategorie: %s\nGramaj/Volum: %s",
                    newVal.getNume(), newVal.getPret(), newVal.getCategorie(), newVal.getGramajVolum()
                ));
            }
        });

        return panel;
    }

    /**
     * CERINTA: Cos cu produse + cantitati + stergere + calcul total cu oferte
     */
    private VBox createCosPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        VBox.setVgrow(panel, Priority.ALWAYS);

        Label title = new Label("Cos Comanda");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Tabel cos
        tableCos = new TableView<>();
        tableCos.setItems(cosItems);
        tableCos.setPlaceholder(new Label("Cosul este gol"));
        VBox.setVgrow(tableCos, Priority.ALWAYS);

        TableColumn<ComandaItem, String> colNume = new TableColumn<>("Produs");
        colNume.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getProdus().getNume()));
        colNume.setPrefWidth(150);

        TableColumn<ComandaItem, Integer> colCantitate = new TableColumn<>("Cant.");
        colCantitate.setCellValueFactory(new PropertyValueFactory<>("cantitate"));
        colCantitate.setPrefWidth(50);

        TableColumn<ComandaItem, Double> colPretUnitar = new TableColumn<>("Pret");
        colPretUnitar.setCellValueFactory(new PropertyValueFactory<>("pretUnitar"));
        colPretUnitar.setPrefWidth(60);

        TableColumn<ComandaItem, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleDoubleProperty(
                cellData.getValue().getPretUnitar() * cellData.getValue().getCantitate()
            ).asObject());
        colTotal.setPrefWidth(70);

        TableColumn<ComandaItem, Void> colActiuni = new TableColumn<>("Actiuni");
        colActiuni.setPrefWidth(100);
        colActiuni.setCellFactory(param -> new TableCell<>() {
            private final HBox buttons = new HBox(5);
            private final Button btnMinus = new Button("-");
            private final Button btnPlus = new Button("+");
            private final Button btnDelete = new Button("X");

            {
                btnMinus.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
                btnPlus.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
                btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

                btnMinus.setOnAction(e -> {
                    ComandaItem item = getTableView().getItems().get(getIndex());
                    modificaCantitate(item, -1);
                });

                btnPlus.setOnAction(e -> {
                    ComandaItem item = getTableView().getItems().get(getIndex());
                    modificaCantitate(item, 1);
                });

                btnDelete.setOnAction(e -> {
                    ComandaItem item = getTableView().getItems().get(getIndex());
                    stergeItem(item);
                });

                buttons.getChildren().addAll(btnMinus, btnPlus, btnDelete);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });

        tableCos.getColumns().addAll(colNume, colCantitate, colPretUnitar, colTotal, colActiuni);

        // Totaluri
        VBox totalBox = new VBox(5);
        totalBox.setPadding(new Insets(10));
        totalBox.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-width: 1;");

        labelSubtotal = new Label("Subtotal: 0.00 RON");
        labelReduceri = new Label("Reduceri: 0.00 RON");
        labelReduceri.setStyle("-fx-text-fill: #27ae60;");

        Separator sepTotal = new Separator();

        labelTotal = new Label("TOTAL: 0.00 RON");
        labelTotal.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        totalBox.getChildren().addAll(labelSubtotal, labelReduceri, sepTotal, labelTotal);

        // Butoane
        HBox buttonsBox = new HBox(10);
        buttonsBox.setAlignment(Pos.CENTER);

        Button btnAnuleaza = new Button("Anuleaza Comanda");
        btnAnuleaza.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        btnAnuleaza.setOnAction(e -> anuleazaComanda());

        Button btnFinalizeaza = new Button("Finalizeaza Comanda");
        btnFinalizeaza.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnFinalizeaza.setOnAction(e -> finalizeazaComanda());

        buttonsBox.getChildren().addAll(btnAnuleaza, btnFinalizeaza);

        panel.getChildren().addAll(title, tableCos, totalBox, buttonsBox);

        return panel;
    }

    private void loadProduse() {
        List<Produs> produse = services.getProdusRepository().findAll();
        produseList = FXCollections.observableArrayList(produse);
        tableProduse.setItems(produseList);
    }

    /**
     * CERINTA: 0.20p - Motor de Oferte
     * Aplicare automate oferte (serviciul OfertaService e gata!)
     */
    private void adaugaInCos(Produs produs) {
        // Verifica daca produsul exista deja in cos
        ComandaItem existing = cosItems.stream()
            .filter(item -> item.getProdus().getId().equals(produs.getId()))
            .findFirst()
            .orElse(null);

        if (existing != null) {
            existing.setCantitate(existing.getCantitate() + 1);
        } else {
            ComandaItem newItem = new ComandaItem(produs, 1);
            comandaCurenta.addItem(newItem);
            cosItems.add(newItem);
        }

        recalculeazaTotaluri();
    }

    private void modificaCantitate(ComandaItem item, int delta) {
        int cantitateNoua = item.getCantitate() + delta;

        if (cantitateNoua <= 0) {
            stergeItem(item);
        } else {
            item.setCantitate(cantitateNoua);
            recalculeazaTotaluri();
        }
    }

    private void stergeItem(ComandaItem item) {
        comandaCurenta.removeItem(item);
        cosItems.remove(item);
        recalculeazaTotaluri();
    }

    /**
     * Recalculeaza totaluri cu aplicare AUTOMATA oferte
     */
    private void recalculeazaTotaluri() {
        comandaService.recalculeazaComanda(comandaCurenta);

        labelSubtotal.setText(String.format("Subtotal: %.2f RON", comandaCurenta.getSubtotal()));
        labelReduceri.setText(String.format("Reduceri: -%.2f RON", comandaCurenta.getTotalReduceri()));
        labelTotal.setText(String.format("TOTAL: %.2f RON", comandaCurenta.getTotal()));

        tableCos.refresh();
    }

    private void finalizeazaComanda() {
        if (cosItems.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Atentie", "Cosul este gol!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare");
        confirm.setHeaderText("Finalizare Comanda");
        confirm.setContentText(String.format(
            "Finalizeaza comanda pentru Masa %d?\nTotal: %.2f RON",
            masaSelectata.getNumarMasa(), comandaCurenta.getTotal()
        ));

        if (confirm.showAndWait().get() == ButtonType.OK) {
            comandaService.finalizeazaComanda(comandaCurenta);

            showAlert(Alert.AlertType.INFORMATION, "Succes",
                "Comanda a fost finalizata!\nMasa a fost eliberata.");

            masaSelectata = null;
            comandaCurenta = null;
            showSelectorMese();
        }
    }

    private void anuleazaComanda() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmare");
        confirm.setHeaderText("Anulare Comanda");
        confirm.setContentText("Sigur anulezi comanda?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            // Elibereaza masa fara salvare
            masaSelectata.setStatus(StatusMasa.LIBERA);
            services.getMasaRepository().save(masaSelectata);

            masaSelectata = null;
            comandaCurenta = null;
            showSelectorMese();
        }
    }

    /**
     * CERINTA: 0.10p - Istoric personal
     */
    private void showIstoric() {
        Stage istoricStage = new Stage();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        Label title = new Label("Istoricul Meu - " + currentUser.getFullName());
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        TableView<Comanda> tableIstoric = new TableView<>();

        TableColumn<Comanda, Long> colId = new TableColumn<>("Nr.");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Comanda, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getDataComanda()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        colData.setPrefWidth(120);

        TableColumn<Comanda, Integer> colMasa = new TableColumn<>("Masa");
        colMasa.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleIntegerProperty(
                cellData.getValue().getMasa().getNumarMasa()).asObject());
        colMasa.setPrefWidth(60);

        TableColumn<Comanda, Double> colTotal = new TableColumn<>("Total (RON)");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setPrefWidth(100);

        TableColumn<Comanda, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getStatus().toString()));
        colTotal.setPrefWidth(100);

        tableIstoric.getColumns().addAll(colId, colData, colMasa, colTotal, colStatus);

        List<Comanda> istoric = comandaService.getIstoricByUser(currentUser);
        tableIstoric.setItems(FXCollections.observableArrayList(istoric));

        Label labelTotalIncasari = new Label(String.format(
            "Total incasari: %.2f RON",
            comandaService.getIncasariByUser(currentUser)
        ));
        labelTotalIncasari.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Button btnInchide = new Button("Inchide");
        btnInchide.setOnAction(e -> istoricStage.close());

        VBox bottom = new VBox(10, labelTotalIncasari, btnInchide);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(10));

        root.setTop(title);
        root.setCenter(tableIstoric);
        root.setBottom(bottom);

        Scene scene = new Scene(root, 700, 500);
        istoricStage.setTitle("Istoric Comenzi");
        istoricStage.setScene(scene);
        istoricStage.show();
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

