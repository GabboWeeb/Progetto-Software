/**
 * @file ControllerAula.java
 * @brief Controller MVC per la gestione delle aule universitarie nella vista JavaFX.
 *
 * @details Coordina l'interfaccia utente @c Aule.fxml con i servizi @c GestioneAula,
 * @c GestioneDocente e @c GestionePrenotazione secondo il paradigma Design by
 * Contract: gestisce inizializzazione della tabella, orologio live, ricerca con
 * filtro su campi, capienza minima e disponibilità per data e fascia oraria,
 * inserimento in testa con bozza editabile, modifica inline delle righe esistenti
 * ed eliminazione con rimozione in cascata delle prenotazioni associate.
 *
 * @invariant gestoreAule != null
 * @invariant gestoreDocenti != null
 * @invariant gestorePrenotazioni != null
 * @invariant rigaNuova == null || (bozzaNome != null && bozzaEdificio != null && bozzaPiano != null && bozzaCapienza >= 0)
 *
 * @date Dicembre 11, 2026
 * @version 1.8
 */
package Segreteria.UI.Controller;

import Segreteria.Model.Aula;
import Segreteria.Service.GestioneAula;
import Segreteria.Service.GestioneDocente;
import Segreteria.Service.GestionePrenotazione;
import java.io.IOException;
import java.net.URL;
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
import javafx.beans.property.SimpleObjectProperty;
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
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;
import javafx.util.StringConverter;
import javafx.util.converter.DefaultStringConverter;

/**
 * @class ControllerAula
 * @brief Controller JavaFX per la visualizzazione, ricerca e manutenzione delle aule.
 */
public class ControllerAula implements Initializable {

    private final GestioneAula gestoreAule;
    private final GestioneDocente gestoreDocenti;
    private final GestionePrenotazione gestorePrenotazioni;

    private Aula rigaNuova = null;
    private String bozzaNome = "";
    private String bozzaEdificio = "";
    private String bozzaPiano = "";
    private int bozzaCapienza = 0;

    private ObservableList<Aula> listaAule;
    private FilteredList<Aula> listaFiltrata;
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
    private Button btnAddAula;
    @FXML
    private TableView<Aula> tableViewAule;
    @FXML
    private TableColumn<Aula, String> colId;
    @FXML
    private TableColumn<Aula, String> colEdificio;
    @FXML
    private TableColumn<Aula, String> colPiano;
    @FXML
    private TableColumn<Aula, String> colNome;
    @FXML
    private TableColumn<Aula, Integer> colCapienza;
    @FXML
    private TableColumn<Aula, String> colActions;
    @FXML
    private Label lblDataRicerca;
    @FXML
    private DatePicker datePickerOrario;
    @FXML
    private Label lblOraInizio;
    @FXML
    private TextField txtOraInizio;
    @FXML
    private Label lblOraFine;
    @FXML
    private TextField txtOraFine;

    // --- Costruttore ---

    /**
     * @brief Costruisce il controller istanziando i servizi di dominio necessari.
     *
     * @details Inizializza @c gestoreAule, @c gestoreDocenti e @c gestorePrenotazioni
     * collegando le funzioni di lookup per e-mail docente e codice aula.
     *
     * @post @c this.gestoreAule != null && @c this.gestoreDocenti != null && @c this.gestorePrenotazioni != null
     */
    public ControllerAula() {
        this.gestoreAule = new GestioneAula();
        this.gestoreDocenti = new GestioneDocente();
        this.gestorePrenotazioni = new GestionePrenotazione(
                gestoreDocenti::getPerEmail,
                gestoreAule::getPerCodice
        );
    }

    // --- Inizializzazione e Caricamento ---

