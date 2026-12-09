/**
 * @file FileDocenti.java
 * @brief Implementazione su file del repository per la persistenza dei docenti.
 *
 * @details Gestisce il caricamento e il salvataggio della lista di oggetti Docente
 * su un file di testo locale (es. formato CSV), convertendo ogni istanza in
 * una riga testuale e viceversa.
 *
 * @invariant percorsoFile != null && !percorsoFile.isEmpty()
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Repository;

import Segreteria.Model.Docente;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileDocenti implements Repository<Docente> {

    private static final String NOME_FILE = "Docenti.bin";
    private final String percorsoFile;

    /**
     * @brief Costruttore della classe FileAule
     *
     * @details Inizializza il repository associandolo al percorso del file
     * utilizzato per la persistenza dei dati delle aule.
     *
     * @pre percorsoFile != null && !percorsoFile.isEmpty()
     *
     */
    public FileDocenti() {
        this.percorsoFile = Paths.get("src", "main", "resources", NOME_FILE).toString();
    }

    /**
     * @brief Carica tutti i docenti salvati dal file di persistenza.
     *
     * @details Legge il file riga per riga e deserializza ciascuna riga valida
     * in un'istanza di Docente. Se il file non esiste o è vuoto, restituisce una
     * lista vuota.
     *
     * @post Lo stato del repository e il contenuto del file rimangono invariati.
     *
     * @throws RuntimeException (o IOException, se dichiarata in Repository)
     *         in caso di errore di lettura del file.
     * @return Lista dei docenti caricati dal file.
     */
    @Override
    public List<Docente> caricaTutti() {
        File file = new File(percorsoFile);
        if(!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        
        List<Docente> docenti = null;
        
        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(percorsoFile)))){
            docenti = (List<Docente>) ois.readObject();
        } catch (IOException ex) {
            Logger.getLogger(FileAule.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(FileAule.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return docenti;
    }

    /**
     * @brief Salva l'intera lista di docenti sul file di persistenza.
     *
     * @details Sovrascrive il contenuto del file serializzando ogni docente
     * della lista fornita in una riga testuale.
     *
     * @pre docenti != null
     * @post Il file al percorso percorsoFile contiene la rappresentazione
     *       serializzata di tutti i docenti presenti nella lista.
     *
     * @param[in] docenti Lista dei docenti da salvare su file.
     * @throws RuntimeException (o IOException, se dichiarata in Repository)
     *         in caso di errore di scrittura del file.
     */
    @Override
    public void salvaTutti(List<Docente> docenti) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(percorsoFile)))){
            oos.writeObject(docenti);
        } catch (IOException ex) {
            Logger.getLogger(FileDocenti.class.getName()).log(Level.SEVERE, null, ex);
        } 
    }

}
