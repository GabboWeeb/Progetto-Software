/**
 * @file ControllerDocente.java
 * @brief Controller MVC per la gestione dei docenti nella vista JavaFX.
 *
 * @details Coordina l'interfaccia utente @c Docenti.fxml con i servizi
 * @c GestioneDocente, @c GestioneAula e @c GestionePrenotazione secondo il
 * paradigma Design by Contract: gestisce inizializzazione della tabella,
 * ricerca su nome, cognome ed e-mail, inserimento in testa con bozza editabile,
 * modifica inline di nome e cognome, eliminazione con rimozione in cascata
 * delle prenotazioni associate e navigazione tra viste.
 *
 * @invariant gestoreDocenti != null
 * @invariant gestoreAule != null
 * @invariant gestorePrenotazioni != null
 * @invariant rigaNuova == null || (bozzaNome != null && bozzaCognome != null && bozzaEmail != null)
 *
 * @date Dicembre 09, 2026
 * @version 1.5
 */
package Segreteria.UI.Controller;

import Segreteria.Model.Docente;
import Segreteria.Service.GestioneAula;
import Segreteria.Service.GestioneDocente;
import Segreteria.Service.GestionePrenotazione;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
import javafx.scene.control.DialogPane;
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
import javafx.util.converter.DefaultStringConverter;

/**
 * @class ControllerDocente
 * @brief Controller JavaFX per la visualizzazione, ricerca e manutenzione dei docenti.
 */
public class ControllerDocente implements Initializable {

    private final GestioneDocente gestoreDocenti;
    private final GestioneAula gestoreAule;
    private final GestionePrenotazione gestorePrenotazioni;

    private Docente rigaNuova = null;
    private String bozzaNome = "";
    private String bozzaCognome = "";
    private String bozzaEmail = "";

    private ObservableList<Docente> listaDocenti;
    private FilteredList<Docente> listaFiltrata;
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
    private Button btnAddDocente;
    @FXML
    private TableView<Docente> tableViewDocenti;
    @FXML
    private TableColumn<Docente, String> colNome;
    @FXML
    private TableColumn<Docente, String> colCognome;
    @FXML
    private TableColumn<Docente, String> colEmail;
    @FXML
    private TableColumn<Docente, String> colActions;

    // --- Costruttore ---

    /**
     * @brief Costruisce il controller istanziando i servizi di dominio necessari.
     *
     * @details Inizializza @c gestoreDocenti, @c gestoreAule e @c gestorePrenotazioni
     * collegando i metodi di risoluzione per e-mail docente e codice aula.
     *
     * @post @c this.gestoreDocenti != null && @c this.gestoreAule != null && @c this.gestorePrenotazioni != null
     */
    public ControllerDocente() {
        this.gestoreDocenti = new GestioneDocente();
        this.gestoreAule = new GestioneAula();
        this.gestorePrenotazioni = new GestionePrenotazione(
                gestoreDocenti::getPerEmail,
                gestoreAule::getPerCodice
        );
    }

    // --- Inizializzazione e Caricamento ---

