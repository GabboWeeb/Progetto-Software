/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Repository;

import java.util.List;

/**
 *
 * @author gabri
 */
public class FilePrenotazioni {
    private String percorsoFile;
    //Function<String,Optional<Docente>> risolviDocente:;
    //Function<String,Optional<Aula>> risolviAula;
    
    public FilePrenotazioni(String percorsoFile, Function<String,Optional<Docente>> risolviDocente, Function<String,Optional<Aula>> risolviAula){
        this.percorsoFile = percorsoFile;
    }
    
    public caricaTutti() List<Prenotazione>{
        
    }
    
    public void salvaTutti(List<Prenotazione> prenotazioni){
        
    }
    
    private String serializza(Prenotazione p){
        
    }
     
    private Prenotazione deserializza(String riga){
        
    }
}
