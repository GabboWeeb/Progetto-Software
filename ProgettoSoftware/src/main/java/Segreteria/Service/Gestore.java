/**
 * @file Gestore.java
 * @brief Interfaccia generica per i servizi di gestione delle entità di dominio.
 *
 * @details Definisce il contratto comune per le operazioni CRUD di base
 * (lettura, ricerca, inserimento, rimozione) e per la sincronizzazione
 * con lo strato di persistenza (salvataggio e caricamento).
 *
 * @param <K> Tipo della chiave identificativa dell'entità (es. String, Integer).
 * @param <T> Tipo dell'entità gestita (es. Aula, Docente, Prenotazione).
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Service;

import java.util.List;

public interface Gestore<K, T> {

    /**
     * @brief Restituisce l'elenco completo delle entità gestite.
     *
     * @details Recupera tutte le istanze attualmente presenti nell'archivio in memoria.
     *
     *
     * @return Lista contenente tutte le entità presenti (mai null; vuota se l'archivio è vuoto).
     */
    List<T> getTutti();

    /**
     * @brief Cerca le entità corrispondenti al criterio testuale fornito.
     *
     * @details Filtra gli elementi presenti nell'archivio in base a una corrispondenza
     * (tipicamente case-insensitive e parziale) sui campi principali dell'entità.
     *
     * @pre testo != null
     *
     * @param[in] testo Criterio di ricerca testuale.
     * @return Lista delle entità corrispondenti al filtro (mai null; vuota se non vi sono corrispondenze).
     */
    List<T> cerca(String testo);

    /**
     * @brief Aggiunge una nuova entità all'archivio.
     *
     * @details Inserisce l'elemento nell'archivio in memoria solo se non è già
     * presente un'entità con lo stesso identificativo.
     *
     * @pre elemento != null
     * @post Se l'operazione ha successo, elemento è presente nell'archivio.
     *
     * @param[in] elemento Entità da inserire nell'archivio.
     * @return true se l'entità è stata aggiunta con successo, false se era già presente o non inseribile.
     */
    boolean aggiungi(T elemento);

    /**
     * @brief Rimuove dall'archivio l'entità identificata dalla chiave fornita.
     *
     * @pre id != null
     * @post Nessuna entità con identificativo id è presente nell'archivio.
     *
     * @param[in] id Chiave identificativa dell'entità da rimuovere.
     * @return true se l'entità è stata trovata e rimossa, false se non era presente.
     */
    boolean rimuovi(K id);

    /**
     * @brief Persiste lo stato corrente dell'archivio sul repository associato.
     *
     * @details Salva tutte le entità attualmente presenti in memoria sullo strato
     * di persistenza configurato.
     *
     * @post I dati sul repository risultano allineati con lo stato corrente in memoria.
     */
    void salva();

    /**
     * @brief Carica le entità dal repository associato nell'archivio in memoria.
     *
     * @details Ripristina lo stato dell'archivio in memoria leggendo i dati
     * precedentemente salvati sullo strato di persistenza.
     *
     * @post L'archivio in memoria contiene i dati caricati dal repository.
     */
    void carica();
}