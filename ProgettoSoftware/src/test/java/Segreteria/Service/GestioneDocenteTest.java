package Segreteria.Service;

import Segreteria.Model.Docente;
import Segreteria.Repository.FileDocenti;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

public class GestioneDocenteTest {

    private GestioneDocente gestione;
    private Docente docente1;
    private Docente docente2;

    private final Path file = Paths.get(
            "src", "main", "resources", "Docenti.bin");

    // Inizializzazione e ripristino dei dati
    private void eseguiTest(Executable test) throws Throwable {

        byte[] backup = Files.exists(file)
                ? Files.readAllBytes(file) : null;

        Files.createDirectories(file.getParent());
        Files.deleteIfExists(file);

        try {
            gestione = new GestioneDocente();

            docente1 = new Docente(
                    "mario.rossi@unisa.it", "Mario", "Rossi");

            docente2 = new Docente(
                    "anna.bianchi@unisa.it", "Anna", "Bianchi");

            test.execute();

        } finally {
            if (backup != null) {
                Files.write(file, backup);
            } else {
                Files.deleteIfExists(file);
            }
        }
    }

    // GD01 - Costruttore
    @Test
    public void testCostruttore() throws Throwable {
        eseguiTest(() -> {
            assertNotNull(gestione);
            assertTrue(gestione.getTutti().isEmpty());
        });
    }

    // GD02 - Validazione e standardizzazione
    @Test
    public void testValidaEStandardizza() throws Throwable {
        eseguiTest(() -> {
            Docente d = gestione.validaEStandardizza(
                    "mARIO", "rOSSI", "MARIO.ROSSI@UNISA.IT");

            assertEquals("Mario", d.getNome());
            assertEquals("Rossi", d.getCognome());
            assertEquals("mario.rossi@unisa.it", d.getEmail());

            assertThrows(IllegalArgumentException.class, () -> {
                gestione.validaEStandardizza("Mario", "Rossi", "");
            });
        });
    }

    // GD03 - Inserimento e controllo duplicati
    @Test
    public void testAggiungi() throws Throwable {
        eseguiTest(() -> {
            assertTrue(gestione.aggiungi(docente1));
            assertFalse(gestione.aggiungi(docente1));
            assertFalse(gestione.aggiungi(null));
            assertEquals(1, gestione.getTutti().size());
        });
    }

    // GD04 - Modifica docente
    @Test
    public void testModifica() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(docente1);

            Docente modificato = new Docente(
                    docente1.getEmail(), "Giuseppe", "Verdi");

            assertTrue(gestione.modifica(modificato));
            assertEquals("Giuseppe", docente1.getNome());
            assertEquals("Verdi", docente1.getCognome());

            assertFalse(gestione.modifica(docente2));
        });
    }

    // GD05 - Rimozione docente
    @Test
    public void testRimuovi() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(docente1);

            assertTrue(gestione.rimuovi(docente1.getEmail()));
            assertFalse(gestione.rimuovi(docente1.getEmail()));
            assertTrue(gestione.getTutti().isEmpty());
        });
    }

    // GD06 - Visualizzazione e ordinamento
    @Test
    public void testGetTutti() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(docente1);
            gestione.aggiungi(docente2);

            List<Docente> lista = gestione.getTutti();

            assertEquals(2, lista.size());
            assertEquals(docente2, lista.get(0));
            assertEquals(docente1, lista.get(1));
        });
    }

    // GD07 - Verifica esistenza email
    @Test
    public void testEsisteEmail() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(docente1);

            assertTrue(gestione.esisteEmail(
                    "  MARIO.ROSSI@UNISA.IT  "));

            assertFalse(gestione.esisteEmail(docente2.getEmail()));
            assertFalse(gestione.esisteEmail(null));
        });
    }

    // GD08 - Ricerca docente per email
    @Test
    public void testGetPerEmail() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(docente1);

            assertSame(docente1,
                    gestione.getPerEmail(docente1.getEmail()));

            assertNull(gestione.getPerEmail(docente2.getEmail()));
            assertNull(gestione.getPerEmail(null));
        });
    }

    // GD09 - Salvataggio dei docenti
    @Test
    public void testSalva() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(docente1);

            Files.deleteIfExists(file);
            gestione.salva();

            FileDocenti repository = new FileDocenti();

            assertTrue(Files.exists(file));
            assertEquals(1, repository.caricaTutti().size());
            assertEquals(docente1.getEmail(),
                    repository.caricaTutti().get(0).getEmail());
        });
    }

    // GD10 - Caricamento dei docenti
    @Test
    public void testCarica() throws Throwable {
        eseguiTest(() -> {
            FileDocenti repository = new FileDocenti();

            repository.salvaTutti(
                    Arrays.asList(docente1, docente2));

            gestione.carica();

            assertEquals(2, gestione.getTutti().size());
            assertTrue(gestione.esisteEmail(docente1.getEmail()));
            assertTrue(gestione.esisteEmail(docente2.getEmail()));
        });
    }
}