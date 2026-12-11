package Segreteria.Repository;

import Segreteria.Model.Aula;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FileAuleTest {

    private FileAule repository;
    private Aula aula1;
    private Aula aula2;

    private final Path file = Paths.get(
            "src", "main", "resources", "Aule.bin");

    private byte[] backup;

    private void setUp() throws Exception {
        repository = new FileAule();

        aula1 = new Aula("AUL-001", "Aula 1", "F1", "1", 100);
        aula2 = new Aula("AUL-002", "Aula 2", "F2", "2", 150);

        backup = Files.exists(file)
                ? Files.readAllBytes(file) : null;

        Files.createDirectories(file.getParent());
        Files.deleteIfExists(file);
    }

    private void tearDown() throws Exception {
        if (backup != null) {
            Files.write(file, backup);
        } else {
            Files.deleteIfExists(file);
        }
    }

    // FA01 - Costruttore
    @Test
    public void testCostruttore() {
        assertNotNull(new FileAule());
    }

    // FA02 - File inesistente
    @Test
    public void testCaricamentoFileInesistente() throws Exception {
        setUp();
        try {
            assertTrue(repository.caricaTutti().isEmpty());
        } finally {
            tearDown();
        }
    }

    // FA03 - File vuoto
    @Test
    public void testCaricamentoFileVuoto() throws Exception {
        setUp();
        try {
            Files.createFile(file);
            assertTrue(repository.caricaTutti().isEmpty());
        } finally {
            tearDown();
        }
    }

    // FA04 - Caricamento aule
    @Test
    public void testCaricamentoAule() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(aula1, aula2));

            List<Aula> risultato = repository.caricaTutti();

            assertNotNull(risultato);
            assertEquals(2, risultato.size());
            assertEquals(aula1.getCodice(), risultato.get(0).getCodice());
            assertEquals(aula1.getNome(), risultato.get(0).getNome());
            assertEquals(aula1.getEdificio(), risultato.get(0).getEdificio());
            assertEquals(aula1.getPiano(), risultato.get(0).getPiano());
            assertEquals(aula1.getCapienza(), risultato.get(0).getCapienza());
        } finally {
            tearDown();
        }
    }

    // FA05 - File corrotto
    @Test
    public void testCaricamentoFileCorrotto() throws Exception {
        setUp();
        try {
            Files.write(file, new byte[]{1, 2, 3, 4});
            assertNull(repository.caricaTutti());
        } finally {
            tearDown();
        }
    }

    // FA06 - Salvataggio aule
    @Test
    public void testSalvataggioAule() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(aula1, aula2));

            assertTrue(Files.exists(file));
            assertTrue(Files.size(file) > 0);
            assertEquals(2, repository.caricaTutti().size());
        } finally {
            tearDown();
        }
    }

    // FA07 - Salvataggio lista vuota
    @Test
    public void testSalvataggioListaVuota() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(aula1));
            repository.salvaTutti(new ArrayList<Aula>());

            assertTrue(repository.caricaTutti().isEmpty());
        } finally {
            tearDown();
        }
    }

    // FA08 - Sovrascrittura file
    @Test
    public void testSovrascritturaFile() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(aula1, aula2));
            repository.salvaTutti(Arrays.asList(aula2));

            List<Aula> risultato = repository.caricaTutti();

            assertEquals(1, risultato.size());
            assertEquals(aula2.getCodice(), risultato.get(0).getCodice());
        } finally {
            tearDown();
        }
    }

    // Verifica integrita' del file
    @Test
    public void testIntegritaFile() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(aula1, aula2));

            byte[] prima = Files.readAllBytes(file);

            repository.caricaTutti();

            byte[] dopo = Files.readAllBytes(file);

            assertArrayEquals(prima, dopo);
        } finally {
            tearDown();
        }
    }
}