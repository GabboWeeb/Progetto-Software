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
import Segreteria.Service.GestionePrenotazione;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.Callback;
import javafx.util.converter.DefaultStringConverter;

public class ControllerDocente implements Initializable {

    private GestioneDocente gestoreDocenti;
    private GestionePrenotazione gestorePrenotazioni;
    
    private Docente rigaModificabile = null;
    private ObservableList<Docente> listaDocenti;
    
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
    //public ControllerDocente(GestioneDocente gd, GestionePrenotazione gp) {
    //    this.gestoreDocenti = gd;
    //    this.gestorePrenotazioni = gp;
    //}

    /**
     * @brief Carica tutti i docenti presenti in archivio e aggiorna la tabella della vista.
     *
     * @pre view != null
     * @post La tabella in ViewDocente riflette l'elenco completo dei docenti correnti.
     */
    public void caricaVista() {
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
    }

    /**
     * @brief Annulla l'operazione corrente di inserimento o modifica chiudendo il form.
     *
     * @pre view != null
     * @post Il form aperto nella vista viene chiuso senza applicare modifiche all'archivio.
     */
    public void annullaOperazione() {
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
        listaDocenti = FXCollections.observableArrayList(/* gestoreDocenti.getTutti() */);
        tableViewDocenti.setItems(listaDocenti);

        // 1. Configurazione Colonne e Editing
        tableViewDocenti.setEditable(true);

        colNome.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getNome()));
        colCognome.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getCognome()));
        colEmail.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getEmail()));

        // CellFactory condivisa per Nome, Cognome ed Email (attiva SOLO su rigaModificabile)
        Callback<TableColumn<Docente, String>, TableCell<Docente, String>> cellFactorySingolaRiga =
            col -> {
                TextFieldTableCell<Docente, String> cell =
                    new TextFieldTableCell<Docente, String>(new DefaultStringConverter()) {
                        @Override
                        public void startEdit() {
                            if (getTableRow() != null && getTableRow().getItem() == rigaModificabile) {
                                super.startEdit();

                                if (getGraphic() instanceof TextField) {
                                    TextField textField = (TextField) getGraphic();
                                    textField.setMaxWidth(Double.MAX_VALUE);
                                    textField.prefWidthProperty().bind(this.widthProperty());

                                    // INVIO: conferma il campo e passa al successivo (o salva su Email)
                                    textField.setOnAction(e -> {
                                        e.consume();
                                        int riga = getIndex();
                                        String testo = textField.getText() != null ? textField.getText().trim() : "";
                                        commitEdit(testo);

                                        if (riga >= 0 && riga < tableViewDocenti.getItems().size()) {
                                            if (col == colNome) {
                                                Platform.runLater(() -> tableViewDocenti.edit(riga, colCognome));
                                            } else if (col == colCognome) {
                                                Platform.runLater(() -> tableViewDocenti.edit(riga, colEmail));
                                            } else if (col == colEmail) {
                                                Docente d = tableViewDocenti.getItems().get(riga);
                                                Platform.runLater(() -> confermaORichiediCampi(d, riga));
                                            }
                                        }
                                    });

                                    if (textField.getUserData() == null) {
                                        textField.setUserData(true);

                                        // Cambio focus: salva il testo nel Docente senza ricostruire la riga
                                        textField.focusedProperty().addListener((obs, eraAttivo, oraAttivo) -> {
                                            if (!oraAttivo && isEditing()) {
                                                String testo = textField.getText() != null ? textField.getText().trim() : "";
                                                Docente d = getTableRow() != null ? (Docente) getTableRow().getItem() : null;
                                                if (d != null) {
                                                    if (col == colNome) d.setNome(testo);
                                                    else if (col == colCognome) d.setCognome(testo);
                                                    else if (col == colEmail) d.setEmail(testo);
                                                }
                                                cancelEdit();
                                            }
                                        });

                                        // ESC: annulla l'inserimento ed elimina la riga temporanea
                                        textField.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                                            if (e.getCode() == KeyCode.ESCAPE) {
                                                e.consume();
                                                Docente daRimuovere = rigaModificabile;
                                                rigaModificabile = null;
                                                cancelEdit();
                                                if (daRimuovere != null) {
                                                    listaDocenti.remove(daRimuovere);
                                                }
                                            }
                                        });
                                    }
                                }
                            }
                        }
                    };

                // Permette di aprire la cella della nuova riga anche con un solo click
                cell.setOnMouseClicked(e -> {
                    if (!cell.isEmpty()
                            && !cell.isEditing()
                            && cell.getTableRow() != null
                            && cell.getTableRow().getItem() == rigaModificabile) {
                        tableViewDocenti.edit(cell.getIndex(), col);
                    }
                });

                return cell;
            };

        // Applica la factory a TUTTE E TRE le colonne dati
        colNome.setCellFactory(cellFactorySingolaRiga);
        colCognome.setCellFactory(cellFactorySingolaRiga);
        colEmail.setCellFactory(cellFactorySingolaRiga);

        colNome.setOnEditCommit(event -> event.getRowValue().setNome(event.getNewValue()));
        colCognome.setOnEditCommit(event -> event.getRowValue().setCognome(event.getNewValue()));
        colEmail.setOnEditCommit(event -> event.getRowValue().setEmail(event.getNewValue()));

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
                        rigaModificabile = null;
                    } else {
                        gestoreDocenti.rimuovi(docente.getEmail());
                    }
                    getTableView().getItems().remove(idx);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnRemove);
            }
        });

        // 3. Orologio di Sistema
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE dd MMMM yyyy HH:mm");
        lblDateTime.setText(LocalDateTime.now().format(formatter));

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            lblDateTime.setText(LocalDateTime.now().format(formatter));
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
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
        if (rigaModificabile != null) {
            int indiceCorrente = listaDocenti.indexOf(rigaModificabile);
            tableViewDocenti.getSelectionModel().select(indiceCorrente);
            Platform.runLater(() -> tableViewDocenti.edit(indiceCorrente, colNome));
            return;
        }

        Docente nuovoDocente = new Docente("", "", "");
        rigaModificabile = nuovoDocente;
        listaDocenti.add(nuovoDocente);

        int ultimoIndice = listaDocenti.size() - 1;
        tableViewDocenti.getSelectionModel().select(ultimoIndice);
        tableViewDocenti.scrollTo(ultimoIndice);

        // Avvia l'editing dopo che la TableView ha creato graficamente la nuova riga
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
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Campi mancanti");
            alert.setHeaderText(null);
            alert.setContentText("Inserisci Nome, Cognome ed E-mail prima di confermare (oppure premi ESC per annullare).");
            alert.showAndWait();

            TableColumn<Docente, String> primaVuota = nomeVuoto ? colNome : (cognomeVuoto ? colCognome : colEmail);
            Platform.runLater(() -> tableViewDocenti.edit(riga, primaVuota));
        } else {
            rigaModificabile = null;
            tableViewDocenti.edit(-1, null);
            tableViewDocenti.refresh();
            gestoreDocenti.aggiungi(d); // adatta ai parametri del tuo metodo
        }
    }
}
