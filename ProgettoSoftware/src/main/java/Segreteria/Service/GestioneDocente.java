/**
 * @file GestioneDocente.java
 * @brief Servizio per la gestione dei docenti.
 *
 * @details Implementa la logica di business relativa ai docenti: mantenimento
 * dell'archivio in memoria, validazione e standardizzazione dei dati anagrafici
 * e dell'indirizzo email, ricerche per cognome o email, e coordinamento della
 * persistenza tramite il repository configurato.
 *
 * @invariant docenti != null
 * @invariant repository != null
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Service;

import Segreteria.Model.Docente;
import Segreteria.Repository.Repository;
import Segreteria.Repository.RepositoryFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GestioneDocente implements GestoreModificabile<String,Docente> {

    private final Map<String, Docente> docenti;
    private final Repository<Docente> repository;

    /**
     * @brief Costruttore della classe GestioneDocente.
     *
     * @details Inizializza la struttura dati in memoria per i docenti e associa
     * il repository incaricato delle operazioni di salvataggio e caricamento.
     *
     * @pre repository != null
     * @post this.repository == repository && this.docenti != null
     *
     * @param[in] repository Repository utilizzato per la persistenza dei docenti.
     */
    public GestioneDocente() {
        repository = RepositoryFactory.creaRepositoryDocenti();
        this.docenti = new TreeMap<>();
        carica();
    }

    /**
     * @brief Valida e standardizza i dati di un nuovo docente, restituendone l'istanza.
     *
     * @details Verifica che nome, cognome ed email non siano nulli o vuoti e che
     * l'email rispetti un formato valido; normalizza le stringhe (es. trim,
     * capitalizzazione di nome/cognome, email in minuscolo) prima di creare l'oggetto.
     *
     * @pre nome != null && !nome.isEmpty()
     * @pre cognome != null && !cognome.isEmpty()
     * @pre email != null && !email.isEmpty()
     * @post Lo stato dell'archivio in memoria rimane invariato.
     *
     * @param[in] nome    Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @param[in] email   Indirizzo email istituzionale del docente.
     * @throws IllegalArgumentException se uno o più parametri non rispettano i vincoli di validazione.
     * @return Una nuova istanza di Docente con i campi validati e standardizzati.
     */
    public Docente validaEStandardizza(String nome, String cognome, String email) {
         if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere vuoto.");
        }
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio non può essere vuoto.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Il piano non può essere vuoto.");
        }
        
        String pulnome = nome.trim();
        String nomeNorm = pulnome.substring(0, 1).toUpperCase() + pulnome.substring(1).toLowerCase();
        String pulito = cognome.trim();
        String cognomeNorm = pulito.substring(0, 1).toUpperCase() + pulito.substring(1).toLowerCase();
        String emailNorm = email.trim().toLowerCase();
        
        // Adatta la chiamata al costruttore effettivo della tua classe Aula
        return new Docente(emailNorm, nomeNorm, cognomeNorm);
    }

    /**
     * @brief Verifica se esiste già un docente registrato con l'email specificata.
     *
     * @pre email != null && !email.isEmpty()
     *
     * @param[in] email Indirizzo email da controllare.
     * @return true se l'email è già presente in archivio, false altrimenti.
     */
    public boolean esisteEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String emailNorm = email.trim().toLowerCase();
        
        return docenti.containsKey(emailNorm);
    }

    /**
     * @brief Cerca i docenti il cui cognome corrisponde o contiene la stringa fornita.
     *
     * @pre cognome != null && !cognome.isEmpty()
     *
     * @param[in] cognome Cognome (o parte del cognome) da cercare.
     * @return Lista dei docenti corrispondenti (mai null; vuota se non ci sono risultati).
     */
    private List<Docente> cercaPerCognome(String cognome) {
        return null;
    }

    /**
     * @brief Cerca i docenti la cui email corrisponde o contiene la stringa fornita.
     *
     * @pre email != null && !email.isEmpty()
     *
     * @param[in] email Indirizzo email (o sottostringa) da cercare.
     * @return Lista dei docenti corrispondenti (mai null; vuota se non ci sono risultati).
     */
    private List<Docente> cercaPerEmail(String email) {
        return null;
    }

    @Override
    public boolean modifica(Docente elemento) {
        if(elemento == null) return false;
        
        if(!docenti.containsKey(elemento.getEmail())) return false;
        
        Docente a = validaEStandardizza(elemento.getNome(),elemento.getCognome(),elemento.getEmail());
        a.setEmail(elemento.getEmail());
        docenti.replace(elemento.getEmail(), a);
        salva();
        return true;
    }

    @Override
    public List<Docente> getTutti() {
        return new ArrayList<>(docenti.values());
    }

    @Override
    public List<Docente> cerca(String testo) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public boolean aggiungi(Docente elemento) {
        Docente valido = validaEStandardizza(elemento.getNome(),elemento.getCognome(),elemento.getEmail());
        String chiave = valido.getEmail();

        if (docenti.containsKey(chiave)) {
            throw new IllegalArgumentException("Esiste già un docente con email: " + chiave);
        }
        docenti.put(chiave, valido);
        return true;
    }

    @Override
    public boolean rimuovi(String email) {
        Docente docente = docenti.get(email);
        
        if (docente == null || docente.getEmail() == null || docente.getEmail().trim().isEmpty()) {
            return false;
        }
        return docenti.remove(docente.getEmail()) != null;
    }

    @Override
    public void salva() {
        repository.salvaTutti(new ArrayList<>(docenti.values()));
    }

    @Override
    public void carica() {
        docenti.clear();
        List<Docente> caricate = repository.caricaTutti();
        if(caricate != null) {
            for(Docente a : repository.caricaTutti()) {
                if(a != null && a.getEmail() != null) {
                    docenti.put(a.getEmail(), a);
                }
            }
        }
    }
}