/**
 * @file GestionePrenotazione.java
 * @brief Servizio di dominio per la gestione delle prenotazioni delle aule.
 *
 * @details Coordina la logica applicativa sulle istanze di @c Prenotazione
 * secondo il paradigma Design by Contract: mantiene l'archivio ordinato in
 * memoria, valida e standardizza i dati, verifica le disponibilità di docenti
 * e aule evitando sovrapposizioni, filtra le prenotazioni in corso, gestisce
 * rimozioni in cascata e pulizia delle prenotazioni scadute rispetto a @c clock,
 * e sincronizza lo stato con il @c Repository dedicato.
 *
 * @invariant prenotazioni != null
 * @invariant repository != null
 * @invariant clock != null
 * @invariant Tutte le chiavi in @c prenotazioni sono codici non vuoti normalizzati in maiuscolo.
 *
 * @date Dicembre 09, 2026
 * @version 1.1
 */
package Segreteria.Service;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import Segreteria.Repository.Repository;
import Segreteria.Repository.RepositoryFactory;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * @class GestionePrenotazione
 * @brief Implementa @c Gestore per le entità @c Prenotazione.
 *
 * @details Garantisce l'integrità temporale e referenziale delle prenotazioni
 * attraverso precondizioni, postcondizioni e invarianti di servizio, delegando
 * la persistenza al @c Repository configurato e la misura del tempo a @c Clock.
 */
public class GestionePrenotazione implements Gestore<String, Prenotazione> {

    /**
     * @brief Archivio in memoria delle prenotazioni, indicizzato per codice normalizzato.
     */
    private final Map<String, Prenotazione> prenotazioni;

    /**
     * @brief Repository incaricato del caricamento e del salvataggio delle prenotazioni.
     */
    private final Repository<Prenotazione> repository;

    /**
     * @brief Orologio di riferimento per determinare scadenze e prenotazioni in corso.
     */
    private final Clock clock;

    // --- Costruttori ---

    /**
     * @brief Costruisce il servizio con repository CSV predefinito e orologio di sistema.
     *
     * @details Istanzia il repository tramite @c RepositoryFactory.creaRepositoryPrenotazioni,
     * imposta @c Clock.systemDefaultZone(), inizializza @c prenotazioni e invoca @c carica().
     *
     * @pre risolviDocente != null
     * @pre risolviAula != null
     * @post @c this.repository != null && @c this.clock != null && @c this.prenotazioni != null
     * @post @c this.prenotazioni contiene le prenotazioni valide caricate dal repository.
     *
     * @param[in] risolviDocente Funzione per risolvere un @c Docente a partire dall'e-mail.
     * @param[in] risolviAula Funzione per risolvere un'@c Aula a partire dal codice.
     * @throws IllegalArgumentException Se @c risolviDocente o @c risolviAula sono @c null.
     */
    public GestionePrenotazione(Function<String, Docente> risolviDocente,
                                Function<String, Aula> risolviAula) {
        this(RepositoryFactory.creaRepositoryPrenotazioni(risolviDocente, risolviAula),
             Clock.systemDefaultZone());
    }

    /**
     * @brief Costruttore del servizio con repository e @c Clock iniettati esplicitamente.
     *
     * @details Consente l'iniezione di dipendenze (utile anche per test deterministici
     * con @c Clock fisso o repository fittizi) e carica i dati persistenti.
     *
     * @pre repository != null
     * @pre clock != null
     * @post @c this.repository == repository && @c this.clock == clock && @c this.prenotazioni != null
     * @post @c this.prenotazioni contiene le prenotazioni caricate dal repository.
     *
     * @param[in] repository Repository per la persistenza delle prenotazioni.
     * @param[in] clock Orologio di riferimento per scadenze e stato attivo.
     * @throws IllegalArgumentException Se @c repository o @c clock sono @c null.
     */
    public GestionePrenotazione(Repository<Prenotazione> repository, Clock clock) {
        if (repository == null || clock == null) {
            throw new IllegalArgumentException("Repository e clock non possono essere nulli.");
        }
        this.repository = repository;
        this.clock = clock;
        this.prenotazioni = new TreeMap<>();
        carica();
    }

