/**
 * @file FileAule.java
 * @brief Implementazione su file del repository per la persistenza delle aule.
 *
 * @details Gestisce il caricamento e il salvataggio della lista di oggetti Aula
 * su un file di testo locale (es. formato CSV), convertendo ogni istanza in
 * una riga testuale e viceversa.
 *
 * @invariant percorsoFile != null && !percorsoFile.isEmpty()
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Repository;

import Segreteria.Model.Aula;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileAule implements Repository<Aula> {

    private final String percorsoFile;

    /**
     * @brief Costruttore della classe FileAule.
     *
     * @details Inizializza il repository associandolo al percorso del file
     * utilizzato per la persistenza dei dati delle aule.
     *
     * @pre percorsoFile != null && !percorsoFile.isEmpty()
     *
     * @param[in] percorsoFile Percorso del file su cui leggere e salvare le aule.
     */
    public FileAule() {
        this.percorsoFile = "Aule.obj";
    }

    /**
     * @brief Carica tutte le aule salvate dal file di persistenza.
     *
     * @details Legge il file riga per riga e deserializza ciascuna riga valida
     * in un'istanza di Aula. Se il file non esiste o è vuoto, restituisce una
     * lista vuota.
     *
     * @post Lo stato del repository e il contenuto del file rimangono invariati.
     *
     * @throws RuntimeException (o IOException, se dichiarata in Repository)
     *         in caso di errore di lettura del file.
     * @return Lista delle aule caricate dal file.
     */
    
    public List<Aula> caricaTutti() {
        File file = new File(percorsoFile);
        if(!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        
        List<Aula> aule = null;
        
        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(percorsoFile)))){
            aule = (List<Aula>) ois.readObject();
        } catch (IOException ex) {
            Logger.getLogger(FileAule.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(FileAule.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return aule;
    }

    /**
     * @brief Salva l'intera lista di aule sul file di persistenza.
     *
     * @details Sovrascrive il contenuto del file serializzando ogni aula
     * della lista fornita in una riga testuale.
     *
     * @pre aule != null
     * @post Il file al percorso percorsoFile contiene la rappresentazione
     *       serializzata di tutte le aule presenti nella lista.
     *
     * @param[in] aule Lista delle aule da salvare su file.
     * @throws RuntimeException (o IOException, se dichiarata in Repository)
     *         in caso di errore di scrittura del file.
     */
    @Override
    public void salvaTutti(List <Aula> aule) { //come parametro si prende Object elementi perchè deve implementare un metodo astratto, poi fai il cast all'interno del metodo per avere List<Aule>
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(percorsoFile)))){
            oos.writeObject(aule);
        } catch (IOException ex) {
            Logger.getLogger(FileAule.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
