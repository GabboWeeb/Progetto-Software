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
