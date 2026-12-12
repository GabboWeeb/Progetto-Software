/**
 * @file ControllerHome.java
 * @brief Controller MVC per la schermata principale (Home) della dashboard JavaFX.
 *
 * @details Coordina la vista @c Home.fxml con i servizi @c GestioneDocente,
 * @c GestioneAula e @c GestionePrenotazione secondo il paradigma Design by
 * Contract: gestisce la pulizia delle prenotazioni scadute, il caricamento e la
 * sincronizzazione periodica delle prenotazioni attualmente in corso, il filtro
 * di ricerca, l'aggiornamento dei contatori statistici nella dashboard e la
 * navigazione verso le altre viste o l'inserimento rapido di nuove entità.
 *
 * @invariant gestoreDocenti != null
 * @invariant gestoreAule != null
 * @invariant gestorePrenotazioni != null
 *
 * @date Dicembre 05, 2026
 * @version 1.6
 */
package Segreteria.UI.Controller;

import Segreteria.Model.Aula;
import Segreteria.Model.Prenotazione;
import Segreteria.Service.GestioneAula;
import Segreteria.Service.GestioneDocente;
import Segreteria.Service.GestionePrenotazione;
import java.io.IOException;
import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;
import javafx.scene.control.Tooltip;

/**
 * @class ControllerHome
 * @brief Controller JavaFX per la dashboard principale e il monitoraggio delle prenotazioni attive.
 */
public class ControllerHome implements Initializable {

    private final GestioneDocente gestoreDocenti;
    private final GestioneAula gestoreAule;
    private final GestionePrenotazione gestorePrenotazioni;

    private ObservableList<Prenotazione> listaPrenotazioniInCorso;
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
    private Label lblNumeroPrenotazioniOggi;
    @FXML
    private Label lblAuleLibereOggiOra;
    @FXML
    private Button btnAddPrenotazione;
    @FXML
    private Button btnAddAula;
    @FXML
    private Button btnAddDocente;
    @FXML
    private TableView<Prenotazione> tableViewPrenotazioniInCorso;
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
    private TableColumn<Prenotazione, String> colData;
    @FXML
    private TableColumn<Prenotazione, String> colOraInizio;
    @FXML
    private TableColumn<Prenotazione, String> colOraFine;
    @FXML
    private TableColumn<Prenotazione, String> colRicorrente;

    /**
     * @brief Callback invocata sul controller di destinazione dopo il caricamento della vista FXML.
     */
    @FunctionalInterface
    private interface AzionePostCaricamentoController {
        /**
         * @brief Esegue un'operazione sul controller caricato.
         *
         * @param[in] controller Istanza del controller associato alla vista caricata.
         */
        void esegui(Object controller);
    }

    // --- Costruttori ---

    /**
     * @brief Costruttore di default per l'istanziazione tramite @c FXMLLoader.
     *
     * @post @c this.gestoreDocenti != null && @c this.gestoreAule != null && @c this.gestorePrenotazioni != null
     */
    public ControllerHome() {
        this.gestoreDocenti = new GestioneDocente();
        this.gestoreAule = new GestioneAula();
        this.gestorePrenotazioni = new GestionePrenotazione(
                gestoreDocenti::getPerEmail,
                gestoreAule::getPerCodice
        );
    }

    /**
     * @brief Costruttore con iniezione esplicita dei servizi di dominio.
     *
     * @pre gd != null
     * @pre ga != null
     * @pre gp != null
     * @post @c this.gestoreDocenti == gd && @c this.gestoreAule == ga && @c this.gestorePrenotazioni == gp
     *
     * @param[in] gd Servizio per la gestione dei docenti.
     * @param[in] ga Servizio per la gestione delle aule.
     * @param[in] gp Servizio per la gestione delle prenotazioni.
     * @throws IllegalArgumentException Se @c gd, @c ga o @c gp sono @c null.
     */
    public ControllerHome(GestioneDocente gd, GestioneAula ga, GestionePrenotazione gp) {
        if (gd == null || ga == null || gp == null) {
            throw new IllegalArgumentException("I servizi di dominio non possono essere nulli.");
        }
        this.gestoreDocenti = gd;
        this.gestoreAule = ga;
        this.gestorePrenotazioni = gp;
    }

    // --- Inizializzazione e Caricamento ---

