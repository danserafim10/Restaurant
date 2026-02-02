package org.example.laandrei.view;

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
import org.example.laandrei.Bautura;
import org.example.laandrei.Mancare;
import org.example.laandrei.Produs;
import org.example.laandrei.service.ProdusFilterService;
import org.example.laandrei.service.ServiceContainer;

import java.util.List;
import java.util.Optional;

/**
 * View pentru modul Client (Guest).
 * CERINȚE: Filtrare cu Streams + Căutare cu Optional.
 */
public class GuestView {

    private final Stage stage;
    private final ServiceContainer services;
    private final ProdusFilterService filterService;

    private TableView<Produs> tableProduse;
    private ObservableList<Produs> produseList;
    private List<Produs> produseOriginale;

    // Controale filtrare
    private TextField searchField;
    private ComboBox<String> comboTip;
    private ComboBox<String> comboCategorie;
    private CheckBox checkVegetarian;
    private Slider sliderPretMin;
    private Slider sliderPretMax;
    private Label labelPretMin;
    private Label labelPretMax;

    // Panou detalii
    private Label labelNumeDetalii;
    private Label labelPretDetalii;
    private Label labelCategorieDetalii;
    private Label labelGramajDetalii;
    private TextArea textDescriere;

    public GuestView(Stage stage) {
        this.stage = stage;
        this.services = ServiceContainer.getInstance();
        this.filterService = services.getProdusFilterService();
    }

    public void show() {
        BorderPane root = new BorderPane();

        // Top - Header + Filtre
        VBox top = new VBox();
        top.getChildren().addAll(createHeader(), createFilterPanel());
        root.setTop(top);

        // Center - Tabel produse
        tableProduse = createTableProduse();
        root.setCenter(tableProduse);

        // Right - Panou detalii
        VBox detaliiPanel = createDetaliiPanel();
        root.setRight(detaliiPanel);

        // Încărcare date
        loadProduse();

        Scene scene = new Scene(root, 1200, 700);
        stage.setTitle("Restaurant La Andrei - Meniu (Mod Client)");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #3498db;");

        HBox titleBox = new HBox(20);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Meniul Nostru");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnBack = new Button("← Înapoi la Login");
        btnBack.setStyle("-fx-background-color: white; -fx-text-fill: #3498db; -fx-font-weight: bold;");
        btnBack.setOnAction(e -> {
            LoginView loginView = new LoginView(stage);
            loginView.show();
        });

        titleBox.getChildren().addAll(title, spacer, btnBack);
        header.getChildren().add(titleBox);

        return header;
    }

    /**
     * Creare panou filtre (CERINȚĂ: Streams API).
     */
    private VBox createFilterPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #ecf0f1;");