    /**
     * @brief Inizializza tabella, filtro di ricerca, editing inline e orologio di sistema.
     *
     * @pre @c tableViewDocenti, @c colNome, @c colCognome, @c colEmail, @c colActions
     *      e @c lblDateTime sono iniettati da @c FXMLLoader.
     * @post Le liste osservabili, il filtro e l'ordinamento della tabella sono configurati;
     *       i docenti sono caricati e @c clockTimeline è avviata.
     *
     * @param[in] location URL di localizzazione della risorsa FXML (può essere @c null).
     * @param[in] resources Risorse di localizzazione associate (può essere @c null).
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        listaDocenti = FXCollections.observableArrayList();
        listaFiltrata = new FilteredList<>(listaDocenti, d -> true);
        SortedList<Docente> listaOrdinata = new SortedList<>(listaFiltrata);
        listaOrdinata.comparatorProperty().bind(tableViewDocenti.comparatorProperty());
        tableViewDocenti.setItems(listaOrdinata);

        if (searchField != null) {
            searchField.setPromptText("Cerca per nome, cognome o e-mail...");
            searchField.textProperty().addListener((obs, vecchio, nuovo) -> applicaFiltroRicerca(nuovo));
        }

        tableViewDocenti.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE && rigaNuova != null) {
                e.consume();
                annullaOperazione();
            }
        });

        tableViewDocenti.setEditable(true);

        colNome.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaNome : r.getValue().getNome()));
        colCognome.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaCognome : r.getValue().getCognome()));
        colEmail.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaNuova ? bozzaEmail : r.getValue().getEmail()));

        Callback<TableColumn<Docente, String>, TableCell<Docente, String>> cellFactoryEditabile =
            col -> {
                TextFieldTableCell<Docente, String> cell =
                    new TextFieldTableCell<Docente, String>(new DefaultStringConverter()) {
                        @Override
                        public void startEdit() {
                            Docente d = getTableRow() != null ? (Docente) getTableRow().getItem() : null;
                            if (isCellaModificabile(d, col)) {
                                super.startEdit();

                                if (getGraphic() instanceof TextField) {
                                    TextField textField = (TextField) getGraphic();
                                    textField.setMaxWidth(Double.MAX_VALUE);
                                    textField.prefWidthProperty().bind(this.widthProperty());

                                    textField.setOnAction(e -> {
                                        e.consume();
                                        int riga = getIndex();
                                        String testo = pulisci(textField.getText());
                                        Docente corrente = (riga >= 0 && riga < tableViewDocenti.getItems().size())
                                                ? tableViewDocenti.getItems().get(riga)
                                                : null;

                                        commitEdit(testo);

                                        if (corrente != null && corrente == rigaNuova) {
                                            if (col == colNome) {
                                                selezionaEModificaDocente(corrente, colCognome);
                                            } else if (col == colCognome) {
                                                selezionaEModificaDocente(corrente, colEmail);
                                            } else if (col == colEmail) {
                                                Platform.runLater(ControllerDocente.this::confermaNuovoDocente);
                                            }
                                        }
                                    });

                                    if (textField.getUserData() == null) {
                                        textField.setUserData(true);

                                        textField.focusedProperty().addListener((obs, eraAttivo, oraAttivo) -> {
                                            if (!oraAttivo && isEditing()) {
                                                String testo = pulisci(textField.getText());
                                                Docente item = getTableRow() != null ? (Docente) getTableRow().getItem() : null;

                                                if (item != null && item == rigaNuova) {
                                                    salvaBozzaTesto(col, testo);
                                                    cancelEdit();
                                                } else if (item != null && (col == colNome || col == colCognome)) {
                                                    String valoreAttuale = (col == colNome) ? item.getNome() : item.getCognome();
                                                    cancelEdit();
                                                    if (!testo.equals(pulisci(valoreAttuale))) {
                                                        String nuovoNome = (col == colNome) ? testo : item.getNome();
                                                        String nuovoCognome = (col == colCognome) ? testo : item.getCognome();
                                                        Platform.runLater(() -> modificaDocente(item.getEmail(), nuovoNome, nuovoCognome));
                                                    }
                                                }
                                            }
                                        });

                                        textField.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                                            if (e.getCode() == KeyCode.ESCAPE) {
                                                e.consume();
                                                Docente item = getTableRow() != null ? (Docente) getTableRow().getItem() : null;
                                                cancelEdit();
                                                if (item == rigaNuova) {
                                                    annullaOperazione();
                                                }
                                            }
                                        });
                                    }
                                }
                            }
                        }

                        @Override
                        public void cancelEdit() {
                            super.cancelEdit();
                            Docente d = getTableRow() != null ? (Docente) getTableRow().getItem() : null;
                            if (d != null) {
                                if (d == rigaNuova) {
                                    if (col == colNome) setText(bozzaNome);
                                    else if (col == colCognome) setText(bozzaCognome);
                                    else if (col == colEmail) setText(bozzaEmail);
                                } else {
                                    if (col == colNome) setText(d.getNome());
                                    else if (col == colCognome) setText(d.getCognome());
                                    else if (col == colEmail) setText(d.getEmail());
                                }
                            }
                        }
                    };

                cell.setOnMouseClicked(e -> {
                    if (!cell.isEmpty() && !cell.isEditing() && cell.getTableRow() != null) {
                        Docente d = (Docente) cell.getTableRow().getItem();
                        if (d == rigaNuova || (e.getClickCount() == 2 && isCellaModificabile(d, col))) {
                            tableViewDocenti.edit(cell.getIndex(), col);
                        }
                    }
                });

                return cell;
            };

        colNome.setCellFactory(cellFactoryEditabile);
        colCognome.setCellFactory(cellFactoryEditabile);
        colEmail.setCellFactory(cellFactoryEditabile);

        colNome.setOnEditCommit(event -> {
            Docente d = event.getRowValue();
            String nuovoNome = pulisci(event.getNewValue());
            if (d == rigaNuova) {
                bozzaNome = nuovoNome;
            } else if (!nuovoNome.equals(pulisci(d.getNome()))) {
                Platform.runLater(() -> modificaDocente(d.getEmail(), nuovoNome, d.getCognome()));
            }
        });

        colCognome.setOnEditCommit(event -> {
            Docente d = event.getRowValue();
            String nuovoCognome = pulisci(event.getNewValue());
            if (d == rigaNuova) {
                bozzaCognome = nuovoCognome;
            } else if (!nuovoCognome.equals(pulisci(d.getCognome()))) {
                Platform.runLater(() -> modificaDocente(d.getEmail(), d.getNome(), nuovoCognome));
            }
        });

        colEmail.setOnEditCommit(event -> {
            if (event.getRowValue() == rigaNuova) {
                bozzaEmail = pulisci(event.getNewValue());
            }
        });

        colActions.setCellFactory(param -> new TableCell<Docente, String>() {
            private final Button btnSave = new Button("Salva");
            private final Button btnRemove = new Button("Elimina");

            {
                setAlignment(Pos.CENTER);
                btnRemove.getStyleClass().add("button-action_remove");
                btnSave.getStyleClass().add("button-action_add");

                btnSave.setOnAction(event -> {
                    tableViewDocenti.edit(-1, null);
                    confermaNuovoDocente();
                });

                btnRemove.setOnAction(event -> {
                    int idx = getIndex();
                    if (idx < 0 || idx >= getTableView().getItems().size()) {
                        return;
                    }
                    Docente docente = getTableView().getItems().get(idx);
                    tableViewDocenti.edit(-1, null);
                    eliminaDocente(docente.getEmail());
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                Docente d = (Docente) getTableRow().getItem();
                setGraphic(d == rigaNuova ? btnSave : btnRemove);
            }
        });

        try {
            caricaDocente();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore caricamento",
                    "Impossibile caricare i docenti salvati: " + e.getMessage());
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
     * @brief Reimposta la bozza di inserimento e ricarica tutti i docenti nella tabella.
     *
     * @pre @c gestoreDocenti != null && @c listaDocenti != null && @c tableViewDocenti != null
     * @post @c rigaNuova == null, i campi bozza sono azzerati e @c listaDocenti contiene
     *       i docenti restituiti da @c gestoreDocenti.getTutti().
     */
    public void caricaDocente() {
        resetBozza();
        listaDocenti.setAll(gestoreDocenti.getTutti());
        tableViewDocenti.refresh();
    }

