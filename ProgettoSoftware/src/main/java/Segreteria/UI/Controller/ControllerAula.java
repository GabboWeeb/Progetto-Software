/**
 * @file ControllerAula.java
 * @brief Controller MVC per la gestione delle aule.
 * @details Gestisce la tabella, la ricerca, l'inserimento, la modifica,
 * la rimozione e la navigazione mediante JavaFX.
 * @invariant gestoreAule != null
 * @version 1.1
 */
package Segreteria.UI.Controller;

import Segreteria.Model.Aula;
import Segreteria.Service.GestioneAula;
import Segreteria.Service.GestoreModificabile;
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
import javafx.beans.property.SimpleObjectProperty;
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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;
import javafx.util.StringConverter;
import javafx.util.converter.DefaultStringConverter;

public class ControllerAula implements Initializable {

    private final GestoreModificabile<String, Aula> gestoreAule;
    private Aula rigaModificabile;
    private String bozzaNome = "";
    private String bozzaEdificio = "";
    private String bozzaPiano = "";
    private int bozzaCapienza;
    private ObservableList<Aula> listaAule;
    private FilteredList<Aula> listaFiltrata;
    private Timeline clockTimeline;

    @FXML private Button btnHome;
    @FXML private Button btnPrenotazioni;
    @FXML private Button btnAule;
    @FXML private Button btnDocenti;
    @FXML private TextField searchField;
    @FXML private Label lblDateTime;
    @FXML private Button btnAddAula;
    @FXML private TableView<Aula> tableViewAule;
    @FXML private TableColumn<Aula, String> colId;
    @FXML private TableColumn<Aula, String> colEdificio;
    @FXML private TableColumn<Aula, String> colPiano;
    @FXML private TableColumn<Aula, String> colNome;
    @FXML private TableColumn<Aula, Integer> colCapienza;
    @FXML private TableColumn<Aula, String> colActions;
    
    /**
     * @brief Costruttore della classe ControllerAula.
     *
     * @details Inizializza il controller associandolo al servizio GestioneAula.
     *
     * @post this.gestoreAule != null
     */
    public ControllerAula() {
        gestoreAule = new GestioneAula();
    }

    /**
     * @brief Inizializza i componenti grafici della vista Aule, i listener di editing e l'orologio.
     *
     * @param[in] location:  Percorso utilizzato per risolvere i riferimenti relativi dell'oggetto radice.
     * @param[in] resources: Risorse utilizzate per localizzare l'oggetto radice.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        listaAule = FXCollections.observableArrayList();
        listaFiltrata = new FilteredList<>(listaAule, a -> true);
        tableViewAule.setItems(listaFiltrata);
        tableViewAule.setEditable(true);
        colId.setEditable(false);
        colActions.setEditable(false);
        // FilteredList non supporta l'ordinamento in-place della TableView.
        for (TableColumn<Aula, ?> col : tableViewAule.getColumns()) {
            col.setSortable(false);
        }

        colId.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaModificabile ? "Automatico" : r.getValue().getCodice()));
        colNome.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaModificabile ? bozzaNome : r.getValue().getNome()));
        colEdificio.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaModificabile ? bozzaEdificio : r.getValue().getEdificio()));
        colPiano.setCellValueFactory(r -> new SimpleStringProperty(
                r.getValue() == rigaModificabile ? bozzaPiano : r.getValue().getPiano()));
        colCapienza.setCellValueFactory(r -> new SimpleObjectProperty<Integer>(
                r.getValue() == rigaModificabile
                        ? (bozzaCapienza > 0 ? Integer.valueOf(bozzaCapienza) : null)
                        : Integer.valueOf(r.getValue().getCapienza())));

        DefaultStringConverter testo = new DefaultStringConverter();
        configuraColonna(colNome, testo);
        configuraColonna(colEdificio, testo);
        configuraColonna(colPiano, testo);
        configuraColonna(colCapienza, new StringConverter<Integer>() {
            @Override public String toString(Integer n) {
                return n == null ? "" : n.toString();
            }
            @Override public Integer fromString(String s) {
                int n = Integer.parseInt(s.trim());
                if (n <= 0) throw new IllegalArgumentException("La capienza deve essere positiva.");
                return n;
            }
        });

        configuraAzioni();
        searchField.textProperty().addListener((obs, old, value) -> applicaFiltro());
        try {
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore caricamento", e.getMessage());
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "EEE dd MMMM yyyy HH:mm", Locale.ITALIAN);
        lblDateTime.setText(LocalDateTime.now().format(formatter));
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                lblDateTime.setText(LocalDateTime.now().format(formatter))));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
        clockTimeline.play();
    }

    /**
     * @brief Carica tutti le aule presenti in archivio e aggiorna la tabella della vista.
     *
     * @post La tabella riflette l'elenco completo delle aule correnti.
     */
    public void caricaVista() {
        listaAule.setAll(gestoreAule.getTutti());
        if (rigaModificabile != null) listaAule.add(rigaModificabile);
        applicaFiltro();
        tableViewAule.refresh();
    }
    
