/**
 * @file Docente.java
 * @brief Modello di dominio che rappresenta un docente universitario.
 *
 * @details Definisce l'entità @c Docente gestita dal sistema di segreteria,
 * identificata in modo univoco e immutabile dall'indirizzo e-mail normalizzato
 * in minuscolo (@c email) e caratterizzata dai campi mutabili @c nome e
 * @c cognome. Implementa @c Comparable per l'ordinamento naturale per cognome e nome
 * e @c Serializable per il salvataggio su repository.
 *
 * @invariant email != null && !email.trim().isEmpty() && email.matches(EMAIL_REGEX)
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant cognome != null && !cognome.trim().isEmpty()
 *
 * @author Segreteria
 * @date Dicembre 07, 2026
 * @version 1.1
 */
package Segreteria.Model;

import java.io.Serializable;
import java.util.Objects;

/**
 * @class Docente
 * @brief Rappresenta un docente con e-mail univoca, nome e cognome validati.
 *
 * @details Assicura che ogni istanza rispetti i vincoli anagrafici e di formato
 * e-mail fin dalla costruzione e durante l'aggiornamento di @c nome e @c cognome.
 * L'uguaglianza (@c equals), l'hash (@c hashCode)
 * sono definiti sull'attributo immutabile @c email.
 * Mentre l'ordinamento (@c compareTo) è definito per cognome, nome ed e-mail.
 */
public class Docente implements Comparable<Docente>, Serializable {

    /**
     * @brief Identificatore di versione per la serializzazione Java.
     *
     * @details Va aggiornato se la struttura serializzabile della classe subisce
     * modifiche non compatibili con i file già salvati.
     */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Espressione regolare per verificare il formato base dell'indirizzo e-mail.
     *
     * @details Richiede una parte locale senza spazi o `@`, il separatore `@` e un
     * dominio contenente almeno un punto `.` senza spazi o `@`.
     */
    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    /**
     * @brief Indirizzo e-mail univoco e immutabile del docente, normalizzato in minuscolo.
     */
    private final String email;

    /**
     * @brief Nome proprio del docente.
     */
    private String nome;

    /**
     * @brief Cognome del docente.
     */
    private String cognome;

    /**
     * @brief Costruisce una nuova istanza di @c Docente validando e normalizzando i dati.
     *
     * @details Ripulisce e normalizza @c email in minuscolo verificandone il formato
     * tramite @c EMAIL_REGEX, e valida @c nome e @c cognome rimuovendo gli spazi
     * superflui iniziali e finali.
     *
     * @pre email != null && !email.trim().isEmpty()
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @post @c this.email è normalizzata in minuscolo e @c nome, @c cognome sono non vuoti.
     *
     * @param[in] email Indirizzo e-mail univoco del docente.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @throws IllegalArgumentException Se @c email è nulla/vuota o non rispetta @c EMAIL_REGEX,
     *                                  oppure se @c nome o @c cognome sono nulli o vuoti/blank.
     */
    public Docente(String email, String nome, String cognome) {
        this.email = validaEmail(email);
        this.nome = validaTesto(nome, "nome");
        this.cognome = validaTesto(cognome, "cognome");
    }

    /**
     * @brief Valida una stringa obbligatoria rimuovendo gli spazi bianchi perimetrali.
     *
     * @param[in] valore Stringa da controllare.
     * @param[in] campo Nome del campo coinvolto, incluso nel messaggio di errore.
     * @return Stringa ripulita con @c trim().
     * @throws IllegalArgumentException Se @c valore è @c null oppure vuoto dopo @c trim().
     */
    private static String validaTesto(String valore, String campo) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new IllegalArgumentException("Il campo '" + campo + "' non può essere nullo o vuoto.");
        }
        return valore.trim();
    }

    /**
     * @brief Valida e normalizza l'indirizzo e-mail del docente in minuscolo.
     *
     * @details Invoca @c validaTesto(email, "email"), converte il risultato in minuscolo
     * e verifica la corrispondenza con @c EMAIL_REGEX.
     *
     * @param[in] email Indirizzo e-mail da validare.
     * @return Indirizzo e-mail ripulito e in minuscolo.
     * @throws IllegalArgumentException Se @c email è nulla/vuota oppure non ha un formato valido.
     */
    private static String validaEmail(String email) {
        String pulita = validaTesto(email, "email").toLowerCase();
        if (!pulita.matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("L'indirizzo email '" + email + "' non ha un formato valido.");
        }
        return pulita;
    }

    /**
     * @brief Restituisce l'indirizzo e-mail univoco del docente.
     *
     * @return E-mail normalizzata in minuscolo del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del docente.
     *
     * @return Nome corrente del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     *
     * @return Cognome corrente del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Aggiorna il nome del docente previa validazione.
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @post @c this.nome è impostato a @c nome.trim().
     *
     * @param[in] nome Nuovo nome del docente.
     * @throws IllegalArgumentException Se @c nome è @c null o vuoto/blank.
     */
    public void setNome(String nome) {
        this.nome = validaTesto(nome, "nome");
    }

    /**
     * @brief Aggiorna il cognome del docente previa validazione.
     *
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @post @c this.cognome è impostato a @c cognome.trim().
     *
     * @param[in] cognome Nuovo cognome del docente.
     * @throws IllegalArgumentException Se @c cognome è @c null o vuoto/blank.
     */
    public void setCognome(String cognome) {
        this.cognome = validaTesto(cognome, "cognome");
    }

    /**
     * @brief Verifica l'uguaglianza logica tra questo docente e un altro oggetto.
     *
     * @details Due istanze di @c Docente sono uguali se e solo se @c obj è non nullo,
     * è un'istanza di @c Docente e condivide la stessa @c email normalizzata.
     *
     * @param[in] obj Oggetto da confrontare con l'istanza corrente.
     * @return @c true se @c obj è un @c Docente con la stessa @c email, @c false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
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
     * @brief Calcola il codice hash a partire dall'attributo immutabile @c email.
     *
     * @details Coerente con @c equals(Object) per l'utilizzo in strutture dati basate su hash.
     *
     * @return Valore hash associato a @c email.
     */
    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    /**
     * @brief Confronta questo docente con un altro secondo l'ordinamento per cognome e nome.
     *
     * @details Confronta in ordine lessicografico case-insensitive prima @c cognome,
     * poi @c nome e infine, a parità di entrambi, l'attributo univoco @c email.
     *
     * @pre other != null
     *
     * @param[in] other Istanza di @c Docente da confrontare.
     * @return Valore negativo, zero o positivo se questo docente precede, coincide o segue
     *         @c other nell'ordinamento per cognome, nome ed e-mail.
     * @throws NullPointerException Se @c other è @c null.
     */
    @Override
    public int compareTo(Docente other) {
        if (other == null) {
            throw new NullPointerException("Il docente da confrontare non può essere nullo.");
        }
        int cmp = this.cognome.compareToIgnoreCase(other.cognome);
        if (cmp != 0) {
            return cmp;
        }
        cmp = this.nome.compareToIgnoreCase(other.nome);
        if (cmp != 0) {
            return cmp;
        }
        return this.email.compareTo(other.email);
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     *
     * @return Stringa formattata contenente @c email, @c nome e @c cognome.
     */
    @Override
    public String toString() {
        return String.format("Docente{email='%s', nome='%s', cognome='%s'}",
                email, nome, cognome);
    }
}