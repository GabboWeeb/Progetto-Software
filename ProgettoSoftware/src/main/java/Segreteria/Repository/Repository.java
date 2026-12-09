/**
 * @file Repository.java
 * @brief Interfaccia generica per la persistenza delle entità di dominio.
 *
 * @details Definisce il contratto comune per il caricamento e il salvataggio di
 * liste di entità su un supporto persistente, applicando il Dependency Inversion
 * Principle tra il livello di servizio e l'implementazione concreta di storage.
 *
 * @tparam T Tipo dell'entità gestita (es. @c Aula, @c Docente, @c Prenotazione).
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Repository;

import java.util.List;

/**
 * @interface Repository
 * @brief Contratto generico di persistenza per collezioni di entità di tipo @c T.
 *
 * @tparam T Tipo di entità salvata e caricata dal repository.
 */
public interface Repository<T> {

    /**
     * @brief Carica tutte le entità presenti sul supporto di persistenza.
     *
     * @post Lo stato del supporto di persistenza rimane invariato.
     *
     * @return Lista delle entità caricate, oppure una lista vuota se non vi sono dati.
     */
    List<T> caricaTutti();

    /**
     * @brief Salva l'intera collezione di entità sul supporto di persistenza.
     *
     * @pre elementi != null
     * @post I dati persistenti risultano allineati alla lista fornita.
     *
     * @param[in] elementi Lista delle entità da persistere.
     */
    void salvaTutti(List<T> elementi);
}