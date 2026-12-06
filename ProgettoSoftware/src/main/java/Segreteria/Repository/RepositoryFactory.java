/**
 * @file RepositoryFactory.java
 * @brief Classe che instanzia l'interfaccia Repository<T>.
 *
 * @details Centralizza la creazione delle implementazioni concrete tramite metodi statici 
 *      (creaRepositoryDocenti, creaRepositoryAule, creaRepositoryPrenotazioni), 
 *      nascondendo ai chiamanti le classi legate al file system.
 *
 * @date Dicembre 06, 2026
 * @version 1.0
 */

package Segreteria.Repository;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import java.util.Optional;
import java.util.function.Function;


public class RepositoryFactory {
    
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
    public Repository<Docente> creaRepositoryDocenti(String percorso){ 
        return null; 
    }
    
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
    public Repository<Aula> creaRepositoryAule(String percorso){
        return null;
    }
    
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
    public Repository<Prenotazione> creaRepositoryPrenotazioni(String percorso, Function<String, Optional<Docente>> risolviDocente, Function<String, Optional<Aula>> risolviAula){
        return null;
    }
    
}