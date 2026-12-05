/**
* @file FilePrenotazioni.java
* @brief 
*
* @details 
*
* @date Dicembre 05, 2026
* @version 1.0
*/
package Segreteria.Repository;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class FilePrenotazioni {
    private String percorsoFile;
    private Function<String,Optional<Docente>> risolviDocente;
    private Function<String,Optional<Aula>> risolviAula;
    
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
    public FilePrenotazioni(String percorsoFile, Function<String,Optional<Docente>> risolviDocente, Function<String,Optional<Aula>> risolviAula){
        this.percorsoFile = percorsoFile;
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
    public caricaTutti() List<Prenotazione>{
        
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
    public void salvaTutti(List<Prenotazione> prenotazioni){
        
    }
    
    private String serializza(Prenotazione p){
        
    }
     
    private Prenotazione deserializza(String riga){
        
    }
}