        Label labelFiltre = new Label("Cautare si Filtrare");
        labelFiltre.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Căutare (CERINȚĂ: Optional)
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        Label labelSearch = new Label("Căutare:");
        labelSearch.setPrefWidth(80);
        searchField = new TextField();
        searchField.setPromptText("Introduceți numele produsului...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> aplicaFiltre());
        searchBox.getChildren().addAll(labelSearch, searchField);

        // Filtre
        GridPane gridFiltre = new GridPane();
        gridFiltre.setHgap(15);
        gridFiltre.setVgap(10);

        // Tip produs
        Label labelTip = new Label("Tip:");
        comboTip = new ComboBox<>();
        comboTip.getItems().addAll("TOATE", "MANCARE", "BAUTURA");
        comboTip.setValue("TOATE");
        comboTip.setPrefWidth(150);
        comboTip.setOnAction(e -> aplicaFiltre());
        gridFiltre.add(labelTip, 0, 0);
        gridFiltre.add(comboTip, 1, 0);

        // Categorie
        Label labelCat = new Label("Categorie:");
        comboCategorie = new ComboBox<>();
        comboCategorie.setPrefWidth(150);
        comboCategorie.setOnAction(e -> aplicaFiltre());
        gridFiltre.add(labelCat, 2, 0);
        gridFiltre.add(comboCategorie, 3, 0);

        // Checkbox Vegetarian (pe linia 1)
        checkVegetarian = new CheckBox("Doar vegetariene");
        checkVegetarian.setOnAction(e -> aplicaFiltre());
        gridFiltre.add(checkVegetarian, 0, 1, 2, 1);

        // Interval preț
        Label labelPret = new Label("Interval Pret (RON):");
        gridFiltre.add(labelPret, 0, 2);

        HBox sliderBox = new HBox(10);
        sliderBox.setAlignment(Pos.CENTER_LEFT);

        labelPretMin = new Label("0");
        sliderPretMin = new Slider(0, 100, 0);
        sliderPretMin.setPrefWidth(150);
        sliderPretMin.valueProperty().addListener((obs, oldVal, newVal) -> {
            labelPretMin.setText(String.format("%.0f", newVal.doubleValue()));
            aplicaFiltre();
        });

        labelPretMax = new Label("100");
        sliderPretMax = new Slider(0, 100, 100);
        sliderPretMax.setPrefWidth(150);
        sliderPretMax.valueProperty().addListener((obs, oldVal, newVal) -> {
            labelPretMax.setText(String.format("%.0f", newVal.doubleValue()));
            aplicaFiltre();
        });

        sliderBox.getChildren().addAll(
            new Label("Min:"), labelPretMin, sliderPretMin,
            new Label("Max:"), labelPretMax, sliderPretMax
        );
        gridFiltre.add(sliderBox, 1, 2, 3, 1);

        // Buton reset
        Button btnReset = new Button("Reset Filtre");
        btnReset.setOnAction(e -> resetFiltre());

        panel.getChildren().addAll(labelFiltre, searchBox, gridFiltre, btnReset);
        return panel;
    }

