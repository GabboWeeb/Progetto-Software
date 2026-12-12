/**
 * @file FileAule.java
 * @brief Implementazione su file binario del repository per la persistenza delle aule.
 *
 * @details Gestisce il caricamento e il salvataggio della lista di oggetti @c Aula
 * su un file binario locale (@c Aule.bin) tramite serializzazione Java
 * (@c ObjectOutputStream / @c ObjectInputStream).
 *
 * @invariant percorsoFile != null && !percorsoFile.isEmpty()
 *
 * @author Segreteria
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
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @class FileAule
 * @brief Repository basato su file binario serializzato per le istanze di @c Aula.
 *
 * @details Legge e scrive l'intera collezione di @c Aula sul percorso
 * @c src/main/resources/Aule.bin, creando automaticamente le cartelle
 * genitore in fase di salvataggio e registrando eventuali errori di I/O o
 * deserializzazione tramite @c Logger.
 */
public class FileAule implements Repository<Aula> {

    /**
     * @brief Nome del file binario utilizzato per la persistenza delle aule.
     */
    private static final String NOME_FILE = "Aule.bin";

    /**
     * @brief Percorso relativo completo del file di persistenza su disco.
     */
    private final String percorsoFile;

    /**
     * @brief Costruisce il repository per le aule impostando il percorso di @c Aule.bin.
     *
     * @details Risolve il percorso relativo @c src/main/resources/Aule.bin tramite @c Paths.get.
     *
     * @post @c this.percorsoFile è valorizzato con il percorso di @c Aule.bin e non è vuoto.
     */
    public FileAule() {
        this.percorsoFile = Paths.get("src", "main", "resources", NOME_FILE).toString();
    }

    /**
     * @brief Carica tutte le istanze di @c Aula dal file binario @c Aule.bin.
     *
     * @details Se il file non esiste o ha dimensione nulla restituisce una nuova
     * @c ArrayList vuota. Altrimenti deserializza la lista tramite @c ObjectInputStream
     * con buffering; in caso di @c IOException o @c ClassNotFoundException registra
     * l'errore sul logger e restituisce il valore corrente di @c aule (@c null se non letta).
     *
     * @post Il contenuto del file su disco non viene modificato.
     *
     * @return Lista delle aule deserializzate dal file, oppure una lista vuota se il file
     *         è assente o vuoto.
     */
    @Override
    public List<Aula> caricaTutti() {
        File file = new File(percorsoFile);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        List<Aula> aule = null;
        try (FileInputStream fis = new FileInputStream(percorsoFile);
             BufferedInputStream bis = new BufferedInputStream(fis);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            aule = (List<Aula>) ois.readObject();
        } catch (IOException ex) {
            Logger.getLogger(FileAule.class.getName())
                    .log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(FileAule.class.getName())
                    .log(Level.SEVERE, null, ex);
        }
        return aule;
    }

    /**
     * @brief Salva l'intera lista di aule sul file binario @c Aule.bin.
     *
     * @details Crea le eventuali directory mancanti lungo il percorso del file e
     * serializza la lista @c aule tramite @c ObjectOutputStream con buffering,
     * sovrascrivendo il file esistente. Eventuali @c IOException vengono registrate
     * tramite @c Logger.
     *
     * @pre aule != null
     * @post Il file in @c percorsoFile contiene la lista serializzata di @c Aula (se la scrittura riesce).
     *
     * @param[in] aule Lista delle aule da serializzare e salvare su file.
     */
    @Override
    public void salvaTutti(List<Aula> aule) {
        new File(percorsoFile).getParentFile().mkdirs();
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(percorsoFile)))) {
            oos.writeObject(aule);
        } catch (IOException ex) {
            Logger.getLogger(FileAule.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}