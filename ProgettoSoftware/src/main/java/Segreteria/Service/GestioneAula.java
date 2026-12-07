/**
 * @file GestioneAula.java
 * @brief Servizio per la gestione delle aule universitarie.
 *
 * @details Implementa la logica di business relativa alle aule: mantenimento
 * dell'archivio in memoria, validazione e standardizzazione dei dati, ricerche
 * per codice, nome o capienza minima, e coordinamento della persistenza tramite
 * il repository configurato.
 *
 * @invariant aule != null
 * @invariant repository != null
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Service;

import Segreteria.Model.Aula;
import Segreteria.Repository.Repository;
import Segreteria.Repository.RepositoryFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GestioneAula implements GestoreModificabile<String, Aula> {

    private final Map<String, Aula> aule;
    private final Repository<Aula> repository;

    /**
     * @brief Costruttore della classe GestioneAula.
     *
     * @details Inizializza la struttura dati in memoria per le aule e associa
     * il repository incaricato delle operazioni di salvataggio e caricamento.
     *
     * @pre repository != null
     * @post this.repository == repository && this.aule != null
     *
     * @param[in] repository Repository utilizzato per la persistenza delle aule.
     */
    public GestioneAula() {
        repository = RepositoryFactory.creaRepositoryAule();
        this.aule = new TreeMap<>();
        carica();
    }

    /**
     * @brief Valida e standardizza i dati di una nuova aula, restituendone l'istanza.
     *
     * @details Verifica che nome, edificio e piano non siano nulli o vuoti e che
     * la capienza sia strettamente positiva; normalizza le stringhe (es. trim/maiuscole)
     * e genera il codice identificativo dell'aula prima di istanziarla.
     *
     * @pre nome != null && !nome.isEmpty()
     * @pre edificio != null && !edificio.isEmpty()
     * @pre piano != null && !piano.isEmpty()
     * @pre capienza > 0
     * @post Lo stato dell'archivio in memoria rimane invariato.
     *
     * @param[in] nome     Denominazione dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano    Piano in cui è situata l'aula.
     * @param[in] capienza Numero massimo di posti disponibili.
     * @throws IllegalArgumentException se uno o più parametri non rispettano i vincoli di validazione.
     * @return Una nuova istanza di Aula con i campi validati e standardizzati.
     */
    public Aula validaEStandardizza(String nome, String edificio, String piano, int capienza) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere vuoto.");
        }
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio non può essere vuoto.");
        }
        if (piano == null || piano.trim().isEmpty()) {
            throw new IllegalArgumentException("Il piano non può essere vuoto.");
        }
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza deve essere maggiore di zero.");
        }

        String nomeNorm = nome.trim();
        String edificioNorm = edificio.trim().toUpperCase();
        String pianoNorm = piano.trim().toUpperCase();
        String codice = (edificioNorm + "-" + pianoNorm + "-" + nomeNorm)
                .toUpperCase()
                .replaceAll("\\s+", "");

        // Adatta la chiamata al costruttore effettivo della tua classe Aula
        Aula aula = new Aula(codice, nomeNorm, edificioNorm, pianoNorm, capienza);
        return aula;
    }

    /**
     * @brief Verifica se esiste già un'aula registrata con il codice specificato.
     *
     * @pre codice != null && !codice.isEmpty()
     *
     * @param[in] codice Codice identificativo dell'aula da controllare.
     * @return true se il codice è già presente in archivio, false altrimenti.
     */
    public boolean esisteCodice(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return false;
        }
        return aule.containsKey(codice.trim().toUpperCase());
    }

    /**
     * @brief Cerca le aule il cui codice corrisponde o contiene la stringa fornita.
     *
     * @pre codice != null && !codice.isEmpty()
     *
     * @param[in] codice Codice (o prefisso/sottostringa) da cercare.
     * @return Lista delle aule corrispondenti (mai null; vuota se non ci sono risultati).
     */
    private List<Aula> cercaPerCodice(String codice) {
        return null;
    }

    /**
     * @brief Cerca le aule il cui nome corrisponde o contiene la stringa fornita.
     *
     * @pre nome != null && !nome.isEmpty()
     * 
     *
     * @param[in] nome Nome (o parte del nome) da cercare.
     * @return Lista delle aule corrispondenti (mai null; vuota se non ci sono risultati).
     */
    private List<Aula> cercaPerNome(String nome) {
        return null;
    }

    /**
     * @brief Cerca le aule che dispongono di almeno la capienza minima indicata.
     *
     * @pre minCapienza > 0
     * 
     *
     * @param[in] minCapienza Capienza minima richiesta.
     * @return Lista delle aule con capienza >= minCapienza (mai null; vuota se non ci sono risultati).
     */
    private List<Aula> cercaPerCapienza(int minCapienza) {
        return null;
    }

    @Override
    public boolean modifica(Aula elemento) {
        
        if(elemento == null) return false;
        
        if(!aule.containsKey(elemento.getCodice())) return false;
        
        Aula a = validaEStandardizza(elemento.getNome(),elemento.getEdificio(),elemento.getPiano(),elemento.getCapienza());
        a.setCodice(elemento.getCodice());
        aule.replace(elemento.getCodice(), a);
        salva();
        return true;
    }

    @Override
    public List<Aula> getTutti() {
        return new ArrayList<>(aule.values());
    }

    @Override
    public List<Aula> cerca(String testo) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public boolean aggiungi(Aula elemento) {
        if (elemento == null) {
            return false;
        }

        Aula validata = validaEStandardizza(
                elemento.getNome(),
                elemento.getEdificio(),
                elemento.getPiano(),
                elemento.getCapienza()
        );

        if (elemento.getCodice() != null && !elemento.getCodice().trim().isEmpty()) {
            validata.setCodice(elemento.getCodice().trim().toUpperCase());
        }

        if (aule.containsKey(validata.getCodice())) {
            return false;
        }

        aule.put(validata.getCodice(), validata);
        salva();
        return true;
    }

    @Override
    public boolean rimuovi(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }

        Aula rimossa = aule.remove(id.trim().toUpperCase());
        if (rimossa == null) {
            return false;
        }

        salva();
        return true;
    }

    @Override
    public void salva() {
        repository.salvaTutti(new ArrayList<>(aule.values()));
    }

    @Override
    public void carica() {
        aule.clear();
        List<Aula> caricate = repository.caricaTutti();
        if(caricate != null) {
            for(Aula a : repository.caricaTutti()) {
                if(a != null && a.getCodice() != null) {
                    aule.put(a.getCodice(), a);
                }
            }
        }
    }
}
