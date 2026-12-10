/**
 * @file Prenotazione.java
 * @brief Modello immutabile che rappresenta una prenotazione di aula.
 *
 * @details Definisce l'entità @c Prenotazione gestita dalla segreteria,
 * identificata in modo univoco da @c codice (formato @c PRE-XXXXXXXX) e
 * associata a un @c Docente e a un'@c Aula in una determinata @c data e fascia
 * oraria @c [oraInizio, oraFine), con supporto per la ricorrenza settimanale.
 * Implementa @c Comparable per l'ordinamento cronologico e @c Serializable
 * per la persistenza.
 *
 * @invariant codice != null && !codice.trim().isEmpty()
 * @invariant tipoAttivita != null && !tipoAttivita.trim().isEmpty()
 * @invariant denominazione != null && !denominazione.trim().isEmpty()
 * @invariant docente != null
 * @invariant aula != null
 * @invariant data != null
 * @invariant oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
 *
 * @author Segreteria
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

/**
 * @class Prenotazione
 * @brief Rappresenta una prenotazione validata e immutabile di un'aula per un docente.
 *
 * @details Tutti gli attributi sono inizializzati alla costruzione e validati
 * per garantire coerenza temporale e referenziale. L'uguaglianza (@c equals) e
 * l'hash (@c hashCode) si basano sul @c codice normalizzato in maiuscolo,
 * mentre l'ordinamento naturale (@c compareTo) ordina per @c data, @c oraInizio,
 * @c oraFine e infine @c codice.
 */
public class Prenotazione implements Comparable<Prenotazione>, Serializable {

    /**
     * @brief Identificatore di versione per la serializzazione Java.
     *
     * @details Va aggiornato in caso di modifiche strutturali non compatibili con
     * i file già salvati.
     */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Codice identificativo univoco e immutabile della prenotazione (es. @c PRE-1A2B3C4D).
     */
    private final String codice;

    /**
     * @brief Tipologia dell'attività svolta (es. @c Lezione, @c Esame, @c Seminario).
     */
    private final String tipoAttivita;

    /**
     * @brief Nome o titolo descrittivo dell'attività prenotata.
     */
    private final String denominazione;

    /**
     * @brief Docente titolare della prenotazione.
     */
    private final Docente docente;

    /**
     * @brief Aula assegnata per lo svolgimento dell'attività.
     */
    private final Aula aula;

    /**
     * @brief Data della prenotazione singola oppure data di avvio della serie ricorrente.
     */
    private final LocalDate data;

    /**
     * @brief Orario di inizio della fascia oraria prenotata (estremo inferiore incluso).
     */
    private final LocalTime oraInizio;

    /**
     * @brief Orario di fine della fascia oraria prenotata (estremo superiore escluso).
     */
    private final LocalTime oraFine;

    /**
     * @brief Flag di ricorrenza: @c true se la prenotazione si ripete ogni settimana, @c false se singola.
     */
    private final boolean ricorrente;

    /**
     * @brief Costruisce una nuova @c Prenotazione generando automaticamente il codice univoco.
     *
     * @details Genera un codice tramite @c generaCodice() e delega validazione e
     * inizializzazione al costruttore con codice esplicito.
     *
     * @pre tipoAttivita != null && !tipoAttivita.trim().isEmpty()
     * @pre denominazione != null && !denominazione.trim().isEmpty()
     * @pre docente != null
     * @pre aula != null
     * @pre data != null
     * @pre oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     * @post Viene creata una @c Prenotazione valida e immutabile con codice @c PRE-XXXXXXXX.
     *
     * @param[in] tipoAttivita Tipologia dell'attività prenotata.
     * @param[in] denominazione Denominazione o descrizione dell'attività.
     * @param[in] docente Docente associato alla prenotazione.
     * @param[in] aula Aula assegnata alla prenotazione.
     * @param[in] data Data della prenotazione o data iniziale se ricorrente.
     * @param[in] oraInizio Orario di inizio della fascia prenotata.
     * @param[in] oraFine Orario di fine della fascia prenotata.
     * @param[in] ricorrente @c true per ricorrenza settimanale, @c false per prenotazione singola.
     * @throws IllegalArgumentException Se uno dei parametri è nullo, vuoto o non ordinato temporalmente.
     */
    public Prenotazione(String tipoAttivita, String denominazione, Docente docente, Aula aula,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine, boolean ricorrente) {
        this(generaCodice(), tipoAttivita, denominazione, docente, aula, data, oraInizio, oraFine, ricorrente);
    }

