/**
 * @file FileDocenti.java
 * @brief Implementazione su file binario del repository per la persistenza dei docenti.
 *
 * @details Gestisce il caricamento e il salvataggio della lista di oggetti @c Docente
 * su un file binario locale (@c Docenti.bin) tramite serializzazione Java
 * (@c ObjectOutputStream / @c ObjectInputStream).
 *
 * @invariant percorsoFile != null && !percorsoFile.isEmpty()
 *
 * @author Segreteria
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

/**
 * @class FileDocenti
 * @brief Repository basato su file binario serializzato per le istanze di @c Docente.
 *
 * @details Legge e scrive l'intera collezione di @c Docente sul percorso
 * @c src/main/resources/Docenti.bin utilizzando flussi bufferizzati di
 * serializzazione oggetti Java, registrando eventuali errori tramite @c Logger.
 */
public class FileDocenti implements Repository<Docente> {

    /**
     * @brief Nome del file binario utilizzato per la persistenza dei docenti.
     */
    private static final String NOME_FILE = "Docenti.bin";

    /**
     * @brief Percorso relativo completo del file di persistenza su disco.
     */
    private final String percorsoFile;

    /**
     * @brief Costruisce il repository per i docenti impostando il percorso di @c Docenti.bin.
     *
     * @details Risolve il percorso relativo @c src/main/resources/Docenti.bin tramite @c Paths.get.
     *
     * @post @c this.percorsoFile è valorizzato con il percorso di @c Docenti.bin e non è vuoto.
     */
    public FileDocenti() {
        this.percorsoFile = Paths.get("src", "main", "resources", NOME_FILE).toString();
    }

    /**
     * @brief Carica tutte le istanze di @c Docente dal file binario @c Docenti.bin.
     *
     * @details Se il file non esiste o ha dimensione nulla restituisce una nuova
     * @c ArrayList vuota. Altrimenti deserializza la lista tramite @c ObjectInputStream
     * con buffering; in caso di @c IOException o @c ClassNotFoundException registra
     * l'errore sul logger di @c FileDocenti e restituisce il valore corrente di @c docenti
     * (@c null se non letta).
     *
     * @post Il contenuto del file su disco non viene modificato.
     *
     * @return Lista dei docenti deserializzati dal file, oppure una lista vuota se il file
     *         è assente o vuoto.
     */
    @Override
    public List<Docente> caricaTutti() {
        File file = new File(percorsoFile);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        List<Docente> docenti = null;
        try (FileInputStream fis = new FileInputStream(percorsoFile);
             BufferedInputStream bis = new BufferedInputStream(fis);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            docenti = (List<Docente>) ois.readObject();
        } catch (IOException ex) {
            Logger.getLogger(FileDocenti.class.getName())
                    .log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(FileDocenti.class.getName())
                    .log(Level.SEVERE, null, ex);
        }
        return docenti;
    }

    /**
     * @brief Salva l'intera lista di docenti sul file binario @c Docenti.bin.
     *
     * @details Serializza la lista @c docenti tramite @c ObjectOutputStream con
     * buffering sul percorso @c percorsoFile, sovrascrivendo il file esistente.
     * Eventuali @c IOException vengono registrate tramite il logger di @c FileDocenti.
     *
     * @pre docenti != null
     * @post Il file in @c percorsoFile contiene la lista serializzata di @c Docente (se la scrittura riesce).
     *
     * @param[in] docenti Lista dei docenti da serializzare e salvare su file.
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