    /**
     * Creare tabel produse.
     */
    private TableView<Produs> createTableProduse() {
        TableView<Produs> table = new TableView<>();
        table.setPlaceholder(new Label("Nu există produse disponibile"));

        TableColumn<Produs, String> colNume = new TableColumn<>("Nume Produs");
        colNume.setCellValueFactory(new PropertyValueFactory<>("nume"));
        colNume.setPrefWidth(250);

        TableColumn<Produs, Double> colPret = new TableColumn<>("Preț (RON)");
        colPret.setCellValueFactory(new PropertyValueFactory<>("pret"));
        colPret.setPrefWidth(100);

        TableColumn<Produs, String> colCategorie = new TableColumn<>("Categorie");
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colCategorie.setPrefWidth(150);

        TableColumn<Produs, String> colGramaj = new TableColumn<>("Gramaj/Volum");
        colGramaj.setCellValueFactory(new PropertyValueFactory<>("gramajVolum"));
        colGramaj.setPrefWidth(120);

        TableColumn<Produs, String> colTip = new TableColumn<>("Tip");
        colTip.setCellValueFactory(cellData -> {
            String tip = cellData.getValue() instanceof Mancare ? "Mâncare" : "Băutură";
            return new javafx.beans.property.SimpleStringProperty(tip);
        });
        colTip.setPrefWidth(100);

        table.getColumns().addAll(colNume, colPret, colCategorie, colGramaj, colTip);

        // Listener pentru selecție
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afiseazaDetalii(newVal);
            }
        });

        return table;
    }

    /**
     * Creare panou detalii produs.
     */
    private VBox createDetaliiPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 0 0 0 1;");

        Label title = new Label("Detalii Produs");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        labelNumeDetalii = new Label("-");
        labelNumeDetalii.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        labelNumeDetalii.setWrapText(true);

        labelPretDetalii = new Label("Preț: -");
        labelPretDetalii.setFont(Font.font("Arial", 14));
        labelPretDetalii.setStyle("-fx-text-fill: #e74c3c;");

        labelCategorieDetalii = new Label("Categorie: -");
        labelGramajDetalii = new Label("Gramaj/Volum: -");

        Separator sep = new Separator();

        Label labelDesc = new Label("Descriere:");
        labelDesc.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        textDescriere = new TextArea();
        textDescriere.setEditable(false);
        textDescriere.setWrapText(true);
        textDescriere.setPrefHeight(150);
        textDescriere.setText("Selectati un produs din lista pentru a vedea detaliile.");

        Label infoLabel = new Label("Pentru comenzi, rugam contactati un ospatar.");
        infoLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        infoLabel.setWrapText(true);

        panel.getChildren().addAll(
            title, labelNumeDetalii, labelPretDetalii,
            labelCategorieDetalii, labelGramajDetalii,
            sep, labelDesc, textDescriere, infoLabel
        );

        return panel;
    }

    /**
     * Încarcă produse din baza de date.
     */
    private void loadProduse() {
        produseOriginale = services.getProdusRepository().findAll();
        produseList = FXCollections.observableArrayList(produseOriginale);
        tableProduse.setItems(produseList);

        // Populează combo categorii
        List<String> categorii = filterService.getCategoriiUnice(produseOriginale);
        comboCategorie.getItems().add("TOATE");
        comboCategorie.getItems().addAll(categorii);
        comboCategorie.setValue("TOATE");
    }

    /**
     * Aplică filtre folosind Streams API (CERINȚĂ).
     */
    private void aplicaFiltre() {
        String searchTerm = searchField.getText();
        String tip = comboTip.getValue();
        String categorie = comboCategorie.getValue();
        double pretMin = sliderPretMin.getValue();
        double pretMax = sliderPretMax.getValue();
        boolean sameaVegetarian = checkVegetarian.isSelected();

        List<Produs> filtered = produseOriginale;

        // Căutare după nume (CERINȚĂ: Optional)
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            filtered = filterService.cautaToateDupaNume(filtered, searchTerm);
        }

        // Filtrare vegetarian
        if (sameaVegetarian) {
            filtered = filterService.filtreazaVegetarian(filtered);
        }

        // Filtrare complexă cu Streams (CERINȚĂ)
        filtered = filterService.filtreazaProduse(filtered, tip,
            categorie.equals("TOATE") ? null : categorie,
            pretMin, pretMax);

        produseList.setAll(filtered);
    }

    /**
     * Reset filtre.
     */
    private void resetFiltre() {
        searchField.clear();
        comboTip.setValue("TOATE");
        comboCategorie.setValue("TOATE");
        checkVegetarian.setSelected(false);
        sliderPretMin.setValue(0);
        sliderPretMax.setValue(100);
        produseList.setAll(produseOriginale);
    }

    /**
     * Afișează detalii produs selectat.
     */
    private void afiseazaDetalii(Produs produs) {
        labelNumeDetalii.setText(produs.getNume());
        labelPretDetalii.setText(String.format("Preț: %.2f RON", produs.getPret()));
        labelCategorieDetalii.setText("Categorie: " + produs.getCategorie());
        labelGramajDetalii.setText("Gramaj/Volum: " + produs.getGramajVolum());

        // Descriere generată
        StringBuilder desc = new StringBuilder();
        desc.append("Produs: ").append(produs.getNume()).append("\n\n");
        desc.append("Tip: ").append(produs instanceof Mancare ? "Mâncare" : "Băutură").append("\n");
        desc.append("Categorie: ").append(produs.getCategorie()).append("\n");
        desc.append("Preț: ").append(String.format("%.2f RON", produs.getPret())).append("\n");
        desc.append("Cantitate: ").append(produs.getGramajVolum()).append("\n\n");

        if (produs instanceof Mancare) {
            desc.append("Delicios preparat cu ingrediente proaspete!");
        } else {
            desc.append("Băutură răcoritoare pentru o experiență completă!");
        }

        textDescriere.setText(desc.toString());
    }
}

