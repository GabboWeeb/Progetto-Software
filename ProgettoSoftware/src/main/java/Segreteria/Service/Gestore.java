/**
 * @file Gestore.java
 * @brief Interfaccia generica per i servizi di gestione delle entità di dominio.
 *
 * @details Definisce il contratto base per la gestione in memoria e la
 * sincronizzazione con il repository per le entità di tipo @c T identificate
 * da una chiave di tipo @c K, secondo il paradigma Design by Contract.
 *
 * @tparam K Tipo della chiave identificativa dell'entità (es. @c String).
 * @tparam T Tipo dell'entità gestita (es. @c Aula, @c Docente, @c Prenotazione).
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Service;

import java.util.List;

/**
 * @interface Gestore
 * @brief Contratto base per i servizi di archiviazione in memoria e persistenza.
 *
 * @tparam K Tipo della chiave identificativa.
 * @tparam T Tipo dell'entità di dominio gestita.
 */
public interface Gestore<K, T> {

    /**
     * @brief Inserisce una nuova entità nell'archivio se non già presente.
     *
     * @pre elemento != null
     * @post Se l'operazione ha successo: @c elemento è presente nell'archivio,
     *       lo stato persistente è aggiornato e il metodo restituisce @c true.
     * @post Se l'entità era già presente o non inseribile: l'archivio rimane
     *       invariato e il metodo restituisce @c false.
     *
     * @param[in] elemento Entità da inserire nell'archivio.
     * @return @c true se l'entità è stata aggiunta, @c false se già presente o non inseribile.
     */
    boolean aggiungi(T elemento);

    /**
     * @brief Rimuove dall'archivio l'entità associata alla chiave indicata.
     *
     * @pre id != null
     * @post Se l'entità era presente: viene rimossa dall'archivio, lo stato
     *       persistente è aggiornato e il metodo restituisce @c true.
     * @post Se l'entità non era presente: l'archivio rimane invariato e il
     *       metodo restituisce @c false.
     *
     * @param[in] id Chiave identificativa dell'entità da rimuovere.
     * @return @c true se l'entità è stata trovata e rimossa, @c false altrimenti.
     */
    boolean rimuovi(K id);

    /**
     * @brief Restituisce tutte le entità attualmente presenti nell'archivio.
     *
     * @post Lo stato dell'archivio in memoria e del repository rimane invariato.
     *
     * @return Lista contenente le entità gestite (mai @c null; vuota se non vi sono elementi).
     */
    List<T> getTutti();

    /**
     * @brief Persiste sul repository lo stato corrente dell'archivio in memoria.
     *
     * @post I dati salvati sul repository risultano allineati con l'archivio in memoria.
     */
    void salva();

    /**
     * @brief Carica nell'archivio in memoria le entità salvate sul repository.
     *
     * @post L'archivio in memoria riflette i dati letti dal repository.
     */
    void carica();
}