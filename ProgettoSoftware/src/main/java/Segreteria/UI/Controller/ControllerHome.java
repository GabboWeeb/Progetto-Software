/**
 * @file ControllerHome.java
 * @brief Controller MVC per la schermata principale (Home) dell'applicazione.
 *
 * @details Coordina la vista Home con i servizi GestioneDocente, GestioneAula
 * e GestionePrenotazione, gestendo la pulizia delle prenotazioni scadute,
 * il caricamento e la ricerca delle prenotazioni attualmente in corso,
 * l'aggiornamento dei contatori nei label della dashboard e la navigazione
 * verso le viste o l'inserimento rapido di docenti, aule e prenotazioni.
 *
 * @invariant gestoreDocenti != null
 * @invariant gestoreAule != null
 * @invariant gestorePrenotazioni != null
 *
 * @date Dicembre 05, 2026
 * @version 1.6
 */
package Segreteria.UI.Controller;

import Segreteria.Model.Aula;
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
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;

public class ControllerHome implements Initializable {

    private final GestioneDocente gestoreDocenti;
    private final GestioneAula gestoreAule;
    private final GestionePrenotazione gestorePrenotazioni;

    private ObservableList<Prenotazione> listaPrenotazioniInCorso;
    private FilteredList<Prenotazione> listaFiltrata;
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
    private Label lblNumeroPrenotazioniOggi;
    @FXML
    private Label lblAuleLibereOggiOra;
    @FXML
    private Button btnAddPrenotazione;
    @FXML
    private Button btnAddAula;
    @FXML
    private Button btnAddDocente;
    @FXML
    private TableView<Prenotazione> tableViewPrenotazioniInCorso;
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

    @FunctionalInterface
    private interface AzionePostCaricamentoController {
        void esegui(Object controller);
    }

    // --- Costruttori ---

    /**
     * @brief Costruttore di default per il caricamento tramite FXMLLoader.
     *
     * @post this.gestoreDocenti != null && this.gestoreAule != null && this.gestorePrenotazioni != null
     */
    public ControllerHome() {
        this.gestoreDocenti = new GestioneDocente();
        this.gestoreAule = new GestioneAula();
        this.gestorePrenotazioni = new GestionePrenotazione(
                gestoreDocenti::getPerEmail,
                gestoreAule::getPerCodice
        );
    }

    /**
     * @brief Costruttore della classe ControllerHome con servizi iniettati.
     *
     * @pre gd != null
     * @pre ga != null
     * @pre gp != null
     * @post this.gestoreDocenti == gd && this.gestoreAule == ga && this.gestorePrenotazioni == gp
     *
     * @param[in] gd Servizio per la gestione dei docenti.
     * @param[in] ga Servizio per la gestione delle aule.
     * @param[in] gp Servizio per la gestione delle prenotazioni.
     */
    public ControllerHome(GestioneDocente gd, GestioneAula ga, GestionePrenotazione gp) {
        if (gd == null || ga == null || gp == null) {
            throw new IllegalArgumentException("I servizi di dominio non possono essere nulli.");
        }
        this.gestoreDocenti = gd;
        this.gestoreAule = ga;
        this.gestorePrenotazioni = gp;
    }

    // --- Inizializzazione e Caricamento ---

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        listaPrenotazioniInCorso = FXCollections.observableArrayList();
        listaFiltrata = new FilteredList<>(listaPrenotazioniInCorso, p -> true);

