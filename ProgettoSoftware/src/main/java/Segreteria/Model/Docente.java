/**
 * @file Docente.java
 * @brief Definizione della classe di modello Docente.
 *
 * @details Rappresenta un docente universitario gestito dalla segreteria,
 * identificato univocamente da un indirizzo e-mail immutabile e caratterizzato
 * da nome e cognome.
 *
 * @invariant email != null && !email.isEmpty()
 * @invariant nome != null && !nome.isEmpty()
 * @invariant cognome != null && !cognome.isEmpty()
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Model;

import java.io.Serializable;

public class Docente implements Comparable<Docente>, Serializable {

    private String nome;
    private String cognome;
    private String email;

    /**
     * @brief Costruttore della classe Docente.
     *
     * @details Inizializza una nuova istanza di Docente con i valori già
     * validati e standardizzati dal livello di servizio (GestioneDocente).
     *
     * @pre email != null && !email.isEmpty() (formato valido "caratteri@caratteri.caratteri")
     * @pre nome != null && !nome.isEmpty()
     * @pre cognome != null && !cognome.isEmpty()
     * @post Tutti gli attributi del docente sono inizializzati con i parametri forniti.
     *
     * @param[in] email   Indirizzo e-mail univoco e immutabile del docente.
     * @param[in] nome    Nome del docente.
     * @param[in] cognome Cognome del docente.
     */
    public Docente(String email, String nome, String cognome) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
    }

    /**
     * @brief Restituisce il nome del docente.
     *
     * 
     * @return Il nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     *
     * 
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Restituisce l'indirizzo e-mail del docente.
     *
     * 
     * @return L'e-mail univoca del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Imposta un nuovo nome per il docente.
     *
     * @pre nome != null && !nome.isEmpty()
     * 
     *
     * @param[in] nome Nuovo nome del docente.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Imposta un nuovo cognome per il docente.
     *
     * @pre cognome != null && !cognome.isEmpty()
     *
     * @param[in] cognome Nuovo cognome del docente.
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }
    
    /**
     * @brief Imposta un nuovo nome per il docente.
     *
     * @pre nome != null && !nome.isEmpty()
     * 
     *
     * @param[in] nome Nuovo nome del docente.
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * @brief Verifica l'uguaglianza tra questo docente e un altro oggetto.
     *
     * @details Due istanze di Docente sono considerate uguali se e solo se
     * possiedono la stessa email (codice unvoco).
     *
     * 
     *
     * @param[in] obj Oggetto da confrontare con il docente corrente.
     * @return true se obj è un'istanza di Docente con lo stesso codice univoco, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if(this == obj) return true;
        if(!(obj instanceof Docente)) return false;
        Docente d = (Docente) obj;
        return this.email.equals(d.email);
    }

    /**
     * @brief Confronta questo docente con un'altro per definirne l'ordinamento naturale.
     *
     * @details L'ordinamento avviene confrontando lessicograficamente il codice
     * identificativo.
     *
     * @pre other != null
     *
     * @param[in] other L'altro Docente con cui effettuare il confronto.
     * @return Un valore negativo, zero o positivo se questo docente precede,
     *         è uguale o segue other nell'ordinamento naturale.
     */
    @Override
    public int compareTo(Docente other) {
        return this.email.compareTo(other.email);
    }
}