package Segreteria.Service;

import Segreteria.Model.Aula;
import Segreteria.Repository.FileAule;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

public class GestioneAulaTest {

    private GestioneAula gestione;
    private Aula aula1;
    private Aula aula2;

    private final Path file = Paths.get(
            "src", "main", "resources", "Aule.bin");

    // Inizializzazione e ripristino dei dati
    private void eseguiTest(Executable test) throws Throwable {

        byte[] backup = Files.exists(file)
                ? Files.readAllBytes(file) : null;

        Files.createDirectories(file.getParent());
        Files.deleteIfExists(file);

        try {
            gestione = new GestioneAula();

            aula1 = new Aula("AUL-001", "Aula 1", "F1", "1", 100);
            aula2 = new Aula("AUL-002", "Aula 2", "F2", "2", 150);

            test.execute();

        } finally {
            if (backup != null) {
                Files.write(file, backup);
            } else {
                Files.deleteIfExists(file);
            }
        }
    }

    // GA01 - Costruttore
    @Test
    public void testCostruttore() throws Throwable {
        eseguiTest(() -> {
            assertNotNull(gestione);
            assertTrue(gestione.getTutti().isEmpty());
        });
    }

    // GA02 - Validazione e standardizzazione
    @Test
    public void testValidaEStandardizza() throws Throwable {
        eseguiTest(() -> {
            Aula a = gestione.validaEStandardizza(
                    "aula 1", "f1", "terra", 100);

            assertEquals("AULA 1", a.getNome());
            assertEquals("F1", a.getEdificio());
            assertEquals("TERRA", a.getPiano());
            assertEquals(100, a.getCapienza());

            assertThrows(IllegalArgumentException.class, () -> {
                gestione.validaEStandardizza(
                        "Aula 1", "F1", "1", 0);
            });
        });
    }

    // GA03 - Inserimento e controllo duplicati
    @Test
    public void testAggiungi() throws Throwable {
        eseguiTest(() -> {
            assertTrue(gestione.aggiungi(aula1));
            assertFalse(gestione.aggiungi(aula1));
            assertFalse(gestione.aggiungi(null));
            assertEquals(1, gestione.getTutti().size());
        });
    }

    // GA04 - Modifica aula
    @Test
    public void testModifica() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(aula1);

            Aula modificata = new Aula(
                    aula1.getCodice(), "Aula nuova", "F3", "2", 200);

            assertTrue(gestione.modifica(modificata));

            assertEquals("AULA NUOVA", aula1.getNome());
            assertEquals("F3", aula1.getEdificio());
            assertEquals("2", aula1.getPiano());
            assertEquals(200, aula1.getCapienza());

            assertFalse(gestione.modifica(aula2));
        });
    }

    // GA05 - Rimozione aula
    @Test
    public void testRimuovi() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(aula1);

            assertTrue(gestione.rimuovi(aula1.getCodice()));
            assertFalse(gestione.rimuovi(aula1.getCodice()));
            assertTrue(gestione.getTutti().isEmpty());
        });
    }

    // GA06 - Visualizzazione e ordinamento
    @Test
    public void testGetTutti() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(aula2);
            gestione.aggiungi(aula1);

            List<Aula> lista = gestione.getTutti();

            assertEquals(2, lista.size());
            assertEquals(aula1, lista.get(0));
            assertEquals(aula2, lista.get(1));
        });
    }

    // GA07 - Verifica esistenza codice
    @Test
    public void testEsisteCodice() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(aula1);

            assertTrue(gestione.esisteCodice(
                    "  " + aula1.getCodice().toLowerCase() + "  "));

            assertFalse(gestione.esisteCodice(aula2.getCodice()));
            assertFalse(gestione.esisteCodice(null));
        });
    }

    // GA08 - Ricerca aula per codice
    @Test
    public void testGetPerCodice() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(aula1);

            assertSame(aula1,
                    gestione.getPerCodice(aula1.getCodice()));

            assertNull(gestione.getPerCodice(aula2.getCodice()));
            assertNull(gestione.getPerCodice(null));
        });
    }

    // GA09 - Salvataggio delle aule
    @Test
    public void testSalva() throws Throwable {
        eseguiTest(() -> {
            gestione.aggiungi(aula1);

            Files.deleteIfExists(file);
            gestione.salva();

            FileAule repository = new FileAule();

            assertTrue(Files.exists(file));
            assertEquals(1, repository.caricaTutti().size());
            assertEquals(aula1.getCodice(),
                    repository.caricaTutti().get(0).getCodice());
        });
    }

    // GA10 - Caricamento delle aule
    @Test
    public void testCarica() throws Throwable {
        eseguiTest(() -> {
            FileAule repository = new FileAule();

            repository.salvaTutti(Arrays.asList(aula1, aula2));

            gestione.carica();

            assertEquals(2, gestione.getTutti().size());
            assertTrue(gestione.esisteCodice(aula1.getCodice()));
            assertTrue(gestione.esisteCodice(aula2.getCodice()));
        });
    }
}