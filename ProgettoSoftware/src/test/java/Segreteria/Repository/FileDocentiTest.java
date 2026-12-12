package Segreteria.Repository;

import Segreteria.Model.Docente;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test completa (100% statement/branch coverage) per la classe FileDocenti.
 * Esegue il backup e il ripristino automatico di eventuali dati reali presenti in
 * {@code src/main/resources/Docenti.bin} per garantire l'isolamento dei test.
 *
 * @author Segreteria
 */
public class FileDocentiTest {

    private static final Path PATH_DOCENTI = Paths.get("src", "main", "resources", "Docenti.bin");

    private byte[] backupOriginale;
    private boolean fileEsistevaPrima;

    @BeforeEach
    public void setUp() throws IOException {
        if (Files.exists(PATH_DOCENTI) && Files.isRegularFile(PATH_DOCENTI)) {
            fileEsistevaPrima = true;
            backupOriginale = Files.readAllBytes(PATH_DOCENTI);
            Files.delete(PATH_DOCENTI);
        } else {
            fileEsistevaPrima = false;
            backupOriginale = null;
            eliminaSeEsiste(PATH_DOCENTI.toFile());
        }
    }

    @AfterEach
    public void tearDown() throws IOException {
        eliminaSeEsiste(PATH_DOCENTI.toFile());
        if (fileEsistevaPrima && backupOriginale != null) {
            if (PATH_DOCENTI.getParent() != null) {
                Files.createDirectories(PATH_DOCENTI.getParent());
            }
            Files.write(PATH_DOCENTI, backupOriginale);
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

    /**
     * Handler di supporto per verificare che gli errori vengano registrati su Logger con livello SEVERE.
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

        public boolean haLogSevere() {
            return records.stream().anyMatch(r -> r.getLevel() == Level.SEVERE);
        }
    }

    // --- CARICA TUTTI ---

    //T2.2.1
    @Test
    public void testCaricaTuttiFileNonEsistente() {
        // Ramo: !file.exists() == true
        assertFalse(Files.exists(PATH_DOCENTI));

        FileDocenti repo = new FileDocenti();
        List<Docente> risultato = repo.caricaTutti();

        assertNotNull(risultato);
        assertTrue(risultato.isEmpty());
    }

    //T2.2.2
    @Test
    public void testCaricaTuttiFileVuotoZeroByte() throws IOException {
        // Ramo: file.exists() == true && file.length() == 0
        Files.createDirectories(PATH_DOCENTI.getParent());
        Files.createFile(PATH_DOCENTI);
        assertEquals(0L, Files.size(PATH_DOCENTI));

        FileDocenti repo = new FileDocenti();
        List<Docente> risultato = repo.caricaTutti();

        assertNotNull(risultato);
        assertTrue(risultato.isEmpty());
    }

    //T2.2.3
    @Test
    public void testSalvaTuttiECaricaTuttiRoundTrip() throws IOException {
        // Ramo normale: salvaTutti scrive su disco e caricaTutti deserializza correttamente
        Files.createDirectories(PATH_DOCENTI.getParent());
        FileDocenti repo = new FileDocenti();

        Docente d1 = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("luigi.verdi@unisa.it", "Luigi", "Verdi");
        List<Docente> daSalvare = Arrays.asList(d1, d2);

        repo.salvaTutti(daSalvare);
        assertTrue(Files.exists(PATH_DOCENTI));

        List<Docente> caricati = repo.caricaTutti();
        assertNotNull(caricati);
        assertEquals(2, caricati.size());
        assertEquals(d1, caricati.get(0));
        assertEquals("Mario", caricati.get(0).getNome());
        assertEquals("Rossi", caricati.get(0).getCognome());
        assertEquals(d2, caricati.get(1));
        assertEquals("Luigi", caricati.get(1).getNome());
    }

    //T2.2.4
    @Test
    public void testSalvaTuttiSovrascritturaEListaVuota() throws IOException {
        Files.createDirectories(PATH_DOCENTI.getParent());
        FileDocenti repo = new FileDocenti();

        // Primo salvataggio con un elemento
        repo.salvaTutti(Collections.singletonList(
                new Docente("mario.rossi@unisa.it", "Mario", "Rossi")
        ));
        assertEquals(1, repo.caricaTutti().size());

        // Sovrascrittura con lista vuota
        repo.salvaTutti(Collections.emptyList());
        List<Docente> caricati = repo.caricaTutti();
        assertNotNull(caricati);
        assertTrue(caricati.isEmpty());
    }

    //T2.2.5
    @Test
    public void testCaricaTuttiIOExceptionFileCorrotto() throws IOException {
        // Ramo catch (IOException): file non vuoto ma con byte non validi per ObjectInputStream
        Files.createDirectories(PATH_DOCENTI.getParent());
        Files.write(PATH_DOCENTI, "contenuto-binario-corrotto".getBytes(StandardCharsets.UTF_8));

        Logger logger = Logger.getLogger(FileDocenti.class.getName());
        TestLogHandler handler = new TestLogHandler();
        logger.addHandler(handler);

        try {
            FileDocenti repo = new FileDocenti();
            List<Docente> risultato = repo.caricaTutti();

            assertNull(risultato);
            assertTrue(handler.haLogSevere(), "Deve registrare un log SEVERE in caso di IOException");
        } finally {
            logger.removeHandler(handler);
        }
    }

    //T2.2.6
    @Test
    public void testCaricaTuttiClassNotFoundException() throws IOException {
        // Ramo catch (ClassNotFoundException): stream serializzato valido con nome classe inesistente
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(Integer.valueOf(42));
        }
        byte[] streamValido = baos.toByteArray();
        String contenuto = new String(streamValido, StandardCharsets.ISO_8859_1);
        String contenutoModificato = contenuto.replace("java.lang.Integer", "java.lang.IntegeX");
        byte[] streamClasseIgnota = contenutoModificato.getBytes(StandardCharsets.ISO_8859_1);

        Files.createDirectories(PATH_DOCENTI.getParent());
        Files.write(PATH_DOCENTI, streamClasseIgnota);

        Logger logger = Logger.getLogger(FileDocenti.class.getName());
        TestLogHandler handler = new TestLogHandler();
        logger.addHandler(handler);

        try {
            FileDocenti repo = new FileDocenti();
            List<Docente> risultato = repo.caricaTutti();

            assertNull(risultato);
            assertTrue(handler.haLogSevere(), "Deve registrare un log SEVERE in caso di ClassNotFoundException");
        } finally {
            logger.removeHandler(handler);
        }
    }

    // --- SALVA TUTTI (ECCEZIONI I/O) ---

    //T2.2.7
    @Test
    public void testSalvaTuttiIOExceptionPercorsoDirectory() throws IOException {
        // Ramo catch (IOException) in salvaTutti: il percorso di destinazione è una directory, non un file
        Files.createDirectories(PATH_DOCENTI);
        assertTrue(Files.isDirectory(PATH_DOCENTI));

        Logger logger = Logger.getLogger(FileDocenti.class.getName());
        TestLogHandler handler = new TestLogHandler();
        logger.addHandler(handler);

        try {
            FileDocenti repo = new FileDocenti();
            assertDoesNotThrow(() -> repo.salvaTutti(Collections.singletonList(
                    new Docente("mario.rossi@unisa.it", "Mario", "Rossi")
            )));
            assertTrue(handler.haLogSevere(), "Deve registrare un log SEVERE se FileOutputStream fallisce");
        } finally {
            logger.removeHandler(handler);
        }
    }
}