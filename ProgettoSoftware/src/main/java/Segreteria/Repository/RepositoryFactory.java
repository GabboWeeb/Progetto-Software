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
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.logging.Level;
import java.util.logging.Logger;


public class RepositoryFactory {
    
    /**
    * @brief Crea un repository per la gestione dei docenti.
    *
    * @details Istanzia un'implementazione concreta dell'interfaccia
    *          Repository dedicata alla persistenza dei docenti.
    * 
    * @pre Il percorso specificato deve essere valido.
    * @post Viene creato un repository associato ai docenti.
    * 
    * @param[in] percorso Percorso del file utilizzato per
    *           la persistenza dei docenti.
    * 
    * @return Il repository per la gestione dei docenti.
    */
    public Repository<Docente> creaRepositoryDocenti(String percorso){ 
        Repository<Docente> docenti = new FileDocenti(percorso);
        return docenti;
    }
    
    /**
    * @brief Crea un repository per la gestione delle aule.
    *
    * @details Istanzia un'implementazione concreta dell'interfaccia
     *         Repository dedicata alla persistenza delle aule.
    * 
    * @pre Il percorso specificato deve essere valido.
    * @post Viene creato un repository associato alle aule.
    * 
    * @param[in] percorso Percorso del file utilizzato per
    *           la persistenza delle aule.
    * 
    * @return Il repository per la gestione delle aule.
    */
    public Repository<Aula> creaRepositoryAule(String percorso){
        Repository<Aula> aule = new FileAule(percorso);
        return aule;
    }
    
    /**
    * @brief Crea un repository per la gestione delle prenotazioni.
    *
    * @details Istanzia un'implementazione concreta dell'interfaccia
    *           Repository dedicata alla persistenza delle preotazioni,
    *           utilizzando funzioni per individuare docenti e aule associati.
    * 
    * @pre Il percorso specificato deve essere valido.
    * @pre Le funzioni risolviDocente e risolviAula devono essere diverse da null.
    * @post Viene creato un repository associato alle prenotazioni.
    * 
    * @param[in] percorso Percorso del file utilizzato per
    *           la persistenza dei docenti.
    * @return Il repository per la gestione delle prenotazioni.
    */
    public Repository<Prenotazione> creaRepositoryPrenotazioni(String percorso){
        Repository<Prenotazione> prenotazioni = new FilePrenotazioni(percorso);
        return prenotazioni;
    }
    
}