    /**
     * @brief Inizializza la vista tabellare, il filtro di ricerca, l'editing inline e l'orologio.
     *
     * @pre @c tableViewAule, @c colId, @c colEdificio, @c colPiano, @c colNome, @c colCapienza,
     *      @c colActions e @c lblDateTime sono iniettati da @c FXMLLoader.
     * @post Le liste osservabili, il filtro e l'ordinamento della tabella sono collegati;
     *       i dati delle aule sono caricati e @c clockTimeline è avviata.
     *
     * @param[in] location URL di localizzazione della risorsa FXML (può essere @c null).
     * @param[in] resources Risorse di localizzazione associate (può essere @c null).
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        listaAule = FXCollections.observableArrayList();
        listaFiltrata = new FilteredList<>(listaAule, a -> true);
        SortedList<Aula> listaOrdinata = new SortedList<>(listaFiltrata);
        listaOrdinata.comparatorProperty().bind(tableViewAule.comparatorProperty());
        tableViewAule.setItems(listaOrdinata);

        if (searchField != null) {
            searchField.setPromptText("Cerca per codice, aula, edificio, piano o capienza min...");
            searchField.textProperty().addListener((obs, vecchio, nuovo) -> applicaFiltroRicerca(false));
        }

        if (datePickerOrario != null) {
            datePickerOrario.valueProperty().addListener((obs, vecchia, nuova) -> applicaFiltroRicerca(false));
        }

        if (txtOraInizio != null) {
            txtOraInizio.setPromptText("HH:mm");
            txtOraInizio.textProperty().addListener((obs, vecchia, nuova) -> applicaFiltroRicerca(false));
        }

        if (txtOraFine != null) {
            txtOraFine.setPromptText("HH:mm");
            txtOraFine.textProperty().addListener((obs, vecchia, nuova) -> applicaFiltroRicerca(false));
        }

        tableViewAule.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE && rigaNuova != null) {
                e.consume();
                annullaOperazione();
            }
        });

        tableViewAule.setEditable(true);
        colId.setEditable(false);
        colActions.setEditable(false);

        colId.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? "Automatico" : r.getValue().getCodice()));
        colEdificio.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaEdificio : r.getValue().getEdificio()));
        colPiano.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaPiano : r.getValue().getPiano()));
        colNome.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaNome : r.getValue().getNome()));
        colCapienza.setCellValueFactory(r -> new SimpleObjectProperty<Integer>(
                r.getValue() == rigaNuova
                        ? (bozzaCapienza > 0 ? Integer.valueOf(bozzaCapienza) : null)
                        : Integer.valueOf(r.getValue().getCapienza())));

        DefaultStringConverter testoConverter = new DefaultStringConverter();
        configuraColonna(colEdificio, testoConverter);
        configuraColonna(colPiano, testoConverter);
        configuraColonna(colNome, testoConverter);
        configuraColonna(colCapienza, new StringConverter<Integer>() {
            @Override
            public String toString(Integer n) {
                return n == null ? "" : n.toString();
            }

            @Override
            public Integer fromString(String s) {
                int n = Integer.parseInt(s.trim());
                if (n <= 0) {
                    throw new IllegalArgumentException("La capienza deve essere positiva.");
                }
                return n;
            }
        });

        colActions.setCellFactory(param -> new TableCell<Aula, String>() {
            private final Button btnSave = new Button("Salva");
            private final Button btnRemove = new Button("Elimina");

            {
                setAlignment(Pos.CENTER);
                btnRemove.getStyleClass().add("button-action_remove");
                btnSave.getStyleClass().add("button-action_add");

                btnSave.setOnAction(event -> {
                    tableViewAule.edit(-1, null);
                    confermaNuovaAula();
                });

                btnRemove.setOnAction(event -> {
                    int idx = getIndex();
                    if (idx < 0 || idx >= getTableView().getItems().size()) {
                        return;
                    }
                    Aula aula = getTableView().getItems().get(idx);
                    tableViewAule.edit(-1, null);
                    eliminaAula(aula.getCodice());
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                Aula a = (Aula) getTableRow().getItem();
                setGraphic(a == rigaNuova ? btnSave : btnRemove);
            }
        });

        try {
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore caricamento",
                    "Impossibile caricare le aule salvate: " + e.getMessage());
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE dd MMMM yyyy HH:mm", Locale.ITALIAN);
        lblDateTime.setText(LocalDateTime.now().format(formatter));

        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event ->
                lblDateTime.setText(LocalDateTime.now().format(formatter))
        ));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
        clockTimeline.play();
    }

    /**
     * @brief Reimposta la bozza di inserimento e ricarica tutte le aule nella tabella.
     *
     * @pre @c gestoreAule != null && @c listaAule != null && @c tableViewAule != null
     * @post @c rigaNuova == null, i campi bozza sono azzerati e @c listaAule contiene
     *       le aule restituite da @c gestoreAule.getTutti().
     */
    public void caricaVista() {
        resetBozza();
        listaAule.setAll(gestoreAule.getTutti());
        tableViewAule.refresh();
    }

    // --- Operazioni CRUD ---

