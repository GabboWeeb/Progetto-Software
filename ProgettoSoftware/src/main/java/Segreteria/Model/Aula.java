/**
 * @file Aula.java
 * @brief Modello di dominio che rappresenta un'aula universitaria.
 *
 * @details Definisce l'entità @c Aula gestita dal sistema di segreteria,
 * identificata in modo univoco e immutabile dal campo @c codice (formato
 * @c AUL-XXXXXXXX) e caratterizzata dagli attributi mutabili @c nome,
 * @c edificio, @c piano e @c capienza. Implementa @c Comparable per
 * l'ordinamento naturale sul codice e @c Serializable per la persistenza.
 *
 * @invariant codice != null && !codice.trim().isEmpty()
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant edificio != null && !edificio.trim().isEmpty()
 * @invariant piano != null && !piano.trim().isEmpty()
 * @invariant capienza > 0
 *
 * @author Segreteria
 * @date Dicembre 07, 2026
 * @version 1.1
 */
package Segreteria.Model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * @class Aula
 * @brief Rappresenta un'aula fisica con codice univoco e capienza positiva.
 *
 * @details Garantisce che ogni istanza rispetti i vincoli di dominio fin dalla
 * costruzione e durante le successive modifiche tramite setter. L'uguaglianza
 * (@c equals), l'hash (@c hashCode) e l'ordinamento (@c compareTo) sono basati
 * esclusivamente su @c codice normalizzato in maiuscolo.
 */
public class Aula implements Comparable<Aula>, Serializable {

    /**
     * @brief Identificatore di versione per la serializzazione Java.
     *
     * @details Va incrementato qualora vengano apportate modifiche incompatibili
     * alla struttura serializzabile della classe.
     */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Codice identificativo univoco e immutabile dell'aula (es. @c AUL-1A2B3C4D).
     */
    private final String codice;

    /**
     * @brief Denominazione dell'aula (es. @c P1, @c LAB-INFO).
     */
    private String nome;

    /**
     * @brief Edificio o plesso in cui è collocata l'aula.
     */
    private String edificio;

    /**
     * @brief Piano dell'edificio in cui si trova l'aula.
     */
    private String piano;

    /**
     * @brief Numero massimo di posti a sedere disponibili nell'aula (strettamente maggiore di zero).
     */
    private int capienza;

    /**
     * @brief Costruisce una nuova istanza di @c Aula generando automaticamente il codice univoco.
     *
     * @details Genera un codice tramite @c generaCodice() e delega l'inizializzazione e la
     * validazione di tutti i campi al costruttore @c Aula(String, String, String, String, int).
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @pre piano != null && !piano.trim().isEmpty()
     * @pre capienza > 0
     * @post Viene creata un'istanza valida di @c Aula con codice @c AUL-XXXXXXXX e campi ripuliti.
     *
     * @param[in] nome Denominazione dell'aula.
     * @param[in] edificio Edificio di appartenenza dell'aula.
     * @param[in] piano Piano in cui è ubicata l'aula.
     * @param[in] capienza Capienza massima dell'aula (deve essere maggiore di zero).
     * @throws IllegalArgumentException Se @c nome, @c edificio o @c piano sono @c null o vuoti,
     *                                  oppure se @c capienza è minore o uguale a zero.
     */
    public Aula(String nome, String edificio, String piano, int capienza) {
        this(generaCodice(), nome, edificio, piano, capienza);
    }

    /**
     * @brief Costruisce una nuova istanza di @c Aula con codice identificativo esplicito.
     *
     * @details Valida e ripulisce dagli spazi perimetrali tutti i campi testuali, converte
     * @c codice in maiuscolo e verifica che @c capienza sia strettamente positiva. Indicato
     * per il caricamento da repository o per assegnare un codice noto.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @pre piano != null && !piano.trim().isEmpty()
     * @pre capienza > 0
     * @post Tutti gli attributi sono inizializzati nel rispetto degli invarianti di classe.
     *
     * @param[in] codice Codice identificativo dell'aula (normalizzato in maiuscolo).
     * @param[in] nome Denominazione dell'aula.
     * @param[in] edificio Edificio di appartenenza dell'aula.
     * @param[in] piano Piano in cui è ubicata l'aula.
     * @param[in] capienza Capienza massima dell'aula (deve essere maggiore di zero).
     * @throws IllegalArgumentException Se uno dei campi testuali è @c null o vuoto/blank,
     *                                  oppure se @c capienza è minore o uguale a zero.
     */
    public Aula(String codice, String nome, String edificio, String piano, int capienza) {
        this.codice = validaTesto(codice, "codice").toUpperCase();
        this.nome = validaTesto(nome, "nome");
        this.edificio = validaTesto(edificio, "edificio");
        this.piano = validaTesto(piano, "piano");
        this.capienza = validaCapienza(capienza);
    }