    /**
     * @brief Inizializza tabella delle prenotazioni in corso, filtro di ricerca, dati e timer.
     *
     * @pre @c gestoreDocenti != null && @c gestoreAule != null && @c gestorePrenotazioni != null
     * @post Le liste osservabili e la tabella (se presente) sono configurate; lo stato iniziale
     *       è caricato tramite @c avvia() e, se @c lblDateTime è presente, @c clockTimeline è avviata.
     *
     * @param[in] location URL di localizzazione della risorsa FXML (può essere @c null).
     * @param[in] resources Risorse di localizzazione associate (può essere @c null).
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        listaPrenotazioniInCorso = FXCollections.observableArrayList();
        listaFiltrata = new FilteredList<>(listaPrenotazioniInCorso, p -> true);

        if (tableViewPrenotazioniInCorso != null) {
            SortedList<Prenotazione> listaOrdinata = new SortedList<>(listaFiltrata);
            listaOrdinata.comparatorProperty().bind(tableViewPrenotazioniInCorso.comparatorProperty());
            tableViewPrenotazioniInCorso.setItems(listaOrdinata);
            tableViewPrenotazioniInCorso.setEditable(false);
            
            colId.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getCodice()));
            colTipoAttivita.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getTipoAttivita()));
            colDenominazione.setCellValueFactory(r -> new SimpleStringProperty(r.getValue().getDenominazione()));
            colDocente.setCellValueFactory(r -> new SimpleStringProperty(formattaDocente(r.getValue())));
            colAula.setCellValueFactory(r -> new SimpleStringProperty(formattaAula(r.getValue())));
            colData.setCellValueFactory(r -> new SimpleStringProperty(
                    r.getValue().getData() != null ? r.getValue().getData().toString() : ""));
            colOraInizio.setCellValueFactory(r -> new SimpleStringProperty(
                    r.getValue().getOraInizio() != null ? r.getValue().getOraInizio().toString() : ""));
            colOraFine.setCellValueFactory(r -> new SimpleStringProperty(
                    r.getValue().getOraFine() != null ? r.getValue().getOraFine().toString() : ""));
            colRicorrente.setCellValueFactory(r -> new SimpleStringProperty(
                    r.getValue().isRicorrente() ? "Sì" : "No"));
            applicaTooltipColonna(colId);
            applicaTooltipColonna(colTipoAttivita);
            applicaTooltipColonna(colDenominazione);
            applicaTooltipColonna(colDocente);
            applicaTooltipColonna(colAula);
            applicaTooltipColonna(colData);
            applicaTooltipColonna(colOraInizio);
            applicaTooltipColonna(colOraFine);
        }

        if (searchField != null) {
            searchField.setPromptText("Cerca per codice, attività, denominazione, docente, aula o data...");
            searchField.textProperty().addListener((obs, vecchio, nuovo) -> applicaFiltroRicerca(nuovo));
        }

        avvia();

        if (lblDateTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE dd MMMM yyyy HH:mm", Locale.ITALIAN);
            lblDateTime.setText(LocalDateTime.now().format(formatter));

            clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
                LocalDateTime adesso = LocalDateTime.now();
                lblDateTime.setText(adesso.format(formatter));
                List<Prenotazione> inCorsoOra = recuperaPrenotazioniInCorso(adesso);
                aggiornaContatoriLabel(adesso, inCorsoOra);
                sincronizzaPrenotazioniInCorso(adesso, inCorsoOra);
            }));
            clockTimeline.setCycleCount(Timeline.INDEFINITE);
            clockTimeline.play();
        }
    }

    /**
     * @brief Esegue l'inizializzazione operativa della Home rimuovendo le scadute e caricando i dati.
     *
     * @pre @c gestorePrenotazioni != null && @c gestoreAule != null
     * @post Le prenotazioni scadute sono rimosse (ove possibile), la tabella delle prenotazioni
     *       in corso è popolata e i contatori della dashboard sono aggiornati.
     */
    public void avvia() {
        eseguiPuliziaScadute();
        caricaPrenotazioniInCorso();
    }

    /**
     * @brief Rimuove le prenotazioni scadute tramite @c gestorePrenotazioni senza bloccare la vista.
     *
     * @pre @c gestorePrenotazioni != null
     * @post Invoca @c pulisciPrenotazioniScadute(); eventuali @c RuntimeException sono ignorate.
     */
    public void eseguiPuliziaScadute() {
        try {
            gestorePrenotazioni.pulisciPrenotazioniScadute();
        } catch (RuntimeException ignored) {
        }
    }

