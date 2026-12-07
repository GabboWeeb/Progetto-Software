/**
 * @file Prenotazione.java
 * @brief Definizione della classe di modello Prenotazione.
 *
 * @details Rappresenta una prenotazione di un'aula da parte di un docente per
 * una specifica attività didattica o accademica, in una determinata data e
 * fascia oraria, eventualmente con ricorrenza settimanale.
 *
 * @invariant tipoAttivita != null && !tipoAttivita.isEmpty()
 * @invariant denominazione != null && !denominazione.isEmpty()
 * @invariant docente != null
 * @invariant aula != null
 * @invariant data != null
 * @invariant oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Prenotazione implements Comparable<Prenotazione>, Serializable {
    
    private static int cont;
    
    static {
        cont=0;
    }
    
    private final int id;
    private String tipoAttivita;
    private String denominazione;
    private final Docente docente;
    private final Aula aula;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final boolean ricorrente;

    /**
     * @brief Costruttore della classe Prenotazione.
     *
     * @details Inizializza una nuova istanza di Prenotazione con i valori già
     * validati e standardizzati dal livello di servizio (GestionePrenotazione)
     * o caricati da persistenza.
     *
     * @pre tipoAttivita != null && !tipoAttivita.isEmpty()
     * @pre denominazione != null && !denominazione.isEmpty()
     * @pre docente != null
     * @pre aula != null
     * @pre data != null
     * @pre oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)
     * @post Tutti gli attributi della prenotazione sono inizializzati con i parametri forniti.
     *
     * @param[in] tipoAttivita  Tipologia dell'attività (es. lezione, esame, seminario).
     * @param[in] denominazione Nome o descrizione dell'attività prenotata.
     * @param[in] docente       Docente titolare della prenotazione.
     * @param[in] aula          Aula assegnata alla prenotazione.
     * @param[in] data          Data della prenotazione (o data di inizio se ricorrente).
     * @param[in] oraInizio     Orario di inizio della fascia prenotata.
     * @param[in] oraFine       Orario di fine della fascia prenotata.
     * @param[in] ricorrente    true se la prenotazione si ripete settimanalmente, false altrimenti.
     */
    public Prenotazione(String tipoAttivita, String denominazione, Docente docente, Aula aula, LocalDate data, LocalTime oraInizio, LocalTime oraFine, boolean ricorrente) {
        this.id = cont++;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.docente = docente;
        this.aula = aula;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.ricorrente = ricorrente;
    }

    /**
     * @brief Restituisce l'identificativo univoco della prenotazione.
     *
     * 
     * @return L'ID numerico della prenotazione.
     */
    public int getId() {
        return id;
    }

    /**
     * @brief Restituisce la tipologia di attività della prenotazione.
     *
     * 
     * @return Il tipo di attività.
     */
    public String getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività prenotata.
     *
     * 
     * @return La denominazione dell'attività.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce il docente associato alla prenotazione.
     *
     * 
     * @return L'istanza di Docente titolare della prenotazione.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce l'aula associata alla prenotazione.
     *
     * 
     * @return L'istanza di Aula riservata dalla prenotazione.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     *
     * 
     * @return La data della prenotazione.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'orario di inizio della prenotazione.
     *
     * 
     * @return L'ora di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'orario di fine della prenotazione.
     *
     * 
     * @return L'ora di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Indica se la prenotazione è ricorrente.
     *
     * 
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
     * 
     *
     * @param[in] adesso Istante temporale di riferimento per la verifica.
     * @return true se la prenotazione è scaduta, false altrimenti.
     */
    public boolean isScaduta(LocalDateTime adesso) {
        if(isRicorrente()) return false;
        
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
     * 
     *
     * @param[in] adesso Istante temporale di riferimento per la verifica.
     * @return true se la prenotazione è attiva nell'istante specificato, false altrimenti.
     */
    public boolean isInCorso(LocalDateTime adesso) {
        LocalDate dataAttuale = adesso.toLocalDate();
        LocalTime oraAttuale = adesso.toLocalTime(); 
        
        if(isRicorrente()) {
            if (dataAttuale.isBefore(this.data)) return false;
            if (this.data.getDayOfWeek() != dataAttuale.getDayOfWeek())
                return false;
        } else {
            if(!this.data.equals(dataAttuale))  
                return false;
        }
        return oraAttuale.isAfter(this.oraInizio) && oraAttuale.isBefore(this.oraFine);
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
     *
     * @param[in] data       Data della fascia da confrontare.
     * @param[in] inizio     Orario di inizio della fascia da confrontare.
     * @param[in] fine       Orario di fine della fascia da confrontare.
     * @param[in] ricorrente true se la fascia da confrontare è ricorrente, false altrimenti.
     * @return true se esiste una sovrapposizione temporale, false altrimenti.
     */
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {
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
     * possiedono lo stesso identificativo univoco (id).
     *
     * 
     *
     * @param[in] obj Oggetto da confrontare con la prenotazione corrente.
     * @return true se obj è un'istanza di Prenotazione con lo stesso id, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if(this == obj) return true;
        if(!(obj instanceof Prenotazione)) return false;
        Prenotazione p = (Prenotazione) obj;
        return this.id == p.id;
    }

    /**
     * @brief Confronta questa prenotazione con un'altra per definirne l'ordinamento naturale.
     *
     * @details L'ordinamento avviene cronologicamente per data, poi per
     * ora di inizio, ora di fine e infine per id (per coerenza con equals).
     *
     * @pre other != null
     * @post Lo stato di entrambi gli oggetti rimane invariato.
     *
     * @param[in] other L'altra prenotazione con cui effettuare il confronto.
     * @return Un valore negativo, zero o positivo se questa prenotazione precede,
     *         è uguale o segue other nell'ordinamento naturale.
     */
    @Override
    public int compareTo(Prenotazione other) {
    
        if (this.id == other.id) return 0;

        int cmp = this.data.compareTo(other.data);
        if (cmp != 0) return cmp;

        cmp = this.oraInizio.compareTo(other.oraInizio);
        if (cmp != 0) return cmp;

        cmp = this.oraFine.compareTo(other.oraFine);
        if (cmp != 0) return cmp;

        return Integer.compare(this.id, other.id);
    }
}