    /**
     * @brief Gestisce l'evento del pulsante di aggiunta avviando l'inserimento di una nuova aula.
     *
     * @pre @c event != null (o invocazione da controllo FXML)
     * @post Avvia la procedura di inserimento in testa tramite @c avviaInserimentoAula().
     *
     * @param[in] event Evento d'azione generato dal pulsante di aggiunta.
     */
    @FXML
    public void aggiungiAula(ActionEvent event) {
        avviaInserimentoAula();
    }

    /**
     * @brief Prepara e avvia l'inserimento inline di una nuova aula in testa alla tabella.
     *
     * @pre @c listaAule != null && @c tableViewAule != null
     * @post Se non era già attiva una bozza, crea @c rigaNuova in posizione 0 di @c listaAule
     *       e imposta la modifica sulla colonna @c colEdificio.
     */
    public void avviaInserimentoAula() {
        tableViewAule.edit(-1, null);
        tableViewAule.getSortOrder().clear();

        if (searchField != null && searchField.getText() != null && !searchField.getText().isEmpty()) {
            searchField.clear();
        }
        if (datePickerOrario != null) {
            datePickerOrario.setValue(null);
        }
        if (txtOraInizio != null) {
            txtOraInizio.clear();
        }
        if (txtOraFine != null) {
            txtOraFine.clear();
        }
        listaFiltrata.setPredicate(a -> true);

        if (rigaNuova == null) {
            resetBozza();
            rigaNuova = new Aula("Bozza", "-", "-", "-", 1);
            listaAule.add(0, rigaNuova);
        }

        selezionaEModificaAula(rigaNuova, colEdificio);
    }

    /**
     * @brief Valida i campi della bozza corrente, registra la nuova aula e aggiorna la vista.
     *
     * @pre @c gestoreAule != null
     * @post Se @c rigaNuova == null: nessuna modifica allo stato.
     * @post Se tutti i campi della bozza sono validi e @c gestoreAule.aggiungi(...) restituisce
     *       @c true: la nuova aula è salvata, la bozza è resettata e la vista è ricaricata.
     * @post Se mancano campi o i dati non sono validi: viene mostrato un avviso e il focus
     *       resta sul campo da correggere senza aggiungere l'aula.
     */
    private void confermaNuovaAula() {
        if (rigaNuova == null) {
            return;
        }

        TableColumn<Aula, ?> primaVuota = null;
        if (bozzaEdificio.isEmpty()) {
            primaVuota = colEdificio;
        } else if (bozzaPiano.isEmpty()) {
            primaVuota = colPiano;
        } else if (bozzaNome.isEmpty()) {
            primaVuota = colNome;
        } else if (bozzaCapienza <= 0) {
            primaVuota = colCapienza;
        }

        if (primaVuota != null) {
            mostraAlert(Alert.AlertType.WARNING, "Campi mancanti",
                    "Inserisci Edificio, Piano, Aula e Capienza prima di confermare (oppure premi ESC per annullare).");
            selezionaEModificaAula(rigaNuova, primaVuota);
            return;
        }

        try {
            Aula nuova = new Aula(bozzaNome, bozzaEdificio, bozzaPiano, bozzaCapienza);
            if (!gestoreAule.aggiungi(nuova)) {
                mostraAlert(Alert.AlertType.ERROR, "Aula già presente",
                        "Esiste già un'aula registrata con questi dati.");
                selezionaEModificaAula(rigaNuova, colEdificio);
                return;
            }

            tableViewAule.edit(-1, null);
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Dati non validi", e.getMessage());
            selezionaEModificaAula(rigaNuova, colEdificio);
        }
    }

    /**
     * @brief Aggiorna un'aula esistente tramite @c gestoreAule e ricarica la tabella.
     *
     * @pre @c gestoreAule != null
     * @post Se @c codice è valido e @c gestoreAule.modifica(...) restituisce @c true:
     *       l'aula è aggiornata e la vista viene ricaricata.
     * @post Se il codice non è valido o i dati violano i vincoli di @c Aula: viene mostrato
     *       un alert e la tabella viene rinfrescata senza applicare modifiche invalide.
     *
     * @param[in] codice Codice identificativo dell'aula da modificare.
     * @param[in] nome Nuova denominazione dell'aula.
     * @param[in] edificio Nuovo edificio dell'aula.
     * @param[in] piano Nuovo piano dell'aula.
     * @param[in] capienza Nuova capienza massima (> 0).
     */
    public void modificaAula(String codice, String nome, String edificio, String piano, int capienza) {
        if (codice == null || codice.trim().isEmpty()) {
            mostraAlert(Alert.AlertType.WARNING, "Modifica aula", "Codice dell'aula non valido.");
            tableViewAule.refresh();
            return;
        }
        try {
            Aula aggiornata = new Aula(codice, nome, edificio, piano, capienza);
            if (gestoreAule.modifica(aggiornata)) {
                caricaVista();
            } else {
                mostraAlert(Alert.AlertType.WARNING, "Aula non trovata",
                        "Impossibile trovare l'aula con codice \"" + codice + "\".");
                tableViewAule.refresh();
            }
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore modifica", e.getMessage());
            tableViewAule.refresh();
        }
    }

