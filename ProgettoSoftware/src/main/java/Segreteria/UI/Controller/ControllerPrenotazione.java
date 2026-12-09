/**
 * @file ControllerPrenotazione.java
 * @brief Controller MVC per la gestione delle prenotazioni delle aule.
 *
 * @details Coordina l'interazione tra ViewPrenotazione e i servizi di dominio
 * (GestionePrenotazione, GestioneDocente, GestioneAula) per la visualizzazione,
 * ricerca, creazione, modifica, eliminazione e pulizia delle prenotazioni.
 *
 * @invariant gestorePrenotazioni != null
 * @invariant gestoreDocenti != null
 * @invariant gestoreAule != null
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.UI.Controller;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import Segreteria.Repository.RepositoryFactory;
import Segreteria.Service.GestioneAula;
import Segreteria.Service.GestioneDocente;
import Segreteria.Service.GestionePrenotazione;
import Segreteria.Service.Gestore;
import Segreteria.Service.GestoreModificabile;
import java.io.IOException;
import java.net.URL;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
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

public class ControllerPrenotazione implements Initializable {

    private Gestore<String, Prenotazione> gestorePrenotazioni;
    private GestoreModificabile<String, Docente> gestoreDocente;
    private GestoreModificabile<String, Aula> gestoreAule;

    private Prenotazione rigaModificabile = null;
    private String bozzaid = "";
    private String bozzaTipoAttività = "";
    private String bozzaDenominazione = "";
    private String bozzaDocente = "";
    private String bozzaAula = "";
    private LocalDate bozzaData = null;
    private LocalTime bozzaOraInizio = null;
    private LocalTime bozzaOraFine = null;
    private boolean bozzaRicorrente = false;

    private ObservableList<Prenotazione> listaPrenotazioni;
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
    private TableColumn<Prenotazione, LocalDate> colData;
    @FXML
    private TableColumn<Prenotazione, LocalTime> colOraInizio;
    @FXML
    private TableColumn<Prenotazione, LocalTime> colOraFine;
    @FXML
    private TableColumn<Prenotazione, Boolean> colRicorrente;
    @FXML
    private TableColumn<Prenotazione, String> colActions;

    /**
     * @brief Costruttore della classe ControllerPrenotazione.
     *
     * @details Associa il controller ai servizi di dominio necessari per gestire
     * le prenotazioni e popolare i selettori di docenti e aule nei form.
     *
     * @pre gp != null
     * @pre gd != null
     * @pre ga != null
     * @post this.gestorePrenotazioni == gp && this.gestoreDocenti == gd && this.gestoreAule == ga
     *
     * @param[in] gp Servizio per la gestione delle prenotazioni.
     * @param[in] gd Servizio per la gestione dei docenti.
     * @param[in] ga Servizio per la gestione delle aule.
     */
    
    public ControllerPrenotazione(GestioneAula gestoreAule, GestioneDocente gestoreDocente) {
        this.gestorePrenotazioni = new GestionePrenotazione();
        this.gestoreDocente = gestoreDocente;
        this.gestoreAule = gestoreAule;
    }

    /**
     * @brief Avvia la vista di gestione delle prenotazioni.
     *
     * @details Carica l'elenco aggiornato delle prenotazioni e rende visibile
     * ViewPrenotazione.
     *
     * @pre prenotazioneView != null
     * @post La tabella delle prenotazioni è popolata e la schermata è visibile.
     */
    public void avvia() {
      caricaPrenotazioni();
    }

    /**
     * @brief Carica tutte le prenotazioni dal servizio e aggiorna la vista.
     *
     * @pre prenotazioneView != null
     * @post La tabella in ViewPrenotazione riflette tutte le prenotazioni presenti in archivio.
     */
    public void caricaPrenotazioni() {
        listaPrenotazioni.setAll(gestorePrenotazioni.getTutti());
        tableViewPrenotazioni.refresh();
    }

    /**
     * @brief Apre il form per l'inserimento di una nuova prenotazione.
     *
     * @details Popola il form con l'elenco aggiornato dei docenti e delle aule disponibili.
     *
     * @pre prenotazioneView != null
     * @post Il form di creazione prenotazione è visualizzato all'utente.
     */
    @FXML
    public void aggiungiPrenotazione() {
        if (rigaModificabile != null ) // se c' è una riga modificabile si sposta su quella 
        {int indiceCorrente = tableViewPrenotazioni.getItems().indexOf(rigaModificabile);
            if(indiceCorrente >=0)
            {
                tableViewPrenotazioni.getSelectionModel().select(indiceCorrente);
                Platform.runLater(()->tableViewPrenotazioni.edit(indiceCorrente,colDenominazione));
            }
            return;
        }
        Docente dummyDocente = new Docente("bozza@temp.local", "-", "-");
        Aula dummyAula = new Aula("AUL-TEMP", "Aula Dummy", "Temp", "1", 10);

        // Creazione dell'oggetto bozza
        rigaModificabile = new Prenotazione("Lezione", "-", dummyDocente, dummyAula, LocalDate.now(), LocalTime.MIN, LocalTime.MAX, false);
        listaPrenotazioni.add(rigaModificabile);

        // Selezione e attivazione editing
        int ultimoIndice = tableViewPrenotazioni.getItems().indexOf(rigaModificabile);
        tableViewPrenotazioni.getSelectionModel().select(ultimoIndice);
        tableViewPrenotazioni.scrollTo(ultimoIndice);

        Platform.runLater(() -> {
            tableViewPrenotazioni.requestFocus();
            tableViewPrenotazioni.edit(ultimoIndice, colDenominazione);
        });
    }
    
    
    
        
    

    /**
     * @brief Registra una nuova prenotazione verificando validità e assenza di conflitti.
     *
     * @pre p != null
     * @post Se valida e priva di sovrapposizioni, la prenotazione è salvata in archivio e la vista è aggiornata; altrimenti viene mostrato un messaggio di errore.
     *
     * @param[in] p Prenotazione da inserire.
     */
    public void salvaPrenotazione(Prenotazione p) {
        try{
            if(gestorePrenotazioni.aggiungi(p))
            {
                gestorePrenotazioni.salva();
                rigaModificabile= null;    // reset della bozza 
                bozzaTipoAttività= "";
                bozzaDenominazione= "";
                caricaPrenotazioni();
            }
            else 
            {
                mostraAlert(Alert.AlertType.ERROR,"Errore","Impossibile aggiungere la prenotazione");
            }
        }catch (Exception e){
            mostraAlert(Alert.AlertType.ERROR, "Errore Salvataggio", e.getMessage());
        }
    }

    /**
     * @brief Apre il form per la modifica di una prenotazione esistente.
     *
     * @pre prenotazioneView != null
     * @pre p != null
     * @post Il form di modifica è visualizzato e precompilato con i dati della prenotazione selezionata.
     *
     * @param[in] p Prenotazione selezionata da modificare.
     */
    public void apriFormModificaPrenotazione(Prenotazione p) {
        System.out.println("Modifica richiesta per " + p.getCodice());
       
    }

    /**
     * @brief Aggiorna i dati di una prenotazione esistente.
     *
     * @pre vecchia != null
     * @pre nuova != null
     * @post Se valida e priva di conflitti, la prenotazione è aggiornata in archivio e la vista è ricaricata; altrimenti viene mostrato un messaggio di errore.
     *
     * @param[in] vecchia Riferimento alla prenotazione originale.
     * @param[in] nuova Oggetto contenente i nuovi dati della prenotazione.
     */
    public void aggiornaPrenotazione(Prenotazione vecchia, Prenotazione nuova) {
        try{
            if (gestorePrenotazioni.modifica(nuova))
            {
                gestorePrenotazioni.salva();
                caricaPrenotazioni();
            }
        }catch (RuntimeException e )
        {
           mostraAlert(Alert.AlertType.ERROR, "Errore modifica", e.getMessage()); 
        }
    }

    /**
     * @brief Elimina una prenotazione dall'archivio previa conferma dell'utente.
     *
     * @pre p != null
     * @post La prenotazione è rimossa dall'archivio e la tabella in ViewPrenotazione è aggiornata.
     *
     * @param[in] p Prenotazione da eliminare.
     */
    public void eliminaPrenotazione(Prenotazione p) {
        if(p==null) return;
        Alert conferma= new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("conferma eliminazione");
        conferma.setHeaderText(null);
        conferma.setContentText("Vuoi davvero eliminare la prenotazione " + p.getDenominazione() + " ?" );
    }

    /**
     * @brief Rimuove tutte le prenotazioni scadute e aggiorna la vista.
     *
     * @pre prenotazioneView != null
     * @post Nessuna prenotazione scaduta è presente in archivio e la tabella è aggiornata.
     */
    public void eseguiPuliziaScadute() {
        caricaPrenotazioni();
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
        listaPrenotazioni = FXCollections.observableArrayList();
        listaFiltrata= new FilteredList<>(listaPrenotazioni , p-> true );
        tableViewPrenotazioni.setItems(listaFiltrata);


        try 
        {
            gestorePrenotazioni.carica();
            caricaPrenotazioni();
        } catch(RuntimeException e)
        {
            mostraAlert(Alert.AlertType.ERROR, "Errore caricamento", e.getMessage());
        }
        
        tableViewPrenotazioni.setEditable(true);
        
        
        // Setup Colonne
        colId.setCellValueFactory(r-> new SimpleStringProperty (r.getValue().getCodice()));
        colTipoAttivita.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getTipoAttivita()));
        colDenominazione.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getDenominazione()));
        colDocente.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getDocente().getNome() + " " + r.getValue().getDocente().getCognome()));
        colAula.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getAula().getNome() + " [" + r.getValue().getAula().getCodice() + "]"));
        colData.setCellValueFactory(r -> new SimpleObjectProperty(r.getValue().getData().toString()));
        colOraInizio.setCellValueFactory(r -> new SimpleObjectProperty(r.getValue().getOraInizio().toString()));
        colOraFine.setCellValueFactory(r -> new SimpleObjectProperty(r.getValue().getOraFine().toString()));
        colRicorrente.setCellValueFactory(r -> new SimpleObjectProperty(r.getValue().isRicorrente() ? "SÌ" : "NO"));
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
     * @brief Apre la vista dedicata alla gestione completa delle aule.
     *
     * @post La sezione Gestione Aule è inizializzata e visualizzata tramite ControllerAula.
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
     * @brief Apre la vista dedicata alla gestione completa dei docenti.
     *
     * @post La sezione Gestione Docenti è inizializzata e visualizzata tramite ControllerDocenti.
     */
    @FXML
    private void apriGestioneDocenti(ActionEvent event) {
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
     * @brief Filtra le prenotazioni in base al testo fornito e aggiorna la vista.
     *
     * @pre prenotazioneView != null
     * @pre testo != null
     * @post La tabella in ViewPrenotazione mostra solo le prenotazioni corrispondenti al filtro.
     *
     * @param[in] testo Criterio di ricerca testuale (docente, aula, data, denominazione o tipo attività).
     */
    @FXML
    private void cercaPrenotazioni(KeyEvent event) {
        String testo = searchField.getText();
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);
        listaFiltrata.setPredicate(p -> {
            if (filtro.isEmpty()) return true;
            return p.getDenominazione().toLowerCase().contains(filtro) ||
                   p.getTipoAttivita().toLowerCase().contains(filtro) ||
                   p.getDocente().getNome().toLowerCase().contains(filtro) ||
                   p.getAula().getNome().toLowerCase().contains(filtro);
        });
    }
    
    
    
       private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
   
}
