/**
 * @file ControllerDocente.java
 * @brief Controller MVC per la gestione dei docenti.
 *
 * @details Coordina le interazioni tra la vista Docenti e i servizi
 * GestioneDocente, GestioneAula e GestionePrenotazione, gestendo caricamento,
 * ricerca, inserimento, modifica inline di nome e cognome ed eliminazione
 * (con rimozione in cascata delle prenotazioni associate).
 *
 * @invariant gestoreDocenti != null
 * @invariant gestoreAule != null
 * @invariant gestorePrenotazioni != null
 *
 * @date Dicembre 09, 2026
 * @version 1.3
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

    /**
     * @brief Costruttore della classe ControllerDocente.
     *
     * @details Inizializza i servizi GestioneDocente, GestioneAula e
     * GestionePrenotazione (necessario per la gestione dell'integrità
     * referenziale in caso di eliminazione di un docente).
     *
     * @post this.gestoreDocenti != null && this.gestoreAule != null && this.gestorePrenotazioni != null
     */
    public ControllerDocente() {
        this.gestoreDocenti = new GestioneDocente();
        this.gestoreAule = new GestioneAula();
        this.gestorePrenotazioni = new GestionePrenotazione(
                gestoreDocenti::getPerEmail,
                gestoreAule::getPerCodice
        );
    }

    /**
     * @brief Carica tutti i docenti presenti in archivio e aggiorna la tabella della vista.
     *
     * @post La tabella riflette l'elenco completo dei docenti correnti ed eventuali bozze sono azzerate.
     */
    public void caricaDocente() {
        resetBozza();
        listaDocenti.setAll(gestoreDocenti.getTutti());
        tableViewDocenti.refresh();
    }

    /**
     * @brief Modifica i dati anagrafici di un docente esistente identificato dall'email.
     *
     * @details Valida e standardizza i nuovi dati tramite GestioneDocente, aggiorna
     * il docente in memoria e su file e ricarica la vista.
     *
     * @pre email != null && !email.trim().isEmpty()
     * @post Se i dati sono validi e il docente esiste, nome e cognome risultano aggiornati.
     *
     * @param[in] email:   Indirizzo email identificativo del docente da modificare.
     * @param[in] nome:    Nuovo nome del docente.
     * @param[in] cognome: Nuovo cognome del docente.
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
     * @brief Elimina un docente dall'archivio previa conferma dell'utente.
     *
     * @details Avvisa l'utente se esistono prenotazioni collegate al docente e,
     * in caso di conferma, elimina il docente e in cascata le sue prenotazioni.
     *
     * @pre email != null && !email.trim().isEmpty()
     * @post Se confermata, il docente e le sue prenotazioni sono rimossi e la vista è aggiornata.
     *
     * @param[in] email: Indirizzo email identificativo del docente da eliminare.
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
     * @brief Annulla l'operazione corrente di inserimento chiudendo la riga in bozza.
     *
     * @post La riga temporanea viene rimossa dalla tabella senza applicare modifiche all'archivio.
     */
    public void annullaOperazione() {
        if (rigaNuova != null) {
            listaDocenti.remove(rigaNuova);
            resetBozza();
            tableViewDocenti.edit(-1, null);
        }
    }

    private void resetBozza() {
        rigaNuova = null;
        bozzaNome = "";
        bozzaCognome = "";
        bozzaEmail = "";
    }

    /**
     * @brief Inizializza i componenti grafici della vista Docenti, i listener di editing e l'orologio.
     *
     * @param[in] location:  Percorso utilizzato per risolvere i riferimenti relativi dell'oggetto radice.
     * @param[in] resources: Risorse utilizzate per localizzare l'oggetto radice.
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

        // Annulla la riga in bozza premendo ESC anche quando il focus è sulla tabella
        tableViewDocenti.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE && rigaNuova != null) {
                e.consume();
                annullaOperazione();
            }
        });

        // 1. Configurazione Colonne e Editing inline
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

                                    // INVIO: conferma il campo
                                    textField.setOnAction(e -> {
                                        e.consume();
                                        int riga = getIndex();
                                        String testo = pulisci(textField.getText());
                                        Docente corrente = (riga >= 0 && riga < tableViewDocenti.getItems().size())
                                                ? tableViewDocenti.getItems().get(riga)
                                                : null;

                                        commitEdit(testo);

                                        // Avanza tra le colonne solo durante l'inserimento di una nuova riga
                                        if (corrente != null && corrente == rigaNuova) {
                                            if (col == colNome) {
                                                Platform.runLater(() -> tableViewDocenti.edit(riga, colCognome));
                                            } else if (col == colCognome) {
                                                Platform.runLater(() -> tableViewDocenti.edit(riga, colEmail));
                                            } else if (col == colEmail) {
                                                Platform.runLater(ControllerDocente.this::confermaNuovoDocente);
                                            }
                                        }
                                    });

                                    if (textField.getUserData() == null) {
                                        textField.setUserData(true);

                                        // Cambio focus: salva la bozza o applica la modifica su nome/cognome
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

                                        // ESC: annulla l'inserimento della riga nuova, oppure ripristina la cella salvata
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

                // Singolo click sulla riga nuova, doppio click su nome/cognome delle righe salvate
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

        // 2. Colonna Azioni: "Salva" sulla nuova riga, "Elimina" su quelle salvate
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

        // 3. Caricamento dati (dopo aver configurato tutte le colonne)
        try {
            caricaDocente();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore caricamento",
                    "Impossibile caricare i docenti salvati: " + e.getMessage());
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
    private void apriGestionePrenotazioni(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml", "Gestione Prenotazioni");
    }

    @FXML
    private void apriGestioneAule(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Aule.fxml", "Gestione Aule");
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
    private void cercaDocenti(KeyEvent event) {
        applicaFiltroRicerca(searchField != null ? searchField.getText() : "");
    }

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

    /**
     * @brief Prepara una nuova riga modificabile in tabella per l'inserimento di un docente.
     *
     * @param[in] event: Evento generato dal click sul pulsante di aggiunta docente.
     */
    @FXML
    void aggiungiDocente(ActionEvent event) {
        if (searchField != null && searchField.getText() != null && !searchField.getText().isEmpty()) {
            searchField.clear();
            listaFiltrata.setPredicate(d -> true);
        }

        if (rigaNuova != null) {
            int indiceCorrente = tableViewDocenti.getItems().indexOf(rigaNuova);
            if (indiceCorrente >= 0) {
                tableViewDocenti.getSelectionModel().select(indiceCorrente);
                Platform.runLater(() -> tableViewDocenti.edit(indiceCorrente, colNome));
            }
            return;
        }

        bozzaNome = "";
        bozzaCognome = "";
        bozzaEmail = "";
        rigaNuova = new Docente("bozza@temp.local", "-", "-");
        listaDocenti.add(rigaNuova);

        int ultimoIndice = tableViewDocenti.getItems().indexOf(rigaNuova);
        tableViewDocenti.getSelectionModel().select(ultimoIndice);
        tableViewDocenti.scrollTo(ultimoIndice);

        Platform.runLater(() -> {
            tableViewDocenti.requestFocus();
            tableViewDocenti.edit(ultimoIndice, colNome);
        });
    }

    private void confermaNuovoDocente() {
        if (rigaNuova == null) {
            return;
        }

        int riga = tableViewDocenti.getItems().indexOf(rigaNuova);
        boolean nomeVuoto = bozzaNome.isEmpty();
        boolean cognomeVuoto = bozzaCognome.isEmpty();
        boolean emailVuota = bozzaEmail.isEmpty();

        if (nomeVuoto || cognomeVuoto || emailVuota) {
            mostraAlert(Alert.AlertType.WARNING, "Campi mancanti",
                    "Inserisci Nome, Cognome ed E-mail prima di confermare (oppure premi ESC per annullare).");
            if (riga >= 0) {
                TableColumn<Docente, String> primaVuota = nomeVuoto ? colNome : (cognomeVuoto ? colCognome : colEmail);
                Platform.runLater(() -> tableViewDocenti.edit(riga, primaVuota));
            }
            return;
        }

        try {
            Docente nuovoDocente = gestoreDocenti.validaEStandardizza(bozzaNome, bozzaCognome, bozzaEmail);
            if (gestoreDocenti.esisteEmail(nuovoDocente.getEmail()) || !gestoreDocenti.aggiungi(nuovoDocente)) {
                mostraAlert(Alert.AlertType.ERROR, "Docente già presente",
                        "Esiste già un docente registrato con questa e-mail.");
                if (riga >= 0) {
                    Platform.runLater(() -> tableViewDocenti.edit(riga, colEmail));
                }
                return;
            }

            tableViewDocenti.edit(-1, null);
            caricaDocente();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Dati non validi", e.getMessage());
            if (riga >= 0) {
                Platform.runLater(() -> tableViewDocenti.edit(riga, colEmail));
            }
        }
    }

    private void salvaBozzaTesto(TableColumn<Docente, String> col, String testo) {
        if (col == colNome) bozzaNome = testo;
        else if (col == colCognome) bozzaCognome = testo;
        else if (col == colEmail) bozzaEmail = testo;
    }

    private boolean isCellaModificabile(Docente d, TableColumn<Docente, String> col) {
        if (d == null) {
            return false;
        }
        if (rigaNuova != null) {
            return d == rigaNuova;
        }
        return col == colNome || col == colCognome;
    }

    private String pulisci(String valore) {
        return valore != null ? valore.trim() : "";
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