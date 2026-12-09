/**
 * @file ControllerHome.java
 * @brief Controller MVC per la schermata principale (Home) dell'applicazione.
 *
 * @details Coordina la vista Home con i servizi GestioneDocente, GestioneAula
 * e GestionePrenotazione, gestendo la pulizia delle prenotazioni scadute,
 * il caricamento e la ricerca delle prenotazioni attualmente in corso,
 * l'aggiornamento delle statistiche e la navigazione verso le viste o
 * l'inserimento rapido di docenti, aule e prenotazioni.
 *
 * @invariant gestoreDocenti != null
 * @invariant gestoreAule != null
 * @invariant gestorePrenotazioni != null
 *
 * @date Dicembre 05, 2026
 * @version 1.2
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
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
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

    /**
     * @brief Avvia l'aggiornamento iniziale della dashboard Home.
     *
     * @details Esegue la pulizia delle prenotazioni scadute e aggiorna la tabella
     * delle prenotazioni in corso e le card statistiche.
     *
     * @post Le prenotazioni scadute sono rimosse, la tabella in corso e i contatori sono aggiornati.
     */
    public void avvia() {
        eseguiPuliziaScadute();
        caricaPrenotazioniInCorso();
    }

    /**
     * @brief Esegue la rimozione delle prenotazioni scadute e aggiorna la persistenza.
     *
     * @post Nessuna prenotazione scaduta è presente nell'archivio in memoria e su file.
     */
    public void eseguiPuliziaScadute() {
        gestorePrenotazioni.pulisciPrenotazioniScadute();
    }

    /**
     * @brief Carica esclusivamente le prenotazioni letteralmente in corso nel momento attuale.
     *
     * @post La tabella delle prenotazioni in corso riflette solo le prenotazioni attive nell'istante corrente.
     */
    public void caricaPrenotazioniInCorso() {
        LocalDateTime adesso = LocalDateTime.now();

        List<Prenotazione> inCorso = gestorePrenotazioni.getTutti().stream()
                .filter(p -> p != null && isPrenotazioneInCorso(p, adesso))
                .collect(Collectors.toList());

        listaPrenotazioniInCorso.setAll(inCorso);
        aggiornaStatistiche(adesso.toLocalDate(), adesso.toLocalTime());
        if (tableViewPrenotazioniInCorso != null) {
            tableViewPrenotazioniInCorso.refresh();
        }
    }

    /**
     * @brief Filtra le prenotazioni in corso in base al testo digitato nella barra di ricerca.
     *
     * @param[in] event Evento generato dalla digitazione nel campo di ricerca.
     */
    @FXML
    public void cercaInCorso(KeyEvent event) {
        applicaFiltroRicerca(searchField != null ? searchField.getText() : "");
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
                controller -> ((ControllerDocente) controller).initialize(null, null));
    }

    /**
     * @brief Apre la vista Aule avviando subito l'inserimento di una nuova aula.
     */
    @FXML
    public void apriNuovaAula(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Aule.fxml", "Gestione Aule",
                controller -> ((ControllerAula) controller).aggiungiAula(new ActionEvent()));
    }

    /**
     * @brief Apre la vista Prenotazioni avviando subito l'inserimento di una nuova prenotazione.
     */
    @FXML
    public void apriNuovaPrenotazione(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml", "Gestione Prenotazioni",
                controller -> ((ControllerPrenotazione) controller).aggiungiPrenotazione(new ActionEvent()));
    }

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
            searchField.textProperty().addListener((obs, vecchio, nuovo) -> applicaFiltroRicerca(nuovo));
        }

        try {
            avvia();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore caricamento",
                    "Impossibile caricare i dati della dashboard: " + e.getMessage());
        }

        if (lblDateTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE dd MMMM yyyy HH:mm", Locale.ITALIAN);
            lblDateTime.setText(LocalDateTime.now().format(formatter));

            clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
                LocalDateTime adesso = LocalDateTime.now();
                lblDateTime.setText(adesso.format(formatter));
                aggiornaStatistiche(adesso.toLocalDate(), adesso.toLocalTime());
                sincronizzaPrenotazioniInCorso(adesso);
            }));
            clockTimeline.setCycleCount(Timeline.INDEFINITE);
            clockTimeline.play();
        }
    }

    @FunctionalInterface
    private interface AzionePostCaricamentoController {
        void esegui(Object controller);
    }

    private void cambiaVista(ActionEvent event, String fxmlPath, String nomeVista,
                             AzionePostCaricamentoController azioneController) {
        try {
            if (clockTimeline != null) {
                clockTimeline.stop();
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Object controller = loader.getController();

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);

            if (azioneController != null && controller != null) {
                Platform.runLater(() -> azioneController.esegui(controller));
            }
        } catch (IOException | NullPointerException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore di navigazione",
                    "Impossibile aprire la vista " + nomeVista + ": " + e.getMessage());
        }
    }

    private void sincronizzaPrenotazioniInCorso(LocalDateTime momento) {
        if (listaPrenotazioniInCorso == null) {
            return;
        }
        List<Prenotazione> aggiornate = gestorePrenotazioni.getTutti().stream()
                .filter(p -> p != null && isPrenotazioneInCorso(p, momento))
                .collect(Collectors.toList());

        if (!listaPrenotazioniInCorso.equals(aggiornate)) {
            listaPrenotazioniInCorso.setAll(aggiornate);
            if (tableViewPrenotazioniInCorso != null) {
                tableViewPrenotazioniInCorso.refresh();
            }
        }
    }

    private void aggiornaStatistiche(LocalDate oggi, LocalTime oraAttuale) {
        if (lblNumeroPrenotazioniOggi != null) {
            long countOggi = gestorePrenotazioni.getTutti().stream()
                    .filter(p -> p != null && isPrenotazioneAttivaNelGiorno(p, oggi))
                    .count();
            lblNumeroPrenotazioniOggi.setText(String.valueOf(countOggi));
        }

        if (lblAuleLibereOggiOra != null) {
            List<Aula> tutteAule = gestoreAule.getTutti();
            long auleLibere = tutteAule.stream()
                    .filter(a -> a != null && gestorePrenotazioni.aulaDisponibile(
                            a.getCodice(), oggi, oraAttuale, oraAttuale, false))
                    .count();
            lblAuleLibereOggiOra.setText(auleLibere + " / " + tutteAule.size());
        }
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