package Segreteria.Repository;

import Segreteria.Model.Docente;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FileDocentiTest {

    private FileDocenti repository;
    private Docente docente1;
    private Docente docente2;

    private final Path file = Paths.get(
            "src", "main", "resources", "Docenti.bin");

    private byte[] backup;

    private void setUp() throws Exception {
        repository = new FileDocenti();

        docente1 = new Docente(
                "mario.rossi@unisa.it", "Mario", "Rossi");

        docente2 = new Docente(
                "luigi.verdi@unisa.it", "Luigi", "Verdi");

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

    // FD01 - Costruttore
    @Test
    public void testCostruttore() {
        assertNotNull(new FileDocenti());
    }

    // FD02 - File inesistente
    @Test
    public void testCaricamentoFileInesistente() throws Exception {
        setUp();
        try {
            assertTrue(repository.caricaTutti().isEmpty());
        } finally {
            tearDown();
        }
    }

    // FD03 - File vuoto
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

    // FD04 - Caricamento docenti
    @Test
    public void testCaricamentoDocenti() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(docente1, docente2));

            List<Docente> risultato = repository.caricaTutti();

            assertNotNull(risultato);
            assertEquals(2, risultato.size());
            assertEquals(docente1.getEmail(), risultato.get(0).getEmail());
            assertEquals(docente1.getNome(), risultato.get(0).getNome());
            assertEquals(docente1.getCognome(), risultato.get(0).getCognome());
        } finally {
            tearDown();
        }
    }

    // FD05 - File corrotto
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

    // FD06 - Salvataggio docenti
    @Test
    public void testSalvataggioDocenti() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(docente1, docente2));

            assertTrue(Files.exists(file));
            assertTrue(Files.size(file) > 0);
            assertEquals(2, repository.caricaTutti().size());
        } finally {
            tearDown();
        }
    }

    // FD07 - Salvataggio lista vuota
    @Test
    public void testSalvataggioListaVuota() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(docente1));
            repository.salvaTutti(new ArrayList<Docente>());

            assertTrue(repository.caricaTutti().isEmpty());
        } finally {
            tearDown();
        }
    }

    // FD08 - Sovrascrittura file
    @Test
    public void testSovrascritturaFile() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(docente1, docente2));
            repository.salvaTutti(Arrays.asList(docente2));

            List<Docente> risultato = repository.caricaTutti();

            assertEquals(1, risultato.size());
            assertEquals(docente2.getEmail(), risultato.get(0).getEmail());
        } finally {
            tearDown();
        }
    }

    // Verifica integrita' del file
    @Test
    public void testIntegritaFile() throws Exception {
        setUp();
        try {
            repository.salvaTutti(Arrays.asList(docente1, docente2));

            byte[] prima = Files.readAllBytes(file);

            repository.caricaTutti();

            byte[] dopo = Files.readAllBytes(file);

            assertArrayEquals(prima, dopo);
        } finally {
            tearDown();
        }
    }
}