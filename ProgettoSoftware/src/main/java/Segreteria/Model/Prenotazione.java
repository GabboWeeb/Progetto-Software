/**
 * @file Prenotazione.java
 * @brief Definizione della classe di modello Prenotazione.
 *
 * @details Rappresenta una prenotazione di un'aula da parte di un docente per
 * una specifica attività didattica o accademica, in una determinata data e
 * fascia oraria, eventualmente con ricorrenza settimanale.
 *
 * @invariant codice != null && !codice.trim().isEmpty()
 * @invariant tipoAttivita != null && !tipoAttivita.trim().isEmpty()
 * @invariant denominazione != null && !denominazione.trim().isEmpty()
 * @invariant docente != null
 * @invariant aula != null
 * @invariant data != null
 * @invariant oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
 *
 * @date Dicembre 07, 2026
 * @version 1.1
 */
package Segreteria.Model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

public class Prenotazione implements Comparable<Prenotazione>, Serializable {

    private static final long serialVersionUID = 1L;
    /* Sigillo di Compatibilità: assicura alla JVM che la struttura di Prenotazione
       sia ancora compatibile con i dati salvati su file. */

    private final String codice;
    private final String tipoAttivita;
    private final String denominazione;
    private final Docente docente;
    private final Aula aula;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final boolean ricorrente;

    /**
     * @brief Costruttore della classe Prenotazione con generazione automatica del codice.
     *
     * @details Inizializza una nuova istanza di Prenotazione validando i parametri
     * forniti e assegnando automaticamente un codice identificativo univoco.
     *
     * @pre tipoAttivita != null && !tipoAttivita.trim().isEmpty()
     * @pre denominazione != null && !denominazione.trim().isEmpty()
     * @pre docente != null
     * @pre aula != null
     * @pre data != null
     * @pre oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     * @post Tutti gli attributi sono validati e inizializzati con codice univoco.
     *
     * @param[in] tipoAttivita:  Tipologia dell'attività (es. lezione, esame, seminario).
     * @param[in] denominazione: Nome o descrizione dell'attività prenotata.
     * @param[in] docente:       Docente titolare della prenotazione.
     * @param[in] aula:          Aula assegnata alla prenotazione.
     * @param[in] data:          Data della prenotazione (o data di inizio se ricorrente).
     * @param[in] oraInizio:     Orario di inizio della fascia prenotata.
     * @param[in] oraFine:       Orario di fine della fascia prenotata.
     * @param[in] ricorrente:    true se la prenotazione si ripete settimanalmente, false altrimenti.
     * @throws IllegalArgumentException se uno dei parametri viola le precondizioni.
     */
    public Prenotazione(String tipoAttivita, String denominazione, Docente docente, Aula aula,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine, boolean ricorrente) {
        this(generaCodice(), tipoAttivita, denominazione, docente, aula, data, oraInizio, oraFine, ricorrente);
    }

    /**
     * @brief Costruttore della classe Prenotazione con codice esplicito.
     *
     * @details Consente di istanziare una prenotazione specificandone direttamente
     * il codice identificativo (utile in fase di caricamento da file o assegnazione da Service).
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @pre tipoAttivita != null && !tipoAttivita.trim().isEmpty()
     * @pre denominazione != null && !denominazione.trim().isEmpty()
     * @pre docente != null
     * @pre aula != null
     * @pre data != null
     * @pre oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     * @post Tutti gli attributi sono validati e inizializzati.
     *
     * @param[in] codice:        Codice identificativo univoco della prenotazione.
     * @param[in] tipoAttivita:  Tipologia dell'attività (es. lezione, esame, seminario).
     * @param[in] denominazione: Nome o descrizione dell'attività prenotata.
     * @param[in] docente:       Docente titolare della prenotazione.
     * @param[in] aula:          Aula assegnata alla prenotazione.
     * @param[in] data:          Data della prenotazione (o data di inizio se ricorrente).
     * @param[in] oraInizio:     Orario di inizio della fascia prenotata.
     * @param[in] oraFine:       Orario di fine della fascia prenotata.
     * @param[in] ricorrente:    true se la prenotazione si ripete settimanalmente, false altrimenti.
     * @throws IllegalArgumentException se uno dei parametri viola le precondizioni.
     */
    public Prenotazione(String codice, String tipoAttivita, String denominazione, Docente docente, Aula aula,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine, boolean ricorrente) {
        if (docente == null) {
            throw new IllegalArgumentException("Il docente non può essere nullo.");
        }
        if (aula == null) {
            throw new IllegalArgumentException("L'aula non può essere nulla.");
        }
        if (data == null) {
            throw new IllegalArgumentException("La data non può essere nulla.");
        }
        validaIntervalloOrario(oraInizio, oraFine);

        this.codice = validaTesto(codice, "codice").toUpperCase();
        this.tipoAttivita = validaTesto(tipoAttivita, "tipoAttivita");
        this.denominazione = validaTesto(denominazione, "denominazione");
        this.docente = docente;
        this.aula = aula;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.ricorrente = ricorrente;
    }

