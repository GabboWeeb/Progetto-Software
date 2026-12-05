/*
* @file Gestore.java
* @brief
*
* @details 
*
* @date Dicembre 05, 2026
* @version 1.0
*/
package Segreteria.Service;

public interface Gestore<K, T> {
    
    /**
    * @brief Calculates the factorial of a number.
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
    public List<T> getTutti();
    
    /**
    * @brief Calculates the factorial of a number.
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
    public List<T> cerca();
    
    /**
    * @brief Calculates the factorial of a number.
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
    public boolean aggiungi(T elemento);
    
    /**
    * @brief Calculates the factorial of a number.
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
    public boolean rimuovi(K id);
    
    /**
    * @brief Calculates the factorial of a number.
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
    public void salva();
    
    /**
    * @brief Calculates the factorial of a number.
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
    public void carica();
}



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
     * @post Lo stato dell'archivio rimane invariato.
     *
     * @return Lista contenente tutte le entità presenti (mai null; vuota se l'archivio è vuoto).
     */
    public List<T> getTutti();

    /**
     * @brief Cerca le entità corrispondenti al criterio testuale fornito.
     *
     * @details Filtra gli elementi presenti nell'archivio in base a una corrispondenza
     * (tipicamente case-insensitive e parziale) sui campi principali dell'entità.
     *
     * @pre testo != null
     * @post Lo stato dell'archivio rimane invariato.
     *
     * @param[in] testo Criterio di ricerca testuale.
     * @return Lista delle entità corrispondenti al filtro (mai null; vuota se non vi sono corrispondenze).
     */
    public List<T> cerca(String testo);

    /**
     * @brief Aggiunge una nuova entità all'archivio.
     *
     * @details Inserisce l'elemento nell'archivio in memoria solo se non è già
     * presente un'entità con lo stesso identificativo.
     *
     * @pre elemento != null
     * @post Se l'operazione ha successo, elemento è presente nell'archivio e la dimensione aumenta di 1.
     *
     * @param[in] elemento Entità da inserire nell'archivio.
     * @return true se l'entità è stata aggiunta con successo, false se era già presente o non inseribile.
     */
    public boolean aggiungi(T elemento);

    /**
     * @brief Rimuove dall'archivio l'entità identificata dalla chiave fornita.
     *
     * @pre id != null
     * @post Nessuna entità con identificativo id è presente nell'archivio.
     *
     * @param[in] id Chiave identificativa dell'entità da rimuovere.
     * @return true se l'entità è stata trovata e rimossa, false se non era presente.
     */
    public boolean rimuovi(K id);

    /**
     * @brief Persiste lo stato corrente dell'archivio sul repository associato.
     *
     * @details Salva tutte le entità attualmente presenti in memoria sullo strato
     * di persistenza configurato.
     *
     * @post I dati sul repository risultano allineati con lo stato corrente in memoria.
     */
    public void salva();

    /**
     * @brief Carica le entità dal repository associato nell'archivio in memoria.
     *
     * @details Ripristina lo stato dell'archivio in memoria leggendo i dati
     * precedentemente salvati sullo strato di persistenza.
     *
     * @post L'archivio in memoria contiene i dati caricati dal repository.
     */
    public void carica();
}