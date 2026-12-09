/**
 * @file GestionePrenotazione.java
 * @brief Servizio per la gestione delle prenotazioni delle aule.
 *
 * @details Implementa la logica di business relativa alle prenotazioni:
 * mantenimento dell'archivio in memoria, validazione e standardizzazione dei dati,
 * verifica delle disponibilità di docenti e aule, filtraggio e ricerca delle
 * prenotazioni attive, operazioni di conteggio/rimozione in cascata e pulizia
 * delle prenotazioni scadute rispetto all'orologio di sistema (Clock).
 *
 * @invariant prenotazioni != null
 * @invariant repository != null
 * @invariant clock != null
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

public class GestionePrenotazione implements Gestore<String, Prenotazione> {

    private final Map<String, Prenotazione> prenotazioni;
    private final Repository<Prenotazione> repository;
    private final Clock clock;

    // --- Costruttori ---

    /**
     * @brief Costruttore della classe GestionePrenotazione con repository CSV di default.
     *
     * @details Inizializza la struttura dati in memoria, istanzia il repository
     * tramite RepositoryFactory utilizzando le funzioni di risoluzione di docenti
     * e aule, configura l'orologio di sistema e carica le prenotazioni salvate.
     *
     * @pre risolviDocente != null
     * @pre risolviAula != null
     * @post this.repository != null && this.clock != null && this.prenotazioni != null
     *
     * @param[in] risolviDocente Funzione di risoluzione di un Docente a partire dall'email.
     * @param[in] risolviAula    Funzione di risoluzione di un'Aula a partire dal codice.
     * @throws IllegalArgumentException se una delle funzioni di risoluzione è nulla.
     */
    public GestionePrenotazione(Function<String, Docente> risolviDocente,
                                Function<String, Aula> risolviAula) {
        this(RepositoryFactory.creaRepositoryPrenotazioni(risolviDocente, risolviAula),
             Clock.systemDefaultZone());
    }

    /**
     * @brief Costruttore della classe GestionePrenotazione con dipendenze esplicite.
     *
     * @details Consente di iniettare un repository e un Clock personalizzati
     * (es. per test unitari deterministici) e carica subito i dati dal repository.
     *
     * @pre repository != null
     * @pre clock != null
     * @post this.repository == repository && this.clock == clock && this.prenotazioni != null
     *
     * @param[in] repository Repository utilizzato per la persistenza delle prenotazioni.
     * @param[in] clock      Orologio di riferimento per il calcolo di scadenze e stato in corso.
     * @throws IllegalArgumentException se repository o clock sono nulli.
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
     * @brief Valida e standardizza i dati di una nuova prenotazione, restituendone l'istanza.
     *
     * @details Verifica che i campi testuali non siano nulli o vuoti, normalizza
     * tipo di attività e denominazione e delega a Prenotazione la validazione
     * completa dei vincoli di dominio e la generazione del codice univoco.
     *
     * @pre denominazione != null && !denominazione.trim().isEmpty()
     * @pre tipoAttivita != null && !tipoAttivita.trim().isEmpty()
     * @pre docente != null
     * @pre aula != null
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * @post Lo stato dell'archivio in memoria rimane invariato.
     *
     * @param[in] denominazione Nome o descrizione dell'attività prenotata.
     * @param[in] tipoAttivita  Tipologia dell'attività (es. lezione, esame, seminario).
     * @param[in] docente       Docente titolare della prenotazione.
     * @param[in] aula          Aula assegnata alla prenotazione.
     * @param[in] data          Data della prenotazione (o data di inizio se ricorrente).
     * @param[in] inizio        Orario di inizio della fascia prenotata.
     * @param[in] fine          Orario di fine della fascia prenotata.
     * @param[in] ricorrente    true se la prenotazione è ricorrente settimanalmente, false altrimenti.
     * @return Una nuova istanza di Prenotazione con i campi validati e standardizzati.
     * @throws IllegalArgumentException se uno o più parametri violano i vincoli di validazione.
     */
    public Prenotazione validaEStandardizza(String denominazione, String tipoAttivita, Docente docente, Aula aula,
                                            LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {
        String tipoStandard = capitalizza(validaNonVuoto(tipoAttivita, "tipoAttivita"));
        String denomStandard = capitalizzaPrimaLettera(validaNonVuoto(denominazione, "denominazione"));
        return new Prenotazione(tipoStandard, denomStandard, docente, aula, data, inizio, fine, ricorrente);
    }

    // --- Metodi di Interfaccia (Gestore) ---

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

    @Override
    public List<Prenotazione> getTutti() {
        List<Prenotazione> lista = new ArrayList<>(prenotazioni.values());
        Collections.sort(lista);
        return lista;
    }

    @Override
    public void salva() {
        repository.salvaTutti(getTutti());
    }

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
     * @brief Recupera una prenotazione registrata tramite il suo codice identificativo.
     *
     * @param[in] codice Codice della prenotazione da cercare.
     * @return La prenotazione corrispondente, oppure null se non presente.
     */
    public Prenotazione getPerCodice(String codice) {
        String chiave = normalizzaCodice(codice);
        return chiave.isEmpty() ? null : prenotazioni.get(chiave);
    }

    /**
     * @brief Verifica se un docente è disponibile nella fascia temporale indicata.
     *
     * @details Controlla che non esistano prenotazioni già registrate per il docente
     * identificato da emailDocente che si sovrappongano alla fascia specificata.
     *
     * @pre emailDocente != null && !emailDocente.trim().isEmpty()
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     *
     * @param[in] emailDocente Email identificativa del docente.
     * @param[in] data         Data della fascia da verificare.
     * @param[in] inizio       Orario di inizio della fascia.
     * @param[in] fine         Orario di fine della fascia.
     * @param[in] ricorrente   true se la fascia richiesta è ricorrente, false altrimenti.
     * @return true se il docente è libero nella fascia indicata, false altrimenti.
     * @throws IllegalArgumentException se l'email o la fascia temporale non sono valide.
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
     * @brief Verifica se un'aula è disponibile nella fascia temporale indicata.
     *
     * @details Controlla che non esistano prenotazioni già registrate per l'aula
     * identificata da codice che si sovrappongano alla fascia specificata.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     *
     * @param[in] codice     Codice identificativo dell'aula.
     * @param[in] data       Data della fascia da verificare.
     * @param[in] inizio     Orario di inizio della fascia.
     * @param[in] fine       Orario di fine della fascia.
     * @param[in] ricorrente true se la fascia richiesta è ricorrente, false altrimenti.
     * @return true se l'aula è libera nella fascia indicata, false altrimenti.
     * @throws IllegalArgumentException se il codice o la fascia temporale non sono validi.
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
     * @brief Filtra una lista di docenti restituendo solo quelli disponibili nella fascia indicata.
     *
     * @pre docenti != null
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * @post Lo stato del gestore e la lista in ingresso rimangono invariati.
     *
     * @param[in] docenti    Lista dei docenti candidati.
     * @param[in] data       Data della fascia richiesta.
     * @param[in] inizio     Orario di inizio della fascia.
     * @param[in] fine       Orario di fine della fascia.
     * @param[in] ricorrente true se la fascia richiesta è ricorrente, false altrimenti.
     * @return Lista dei docenti disponibili (mai null; vuota se nessuno è disponibile).
     * @throws IllegalArgumentException se la lista o la fascia temporale non sono valide.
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
     * @brief Filtra una lista di aule restituendo solo quelle disponibili nella fascia indicata.
     *
     * @pre aule != null
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     * @post Lo stato del gestore e la lista in ingresso rimangono invariati.
     *
     * @param[in] aule       Lista delle aule candidate.
     * @param[in] data       Data della fascia richiesta.
     * @param[in] inizio     Orario di inizio della fascia.
     * @param[in] fine       Orario di fine della fascia.
     * @param[in] ricorrente true se la fascia richiesta è ricorrente, false altrimenti.
     * @return Lista delle aule disponibili (mai null; vuota se nessuna è disponibile).
     * @throws IllegalArgumentException se la lista o la fascia temporale non sono valide.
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
     * @details Valuta quali prenotazioni risultano attive rispetto all'istante
     * corrente fornito dal clock configurato.
     *
     * @return Lista delle prenotazioni attualmente in corso.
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
     * @brief Cerca tra le prenotazioni attualmente in corso quelle corrispondenti al testo fornito.
     *
     * @details Filtra le prenotazioni attive rispetto al clock corrente verificando
     * la corrispondenza del testo con codice, docente, aula, denominazione, tipo di attività o data.
     *
     * @param[in] testo Criterio di ricerca testuale (se null o vuoto restituisce tutte le attive).
     * @return Lista delle prenotazioni in corso corrispondenti al filtro.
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
     * @brief Conta il numero di prenotazioni associate a un determinato docente.
     *
     * @param[in] emailDocente Email identificativa del docente.
     * @return Numero di prenotazioni attualmente registrate per il docente (>= 0).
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
     * @brief Conta il numero di prenotazioni associate a una determinata aula.
     *
     * @param[in] codice Codice identificativo dell'aula.
     * @return Numero di prenotazioni attualmente registrate per l'aula (>= 0).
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
     * @brief Rimuove tutte le prenotazioni associate a un determinato docente.
     *
     * @details Utilizzato per mantenere l'integrità referenziale in caso di
     * eliminazione di un docente dall'archivio.
     *
     * @post Nessuna prenotazione nell'archivio fa più riferimento a emailDocente.
     *
     * @param[in] emailDocente Email identificativa del docente.
     * @return Numero di prenotazioni effettivamente rimosse (>= 0).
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
     * @brief Rimuove tutte le prenotazioni associate a una determinata aula.
     *
     * @details Utilizzato per mantenere l'integrità referenziale in caso di
     * eliminazione di un'aula dall'archivio.
     *
     * @post Nessuna prenotazione nell'archivio fa più riferimento a codice.
     *
     * @param[in] codice Codice identificativo dell'aula.
     * @return Numero di prenotazioni effettivamente rimosse (>= 0).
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
     * @brief Rimuove dall'archivio tutte le prenotazioni scadute rispetto all'istante corrente.
     *
     * @details Individua ed elimina le prenotazioni non ricorrenti la cui data e
     * ora di fine risultano precedenti all'istante fornito dal clock configurato.
     *
     * @post Nessuna prenotazione scaduta è più presente in prenotazioni.
     *
     * @return Lista delle prenotazioni rimosse perché scadute (mai null; vuota se nessuna era scaduta).
     */
    public List<Prenotazione> pulisciPrenotazioniScadute() {
        LocalDateTime adesso = LocalDateTime.now(clock);
        List<Prenotazione> scadute = new ArrayList<>();

        Iterator<Prenotazione> it = prenotazioni.values().iterator();
        while (it.hasNext()) {
            Prenotazione p = it.next();
            if (p.isScaduta(adesso)) {
                scadute.add(p);
                it.remove();
            }
        }

        if (!scadute.isEmpty()) {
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