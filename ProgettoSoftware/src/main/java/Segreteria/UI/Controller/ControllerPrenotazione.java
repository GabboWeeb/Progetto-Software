/**
 * @file ControllerPrenotazione.java
 * @brief Controller MVC per la gestione delle prenotazioni.
 *
 * @details Coordina le interazioni tra la vista Prenotazioni e i servizi
 * GestionePrenotazione, GestioneDocente e GestioneAula, gestendo caricamento,
 * pulizia delle prenotazioni scadute, ricerca, inserimento ed eliminazione.
 *
 * @invariant gestorePrenotazioni != null
 * @invariant gestoreDocenti != null
 * @invariant gestoreAule != null
 *
 * @date Dicembre 09, 2026
 * @version 1.3
 */
package Segreteria.UI.Controller;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import Segreteria.Service.GestioneAula;
import Segreteria.Service.GestioneDocente;
import Segreteria.Service.GestionePrenotazione;
import java.io.IOException;
import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.Callback;
import javafx.util.Duration;
import javafx.util.StringConverter;
import javafx.util.converter.DefaultStringConverter;

public class ControllerPrenotazione implements Initializable {

    private static final LocalTime ORA_APERTURA = LocalTime.of(8, 30);
    private static final LocalTime ORA_CHIUSURA = LocalTime.of(18, 30);
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("H:mm");

    private final GestioneDocente gestoreDocenti;
    private final GestioneAula gestoreAule;
    private final GestionePrenotazione gestorePrenotazioni;

    private Prenotazione rigaNuova = null;
    private String bozzaTipoAttivita = "";
    private String bozzaDenominazione = "";
    private Docente bozzaDocente = null;
    private Aula bozzaAula = null;
    private String bozzaData = "";       // formato YYYY-MM-DD
    private String bozzaOraInizio = "";  // formato HH:mm
    private String bozzaOraFine = "";    // formato HH:mm
    private boolean bozzaRicorrente = false;

    private ObservableList<Prenotazione> listaPrenotazioni;
    private FilteredList<Prenotazione> listaFiltrata;
    private ObservableList<Docente> elencoDocenti;
    private ObservableList<Aula> elencoAule;
    private Timeline clockTimeline;

    @FXML
    private Button btnHome;
    @FXML
    private Button btnPrenotazioni;
    @FXML
    private Button btnAule;
    @FXML
    private Button btnDocenti;
    @FXML
    private TextField searchField;
    @FXML
    private Label lblDateTime;
    @FXML
    private Button btnAddPrenotazione;
    @FXML
    private TableView<Prenotazione> tableViewPrenotazioni;
    @FXML
    private TableColumn<Prenotazione, String> colId;
    @FXML
    private TableColumn<Prenotazione, String> colTipoAttivita;
    @FXML
    private TableColumn<Prenotazione, String> colDenominazione;
    @FXML
    private TableColumn<Prenotazione, String> colDocente;
    @FXML
    private TableColumn<Prenotazione, String> colAula;
    @FXML
    private TableColumn<Prenotazione, String> colData;
    @FXML
    private TableColumn<Prenotazione, String> colOraInizio;
    @FXML
    private TableColumn<Prenotazione, String> colOraFine;
    @FXML
    private TableColumn<Prenotazione, String> colRicorrente;
    @FXML
    private TableColumn<Prenotazione, String> colActions;

    public ControllerPrenotazione() {
        this.gestoreDocenti = new GestioneDocente();
        this.gestoreAule = new GestioneAula();
        this.gestorePrenotazioni = new GestionePrenotazione(
                gestoreDocenti::getPerEmail,
                gestoreAule::getPerCodice
        );
    }

    public void caricaPrenotazioni() {
        resetBozza();
        listaPrenotazioni.setAll(gestorePrenotazioni.getTutti());
        tableViewPrenotazioni.refresh();
    }