    /**
     * @brief Genera un codice identificativo univoco nel formato @c AUL-XXXXXXXX.
     *
     * @details Utilizza i primi 8 caratteri esadecimali in maiuscolo di un @c UUID casuale.
     *
     * @return Nuova stringa di codice nel formato @c AUL-XXXXXXXX.
     */
    private static String generaCodice() {
        return "AUL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        //In questo modo ha la possibilità di pescare lo stesso codice di un'altra aula di circa 0.01% fino a mille aula
        //registrate quindi è trascurabile.
    }

    /**
     * @brief Valida una stringa obbligatoria e rimuove gli spazi bianchi iniziali e finali.
     *
     * @param[in] valore Stringa da verificare.
     * @param[in] campo Nome del campo coinvolto, usato nel messaggio di eccezione.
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
     * @brief Valida la capienza massima dell'aula.
     *
     * @param[in] capienza Numero di posti da controllare.
     * @return Lo stesso valore di @c capienza se strettamente positivo.
     * @throws IllegalArgumentException Se @c capienza è minore o uguale a zero.
     */
    private static int validaCapienza(int capienza) {
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza deve essere maggiore di zero.");
        }
        return capienza;
    }

    /**
     * @brief Restituisce il codice identificativo univoco dell'aula.
     *
     * @return Codice normalizzato in maiuscolo dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce la denominazione dell'aula.
     *
     * @return Nome corrente dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     *
     * @return Edificio corrente dell'aula.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui è situata l'aula.
     *
     * @return Piano corrente dell'aula.
     */
    public String getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     *
     * @return Numero massimo di posti disponibili (> 0).
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna la denominazione dell'aula previa validazione.
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @post @c this.nome è aggiornato con @c nome.trim().
     *
     * @param[in] nome Nuova denominazione dell'aula.
     * @throws IllegalArgumentException Se @c nome è @c null o vuoto/blank.
     */
    public void setNome(String nome) {
        this.nome = validaTesto(nome, "nome");
    }

    /**
     * @brief Aggiorna l'edificio dell'aula previa validazione.
     *
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @post @c this.edificio è aggiornato con @c edificio.trim().
     *
     * @param[in] edificio Nuovo edificio dell'aula.
     * @throws IllegalArgumentException Se @c edificio è @c null o vuoto/blank.
     */
    public void setEdificio(String edificio) {
        this.edificio = validaTesto(edificio, "edificio");
    }

    /**
     * @brief Aggiorna il piano dell'aula previa validazione.
     *
     * @pre piano != null && !piano.trim().isEmpty()
     * @post @c this.piano è aggiornato con @c piano.trim().
     *
     * @param[in] piano Nuovo piano dell'aula.
     * @throws IllegalArgumentException Se @c piano è @c null o vuoto/blank.
     */
    public void setPiano(String piano) {
        this.piano = validaTesto(piano, "piano");
    }

    /**
     * @brief Aggiorna la capienza massima dell'aula previa validazione.
     *
     * @pre capienza > 0
     * @post @c this.capienza è aggiornata con @c capienza.
     *
     * @param[in] capienza Nuova capienza massima (deve essere maggiore di zero).
     * @throws IllegalArgumentException Se @c capienza è minore o uguale a zero.
     */
    public void setCapienza(int capienza) {
        this.capienza = validaCapienza(capienza);
    }

    /**
     * @brief Confronta questa istanza con un altro oggetto per verificarne l'uguaglianza logica.
     *
     * @details Due oggetti @c Aula sono uguali se e solo se @c obj è non nullo, è un'istanza
     * di @c Aula e ha lo stesso @c codice.
     *
     * @param[in] obj Oggetto con cui confrontare l'istanza corrente.
     * @return @c true se @c obj rappresenta un'aula con lo stesso @c codice, @c false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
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
     * @brief Restituisce il codice hash calcolato sul campo immutabile @c codice.
     *
     * @details Coerente con @c equals(Object) per l'uso in collezioni basate su hash
     * (come @c HashMap o @c HashSet).
     *
     * @return Valore hash associato a @c codice.
     */
    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }

    /**
     * @brief Confronta questa aula con un'altra secondo l'ordinamento naturale sul @c codice.
     *
     * @details Esegue un confronto lessicografico standard tra @c this.codice e @c other.codice,
     * risultando coerente con @c equals(Object).
     *
     * @pre other != null
     *
     * @param[in] other Istanza di @c Aula da confrontare.
     * @return Valore negativo, zero o positivo se questa aula precede, coincide o segue
     *         @c other nell'ordinamento per codice.
     * @throws NullPointerException Se @c other è @c null.
     */
    @Override
    public int compareTo(Aula other) {
        if (other == null) {
            throw new NullPointerException("L'aula da confrontare non può essere nulla.");
        }
        return this.codice.compareTo(other.codice);
    }

    /**
     * @brief Restituisce una rappresentazione testuale leggibile dell'istanza.
     *
     * @return Stringa formattata contenente @c codice, @c nome, @c edificio, @c piano e @c capienza.
     */
    @Override
    public String toString() {
        return String.format("Aula{codice='%s', nome='%s', edificio='%s', piano='%s', capienza=%d}",
                codice, nome, edificio, piano, capienza);
    }
}