    /**
     * @brief Filtra le aule in base al testo digitato nella barra di ricerca.
     *
     * @param[in] event: Evento generato dalla digitazione nel campo di ricerca.
     * @post La tabella mostra solo le aule corrispondenti al criterio di ricerca.
     */
    @FXML
    public void cercaAule(KeyEvent event) {
        applicaFiltro();
    }

    /** 
     * @brief Filtra per codice, nome o capienza minima. 
     *
     * @post La tabella mostra solo le aule corrispondenti al criterio di ricerca.
     */
    private void applicaFiltro() {
        String filtro = searchField.getText().trim().toLowerCase(Locale.ROOT);
        Integer minima = null;
        try { minima = Integer.valueOf(filtro); }
        catch (NumberFormatException ignored) { }
        final Integer capienzaMinima = minima;
        listaFiltrata.setPredicate(a -> {
            if (filtro.isEmpty() || a == rigaModificabile) return true;
            return contiene(a.getCodice(), filtro) || contiene(a.getNome(), filtro)
                    || (capienzaMinima != null && capienzaMinima > 0
                        && a.getCapienza() >= capienzaMinima);
        });
    }

    private boolean contiene(String campo, String filtro) {
        return campo != null && campo.toLowerCase(Locale.ROOT).contains(filtro);
    }

    /** 
     * @brief Prepara una nuova riga modificabile in tabella per l'inserimento di un'aula.
     *
     * @param[in] event: Evento generato dal click sul pulsante di aggiunta aula.
     */
    @FXML
    public void aggiungiAula() {
        searchField.clear();
        if (rigaModificabile == null) {
            azzeraBozza();
            // Oggetto temporaneo valido, mai inserito nel gestore.
            rigaModificabile = new Aula("Bozza", "-", "-", "-", 1);
            listaAule.add(rigaModificabile);
        }
        modificaCella(rigaModificabile, colNome);
    }

    private void modificaCella(Aula aula, TableColumn<Aula, ?> col) {
        Platform.runLater(() -> {
            int indice = -1;
            for (int i = 0; i < tableViewAule.getItems().size(); i++) {
                if (tableViewAule.getItems().get(i) == aula) { indice = i; break; }
            }
            if (indice < 0) return;
            tableViewAule.getSelectionModel().select(indice);
            tableViewAule.scrollTo(indice);
            tableViewAule.requestFocus();
            tableViewAule.edit(indice, col);
        });
    }

    private boolean isCellaModificabile(Aula a) {
        return a != null && (rigaModificabile == null || a == rigaModificabile);
    }