    /**
     * @brief Genera un codice identificativo univoco indipendente dagli attributi della prenotazione.
     *
     * @return Codice univoco nel formato "PRE-XXXXXXXX".
     */
    private static String generaCodice() {
        return "PRE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        /* Probabilità di collisione inferiore allo 0,01% fino a 1.000 prenotazioni registrate */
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
     * @brief Valida una fascia oraria verificando che gli estremi siano validi e ordinati.
     *
     * @param[in] inizio: Orario di inizio.
     * @param[in] fine:   Orario di fine.
     * @throws IllegalArgumentException se inizio o fine sono nulli o se inizio non precede fine.
     */
    private static void validaIntervalloOrario(LocalTime inizio, LocalTime fine) {
        if (inizio == null || fine == null) {
            throw new IllegalArgumentException("Gli orari di inizio e fine non possono essere nulli.");
        }
        if (!inizio.isBefore(fine)) {
            throw new IllegalArgumentException("L'orario di inizio deve precedere l'orario di fine.");
        }
    }

    /**
     * @brief Restituisce il codice identificativo della prenotazione.
     * @return Il codice univoco della prenotazione.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce la tipologia di attività della prenotazione.
     * @return Il tipo di attività.
     */
    public String getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività prenotata.
     * @return La denominazione dell'attività.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce il docente associato alla prenotazione.
     * @return L'istanza di Docente titolare della prenotazione.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce l'aula associata alla prenotazione.
     * @return L'istanza di Aula riservata dalla prenotazione.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return La data della prenotazione.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'orario di inizio della prenotazione.
     * @return L'ora di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'orario di fine della prenotazione.
     * @return L'ora di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Indica se la prenotazione è ricorrente.
     * @return true se la prenotazione è ricorrente, false se è singola.
     */
    public boolean isRicorrente() {
        return ricorrente;
    }

    /**
     * @brief Verifica se la prenotazione è già terminata rispetto all'istante indicato.
     *
     * @details Una prenotazione singola è considerata scaduta quando l'istante
     * corrente supera la sua data e ora di fine; una prenotazione ricorrente
     * non scade automaticamente.
     *
     * @pre adesso != null
     * @param[in] adesso: Istante temporale di riferimento per la verifica.
     * @return true se la prenotazione è scaduta, false altrimenti.
     * @throws IllegalArgumentException se adesso è nullo.
     */
    public boolean isScaduta(LocalDateTime adesso) {
        if (adesso == null) {
            throw new IllegalArgumentException("L'istante di riferimento non può essere nullo.");
        }
        if (isRicorrente()) {
            return false;
        }
        LocalDateTime scadenza = LocalDateTime.of(this.data, this.oraFine);
        return adesso.isAfter(scadenza);
    }

    /**
     * @brief Verifica se la prenotazione è attualmente in corso rispetto all'istante indicato.
     *
     * @details Controlla se la data (o il giorno della settimana per le
     * prenotazioni ricorrenti) corrisponde a quella corrente e se l'orario
     * ricade nell'intervallo [oraInizio, oraFine).
     *
     * @pre adesso != null
     * @param[in] adesso: Istante temporale di riferimento per la verifica.
     * @return true se la prenotazione è attiva nell'istante specificato, false altrimenti.
     * @throws IllegalArgumentException se adesso è nullo.
     */
    public boolean isInCorso(LocalDateTime adesso) {
        if (adesso == null) {
            throw new IllegalArgumentException("L'istante di riferimento non può essere nullo.");
        }
        LocalDate dataAttuale = adesso.toLocalDate();
        LocalTime oraAttuale = adesso.toLocalTime();

        if (isRicorrente()) {
            if (dataAttuale.isBefore(this.data)) {
                return false;
            }
            if (this.data.getDayOfWeek() != dataAttuale.getDayOfWeek()) {
                return false;
            }
        } else {
            if (!this.data.equals(dataAttuale)) {
                return false;
            }
        }
        return !oraAttuale.isBefore(this.oraInizio) && oraAttuale.isBefore(this.oraFine);
    }

    /**
     * @brief Verifica se questa prenotazione si sovrappone temporalmente a una fascia data.
     *
     * @details Valuta sia la sovrapposizione delle date (tenendo conto della
     * ricorrenza settimanale di una o entrambe le fasce) sia l'intersezione
     * degli intervalli orari [oraInizio, oraFine) e [inizio, fine).
     *
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     *
     * @param[in] data:       Data della fascia da confrontare.
     * @param[in] inizio:     Orario di inizio della fascia da confrontare.
     * @param[in] fine:       Orario di fine della fascia da confrontare.
     * @param[in] ricorrente: true se la fascia da confrontare è ricorrente, false altrimenti.
     * @return true se esiste una sovrapposizione temporale, false altrimenti.
     * @throws IllegalArgumentException se data è nulla o se l'intervallo orario non è valido.
     */
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {
        if (data == null) {
            throw new IllegalArgumentException("La data da confrontare non può essere nulla.");
        }
        validaIntervalloOrario(inizio, fine);

        boolean coincidenzaDate;
        if (isRicorrente() && ricorrente) {
            coincidenzaDate = this.data.getDayOfWeek() == data.getDayOfWeek();
        } else if (isRicorrente()) {
            coincidenzaDate = !data.isBefore(this.data) && this.data.getDayOfWeek() == data.getDayOfWeek();
        } else if (ricorrente) {
            coincidenzaDate = !this.data.isBefore(data) && this.data.getDayOfWeek() == data.getDayOfWeek();
        } else {
            coincidenzaDate = this.data.equals(data);
        }

        return coincidenzaDate && this.oraInizio.isBefore(fine) && inizio.isBefore(this.oraFine);
    }

    /**
     * @brief Verifica l'uguaglianza tra questa prenotazione e un altro oggetto.
     *
     * @details Due istanze di Prenotazione sono considerate uguali se e solo se
     * possiedono lo stesso codice identificativo normalizzato.
     *
     * @param[in] obj: Oggetto da confrontare con la prenotazione corrente.
     * @return true se obj è un'istanza di Prenotazione con lo stesso codice, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if(obj == null) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Prenotazione)) {
            return false;
        }
        Prenotazione other = (Prenotazione) obj;
        return Objects.equals(this.codice, other.codice);
    }

    /**
     * @brief Calcola il codice hash della prenotazione coerentemente con equals().
     *
     * @return Il valore hash basato sul codice identificativo.
     */
    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }

    /**
     * @brief Confronta questa prenotazione con un'altra per definirne l'ordinamento naturale.
     *
     * @details L'ordinamento avviene cronologicamente per data, poi per
     * ora di inizio, ora di fine e infine per codice (per coerenza con equals).
     *
     * @pre other != null
     * @post Lo stato di entrambi gli oggetti rimane invariato.
     *
     * @param[in] other: L'altra prenotazione con cui effettuare il confronto.
     * @return Un valore negativo, zero o positivo se questa prenotazione precede,
     *         è uguale o segue other nell'ordinamento naturale.
     * @throws NullPointerException se other è nullo.
     */
    @Override
    public int compareTo(Prenotazione other) {
        if (other == null) {
            throw new NullPointerException("La prenotazione da confrontare non può essere nulla.");
        }
        if (Objects.equals(this.codice, other.codice)) {
            return 0;
        }

        int cmp = this.data.compareTo(other.data);
        if (cmp != 0) {
            return cmp;
        }

        cmp = this.oraInizio.compareTo(other.oraInizio);
        if (cmp != 0) {
            return cmp;
        }

        cmp = this.oraFine.compareTo(other.oraFine);
        if (cmp != 0) {
            return cmp;
        }

        return this.codice.compareTo(other.codice);
    }

    /**
     * @brief Restituisce una rappresentazione testuale della prenotazione.
     *
     * @return Stringa contenente i dati principali della prenotazione.
     */
    @Override
    public String toString() {
        return String.format("Prenotazione{codice='%s', tipoAttivita='%s', denominazione='%s', docente='%s', aula='%s', data=%s, oraInizio=%s, oraFine=%s, ricorrente=%b}",
                codice, tipoAttivita, denominazione, docente.getEmail(), aula.getCodice(), data, oraInizio, oraFine, ricorrente);
    }
}
