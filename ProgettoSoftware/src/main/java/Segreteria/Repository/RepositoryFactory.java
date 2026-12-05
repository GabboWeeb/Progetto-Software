/**
* @file RepositoryFactory.java
* @brief 
*
* @details 
*
* @date Dicembre 05, 2026
* @version 1.0
*/
package Segreteria.Repository;

public class RepositoryFactory {
    
    /**
    * @brief 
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
    public Repository<Docente> creaRepositoryDocenti(String percorso){
        
    }
    
    /**
    * @brief 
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
    public Repository<Aula> creaRepositoryAule(String percorso){
        
    }
    
    /**
    * @brief 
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
    public Repository<Prenotazione> creaRepositoryPrenotazioni(String percorso, Function<String,Optional<Docente>> risolviDocente, Function<String,Optional<Aula>> risolviAula){
        
    }
}


/**
 * @file Repository.java
 * @brief Interfaccia generica per la persistenza delle entità del sistema.
 *
 * @details Definisce il contratto comune per il caricamento e il salvataggio
 * di collezioni di oggetti su un supporto persistente, disaccoppiando il
 * livello di servizio (Gestore) dai dettagli implementativi dello storage
 * (Dependency Inversion Principle).
 *
 * @tparam T Tipo dell'entità gestita dal repository (es. Docente, Aula, Prenotazione).
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Repository;

import java.util.List;

public interface Repository<T> {

    /**
     * @brief Carica tutti gli elementi dal supporto di persistenza.
     *
     * @details Recupera tutte le istanze salvate e le restituisce in una lista.
     * Se non sono presenti dati salvati, restituisce una lista vuota.
     *
     * @post Lo stato del supporto di persistenza rimane invariato.
     *
     * @throws RuntimeException (o IOException, se dichiarata) in caso di errore
     *         durante la lettura dei dati.
     * @return Lista degli elementi caricati (mai null).
     */
    List<T> caricaTutti();

    /**
     * @brief Salva l'intera lista di elementi sul supporto di persistenza.
     *
     * @details Persiste la collezione fornita sostituendo o aggiornando i dati
     * precedentemente memorizzati.
     *
     * @pre elementi != null
     * @post Tutti gli elementi contenuti nella lista sono memorizzati in modo
     *       persistente sul supporto configurato.
     *
     * @param[in] elementi Lista degli elementi da salvare.
     * @throws RuntimeException (o IOException, se dichiarata) in caso di errore
     *         durante la scrittura dei dati.
     */
    void salvaTutti(List<T> elementi);
}
