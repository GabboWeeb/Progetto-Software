/**
 * @file GestioneDocente.java
 * @brief Servizio di dominio per la gestione dei docenti universitari.
 *
 * @details Coordina la logica applicativa sulle istanze di @c Docente secondo il
 * paradigma Design by Contract: mantiene l'archivio ordinato in memoria tramite
 * @c TreeMap indicizzato per e-mail normalizzata in minuscolo, standardizza i
 * campi anagrafici (@c nome e @c cognome), verifica l'unicità dell'indirizzo
 * e-mail e sincronizza lo stato con il @c Repository dedicato.
 *
 * @invariant docenti != null
 * @invariant repository != null
 * @invariant Tutte le chiavi in @c docenti corrispondono a @c docente.getEmail().trim().toLowerCase().
 *
 * @date Dicembre 07, 2026
 * @version 1.1
 */
package Segreteria.Service;

import Segreteria.Model.Docente;
import Segreteria.Repository.Repository;
import Segreteria.Repository.RepositoryFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * @class GestioneDocente
 * @brief Implementa @c GestoreModificabile per le entità @c Docente.
 *
 * @details Garantisce che ogni operazione rispetti gli invarianti del servizio
 * e quelli del modello @c Docente, delegando al repository la persistenza su file.
 */
public class GestioneDocente implements GestoreModificabile<String, Docente> {

    /**
     * @brief Archivio in memoria dei docenti, ordinato per indirizzo e-mail.
     */
    private final Map<String, Docente> docenti;

    /**
     * @brief Repository incaricato del caricamento e del salvataggio persistente dei docenti.
     */
    private final Repository<Docente> repository;

    // --- Costruttori ---

    /**
     * @brief Costruisce il servizio di gestione docenti e carica i dati persistenti.
     *
     * @details Crea il repository tramite @c RepositoryFactory.creaRepositoryDocenti(),
     * inizializza la mappa @c docenti e invoca @c carica().
     *
     * @post this.repository != null && this.docenti != null
     * @post @c this.docenti contiene i docenti validi caricati dal repository.
     */
    public GestioneDocente() {
        this.repository = RepositoryFactory.creaRepositoryDocenti();
        this.docenti = new TreeMap<>();
        carica();
    }

    // --- Inserimento / Validazione ---

    /**
     * @brief Valida i parametri e costruisce un nuovo @c Docente con campi standardizzati.
     *
     * @details Delega a @c Docente la validazione formale e la normalizzazione
     * dell'e-mail, quindi capitalizza @c nome e @c cognome tramite @c standardizza.
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @pre email != null && !email.trim().isEmpty()
     * @post Restituisce un'istanza valida di @c Docente con e-mail in minuscolo e
     *       @c nome, @c cognome capitalizzati.
     * @post Lo stato di @c this.docenti e del repository rimane invariato.
     *
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @param[in] email Indirizzo e-mail istituzionale del docente.
     * @return Nuova istanza di @c Docente validata e standardizzata.
     * @throws IllegalArgumentException Se uno dei parametri viola i vincoli di @c Docente.
     */
    public Docente validaEStandardizza(String nome, String cognome, String email) {
        Docente docente = new Docente(email, nome, cognome);
        standardizza(docente);
        return docente;
    }

    // --- Metodi di Interfaccia (GestoreModificabile) ---

    /**
     * @brief Inserisce un nuovo docente nell'archivio e persiste lo stato aggiornato.
     *
     * @details Verifica che @c elemento non sia nullo e che la sua e-mail non sia
     * già presente in @c docenti; in tal caso standardizza i campi, inserisce il
     * docente e invoca @c salva().
     *
     * @pre @c docenti e @c repository rispettano l'invariante di classe.
     * @post Se @c elemento != null e @c !docenti.containsKey(elemento.getEmail()):
     *       il docente è presente in @c docenti con campi standardizzati, @c salva()
     *       è invocata e il metodo restituisce @c true.
     * @post Se @c elemento == null o l'e-mail è già presente: l'archivio non viene
     *       modificato e il metodo restituisce @c false.
     *
     * @param[in] elemento Istanza di @c Docente da aggiungere.
     * @return @c true se l'inserimento è andato a buon fine, @c false altrimenti.
     */
    @Override
    public boolean aggiungi(Docente elemento) {
        if (elemento == null || docenti.containsKey(elemento.getEmail())) {
            return false;
        }

        standardizza(elemento);
        docenti.put(elemento.getEmail(), elemento);
        salva();
        return true;
    }

    /**
     * @brief Aggiorna i dati anagrafici mutabili di un docente esistente e salva.
     *
     * @details Normalizza @c elemento.getEmail() per individuare il docente in
     * @c docenti; se trovato, standardizza i campi di @c elemento, aggiorna @c nome
     * e @c cognome sull'istanza registrata (se distinta) e invoca @c salva().
     *
     * @pre @c docenti e @c repository rispettano l'invariante di classe.
     * @post Se @c elemento != null, @c elemento.getEmail() != null ed esiste un docente
     *       con tale chiave: @c nome e @c cognome del docente registrato sono aggiornati
     *       e standardizzati, @c salva() è invocata e il metodo restituisce @c true.
     * @post Se @c elemento == null, l'e-mail è nulla o il docente non esiste: lo stato
     *       resta invariato e il metodo restituisce @c false.
     *
     * @param[in] elemento Istanza di @c Docente contenente l'e-mail esistente e i nuovi dati anagrafici.
     * @return @c true se la modifica è stata applicata, @c false altrimenti.
     */
    @Override
    public boolean modifica(Docente elemento) {
        if (elemento == null || elemento.getEmail() == null) {
            return false;
        }

        String chiave = elemento.getEmail().trim().toLowerCase();
        Docente esistente = docenti.get(chiave);
        if (esistente == null) {
            return false;
        }

        standardizza(elemento);
        if (esistente != elemento) {
            esistente.setNome(elemento.getNome());
            esistente.setCognome(elemento.getCognome());
        }

        salva();
        return true;
    }

