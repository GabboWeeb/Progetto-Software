/**
 * @file FilePrenotazioni.java
 * @brief Implementazione su file del repository per la persistenza delle prenotazioni.
 *
 * @details Gestisce il caricamento e il salvataggio della lista di oggetti Prenotazione
 * su un file di testo locale (es. formato CSV). In fase di deserializzazione utilizza
 * due funzioni di risoluzione per ricostruire i riferimenti agli oggetti Docente e Aula
 * a partire dai rispettivi identificativi (email e codice).
 *
 * @invariant percorsoFile != null && !percorsoFile.isEmpty()
 * @invariant risolviDocente != null
 * @invariant risolviAula != null
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Repository;

import Segreteria.Model.Prenotazione;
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

public class FilePrenotazioni implements Repository<Prenotazione> {

    private final String percorsoFile;  

    /**
     * @brief Costruttore della classe FilePrenotazioni.
     *
     * @details Inizializza il repository associandolo al percorso del file di
     * persistenza e alle funzioni di lookup necessarie per risolvere i docenti
     * e le aule referenziati nelle prenotazioni salvate.
     *
     * @pre percorsoFile != null && !percorsoFile.isEmpty()
     * @pre risolviDocente != null
     * @pre risolviAula != null
     * @post Tutti gli attributi del repository sono inizializzati con i parametri forniti.
     *
     * @param[in] percorsoFile   Percorso del file su cui leggere e salvare le prenotazioni.
    
     */
    public FilePrenotazioni() {
        this.percorsoFile = "Prenotazioni.obj";      
    }

    /**
     * @brief Carica tutte le prenotazioni salvate dal file di persistenza.
     *
     * @details Legge il file riga per riga e deserializza ciascuna riga valida
     * in un'istanza di Prenotazione, risolvendo docente e aula tramite le funzioni
     * configurate. Se il file non esiste o è vuoto, restituisce una lista vuota.
     *
     * @post Lo stato del repository e il contenuto del file rimangono invariati.
     *
     * @throws RuntimeException (o IOException, se dichiarata in Repository)
     *         in caso di errore di lettura del file.
     * @return Lista delle prenotazioni caricate dal file.
     */
    public List<Prenotazione> caricaTutti() {
        File file = new File(percorsoFile);
        if(!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        
        List<Prenotazione> prenotazioni = null;
        
        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(percorsoFile)))){
            prenotazioni = (List<Prenotazione>) ois.readObject();
        } catch (IOException ex) {
            Logger.getLogger(FileAule.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(FileAule.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return prenotazioni;
    }

    /**
     * @brief Salva l'intera lista di prenotazioni sul file di persistenza.
     *
     * @details Sovrascrive il contenuto del file serializzando ogni prenotazione
     * della lista fornita in una riga testuale (salvando l'email del docente e
     * il codice dell'aula come riferimenti).
     *
     * @pre prenotazioni != null
     * @post Il file al percorso percorsoFile contiene la rappresentazione
     *       serializzata di tutte le prenotazioni presenti nella lista.
     *
     * @param[in] prenotazioni Lista delle prenotazioni da salvare su file.
     * @throws RuntimeException (o IOException, se dichiarata in Repository)
     *         in caso di errore di scrittura del file.
     */
    @Override
    public void salvaTutti(List<Prenotazione> prenotazioni) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(percorsoFile)))){
            oos.writeObject(prenotazioni);
        } catch (IOException ex) {
            Logger.getLogger(FilePrenotazioni.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
