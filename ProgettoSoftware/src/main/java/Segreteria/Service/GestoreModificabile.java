/**
 * @file GestoreModificabile.java
 * @brief Interfaccia generica per i servizi di gestione che supportano la modifica delle entità.
 *
 * @details Estende @c Gestore<K, T> introducendo l'operazione di aggiornamento
 * di un'entità già esistente nell'archivio, preservando la cardinalità
 * complessiva e sincronizzando la persistenza secondo il paradigma Design by Contract.
 *
 * @tparam K Tipo della chiave identificativa dell'entità (es. @c String).
 * @tparam T Tipo dell'entità gestita (es. @c Aula, @c Docente).
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Service;

/**
 * @interface GestoreModificabile
 * @brief Estende @c Gestore aggiungendo il supporto all'aggiornamento di entità esistenti.
 *
 * @tparam K Tipo della chiave identificativa.
 * @tparam T Tipo dell'entità di dominio modificabile.
 */
public interface GestoreModificabile<K, T> extends Gestore<K, T> {

    /**
     * @brief Aggiorna i dati di un'entità già presente nell'archivio.
     *
     * @pre elemento != null
     * @post Se l'entità identificata da @c elemento è presente nell'archivio: i suoi
     *       attributi mutabili risultano aggiornati, la dimensione dell'archivio rimane
     *       invariata, lo stato persistente è allineato e il metodo restituisce @c true.
     * @post Se l'entità non è presente nell'archivio: l'archivio e la persistenza
     *       rimangono invariati e il metodo restituisce @c false.
     *
     * @param[in] elemento Entità contenente l'identificativo esistente e i nuovi valori.
     * @return @c true se l'entità è stata trovata e aggiornata, @c false se assente.
     */
    boolean modifica(T elemento);
}