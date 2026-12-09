/**
 * @file RepositoryFactory.java
 * @brief Factory per la creazione delle implementazioni concrete di @c Repository.
 *
 * @details Centralizza l'istanziazione dei repository di dominio tramite metodi
 * statici (@c creaRepositoryDocenti, @c creaRepositoryAule,
 * @c creaRepositoryPrenotazioni), disaccoppiando i servizi dalle classi
 * concrete legate al file system.
 *
 * @date Dicembre 06, 2026
 * @version 1.0
 */

package Segreteria.Repository;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import java.util.function.Function;

/**
 * @class RepositoryFactory
 * @brief Fornisce metodi statici per costruire i repository delle entità di dominio.
 */
public class RepositoryFactory {

    /**
     * @brief Crea un repository per la persistenza dei docenti.
     *
     * @post Restituisce una nuova istanza non nulla di @c FileDocenti.
     *
     * @return Repository configurato per le entità @c Docente.
     */
    public static Repository<Docente> creaRepositoryDocenti() {
        return new FileDocenti();
    }

    /**
     * @brief Crea un repository per la persistenza delle aule.
     *
     * @post Restituisce una nuova istanza non nulla di @c FileAule.
     *
     * @return Repository configurato per le entità @c Aula.
     */
    public static Repository<Aula> creaRepositoryAule() {
        return new FileAule();
    }

    /**
     * @brief Crea un repository per la persistenza delle prenotazioni.
     *
     * @pre risolviDocente != null && risolviAula != null
     * @post Restituisce una nuova istanza non nulla di @c FilePrenotazioni.
     *
     * @param[in] risolviDocente Funzione per risolvere un @c Docente a partire dall'e-mail.
     * @param[in] risolviAula Funzione per risolvere un'@c Aula a partire dal codice.
     * @return Repository configurato per le entità @c Prenotazione.
     */
    public static Repository<Prenotazione> creaRepositoryPrenotazioni(Function<String, Docente> risolviDocente, Function<String, Aula> risolviAula) {
        return new FilePrenotazioni(risolviDocente, risolviAula);
    }
}