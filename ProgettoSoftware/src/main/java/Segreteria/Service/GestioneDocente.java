/**
 * @file GestioneDocente.java
 * @brief Servizio per la gestione dei docenti.
 *
 * @details Implementa la logica di business relativa ai docenti: mantenimento
 * dell'archivio in memoria, standardizzazione dei dati anagrafici e dell'email,
 * verifica dell'unicità dell'indirizzo email, ricerche e coordinamento della
 * persistenza tramite il repository configurato.
 *
 * @invariant docenti != null
 * @invariant repository != null
 *
 * @date Dicembre 07, 2026
 * @version 1.1
 */
package Segreteria.Service;

import Segreteria.Model.Docente;
import Segreteria.Repository.Repository;
import Segreteria.Repository.RepositoryFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GestioneDocente implements GestoreModificabile<String, Docente> {

    private final Map<String, Docente> docenti;
    private final Repository<Docente> repository;

    /**
     * @brief Costruttore della classe GestioneDocente.
     *
     * @details Inizializza la struttura dati in memoria per i docenti, associa
     * il repository configurato e carica eventuali dati già salvati su file.
     *
     * @post this.repository != null && this.docenti != null
     */
    public GestioneDocente() {
        this.repository = RepositoryFactory.creaRepositoryDocenti();
        this.docenti = new TreeMap<>();
        carica();
    }

    /**
     * @brief Crea una nuova istanza di Docente delegando la validazione al Model e standardizzandone i campi.
     *
     * @details Istanzia Docente (che valida email, nome e cognome e normalizza
     * l'email in minuscolo) e capitalizza nome e cognome.
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @pre email != null && !email.trim().isEmpty()
     * @post Lo stato dell'archivio in memoria rimane invariato.
     *
     * @param[in] nome:    Nome del docente.
     * @param[in] cognome: Cognome del docente.
     * @param[in] email:   Indirizzo email istituzionale del docente.
     * @return Una nuova istanza di Docente con i campi validati e standardizzati.
     * @throws IllegalArgumentException se uno o più parametri violano i vincoli di Docente.
     */
    public Docente validaEStandardizza(String nome, String cognome, String email) {
        Docente docente = new Docente(email, nome, cognome);
        standardizza(docente);
        return docente;
    }

    /**
     * @brief Standardizza nome e cognome di un docente senza alterarne l'email.
     *
     * @pre docente != null
     * @post nome e cognome hanno l'iniziale maiuscola e il resto minuscolo; l'email resta invariata.
     *
     * @param[in] docente: Istanza di Docente da standardizzare.
     */
    private void standardizza(Docente docente) {
        docente.setNome(capitalizza(docente.getNome()));
        docente.setCognome(capitalizza(docente.getCognome()));
    }

    /**
     * @brief Formatta una stringa con la prima lettera maiuscola e le successive minuscole.
     *
     * @param[in] valore: Stringa da formattare.
     * @return La stringa capitalizzata.
     */
    private static String capitalizza(String valore) {
        String pulito = valore.trim();
        return pulito.substring(0, 1).toUpperCase() + pulito.substring(1).toLowerCase();
    }

    /**
     * @brief Verifica se esiste già un docente registrato con l'email specificata.
     *
     * @param[in] email: Indirizzo email da controllare.
     * @return true se l'email è già presente in archivio, false altrimenti.
     */
    public boolean esisteEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return docenti.containsKey(email.trim().toLowerCase());
    }

    /**
     * @brief Cerca i docenti il cui cognome corrisponde o contiene la stringa fornita.
     *
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @param[in] cognome: Cognome (o parte del cognome) da cercare.
     * @return Lista dei docenti corrispondenti.
     */
    private List<Docente> cercaPerCognome(String cognome) {
        return null;
    }

    /**
     * @brief Cerca i docenti la cui email corrisponde o contiene la stringa fornita.
     *
     * @pre email != null && !email.trim().isEmpty()
     * @param[in] email: Indirizzo email (o sottostringa) da cercare.
     * @return Lista dei docenti corrispondenti.
     */
    private List<Docente> cercaPerEmail(String email) {
        return null;
    }

    @Override
    public boolean aggiungi(Docente elemento) {
        if (elemento == null || docenti.containsKey(elemento.getEmail())) {
            return false;
        }

        standardizza(elemento);
        docenti.put(elemento.getEmail(), elemento);
        salva();
        return true;
    }

    @Override
    public boolean modifica(Docente elemento) {
        if (elemento == null || !docenti.containsKey(elemento.getEmail())) {
            return false;
        }

        standardizza(elemento);
        docenti.replace(elemento.getEmail(), elemento);
        salva();
        return true;
    }

    @Override
    public boolean rimuovi(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        Docente rimosso = docenti.remove(email.trim().toLowerCase());
        if (rimosso == null) {
            return false;
        }

        salva();
        return true;
    }

    @Override
    public List<Docente> getTutti() {
        return new ArrayList<>(docenti.values());
    }

    @Override
    public List<Docente> cerca(String testo) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void salva() {
        repository.salvaTutti(new ArrayList<>(docenti.values()));
    }

    @Override
    public void carica() {
        docenti.clear();
        List<Docente> caricate = repository.caricaTutti();
        if (caricate != null) {
            for (Docente d : caricate) {
                if (d != null) {
                    docenti.put(d.getEmail(), d);
                }
            }
        }
    }
}