    // --- Metodi di Inserimento / Validazione ---

    /**
     * @brief Valida e standardizza i dati di una prenotazione restituendone una nuova istanza.
     *
     * @details Verifica che @c denominazione e @c tipoAttivita non siano nulli o vuoti,
     * standardizza la formattazione testuale e costruisce una @c Prenotazione validata.
     *
     * @pre denominazione != null && !denominazione.trim().isEmpty()
     * @pre tipoAttivita != null && !tipoAttivita.trim().isEmpty()
     * @pre docente != null
     * @pre aula != null
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * @post Restituisce una nuova istanza valida di @c Prenotazione con campi standardizzati.
     * @post Lo stato di @c this.prenotazioni e del repository rimane invariato.
     *
     * @param[in] denominazione Nome o descrizione dell'attività prenotata.
     * @param[in] tipoAttivita Tipologia dell'attività (es. @c Lezione, @c Esame, @c Seminario).
     * @param[in] docente Docente titolare della prenotazione.
     * @param[in] aula Aula assegnata alla prenotazione.
     * @param[in] data Data della prenotazione (o data di inizio se ricorrente).
     * @param[in] inizio Orario di inizio della fascia prenotata.
     * @param[in] fine Orario di fine della fascia prenotata.
     * @param[in] ricorrente @c true se la prenotazione si ripete settimanalmente, @c false altrimenti.
     * @return Nuova istanza di @c Prenotazione validata e standardizzata.
     * @throws IllegalArgumentException Se uno dei parametri viola i vincoli di validazione.
     */
    public Prenotazione validaEStandardizza(String denominazione, String tipoAttivita, Docente docente, Aula aula,
                                            LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {
        String tipoStandard = capitalizza(validaNonVuoto(tipoAttivita, "tipoAttivita"));
        String denomStandard = capitalizzaPrimaLettera(validaNonVuoto(denominazione, "denominazione"));
        return new Prenotazione(tipoStandard, denomStandard, docente, aula, data, inizio, fine, ricorrente);
    }

    // --- Metodi di Interfaccia (Gestore) ---

    /**
     * @brief Inserisce una nuova prenotazione previa verifica di unicità e disponibilità.
     *
     * @details Controlla che @c elemento sia non nullo, che il codice non sia già
     * registrato e che sia il docente sia l'aula risultino liberi nella fascia
     * richiesta; se tutte le verifiche passano, inserisce la prenotazione e invoca @c salva().
     *
     * @pre @c prenotazioni, @c repository e @c clock rispettano l'invariante di classe.
     * @post Se @c elemento != null, il codice non è duplicato e docente e aula sono
     *       disponibili: la prenotazione è presente in @c prenotazioni, @c salva() è
     *       invocata e il metodo restituisce @c true.
     * @post Altrimenti: @c prenotazioni rimane invariata e il metodo restituisce @c false.
     *
     * @param[in] elemento Istanza di @c Prenotazione da aggiungere.
     * @return @c true se la prenotazione è stata registrata, @c false altrimenti.
     */
    @Override
    public boolean aggiungi(Prenotazione elemento) {
        if (elemento == null) {
            return false;
        }

        String chiave = normalizzaCodice(elemento.getCodice());
        if (chiave.isEmpty() || prenotazioni.containsKey(chiave)) {
            return false;
        }

        boolean docenteLibero = docenteDisponibile(
                elemento.getDocente().getEmail(),
                elemento.getData(),
                elemento.getOraInizio(),
                elemento.getOraFine(),
                elemento.isRicorrente()
        );
        if (!docenteLibero) {
            return false;
        }

        boolean aulaLibera = aulaDisponibile(
                elemento.getAula().getCodice(),
                elemento.getData(),
                elemento.getOraInizio(),
                elemento.getOraFine(),
                elemento.isRicorrente()
        );
        if (!aulaLibera) {
            return false;
        }

        prenotazioni.put(chiave, elemento);
        salva();
        return true;
    }

    /**
     * @brief Rimuove dall'archivio la prenotazione con il codice indicato e persiste.
     *
     * @pre @c prenotazioni e @c repository rispettano l'invariante di classe.
     * @post Se @c id corrisponde a una prenotazione presente: l'elemento è rimosso da
     *       @c prenotazioni, @c salva() è invocata e il metodo restituisce @c true.
     * @post In caso contrario: @c prenotazioni resta invariata e il metodo restituisce @c false.
     *
     * @param[in] id Codice identificativo della prenotazione da rimuovere.
     * @return @c true se la prenotazione è stata rimossa, @c false altrimenti.
     */
    @Override
    public boolean rimuovi(String id) {
        String chiave = normalizzaCodice(id);
        if (chiave.isEmpty()) {
            return false;
        }

        Prenotazione rimossa = prenotazioni.remove(chiave);
        if (rimossa == null) {
            return false;
        }

        salva();
        return true;
    }

    /**
     * @brief Restituisce tutte le prenotazioni ordinate secondo l'ordinamento naturale.
     *
     * @pre @c prenotazioni != null.
     * @post Restituisce una nuova @c ArrayList ordinata tramite @c Collections.sort(lista)
     *       senza alterare @c this.prenotazioni né il repository.
     *
     * @return Lista ordinata delle prenotazioni presenti in archivio.
     */
    @Override
    public List<Prenotazione> getTutti() {
        List<Prenotazione> lista = new ArrayList<>(prenotazioni.values());
        Collections.sort(lista);
        return lista;
    }

    /**
     * @brief Persiste sul repository tutte le prenotazioni ordinate in archivio.
     *
     * @pre @c repository != null && @c prenotazioni != null.
     * @post @c repository.salvaTutti(getTutti()) è invocata; @c this.prenotazioni resta invariata.
     */
    @Override
    public void salva() {
        repository.salvaTutti(getTutti());
    }

    /**
     * @brief Ricarica in memoria le prenotazioni dal repository.
     *
     * @pre @c repository != null && @c prenotazioni != null.
     * @post @c this.prenotazioni contiene le prenotazioni valide con codice non vuoto
     *       caricate dal repository (o è vuota se @c caricaTutti() restituisce @c null o è vuota).
     */
    @Override
    public void carica() {
        prenotazioni.clear();
        List<Prenotazione> caricate = repository.caricaTutti();
        if (caricate != null) {
            for (Prenotazione p : caricate) {
                if (p != null) {
                    String chiave = normalizzaCodice(p.getCodice());
                    if (!chiave.isEmpty()) {
                        prenotazioni.put(chiave, p);
                    }
                }
            }
        }
    }

    // --- Metodi di Supporto e Ricerca ---

    /**
     * @brief Recupera una prenotazione tramite il codice identificativo.
     *
     * @pre @c prenotazioni != null.
     * @post Lo stato di @c prenotazioni e del repository rimane invariato.
     *
     * @param[in] codice Codice della prenotazione da cercare (case-insensitive, con trim).
     * @return La @c Prenotazione associata al codice, oppure @c null se non presente o non valido.
     */
    public Prenotazione getPerCodice(String codice) {
        String chiave = normalizzaCodice(codice);
        return chiave.isEmpty() ? null : prenotazioni.get(chiave);
    }

    /**
     * @brief Verifica se un docente è libero nella fascia temporale indicata.
     *
     * @pre emailDocente != null && !emailDocente.trim().isEmpty()
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * @post Restituisce @c true se nessuna prenotazione del docente si sovrappone alla
     *       fascia richiesta, @c false altrimenti; lo stato resta invariato.
     *
     * @param[in] emailDocente Indirizzo e-mail del docente.
     * @param[in] data Data della fascia da verificare.
     * @param[in] inizio Orario di inizio della fascia.
     * @param[in] fine Orario di fine della fascia.
     * @param[in] ricorrente @c true se la fascia richiesta è ricorrente, @c false altrimenti.
     * @return @c true se il docente è disponibile, @c false se esiste sovrapposizione.
     * @throws IllegalArgumentException Se @c emailDocente è nulla/vuota o la fascia non è valida.
     */
    public boolean docenteDisponibile(String emailDocente, LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {
        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email del docente non può essere nulla o vuota.");
        }
        validaFascia(data, inizio, fine);
        String emailNorm = emailDocente.trim().toLowerCase(Locale.ROOT);

        for (Prenotazione p : prenotazioni.values()) {
            if (p.getDocente().getEmail().equalsIgnoreCase(emailNorm)
                    && p.siSovrappone(data, inizio, fine, ricorrente)) {
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Verifica se un'aula è libera nella fascia temporale indicata.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * @post Restituisce @c true se nessuna prenotazione dell'aula si sovrappone alla
     *       fascia richiesta, @c false altrimenti; lo stato resta invariato.
     *
     * @param[in] codice Codice identificativo dell'aula.
     * @param[in] data Data della fascia da verificare.
     * @param[in] inizio Orario di inizio della fascia.
     * @param[in] fine Orario di fine della fascia.
     * @param[in] ricorrente @c true se la fascia richiesta è ricorrente, @c false altrimenti.
     * @return @c true se l'aula è disponibile, @c false se esiste sovrapposizione.
     * @throws IllegalArgumentException Se @c codice è nullo/vuoto o la fascia non è valida.
     */
    public boolean aulaDisponibile(String codice, LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {
        String codiceNorm = normalizzaCodice(codice);
        if (codiceNorm.isEmpty()) {
            throw new IllegalArgumentException("Il codice dell'aula non può essere nullo o vuoto.");
        }
        validaFascia(data, inizio, fine);

        for (Prenotazione p : prenotazioni.values()) {
            if (p.getAula().getCodice().equalsIgnoreCase(codiceNorm)
                    && p.siSovrappone(data, inizio, fine, ricorrente)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * @brief Verifica se un'aula è libera nella data e nella fascia oraria indicate,
     *        tenendo conto sia delle prenotazioni singole sia di quelle ricorrenti.
     *
     * @param[in] codiceAula Codice identificativo dell'aula.
     * @param[in] data Data richiesta.
     * @param[in] oraInizio Ora di inizio della fascia richiesta.
     * @param[in] oraFine Ora di fine della fascia richiesta.
     * @return @c true se non esistono prenotazioni (singole o ricorrenti) sovrapposte
     *         per quell'aula, @c false altrimenti.
    */
    public boolean isAulaDisponibile(String codiceAula, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        if (codiceAula == null || data == null || oraInizio == null || oraFine == null) {
            return false;
        }

        for (Prenotazione p : getTutti()) {
            boolean stessaAula = p.getAula() != null && codiceAula.equals(p.getAula().getCodice());

            if (stessaAula && corrispondeData(p, data)) {
                // Due intervalli [inizio1, fine1) e [inizio2, fine2) si sovrappongono
                // se e solo se inizio1 < fine2 && fine1 > inizio2
                boolean sovrapposta = oraInizio.isBefore(p.getOraFine()) && oraFine.isAfter(p.getOraInizio());
                if (sovrapposta) {
                    return false;
                }
            }
        }
        return true;
    }

    /* @brief Verifica se una prenotazione (singola o settimanale) ricade nella data specificata.
     *
     * @param[in] p Prenotazione da verificare.
     * @param[in] data Data target della ricerca.
     * @return @c true se la prenotazione è attiva nella data indicata, @c false altrimenti.
    */
    private boolean corrispondeData(Prenotazione p, LocalDate data) {
        LocalDate dataInizio = p.getData();
        if (dataInizio == null) {
            return false;
        }

        if (p.isRicorrente()) {
            return !data.isBefore(dataInizio)
                    && data.getDayOfWeek() == dataInizio.getDayOfWeek();
        }

        return data.equals(dataInizio);
    }
    
    /**
     * @brief Restituisce i docenti della lista fornita disponibili nella fascia indicata.
     *
     * @pre docenti != null
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * @post Restituisce una nuova lista (mai @c null) con i soli docenti non nulli e
     *       disponibili; lo stato del gestore e la lista @c docenti restano invariati.
     *
     * @param[in] docenti Lista dei docenti candidati.
     * @param[in] data Data della fascia richiesta.
     * @param[in] inizio Orario di inizio della fascia.
     * @param[in] fine Orario di fine della fascia.
     * @param[in] ricorrente @c true se la fascia richiesta è ricorrente, @c false altrimenti.
     * @return Lista dei docenti disponibili.
     * @throws IllegalArgumentException Se @c docenti è @c null o la fascia non è valida.
     */
    public List<Docente> filtraDocentiDisponibili(List<Docente> docenti, LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {
        if (docenti == null) {
            throw new IllegalArgumentException("La lista dei docenti non può essere nulla.");
        }
        validaFascia(data, inizio, fine);

        List<Docente> disponibili = new ArrayList<>();
        for (Docente d : docenti) {
            if (d != null && docenteDisponibile(d.getEmail(), data, inizio, fine, ricorrente)) {
                disponibili.add(d);
            }
        }
        return disponibili;
    }

    /**
     * @brief Restituisce le aule della lista fornita disponibili nella fascia indicata.
     *
     * @pre aule != null
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * @post Restituisce una nuova lista (mai @c null) con le sole aule non nulle e
     *       disponibili; lo stato del gestore e la lista @c aule restano invariati.
     *
     * @param[in] aule Lista delle aule candidate.
     * @param[in] data Data della fascia richiesta.
     * @param[in] inizio Orario di inizio della fascia.
     * @param[in] fine Orario di fine della fascia.
     * @param[in] ricorrente @c true se la fascia richiesta è ricorrente, @c false altrimenti.
     * @return Lista delle aule disponibili.
     * @throws IllegalArgumentException Se @c aule è @c null o la fascia non è valida.
     */
    public List<Aula> filtraAuleDisponibili(List<Aula> aule, LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {
        if (aule == null) {
            throw new IllegalArgumentException("La lista delle aule non può essere nulla.");
        }
        validaFascia(data, inizio, fine);

        List<Aula> disponibili = new ArrayList<>();
        for (Aula a : aule) {
            if (a != null && aulaDisponibile(a.getCodice(), data, inizio, fine, ricorrente)) {
                disponibili.add(a);
            }
        }
        return disponibili;
    }

    /**
     * @brief Restituisce tutte le prenotazioni attualmente in corso ordinate cronologicamente.
     *
     * @pre @c prenotazioni != null && @c clock != null.
     * @post Restituisce una nuova lista ordinata delle prenotazioni attive rispetto a
     *       @c LocalDateTime.now(clock); lo stato del gestore resta invariato.
     *
     * @return Lista delle prenotazioni in corso nell'istante corrente del @c clock.
     */
    public List<Prenotazione> getPrenotazioniInCorso() {
        LocalDateTime adesso = LocalDateTime.now(clock);
        List<Prenotazione> inCorso = new ArrayList<>();
        for (Prenotazione p : prenotazioni.values()) {
            if (p.isInCorso(adesso)) {
                inCorso.add(p);
            }
        }
        Collections.sort(inCorso);
        return inCorso;
    }

    /**
     * @brief Cerca tra le prenotazioni attualmente in corso quelle che matchano @c testo.
     *
     * @pre @c prenotazioni != null && @c clock != null.
     * @post Se @c testo è @c null o vuoto restituisce tutte le prenotazioni in corso,
     *       altrimenti solo quelle che contengono il filtro normalizzato in uno dei campi
     *       supportati; lo stato del gestore resta invariato.
     *
     * @param[in] testo Testo di ricerca opzionale.
     * @return Lista delle prenotazioni in corso compatibili con @c testo.
     */
    public List<Prenotazione> cercaInCorso(String testo) {
        String filtro = (testo == null) ? "" : testo.trim().toLowerCase(Locale.ROOT);
        List<Prenotazione> attive = getPrenotazioniInCorso();
        if (filtro.isEmpty()) {
            return attive;
        }

        List<Prenotazione> risultati = new ArrayList<>();
        for (Prenotazione p : attive) {
            if (corrispondeTesto(p, filtro)) {
                risultati.add(p);
            }
        }
        return risultati;
    }

    /**
     * @brief Conta le prenotazioni associate a un docente identificato da @c emailDocente.
     *
     * @pre @c prenotazioni != null.
     * @post Restituisce un intero maggiore o uguale a zero senza modificare @c prenotazioni.
     *
     * @param[in] emailDocente E-mail del docente.
     * @return Numero di prenotazioni associate al docente (0 se e-mail nulla/vuota o assente).
     */
    public int contaPerDocente(String emailDocente) {
        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            return 0;
        }
        String emailNorm = emailDocente.trim().toLowerCase(Locale.ROOT);
        int count = 0;
        for (Prenotazione p : prenotazioni.values()) {
            if (p.getDocente().getEmail().equalsIgnoreCase(emailNorm)) {
                count++;
            }
        }
        return count;
    }

    /**
     * @brief Conta le prenotazioni associate a un'aula identificata da @c codice.
     *
     * @pre @c prenotazioni != null.
     * @post Restituisce un intero maggiore o uguale a zero senza modificare @c prenotazioni.
     *
     * @param[in] codice Codice identificativo dell'aula.
     * @return Numero di prenotazioni associate all'aula (0 se codice nullo/vuoto o assente).
     */
    public int contaPerAula(String codice) {
        String codiceNorm = normalizzaCodice(codice);
        if (codiceNorm.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (Prenotazione p : prenotazioni.values()) {
            if (p.getAula().getCodice().equalsIgnoreCase(codiceNorm)) {
                count++;
            }
        }
        return count;
    }

    /**
     * @brief Rimuove in cascata tutte le prenotazioni associate a @c emailDocente e salva se necessario.
     *
     * @pre @c prenotazioni != null && @c repository != null.
     * @post Nessuna prenotazione in @c prenotazioni appartiene a @c emailDocente; se almeno
     *       una prenotazione è stata rimossa, @c salva() è invocata.
     *
     * @param[in] emailDocente E-mail del docente di cui rimuovere le prenotazioni.
     * @return Numero di prenotazioni rimosse (>= 0).
     */
    public int rimuoviPerDocente(String emailDocente) {
        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            return 0;
        }
        String emailNorm = emailDocente.trim().toLowerCase(Locale.ROOT);
        int rimosse = 0;

        Iterator<Prenotazione> it = prenotazioni.values().iterator();
        while (it.hasNext()) {
            Prenotazione p = it.next();
            if (p.getDocente().getEmail().equalsIgnoreCase(emailNorm)) {
                it.remove();
                rimosse++;
            }
        }

        if (rimosse > 0) {
            salva();
        }
        return rimosse;
    }

    /**
     * @brief Rimuove in cascata tutte le prenotazioni associate a @c codice aula e salva se necessario.
     *
     * @pre @c prenotazioni != null && @c repository != null.
     * @post Nessuna prenotazione in @c prenotazioni fa riferimento all'aula @c codice; se
     *       almeno una prenotazione è stata rimossa, @c salva() è invocata.
     *
     * @param[in] codice Codice dell'aula di cui rimuovere le prenotazioni.
     * @return Numero di prenotazioni rimosse (>= 0).
     */
    public int rimuoviPerAula(String codice) {
        String codiceNorm = normalizzaCodice(codice);
        if (codiceNorm.isEmpty()) {
            return 0;
        }
        int rimosse = 0;

        Iterator<Prenotazione> it = prenotazioni.values().iterator();
        while (it.hasNext()) {
            Prenotazione p = it.next();
            if (p.getAula().getCodice().equalsIgnoreCase(codiceNorm)) {
                it.remove();
                rimosse++;
            }
        }

        if (rimosse > 0) {
            salva();
        }
        return rimosse;
    }

    /**
     * @brief Aggiorna le prenotazioni ricorrenti passate ed elimina quelle non ricorrenti scadute.
     *
     * @details Confronta ogni prenotazione con @c LocalDateTime.now(clock): se la prenotazione
     *          è ricorrente e la sua occorrenza è già terminata, ne avanza la data di settimana
     *          in settimana fino a raggiungere la prima occorrenza non ancora conclusa; se non è
     *          ricorrente ed è scaduta, la rimuove dall'archivio. Invoca @c salva() se almeno una
     *          prenotazione è stata rimossa o aggiornata.
     *
     * @pre @c prenotazioni != null && @c repository != null && @c clock != null.
     * @post Nessuna prenotazione non ricorrente in @c prenotazioni soddisfa @c p.isScaduta(adesso).
     * @post Ogni prenotazione ricorrente in @c prenotazioni ha data e ora di fine >= @c adesso.
     * @post Se almeno una prenotazione è stata rimossa o aggiornata, @c salva() è invocata.
     *
     * @return Lista (mai @c null) delle prenotazioni non ricorrenti scadute rimosse dall'archivio.
     */
    public List<Prenotazione> pulisciPrenotazioniScadute() {
        LocalDateTime adesso = LocalDateTime.now(clock);
        List<Prenotazione> scadute = new ArrayList<>();
        List<Prenotazione> daReinserire = new ArrayList<>();
        boolean modificato = false;

        Iterator it = prenotazioni.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Prenotazione> entry = (Map.Entry<String, Prenotazione>) it.next();
            Prenotazione p = entry.getValue();

            if (p.isRicorrente() && p.getData() != null) {
                LocalDate prossimaData = p.getData();
                // Avanza di settimana in settimana finché la data + oraFine non è nel futuro
                while (LocalDateTime.of(prossimaData, p.getOraFine()).isBefore(adesso)) {
                    prossimaData = prossimaData.plusWeeks(1);
                }

                if (!prossimaData.equals(p.getData())) {
                    Prenotazione aggiornata = new Prenotazione(
                            p.getTipoAttivita(),
                            p.getDenominazione(),
                            p.getDocente(),
                            p.getAula(),
                            prossimaData,
                            p.getOraInizio(),
                            p.getOraFine(),
                            true
                    );
                    it.remove();
                    daReinserire.add(aggiornata);
                    modificato = true;
                }
            } else if (p.isScaduta(adesso)) {
                scadute.add(p);
                it.remove();
                modificato = true;
            }
        }

        for (Prenotazione aggiornata : daReinserire) {
            prenotazioni.put(normalizzaCodice(aggiornata.getCodice()), aggiornata);
        }

        if (modificato) {
            salva();
        }
        return scadute;
    }

    private boolean corrispondeTesto(Prenotazione p, String filtro) {
        return contiene(p.getCodice(), filtro)
                || contiene(p.getTipoAttivita(), filtro)
                || contiene(p.getDenominazione(), filtro)
                || contiene(p.getDocente().getCognome(), filtro)
                || contiene(p.getDocente().getNome(), filtro)
                || contiene(p.getDocente().getEmail(), filtro)
                || contiene(p.getAula().getCodice(), filtro)
                || contiene(p.getAula().getNome(), filtro)
                || contiene(p.getData().toString(), filtro);
    }

    private boolean contiene(String campo, String filtro) {
        return campo != null && campo.toLowerCase(Locale.ROOT).contains(filtro);
    }

    private static String normalizzaCodice(String codice) {
        return (codice == null) ? "" : codice.trim().toUpperCase(Locale.ROOT);
    }

    private static void validaFascia(LocalDate data, LocalTime inizio, LocalTime fine) {
        if (data == null) {
            throw new IllegalArgumentException("La data non può essere nulla.");
        }
        if (inizio == null || fine == null || !inizio.isBefore(fine)) {
            throw new IllegalArgumentException("La fascia oraria non è valida: l'inizio deve precedere la fine.");
        }
    }

    private static String validaNonVuoto(String valore, String campo) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new IllegalArgumentException("Il campo '" + campo + "' non può essere nullo o vuoto.");
        }
        return valore.trim();
    }

    private static String capitalizza(String valore) {
        String pulito = valore.trim();
        return pulito.substring(0, 1).toUpperCase(Locale.ROOT)
                + pulito.substring(1).toLowerCase(Locale.ROOT);
    }

    private static String capitalizzaPrimaLettera(String valore) {
        String pulito = valore.trim();
        return pulito.substring(0, 1).toUpperCase(Locale.ROOT) + pulito.substring(1);
    }
}