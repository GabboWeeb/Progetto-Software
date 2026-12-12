package Segreteria.Repository;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test completa (100% statement/branch coverage) per la classe FilePrenotazioni.
 * Esegue il backup e il ripristino automatico di eventuali dati reali presenti in
 * {@code src/main/resources/Prenotazioni.csv} per garantire l'isolamento dei test.
 *
 * @author Segreteria
 */
public class FilePrenotazioniTest {

    private static final Path PATH_PRENOTAZIONI = Paths.get("src", "main", "resources", "Prenotazioni.csv");
    private static final Path PATH_TMP = Paths.get("src", "main", "resources", "Prenotazioni.csv.tmp");

    private byte[] backupOriginale;
    private boolean fileEsistevaPrima;

    private Map<String, Docente> mappaDocenti;
    private Map<String, Aula> mappaAule;

    @BeforeEach
    public void setUp() throws IOException {
        eliminaSeEsiste(PATH_TMP.toFile());
        if (Files.exists(PATH_PRENOTAZIONI) && Files.isRegularFile(PATH_PRENOTAZIONI)) {
            fileEsistevaPrima = true;
            backupOriginale = Files.readAllBytes(PATH_PRENOTAZIONI);
            Files.delete(PATH_PRENOTAZIONI);
        } else {
            fileEsistevaPrima = false;
            backupOriginale = null;
            eliminaSeEsiste(PATH_PRENOTAZIONI.toFile());
        }

        mappaDocenti = new HashMap<>();
        Docente d1 = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("luigi.verdi@unisa.it", "Luigi", "Verdi");
        mappaDocenti.put(d1.getEmail(), d1);
        mappaDocenti.put(d2.getEmail(), d2);

        mappaAule = new HashMap<>();
        Aula a1 = new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 50);
        Aula a2 = new Aula("AUL-00000002", "Aula Magna", "Edificio B", "Piano Terra", 200);
        mappaAule.put(a1.getCodice(), a1);
        mappaAule.put(a2.getCodice(), a2);
    }

    @AfterEach
    public void tearDown() throws IOException {
        eliminaSeEsiste(PATH_TMP.toFile());
        eliminaSeEsiste(PATH_PRENOTAZIONI.toFile());
        if (fileEsistevaPrima && backupOriginale != null) {
            if (PATH_PRENOTAZIONI.getParent() != null) {
                Files.createDirectories(PATH_PRENOTAZIONI.getParent());
            }
            Files.write(PATH_PRENOTAZIONI, backupOriginale);
        }
    }

    private void eliminaSeEsiste(File file) {
        if (!file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] figli = file.listFiles();
            if (figli != null) {
                for (File figlio : figli) {
                    eliminaSeEsiste(figlio);
                }
            }
        }
        file.delete();
    }

    private FilePrenotazioni nuovoRepository() {
        return new FilePrenotazioni(
                email -> email == null ? null : mappaDocenti.get(email.trim().toLowerCase()),
                codice -> codice == null ? null : mappaAule.get(codice.trim().toUpperCase())
        );
    }

    /**
     * Handler di supporto per verificare i messaggi registrati su Logger (WARNING / SEVERE).
     */
    private static class TestLogHandler extends Handler {
        private final List<LogRecord> records = new ArrayList<>();

        @Override
        public void publish(LogRecord record) {
            records.add(record);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }

        public boolean haLogConLivello(Level level) {
            return records.stream().anyMatch(r -> r.getLevel() == level);
        }

        public long contaLogConLivello(Level level) {
            return records.stream().filter(r -> r.getLevel() == level).count();
        }
    }

    // --- COSTRUTTORE ---

    //T2.3.1
    @Test
    public void testCostruttoreParametriNulli() {
        // Ramo risolviDocente == null
        assertThrows(IllegalArgumentException.class,
                () -> new FilePrenotazioni(null, mappaAule::get));

        // Ramo risolviAula == null
        assertThrows(IllegalArgumentException.class,
                () -> new FilePrenotazioni(mappaDocenti::get, null));

        // Entrambi nulli
        assertThrows(IllegalArgumentException.class,
                () -> new FilePrenotazioni(null, null));
    }

    // --- CARICA TUTTI: FILE ASSENTE / VUOTO ---

    //T2.3.2
    @Test
    public void testCaricaTuttiFileNonEsistente() {
        assertFalse(Files.exists(PATH_PRENOTAZIONI));

        FilePrenotazioni repo = nuovoRepository();
        List<Prenotazione> risultato = repo.caricaTutti();

        assertNotNull(risultato);
        assertTrue(risultato.isEmpty());
    }

    //T2.3.3
    @Test
    public void testCaricaTuttiSoloIntestazioneERigheVuote() throws IOException {
        Files.createDirectories(PATH_PRENOTAZIONI.getParent());
        List<String> righe = Arrays.asList(
                "CODICE;TIPOATTIVITA;DENOMINAZIONE;EMAILDOCENTE;CODICEAULA;DATA;ORAINIZIO;ORAFINE;RICORRENTE",
                "",
                "   \t  "
        );
        Files.write(PATH_PRENOTAZIONI, righe, StandardCharsets.UTF_8);

        FilePrenotazioni repo = nuovoRepository();
        List<Prenotazione> risultato = repo.caricaTutti();

        assertNotNull(risultato);
        assertTrue(risultato.isEmpty());
    }

    // --- SALVA TUTTI E ROUND-TRIP CSV (INCLUSO ESCAPE / UNESCAPE) ---

    //T2.3.4
    @Test
    public void testSalvaTuttiListaNulla() {
        FilePrenotazioni repo = nuovoRepository();
        assertThrows(IllegalArgumentException.class, () -> repo.salvaTutti(null));
    }

    //T2.3.5
    @Test
    public void testSalvaTuttiECaricaTuttiRoundTripConCaratteriSpecialiENullElement() {
        FilePrenotazioni repo = nuovoRepository();

        Docente d1 = mappaDocenti.get("mario.rossi@unisa.it");
        Docente d2 = mappaDocenti.get("luigi.verdi@unisa.it");
        Aula a1 = mappaAule.get("AUL-00000001");
        Aula a2 = mappaAule.get("AUL-00000002");

        // Prenotazione 1: campi standard senza caratteri speciali
        Prenotazione p1 = new Prenotazione("PRE-00000001", "Lezione", "Ingegneria del Software",
                d1, a1, LocalDate.of(2026, 10, 5), LocalTime.of(9, 0), LocalTime.of(11, 0), true);

        // Prenotazione 2: contiene punto e virgola ';', virgolette '"' e newline '\n' / '\r'
        Prenotazione p2 = new Prenotazione("PRE-00000002", "Seminario; Speciale",
                "Corso \"Avanzato\"; Modulo 1\r\nParte B",
                d2, a2, LocalDate.of(2026, 10, 6), LocalTime.of(14, 30), LocalTime.of(16, 30), false);

        // Include anche un elemento null nella lista per verificare che venga saltato senza errori
        List<Prenotazione> daSalvare = Arrays.asList(p1, null, p2);
        repo.salvaTutti(daSalvare);

        assertTrue(Files.exists(PATH_PRENOTAZIONI));
        assertFalse(Files.exists(PATH_TMP), "Il file temporaneo deve essere stato spostato");

        List<Prenotazione> caricate = repo.caricaTutti();
        assertEquals(2, caricate.size());

        Prenotazione c1 = caricate.get(0);
        assertEquals("PRE-00000001", c1.getCodice());
        assertEquals("Lezione", c1.getTipoAttivita());
        assertEquals("Ingegneria del Software", c1.getDenominazione());
        assertEquals(d1, c1.getDocente());
        assertEquals(a1, c1.getAula());
        assertEquals(LocalDate.of(2026, 10, 5), c1.getData());
        assertEquals(LocalTime.of(9, 0), c1.getOraInizio());
        assertEquals(LocalTime.of(11, 0), c1.getOraFine());
        assertTrue(c1.isRicorrente());

        Prenotazione c2 = caricate.get(1);
        assertEquals("PRE-00000002", c2.getCodice());
        assertEquals("Seminario; Speciale", c2.getTipoAttivita());
        // I ritorni a capo vengono normalizzati in spazi in fase di salvataggio
        assertEquals("Corso \"Avanzato\"; Modulo 1  Parte B", c2.getDenominazione());
        assertEquals(d2, c2.getDocente());
        assertEquals(a2, c2.getAula());
        assertFalse(c2.isRicorrente());
    }

    //T2.3.6
    @Test
    public void testSalvaTuttiConCampoNulloInEscapeCsv() throws IOException {
        // Copre il ramo (valore == null) in escapeCsv tramite una sottoclasse stub di Prenotazione
        FilePrenotazioni repo = nuovoRepository();
        Docente d1 = mappaDocenti.get("mario.rossi@unisa.it");
        Aula a1 = mappaAule.get("AUL-00000001");

        Prenotazione stubConCampoNull = new Prenotazione("PRE-00000099", "Lezione", "Placeholder",
                d1, a1, LocalDate.of(2026, 10, 5), LocalTime.of(9, 0), LocalTime.of(11, 0), false) {
            @Override
            public String getDenominazione() {
                return null;
            }
        };

        repo.salvaTutti(Collections.singletonList(stubConCampoNull));
        List<String> righeScritte = Files.readAllLines(PATH_PRENOTAZIONI, StandardCharsets.UTF_8);

        assertEquals(2, righeScritte.size());
        assertTrue(righeScritte.get(1).startsWith("PRE-00000099;Lezione;;mario.rossi@unisa.it;"));
    }

    // --- DESERIALIZZAZIONE: RAMI DI ERRORE E RIGHE MALFORMATE ---

    //T2.3.7
    @Test
    public void testCaricaTuttiIgnoraRigheInvalideELoggaWarning() throws IOException {
        Files.createDirectories(PATH_PRENOTAZIONI.getParent());

        List<String> righeCsv = Arrays.asList(
                // Riga 1: intestazione standard
                "codice;tipoAttivita;denominazione;emailDocente;codiceAula;data;oraInizio;oraFine;ricorrente",
                // Riga 2: numero colonne errato (< 9)
                "PRE-00000001;Lezione;TroppiPochiCampi",
                // Riga 3: numero colonne errato (> 9)
                "PRE-00000001;Lezione;Corso;mario.rossi@unisa.it;AUL-00000001;2026-10-05;09:00;11:00;false;EXTRA",
                // Riga 4: intestazione ripetuta alla riga 4 (numeroRiga != 1 -> trattata come dato invalido)
                "codice;tipoAttivita;denominazione;emailDocente;codiceAula;data;oraInizio;oraFine;ricorrente",
                // Riga 5: data non valida (DateTimeParseException)
                "PRE-00000002;Lezione;Corso;mario.rossi@unisa.it;AUL-00000001;2026-99-99;09:00;11:00;false",
                // Riga 6: ora non valida (DateTimeParseException)
                "PRE-00000003;Lezione;Corso;mario.rossi@unisa.it;AUL-00000001;2026-10-05;25:00;11:00;false",
                // Riga 7: booleano non valido per parseBooleanRigido (IllegalArgumentException)
                "PRE-00000004;Lezione;Corso;mario.rossi@unisa.it;AUL-00000001;2026-10-05;09:00;11:00;forse",
                // Riga 8: docente non trovato (docente == null)
                "PRE-00000005;Lezione;Corso;inesistente@unisa.it;AUL-00000001;2026-10-05;09:00;11:00;false",
                // Riga 9: aula non trovata (docente != null && aula == null)
                "PRE-00000006;Lezione;Corso;mario.rossi@unisa.it;AUL-INESISTENTE;2026-10-05;09:00;11:00;false",
                // Riga 10: invariante Prenotazione violato (oraInizio >= oraFine -> IllegalArgumentException)
                "PRE-00000007;Lezione;Corso;mario.rossi@unisa.it;AUL-00000001;2026-10-05;12:00;10:00;false",
                // Riga 11: riga valida con booleano maiuscolo e spazi intorno a date/orari
                "PRE-00000008;Esame;Basi di Dati;mario.rossi@unisa.it;AUL-00000001; 2026-10-10 ; 09:30 ; 12:30 ; TRUE "
        );
        Files.write(PATH_PRENOTAZIONI, righeCsv, StandardCharsets.UTF_8);

        Logger logger = Logger.getLogger(FilePrenotazioni.class.getName());
        TestLogHandler handler = new TestLogHandler();
        logger.addHandler(handler);

        try {
            FilePrenotazioni repo = nuovoRepository();
            List<Prenotazione> risultato = repo.caricaTutti();

            // Solo la riga 11 deve essere caricata; le 9 righe malformate devono essere scartate con WARNING
            assertEquals(1, risultato.size());
            assertEquals("PRE-00000008", risultato.get(0).getCodice());
            assertTrue(risultato.get(0).isRicorrente());
            assertEquals(9, handler.contaLogConLivello(Level.WARNING));
        } finally {
            logger.removeHandler(handler);
        }
    }

    // --- GESTIONE IOEXCEPTION IN LETTURA E SCRITTURA ---

    //T2.3.8
    @Test
    public void testCaricaTuttiIOExceptionQuandoPercorsoEDirectory() throws IOException {
        // Se Prenotazioni.csv è una directory, BufferedReader.readLine() solleva IOException
        Files.createDirectories(PATH_PRENOTAZIONI);

        Logger logger = Logger.getLogger(FilePrenotazioni.class.getName());
        TestLogHandler handler = new TestLogHandler();
        logger.addHandler(handler);

        try {
            FilePrenotazioni repo = nuovoRepository();
            List<Prenotazione> risultato = repo.caricaTutti();

            assertNotNull(risultato);
            assertTrue(risultato.isEmpty());
            assertTrue(handler.haLogConLivello(Level.SEVERE));
        } finally {
            logger.removeHandler(handler);
        }
    }

    //T2.3.9
    @Test
    public void testSalvaTuttiIOExceptionQuandoDestinazioneEDirectoryNonVuota() throws IOException {
        // Se Prenotazioni.csv è una directory non vuota, Files.move(..., REPLACE_EXISTING) solleva DirectoryNotEmptyException (IOException)
        Files.createDirectories(PATH_PRENOTAZIONI.resolve("sottocartella"));

        Logger logger = Logger.getLogger(FilePrenotazioni.class.getName());
        TestLogHandler handler = new TestLogHandler();
        logger.addHandler(handler);

        try {
            FilePrenotazioni repo = nuovoRepository();
            assertDoesNotThrow(() -> repo.salvaTutti(Collections.emptyList()));
            assertTrue(handler.haLogConLivello(Level.SEVERE));
        } finally {
            logger.removeHandler(handler);
        }
    }
}