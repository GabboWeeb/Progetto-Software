/**
 * @file GestioneAula.java
 * @brief Servizio di dominio per la gestione delle aule universitarie.
 *
 * @details Coordina la logica applicativa sulle istanze di @c Aula secondo il
 * paradigma Design by Contract: mantiene l'archivio ordinato in memoria tramite
 * @c TreeMap indicizzato per codice, standardizza i campi testuali mutabili,
 * verifica la presenza/unicità delle aule e sincronizza lo stato con il
 * @c Repository dedicato.
 *
 * @invariant aule != null
 * @invariant repository != null
 * @invariant Tutte le chiavi in @c aule corrispondono a @c aula.getCodice() in maiuscolo.
 *
 * @date Dicembre 07, 2026
 * @version 1.1
 */
package Segreteria.Service;

import Segreteria.Model.Aula;
import Segreteria.Repository.Repository;
import Segreteria.Repository.RepositoryFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * @class GestioneAula
 * @brief Implementa @c GestoreModificabile per le entità @c Aula.
 *
 * @details Garantisce che ogni operazione rispetti gli invarianti del servizio
 * e quelli del modello @c Aula, delegando al repository la persistenza su file.
 */
public class GestioneAula implements GestoreModificabile<String, Aula> {

    /**
     * @brief Archivio in memoria delle aule, ordinato per codice identificativo.
     */
    private final Map<String, Aula> aule;

    /**
     * @brief Repository incaricato del caricamento e del salvataggio persistente delle aule.
     */
    private final Repository<Aula> repository;

    // --- Costruttori ---

    /**
     * @brief Costruisce il servizio di gestione aule e carica i dati persistenti.
     *
     * @details Crea il repository tramite @c RepositoryFactory.creaRepositoryAule(),
     * inizializza la mappa @c aule e invoca @c carica().
     *
     * @post this.repository != null && this.aule != null
     * @post @c this.aule contiene le aule valide caricate dal repository.
     */
    public GestioneAula() {
        this.repository = RepositoryFactory.creaRepositoryAule();
        this.aule = new TreeMap<>();
        carica();
    }

    // --- Inserimento / Validazione ---

    /**
     * @brief Valida i parametri e costruisce una nuova @c Aula con campi testuali standardizzati.
     *
     * @details Delega a @c Aula la validazione formale e la generazione del codice,
     * quindi converte in maiuscolo @c nome, @c edificio e @c piano tramite @c standardizza.
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @pre piano != null && !piano.trim().isEmpty()
     * @pre capienza > 0
     * @post Restituisce un'istanza valida di @c Aula con campi testuali in maiuscolo.
     * @post Lo stato di @c this.aule e del repository rimane invariato.
     *
     * @param[in] nome Denominazione dell'aula.
     * @param[in] edificio Edificio di appartenenza dell'aula.
     * @param[in] piano Piano dell'edificio in cui si trova l'aula.
     * @param[in] capienza Capienza massima dell'aula (> 0).
     * @return Nuova istanza di @c Aula validata e standardizzata.
     * @throws IllegalArgumentException Se uno dei parametri viola i vincoli di @c Aula.
     */
    public Aula validaEStandardizza(String nome, String edificio, String piano, int capienza) {
        Aula aula = new Aula(nome, edificio, piano, capienza);
        standardizza(aula);
        return aula;
    }

    // --- Metodi di Interfaccia (GestoreModificabile) ---

    /**
     * @brief Inserisce una nuova aula nell'archivio e persiste lo stato aggiornato.
     *
     * @details Verifica che @c elemento non sia nullo e che il suo codice non sia
     * già presente in @c aule; in tal caso standardizza i campi, inserisce l'aula
     * e invoca @c salva().
     *
     * @pre @c aule e @c repository rispettano l'invariante di classe.
     * @post Se @c elemento != null e @c !aule.containsKey(elemento.getCodice()):
     *       l'aula è presente in @c aule con campi standardizzati, @c salva() è invocata
     *       e il metodo restituisce @c true.
     * @post Se @c elemento == null o il codice è già presente: l'archivio non viene
     *       modificato e il metodo restituisce @c false.
     *
     * @param[in] elemento Istanza di @c Aula da aggiungere.
     * @return @c true se l'inserimento è andato a buon fine, @c false altrimenti.
     */
    @Override
    public boolean aggiungi(Aula elemento) {
        if (elemento == null || aule.containsKey(elemento.getCodice())) {
            return false;
        }

        standardizza(elemento);
        aule.put(elemento.getCodice(), elemento);
        salva();
        return true;
    }