    /**
     * @brief Rimuove dall'archivio il docente identificato dall'e-mail indicata e persiste.
     *
     * @details Normalizza @c email con @c trim().toLowerCase(); se il docente è
     * presente in @c docenti, lo rimuove e invoca @c salva().
     *
     * @pre @c docenti e @c repository rispettano l'invariante di classe.
     * @post Se @c email è non nulla/non vuota e corrisponde a un docente presente:
     *       il docente è rimosso da @c docenti, @c salva() è invocata e il metodo
     *       restituisce @c true.
     * @post In caso contrario: @c docenti rimane invariata e il metodo restituisce @c false.
     *
     * @param[in] email Indirizzo e-mail del docente da rimuovere.
     * @return @c true se il docente è stato rimosso, @c false altrimenti.
     */
    @Override
    public boolean rimuovi(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        Docente rimosso = docenti.remove(email.trim().toLowerCase());
        if (rimosso == null) {
            return false;
        }

        salva();
        return true;
    }

    /**
     * @brief Restituisce una copia in lista di tutti i docenti ordinata per cognome e nome.
     *
     * @pre @c docenti != null.
     * @post Restituisce una nuova @c ArrayList ordinata tramite @c Collections.sort(lista)
     *       (per cognome, nome ed e-mail) senza alterare @c this.docenti né il repository.
     *
     * @return Lista ordinata dei docenti attualmente presenti in archivio.
     */
    @Override
    public List<Docente> getTutti() {
        List<Docente> lista = new ArrayList<>(docenti.values());
        Collections.sort(lista);
        return lista;
    }

    /**
     * @brief Persiste sul repository tutti i docenti attualmente presenti in memoria.
     *
     * @pre @c repository != null && @c docenti != null.
     * @post @c repository.salvaTutti(...) è invocata con una lista dei docenti correnti;
     *       @c this.docenti rimane invariata.
     */
    @Override
    public void salva() {
        repository.salvaTutti(new ArrayList<>(docenti.values()));
    }

    /**
     * @brief Ricarica in memoria l'archivio dei docenti dal repository.
     *
     * @details Svuota @c docenti e reinserisce gli elementi non nulli restituiti da
     * @c repository.caricaTutti(), indicizzandoli per e-mail normalizzata.
     *
     * @pre @c repository != null && @c docenti != null.
     * @post @c this.docenti contiene i docenti validi caricati dal repository (o è vuota
     *       se @c caricaTutti() restituisce @c null o una lista vuota).
     */
    @Override
    public void carica() {
        docenti.clear();
        List<Docente> caricate = repository.caricaTutti();
        if (caricate != null) {
            for (Docente d : caricate) {
                if (d != null) {
                    String chiave = d.getEmail().trim().toLowerCase();
                    docenti.put(chiave, d);
                }
            }
        }
    }

    // --- Metodi di Supporto e Ricerca ---

    /**
     * @brief Standardizza @c nome e @c cognome del docente senza alterarne l'e-mail.
     *
     * @pre docente != null
     * @post @c nome e @c cognome di @c docente risultano capitalizzati (iniziale
     *       maiuscola e resto minuscolo); l'e-mail resta invariata.
     *
     * @param[in] docente Istanza di @c Docente da standardizzare.
     */
    private void standardizza(Docente docente) {
        docente.setNome(capitalizza(docente.getNome()));
        docente.setCognome(capitalizza(docente.getCognome()));
    }

    /**
     * @brief Formatta una stringa non vuota con iniziale maiuscola e resto minuscolo.
     *
     * @pre valore != null && !valore.trim().isEmpty()
     * @post Restituisce la stringa con il primo carattere maiuscolo e i successivi minuscoli.
     *
     * @param[in] valore Stringa da capitalizzare.
     * @return Stringa formattata.
     */
    private static String capitalizza(String valore) {
        String pulito = valore.trim();
        return pulito.substring(0, 1).toUpperCase() + pulito.substring(1).toLowerCase();
    }

    /**
     * @brief Verifica se esiste un docente registrato con l'indirizzo e-mail specificato.
     *
     * @pre @c docenti != null.
     * @post Lo stato di @c docenti e del repository non viene modificato.
     *
     * @param[in] email Indirizzo e-mail da controllare (case-insensitive, con trim).
     * @return @c true se l'e-mail è presente in @c docenti, @c false se nulla/vuota o assente.
     */
    public boolean esisteEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return docenti.containsKey(email.trim().toLowerCase());
    }

    /**
     * @brief Recupera il docente associato all'indirizzo e-mail specificato.
     *
     * @pre @c docenti != null.
     * @post Lo stato di @c docenti e del repository non viene modificato.
     *
     * @param[in] email Indirizzo e-mail del docente da recuperare (case-insensitive, con trim).
     * @return L'istanza di @c Docente corrispondente all'e-mail, oppure @c null se non trovata
     *         o se @c email è nulla/vuota.
     */
    public Docente getPerEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return docenti.get(email.trim().toLowerCase(Locale.ROOT));
    }
}