    // --- Operazioni CRUD ---

    /**
     * @brief Gestisce l'evento del pulsante di aggiunta avviando l'inserimento di un nuovo docente.
     *
     * @pre @c event != null (o invocazione da controllo FXML)
     * @post Avvia la procedura di inserimento in testa tramite @c avviaInserimentoDocente().
     *
     * @param[in] event Evento d'azione generato dal pulsante di aggiunta.
     */
    @FXML
    void aggiungiDocente(ActionEvent event) {
        avviaInserimentoDocente();
    }

    /**
     * @brief Prepara e avvia l'inserimento inline di un nuovo docente in testa alla tabella.
     *
     * @pre @c listaDocenti != null && @c tableViewDocenti != null
     * @post Se non era già attiva una bozza, crea @c rigaNuova in posizione 0 di @c listaDocenti
     *       e imposta la modifica sulla colonna @c colNome.
     */
    public void avviaInserimentoDocente() {
        tableViewDocenti.edit(-1, null);
        tableViewDocenti.getSortOrder().clear();

        if (searchField != null && searchField.getText() != null && !searchField.getText().isEmpty()) {
            searchField.clear();
            listaFiltrata.setPredicate(d -> true);
        }

        if (rigaNuova == null) {
            resetBozza();
            rigaNuova = new Docente("bozza@temp.local", "-", "-");
            listaDocenti.add(0, rigaNuova);
        }

        selezionaEModificaDocente(rigaNuova, colNome);
    }