    /**
     * @brief Aggiorna i dati mutabili di un'aula già presente in archivio e salva.
     *
     * @details Individua l'aula tramite @c elemento.getCodice(); se trovata,
     * standardizza i campi di @c elemento, aggiorna @c nome, @c edificio, @c piano
     * e @c capienza sull'istanza registrata e invoca @c salva().
     *
     * @pre @c aule e @c repository rispettano l'invariante di classe.
     * @post Se @c elemento != null ed esiste un'aula con lo stesso codice: i campi
     *       mutabili dell'aula registrata sono aggiornati e standardizzati, @c salva()
     *       è invocata e il metodo restituisce @c true.
     * @post Se @c elemento == null o il codice non esiste: lo stato resta invariato
     *       e il metodo restituisce @c false.
     *
     * @param[in] elemento Istanza di @c Aula contenente il codice esistente e i nuovi valori.
     * @return @c true se la modifica è stata applicata, @c false altrimenti.
     */
    @Override
    public boolean modifica(Aula elemento) {
        if (elemento == null) {
            return false;
        }

        Aula esistente = aule.get(elemento.getCodice());
        if (esistente == null) {
            return false;
        }

        standardizza(elemento);

        esistente.setNome(elemento.getNome());
        esistente.setEdificio(elemento.getEdificio());
        esistente.setPiano(elemento.getPiano());
        esistente.setCapienza(elemento.getCapienza());

        salva();
        return true;
    }

    /**
     * @brief Rimuove dall'archivio l'aula identificata dal codice indicato e persiste.
     *
     * @details Normalizza @c id con @c trim().toUpperCase(); se l'aula è presente
     * in @c aule, la rimuove e invoca @c salva().
     *
     * @pre @c aule e @c repository rispettano l'invariante di classe.
     * @post Se @c id è non nullo/non vuoto e corrisponde a un'aula presente: l'aula
     *       è rimossa da @c aule, @c salva() è invocata e il metodo restituisce @c true.
     * @post In caso contrario: @c aule rimane invariata e il metodo restituisce @c false.
     *
     * @param[in] id Codice identificativo dell'aula da rimuovere.
     * @return @c true se l'aula è stata rimossa, @c false altrimenti.
     */
    @Override
    public boolean rimuovi(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }

        Aula rimossa = aule.remove(id.trim().toUpperCase());
        if (rimossa == null) {
            return false;
        }

        salva();
        return true;
    }

    /**
     * @brief Restituisce una copia in lista di tutte le aule presenti in memoria.
     *
     * @pre @c aule != null.
     * @post Restituisce una nuova @c ArrayList contenente le aule attuali senza
     *       alterare @c this.aule né il repository.
     *
     * @return Lista delle aule attualmente presenti in archivio.
     */
    @Override
    public List<Aula> getTutti() {
        return new ArrayList<>(aule.values());
    }

    /**
     * @brief Persiste sul repository tutte le aule attualmente presenti in memoria.
     *
     * @pre @c repository != null && @c aule != null.
     * @post @c repository.salvaTutti(...) è invocata con una lista delle aule correnti;
     *       @c this.aule rimane invariata.
     */
    @Override
    public void salva() {
        repository.salvaTutti(new ArrayList<>(aule.values()));
    }

    /**
     * @brief Ricarica in memoria l'archivio delle aule dal repository.
     *
     * @details Svuota @c aule e reinserisce gli elementi non nulli restituiti da
     * @c repository.caricaTutti().
     *
     * @pre @c repository != null && @c aule != null.
     * @post @c this.aule contiene le aule valide caricate dal repository (o è vuota
     *       se @c caricaTutti() restituisce @c null o una lista vuota).
     */
    @Override
    public void carica() {
        aule.clear();
        List<Aula> caricate = repository.caricaTutti();
        if (caricate != null) {
            for (Aula a : caricate) {
                if (a != null) {
                    aule.put(a.getCodice(), a);
                }
            }
        }
    }

    // --- Metodi di Supporto e Ricerca ---

    /**
     * @brief Standardizza in maiuscolo @c nome, @c edificio e @c piano dell'aula.
     *
     * @pre aula != null
     * @post I campi mutabili @c nome, @c edificio e @c piano di @c aula sono in
     *       maiuscolo; il codice identificativo rimane immutato.
     *
     * @param[in] aula Istanza di @c Aula da standardizzare.
     */
    private void standardizza(Aula aula) {
        aula.setNome(aula.getNome().toUpperCase());
        aula.setEdificio(aula.getEdificio().toUpperCase());
        aula.setPiano(aula.getPiano().toUpperCase());
    }

    /**
     * @brief Verifica se esiste un'aula registrata con il codice specificato.
     *
     * @pre @c aule != null.
     * @post Lo stato di @c aule e del repository non viene modificato.
     *
     * @param[in] codice Codice dell'aula da cercare (case-insensitive, con trim).
     * @return @c true se il codice è presente in @c aule, @c false se nullo/vuoto o assente.
     */
    public boolean esisteCodice(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return false;
        }
        return aule.containsKey(codice.trim().toUpperCase());
    }

    /**
     * @brief Recupera l'aula associata al codice specificato.
     *
     * @pre @c aule != null.
     * @post Lo stato di @c aule e del repository non viene modificato.
     *
     * @param[in] codice Codice dell'aula da recuperare (case-insensitive, con trim).
     * @return L'istanza di @c Aula corrispondente al codice, oppure @c null se non trovata
     *         o se @c codice è nullo/vuoto.
     */
    public Aula getPerCodice(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return null;
        }
        return aule.get(codice.trim().toUpperCase(Locale.ROOT));
    }
}