    /**
     * @brief Carica le prenotazioni attualmente in corso e aggiorna i contatori della dashboard.
     *
     * @pre @c gestorePrenotazioni != null && @c gestoreAule != null
     * @post @c listaPrenotazioniInCorso (se inizializzata) contiene le prenotazioni attive
     *       nell'istante corrente, i label statistici sono aggiornati e la tabella è rinfrescata.
     */
    public void caricaPrenotazioniInCorso() {
        LocalDateTime adesso = LocalDateTime.now();
        List<Prenotazione> inCorso = recuperaPrenotazioniInCorso(adesso);

        if (listaPrenotazioniInCorso != null) {
            listaPrenotazioniInCorso.setAll(inCorso);
        }
        aggiornaContatoriLabel(adesso, inCorso);
        if (tableViewPrenotazioniInCorso != null) {
            tableViewPrenotazioniInCorso.refresh();
        }
    }

    // --- Navigazione e Ricerca ---

    /**
     * @brief Filtra le prenotazioni in corso in base al testo corrente di @c searchField.
     *
     * @pre @c listaFiltrata != null
     * @post Aggiorna il predicato di @c listaFiltrata coerentemente con il testo digitato.
     *
     * @param[in] event Evento di tastiera sul campo di ricerca.
     */
    @FXML
    public void cercaInCorso(KeyEvent event) {
        applicaFiltroRicerca(searchField != null ? searchField.getText() : "");
    }

    /**
     * @brief Naviga verso la vista dedicata alla gestione dei docenti.
     *
     * @pre @c event != null
     * @post Arresta @c clockTimeline (se attiva) e sostituisce la radice della scena con @c Docenti.fxml.
     *
     * @param[in] event Evento d'azione generato dal controllo UI.
     */
    @FXML
    public void apriGestioneDocenti(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Docenti.fxml", "Gestione Docenti", null);
    }

    /**
     * @brief Naviga verso la vista dedicata alla gestione delle aule.
     *
     * @pre @c event != null
     * @post Arresta @c clockTimeline (se attiva) e sostituisce la radice della scena con @c Aule.fxml.
     *
     * @param[in] event Evento d'azione generato dal controllo UI.
     */
    @FXML
    public void apriGestioneAule(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Aule.fxml", "Gestione Aule", null);
    }

    /**
     * @brief Naviga verso la vista dedicata alla gestione delle prenotazioni.
     *
     * @pre @c event != null
     * @post Arresta @c clockTimeline (se attiva) e sostituisce la radice della scena con @c Prenotazioni.fxml.
     *
     * @param[in] event Evento d'azione generato dal controllo UI.
     */
    @FXML
    public void apriGestionePrenotazioni(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml", "Gestione Prenotazioni", null);
    }

