/**
 * @file Aula.java
 * @brief Definizione della classe di modello Aula.
 *
 * @details Rappresenta un'aula universitaria gestita dalla segreteria,
 * identificata univocamente da un codice immutabile e caratterizzata da
 * nome, edificio, piano e capienza.
 *
 * @invariant codice != null && !codice.trim().isEmpty()
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant edificio != null && !edificio.trim().isEmpty()
 * @invariant piano != null && !piano.trim().isEmpty()
 * @invariant capienza > 0
 *
 * @date Dicembre 07, 2026
 * @version 1.1
 */
package Segreteria.Model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class Aula implements Comparable<Aula>, Serializable {

    private static final long serialVersionUID = 1L;
    /* Sigillo di Compatibilità: Assicura alla JVM che la struttura dell'Aula 
       sia ancora compatibile con i dati salvati nel file, 
       se cambia passi a una versione nuova esempio 2L */
    private String codice;
    private String nome;
    private String edificio;
    private String piano;
    private int capienza;

    /**
     * @brief Costruttore della classe Aula con generazione automatica del codice.
     *
     * @details Inizializza una nuova istanza di Aula validando i parametri
     * forniti e assegnando automaticamente un codice identificativo univoco.
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @pre piano != null && !piano.trim().isEmpty()
     * @pre capienza > 0
     * @post Tutti gli attributi sono inizializzati e il codice univoco è generato.
     *
     * @param[in] nome:     Denominazione dell'aula.
     * @param[in] edificio: Edificio in cui è situata l'aula.
     * @param[in] piano:    Piano dell'edificio in cui si trova l'aula.
     * @param[in] capienza: Numero massimo di posti disponibili nell'aula.
     * @throws IllegalArgumentException se uno dei parametri viola le precondizioni.
     */
    public Aula(String nome, String edificio, String piano, int capienza) {
        this(generaCodice(), nome, edificio, piano, capienza);
    }

    /**
     * @brief Costruttore della classe Aula con codice esplicito.
     *
     * @details Consente di istanziare un'aula specificandone direttamente il codice
     * identificativo (utile in fase di caricamento da file o assegnazione da Service).
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @pre piano != null && !piano.trim().isEmpty()
     * @pre capienza > 0
     * @post Tutti gli attributi sono validati e inizializzati.
     *
     * @param[in] codice:   Codice identificativo univoco dell'aula.
     * @param[in] nome:     Denominazione dell'aula.
     * @param[in] edificio: Edificio in cui è situata l'aula.
     * @param[in] piano:    Piano dell'edificio in cui si trova l'aula.
     * @param[in] capienza: Numero massimo di posti disponibili nell'aula.
     * @throws IllegalArgumentException se uno dei parametri viola le precondizioni.
     */
    public Aula(String codice, String nome, String edificio, String piano, int capienza) {
        this.codice = validaTesto(codice, "codice").toUpperCase();
        this.nome = validaTesto(nome, "nome");
        this.edificio = validaTesto(edificio, "edificio");
        this.piano = validaTesto(piano, "piano");
        this.capienza = validaCapienza(capienza);
    }

    /**
     * @brief Genera un codice identificativo univoco indipendente dagli attributi mutabili.
     *
     * @return Codice univoco nel formato "AUL-XXXXXXXX".
     */
    private static String generaCodice() {
        return "AUL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        /* In questo modo un'aula ha la possibilità di pescare lo stesso codice di un'altra inferiore allo 0,01% fino a 1000 aule registrate */
    }

    /**
     * @brief Valida una stringa verificando che non sia nulla o composta da soli spazi.
     *
     * @param[in] valore: Valore da validare.
     * @param[in] campo:  Nome del campo per comporre il messaggio di errore.
     * @return La stringa ripulita dagli spazi superflui iniziali e finali.
     * @throws IllegalArgumentException se valore è nullo o vuoto/blank.
     */
    private static String validaTesto(String valore, String campo) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new IllegalArgumentException("Il campo '" + campo + "' non può essere nullo o vuoto.");
        }
        return valore.trim();
    }

    /**
     * @brief Valida la capienza dell'aula.
     *
     * @param[in] capienza: Numero di posti da validare.
     * @return La capienza validata.
     * @throws IllegalArgumentException se capienza <= 0.
     */
    private static int validaCapienza(int capienza) {
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza deve essere maggiore di zero.");
        }
        return capienza;
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Il codice univoco dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return Il nome dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     * @return Il piano dell'aula.
     */
    public String getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Il numero di posti disponibili.
     */
    public int getCapienza() {
        return capienza;
    }
    
    /**
     * @brief Imposta un nuovo codice per l'aula.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @param[in] codice Nuovo codice dell'aula.
     * @throws IllegalArgumentException se codice è nullo o vuoto.
     */
    public void setCodice(String codice) {
        this.codice = validaTesto(codice, "codice");
    }
    
    /**
     * @brief Imposta un nuovo nome per l'aula.
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @param[in] nome: Nuovo nome dell'aula.
     * @throws IllegalArgumentException se nome è nullo o vuoto.
     */
    public void setNome(String nome) {
        this.nome = validaTesto(nome, "nome");
    }

    /**
     * @brief Imposta un nuovo edificio per l'aula.
     *
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @param[in] edificio: Nuovo edificio dell'aula.
     * @throws IllegalArgumentException se edificio è nullo o vuoto.
     */
    public void setEdificio(String edificio) {
        this.edificio = validaTesto(edificio, "edificio");
    }

    /**
     * @brief Imposta un nuovo piano per l'aula.
     *
     * @pre piano != null && !piano.trim().isEmpty()
     * @param[in] piano: Nuovo piano dell'aula.
     * @throws IllegalArgumentException se piano è nullo o vuoto.
     */
    public void setPiano(String piano) {
        this.piano = validaTesto(piano, "piano");
    }

    /**
     * @brief Imposta una nuova capienza per l'aula.
     *
     * @pre capienza > 0
     * @param[in] capienza: Nuova capienza massima dell'aula.
     * @throws IllegalArgumentException se capienza <= 0.
     */
    public void setCapienza(int capienza) {
        this.capienza = validaCapienza(capienza);
    }

    /**
     * @brief Verifica l'uguaglianza tra questa aula e un altro oggetto.
     *
     * @details Due istanze di Aula sono considerate uguali se e solo se
     * possiedono lo stesso codice identificativo normalizzato.
     *
     * @param[in] obj: Oggetto da confrontare con l'aula corrente.
     * @return true se obj è un'istanza di Aula con lo stesso codice, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Aula)) {
            return false;
        }
        Aula other = (Aula) obj;
        return Objects.equals(this.codice, other.codice);
    }

    /**
     * @brief Calcola il codice hash dell'aula coerentemente con equals().
     *
     * @return Il valore hash basato sul codice identificativo.
     */
    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }

    /**
     * @brief Confronta questa aula con un'altra per definirne l'ordinamento naturale.
     *
     * @details L'ordinamento avviene in modo lessicografico sul codice identificativo,
     * risultando coerente con equals().
     *
     * @pre other != null
     * @param[in] other: L'altra aula con cui effettuare il confronto.
     * @return Valore negativo, zero o positivo se questa aula precede,
     *         è uguale o segue other.
     * @throws NullPointerException se other è nullo.
     */
    @Override
    public int compareTo(Aula other) {
        if (other == null) {
            throw new NullPointerException("L'aula da confrontare non può essere nulla.");
        }
        return this.codice.compareTo(other.codice);
    }

    /**
     * @brief Restituisce una rappresentazione testuale dell'aula.
     *
     * @return Stringa contenente i dati principali dell'aula.
     */
    @Override
    public String toString() {
        return String.format("Aula{codice='%s', nome='%s', edificio='%s', piano='%s', capienza=%d}",
                codice, nome, edificio, piano, capienza);
    }
}