    public void eliminaPrenotazione(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return;
        }

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);
        conferma.setContentText("Vuoi davvero eliminare la prenotazione \"" + codice + "\"?");

        Optional<ButtonType> esito = conferma.showAndWait();
        if (esito.isPresent() && esito.get() == ButtonType.OK) {
            try {
                if (gestorePrenotazioni.rimuovi(codice)) {
                    caricaPrenotazioni();
                } else {
                    mostraAlert(Alert.AlertType.WARNING, "Prenotazione non trovata",
                            "Impossibile trovare la prenotazione \"" + codice + "\".");
                }
            } catch (RuntimeException e) {
                mostraAlert(Alert.AlertType.ERROR, "Errore eliminazione", e.getMessage());
            }
        }
    }

    public void annullaOperazione() {
        if (rigaNuova != null) {
            listaPrenotazioni.remove(rigaNuova);
            resetBozza();
            tableViewPrenotazioni.edit(-1, null);
        }
    }

    private void resetBozza() {
        rigaNuova = null;
        bozzaTipoAttivita = "";
        bozzaDenominazione = "";
        bozzaDocente = null;
        bozzaAula = null;
        bozzaData = "";
        bozzaOraInizio = "";
        bozzaOraFine = "";
        bozzaRicorrente = false;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        listaPrenotazioni = FXCollections.observableArrayList();
        listaFiltrata = new FilteredList<>(listaPrenotazioni, p -> true);
        SortedList<Prenotazione> listaOrdinata = new SortedList<>(listaFiltrata);
        listaOrdinata.comparatorProperty().bind(tableViewPrenotazioni.comparatorProperty());
        tableViewPrenotazioni.setItems(listaOrdinata);

        colId.setEditable(false);

        elencoDocenti = FXCollections.observableArrayList();
        elencoAule = FXCollections.observableArrayList();

        if (searchField != null) {
            searchField.setPromptText("Cerca per codice, attività, denominazione, docente, aula o data...");
            searchField.textProperty().addListener((obs, vecchio, nuovo) -> applicaFiltroRicerca(nuovo));
        }

        // Annulla la riga in bozza premendo ESC anche quando il focus è sulla tabella
        tableViewPrenotazioni.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE && rigaNuova != null) {
                e.consume();
                annullaOperazione();
            }
        });

        // 1. Configurazione Colonne (le righe salvate NON sono modificabili)
        tableViewPrenotazioni.setEditable(true);

        colId.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? "Automatico" : r.getValue().getCodice()));

        colTipoAttivita.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaTipoAttivita : r.getValue().getTipoAttivita()));

        colDenominazione.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaDenominazione : r.getValue().getDenominazione()));

        colDocente.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? formattaDocente(bozzaDocente) : formattaDocente(r.getValue().getDocente())));

        colAula.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? formattaAula(bozzaAula) : formattaAula(r.getValue().getAula())));

        colData.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaData : r.getValue().getData().toString()));

        colOraInizio.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaOraInizio : r.getValue().getOraInizio().toString()));

        colOraFine.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaOraFine : r.getValue().getOraFine().toString()));

        colRicorrente.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova
                        ? (bozzaRicorrente ? "Sì" : "No")
                        : (r.getValue().isRicorrente() ? "Sì" : "No")));

        // Tendina per Docente (solo sulla nuova riga)
        colDocente.setCellFactory(col -> new TableCell<Prenotazione, String>() {
            private final ComboBox<Docente> comboDocente = new ComboBox<>(elencoDocenti);
            private boolean aggiornando = false;

            {
                comboDocente.getStyleClass().add("combo-prenotazione");
                comboDocente.setMaxWidth(Double.MAX_VALUE);
                comboDocente.setPromptText("Seleziona docente");
                comboDocente.setConverter(new StringConverter<Docente>() {
                    @Override
                    public String toString(Docente d) {
                        return formattaDocente(d);
                    }

                    @Override
                    public Docente fromString(String s) {
                        return null;
                    }
                });
                comboDocente.setOnAction(e -> {
                    if (!aggiornando) {
                        bozzaDocente = comboDocente.getValue();
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Prenotazione p = (Prenotazione) getTableRow().getItem();
                if (p == rigaNuova) {
                    aggiornando = true;
                    comboDocente.setValue(bozzaDocente);
                    aggiornando = false;
                    setText(null);
                    setGraphic(comboDocente);
                } else {
                    setGraphic(null);
                    setText(item);
                }
            }
        });

        // Tendina per Aula (solo sulla nuova riga)
        colAula.setCellFactory(col -> new TableCell<Prenotazione, String>() {
            private final ComboBox<Aula> comboAula = new ComboBox<>(elencoAule);
            private boolean aggiornando = false;

            {
                comboAula.getStyleClass().add("combo-prenotazione");
                comboAula.setMaxWidth(Double.MAX_VALUE);
                comboAula.setPromptText("Seleziona aula");
                comboAula.setConverter(new StringConverter<Aula>() {
                    @Override
                    public String toString(Aula a) {
                        return formattaAula(a);
                    }

                    @Override
                    public Aula fromString(String s) {
                        return null;
                    }
                });
                comboAula.setOnAction(e -> {
                    if (!aggiornando) {
                        bozzaAula = comboAula.getValue();
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Prenotazione p = (Prenotazione) getTableRow().getItem();
                if (p == rigaNuova) {
                    aggiornando = true;
                    comboAula.setValue(bozzaAula);
                    aggiornando = false;
                    setText(null);
                    setGraphic(comboAula);
                } else {
                    setGraphic(null);
                    setText(item);
                }
            }
        });

        // CheckBox per Ricorrente (solo sulla nuova riga)
        colRicorrente.setCellFactory(col -> new TableCell<Prenotazione, String>() {
            private final CheckBox chkRicorrente = new CheckBox();
            private boolean aggiornando = false;

            {
                setAlignment(Pos.CENTER);
                chkRicorrente.setOnAction(e -> {
                    if (!aggiornando) {
                        bozzaRicorrente = chkRicorrente.isSelected();
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Prenotazione p = (Prenotazione) getTableRow().getItem();
                if (p == rigaNuova) {
                    aggiornando = true;
                    chkRicorrente.setSelected(bozzaRicorrente);
                    aggiornando = false;
                    setText(null);
                    setGraphic(chkRicorrente);
                } else {
                    setGraphic(null);
                    setText(item);
                }
            }
        });

        // Celle di testo editabili SOLO sulla nuova riga
        Callback<TableColumn<Prenotazione, String>, TableCell<Prenotazione, String>> cellFactorySoloInserimento =
            col -> {
                TextFieldTableCell<Prenotazione, String> cell =
                    new TextFieldTableCell<Prenotazione, String>(new DefaultStringConverter()) {
                        @Override
                        public void startEdit() {
                            Prenotazione p = getTableRow() != null ? (Prenotazione) getTableRow().getItem() : null;
                            if (p != null && p == rigaNuova) {
                                super.startEdit();
                                if (getGraphic() instanceof TextField) {
                                    TextField textField = (TextField) getGraphic();
                                    textField.setMaxWidth(Double.MAX_VALUE);
                                    textField.prefWidthProperty().bind(this.widthProperty());

                                    textField.setOnAction(e -> {
                                        e.consume();
                                        int riga = getIndex();
                                        String testo = pulisci(textField.getText());
                                        commitEdit(testo);

                                        if (col == colTipoAttivita) {
                                            Platform.runLater(() -> tableViewPrenotazioni.edit(riga, colDenominazione));
                                        } else if (col == colDenominazione) {
                                            Platform.runLater(() -> tableViewPrenotazioni.edit(riga, colData));
                                        } else if (col == colData) {
                                            Platform.runLater(() -> tableViewPrenotazioni.edit(riga, colOraInizio));
                                        } else if (col == colOraInizio) {
                                            Platform.runLater(() -> tableViewPrenotazioni.edit(riga, colOraFine));
                                        } else if (col == colOraFine) {
                                            Platform.runLater(ControllerPrenotazione.this::confermaNuovaPrenotazione);
                                        }
                                    });

                                    if (textField.getUserData() == null) {
                                        textField.setUserData(true);

                                        textField.focusedProperty().addListener((obs, eraAttivo, oraAttivo) -> {
                                            if (!oraAttivo && isEditing()) {
                                                String testo = pulisci(textField.getText());
                                                salvaBozzaTesto(col, testo);
                                                cancelEdit();
                                            }
                                        });

                                        textField.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                                            if (e.getCode() == KeyCode.ESCAPE) {
                                                e.consume();
                                                cancelEdit();
                                                annullaOperazione();
                                            }
                                        });
                                    }
                                }
                            }
                        }

                        @Override
                        public void cancelEdit() {
                            super.cancelEdit();
                            Prenotazione p = getTableRow() != null ? (Prenotazione) getTableRow().getItem() : null;
                            if (p == rigaNuova) {
                                if (col == colTipoAttivita) setText(bozzaTipoAttivita);
                                else if (col == colDenominazione) setText(bozzaDenominazione);
                                else if (col == colData) setText(bozzaData);
                                else if (col == colOraInizio) setText(bozzaOraInizio);
                                else if (col == colOraFine) setText(bozzaOraFine);
                            }
                        }
                    };

                cell.setOnMouseClicked(e -> {
                    if (!cell.isEmpty() && !cell.isEditing() && cell.getTableRow() != null) {
                        Prenotazione p = (Prenotazione) cell.getTableRow().getItem();
                        if (p == rigaNuova) {
                            tableViewPrenotazioni.edit(cell.getIndex(), col);
                        }
                    }
                });

                return cell;
            };

        colTipoAttivita.setCellFactory(cellFactorySoloInserimento);
        colDenominazione.setCellFactory(cellFactorySoloInserimento);
        colData.setCellFactory(cellFactorySoloInserimento);
        colOraInizio.setCellFactory(cellFactorySoloInserimento);
        colOraFine.setCellFactory(cellFactorySoloInserimento);

        colTipoAttivita.setOnEditCommit(e -> {
            if (e.getRowValue() == rigaNuova) bozzaTipoAttivita = pulisci(e.getNewValue());
        });
        colDenominazione.setOnEditCommit(e -> {
            if (e.getRowValue() == rigaNuova) bozzaDenominazione = pulisci(e.getNewValue());
        });
        colData.setOnEditCommit(e -> {
            if (e.getRowValue() == rigaNuova) bozzaData = pulisci(e.getNewValue());
        });
        colOraInizio.setOnEditCommit(e -> {
            if (e.getRowValue() == rigaNuova) bozzaOraInizio = pulisci(e.getNewValue());
        });
        colOraFine.setOnEditCommit(e -> {
            if (e.getRowValue() == rigaNuova) bozzaOraFine = pulisci(e.getNewValue());
        });

        // 2. Colonna Azioni: "Salva" sulla nuova riga, "Elimina" su quelle salvate
        colActions.setCellFactory(param -> new TableCell<Prenotazione, String>() {
            private final Button btnSave = new Button("Salva");
            private final Button btnRemove = new Button("Elimina");

            {
                setAlignment(Pos.CENTER);
                btnRemove.getStyleClass().add("button-action_remove");
                btnSave.getStyleClass().add("button-action_add");

                btnSave.setOnAction(event -> {
                    tableViewPrenotazioni.edit(-1, null);
                    confermaNuovaPrenotazione();
                });

                btnRemove.setOnAction(event -> {
                    int idx = getIndex();
                    if (idx < 0 || idx >= getTableView().getItems().size()) {
                        return;
                    }
                    Prenotazione p = getTableView().getItems().get(idx);
                    tableViewPrenotazioni.edit(-1, null);
                    eliminaPrenotazione(p.getCodice());
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                Prenotazione p = (Prenotazione) getTableRow().getItem();
                setGraphic(p == rigaNuova ? btnSave : btnRemove);
            }
        });

        // 3. Caricamento dati (dopo aver configurato tutte le colonne)
        try {
            elencoDocenti.setAll(gestoreDocenti.getTutti());
            elencoAule.setAll(gestoreAule.getTutti());
            gestorePrenotazioni.pulisciPrenotazioniScadute();
            caricaPrenotazioni();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore caricamento",
                    "Impossibile caricare i dati salvati: " + e.getMessage());
        }

        // 4. Orologio di Sistema
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE dd MMMM yyyy HH:mm", Locale.ITALIAN);
        lblDateTime.setText(LocalDateTime.now().format(formatter));

        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event ->
                lblDateTime.setText(LocalDateTime.now().format(formatter))
        ));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
        clockTimeline.play();
    }

    @FXML
    private void apriGestioneHome(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Home.fxml", "Gestione Home");
    }

    @FXML
    private void apriGestioneAule(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Aule.fxml", "Gestione Aule");
    }

    @FXML
    private void apriGestioneDocenti(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Docenti.fxml", "Gestione Docenti");
    }

    private void cambiaVista(ActionEvent event, String fxmlPath, String nomeVista) {
        try {
            if (clockTimeline != null) {
                clockTimeline.stop();
            }
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);
        } catch (IOException | NullPointerException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore di navigazione",
                    "Impossibile aprire la vista " + nomeVista + ": " + e.getMessage());
        }
    }

    @FXML
    private void cercaPrenotazioni(KeyEvent event) {
        applicaFiltroRicerca(searchField != null ? searchField.getText() : "");
    }

    private void applicaFiltroRicerca(String testo) {
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);

        listaFiltrata.setPredicate(p -> {
            if (filtro.isEmpty() || p == rigaNuova) {
                return true;
            }
            return contiene(p.getCodice(), filtro)
                    || contiene(p.getTipoAttivita(), filtro)
                    || contiene(p.getDenominazione(), filtro)
                    || contiene(formattaDocente(p.getDocente()), filtro)
                    || contiene(formattaAula(p.getAula()), filtro)
                    || contiene(p.getAula().getNome(), filtro)
                    || contiene(p.getData().toString(), filtro);
        });
    }

    @FXML
    void aggiungiPrenotazione(ActionEvent event) {
        if (searchField != null && searchField.getText() != null && !searchField.getText().isEmpty()) {
            searchField.clear();
            listaFiltrata.setPredicate(p -> true);
        }

        if (rigaNuova != null) {
            int indiceCorrente = tableViewPrenotazioni.getItems().indexOf(rigaNuova);
            if (indiceCorrente >= 0) {
                tableViewPrenotazioni.getSelectionModel().select(indiceCorrente);
                Platform.runLater(() -> tableViewPrenotazioni.edit(indiceCorrente, colTipoAttivita));
            }
            return;
        }

        elencoDocenti.setAll(gestoreDocenti.getTutti());
        elencoAule.setAll(gestoreAule.getTutti());

        if (elencoDocenti.isEmpty() || elencoAule.isEmpty()) {
            mostraAlert(Alert.AlertType.WARNING, "Dati mancanti",
                    "Per creare una prenotazione devi prima inserire almeno un docente e un'aula.");
            return;
        }

        bozzaTipoAttivita = "";
        bozzaDenominazione = "";
        bozzaDocente = null;
        bozzaAula = null;

        LocalDate dataDefault = LocalDate.now();
        if (!LocalTime.now().isBefore(ORA_CHIUSURA)) {
            dataDefault = dataDefault.plusDays(1);
        }
        if (dataDefault.getDayOfWeek() == DayOfWeek.SUNDAY) {
            dataDefault = dataDefault.plusDays(1);
        }
        bozzaData = dataDefault.toString();

        bozzaOraInizio = "08:30";
        bozzaOraFine = "18:30";
        bozzaRicorrente = false;

        rigaNuova = new Prenotazione(
                "Bozza",
                "-",
                "-",
                elencoDocenti.get(0),
                elencoAule.get(0),
                dataDefault,
                ORA_APERTURA,
                ORA_CHIUSURA,
                false
        );
        listaPrenotazioni.add(rigaNuova);

        int ultimoIndice = tableViewPrenotazioni.getItems().indexOf(rigaNuova);
        tableViewPrenotazioni.getSelectionModel().select(ultimoIndice);
        tableViewPrenotazioni.scrollTo(ultimoIndice);

        Platform.runLater(() -> {
            tableViewPrenotazioni.requestFocus();
            tableViewPrenotazioni.edit(ultimoIndice, colTipoAttivita);
        });
    }

    private void confermaNuovaPrenotazione() {
        if (rigaNuova == null) {
            return;
        }

        if (bozzaTipoAttivita.isEmpty() || bozzaDenominazione.isEmpty()
                || bozzaDocente == null || bozzaAula == null
                || bozzaData.isEmpty() || bozzaOraInizio.isEmpty() || bozzaOraFine.isEmpty()) {
            mostraAlert(Alert.AlertType.WARNING, "Campi mancanti",
                    "Compila Tipo Attività, Denominazione, Data, Ora Inizio, Ora Fine e seleziona Docente e Aula dalle tendine (oppure premi ESC per annullare).");
            return;
        }

        try {
            LocalDate data = LocalDate.parse(bozzaData);
            LocalTime oraInizio = parseOra(bozzaOraInizio);
            LocalTime oraFine = parseOra(bozzaOraFine);

            if (data.isBefore(LocalDate.now())) {
                mostraAlert(Alert.AlertType.WARNING, "Data non valida",
                        "Non è possibile inserire una prenotazione con data precedente a oggi.");
                return;
            }

            if (data.getDayOfWeek() == DayOfWeek.SUNDAY) {
                mostraAlert(Alert.AlertType.WARNING, "Giorno non consentito",
                        "Non è possibile inserire prenotazioni di domenica.");
                return;
            }

            if (!oraInizio.isBefore(oraFine)) {
                mostraAlert(Alert.AlertType.WARNING, "Orario non valido",
                        "L'orario di inizio deve precedere l'orario di fine.");
                return;
            }

            if (oraInizio.isBefore(ORA_APERTURA) || oraFine.isAfter(ORA_CHIUSURA)) {
                mostraAlert(Alert.AlertType.WARNING, "Fascia oraria non consentita",
                        "Le prenotazioni sono consentite solo tra le 08:30 e le 18:30.");
                return;
            }

            if (!bozzaRicorrente && !LocalDateTime.of(data, oraFine).isAfter(LocalDateTime.now())) {
                mostraAlert(Alert.AlertType.WARNING, "Prenotazione già scaduta",
                        "Non è possibile inserire una prenotazione singola con data e ora di fine già trascorse.");
                return;
            }

            Prenotazione nuova = gestorePrenotazioni.validaEStandardizza(
                    bozzaDenominazione,
                    bozzaTipoAttivita,
                    bozzaDocente,
                    bozzaAula,
                    data,
                    oraInizio,
                    oraFine,
                    bozzaRicorrente
            );

            boolean docenteLibero = gestorePrenotazioni.docenteDisponibile(
                    bozzaDocente.getEmail(), data, oraInizio, oraFine, bozzaRicorrente);
            boolean aulaLibera = gestorePrenotazioni.aulaDisponibile(
                    bozzaAula.getCodice(), data, oraInizio, oraFine, bozzaRicorrente);

            if (!docenteLibero && !aulaLibera) {
                mostraAlert(Alert.AlertType.ERROR, "Conflitto di prenotazione",
                        "Sia il docente sia l'aula selezionati risultano già occupati nella fascia indicata.");
                return;
            }
            if (!docenteLibero) {
                mostraAlert(Alert.AlertType.ERROR, "Docente non disponibile",
                        "Il docente selezionato ha già una prenotazione nella fascia indicata.");
                return;
            }
            if (!aulaLibera) {
                mostraAlert(Alert.AlertType.ERROR, "Aula non disponibile",
                        "L'aula selezionata è già occupata nella fascia indicata.");
                return;
            }

            if (!gestorePrenotazioni.aggiungi(nuova)) {
                mostraAlert(Alert.AlertType.ERROR, "Prenotazione non valida",
                        "Impossibile registrare la prenotazione.");
                return;
            }

            tableViewPrenotazioni.edit(-1, null);
            caricaPrenotazioni();
        } catch (DateTimeParseException e) {
            mostraAlert(Alert.AlertType.WARNING, "Formato data/ora non valido",
                    "Usa YYYY-MM-DD per la data (es. 2026-12-15) e HH:mm per gli orari (es. 09:00).");
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Dati non validi", e.getMessage());
        }
    }

    private void salvaBozzaTesto(TableColumn<Prenotazione, String> col, String testo) {
        if (col == colTipoAttivita) bozzaTipoAttivita = testo;
        else if (col == colDenominazione) bozzaDenominazione = testo;
        else if (col == colData) bozzaData = testo;
        else if (col == colOraInizio) bozzaOraInizio = testo;
        else if (col == colOraFine) bozzaOraFine = testo;
    }

    private String pulisci(String valore) {
        return valore != null ? valore.trim() : "";
    }

    private String formattaDocente(Docente d) {
        if (d == null) return "";
        return d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")";
    }

    private String formattaAula(Aula a) {
        if (a == null) return "";
        return a.getCodice();
    }

    private boolean contiene(String campo, String filtro) {
        return campo != null && campo.toLowerCase(Locale.ROOT).contains(filtro);
    }

    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    private LocalTime parseOra(String testo) {
        String normalizzato = testo.trim().replace('.', ':');
        return LocalTime.parse(normalizzato, FORMATO_ORA);
    }
}