    /**
     * @brief Costruisce una nuova @c Prenotazione con codice identificativo esplicito.
     *
     * @details Verifica che @c docente, @c aula e @c data non siano nulli, valida
     * l'intervallo @c [oraInizio, oraFine) e ripulisce i campi testuali normalizzando
     * @c codice in maiuscolo.
     *
     * @pre codice != null && !codice.trim().isEmpty()
     * @pre tipoAttivita != null && !tipoAttivita.trim().isEmpty()
     * @pre denominazione != null && !denominazione.trim().isEmpty()
     * @pre docente != null
     * @pre aula != null
     * @pre data != null
     * @pre oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     * @post Tutti i campi sono validati e inizializzati secondo gli invarianti di classe.
     *
     * @param[in] codice Codice univoco della prenotazione (normalizzato in maiuscolo).
     * @param[in] tipoAttivita Tipologia dell'attività prenotata.
     * @param[in] denominazione Denominazione o descrizione dell'attività.
     * @param[in] docente Docente associato alla prenotazione.
     * @param[in] aula Aula assegnata alla prenotazione.
     * @param[in] data Data della prenotazione o data iniziale se ricorrente.
     * @param[in] oraInizio Orario di inizio della fascia prenotata.
     * @param[in] oraFine Orario di fine della fascia prenotata.
     * @param[in] ricorrente @c true per ricorrenza settimanale, @c false per prenotazione singola.
     * @throws IllegalArgumentException Se uno dei parametri viola le precondizioni.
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
     * @brief Genera un codice identificativo univoco nel formato @c PRE-XXXXXXXX.
     *
     * @details Ricava i primi 8 caratteri esadecimali in maiuscolo da un @c UUID casuale.
     *
     * @return Nuovo codice nel formato @c PRE-XXXXXXXX.
     */
    private static String generaCodice() {
        return "PRE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        //In questo modo ha la possibilità di pescare lo stesso codice di un'altra prenotazione di circa 0.01% fino a mille prenotazioni
        //registrate quindi è trascurabile.
    }

