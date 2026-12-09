/**
 * @file ControllerAula.java
 * @brief Controller MVC per la gestione delle aule.
 *
 * @details Coordina le interazioni tra la vista Aule e i servizi
 * GestioneAula, GestioneDocente e GestionePrenotazione, gestendo caricamento,
 * ricerca, inserimento, modifica inline ed eliminazione (con rimozione in
 * cascata delle prenotazioni associate).
 *
 * @invariant gestoreAule != null
 * @invariant gestoreDocenti != null
 * @invariant gestorePrenotazioni != null
 *
 * @date Dicembre 09, 2026
 * @version 1.4
 */
package Segreteria.UI.Controller;

import Segreteria.Model.Aula;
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

    /**
     * @brief Costruttore della classe ControllerAula.
     *
     * @details Inizializza i servizi GestioneAula, GestioneDocente e
     * GestionePrenotazione (necessario per l'integrità referenziale in caso
     * di eliminazione di un'aula).
     *
     * @post this.gestoreAule != null && this.gestoreDocenti != null && this.gestorePrenotazioni != null
     */
    public ControllerAula() {
        this.gestoreAule = new GestioneAula();
        this.gestoreDocenti = new GestioneDocente();
        this.gestorePrenotazioni = new GestionePrenotazione(
                gestoreDocenti::getPerEmail,
                gestoreAule::getPerCodice
        );
    }

    /**
     * @brief Carica tutte le aule presenti in archivio e aggiorna la tabella della vista.
     *
     * @post La tabella riflette l'elenco completo delle aule correnti ed eventuali bozze sono azzerate.
     */
    public void caricaVista() {
        resetBozza();
        listaAule.setAll(gestoreAule.getTutti());
        tableViewAule.refresh();
    }

    /**
     * @brief Modifica i dati di un'aula esistente identificata dal codice.
     *
     * @details Valida i nuovi dati, aggiorna l'aula tramite GestioneAula e
     * aggiorna la vista; in caso di errore mostra un avviso all'utente.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @post Se i dati sono validi e l'aula esiste, i dati risultano aggiornati in memoria e su file.
     *
     * @param[in] codice:   Stringa identificativa univoca dell'aula.
     * @param[in] nome:     Nuovo nome dell'aula.
     * @param[in] edificio: Nuovo edificio dell'aula.
     * @param[in] piano:    Nuovo piano dell'aula.
     * @param[in] capienza: Nuova capienza dell'aula.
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
     * @brief Elimina un'aula dall'archivio previa conferma dell'utente.
     *
     * @details Avvisa l'utente se esistono prenotazioni collegate all'aula e,
     * in caso di conferma, elimina l'aula e in cascata le sue prenotazioni.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @post Se confermata, l'aula e le sue prenotazioni sono rimosse e la vista è aggiornata.
     *
     * @param[in] codice: Identificativo dell'aula da eliminare.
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

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);
        conferma.setContentText(messaggio);

        Optional<ButtonType> esito = conferma.showAndWait();
        if (esito.isPresent() && esito.get() == ButtonType.OK) {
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
     * @brief Annulla l'operazione corrente di inserimento chiudendo la riga in bozza.
     *
     * @post La riga temporanea viene rimossa dalla tabella senza applicare modifiche all'archivio.
     */
    public void annullaOperazione() {
        if (rigaNuova != null) {
            listaAule.remove(rigaNuova);
            resetBozza();
            tableViewAule.edit(-1, null);
        }
    }

    private void resetBozza() {
        rigaNuova = null;
        bozzaNome = "";
        bozzaEdificio = "";
        bozzaPiano = "";
        bozzaCapienza = 0;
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
        SortedList<Aula> listaOrdinata = new SortedList<>(listaFiltrata);
        listaOrdinata.comparatorProperty().bind(tableViewAule.comparatorProperty());
        tableViewAule.setItems(listaOrdinata);

        if (searchField != null) {
            searchField.setPromptText("Cerca per codice, aula, edificio, piano o capienza min...");
            searchField.textProperty().addListener((obs, vecchio, nuovo) -> applicaFiltroRicerca(nuovo));
        }

        // Annulla la riga in bozza premendo ESC anche quando il focus è sulla tabella
        tableViewAule.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE && rigaNuova != null) {
                e.consume();
                annullaOperazione();
            }
        });

        // 1. Configurazione Colonne e Editing inline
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

        // 2. Colonna Azioni: "Salva" sulla nuova riga, "Elimina" su quelle salvate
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

        // 3. Caricamento dati (dopo aver configurato tutte le colonne)
        try {
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore caricamento",
                    "Impossibile caricare le aule salvate: " + e.getMessage());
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

    /**
     * @brief Configura un editor inline comune per colonne di testo e numeriche.
     */
    private <T> void configuraColonna(TableColumn<Aula, T> col, StringConverter<T> converter) {
        col.setEditable(true);
        col.setCellFactory(c -> new TableCell<Aula, T>() {
            private TextField editor;
            private Aula aulaInEditing;
            private boolean chiusura;

            {
                // Singolo click sulla riga nuova, doppio click sulle righe salvate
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

                // Consenti di lasciare vuota la capienza sulla bozza quando si sposta il focus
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
                            modificaCella(a, col);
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

    private void avanzaSuRigaNuova(Aula a, TableColumn<Aula, ?> col) {
        if (col == colEdificio) {
            modificaCella(a, colPiano);
        } else if (col == colPiano) {
            modificaCella(a, colNome);
        } else if (col == colNome) {
            modificaCella(a, colCapienza);
        } else if (col == colCapienza) {
            Platform.runLater(this::confermaNuovaAula);
        }
    }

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

    @FXML
    public void apriGestioneHome(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Home.fxml", "Gestione Home");
    }

    @FXML
    public void apriGestionePrenotazioni(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml", "Gestione Prenotazioni");
    }

    @FXML
    public void apriGestioneDocenti(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Docenti.fxml", "Gestione Docenti");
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

    /**
     * @brief Filtra le aule in base al testo digitato nella barra di ricerca.
     *
     * @param[in] event: Evento generato dalla digitazione nel campo di ricerca.
     * @post La tabella mostra solo le aule corrispondenti al criterio di ricerca.
     */
    @FXML
    public void cercaAule(KeyEvent event) {
        applicaFiltroRicerca(searchField != null ? searchField.getText() : "");
    }

    /**
     * @brief Filtra per codice, nome, edificio, piano o capienza minima.
     */
    private void applicaFiltroRicerca(String testo) {
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);
        Integer minima = null;
        try {
            minima = Integer.valueOf(filtro);
        } catch (NumberFormatException ignored) {
        }
        final Integer capienzaMinima = minima;

        listaFiltrata.setPredicate(a -> {
            if (filtro.isEmpty() || a == rigaNuova) {
                return true;
            }
            return contiene(a.getCodice(), filtro)
                    || contiene(a.getNome(), filtro)
                    || contiene(a.getEdificio(), filtro)
                    || contiene(a.getPiano(), filtro)
                    || (capienzaMinima != null && capienzaMinima > 0
                        && a.getCapienza() >= capienzaMinima);
        });
    }

    /**
     * @brief Prepara una nuova riga modificabile in tabella per l'inserimento di un'aula.
     *
     * @param[in] event: Evento generato dal click sul pulsante di aggiunta aula.
     */
    @FXML
    void aggiungiAula(ActionEvent event) {
        if (searchField != null && searchField.getText() != null && !searchField.getText().isEmpty()) {
            searchField.clear();
            listaFiltrata.setPredicate(a -> true);
        }

        if (rigaNuova != null) {
            int indiceCorrente = tableViewAule.getItems().indexOf(rigaNuova);
            if (indiceCorrente >= 0) {
                tableViewAule.getSelectionModel().select(indiceCorrente);
                tableViewAule.scrollTo(indiceCorrente);
                tableViewAule.requestFocus();
            }
            return;
        }

        resetBozza();
        rigaNuova = new Aula("Bozza", "-", "-", "-", 1);
        listaAule.add(rigaNuova);

        Platform.runLater(() -> {
            int ultimoIndice = tableViewAule.getItems().indexOf(rigaNuova);
            if (ultimoIndice >= 0) {
                tableViewAule.getSelectionModel().select(ultimoIndice);
                tableViewAule.scrollTo(ultimoIndice);
                tableViewAule.requestFocus();
            }
        });
    }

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
            modificaCella(rigaNuova, primaVuota);
            return;
        }

        try {
            Aula nuova = new Aula(bozzaNome, bozzaEdificio, bozzaPiano, bozzaCapienza);
            if (!gestoreAule.aggiungi(nuova)) {
                mostraAlert(Alert.AlertType.ERROR, "Aula già presente",
                        "Esiste già un'aula registrata con questi dati.");
                modificaCella(rigaNuova, colEdificio);
                return;
            }

            tableViewAule.edit(-1, null);
            caricaVista();
        } catch (RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Dati non validi", e.getMessage());
            modificaCella(rigaNuova, colEdificio);
        }
    }

    private void modificaCella(Aula aula, TableColumn<Aula, ?> col) {
        Platform.runLater(() -> {
            int indice = tableViewAule.getItems().indexOf(aula);
            if (indice < 0) {
                return;
            }
            tableViewAule.getSelectionModel().select(indice);
            tableViewAule.scrollTo(indice);
            tableViewAule.requestFocus();
            tableViewAule.edit(indice, col);
        });
    }

    private boolean isCellaModificabile(Aula a) {
        return a != null && (rigaNuova == null || a == rigaNuova);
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