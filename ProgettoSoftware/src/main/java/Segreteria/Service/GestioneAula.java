/**
 * @file GestioneAula.java
 * @brief Servizio per la gestione delle aule universitarie.
 *
 * @details Implementa la logica di business relativa alle aule: mantenimento
 * dell'archivio in memoria, standardizzazione dei campi testuali mutabili,
 * verifica dell'unicità del codice in archivio, ricerche e coordinamento della
 * persistenza tramite il repository configurato.
 *
 * @invariant aule != null
 * @invariant repository != null
 *
 * @date Dicembre 07, 2026
 * @version 1.1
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
     * @details Inizializza la struttura dati in memoria per le aule, associa
     * il repository configurato e carica eventuali dati già salvati su file.
     *
     * @post this.repository != null && this.aule != null
     */
    public GestioneAula() {
        this.repository = RepositoryFactory.creaRepositoryAule();
        this.aule = new TreeMap<>();
        carica();
    }

    /**
     * @brief Crea una nuova istanza di Aula delegando la validazione al Model e standardizzandone i campi.
     *
     * @details Istanzia Aula (che valida tutti i parametri e genera il codice
     * univoco) e converte in maiuscolo i campi testuali mutabili (nome, edificio, piano).
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @pre piano != null && !piano.trim().isEmpty()
     * @pre capienza > 0
     * @post Lo stato dell'archivio in memoria rimane invariato.
     *
     * @param[in] nome:     Denominazione dell'aula.
     * @param[in] edificio: Edificio in cui si trova l'aula.
     * @param[in] piano:    Piano in cui è situata l'aula.
     * @param[in] capienza: Numero massimo di posti disponibili.
     * @return Una nuova istanza di Aula con i campi validati e standardizzati.
     * @throws IllegalArgumentException se uno o più parametri violano i vincoli di Aula.
     */
    public Aula validaEStandardizza(String nome, String edificio, String piano, int capienza) {
        Aula aula = new Aula(nome, edificio, piano, capienza);
        standardizza(aula);
        return aula;
    }

    /**
     * @brief Standardizza in maiuscolo i campi testuali mutabili di un'aula senza alterarne il codice.
     *
     * @pre aula != null
     * @post nome, edificio e piano dell'aula sono convertiti in maiuscolo; il codice resta invariato.
     *
     * @param[in] aula: Istanza di Aula da standardizzare.
     */
    private void standardizza(Aula aula) {
        aula.setNome(aula.getNome().toUpperCase());
        aula.setEdificio(aula.getEdificio().toUpperCase());
        aula.setPiano(aula.getPiano().toUpperCase());
    }

    /**
     * @brief Verifica se esiste già un'aula registrata con il codice specificato.
     *
     * @param[in] codice: Codice identificativo dell'aula da controllare.
     * @return true se il codice è presente in archivio, false altrimenti.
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
     * @pre codice != null && !codice.trim().isEmpty()
     * @param[in] codice: Codice (o prefisso/sottostringa) da cercare.
     * @return Lista delle aule corrispondenti.
     */
    private List<Aula> cercaPerCodice(String codice) {
        return null;
    }

    /**
     * @brief Cerca le aule il cui nome corrisponde o contiene la stringa fornita.
     *
     * @pre nome != null && !nome.trim().isEmpty()
     * @param[in] nome: Nome (o parte del nome) da cercare.
     * @return Lista delle aule corrispondenti.
     */
    private List<Aula> cercaPerNome(String nome) {
        return null;
    }

    /**
     * @brief Cerca le aule che dispongono di almeno la capienza minima indicata.
     *
     * @pre minCapienza > 0
     * @param[in] minCapienza: Capienza minima richiesta.
     * @return Lista delle aule con capienza >= minCapienza.
     */
    private List<Aula> cercaPerCapienza(int minCapienza) {
        return null;
    }

    @Override
    public boolean aggiungi(Aula elemento) {
        if (elemento == null || aule.containsKey(elemento.getCodice())) {
            return false;
        }

        standardizza(elemento);
        aule.put(elemento.getCodice(), elemento);
        salva();
        return true;
    }

    @Override
    public boolean modifica(Aula elemento) {
        if (elemento == null) 
        return false;

    Aula esistente = aule.get(elemento.getCodice());

    if (esistente == null) 
        return false;

    standardizza(elemento);

    esistente.setNome(elemento.getNome());
    esistente.setEdificio(elemento.getEdificio());
    esistente.setPiano(elemento.getPiano());
    esistente.setCapienza(elemento.getCapienza());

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
    public List<Aula> getTutti() {
        return new ArrayList<>(aule.values());
    }

    @Override
    public List<Aula> cerca(String testo) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void salva() {
        repository.salvaTutti(new ArrayList<>(aule.values()));
    }

    @Override
    public void carica() {
        aule.clear();
        List<Aula> caricate = repository.caricaTutti();
        if (caricate != null) {
            for (Aula a : caricate) {
                if (a != null) {
                    aule.put(a.getCodice(), a);
                }
            }
        }
    }
}