    /**
     * @brief Valida i campi della bozza corrente, registra il nuovo docente e aggiorna la vista.
     *
     * @pre @c gestoreDocenti != null
     * @post Se @c rigaNuova == null: nessuna modifica allo stato.
     * @post Se tutti i campi della bozza sono validi, l'e-mail non è già presente e
     *       @c gestoreDocenti.aggiungi(...) restituisce @c true: il docente è salvato,
     *       la bozza è resettata e la vista è ricaricata.
     * @post Se mancano campi, l'e-mail è duplicata o i dati violano i vincoli di @c Docente:
     *       viene mostrato un alert e il focus resta sul campo da correggere.
     */
    private void confermaNuovoDocente() {
        if (rigaNuova == null) {
            return;
        }

        boolean nomeVuoto = bozzaNome.isEmpty();
        boolean cognomeVuoto = bozzaCognome.isEmpty();
        boolean emailVuota = bozzaEmail.isEmpty();

        if (nomeVuoto || cognomeVuoto || emailVuota) {
            mostraAlert(Alert.AlertType.WARNING, "Campi mancanti",
                    "Inserisci Nome, Cognome ed E-mail prima di confermare (oppure premi ESC per annullare).");
            TableColumn<Docente, String> primaVuota = nomeVuoto ? colNome : (cognomeVuoto ? colCognome : colEmail);
            selezionaEModificaDocente(rigaNuova, primaVuota);
            return;
        }

        try {
            Docente nuovoDocente = gestoreDocenti.validaEStandardizza(bozzaNome, bozzaCognome, bozzaEmail);
            if (gestoreDocenti.esisteEmail(nuovoDocente.getEmail()) || !gestoreDocenti.aggiungi(nuovoDocente)) {
                mostraAlert(Alert.AlertType.ERROR, "Docente già presente",
                        "Esiste già un docente registrato con questa e-mail.");
                selezionaEModificaDocente(rigaNuova, colEmail);
                return;
            }

            tableViewDocenti.edit(-1, null);
            caricaDocente();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Dati non validi", e.getMessage());
            selezionaEModificaDocente(rigaNuova, colEmail);
        }
    }

    /**
     * @brief Aggiorna nome e cognome di un docente esistente tramite @c gestoreDocenti e ricarica.
     *
     * @pre @c gestoreDocenti != null
     * @post Se @c email è valida e @c gestoreDocenti.modifica(...) restituisce @c true:
     *       il docente è aggiornato e la vista viene ricaricata.
     * @post Se @c email è nulla/vuota, il docente non esiste o i dati non sono validi:
     *       viene mostrato un alert e la tabella viene rinfrescata senza applicare modifiche invalide.
     *
     * @param[in] email Indirizzo e-mail identificativo del docente da modificare.
     * @param[in] nome Nuovo nome del docente.
     * @param[in] cognome Nuovo cognome del docente.
     */
    public void modificaDocente(String email, String nome, String cognome) {
        if (email == null || email.trim().isEmpty()) {
            mostraAlert(Alert.AlertType.WARNING, "Modifica docente", "Email del docente non valida.");
            tableViewDocenti.refresh();
            return;
        }
        try {
            Docente aggiornato = gestoreDocenti.validaEStandardizza(nome, cognome, email);
            if (gestoreDocenti.modifica(aggiornato)) {
                caricaDocente();
            } else {
                mostraAlert(Alert.AlertType.WARNING, "Docente non trovato",
                        "Impossibile trovare il docente con e-mail \"" + email + "\".");
                tableViewDocenti.refresh();
            }
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore modifica", e.getMessage());
            tableViewDocenti.refresh();
        }
    }

