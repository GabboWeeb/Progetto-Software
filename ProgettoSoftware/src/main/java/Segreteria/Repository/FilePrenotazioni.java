/**
 * @file FilePrenotazioni.java
 * @brief Implementazione su file CSV del repository per la persistenza delle prenotazioni.
 *
 * @details Gestisce il caricamento e il salvataggio delle istanze di @c Prenotazione
 * sul file CSV locale (@c Prenotazioni.csv), risolvendo @c Docente e @c Aula
 * tramite le funzioni fornite al costruttore.
 *
 * @invariant percorsoFile != null && !percorsoFile.trim().isEmpty()
 * @invariant risolviDocente != null && risolviAula != null
 *
 * @date Dicembre 09, 2026
 * @version 1.1
 */
package Segreteria.Repository;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @class FilePrenotazioni
 * @brief Repository CSV per la persistenza delle prenotazioni di aula.
 */
public class FilePrenotazioni implements Repository<Prenotazione> {

    private static final Logger LOGGER = Logger.getLogger(FilePrenotazioni.class.getName());
    private static final String NOME_FILE = "Prenotazioni.csv";
    private static final char SEPARATORE = ';';
    private static final String INTESTAZIONE = "codice;tipoAttivita;denominazione;emailDocente;codiceAula;data;oraInizio;oraFine;ricorrente";
    private static final int NUMERO_COLONNE = 9;

    private final String percorsoFile;
    private final Function<String, Docente> risolviDocente;
    private final Function<String, Aula> risolviAula;

    /**
     * @brief Costruisce il repository CSV per le prenotazioni.
     *
     * @pre risolviDocente != null && risolviAula != null
     * @param[in] risolviDocente Funzione che recupera un @c Docente dall'e-mail.
     * @param[in] risolviAula    Funzione che recupera un'@c Aula dal codice.
     * @throws IllegalArgumentException Se una delle funzioni di risoluzione è nulla.
     */
    public FilePrenotazioni(Function<String, Docente> risolviDocente, Function<String, Aula> risolviAula) {
        if (risolviDocente == null || risolviAula == null) {
            throw new IllegalArgumentException("Le funzioni di risoluzione di docente e aula non possono essere nulle.");
        }
        this.percorsoFile = Paths.get("src", "main", "resources", NOME_FILE).toString();
        this.risolviDocente = risolviDocente;
        this.risolviAula = risolviAula;
    }

    /**
     * @brief Carica tutte le prenotazioni valide dal file CSV.
     *
     * @return Lista delle prenotazioni caricate (vuota se il file non esiste).
     */
    @Override
    public List<Prenotazione> caricaTutti() {
        List<Prenotazione> prenotazioni = new ArrayList<>();
        Path sorgente = Paths.get(percorsoFile);
        if (!Files.exists(sorgente)) {
            return prenotazioni;
        }

        try (BufferedReader reader = Files.newBufferedReader(sorgente, StandardCharsets.UTF_8)) {
            String riga;
            int numeroRiga = 0;
            while ((riga = reader.readLine()) != null) {
                numeroRiga++;
                if (riga.trim().isEmpty() || (numeroRiga == 1 && riga.equalsIgnoreCase(INTESTAZIONE))) {
                    continue;
                }
                Prenotazione p = deserializzaRiga(riga, numeroRiga);
                if (p != null) {
                    prenotazioni.add(p);
                }
            }
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Errore durante il caricamento delle prenotazioni da " + percorsoFile, ex);
        }
        return prenotazioni;
    }