        if (tableViewPrenotazioniInCorso != null) {
            SortedList<Prenotazione> listaOrdinata = new SortedList<>(listaFiltrata);
            listaOrdinata.comparatorProperty().bind(tableViewPrenotazioniInCorso.comparatorProperty());
            tableViewPrenotazioniInCorso.setItems(listaOrdinata);
            tableViewPrenotazioniInCorso.setEditable(false);

            colId.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getCodice()));
            colTipoAttivita.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getTipoAttivita()));
            colDenominazione.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getDenominazione()));
            colDocente.setCellValueFactory(r -> new SimpleStringProperty(formattaDocente(r.getValue())));
            colAula.setCellValueFactory(r -> new SimpleStringProperty(formattaAula(r.getValue())));
            colData.setCellValueFactory(r -> new SimpleStringProperty(
                    r.getValue().getData() != null ? r.getValue().getData().toString() : ""));
            colOraInizio.setCellValueFactory(r -> new SimpleStringProperty(
                    r.getValue().getOraInizio() != null ? r.getValue().getOraInizio().toString() : ""));
            colOraFine.setCellValueFactory(r -> new SimpleStringProperty(
                    r.getValue().getOraFine() != null ? r.getValue().getOraFine().toString() : ""));
            colRicorrente.setCellValueFactory(r -> new SimpleStringProperty(
                    r.getValue().isRicorrente() ? "Sì" : "No"));

            if (colActions != null) {
                colActions.setCellFactory(param -> new TableCell<Prenotazione, String>() {
                    private final Button btnApri = new Button("Dettagli");

                    {
                        setAlignment(Pos.CENTER);
                        btnApri.getStyleClass().add("button-action");
                        btnApri.setOnAction(event -> {
                            int idx = getIndex();
                            if (idx < 0 || idx >= getTableView().getItems().size()) {
                                return;
                            }
                            cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml",
                                    "Gestione Prenotazioni", null);
                        });
                    }

                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                            setGraphic(null);
                            return;
                        }
                        setGraphic(btnApri);
                    }
                });
            }
        }

        if (searchField != null) {
            searchField.setPromptText("Cerca per codice, attività, denominazione, docente, aula o data...");
            searchField.textProperty().addListener((obs, vecchio, nuovo) -> applicaFiltroRicerca(nuovo));
        }

        avvia();

        if (lblDateTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE dd MMMM yyyy HH:mm", Locale.ITALIAN);
            lblDateTime.setText(LocalDateTime.now().format(formatter));

            clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
                LocalDateTime adesso = LocalDateTime.now();
                lblDateTime.setText(adesso.format(formatter));
                List<Prenotazione> inCorsoOra = recuperaPrenotazioniInCorso(adesso);
                aggiornaContatoriLabel(adesso, inCorsoOra);
                sincronizzaPrenotazioniInCorso(adesso, inCorsoOra);
            }));
            clockTimeline.setCycleCount(Timeline.INDEFINITE);
            clockTimeline.play();
        }
    }

    /**
     * @brief Avvia l'aggiornamento iniziale della dashboard Home.
     *
     * @details Esegue la pulizia delle prenotazioni scadute e aggiorna la tabella
     * delle prenotazioni in corso e i contatori nei label.
     *
     * @post Le prenotazioni scadute sono rimosse, la tabella in corso e i contatori sono aggiornati.
     */
    public void avvia() {
        eseguiPuliziaScadute();
        caricaPrenotazioniInCorso();
    }

    /**
     * @brief Esegue la rimozione delle prenotazioni scadute senza interrompere la vista in caso di assenza o errori.
     *
     * @post Le prenotazioni scadute sono rimosse ove possibile senza mostrare alert bloccanti.
     */
    public void eseguiPuliziaScadute() {
        try {
            gestorePrenotazioni.pulisciPrenotazioniScadute();
        } catch (RuntimeException ignored) {
        }
    }

    /**
     * @brief Carica esclusivamente le prenotazioni letteralmente in corso nel momento attuale
     * e aggiorna i contatori dei label della dashboard.
     *
     * @post La tabella delle prenotazioni in corso e i label statistici riflettono lo stato attuale.
     */
    public void caricaPrenotazioniInCorso() {
        LocalDateTime adesso = LocalDateTime.now();
        List<Prenotazione> inCorso = recuperaPrenotazioniInCorso(adesso);

        if (listaPrenotazioniInCorso != null) {
            listaPrenotazioniInCorso.setAll(inCorso);
        }
        aggiornaContatoriLabel(adesso, inCorso);
        if (tableViewPrenotazioniInCorso != null) {
            tableViewPrenotazioniInCorso.refresh();
        }
    }

    // --- Navigazione e Ricerca ---

    /**
     * @brief Filtra le prenotazioni in corso in base al testo digitato nella barra di ricerca.
     *
     * @param[in] event Evento generato dalla digitazione nel campo di ricerca.
     */
    @FXML
    public void cercaInCorso(KeyEvent event) {
        applicaFiltroRicerca(searchField != null ? searchField.getText() : "");
    }

    /**
     * @brief Apre la vista dedicata alla gestione completa dei docenti.
     */
    @FXML
    public void apriGestioneDocenti(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Docenti.fxml", "Gestione Docenti", null);
    }

    /**
     * @brief Apre la vista dedicata alla gestione completa delle aule.
     */
    @FXML
    public void apriGestioneAule(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Aule.fxml", "Gestione Aule", null);
    }

    /**
     * @brief Apre la vista dedicata alla gestione completa delle prenotazioni.
     */
    @FXML
    public void apriGestionePrenotazioni(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml", "Gestione Prenotazioni", null);
    }

    /**
     * @brief Apre la vista Docenti avviando subito l'inserimento di un nuovo docente.
     */
    @FXML
    public void apriNuovoDocente(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Docenti.fxml", "Gestione Docenti",
                controller -> ((ControllerDocente) controller).avviaInserimentoDocente());
    }

    /**
     * @brief Apre la vista Aule avviando subito l'inserimento di una nuova aula.
     */
    @FXML
    public void apriNuovaAula(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Aule.fxml", "Gestione Aule",
                controller -> ((ControllerAula) controller).avviaInserimentoAula());
    }

    /**
     * @brief Apre la vista Prenotazioni avviando subito l'inserimento di una nuova prenotazione.
     */
    @FXML
    public void apriNuovaPrenotazione(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml", "Gestione Prenotazioni",
                controller -> ((ControllerPrenotazione) controller).avviaInserimentoPrenotazione());
    }

    private void cambiaVista(ActionEvent event, String fxmlPath, String nomeVista,
                             AzionePostCaricamentoController azioneController) {
        try {
            if (clockTimeline != null) {
                clockTimeline.stop();
            }
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                mostraAlert(Alert.AlertType.ERROR, "File FXML non trovato",
                        "Risorsa non trovata nel classpath: " + fxmlPath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            Object controller = loader.getController();

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);

            if (azioneController != null && controller != null) {
                Platform.runLater(() -> azioneController.esegui(controller));
            }
        } catch (IOException | RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore di navigazione",
                    "Impossibile aprire la vista " + nomeVista + ": " + e.getMessage());
        }
    }

    private void applicaFiltroRicerca(String testo) {
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);
        if (listaFiltrata == null) {
            return;
        }
        listaFiltrata.setPredicate(p -> {
            if (filtro.isEmpty()) {
                return true;
            }
            return contiene(p.getCodice(), filtro)
                    || contiene(p.getTipoAttivita(), filtro)
                    || contiene(p.getDenominazione(), filtro)
                    || contiene(formattaDocente(p), filtro)
                    || contiene(formattaAula(p), filtro)
                    || contiene(p.getData() != null ? p.getData().toString() : "", filtro);
        });
    }

    // --- Contatori, Stato Attivo e Helper ---

    private List<Prenotazione> recuperaPrenotazioniInCorso(LocalDateTime momento) {
        try {
            List<Prenotazione> attive = gestorePrenotazioni.cercaInCorso(
                    searchField != null ? searchField.getText() : "");
            if (attive == null || attive.isEmpty()) {
                return Collections.emptyList();
            }
            return attive.stream()
                    .filter(p -> p != null && isPrenotazioneInCorso(p, momento))
                    .collect(Collectors.toList());
        } catch (RuntimeException e) {
            return Collections.emptyList();
        }
    }

    private void sincronizzaPrenotazioniInCorso(LocalDateTime momento, List<Prenotazione> aggiornate) {
        if (listaPrenotazioniInCorso == null) {
            return;
        }
        if (!listaPrenotazioniInCorso.equals(aggiornate)) {
            listaPrenotazioniInCorso.setAll(aggiornate);
            if (tableViewPrenotazioniInCorso != null) {
                tableViewPrenotazioniInCorso.refresh();
            }
        }
    }

    /**
     * Aggiorna i label della Home:
     * - lblNumeroPrenotazioniOggi: numero di prenotazioni attive oggi
     * - lblAuleLibereOggiOra: aule attualmente libere rispetto alle prenotazioni in corso in questo momento
     */
    private void aggiornaContatoriLabel(LocalDateTime momento, List<Prenotazione> prenotazioniInCorso) {
        try {
            LocalDate oggi = momento.toLocalDate();

            if (lblNumeroPrenotazioniOggi != null) {
                long prenotazioniOggi = contaPrenotazioniOggi(oggi);
                lblNumeroPrenotazioniOggi.setText(String.valueOf(prenotazioniOggi));
            }

            if (lblAuleLibereOggiOra != null) {
                List<Aula> tutteAule = gestoreAule.getTutti();
                if (tutteAule == null || tutteAule.isEmpty()) {
                    lblAuleLibereOggiOra.setText("0 / 0");
                } else {
                    Set<String> codiciAuleOccupateOra = (prenotazioniInCorso == null)
                            ? Collections.emptySet()
                            : prenotazioniInCorso.stream()
                                    .filter(p -> p != null && p.getAula() != null && p.getAula().getCodice() != null)
                                    .map(p -> p.getAula().getCodice().trim().toUpperCase(Locale.ROOT))
                                    .collect(Collectors.toSet());

                    long auleLibere = tutteAule.stream()
                            .filter(a -> a != null && a.getCodice() != null
                                    && !codiciAuleOccupateOra.contains(a.getCodice().trim().toUpperCase(Locale.ROOT)))
                            .count();

                    lblAuleLibereOggiOra.setText(auleLibere + " / " + tutteAule.size());
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private long contaPrenotazioniOggi(LocalDate oggi) {
        if (oggi == null || oggi.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return 0;
        }
        List<Prenotazione> tutte = gestorePrenotazioni.getTutti();
        if (tutte == null || tutte.isEmpty()) {
            return 0;
        }
        return tutte.stream()
                .filter(p -> p != null && p.getData() != null && isPrenotazioneAttivaNelGiorno(p, oggi))
                .count();
    }

    private boolean isPrenotazioneAttivaNelGiorno(Prenotazione p, LocalDate giorno) {
        if (giorno == null || giorno.getDayOfWeek() == DayOfWeek.SUNDAY || p.getData() == null) {
            return false;
        }
        if (!p.isRicorrente()) {
            return p.getData().equals(giorno);
        }
        return !giorno.isBefore(p.getData()) && p.getData().getDayOfWeek() == giorno.getDayOfWeek();
    }

    private boolean isPrenotazioneInCorso(Prenotazione p, LocalDateTime momento) {
        LocalDate giorno = momento.toLocalDate();
        LocalTime ora = momento.toLocalTime();

        if (!isPrenotazioneAttivaNelGiorno(p, giorno)) {
            return false;
        }
        if (p.getOraInizio() == null || p.getOraFine() == null) {
            return false;
        }
        return !ora.isBefore(p.getOraInizio()) && ora.isBefore(p.getOraFine());
    }

    private String formattaDocente(Prenotazione p) {
        if (p == null || p.getDocente() == null) {
            return "";
        }
        return p.getDocente().getCognome() + " " + p.getDocente().getNome()
                + " (" + p.getDocente().getEmail() + ")";
    }

    private String formattaAula(Prenotazione p) {
        if (p == null || p.getAula() == null) {
            return "";
        }
        return p.getAula().getCodice();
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
}