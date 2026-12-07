/**
 * @file ControllerDocente.java
 * @brief Controller MVC per la gestione dei docenti.
 *
 * @details Coordina le interazioni tra la vista Docenti e i servizi
 * GestioneDocente, gestendo caricamento, ricerca, inserimento, modifica
 * ed eliminazione dei docenti.
 *
 * @invariant gestoreDocenti != null
 *
 * @date Dicembre 07, 2026
 * @version 1.1
 */
package Segreteria.UI.Controller;

import Segreteria.Model.Docente;
import Segreteria.Service.GestioneDocente;
import Segreteria.Service.GestoreModificabile;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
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

    private GestoreModificabile<String, Docente> gestoreDocenti;

    private Docente rigaModificabile = null;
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
     * @details Inizializza il controller associandolo al servizio GestioneDocente.
     *
     * @post this.gestoreDocenti != null
     */
    public ControllerDocente() {
        this.gestoreDocenti = new GestioneDocente();
    }

    /**
     * @brief Carica tutti i docenti presenti in archivio e aggiorna la tabella della vista.
     *
     * @post La tabella riflette l'elenco completo dei docenti correnti.
     */
    public void caricaVista() {
        listaDocenti.setAll(gestoreDocenti.getTutti());
        tableViewDocenti.refresh();
    }

    /**
     * @brief Modifica i dati anagrafici di un docente esistente identificato dall'email.
     *
     * @details Valida i nuovi dati, aggiorna il docente tramite GestioneDocente, persiste
     * le modifiche e aggiorna la vista; in caso di errore mostra un avviso all'utente.
     *
     * @pre email != null && !email.trim().isEmpty()
     * @post Se i dati sono validi e il docente esiste, nome e cognome risultano aggiornati in memoria e su file.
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
            Docente aggiornato = new Docente(email, nome, cognome);
            gestoreDocenti.modifica(aggiornato);
            gestoreDocenti.salva();
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore modifica", e.getMessage());
            tableViewDocenti.refresh();
        }
    }

    /**
     * @brief Elimina un docente dall'archivio previa conferma dell'utente.
     *
     * @pre email != null && !email.trim().isEmpty()
     * @post Se confermata, il docente è rimosso dall'archivio e la vista è aggiornata.
     *
     * @param[in] email: Indirizzo email identificativo del docente da eliminare.
     */
    public void eliminaDocente(String email) {
        if (email == null || email.trim().isEmpty()) {
            return;
        }

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);
        conferma.setContentText("Vuoi davvero eliminare il docente con email \"" + email + "\"?");

        Optional<ButtonType> esito = conferma.showAndWait();
        if (esito.isPresent() && esito.get() == ButtonType.OK) {
            try {
                gestoreDocenti.rimuovi(email);
                gestoreDocenti.salva();
                caricaVista();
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
        if (rigaModificabile != null) {
            listaDocenti.remove(rigaModificabile);
            rigaModificabile = null;
            bozzaNome = "";
            bozzaCognome = "";
            bozzaEmail = "";
            tableViewDocenti.edit(-1, null);
        }
    }

    /**
     * @brief Converte una lista di oggetti Docente in righe tabellari pronte per la vista.
     *
     * @pre docenti != null
     * @post La lista in ingresso rimane invariata.
     *
     * @param[in] docenti: Lista dei docenti da formattare.
     * @return Lista di array di stringhe, ciascuno rappresentante una riga della tabella.
     */
    private List<String[]> creaRighe(List<Docente> docenti) {
        return null;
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
        tableViewDocenti.setItems(listaFiltrata);

        // Caricamento iniziale da archivio
        try {
            gestoreDocenti.carica();
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore caricamento",
                    "Impossibile caricare i docenti salvati: " + e.getMessage());
        }

        // 1. Configurazione Colonne e Editing inline
        tableViewDocenti.setEditable(true);

        colNome.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaModificabile ? bozzaNome : r.getValue().getNome()));
        colCognome.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaModificabile ? bozzaCognome : r.getValue().getCognome()));
        colEmail.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaModificabile ? bozzaEmail : r.getValue().getEmail()));

        Callback<TableColumn<Docente, String>, TableCell<Docente, String>> cellFactorySingolaRiga =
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
                                        String testo = textField.getText() != null ? textField.getText().trim() : "";
                                        Docente corrente = (riga >= 0 && riga < tableViewDocenti.getItems().size())
                                                ? tableViewDocenti.getItems().get(riga)
                                                : null;

                                        commitEdit(testo);

                                        // Avanza tra le colonne solo durante l'inserimento di una nuova riga
                                        if (corrente != null && corrente == rigaModificabile) {
                                            if (col == colNome) {
                                                Platform.runLater(() -> tableViewDocenti.edit(riga, colCognome));
                                            } else if (col == colCognome) {
                                                Platform.runLater(() -> tableViewDocenti.edit(riga, colEmail));
                                            } else if (col == colEmail) {
                                                Platform.runLater(() -> confermaORichiediCampi(riga));
                                            }
                                        }
                                    });

                                    if (textField.getUserData() == null) {
                                        textField.setUserData(true);

                                        // Cambio focus: salva la modifica e chiude l'editor
                                        textField.focusedProperty().addListener((obs, eraAttivo, oraAttivo) -> {
                                            if (!oraAttivo && isEditing()) {
                                                String testo = textField.getText() != null ? textField.getText().trim() : "";
                                                Docente item = getTableRow() != null ? (Docente) getTableRow().getItem() : null;

                                                if (item == rigaModificabile && item != null) {
                                                    if (col == colNome) bozzaNome = testo;
                                                    else if (col == colCognome) bozzaCognome = testo;
                                                    else if (col == colEmail) bozzaEmail = testo;
                                                    cancelEdit();
                                                } else if (item != null) {
                                                    String valoreAttuale = (col == colNome) ? item.getNome() : item.getCognome();
                                                    cancelEdit();
                                                    if (!testo.equals(valoreAttuale != null ? valoreAttuale.trim() : "")) {
                                                        String nuovoNome = (col == colNome) ? testo : item.getNome();
                                                        String nuovoCognome = (col == colCognome) ? testo : item.getCognome();
                                                        Platform.runLater(() -> modificaDocente(item.getEmail(), nuovoNome, nuovoCognome));
                                                    }
                                                }
                                            }
                                        });

                                        // ESC: annulla l'inserimento solo se è una riga nuova, altrimenti ripristina la cella
                                        textField.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                                            if (e.getCode() == KeyCode.ESCAPE) {
                                                e.consume();
                                                Docente item = getTableRow() != null ? (Docente) getTableRow().getItem() : null;
                                                cancelEdit();
                                                if (item == rigaModificabile) {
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
                                if (d == rigaModificabile) {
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

                // Singolo click sulla riga in inserimento, doppio click su nome/cognome delle righe salvate
                cell.setOnMouseClicked(e -> {
                    if (!cell.isEmpty() && !cell.isEditing() && cell.getTableRow() != null) {
                        Docente d = (Docente) cell.getTableRow().getItem();
                        if (d == rigaModificabile || (e.getClickCount() == 2 && isCellaModificabile(d, col))) {
                            tableViewDocenti.edit(cell.getIndex(), col);
                        }
                    }
                });

                return cell;
            };

        colNome.setCellFactory(cellFactorySingolaRiga);
        colCognome.setCellFactory(cellFactorySingolaRiga);
        colEmail.setCellFactory(cellFactorySingolaRiga);

        colNome.setOnEditCommit(event -> {
            Docente d = event.getRowValue();
            String nuovoNome = event.getNewValue() != null ? event.getNewValue().trim() : "";
            if (d == rigaModificabile) {
                bozzaNome = nuovoNome;
            } else {
                Platform.runLater(() -> modificaDocente(d.getEmail(), nuovoNome, d.getCognome()));
            }
        });

        colCognome.setOnEditCommit(event -> {
            Docente d = event.getRowValue();
            String nuovoCognome = event.getNewValue() != null ? event.getNewValue().trim() : "";
            if (d == rigaModificabile) {
                bozzaCognome = nuovoCognome;
            } else {
                Platform.runLater(() -> modificaDocente(d.getEmail(), d.getNome(), nuovoCognome));
            }
        });

        colEmail.setOnEditCommit(event -> {
            Docente d = event.getRowValue();
            if (d == rigaModificabile) {
                bozzaEmail = event.getNewValue() != null ? event.getNewValue().trim() : "";
            }
        });

        // 2. Colonna Azioni (Rimozione)
        colActions.setCellFactory(param -> new TableCell<Docente, String>() {
            private final Button btnRemove = new Button("Elimina");

            {
                setAlignment(Pos.CENTER);
                btnRemove.getStyleClass().add("button-action_remove");

                btnRemove.setOnAction(event -> {
                    int idx = getIndex();
                    if (idx < 0 || idx >= getTableView().getItems().size()) {
                        return;
                    }

                    Docente docente = getTableView().getItems().get(idx);
                    tableViewDocenti.edit(-1, null);

                    if (docente == rigaModificabile) {
                        annullaOperazione();
                    } else {
                        eliminaDocente(docente.getEmail());
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnRemove);
            }
        });

        // 3. Orologio di Sistema
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE dd MMMM yyyy HH:mm", Locale.ITALIAN);
        lblDateTime.setText(LocalDateTime.now().format(formatter));

        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event ->
                lblDateTime.setText(LocalDateTime.now().format(formatter))
        ));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
        clockTimeline.play();
    }

    /**
     * @brief Chiude la sezione corrente e ritorna alla schermata Home.
     *
     * @param[in] event: Evento generato dal click sul pulsante Home.
     * @post La vista corrente è chiusa e il controllo torna a Home.fxml.
     */
    @FXML
    private void apriGestioneHome(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Segreteria/UI/View/Home.fxml"));

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);

            System.out.println("Navigazione verso: Gestione Home");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Apre la vista dedicata alla gestione completa delle prenotazioni.
     *
     * @param[in] event: Evento generato dal click sul pulsante Prenotazioni.
     * @post La sezione Gestione Prenotazioni è inizializzata e visualizzata.
     */
    @FXML
    private void apriGestionePrenotazioni(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Segreteria/UI/View/Prenotazioni.fxml"));

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);

            System.out.println("Navigazione verso: Gestione Prenotazioni");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Apre la vista dedicata alla gestione completa delle Aule.
     *
     * @param[in] event: Evento generato dal click sul pulsante Aule.
     * @post La sezione Gestione Aule è inizializzata e visualizzata.
     */
    @FXML
    private void apriGestioneAule(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Segreteria/UI/View/Aule.fxml"));

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);

            System.out.println("Navigazione verso: Gestione Aule");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Filtra i docenti in base al testo digitato nella barra di ricerca.
     *
     * @param[in] event: Evento generato dalla digitazione nel campo di ricerca.
     * @post La tabella mostra solo i docenti corrispondenti al criterio di ricerca.
     */
    @FXML
    private void cercaDocenti(KeyEvent event) {
        String testo = searchField.getText();
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);

        listaFiltrata.setPredicate(docente -> {
            if (filtro.isEmpty() || docente == rigaModificabile) {
                return true;
            }
            return contiene(docente.getNome(), filtro)
                    || contiene(docente.getCognome(), filtro)
                    || contiene(docente.getEmail(), filtro);
        });
    }

    private boolean contiene(String campo, String filtro) {
        return campo != null && campo.toLowerCase(Locale.ROOT).contains(filtro);
    }

    /**
     * @brief Prepara una nuova riga modificabile in tabella per l'inserimento di un docente.
     *
     * @param[in] event: Evento generato dal click sul pulsante di aggiunta docente.
     */
    @FXML
    private void aggiungiDocente(ActionEvent event) {
        if (searchField != null && !searchField.getText().isEmpty()) {
            searchField.clear();
            listaFiltrata.setPredicate(d -> true);
        }

        if (rigaModificabile != null) {
            int indiceCorrente = tableViewDocenti.getItems().indexOf(rigaModificabile);
            if (indiceCorrente >= 0) {
                tableViewDocenti.getSelectionModel().select(indiceCorrente);
                Platform.runLater(() -> tableViewDocenti.edit(indiceCorrente, colNome));
            }
            return;
        }

        bozzaNome = "";
        bozzaCognome = "";
        bozzaEmail = "";
        rigaModificabile = new Docente("bozza@temp.local", "-", "-");
        listaDocenti.add(rigaModificabile);

        int ultimoIndice = tableViewDocenti.getItems().indexOf(rigaModificabile);
        tableViewDocenti.getSelectionModel().select(ultimoIndice);
        tableViewDocenti.scrollTo(ultimoIndice);

        Platform.runLater(() -> {
            tableViewDocenti.requestFocus();
            tableViewDocenti.edit(ultimoIndice, colNome);
        });
    }

    private void confermaORichiediCampi(int riga) {
        boolean nomeVuoto = bozzaNome == null || bozzaNome.trim().isEmpty();
        boolean cognomeVuoto = bozzaCognome == null || bozzaCognome.trim().isEmpty();
        boolean emailVuota = bozzaEmail == null || bozzaEmail.trim().isEmpty();

        if (nomeVuoto || cognomeVuoto || emailVuota) {
            mostraAlert(Alert.AlertType.WARNING, "Campi mancanti",
                    "Inserisci Nome, Cognome ed E-mail prima di confermare (oppure premi ESC per annullare).");

            TableColumn<Docente, String> primaVuota = nomeVuoto ? colNome : (cognomeVuoto ? colCognome : colEmail);
            Platform.runLater(() -> tableViewDocenti.edit(riga, primaVuota));
            return;
        }

        try {
            Docente nuovoDocente = new Docente(bozzaEmail, bozzaNome, bozzaCognome);
            if (!gestoreDocenti.aggiungi(nuovoDocente)) {
                mostraAlert(Alert.AlertType.ERROR, "Docente già presente",
                        "Esiste già un docente registrato con questa e-mail.");
                Platform.runLater(() -> tableViewDocenti.edit(riga, colEmail));
                return;
            }
            gestoreDocenti.salva();
            rigaModificabile = null;
            bozzaNome = "";
            bozzaCognome = "";
            bozzaEmail = "";
            tableViewDocenti.edit(-1, null);
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Dati non validi", e.getMessage());
            Platform.runLater(() -> tableViewDocenti.edit(riga, colEmail));
        }
    }

    private boolean isCellaModificabile(Docente d, TableColumn<Docente, String> col) {
        if (d == null) {
            return false;
        }
        if (rigaModificabile != null) {
            return d == rigaModificabile;
        }
        return col == colNome || col == colCognome;
    }

    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}