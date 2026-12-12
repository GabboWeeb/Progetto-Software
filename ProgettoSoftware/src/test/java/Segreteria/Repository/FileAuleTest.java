package Segreteria.Repository;

import Segreteria.Model.Aula;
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
 * Suite di test completa (100% statement/branch coverage) per la classe FileAule.
 * Esegue il backup e il ripristino automatico di eventuali dati reali presenti in
 * {@code src/main/resources/Aule.bin} per garantire l'isolamento dei test.
 *
 * @author Segreteria
 */
public class FileAuleTest {

    private static final Path PATH_AULE = Paths.get("src", "main", "resources", "Aule.bin");

    private byte[] backupOriginale;
    private boolean fileEsistevaPrima;

    @BeforeEach
    public void setUp() throws IOException {
        if (Files.exists(PATH_AULE) && Files.isRegularFile(PATH_AULE)) {
            fileEsistevaPrima = true;
            backupOriginale = Files.readAllBytes(PATH_AULE);
            Files.delete(PATH_AULE);
        } else {
            fileEsistevaPrima = false;
            backupOriginale = null;
            eliminaSeEsiste(PATH_AULE.toFile());
        }
    }

    @AfterEach
    public void tearDown() throws IOException {
        eliminaSeEsiste(PATH_AULE.toFile());
        if (fileEsistevaPrima && backupOriginale != null) {
            if (PATH_AULE.getParent() != null) {
                Files.createDirectories(PATH_AULE.getParent());
            }
            Files.write(PATH_AULE, backupOriginale);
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

    // Test 2.1.1
    @Test
    public void testCaricaTuttiFileNonEsistente() {
        // Ramo: !file.exists() == true
        assertFalse(Files.exists(PATH_AULE));

        FileAule repo = new FileAule();
        List<Aula> risultato = repo.caricaTutti();

        assertNotNull(risultato);
        assertTrue(risultato.isEmpty());
    }

    // Test 2.1.2
    @Test
    public void testCaricaTuttiFileVuotoZeroByte() throws IOException {
        // Ramo: file.exists() == true && file.length() == 0
        Files.createDirectories(PATH_AULE.getParent());
        Files.createFile(PATH_AULE);
        assertEquals(0L, Files.size(PATH_AULE));

        FileAule repo = new FileAule();
        List<Aula> risultato = repo.caricaTutti();

        assertNotNull(risultato);
        assertTrue(risultato.isEmpty());
    }

    // Test 2.1.3
    @Test
    public void testSalvaTuttiECaricaTuttiRoundTrip() {
        // Ramo normale: salvaTutti scrive su disco e caricaTutti deserializza correttamente
        FileAule repo = new FileAule();

        Aula a1 = new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 40);
        Aula a2 = new Aula("AUL-00000002", "Aula Magna", "Edificio B", "Piano Terra", 200);
        List<Aula> daSalvare = Arrays.asList(a1, a2);

        repo.salvaTutti(daSalvare);
        assertTrue(Files.exists(PATH_AULE));

        List<Aula> caricate = repo.caricaTutti();
        assertNotNull(caricate);
        assertEquals(2, caricate.size());
        assertEquals(a1, caricate.get(0));
        assertEquals("Aula 101", caricate.get(0).getNome());
        assertEquals(a2, caricate.get(1));
        assertEquals(200, caricate.get(1).getCapienza());
    }

    // Test 2.1.4
    @Test
    public void testSalvaTuttiSovrascritturaEListaVuota() {
        FileAule repo = new FileAule();

        // Primo salvataggio con un elemento
        repo.salvaTutti(Collections.singletonList(
                new Aula("AUL-00000001", "Aula 1", "Edificio A", "Piano 1", 30)
        ));
        assertEquals(1, repo.caricaTutti().size());

        // Sovrascrittura con lista vuota
        repo.salvaTutti(Collections.emptyList());
        List<Aula> caricate = repo.caricaTutti();
        assertNotNull(caricate);
        assertTrue(caricate.isEmpty());
    }

    // Test 2.1.5
    @Test
    public void testCaricaTuttiIOExceptionFileCorrotto() throws IOException {
        // Ramo catch (IOException): file non vuoto ma con byte non validi per ObjectInputStream
        Files.createDirectories(PATH_AULE.getParent());
        Files.write(PATH_AULE, "contenuto-binario-corrotto".getBytes(StandardCharsets.UTF_8));

        Logger logger = Logger.getLogger(FileAule.class.getName());
        TestLogHandler handler = new TestLogHandler();
        logger.addHandler(handler);

        try {
            FileAule repo = new FileAule();
            List<Aula> risultato = repo.caricaTutti();

            assertNull(risultato);
            assertTrue(handler.haLogSevere(), "Deve registrare un log SEVERE in caso di IOException");
        } finally {
            logger.removeHandler(handler);
        }
    }

    // Test 2.1.6
    @Test
    public void testCaricaTuttiClassNotFoundException() throws IOException {
        // Ramo catch (ClassNotFoundException): stream serializzato valido con nome classe inesistente
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(Integer.valueOf(42));
        }
        byte[] streamValido = baos.toByteArray();
        String contenuto = new String(streamValido, StandardCharsets.ISO_8859_1);
        // Sostituzione a lunghezza invariata (17 caratteri) per mantenere valido l'header UTF dello stream
        String contenutoModificato = contenuto.replace("java.lang.Integer", "java.lang.IntegeX");
        byte[] streamClasseIgnota = contenutoModificato.getBytes(StandardCharsets.ISO_8859_1);

        Files.createDirectories(PATH_AULE.getParent());
        Files.write(PATH_AULE, streamClasseIgnota);

        Logger logger = Logger.getLogger(FileAule.class.getName());
        TestLogHandler handler = new TestLogHandler();
        logger.addHandler(handler);

        try {
            FileAule repo = new FileAule();
            List<Aula> risultato = repo.caricaTutti();

            assertNull(risultato);
            assertTrue(handler.haLogSevere(), "Deve registrare un log SEVERE in caso di ClassNotFoundException");
        } finally {
            logger.removeHandler(handler);
        }
    }

    // --- SALVA TUTTI (ECCEZIONI I/O) ---

    // Test 2.1.7
    @Test
    public void testSalvaTuttiIOExceptionPercorsoDirectory() throws IOException {
        // Ramo catch (IOException) in salvaTutti: il percorso di destinazione è una directory, non un file
        Files.createDirectories(PATH_AULE);
        assertTrue(Files.isDirectory(PATH_AULE));

        Logger logger = Logger.getLogger(FileAule.class.getName());
        TestLogHandler handler = new TestLogHandler();
        logger.addHandler(handler);

        try {
            FileAule repo = new FileAule();
            assertDoesNotThrow(() -> repo.salvaTutti(Collections.singletonList(
                    new Aula("AUL-00000001", "Aula 1", "Edificio A", "Piano 1", 30)
            )));
            assertTrue(handler.haLogSevere(), "Deve registrare un log SEVERE se FileOutputStream fallisce");
        } finally {
            logger.removeHandler(handler);
        }
    }
}