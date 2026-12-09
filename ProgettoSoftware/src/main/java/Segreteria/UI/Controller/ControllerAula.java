/**
 * @file ControllerAula.java
 * @brief Controller MVC per la gestione delle aule.
 *
 * @details Coordina le interazioni tra la vista ViewAula e i servizi
 * GestioneAula e GestionePrenotazione, gestendo caricamento, ricerca,
 * inserimento, modifica ed eliminazione (con controllo delle prenotazioni
 * associate) delle aule universitarie.
 *
 * @invariant gestoreAule != null
 * @invariant gestorePrenotazioni != null
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.UI.Controller;

import javafx.fxml.FXML;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import Segreteria.Model.Aula;
import Segreteria.Service.GestioneAula;
import Segreteria.Service.GestoreModificabile;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;

public class ControllerAula implements Initializable {

    private GestoreModificabile<String, Aula> gestoreAule;
    
    private Aula rigaModificabile = null;
    private String bozzaNome = "";
    private String bozzaEdificio = "";
    private String bozzaPiano = "";
    private int bozzaCapienza;
    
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
    
    /**
     * @brief Costruttore della classe ControllerAula.
     *
     * @details Associa il controller ai servizi di gestione delle aule e delle
     * prenotazioni necessari per eseguire le operazioni CRUD e i controlli
     * di integrità referenziale.
     *
     * @post this.gestoreAule != null
     *
     * 
     */
    public ControllerAula() {
        this.gestoreAule = new GestioneAula();
    }

    /**
     * @brief Carica tutte le aule presenti in archivio e aggiorna la tabella della vista.
     *
     * @post La tabella in ViewAula riflette l'elenco completo delle aule correnti.
     */
    public void caricaVista() {
        listaAule.setAll(gestoreAule.getTutti());
        tableViewAule.refresh();
    }

    /**
     * @brief Filtra le aule in base al testo fornito e aggiorna la vista con i risultati.
     *
     * @pre view != null
     * @pre testo != null
     * @post La tabella in ViewAula mostra solo le aule corrispondenti al criterio di ricerca.
     *
     * @param[in] testo Criterio di ricerca testuale (codice, nome o capienza minima).
     */
    @FXML
    public void cercaAule(KeyEvent event) {
        String testo = searchField.getText();
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);

        listaFiltrata.setPredicate(aula -> {
            if (filtro.isEmpty() || aula == rigaModificabile) {
                return true;
            }
            return contiene(aula.getCodice(), filtro)
                    || contiene(aula.getNome(), filtro)
                    || contiene(aula.getCapienza(), filtro);
        });
    }

    /**
     * @brief Valida e aggiunge una nuova aula all'archivio, aggiornando vista e persistenza.
     *
     * @details Delega la validazione a GestioneAula; in caso di esito positivo salva
     * le modifiche, chiude il form e mostra un messaggio di conferma, altrimenti
     * segnala l'errore sulla vista.
     *
     * @pre view != null
     * @post Se i dati sono validi e l'aula non esiste già, viene inserita, salvata e mostrata in tabella.
     *
     * @param[in] nome     Nome dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano    Piano dell'edificio.
     * @param[in] capienza Numero massimo di posti disponibili.
     */
    @FXML
    public void aggiungiAula() {
        if (searchField != null && !searchField.getText().isEmpty()) {
            searchField.clear();
            listaFiltrata.setPredicate(d -> true);
        }

        if (rigaModificabile != null) {
            int indiceCorrente = tableViewAule.getItems().indexOf(rigaModificabile);
            if (indiceCorrente >= 0) {
                tableViewAule.getSelectionModel().select(indiceCorrente);
                Platform.runLater(() -> tableViewAule.edit(indiceCorrente, colNome));
            }
            return;
        }

        bozzaNome = "";
        bozzaEdificio = "";
        bozzaPiano = "";
        bozzaCapienza = 0;
        rigaModificabile = new Aula("-", "-", "-", 0);
        listaAule.add(rigaModificabile);

        int ultimoIndice = tableViewAule.getItems().indexOf(rigaModificabile);
        tableViewAule.getSelectionModel().select(ultimoIndice);
        tableViewAule.scrollTo(ultimoIndice);

        Platform.runLater(() -> {
            tableViewAule.requestFocus();
            tableViewAule.edit(ultimoIndice, colNome);
        });
    }
    
    private void confermaORichiediCampi(int riga) {
        boolean codiceVuoto = bozzaCodice == null || bozzaCodice.trim().isEmpty();
        boolean nomeVuoto = bozzaNome == null || bozzaNome.trim().isEmpty();
        boolean edificioVuoto = bozzaEdificio == null || bozzaEdificio.trim().isEmpty();
        boolean pianoVuoto = bozzaPiano == null || bozzaPiano.trim().isEmpty();
        boolean capienzaVuota = bozzaCapienza == null || bozzaCapienza.trim().isEmpty();

        if (codiceVuoto || nomeVuoto || edificioVuoto || pianoVuoto || capienzaVuota) {
            mostraAlert(Alert.AlertType.WARNING, "Campi mancanti",
                    "Inserisci codice, nome, edificio, piano e capienza prima di confermare (oppure premi ESC per annullare).");

            TableColumn<Aula, String> primaVuota = codiceVuoto ? colCodice : (nomeVuoto ? colNome : colEdificio);
            Platform.runLater(() -> tableViewAula.edit(riga, primaVuota));
            return;
        }

        try {
            Aula nuovaaula = new Aula(bozzaNome, bozzaEdificio, bozzaPiano, bozzaCapienza);
            if (!gestoreAule.aggiungi(nuovaaula)) {
                mostraAlert(Alert.AlertType.ERROR, "Aula già presente",
                        "Esiste già un'aula registrata con questo codice");
                Platform.runLater(() -> tableViewAule.edit(riga, colCodice));
                return;
            }
            gestoreAule.salva();
            rigaModificabile = null;
            bozzaCodice = "";
            bozzaNome = "";
            bozzaEdificio = "";
            bozzaPiano = "";
            bozzaCapienza = "";
            tableViewAule.edit(-1, null);
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Dati non validi", e.getMessage());
            Platform.runLater(() -> tableViewAule.edit(riga, colCodice));
        }
    }
    
    /**
     * @brief Modifica i dati di un'aula esistente identificata dal codice.
     *
     * @details Valida i nuovi dati, aggiorna l'aula tramite GestioneAula, persiste
     * le modifiche e aggiorna la vista; in caso di errore mostra un avviso all'utente.
     *
     * @pre view != null
     * @pre codice != null && !codice.trim().isEmpty()
     * @post Se i dati sono validi e l'aula esiste, i suoi campi risultano aggiornati in memoria e su file.
     *
     * @param[in] codice   Codice identificativo univoco dell'aula da modificare.
     * @param[in] nome     Nuovo nome dell'aula.
     * @param[in] edificio Nuovo edificio dell'aula.
     * @param[in] piano    Nuovo piano dell'aula.
     * @param[in] capienza Nuova capienza dell'aula.
     */
    public void modificaAula(String codice, String nome, String edificio, String piano, int capienza) {
        if (codice == null || codice.trim().isEmpty()) {
            mostraAlert(Alert.AlertType.WARNING, "Modifica Aula", "Codice dell'aula non valida.");
            tableViewAule.refresh();
            return;
        }
        try {
            Aula aggiornato = new Aula(nome, edificio, piano, capienza);
            gestoreAule.modifica(aggiornato);
            gestoreAule.salva();
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore modifica", e.getMessage());
            tableViewAule.refresh();
        }
    }

    /**
     * @brief Elimina un'aula dall'archivio previa conferma dell'utente.
     *
     * @details Verifica eventuali prenotazioni associate tramite GestionePrenotazione,
     * richiede conferma tramite ViewAula e, in caso affermativo, rimuove in cascata
     * le prenotazioni collegate e l'aula stessa, salvando le modifiche.
     *
     * @pre view != null
     * @pre codice != null && !codice.trim().isEmpty()
     * @post Se confermata, l'aula e le relative prenotazioni sono rimosse dall'archivio e la vista è aggiornata.
     *
     * @param[in] codice Codice identificativo dell'aula da eliminare.
     */
    public void eliminaAula(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return;
        }

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);
        conferma.setContentText("Vuoi davvero eliminare l'aula con codice \"" + codice + "\"?");

        Optional<ButtonType> esito = conferma.showAndWait();
        if (esito.isPresent() && esito.get() == ButtonType.OK) {
            try {
                gestoreAule.rimuovi(codice);
                gestoreAule.salva();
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
            listaAule.remove(rigaModificabile);
            rigaModificabile = null;
            bozzaCodice = "";
            bozzaNome = "";
            bozzaEdificio = "";
            bozzaPiano = "";
            bozzaCapienza = 0;
            tableViewAule.edit(-1, null);
        }
    }

    /**
     * @brief Converte una lista di oggetti Aula in righe tabellari pronte per la vista.
     *
     * @pre aule != null
     * @post La lista in ingresso rimane invariata.
     *
     * @param[in] aule Lista delle aule da formattare.
     * @return Lista di array di stringhe, ciascuno rappresentante una riga della tabella (mai null).
     */
    private List<String[]> creaRighe(List<Aula> aule) {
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
        //throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * @brief Apre la vista dedicata alla gestione completa dei docenti.
     *
     * @post La sezione Gestione Docenti è inizializzata e visualizzata tramite ControllerDocente.
     */
    @FXML
    public void apriGestioneDocenti(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Segreteria/UI/View/Docenti.fxml"));
            
            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);
            
            System.out.println("Navigazione verso: Gestione Docenti");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Chiude la sezione corrente e ritorna alla schermata Home.
     *
     * @post La vista prenotazioni è chiusa e il controllo torna a ControllerHome.
     */
    @FXML
    public void apriGestioneHome(ActionEvent event) {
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
    public void apriGestionePrenotazioni(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Segreteria/UI/View/Prenotazioni.fxml"));
            
            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);
            
            System.out.println("Navigazione verso: Gestione Prenotazioni");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}