    /**
     * @brief Chiede conferma ed elimina il docente indicato insieme alle prenotazioni associate.
     *
     * @pre @c gestoreDocenti != null && @c gestorePrenotazioni != null
     * @post Se l'utente conferma e @c gestoreDocenti.rimuovi(email) restituisce @c true:
     *       vengono rimosse in cascata le prenotazioni del docente e la vista viene ricaricata.
     * @post Se l'utente annulla o l'e-mail è vuota/non trovata: lo stato resta invariato.
     *
     * @param[in] email Indirizzo e-mail del docente da eliminare.
     */
    public void eliminaDocente(String email) {
        if (email == null || email.trim().isEmpty()) {
            return;
        }

        int prenotazioniAssociate = gestorePrenotazioni.contaPerDocente(email);
        String messaggio = (prenotazioniAssociate > 0)
                ? "Vuoi davvero eliminare il docente con e-mail \"" + email + "\"?\n"
                  + "Verranno eliminate anche " + prenotazioniAssociate + " prenotazioni associate."
                : "Vuoi davvero eliminare il docente con e-mail \"" + email + "\"?";

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);
        conferma.setContentText(messaggio);

        Optional<ButtonType> esito = conferma.showAndWait();
        if (esito.isPresent() && esito.get() == ButtonType.OK) {
            try {
                if (gestoreDocenti.rimuovi(email)) {
                    gestorePrenotazioni.rimuoviPerDocente(email);
                    caricaDocente();
                } else {
                    mostraAlert(Alert.AlertType.WARNING, "Docente non trovato",
                            "Impossibile trovare il docente con e-mail \"" + email + "\".");
                }
            } catch (RuntimeException e) {
                mostraAlert(Alert.AlertType.ERROR, "Errore eliminazione", e.getMessage());
            }
        }
    }

    /**
     * @brief Annulla l'inserimento in corso rimuovendo la riga bozza e azzerando i campi temporanei.
     *
     * @pre @c listaDocenti != null && @c tableViewDocenti != null
     * @post Se @c rigaNuova != null: la riga bozza è rimossa da @c listaDocenti, @c rigaNuova
     *       diventa @c null e le variabili bozza vengono resettate.
     */
    public void annullaOperazione() {
        if (rigaNuova != null) {
            tableViewDocenti.edit(-1, null);
            listaDocenti.remove(rigaNuova);
            resetBozza();
            tableViewDocenti.getSelectionModel().clearSelection();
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
    private void apriGestioneHome(ActionEvent event) {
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
    private void apriGestionePrenotazioni(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml", "Gestione Prenotazioni");
    }

    /**
     * @brief Naviga verso la vista Aule.
     *
     * @pre @c event != null
     * @post Chiude eventuali operazioni/timer correnti e sostituisce la radice della scena con @c Aule.fxml.
     *
     * @param[in] event Evento che ha attivato la navigazione.
     */
    @FXML
    private void apriGestioneAule(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Aule.fxml", "Gestione Aule");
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
     * @brief Aggiorna il filtro di ricerca dei docenti su evento di tastiera nel campo di ricerca.
     *
     * @pre @c listaFiltrata != null
     * @post Applica il filtro corrispondente al testo corrente in @c searchField.
     *
     * @param[in] event Evento di tastiera sul campo di ricerca.
     */
    @FXML
    private void cercaDocenti(KeyEvent event) {
        applicaFiltroRicerca(searchField != null ? searchField.getText() : "");
    }

    /**
     * @brief Filtra @c listaFiltrata per nome, cognome o e-mail.
     *
     * @pre @c listaFiltrata != null
     * @post La riga bozza (@c rigaNuova), se presente, resta visibile; le altre righe
     *       rispettano il criterio di ricerca case-insensitive.
     *
     * @param[in] testo Testo di ricerca inserito dall'utente (può essere @c null).
     */
    private void applicaFiltroRicerca(String testo) {
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);

        listaFiltrata.setPredicate(docente -> {
            if (filtro.isEmpty() || docente == rigaNuova) {
                return true;
            }
            return contiene(docente.getNome(), filtro)
                    || contiene(docente.getCognome(), filtro)
                    || contiene(docente.getEmail(), filtro);
        });
    }

    // --- Editing Inline e Helper ---

    /**
     * @brief Seleziona la riga bozza nella tabella e avvia l'editing sulla colonna specificata.
     *
     * @pre @c tableViewDocenti != null
     * @post Se @c docente == rigaNuova ed è presente in tabella, seleziona la riga, scorre
     *       fino ad essa e avvia l'editing su @c col.
     *
     * @param[in] docente Istanza della riga bozza da selezionare.
     * @param[in] col Colonna su cui attivare la modifica.
     */
    private void selezionaEModificaDocente(Docente docente, TableColumn<Docente, ?> col) {
        Platform.runLater(() -> {
            if (docente == null || docente != rigaNuova) {
                return;
            }
            int indice = tableViewDocenti.getItems().indexOf(docente);
            if (indice < 0) {
                return;
            }
            tableViewDocenti.layout();
            tableViewDocenti.getSelectionModel().clearSelection();
            tableViewDocenti.getFocusModel().focus(indice, col);
            tableViewDocenti.getSelectionModel().select(indice);
            tableViewDocenti.scrollTo(indice);

            Platform.runLater(() -> {
                if (rigaNuova == null || docente != rigaNuova) {
                    return;
                }
                int idxAggiornato = tableViewDocenti.getItems().indexOf(docente);
                if (idxAggiornato < 0) {
                    return;
                }
                tableViewDocenti.getSelectionModel().clearSelection();
                tableViewDocenti.getSelectionModel().select(idxAggiornato);
                tableViewDocenti.getFocusModel().focus(idxAggiornato, col);
                tableViewDocenti.requestFocus();
                tableViewDocenti.edit(idxAggiornato, col);
            });
        });
    }

    /**
     * @brief Salva nella bozza corrente il testo digitato per la colonna indicata.
     *
     * @pre @c col != null
     * @post Aggiorna @c bozzaNome, @c bozzaCognome o @c bozzaEmail con @c testo.
     *
     * @param[in] col Colonna in editing sulla riga bozza.
     * @param[in] testo Valore testuale da memorizzare nella bozza.
     */
    private void salvaBozzaTesto(TableColumn<Docente, String> col, String testo) {
        if (col == colNome) bozzaNome = testo;
        else if (col == colCognome) bozzaCognome = testo;
        else if (col == colEmail) bozzaEmail = testo;
    }

    /**
     * @brief Azzera il riferimento alla riga bozza e i campi temporanei di inserimento.
     *
     * @post @c rigaNuova == null && bozzaNome.isEmpty() && bozzaCognome.isEmpty() && bozzaEmail.isEmpty()
     */
    private void resetBozza() {
        rigaNuova = null;
        bozzaNome = "";
        bozzaCognome = "";
        bozzaEmail = "";
    }

    /**
     * @brief Determina se una cella può essere modificata nello stato corrente della tabella.
     *
     * @post Se @c d == null restituisce @c false; se @c rigaNuova != null consente l'editing
     *       solo su @c rigaNuova; altrimenti consente l'editing solo su @c colNome e @c colCognome
     *       (poiché l'e-mail è identificativo immutabile).
     *
     * @param[in] d Docente associato alla riga.
     * @param[in] col Colonna su cui si richiede l'editing.
     * @return @c true se la cella è modificabile, @c false altrimenti.
     */
    private boolean isCellaModificabile(Docente d, TableColumn<Docente, String> col) {
        if (d == null) {
            return false;
        }
        if (rigaNuova != null) {
            return d == rigaNuova;
        }
        return col == colNome || col == colCognome;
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
    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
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

        if (tableViewDocenti != null && tableViewDocenti.getScene() != null
                && tableViewDocenti.getScene().getWindow() != null) {
            alert.initOwner(tableViewDocenti.getScene().getWindow());
        }

        alert.showAndWait();
    }
}