    /**
     * @brief Salva tutte le prenotazioni sul file CSV tramite scrittura atomica su file temporaneo.
     *
     * @pre prenotazioni != null
     * @param[in] prenotazioni Lista delle prenotazioni da salvare.
     * @throws IllegalArgumentException Se @c prenotazioni è nullo.
     */
    @Override
    public void salvaTutti(List<Prenotazione> prenotazioni) {
        if (prenotazioni == null) {
            throw new IllegalArgumentException("La lista delle prenotazioni non può essere nulla.");
        }

        Path destinazione = Paths.get(percorsoFile);
        Path temporaneo = destinazione.resolveSibling(destinazione.getFileName() + ".tmp");

        try {
            if (destinazione.getParent() != null) {
                Files.createDirectories(destinazione.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(temporaneo, StandardCharsets.UTF_8)) {
                writer.write(INTESTAZIONE);
                writer.newLine();
                for (Prenotazione p : prenotazioni) {
                    if (p != null) {
                        writer.write(serializzaRiga(p));
                        writer.newLine();
                    }
                }
            }
            Files.move(temporaneo, destinazione, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Errore durante il salvataggio delle prenotazioni su " + percorsoFile, ex);
        }
    }

    private String serializzaRiga(Prenotazione p) {
        return String.join(String.valueOf(SEPARATORE),
                escapeCsv(p.getCodice()),
                escapeCsv(p.getTipoAttivita()),
                escapeCsv(p.getDenominazione()),
                escapeCsv(p.getDocente().getEmail()),
                escapeCsv(p.getAula().getCodice()),
                p.getData().toString(),
                p.getOraInizio().toString(),
                p.getOraFine().toString(),
                Boolean.toString(p.isRicorrente())
        );
    }

    private Prenotazione deserializzaRiga(String riga, int numeroRiga) {
        List<String> campi = parseCsvLine(riga);
        if (campi.size() != NUMERO_COLONNE) {
            LOGGER.log(Level.WARNING, "Riga {0} ignorata: attesi {1} campi, trovati {2}.",
                    new Object[]{numeroRiga, NUMERO_COLONNE, campi.size()});
            return null;
        }

        try {
            String codice = campi.get(0);
            String tipoAttivita = campi.get(1);
            String denominazione = campi.get(2);
            String emailDocente = campi.get(3);
            String codiceAula = campi.get(4);
            LocalDate data = LocalDate.parse(campi.get(5).trim());
            LocalTime oraInizio = LocalTime.parse(campi.get(6).trim());
            LocalTime oraFine = LocalTime.parse(campi.get(7).trim());
            boolean ricorrente = parseBooleanRigido(campi.get(8).trim());

            Docente docente = risolviDocente.apply(emailDocente);
            Aula aula = risolviAula.apply(codiceAula);
            if (docente == null || aula == null) {
                LOGGER.log(Level.WARNING, "Riga {0} ignorata: docente o aula non trovati.", numeroRiga);
                return null;
            }

            return new Prenotazione(codice, tipoAttivita, denominazione, docente, aula, data, oraInizio, oraFine, ricorrente);
        } catch (DateTimeParseException | IllegalArgumentException ex) {
            LOGGER.log(Level.WARNING, "Riga " + numeroRiga + " ignorata: formato non valido.", ex);
            return null;
        }
    }

    private static boolean parseBooleanRigido(String valore) {
        if ("true".equalsIgnoreCase(valore)) {
            return true;
        }
        if ("false".equalsIgnoreCase(valore)) {
            return false;
        }
        throw new IllegalArgumentException("Valore booleano non valido: " + valore);
    }

    private static String escapeCsv(String valore) {
        if (valore == null) {
            return "";
        }
        String pulito = valore.replace("\r", " ").replace("\n", " ");
        if (pulito.indexOf(SEPARATORE) < 0 && pulito.indexOf('"') < 0) {
            return pulito;
        }
        return "\"" + pulito.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsvLine(String riga) {
        List<String> campi = new ArrayList<>();
        StringBuilder corrente = new StringBuilder();
        boolean inVirgolette = false;

        for (int i = 0; i < riga.length(); i++) {
            char c = riga.charAt(i);
            if (inVirgolette) {
                if (c == '"') {
                    if (i + 1 < riga.length() && riga.charAt(i + 1) == '"') {
                        corrente.append('"');
                        i++;
                    } else {
                        inVirgolette = false;
                    }
                } else {
                    corrente.append(c);
                }
            } else if (c == '"') {
                inVirgolette = true;
            } else if (c == SEPARATORE) {
                campi.add(corrente.toString());
                corrente.setLength(0);
            } else {
                corrente.append(c);
            }
        }
        campi.add(corrente.toString());
        return campi;
    }
}