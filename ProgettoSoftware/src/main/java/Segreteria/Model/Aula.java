/**
 * @file Aula.java
 * @brief Definizione della classe di modello Aula.
 *
 * @details Rappresenta un'aula universitaria gestita dalla segreteria,
 * identificata univocamente da un codice immutabile e caratterizzata da
 * nome, edificio, piano e capienza.
 *
 * @invariant codice != null && !codice.isEmpty()
 * @invariant nome != null && !nome.isEmpty()
 * @invariant edificio != null && !edificio.isEmpty()
 * @invariant piano != null && !piano.isEmpty()
 * @invariant capienza > 0
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Model;

import java.io.Serializable;

public class Aula implements Comparable<Aula>, Serializable {

    private String codice;
    private String nome;
    private String edificio;
    private String piano;
    private int capienza;

    /**
     * @brief Costruttore della classe Aula.
     *
     * @details Inizializza una nuova istanza di Aula con i valori già
     * validati e standardizzati dal livello di servizio (GestioneAula).
     *
     * @pre codice != null && !codice.isEmpty()
     * @pre nome != null && !nome.isEmpty()
     * @pre edificio != null && !edificio.isEmpty()
     * @pre piano != null && !piano.isEmpty()
     * @pre capienza > 0
     * @post Tutti gli attributi dell'aula sono inizializzati con i parametri forniti.
     *
     * @param[in] codice   Codice identificativo univoco e immutabile dell'aula.
     * @param[in] nome     Denominazione dell'aula.
     * @param[in] edificio Edificio in cui è situata l'aula.
     * @param[in] piano    Piano dell'edificio in cui si trova l'aula.
     * @param[in] capienza Numero massimo di posti disponibili nell'aula.
     */
    public Aula(String codice, String nome, String edificio, String piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     *
     * @return Il codice univoco dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     *
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     *
     * @return Il nome o codice dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     *
     * @return Il piano dell'aula.
     */
    public String getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     *
     * @return Il numero di posti disponibili.
     */
    public int getCapienza() {
        return capienza;
    }
    
    /**
     * @brief Imposta un nuovo codice per l'aula.
     *
     * @pre nome != null && !nome.isEmpty()
     *
     * @param[in] codice Nuovo codice dell'aula.
     */
    public void setCodice(String codice) {
        this.codice = codice;
    }
    
    /**
     * @brief Imposta un nuovo nome per l'aula.
     *
     * @pre nome != null && !nome.isEmpty()
     *
     * @param[in] nome Nuovo nome dell'aula.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Imposta un nuovo edificio per l'aula.
     *
     * @pre edificio != null && !edificio.isEmpty()
     *
     * @param[in] edificio Nuovo edificio dell'aula.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Imposta un nuovo piano per l'aula.
     *
     * @pre piano != null && !piano.isEmpty()
     *
     * @param[in] piano Nuovo piano dell'aula.
     */
    public void setPiano(String piano) {
        this.piano = piano;
    }

    /**
     * @brief Imposta una nuova capienza per l'aula.
     *
     * @pre capienza > 0
     *
     * @param[in] capienza Nuova capienza massima dell'aula.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Verifica l'uguaglianza tra questa aula e un altro oggetto.
     *
     * @details Due istanze di Aula sono considerate uguali se e solo se
     * possiedono lo stesso codice identificativo (case-insensitive o esatto
     * in base alla standardizzazione).
     *
     *
     * @param[in] obj Oggetto da confrontare con l'aula corrente.
     * @return true se obj è un'istanza di Aula con lo stesso codice, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if(this == obj) return true;
        if(!(obj instanceof Aula)) return false;
        Aula a = (Aula) obj;
        return this.codice.equals(a.codice);
    }

    /**
     * @brief Confronta questa aula con un'altra per definirne l'ordinamento naturale.
     *
     * @details L'ordinamento avviene confrontando in maniera lessicografica il codice
     * identificativo (o il nome, in base alla specifica di visualizzazione).
     *
     * @pre other != null
     *
     * @param[in] other L'altra aula con cui effettuare il confronto.
     * @return Un valore negativo, zero o positivo se questa aula precede,
     *         è uguale o segue other nell'ordinamento naturale.
     */
    @Override
    public int compareTo(Aula other) {
        return this.codice.compareTo(other.codice);
    }
}
