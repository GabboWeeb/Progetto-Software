package com.mycompany.progettosoftware;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Stage;

//gabbomans
/**
 * File unico di prova: costruisce tutta la schermata nel codice
 * e carica /style.css (da src/main/resources).
 */
public class MainFX extends Application {

    @Override
    public void start(Stage stage) {

        // ---------- barra laterale ----------
        Label titolo = new Label("Segreteria");
        titolo.getStyleClass().add("sidebar-title");
        
        titolo.setGraphic(iconaCappello());
        titolo.setGraphicTextGap(8);
        
        VBox sidebar = new VBox(
                titolo,
                voceMenu("Home", true),
                voceMenu("Prenotazioni", false),
                voceMenu("Aule", false),
                voceMenu("Docenti", false),
                voceMenu("Report", false));
        sidebar.getStyleClass().add("sidebar");

        // ---------- ricerca e data ----------
        TextField ricerca = new TextField();
        ricerca.setPromptText("Cerca aula, docente o corso");
        ricerca.getStyleClass().add("search-field");
        HBox.setHgrow(ricerca, Priority.ALWAYS);

        Label data = new Label("Mer 18 novembre 2026");
        data.getStyleClass().add("date-label");

        HBox barraRicerca = new HBox(12, ricerca, data);
        barraRicerca.setAlignment(Pos.CENTER_LEFT);

        // ---------- riquadri ----------
        HBox riquadri = new HBox(10,
                riquadro("Prenotazioni oggi", "18", false),
                riquadro("Aule libere ora", "5 / 12", false),
                riquadro("Docenti attivi", "34", false),
                riquadro("Conflitti", "2", true));

        // ---------- pulsanti ----------
        HBox pulsanti = new HBox(8,
                pulsante("+ Aggiungi prenotazione"),
                pulsante("+ Aggiungi aula"),
                pulsante("+ Aggiungi docente"));

        // ---------- tabella (righe = array di stringhe) ----------
        TableView<String[]> tabella = new TableView<String[]>();
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.getColumns().add(colonna("Orario", 0));
        tabella.getColumns().add(colonna("Aula", 1));
        tabella.getColumns().add(colonna("Docente", 2));
        tabella.getColumns().add(colonna("Corso", 3));
        tabella.getColumns().add(colonnaStato());

        tabella.setItems(FXCollections.observableArrayList(
                new String[]{"08:30 - 10:30", "A1", "Rossi M.", "Informatica 3A", "Confermata"},
                new String[]{"10:30 - 12:30", "Lab 2", "Bianchi L.", "Reti 4B", "Conflitto"},
                new String[]{"14:00 - 16:00", "B3", "Verdi A.", "Matematica 2C", "In attesa"}));
        VBox.setVgrow(tabella, Priority.ALWAYS);

        // ---------- zona centrale ----------
        VBox centro = new VBox(barraRicerca, riquadri, pulsanti, tabella);
        centro.getStyleClass().add("content");

        BorderPane root = new BorderPane();
        root.setLeft(sidebar);
        root.setCenter(centro);

        Scene scene = new Scene(root, 1000, 650);

        java.net.URL css = getClass().getResource("/style.css");
        if (css == null) {
            System.out.println("ATTENZIONE: /style.css non trovato in src/main/resources");
        } else {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Segreteria");
        stage.setScene(scene);
        stage.show();
    }

    // ---------- metodi di supporto ----------

    private Button voceMenu(String testo, boolean attiva) {
        Button b = new Button(testo);
        b.setMaxWidth(Double.MAX_VALUE);
        b.getStyleClass().add("sidebar-button");
        if (attiva) {
            b.getStyleClass().add("active");
        }
        return b;
    }
    
    ///////////////////////////////////////////
    private Group iconaCappello() {
        SVGPath p = new SVGPath();
        p.setContent("M22 9l-10 -4l-10 4l10 4l10 -4v6 "
                        + "M6 10.6v5.4a6 3 0 0 0 12 0v-5.4");
        p.setFill(null);
        p.setStroke(Color.web("#f2f1ec"));
        p.setStrokeWidth(2);
        p.setStrokeLineCap(StrokeLineCap.ROUND);
        p.setStrokeLineJoin(StrokeLineJoin.ROUND);

        Group g = new Group(p);
        g.setScaleX(1.0);
        g.setScaleY(1.0);
        return g;
    }
    //////////////////////////////////////////
    
    private VBox riquadro(String etichetta, String valore, boolean pericolo) {
        Label l = new Label(etichetta);
        l.getStyleClass().add("metric-label");
        Label v = new Label(valore);
        v.getStyleClass().add("metric-value");
        if (pericolo) {
            v.getStyleClass().add("danger");
        }
        VBox box = new VBox(l, v);
        box.getStyleClass().add("metric-card");
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private Button pulsante(String testo) {
        Button b = new Button(testo);
        b.getStyleClass().add("action-button");
        return b;
    }

    private TableColumn<String[], String> colonna(String nome, final int indice) {
        TableColumn<String[], String> c = new TableColumn<String[], String>(nome);
        c.setCellValueFactory(cella -> new SimpleStringProperty(cella.getValue()[indice]));
        return c;
    }

    private TableColumn<String[], String> colonnaStato() {
        TableColumn<String[], String> c = colonna("Stato", 4);
        c.setCellFactory(col -> new TableCell<String[], String>() {
            @Override
            protected void updateItem(String stato, boolean vuota) {
                super.updateItem(stato, vuota);
                if (vuota || stato == null) {
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(stato);
                badge.getStyleClass().add("badge");
                if ("Confermata".equals(stato)) {
                    badge.getStyleClass().add("badge-success");
                } else if ("Conflitto".equals(stato)) {
                    badge.getStyleClass().add("badge-danger");
                } else {
                    badge.getStyleClass().add("badge-warning");
                }
                setGraphic(badge);
            }
        });
        return c;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
