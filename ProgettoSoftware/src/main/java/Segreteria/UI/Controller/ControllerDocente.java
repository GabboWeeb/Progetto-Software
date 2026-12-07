/**
 * @file ControllerDocente.java
 * @brief Controller MVC per la gestione dei docenti.
 *
 * @details Coordina le interazioni tra la vista ViewDocente e i servizi
 * GestioneDocente e GestionePrenotazione, gestendo caricamento, ricerca,
 * inserimento, modifica ed eliminazione (con controllo delle prenotazioni
 * associate) dei docenti.
 *
 * @invariant gestoreDocenti != null
 * @invariant gestorePrenotazioni != null
 *
 * @date Dicembre 05, 2026
 * @version 1.0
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
import javafx.util.Duration;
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
import javafx.util.converter.DefaultStringConverter;

public class ControllerDocente implements Initializable {

    private GestoreModificabile<String, Docente> gestoreDocenti;
    
    private Docente rigaModificabile = null;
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
     * @details Associa il controller ai servizi di gestione dei docenti e delle
     * prenotazioni necessari per eseguire le operazioni CRUD e i controlli
     * di integrità referenziale.
     *
     * @pre gd != null
     * @pre gp != null
     * @post this.gestoreDocenti == gd && this.gestorePrenotazioni == gp
     *
     * @param[in] gd Servizio per la gestione dei docenti.
     * @param[in] gp Servizio per la gestione delle prenotazioni.
     */
    public ControllerDocente() {
        this.gestoreDocenti = new GestioneDocente();
    }

    /**
     * @brief Carica tutti i docenti presenti in archivio e aggiorna la tabella della vista.
     *
     * @pre view != null
     * @post La tabella in ViewDocente riflette l'elenco completo dei docenti correnti.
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
     * @pre view != null
     * @pre email != null && !email.trim().isEmpty()
     * @post Se i dati sono validi e il docente esiste, nome e cognome risultano aggiornati in memoria e su file.
     *
     * @param[in] email   Indirizzo email identificativo del docente da modificare.
     * @param[in] nome    Nuovo nome del docente.
     * @param[in] cognome Nuovo cognome del docente.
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
     * @details Verifica eventuali prenotazioni associate tramite GestionePrenotazione,
     * richiede conferma tramite ViewDocente e, in caso affermativo, rimuove in cascata
     * le prenotazioni collegate e il docente stesso, salvando le modifiche.
     *
     * @pre view != null
     * @pre email != null && !email.trim().isEmpty()
     * @post Se confermata, il docente e le relative prenotazioni sono rimossi dall'archivio e la vista è aggiornata.
     *
     * @param[in] email Indirizzo email identificativo del docente da eliminare.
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
     * @brief Annulla l'operazione corrente di inserimento o modifica chiudendo il form.
     *
     * @pre view != null
     * @post Il form aperto nella vista viene chiuso senza applicare modifiche all'archivio.
     */
    public void annullaOperazione() {
        if (rigaModificabile != null) {
            listaDocenti.remove(rigaModificabile);
            rigaModificabile = null;
            tableViewDocenti.edit(-1, null);
        }
    }

    /**
     * @brief Converte una lista di oggetti Docente in righe tabellari pronte per la vista.
     *
     * @pre docenti != null
     * @post La lista in ingresso rimane invariata.
     *
     * @param[in] docenti Lista dei docenti da formattare.
     * @return Lista di array di stringhe, ciascuno rappresentante una riga della tabella (mai null).
     */
    private List<String[]> creaRighe(List<Docente> docenti) {
        return null;
    }
    
    /**
    * @brief 
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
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

        colNome.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getNome()));
        colCognome.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getCognome()));
        colEmail.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getEmail()));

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
                                                Platform.runLater(() -> confermaORichiediCampi(corrente, riga));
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
                                                    if (col == colNome) item.setNome(testo);
                                                    else if (col == colCognome) item.setCognome(testo);
                                                    else if (col == colEmail) item.setEmail(testo);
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
                                if (col == colNome) setText(d.getNome());
                                else if (col == colCognome) setText(d.getCognome());
                                else if (col == colEmail) setText(d.getEmail());
                            }
                        }
                    };

                // Singolo click: sulla riga in inserimento (e se vuoi, anche su nome/cognome salvati cambiando condizione)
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
                d.setNome(nuovoNome);
            } else {
                Platform.runLater(() -> modificaDocente(d.getEmail(), nuovoNome, d.getCognome()));
            }
        });

        colCognome.setOnEditCommit(event -> {
            Docente d = event.getRowValue();
            String nuovoCognome = event.getNewValue() != null ? event.getNewValue().trim() : "";
            if (d == rigaModificabile) {
                d.setCognome(nuovoCognome);
            } else {
                Platform.runLater(() -> modificaDocente(d.getEmail(), d.getNome(), nuovoCognome));
            }
        });

        colEmail.setOnEditCommit(event -> {
            Docente d = event.getRowValue();
            if (d == rigaModificabile) {
                d.setEmail(event.getNewValue() != null ? event.getNewValue().trim() : "");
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
     * @post La vista prenotazioni è chiusa e il controllo torna a ControllerHome.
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
     * @post La sezione Gestione Prenotazioni è inizializzata e visualizzata tramite ControllerPrenotazione.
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
     * @post La sezione Gestione Aule è inizializzata e visualizzata tramite ControllerAule.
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
     * @brief Filtra i docenti in base al testo fornito e aggiorna la vista con i risultati.
     *
     * @pre view != null
     * @pre testo != null
     * @post La tabella in ViewDocente mostra solo i docenti corrispondenti al criterio di ricerca.
     *
     * @param[in] testo Criterio di ricerca testuale (cognome o email).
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
     * @brief Valida e aggiunge un nuovo docente all'archivio, aggiornando vista e persistenza.
     *
     * @details Delega la validazione a GestioneDocente; in caso di esito positivo salva
     * le modifiche, chiude il form e mostra un messaggio di conferma, altrimenti
     * segnala l'errore sulla vista.
     *
     * @pre view != null
     * @post Se i dati sono validi e l'email non è già registrata, il docente viene inserito, salvato e mostrato in tabella.
     *
     * @param[in] nome    Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @param[in] email   Indirizzo email istituzionale univoco del docente.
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

        Docente nuovoDocente = new Docente("", "", "");
        rigaModificabile = nuovoDocente;
        listaDocenti.add(nuovoDocente);

        int ultimoIndice = tableViewDocenti.getItems().indexOf(nuovoDocente);
        tableViewDocenti.getSelectionModel().select(ultimoIndice);
        tableViewDocenti.scrollTo(ultimoIndice);

        Platform.runLater(() -> {
            tableViewDocenti.requestFocus();
            tableViewDocenti.edit(ultimoIndice, colNome);
        });
    }
    
    private void confermaORichiediCampi(Docente d, int riga) {
        boolean nomeVuoto = d.getNome() == null || d.getNome().trim().isEmpty();
        boolean cognomeVuoto = d.getCognome() == null || d.getCognome().trim().isEmpty();
        boolean emailVuota = d.getEmail() == null || d.getEmail().trim().isEmpty();

        if (nomeVuoto || cognomeVuoto || emailVuota) {
            mostraAlert(Alert.AlertType.WARNING, "Campi mancanti",
                    "Inserisci Nome, Cognome ed E-mail prima di confermare (oppure premi ESC per annullare).");

            TableColumn<Docente, String> primaVuota = nomeVuoto ? colNome : (cognomeVuoto ? colCognome : colEmail);
            Platform.runLater(() -> tableViewDocenti.edit(riga, primaVuota));
            return;
        }

        try {
            gestoreDocenti.aggiungi(d);
            gestoreDocenti.salva();
            rigaModificabile = null;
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
            return d == rigaModificabile; // durante un inserimento è modificabile solo la nuova riga (tutte e 3 le colonne)
        }
        return col == colNome || col == colCognome; // sulle righe salvate solo nome e cognome
    }
    
    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}