    /** @brief Configura un editor comune per colonne di testo e numeriche. */
    private <T> void configuraColonna(TableColumn<Aula, T> col, StringConverter<T> converter) {
        col.setEditable(true);
        col.setCellFactory(c -> new TableCell<Aula, T>() {
            private TextField editor;
            private Aula aulaInEditing;
            private boolean chiusura;
            {
                setOnMouseClicked(e -> {
                    Aula a = getTableRow() == null ? null : (Aula) getTableRow().getItem();
                    if (!isEmpty() && isCellaModificabile(a)
                            && (a == rigaModificabile || e.getClickCount() == 2)) {
                        tableViewAule.edit(getIndex(), col);
                    }
                });
            }
            @Override public void startEdit() {
                Aula a = getTableRow() == null ? null : (Aula) getTableRow().getItem();
                if (!isCellaModificabile(a)) return;
                super.startEdit();
                if (!isEditing()) return;
                aulaInEditing = a;
                editor = new TextField(converter.toString(getItem()));
                editor.setMaxWidth(Double.MAX_VALUE);
                editor.setOnAction(e -> termina(true));
                editor.focusedProperty().addListener((obs, old, focused) -> {
                    if (!focused && !chiusura && editor != null && isEditing()) termina(false);
                });
                editor.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
                    if (e.getCode() == KeyCode.ESCAPE) {
                        e.consume();
                        Aula corrente = aulaInEditing;
                        cancelEdit();
                        if (corrente != null && corrente == rigaModificabile) annullaOperazione();
                    }
                });
                setText(null);
                setGraphic(editor);
                editor.requestFocus();
                editor.selectAll();
            }
            private void termina(boolean invio) {
                if (chiusura || editor == null || aulaInEditing == null) return;
                Aula a = aulaInEditing;
                T valore;
                try {
                    valore = converter.fromString(editor.getText().trim());
                } catch (RuntimeException e) {
                    cancelEdit();
                    Platform.runLater(() -> {
                        mostraAlert(Alert.AlertType.WARNING, "Dato non valido",
                                "Inserisci una capienza intera strettamente positiva.");
                        modificaCella(a, col);
                    });
                    return;
                }
                chiusura = true;
                try {
                    super.commitEdit(valore);
                    editor = null;
                    aulaInEditing = null;
                    setGraphic(null);
                    setText(converter.toString(valore));
                } finally { chiusura = false; }
                Platform.runLater(() -> applicaModifica(a, col, valore, invio));
            }
            @Override public void cancelEdit() {
                chiusura = true;
                try {
                    super.cancelEdit();
                    editor = null;
                    aulaInEditing = null;
                    setGraphic(null);
                    setText(isEmpty() ? null : converter.toString(getItem()));
                } finally { chiusura = false; }
            }
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setText(null); setGraphic(null); }
                else if (isEditing()) { setText(null); setGraphic(editor); }
                else { setGraphic(null); setText(converter.toString(item)); }
            }
        });
    }

    private <T> void applicaModifica(Aula a, TableColumn<Aula, T> col, T valore, boolean invio) {
        if (!isCellaModificabile(a)) return;
        boolean presente = listaAule.stream().anyMatch(x -> x == a);
        if (!presente) return;
        if (a == rigaModificabile) {
            if (col == colNome) bozzaNome = (String) valore;
            else if (col == colEdificio) bozzaEdificio = (String) valore;
            else if (col == colPiano) bozzaPiano = (String) valore;
            else if (col == colCapienza) bozzaCapienza = (Integer) valore;
            tableViewAule.refresh();
            if (invio) {
                if (col == colNome) modificaCella(a, colEdificio);
                else if (col == colEdificio) modificaCella(a, colPiano);
                else if (col == colPiano) modificaCella(a, colCapienza);
                else if (col == colCapienza) confermaORichiediCampi();
            }
        } else {
            modificaAula(a.getCodice(),
                    col == colNome ? (String) valore : a.getNome(),
                    col == colEdificio ? (String) valore : a.getEdificio(),
                    col == colPiano ? (String) valore : a.getPiano(),
                    col == colCapienza ? (Integer) valore : a.getCapienza());
        }
    }

    private void confermaORichiediCampi() {
        if (rigaModificabile == null) return;
        TableColumn<Aula, ?> primaVuota = null;
        if (bozzaNome.trim().isEmpty()) primaVuota = colNome;
        else if (bozzaEdificio.trim().isEmpty()) primaVuota = colEdificio;
        else if (bozzaPiano.trim().isEmpty()) primaVuota = colPiano;
        else if (bozzaCapienza <= 0) primaVuota = colCapienza;
        if (primaVuota != null) {
            mostraAlert(Alert.AlertType.WARNING, "Campi mancanti",
                    "Completa nome, edificio, piano e capienza.");
            modificaCella(rigaModificabile, primaVuota);
            return;
        }
        try {
            Aula nuova = new Aula(bozzaNome, bozzaEdificio, bozzaPiano, bozzaCapienza);
            if (!gestoreAule.aggiungi(nuova)) {
                mostraAlert(Alert.AlertType.ERROR, "Aula già presente", "Inserimento non riuscito.");
                modificaCella(rigaModificabile, colNome);
                return;
            }
            annullaOperazione();
            gestoreAule.salva();
            caricaVista();
        } catch (RuntimeException e) {
            caricaVista();
            mostraAlert(Alert.AlertType.ERROR, "Errore inserimento", e.getMessage());
        }
    }

    /**
     * @brief Modifica i dati di un'aula esistente identificato dal codice.
     *
     * @details Valida i nuovi dati, aggiorna l'aula tramite GestioneAula, persiste
     * le modifiche e aggiorna la vista; in caso di errore mostra un avviso all'utente.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @post Se i dati sono validi e l'aula esiste, i dati risultano aggiornati in memoria e su file.
     *
     * @param[in] codice:  Stringa identificativa dell'aula univoca.
     * @param[in] nome:    Nuovo nome dell'aula.
     * @param[in] edificio: Nuovo edificio dell'aula.
     * @param[in] piano: Nuovo piano dell'aula.
     * @param[in] capienza: Nuova capienza dell'aula.
     */
    public void modificaAula(String codice, String nome, String edificio, String piano, int capienza) {
         if (codice == null || codice.trim().isEmpty()) {
            mostraAlert(Alert.AlertType.WARNING, "Modifica Aula", "Codice dell'aula non valido.");
            tableViewAule.refresh();
            return;
        }

    try {
        Aula aggiornata = new Aula(codice, nome, edificio, piano, capienza);

        if (!gestoreAule.modifica(aggiornata)) {
            mostraAlert(Alert.AlertType.ERROR,
                    "Errore modifica", "Aula non trovata.");
            tableViewAule.refresh();
            return;
        }

        caricaVista();

    } catch (RuntimeException e) {
        mostraAlert(Alert.AlertType.ERROR,
                "Errore modifica", e.getMessage());
        tableViewAule.refresh();
        }
    }

    /**
     * @brief Elimina un'aula dall'archivio previa conferma dell'utente.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @post Se confermata, l'aula è rimossa dall'archivio e la vista è aggiornata.
     *
     * @param[in] codice: Identificativo dell'aula da eliminare.
     */
    public void eliminaAula(String codice) {
        if (codice == null || codice.trim().isEmpty()) return;
        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);
        conferma.setContentText("Vuoi davvero eliminare l'aula con codice \"" + codice + "\"?");
        Optional<ButtonType> esito = conferma.showAndWait();
        if (!esito.isPresent() || esito.get() != ButtonType.OK) return;
        try {
            if (!gestoreAule.rimuovi(codice)) throw new IllegalStateException("Rimozione non riuscita.");
            gestoreAule.salva();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore eliminazione", e.getMessage());
        }
        caricaVista();
    }

    private void configuraAzioni() {
        colActions.setCellFactory(c -> new TableCell<Aula, String>() {
            private final Button btnRemove = new Button("Elimina");
            {
                setAlignment(Pos.CENTER);
                btnRemove.getStyleClass().add("button-action_remove");
                btnRemove.setOnAction(e -> {
                    Aula a = getTableRow() == null ? null : (Aula) getTableRow().getItem();
                    if (a == null) return;
                    tableViewAule.edit(-1, null);
                    if (a == rigaModificabile) annullaOperazione();
                    else eliminaAula(a.getCodice());
                });
            }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnRemove);
            }
        });
    }
    
    /**
     * @brief Annulla l'operazione corrente di inserimento chiudendo la riga in bozza.
     *
     * @post La riga temporanea viene rimossa dalla tabella senza applicare modifiche all'archivio.
     */
    public void annullaOperazione() {
        Aula bozza = rigaModificabile;
        rigaModificabile = null;
        azzeraBozza();
        tableViewAule.edit(-1, null);
        if (bozza != null) listaAule.removeIf(a -> a == bozza);
        tableViewAule.refresh();
    }

    private void azzeraBozza() {
        bozzaNome = "";
        bozzaEdificio = "";
        bozzaPiano = "";
        bozzaCapienza = 0;
    }

    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    @FXML public void apriGestioneDocenti(ActionEvent event) { naviga(event, "Docenti.fxml"); }
    @FXML public void apriGestioneHome(ActionEvent event) { naviga(event, "Home.fxml"); }
    @FXML public void apriGestionePrenotazioni(ActionEvent event) { naviga(event, "Prenotazioni.fxml"); }

    private void naviga(ActionEvent event, String file) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Segreteria/UI/View/" + file));
            Scene scene = ((Node) event.getSource()).getScene();
            if (clockTimeline != null) clockTimeline.stop();
            scene.setRoot(root);
        } catch (IOException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore navigazione", e.getMessage());
        }
    }
}
