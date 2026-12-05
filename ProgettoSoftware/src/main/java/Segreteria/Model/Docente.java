/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Model;

/**
 *
 * @author gabri
 */
public class Docente {
    
    private String nome;
    private String cognome;
    private final String email;

    public Docente(String email, String nome, String cognome){
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
    }
    
    public String getNome(){
        return nome;
    }
    
    public String getCognome(){
        return cognome;
    }
    
    public String getEmail(){
        return email;
    }
    
    
    public void setNome(String nome){
        this.nome = nome;
    }
    
    public void setCognome(String cognome){
        this.cognome = cognome;
    }
    
    
    @Override
    public boolean equals(Object obj){
        return true;
    }
    
    public int compareTo(Docente other){
        return 1;
    }
    
}