    /**
     * @brief Apre la vista @c Docenti.fxml e avvia subito l'inserimento di un nuovo docente.
     *
     * @pre @c event != null
     * @post Carica @c Docenti.fxml nella scena corrente e pianifica @c avviaInserimentoDocente()
     *       sul relativo controller.
     *
     * @param[in] event Evento d'azione generato dal pulsante di inserimento rapido docente.
     */
    @FXML
    public void apriNuovoDocente(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Docenti.fxml", "Gestione Docenti",
                controller -> ((ControllerDocente) controller).avviaInserimentoDocente());
    }

    /**
     * @brief Apre la vista @c Aule.fxml e avvia subito l'inserimento di una nuova aula.
     *
     * @pre @c event != null
     * @post Carica @c Aule.fxml nella scena corrente e pianifica @c avviaInserimentoAula()
     *       sul relativo controller.
     *
     * @param[in] event Evento d'azione generato dal pulsante di inserimento rapido aula.
     */
    @FXML
    public void apriNuovaAula(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Aule.fxml", "Gestione Aule",
                controller -> ((ControllerAula) controller).avviaInserimentoAula());
    }

    /**
     * @brief Apre la vista @c Prenotazioni.fxml e avvia subito l'inserimento di una nuova prenotazione.
     *
     * @pre @c event != null
     * @post Carica @c Prenotazioni.fxml nella scena corrente e pianifica @c avviaInserimentoPrenotazione()
     *       sul relativo controller.
     *
     * @param[in] event Evento d'azione generato dal pulsante di inserimento rapido prenotazione.
     */
    @FXML
    public void apriNuovaPrenotazione(ActionEvent event) {
        cambiaVista(event, "/Segreteria/UI/View/Prenotazioni.fxml", "Gestione Prenotazioni",
                controller -> ((ControllerPrenotazione) controller).avviaInserimentoPrenotazione());
    }

    /**
     * @brief Carica la vista FXML indicata, aggiorna la scena ed esegue l'eventuale azione sul controller.
     *
     * @pre @c event != null && @c fxmlPath != null && !fxmlPath.isEmpty()
     * @post Arresta @c clockTimeline; se il file FXML esiste e viene caricato correttamente,
     *       imposta la nuova radice sulla @c Scene ed esegue @c azioneController (se non nulla);
     *       in caso di errore mostra un alert senza terminare l'applicazione.
     *
     * @param[in] event Evento d'azione associato a un @c Node della @c Scene corrente.
     * @param[in] fxmlPath Percorso nel classpath del file FXML di destinazione.
     * @param[in] nomeVista Nome leggibile della vista per i messaggi di errore.
     * @param[in] azioneController Callback opzionale da eseguire sul controller caricato.
     */
    private void cambiaVista(ActionEvent event, String fxmlPath, String nomeVista,
                             AzionePostCaricamentoController azioneController) {
        try {
            if (clockTimeline != null) {
                clockTimeline.stop();
            }
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                mostraAlert(Alert.AlertType.ERROR, "File FXML non trovato",
                        "Risorsa non trovata nel classpath: " + fxmlPath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            Object controller = loader.getController();

            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);

            if (azioneController != null && controller != null) {
                Platform.runLater(() -> azioneController.esegui(controller));
            }
        } catch (IOException | RuntimeException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore di navigazione",
                    "Impossibile aprire la vista " + nomeVista + ": " + e.getMessage());
        }
    }

    /**
     * @brief Applica il filtro testuale su @c listaFiltrata per codice, attività, denominazione, docente, aula o data.
     *
     * @pre @c listaFiltrata != null
     * @post Se @c testo è nullo o vuoto mostra tutte le prenotazioni in corso; altrimenti
     *       mantiene solo quelle che contengono il filtro normalizzato in uno dei campi supportati.
     *
     * @param[in] testo Testo di filtro inserito dall'utente.
     */
    private void applicaFiltroRicerca(String testo) {
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);
        if (listaFiltrata == null) {
            return;
        }
        listaFiltrata.setPredicate(p -> {
            if (filtro.isEmpty()) {
                return true;
            }
            return contiene(p.getCodice(), filtro)
                    || contiene(p.getTipoAttivita(), filtro)
                    || contiene(p.getDenominazione(), filtro)
                    || contiene(formattaDocente(p), filtro)
                    || contiene(formattaAula(p), filtro)
                    || contiene(p.getData() != null ? p.getData().toString() : "", filtro);
        });
    }

    // --- Contatori, Stato Attivo e Helper ---

    /**
     * @brief Recupera tutte le prenotazioni attive nell'istante @c momento.
     *
     * @pre @c momento != null && @c gestorePrenotazioni != null
     * @post Restituisce una lista (mai @c null) delle prenotazioni effettivamente in corso a @c momento.
     *
     * @param[in] momento Istante temporale di riferimento.
     * @return Lista delle prenotazioni attive in @c momento.
     */
    private List<Prenotazione> recuperaPrenotazioniInCorso(LocalDateTime momento) {
        try {
            List<Prenotazione> attive = gestorePrenotazioni.getPrenotazioniInCorso();
            if (attive == null || attive.isEmpty()) {
                return Collections.emptyList();
            }
            return attive.stream()
                    .filter(p -> p != null && isPrenotazioneInCorso(p, momento))
                    .collect(Collectors.toList());
        } catch (RuntimeException e) {
            return Collections.emptyList();
        }
    }

    /**
     * @brief Aggiorna @c listaPrenotazioniInCorso e la tabella solo se l'elenco delle attive è variato.
     *
     * @pre @c momento != null && @c aggiornate != null
     * @post Se @c listaPrenotazioniInCorso è diversa da @c aggiornate, ne sostituisce gli elementi
     *       e aggiorna @c tableViewPrenotazioniInCorso (se presente).
     *
     * @param[in] momento Istante temporale di riferimento.
     * @param[in] aggiornate Lista aggiornata delle prenotazioni in corso.
     */
    private void sincronizzaPrenotazioniInCorso(LocalDateTime momento, List<Prenotazione> aggiornate) {
        if (listaPrenotazioniInCorso == null) {
            return;
        }
        if (!listaPrenotazioniInCorso.equals(aggiornate)) {
            listaPrenotazioniInCorso.setAll(aggiornate);
            if (tableViewPrenotazioniInCorso != null) {
                tableViewPrenotazioniInCorso.refresh();
            }
        }
    }

    /**
     * @brief Aggiorna i contatori della dashboard per le prenotazioni odierne e le aule libere ora.
     *
     * @details Aggiorna @c lblNumeroPrenotazioniOggi con il totale delle prenotazioni attive
     * nella data di @c momento e @c lblAuleLibereOggiOra con il rapporto @c libere / totale
     * rispetto alle aule occupate dalle prenotazioni in corso in @c prenotazioniInCorso.
     *
     * @pre @c momento != null && @c gestoreAule != null && @c gestorePrenotazioni != null
     * @post I label @c lblNumeroPrenotazioniOggi e @c lblAuleLibereOggiOra (se presenti)
     *       riflettono i valori calcolati per @c momento.
     *
     * @param[in] momento Istante temporale di riferimento.
     * @param[in] prenotazioniInCorso Prenotazioni attualmente attive in @c momento.
     */
    private void aggiornaContatoriLabel(LocalDateTime momento, List<Prenotazione> prenotazioniInCorso) {
        try {
            LocalDate oggi = momento.toLocalDate();

            if (lblNumeroPrenotazioniOggi != null) {
                long prenotazioniOggi = contaPrenotazioniOggi(oggi);
                lblNumeroPrenotazioniOggi.setText(String.valueOf(prenotazioniOggi));
            }

            if (lblAuleLibereOggiOra != null) {
                List<Aula> tutteAule = gestoreAule.getTutti();
                if (tutteAule == null || tutteAule.isEmpty()) {
                    lblAuleLibereOggiOra.setText("0 / 0");
                } else {
                    Set<String> codiciAuleOccupateOra = (prenotazioniInCorso == null)
                            ? Collections.emptySet()
                            : prenotazioniInCorso.stream()
                                    .filter(p -> p != null && p.getAula() != null && p.getAula().getCodice() != null)
                                    .map(p -> p.getAula().getCodice().trim().toUpperCase(Locale.ROOT))
                                    .collect(Collectors.toSet());

                    long auleLibere = tutteAule.stream()
                            .filter(a -> a != null && a.getCodice() != null
                                    && !codiciAuleOccupateOra.contains(a.getCodice().trim().toUpperCase(Locale.ROOT)))
                            .count();

                    lblAuleLibereOggiOra.setText(auleLibere + " / " + tutteAule.size());
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    /**
     * @brief Conta le prenotazioni attive nel giorno @c oggi (escludendo la domenica).
     *
     * @pre @c gestorePrenotazioni != null
     * @post Restituisce un valore maggiore o uguale a zero senza modificare lo stato dei servizi.
     *
     * @param[in] oggi Data di riferimento.
     * @return Numero di prenotazioni attive nella data @c oggi.
     */
    private long contaPrenotazioniOggi(LocalDate oggi) {
        if (oggi == null || oggi.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return 0;
        }
        List<Prenotazione> tutte = gestorePrenotazioni.getTutti();
        if (tutte == null || tutte.isEmpty()) {
            return 0;
        }
        return tutte.stream()
                .filter(p -> p != null && p.getData() != null && isPrenotazioneAttivaNelGiorno(p, oggi))
                .count();
    }

    /**
     * @brief Verifica se una prenotazione è attiva nel giorno @c giorno (singola o ricorrente).
     *
     * @pre @c p != null
     * @post Restituisce @c false se @c giorno è nullo o domenica o se @c p.getData() è nullo;
     *       altrimenti valuta la coincidenza puntuale o settimanale a partire da @c p.getData().
     *
     * @param[in] p Prenotazione da valutare.
     * @param[in] giorno Data di controllo.
     * @return @c true se @c p è attiva in @c giorno, @c false altrimenti.
     */
    private boolean isPrenotazioneAttivaNelGiorno(Prenotazione p, LocalDate giorno) {
        if (giorno == null || giorno.getDayOfWeek() == DayOfWeek.SUNDAY || p.getData() == null) {
            return false;
        }
        if (!p.isRicorrente()) {
            return p.getData().equals(giorno);
        }
        return !giorno.isBefore(p.getData()) && p.getData().getDayOfWeek() == giorno.getDayOfWeek();
    }

    /**
     * @brief Verifica se una prenotazione è in corso nell'istante @c momento.
     *
     * @pre @c p != null && @c momento != null
     * @post Restituisce @c true se la prenotazione è attiva nel giorno di @c momento e
     *       l'ora rientra nell'intervallo semiaperto @c [oraInizio, oraFine).
     *
     * @param[in] p Prenotazione da verificare.
     * @param[in] momento Istante temporale di riferimento.
     * @return @c true se la prenotazione è in corso in @c momento, @c false altrimenti.
     */
    private boolean isPrenotazioneInCorso(Prenotazione p, LocalDateTime momento) {
        LocalDate giorno = momento.toLocalDate();
        LocalTime ora = momento.toLocalTime();

        if (!isPrenotazioneAttivaNelGiorno(p, giorno)) {
            return false;
        }
        if (p.getOraInizio() == null || p.getOraFine() == null) {
            return false;
        }
        return !ora.isBefore(p.getOraInizio()) && ora.isBefore(p.getOraFine());
    }

    /**
     * @brief Formatta i dati del docente associato alla prenotazione per la visualizzazione in tabella.
     *
     * @post Restituisce stringa vuota se @c p o il relativo docente è @c null; altrimenti
     *       @c "Cognome Nome (email)".
     *
     * @param[in] p Prenotazione di cui formattare il docente.
     * @return Rappresentazione testuale del docente.
     */
    private String formattaDocente(Prenotazione p) {
        if (p == null || p.getDocente() == null) {
            return "";
        }
        return p.getDocente().getCognome() + " " + p.getDocente().getNome()
                + " (" + p.getDocente().getEmail() + ")";
    }

    /**
     * @brief Restituisce il codice dell'aula associata alla prenotazione per la visualizzazione in tabella.
     *
     * @post Restituisce stringa vuota se @c p o la relativa aula è @c null; altrimenti @c p.getAula().getCodice().
     *
     * @param[in] p Prenotazione di cui estrarre il codice aula.
     * @return Codice dell'aula oppure stringa vuota.
     */
    private String formattaAula(Prenotazione p) {
        if (p == null || p.getAula() == null) {
            return "";
        }
        return p.getAula().getCodice();
    }

    /**
     * @brief Controlla se @c campo contiene la sottostringa @c filtro ignorando maiuscole/minuscole.
     *
     * @pre @c filtro != null
     * @post Restituisce @c false se @c campo è @c null, altrimenti l'esito del confronto case-insensitive.
     *
     * @param[in] campo Valore testuale da esaminare.
     * @param[in] filtro Sottostringa normalizzata in minuscolo.
     * @return @c true se @c campo contiene @c filtro, @c false altrimenti.
     */
    private boolean contiene(String campo, String filtro) {
        return campo != null && campo.toLowerCase(Locale.ROOT).contains(filtro);
    }

    /**
     * @brief Mostra un alert modale JavaFX con titolo e messaggio specificati.
     *
     * @pre @c tipo != null
     * @post Visualizza la finestra di dialogo e attende la chiusura da parte dell'utente.
     *
     * @param[in] tipo Tipologia di alert JavaFX.
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Testo del messaggio mostrato all'utente.
     */
    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
    /**
     * @brief Configura un cell factory che mostra il testo completo della cella tramite tooltip.
     *
     * @pre @c colonna != null
     * @post Ogni cella valorizzata di @c colonna mostra il proprio contenuto completo al passaggio del mouse.
     *
     * @param[in] colonna Colonna della tabella a cui applicare il tooltip.
     */
    private void applicaTooltipColonna(TableColumn<Prenotazione, String> colonna) {
        colonna.setCellFactory(col -> new TableCell<Prenotazione, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setTooltip(creaTooltip(item));
                }
            }
        });
    }

    /**
     * @brief Crea un @c Tooltip configurato per visualizzare il testo completo della cella.
     *
     * @post Restituisce @c null se @c testo è nullo o vuoto, altrimenti un @c Tooltip con wrap attivo.
     *
     * @param[in] testo Testo da mostrare nel tooltip.
     * @return Istanza di @c Tooltip pronta all'uso oppure @c null.
     */
    private Tooltip creaTooltip(String testo) {
        if (testo == null || testo.isEmpty()) {
            return null;
        }
        Tooltip tooltip = new Tooltip(testo);
        tooltip.setShowDelay(Duration.millis(200));
        tooltip.setShowDuration(Duration.seconds(10));
        tooltip.setWrapText(true);
        tooltip.setMaxWidth(350);
        return tooltip;
    }
}