    /**
     * @brief Chiede conferma ed elimina l'aula indicata insieme alle prenotazioni associate.
     *
     * @pre @c gestoreAule != null && @c gestorePrenotazioni != null
     * @post Se l'utente conferma e @c gestoreAule.rimuovi(codice) restituisce @c true:
     *       vengono rimosse in cascata le prenotazioni dell'aula e la vista viene ricaricata.
     * @post Se l'utente annulla o il codice è vuoto/non trovato: lo stato resta invariato.
     *
     * @param[in] codice Codice identificativo dell'aula da eliminare.
     */
    public void eliminaAula(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return;
        }

        int prenotazioniAssociate = gestorePrenotazioni.contaPerAula(codice);
        String messaggio = (prenotazioniAssociate > 0)
                ? "Vuoi davvero eliminare l'aula con codice \"" + codice + "\"?\n"
                  + "Verranno eliminate anche " + prenotazioniAssociate + " prenotazioni associate."
                : "Vuoi davvero eliminare l'aula con codice \"" + codice + "\"?";

        if (mostraAlert(Alert.AlertType.CONFIRMATION, "Conferma eliminazione", messaggio)) {
            try {
                if (gestoreAule.rimuovi(codice)) {
                    gestorePrenotazioni.rimuoviPerAula(codice);
                    caricaVista();
                } else {
                    mostraAlert(Alert.AlertType.WARNING, "Aula non trovata",
                            "Impossibile trovare l'aula con codice \"" + codice + "\".");
                }
            } catch (RuntimeException e) {
                mostraAlert(Alert.AlertType.ERROR, "Errore eliminazione", e.getMessage());
            }
        }
    }

    /**
     * @brief Annulla l'inserimento in corso rimuovendo la riga bozza e azzerando i campi temporanei.
     *
     * @pre @c listaAule != null && @c tableViewAule != null
     * @post Se @c rigaNuova != null: la riga bozza è rimossa da @c listaAule, @c rigaNuova
     *       diventa @c null e le variabili bozza vengono resettate.
     */
    public void annullaOperazione() {
        if (rigaNuova != null) {
            tableViewAule.edit(-1, null);
            listaAule.remove(rigaNuova);
            resetBozza();
            tableViewAule.getSelectionModel().clearSelection();
        }
    }

    // --- Navigazione e Ricerca ---

    /**
     * @brief Naviga verso la vista Home.
     *
     * @pre @c event != null
     * @post Chiude eventuali operazioni/timer correnti e sostituisce la radice della scena con @c Home.fxml.
     *
     * @param[in] event Evento che ha attivato la navigazione.
     */
    @FXML
    public void apriGestioneHome(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Home.fxml", "Gestione Home");
    }

    /**
     * @brief Naviga verso la vista Prenotazioni.
     *
     * @pre @c event != null
     * @post Chiude eventuali operazioni/timer correnti e sostituisce la radice della scena con @c Prenotazioni.fxml.
     *
     * @param[in] event Evento che ha attivato la navigazione.
     */
    @FXML
    public void apriGestionePrenotazioni(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml", "Gestione Prenotazioni");
    }

    /**
     * @brief Naviga verso la vista Docenti.
     *
     * @pre @c event != null
     * @post Chiude eventuali operazioni/timer correnti e sostituisce la radice della scena con @c Docenti.fxml.
     *
     * @param[in] event Evento che ha attivato la navigazione.
     */
    @FXML
    public void apriGestioneDocenti(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Docenti.fxml", "Gestione Docenti");
    }

    /**
     * @brief Sostituisce la radice della scena corrente caricando il file FXML indicato.
     *
     * @pre @c event != null && @c fxmlPath != null && !fxmlPath.isEmpty()
     * @post Annulla l'eventuale bozza, arresta @c clockTimeline e aggiorna la scena; in caso
     *       di errore di caricamento mostra un alert senza terminare l'applicazione.
     *
     * @param[in] event Evento d'azione associato a un @c Node appartenente alla @c Scene.
     * @param[in] fxmlPath Percorso nel classpath della risorsa FXML di destinazione.
     * @param[in] nomeVista Etichetta leggibile della vista usata nei messaggi di errore.
     */
    private void cambiaVista(ActionEvent event, String fxmlPath, String nomeVista) {
        try {
            annullaOperazione();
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

    /**
     * @brief Aggiorna il filtro di ricerca delle aule al rilascio/pressione di tasti nel campo di ricerca.
     *
     * @pre @c listaFiltrata != null
     * @post Applica il filtro combinato (testuale e temporale) senza mostrare alert di validazione.
     *
     * @param[in] event Evento di tastiera sul campo di ricerca.
     */
    @FXML
    public void cercaAule(KeyEvent event) {
        applicaFiltroRicerca(false);
    }

    /**
     * @brief Applica il filtro di ricerca su conferma esplicita (pulsante o tasto Invio).
     *
     * @pre @c listaFiltrata != null
     * @post Applica il filtro combinato mostrando eventuali avvisi se data o orari non sono validi.
     *
     * @param[in] event Evento d'azione generato dal controllo FXML.
     */
    @FXML
    private void cercaAule(ActionEvent event) {
        applicaFiltroRicerca(true);
    }

    /**
     * @brief Filtra @c listaFiltrata per codice, nome, edificio, piano, capienza minima
     *        e disponibilità nella data e fascia oraria indicate.
     *
     * @pre @c listaFiltrata != null
     * @post La riga bozza (@c rigaNuova), se presente, resta visibile; le altre righe
     *       rispettano il criterio testuale/numerico e, se data e fascia oraria sono valide,
     *       risultano disponibili secondo @c gestorePrenotazioni.isAulaDisponibile(...).
     *
     * @param[in] mostraAvvisi Se @c true mostra un alert in caso di data/orari incompleti o non validi.
     */
    private void applicaFiltroRicerca(boolean mostraAvvisi) {
        String testo = (searchField != null) ? searchField.getText() : "";
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);
        Integer minima = null;
        try {
            minima = Integer.valueOf(filtro);
        } catch (NumberFormatException ignored) {
        }
        final Integer capienzaMinima = minima;

        LocalDate data = (datePickerOrario != null) ? datePickerOrario.getValue() : null;
        String strInizio = (txtOraInizio != null) ? pulisci(txtOraInizio.getText()) : "";
        String strFine = (txtOraFine != null) ? pulisci(txtOraFine.getText()) : "";

        boolean filtroTemporaleRichiesto = (data != null) || !strInizio.isEmpty() || !strFine.isEmpty();
        LocalTime oraInizio = null;
        LocalTime oraFine = null;
        boolean applicaFiltroDisponibilita = false;

        if (filtroTemporaleRichiesto) {
            if (data == null || strInizio.isEmpty() || strFine.isEmpty()) {
                if (mostraAvvisi) {
                    mostraAlert(Alert.AlertType.WARNING, "Ricerca per disponibilità",
                            "Per filtrare le aule disponibili inserisci Data, Ora inizio e Ora fine (formato HH:mm).");
                }
            } else {
                oraInizio = parseOrario(strInizio);
                oraFine = parseOrario(strFine);

                if (oraInizio == null || oraFine == null) {
                    if (mostraAvvisi) {
                        mostraAlert(Alert.AlertType.WARNING, "Formato orario non valido",
                                "Inserisci gli orari nel formato HH:mm (es. 09:00 e 11:30).");
                    }
                } else if (!oraFine.isAfter(oraInizio)) {
                    if (mostraAvvisi) {
                        mostraAlert(Alert.AlertType.WARNING, "Intervallo orario non valido",
                                "L'ora di fine deve essere successiva all'ora di inizio.");
                    }
                } else {
                    applicaFiltroDisponibilita = true;
                }
            }
        }

        final LocalDate dataFinale = data;
        final LocalTime inizioFinale = oraInizio;
        final LocalTime fineFinale = oraFine;
        final boolean verificaDisponibilita = applicaFiltroDisponibilita;

        listaFiltrata.setPredicate(a -> {
            if (a == rigaNuova) {
                return true;
            }

            boolean matchTesto = filtro.isEmpty()
                    || contiene(a.getCodice(), filtro)
                    || contiene(a.getNome(), filtro)
                    || contiene(a.getEdificio(), filtro)
                    || contiene(a.getPiano(), filtro)
                    || (capienzaMinima != null && capienzaMinima > 0
                        && a.getCapienza() >= capienzaMinima);

            if (!matchTesto) {
                return false;
            }

            if (verificaDisponibilita) {
                return gestorePrenotazioni.isAulaDisponibile(a.getCodice(), dataFinale, inizioFinale, fineFinale);
            }

            return true;
        });
    }

    /**
     * @brief Converte una stringa oraria in formato @c HH:mm (o @c H:mm) in @c LocalTime.
     *
     * @param[in] testo Stringa rappresentante l'orario.
     * @return Istanza di @c LocalTime corrispondente oppure @c null se la stringa è vuota o malformata.
     */
    private LocalTime parseOrario(String testo) {
        if (testo == null || testo.isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(testo, DateTimeFormatter.ofPattern("H:mm"));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // --- Editing Inline e Helper ---

    /**
     * @brief Configura una colonna editabile della tabella con controllo di validità e salvataggio inline.
     *
     * @pre @c col != null && @c converter != null && @c tableViewAule != null
     * @post La colonna supporta la modifica tramite @c TextField con gestione di @c INVIO,
     *       perdita di focus, @c ESC e conversione tramite @c converter.
     *
     * @tparam T Tipo del valore della colonna.
     * @param[in] col Colonna di @c TableView da configurare.
     * @param[in] converter Convertitore tra valore di dominio @c T e rappresentazione testuale.
     */
    private <T> void configuraColonna(TableColumn<Aula, T> col, StringConverter<T> converter) {
        col.setEditable(true);
        col.setCellFactory(c -> new TableCell<Aula, T>() {
            private TextField editor;
            private Aula aulaInEditing;
            private boolean chiusura;

            {
                setOnMouseClicked(e -> {
                    if (!isEmpty() && !isEditing() && getTableRow() != null) {
                        Aula a = (Aula) getTableRow().getItem();
                        if (isCellaModificabile(a) && (a == rigaNuova || e.getClickCount() == 2)) {
                            tableViewAule.edit(getIndex(), col);
                        }
                    }
                });
            }

            @Override
            public void startEdit() {
                Aula a = getTableRow() != null ? (Aula) getTableRow().getItem() : null;
                if (!isCellaModificabile(a)) {
                    return;
                }
                super.startEdit();
                if (!isEditing()) {
                    return;
                }

                aulaInEditing = a;
                editor = new TextField(converter.toString(getItem()));
                editor.getStyleClass().add("table-cell-editor");
                editor.setMaxWidth(Double.MAX_VALUE);
                editor.prefWidthProperty().bind(this.widthProperty());

                editor.setOnAction(e -> {
                    e.consume();
                    termina(true);
                });

                editor.focusedProperty().addListener((obs, eraAttivo, oraAttivo) -> {
                    if (!oraAttivo && !chiusura && editor != null && isEditing()) {
                        termina(false);
                    }
                });

                editor.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                    if (e.getCode() == KeyCode.ESCAPE) {
                        e.consume();
                        Aula corrente = aulaInEditing;
                        cancelEdit();
                        if (corrente != null && corrente == rigaNuova) {
                            annullaOperazione();
                        }
                    }
                });

                setText(null);
                setGraphic(editor);
                editor.requestFocus();
                editor.selectAll();
            }

            private void termina(boolean invio) {
                if (chiusura || editor == null || aulaInEditing == null) {
                    return;
                }

                Aula a = aulaInEditing;
                String testo = pulisci(editor.getText());

                if (col == colCapienza && a == rigaNuova && testo.isEmpty()) {
                    bozzaCapienza = 0;
                    cancelEdit();
                    if (invio) {
                        Platform.runLater(ControllerAula.this::confermaNuovaAula);
                    }
                    return;
                }

                T valore;
                try {
                    valore = converter.fromString(testo);
                } catch (RuntimeException e) {
                    cancelEdit();
                    Platform.runLater(() -> {
                        mostraAlert(Alert.AlertType.WARNING, "Dato non valido",
                                "Inserisci una capienza intera strettamente positiva.");
                        if (invio) {
                            selezionaEModificaAula(a, col);
                        }
                    });
                    return;
                }

                chiusura = true;
                try {
                    if (a == rigaNuova) {
                        salvaBozza(col, valore);
                    }
                    super.commitEdit(valore);
                    editor = null;
                    aulaInEditing = null;
                    setGraphic(null);
                    setText(converter.toString(valore));
                } finally {
                    chiusura = false;
                }

                if (a == rigaNuova) {
                    if (invio) {
                        avanzaSuRigaNuova(a, col);
                    }
                } else {
                    applicaModificaEsistente(a, col, valore);
                }
            }

            @Override
            public void cancelEdit() {
                chiusura = true;
                try {
                    super.cancelEdit();
                    editor = null;
                    aulaInEditing = null;
                    setGraphic(null);
                    setText(isEmpty() ? null : converter.toString(getItem()));
                } finally {
                    chiusura = false;
                }
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                    setGraphic(null);
                } else if (isEditing()) {
                    setText(null);
                    setGraphic(editor);
                } else {
                    setGraphic(null);
                    setText(converter.toString(item));
                }
            }
        });
    }

    /**
     * @brief Seleziona la riga bozza nella tabella e avvia l'editing sulla colonna specificata.
     *
     * @pre @c tableViewAule != null
     * @post Se @c aula == rigaNuova ed è presente in tabella, seleziona la riga, scorre
     *       fino ad essa e avvia l'editing su @c col.
     *
     * @param[in] aula Istanza della riga bozza da selezionare.
     * @param[in] col Colonna su cui attivare la modifica.
     */
    private void selezionaEModificaAula(Aula aula, TableColumn<Aula, ?> col) {
        Platform.runLater(() -> {
            if (aula == null || aula != rigaNuova) {
                return;
            }
            int indice = tableViewAule.getItems().indexOf(aula);
            if (indice < 0) {
                return;
            }
            tableViewAule.layout();
            tableViewAule.getSelectionModel().clearSelection();
            tableViewAule.getFocusModel().focus(indice, col);
            tableViewAule.getSelectionModel().select(indice);
            tableViewAule.scrollTo(indice);

            Platform.runLater(() -> {
                if (rigaNuova == null || aula != rigaNuova) {
                    return;
                }
                int idxAggiornato = tableViewAule.getItems().indexOf(aula);
                if (idxAggiornato < 0) {
                    return;
                }
                tableViewAule.getSelectionModel().clearSelection();
                tableViewAule.getSelectionModel().select(idxAggiornato);
                tableViewAule.getFocusModel().focus(idxAggiornato, col);
                tableViewAule.requestFocus();
                tableViewAule.edit(idxAggiornato, col);
            });
        });
    }

    /**
     * @brief Avanza al campo successivo della riga bozza oppure conferma il salvataggio dopo @c colCapienza.
     *
     * @pre @c a != null && @c col != null
     * @post Passa alla colonna successiva nella sequenza Edificio -> Piano -> Nome -> Capienza,
     *       oppure pianifica @c confermaNuovaAula() se si era su @c colCapienza.
     *
     * @param[in] a Riga bozza in inserimento.
     * @param[in] col Colonna appena confermata.
     */
    private void avanzaSuRigaNuova(Aula a, TableColumn<Aula, ?> col) {
        if (col == colEdificio) {
            selezionaEModificaAula(a, colPiano);
        } else if (col == colPiano) {
            selezionaEModificaAula(a, colNome);
        } else if (col == colNome) {
            selezionaEModificaAula(a, colCapienza);
        } else if (col == colCapienza) {
            Platform.runLater(this::confermaNuovaAula);
        }
    }

    /**
     * @brief Aggiorna il campo corrispondente della bozza con il valore confermato.
     *
     * @pre @c col != null
     * @post Aggiorna @c bozzaNome, @c bozzaEdificio, @c bozzaPiano o @c bozzaCapienza.
     *
     * @tparam T Tipo del valore modificato.
     * @param[in] col Colonna modificata.
     * @param[in] valore Nuovo valore inserito per la colonna.
     */
    private <T> void salvaBozza(TableColumn<Aula, T> col, T valore) {
        if (col == colNome) {
            bozzaNome = pulisci((String) valore);
        } else if (col == colEdificio) {
            bozzaEdificio = pulisci((String) valore);
        } else if (col == colPiano) {
            bozzaPiano = pulisci((String) valore);
        } else if (col == colCapienza) {
            bozzaCapienza = valore != null ? (Integer) valore : 0;
        }
    }

    /**
     * @brief Propaga la modifica di una cella di un'aula già salvata se il valore è cambiato.
     *
     * @pre @c a != null && @c col != null
     * @post Se almeno un campo differisce dal valore attuale di @c a, invoca @c modificaAula(...).
     *
     * @tparam T Tipo del valore modificato.
     * @param[in] a Aula esistente modificata.
     * @param[in] col Colonna modificata.
     * @param[in] valore Nuovo valore committato.
     */
    private <T> void applicaModificaEsistente(Aula a, TableColumn<Aula, T> col, T valore) {
        String nuovoNome = (col == colNome) ? pulisci((String) valore) : a.getNome();
        String nuovoEdificio = (col == colEdificio) ? pulisci((String) valore) : a.getEdificio();
        String nuovoPiano = (col == colPiano) ? pulisci((String) valore) : a.getPiano();
        int nuovaCapienza = (col == colCapienza) ? (Integer) valore : a.getCapienza();

        boolean invariato = nuovoNome.equals(pulisci(a.getNome()))
                && nuovoEdificio.equals(pulisci(a.getEdificio()))
                && nuovoPiano.equals(pulisci(a.getPiano()))
                && nuovaCapienza == a.getCapienza();

        if (!invariato) {
            Platform.runLater(() -> modificaAula(
                    a.getCodice(), nuovoNome, nuovoEdificio, nuovoPiano, nuovaCapienza));
        }
    }

    /**
     * @brief Azzera il riferimento alla riga bozza e tutti i campi temporanei di inserimento.
     *
     * @post @c rigaNuova == null && bozzaNome.isEmpty() && bozzaEdificio.isEmpty()
     *       && bozzaPiano.isEmpty() && bozzaCapienza == 0
     */
    private void resetBozza() {
        rigaNuova = null;
        bozzaNome = "";
        bozzaEdificio = "";
        bozzaPiano = "";
        bozzaCapienza = 0;
    }

    /**
     * @brief Verifica se una riga può essere modificata nello stato corrente della tabella.
     *
     * @post Restituisce @c true solo se @c a != null e non è bloccata da una bozza attiva su un'altra riga.
     *
     * @param[in] a Riga candidata all'editing.
     * @return @c true se la cella è modificabile, @c false altrimenti.
     */
    private boolean isCellaModificabile(Aula a) {
        return a != null && (rigaNuova == null || a == rigaNuova);
    }

    /**
     * @brief Ripulisce una stringa dagli spazi iniziali e finali, restituendo stringa vuota se @c null.
     *
     * @post Restituisce una stringa non nulla.
     *
     * @param[in] valore Stringa da ripulire.
     * @return Stringa trimmata oppure @c "" se @c valore è @c null.
     */
    private String pulisci(String valore) {
        return valore != null ? valore.trim() : "";
    }

    /**
     * @brief Verifica se @c campo contiene la sottostringa @c filtro ignorando maiuscole/minuscole.
     *
     * @pre @c filtro != null
     * @post Restituisce @c false se @c campo è @c null, altrimenti l'esito del confronto case-insensitive.
     *
     * @param[in] campo Valore testuale dell'entità.
     * @param[in] filtro Sottostringa già normalizzata in minuscolo.
     * @return @c true se @c campo contiene @c filtro, @c false altrimenti.
     */
    private boolean contiene(String campo, String filtro) {
        return campo != null && campo.toLowerCase(Locale.ROOT).contains(filtro);
    }

    /**
     * @brief Mostra una finestra di dialogo modale con il messaggio indicato.
     *
     * @pre @c tipo != null
     * @post Visualizza l'alert e attende la chiusura da parte dell'utente.
     *
     * @param[in] tipo Gravità/tipologia dell'alert JavaFX.
     * @param[in] titolo Titolo della finestra di dialogo.
     * @param[in] messaggio Testo descrittivo del messaggio.
     */
    private boolean mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStyleClass().add("segreteria-alert");

        if (tipo != null) {
            switch (tipo) {
                case ERROR:
                    dialogPane.getStyleClass().add("alert-error");
                    break;
                case WARNING:
                    dialogPane.getStyleClass().add("alert-warning");
                    break;
                case CONFIRMATION:
                    dialogPane.getStyleClass().add("alert-confirmation");
                    break;
                default:
                    dialogPane.getStyleClass().add("alert-information");
                    break;
            }
        }

        URL cssUrl = getClass().getResource("/style.css");
        if (cssUrl != null && !dialogPane.getStylesheets().contains(cssUrl.toExternalForm())) {
            dialogPane.getStylesheets().add(cssUrl.toExternalForm());
        }

        if (tableViewAule != null && tableViewAule.getScene() != null
                && tableViewAule.getScene().getWindow() != null) {
            alert.initOwner(tableViewAule.getScene().getWindow());
        }

        Optional<ButtonType> esito = alert.showAndWait();
        return tipo == Alert.AlertType.CONFIRMATION
                && esito.isPresent()
                && esito.get() == ButtonType.OK;
    }
}