    /**
     * @brief Valida una stringa obbligatoria e rimuove gli spazi bianchi perimetrali.
     *
     * @param[in] valore Stringa da verificare.
     * @param[in] campo Nome del campo coinvolto nel messaggio di errore.
     * @return Stringa ripulita tramite @c trim().
     * @throws IllegalArgumentException Se @c valore è @c null oppure vuoto dopo @c trim().
     */
    private static String validaTesto(String valore, String campo) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new IllegalArgumentException("Il campo '" + campo + "' non può essere nullo o vuoto.");
        }
        return valore.trim();
    }

    /**
     * @brief Valida che @c inizio e @c fine siano non nulli e che @c inizio preceda strettamente @c fine.
     *
     * @param[in] inizio Orario di inizio da controllare.
     * @param[in] fine Orario di fine da controllare.
     * @throws IllegalArgumentException Se @c inizio o @c fine sono @c null oppure se @c !inizio.isBefore(fine).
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
     * @brief Restituisce il codice identificativo univoco della prenotazione.
     *
     * @return Codice normalizzato in maiuscolo.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce la tipologia dell'attività prenotata.
     *
     * @return Tipo di attività.
     */
    public String getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività prenotata.
     *
     * @return Denominazione dell'attività.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce il docente titolare della prenotazione.
     *
     * @return Istanza di @c Docente associata.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce l'aula assegnata alla prenotazione.
     *
     * @return Istanza di @c Aula associata.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce la data della prenotazione (o data di inizio se ricorrente).
     *
     * @return Data di riferimento della prenotazione.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'orario di inizio della fascia prenotata.
     *
     * @return Ora di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'orario di fine della fascia prenotata.
     *
     * @return Ora di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Indica se la prenotazione ha ricorrenza settimanale.
     *
     * @return @c true se la prenotazione è ricorrente, @c false se è singola.
     */
    public boolean isRicorrente() {
        return ricorrente;
    }

    /**
     * @brief Verifica se la prenotazione singola risulta scaduta rispetto all'istante indicato.
     *
     * @details Le prenotazioni ricorrenti non scadono mai automaticamente (restituiscono @c false).
     * Una prenotazione non ricorrente è scaduta quando @c adesso è strettamente successivo a
     * @c LocalDateTime.of(this.data, this.oraFine).
     *
     * @pre adesso != null
     *
     * @param[in] adesso Istante temporale di riferimento.
     * @return @c true se la prenotazione non ricorrente è terminata prima di @c adesso, @c false altrimenti.
     * @throws IllegalArgumentException Se @c adesso è @c null.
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
     * @brief Verifica se la prenotazione è attivamente in corso nell'istante indicato.
     *
     * @details Controlla prima che il giorno di @c adesso corrisponda alla prenotazione
     * (data esatta per le singole; giorno della settimana uguale o successivo a @c this.data
     * per le ricorrenti) e poi che l'ora rientri nell'intervallo semiaperto @c [oraInizio, oraFine).
     *
     * @pre adesso != null
     *
     * @param[in] adesso Istante temporale di riferimento.
     * @return @c true se la prenotazione è attiva nell'istante @c adesso, @c false altrimenti.
     * @throws IllegalArgumentException Se @c adesso è @c null.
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
     * @brief Verifica se questa prenotazione si sovrappone temporalmente a una fascia richiesta.
     *
     * @details Valuta la sovrapposizione delle date tenendo conto della ricorrenza settimanale
     * (tra due serie ricorrenti sullo stesso giorno della settimana, tra una serie ricorrente e
     * una data singola successiva o uguale sullo stesso giorno della settimana, oppure tra due
     * date singole uguali) e verifica l'intersezione oraria @c this.oraInizio < fine && inizio < this.oraFine.
     *
     * @pre data != null
     * @pre inizio != null && fine != null && inizio.isBefore(fine)
     *
     * @param[in] data Data della fascia da confrontare.
     * @param[in] inizio Orario di inizio della fascia da confrontare.
     * @param[in] fine Orario di fine della fascia da confrontare.
     * @param[in] ricorrente @c true se la fascia da confrontare è ricorrente, @c false altrimenti.
     * @return @c true se esiste sovrapposizione di data e orario, @c false altrimenti.
     * @throws IllegalArgumentException Se @c data è @c null o se @c [inizio, fine) non è valido.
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
     * @brief Verifica l'uguaglianza logica tra questa prenotazione e un altro oggetto.
     *
     * @details Due istanze di @c Prenotazione sono uguali se e solo se @c obj è non nullo,
     * è un'istanza di @c Prenotazione e possiede lo stesso @c codice.
     *
     * @param[in] obj Oggetto con cui confrontare l'istanza corrente.
     * @return @c true se @c obj è una @c Prenotazione con lo stesso @c codice, @c false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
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
     * @brief Calcola il codice hash a partire dall'attributo immutabile @c codice.
     *
     * @details Coerente con @c equals(Object) per l'uso in collezioni basate su hash.
     *
     * @return Valore hash basato su @c codice.
     */
    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }

    /**
     * @brief Confronta questa prenotazione con un'altra secondo l'ordinamento cronologico.
     *
     * @details Confronta in sequenza @c data, @c oraInizio, @c oraFine e infine @c codice
     * per garantire coerenza totale con @c equals(Object).
     *
     * @pre other != null
     * @post Lo stato di entrambe le istanze rimane invariato.
     *
     * @param[in] other Istanza di @c Prenotazione da confrontare.
     * @return Valore negativo, zero o positivo se questa prenotazione precede, coincide o segue
     *         @c other nell'ordinamento naturale.
     * @throws NullPointerException Se @c other è @c null.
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
     * @brief Restituisce una rappresentazione testuale sintetica della prenotazione.
     *
     * @return Stringa contenente @c codice, @c tipoAttivita, @c denominazione, e-mail del docente,
     *         codice dell'aula, @c data, @c oraInizio, @c oraFine e stato @c ricorrente.
     */
    @Override
    public String toString() {
        return String.format("Prenotazione{codice='%s', tipoAttivita='%s', denominazione='%s', docente='%s', aula='%s', data=%s, oraInizio=%s, oraFine=%s, ricorrente=%b}",
                codice, tipoAttivita, denominazione, docente.getEmail(), aula.getCodice(), data, oraInizio, oraFine, ricorrente);
    }
}