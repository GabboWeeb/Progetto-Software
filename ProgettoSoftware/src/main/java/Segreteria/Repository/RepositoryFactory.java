/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Repository;

/**
 *
 * @author gabri
 */
public class RepositoryFactory {
    
    public Repository<Docente> creaRepositoryDocenti(String percorso){
        
    }
    
    public Repository<Aula> creaRepositoryAule(String percorso){
        
    }
    
    public Repository<Prenotazione> creaRepositoryPrenotazioni(String percorso, Function<String,Optional<Docente>> risolviDocente, Function<String,Optional<Aula>> risolviAula){
        
    }
}
