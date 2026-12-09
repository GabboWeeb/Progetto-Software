/**
 * @file Docente.java
 * @brief Definizione della classe di modello Docente.
 *
 * @details Rappresenta un docente universitario gestito dalla segreteria,
 * identificato univocamente da un indirizzo e-mail immutabile e caratterizzato
 * da nome e cognome.
 *
 * @invariant email != null && !email.trim().isEmpty()
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant cognome != null && !cognome.trim().isEmpty()
 *
 * @date Dicembre 07, 2026
 * @version 1.1
 */
package Segreteria.Model;

import java.io.Serializable;
import java.util.Objects;

public class Docente implements Comparable<Docente>, Serializable {

    private static final long serialVersionUID = 1L;
    /* Sigillo di Compatibilità: assicura alla JVM che la struttura di Docente
       sia ancora compatibile con i dati salvati su file. */

    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Costruttore della classe Docente.
     *
     * @details Inizializza una nuova istanza di Docente validando i parametri
     * forniti e normalizzando l'indirizzo e-mail in minuscolo.
     *
     * @pre email != null && !email.trim().isEmpty() (formato valido "caratteri@caratteri.caratteri")
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @post Tutti gli attributi del docente sono validati e inizializzati.
     *
     * @param[in] email:   Indirizzo e-mail univoco e immutabile del docente.
     * @param[in] nome:    Nome del docente.
     * @param[in] cognome: Cognome del docente.
     * @throws IllegalArgumentException se uno dei parametri viola le precondizioni.
     */
    public Docente(String email, String nome, String cognome) {
        this.email = validaEmail(email);
        this.nome = validaTesto(nome, "nome");
        this.cognome = validaTesto(cognome, "cognome");
    }

    /**
     * @brief Valida una stringa verificando che non sia nulla o composta da soli spazi.
     *
     * @param[in] valore: Valore da validare.
     * @param[in] campo:  Nome del campo per comporre il messaggio di errore.
     * @return La stringa ripulita dagli spazi superflui iniziali e finali.
     * @throws IllegalArgumentException se valore è nullo o vuoto.
     */
    private static String validaTesto(String valore, String campo) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new IllegalArgumentException("Il campo '" + campo + "' non può essere nullo o vuoto.");
        }
        return valore.trim();
    }

    /**
     * @brief Valida e normalizza l'indirizzo e-mail del docente.
     *
     * @param[in] email: Indirizzo e-mail da validare.
     * @return L'indirizzo e-mail ripulito dagli spazi e convertito in minuscolo.
     * @throws IllegalArgumentException se l'e-mail è nulla, vuota o non rispetta il formato atteso.
     */
    private static String validaEmail(String email) {
        String pulita = validaTesto(email, "email").toLowerCase();
        if (!pulita.matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("L'indirizzo email '" + email + "' non ha un formato valido.");
        }
        return pulita;
    }

    Docente(String mario_Rossi, String mariorossiuniversitait) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    /**
     * @brief Restituisce l'indirizzo e-mail del docente.
     * @return L'e-mail univoca del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Imposta un nuovo nome per il docente.
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @param[in] nome: Nuovo nome del docente.
     * @throws IllegalArgumentException se nome è nullo o vuoto.
     */
    public void setNome(String nome) {
        this.nome = validaTesto(nome, "nome");
    }

    /**
     * @brief Imposta un nuovo cognome per il docente.
     *
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @param[in] cognome: Nuovo cognome del docente.
     * @throws IllegalArgumentException se cognome è nullo o vuoto.
     */
    public void setCognome(String cognome) {
        this.cognome = validaTesto(cognome, "cognome");
    }

    /**
     * @brief Verifica l'uguaglianza tra questo docente e un altro oggetto.
     *
     * @details Due istanze di Docente sono considerate uguali se e solo se
     * possiedono la stessa e-mail normalizzata.
     *
     * @param[in] obj: Oggetto da confrontare con il docente corrente.
     * @return true se obj è un'istanza di Docente con la stessa e-mail, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if(obj == null) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Docente)) {
            return false;
        }
        Docente other = (Docente) obj;
        return Objects.equals(this.email, other.email);
    }

    /**
     * @brief Calcola il codice hash del docente coerentemente con equals().
     *
     * @return Il valore hash basato sull'indirizzo e-mail.
     */
    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    /**
     * @brief Confronta questo docente con un altro per definirne l'ordinamento naturale.
     *
     * @details L'ordinamento avviene in modo lessicografico sull'indirizzo e-mail,
     * risultando coerente con equals().
     *
     * @pre other != null
     * @param[in] other: L'altro docente con cui effettuare il confronto.
     * @return Valore negativo, zero o positivo se questo docente precede,
     *         è uguale o segue other nell'ordinamento naturale.
     * @throws NullPointerException se other è nullo.
     */
    @Override
    public int compareTo(Docente other) {
        if (other == null) {
            throw new NullPointerException("Il docente da confrontare non può essere nullo.");
        }
        return this.email.compareTo(other.email);
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     *
     * @return Stringa contenente i dati principali del docente.
     */
    @Override
    public String toString() {
        return String.format("Docente{email='%s', nome='%s', cognome='%s'}",
                email, nome, cognome);
    }
}