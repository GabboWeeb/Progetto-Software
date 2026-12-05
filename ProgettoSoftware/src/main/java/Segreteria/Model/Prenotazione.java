/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author gabri
 */
public class Prenotazione {
    
    private final int id;
    private String tipoAttivita;
    private String denominazione;
    private final Docente docente;
    private final Aula aula;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final boolean ricorrente;
    
    public Prenotazione(int id, String tipoAttivita, String denominazione, Docente docente, Aula aula, LocalDate data, LocalTime oraInizio, LocalTime oraFine, boolean ricorrente){
        this.id = id;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.docente = docente;
        this.aula = aula;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.ricorrente = ricorrente;
    }
    
    public int getId(){
        return id;
    }
    
    public String getTipoAttivita(){
        return tipoAttivita;
    }
    
    public String getDenominazione(){
        return denominazione;
    }
    
    public Docente getDocente(){
        return docente;
    }
    
    public Aula getAula(){
        return aula;
    }
    
    public LocalDate getData(){
        return data;
    }
    
    public LocalTime getOraInizio(){
        return oraInizio;
    }
    
    public LocalTime getOraFine(){
        return oraFine;
    }
    
    public boolean isRicorrente(){
        return ricorrente;
    }
    
    public boolean isScaduta(LocalTime adesso){
        return true;
    }
    
    public boolean isInCorso(LocalTime adesso){
        return true;
    }
    
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente){
        return true;
    }
    
    
    @Override
    public boolean equals(Object obj){
        return true;
    }
    
    public int compareTo(Prenotazione other){
        return 1;
    }
    
}
