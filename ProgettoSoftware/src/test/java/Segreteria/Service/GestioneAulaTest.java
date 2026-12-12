package Segreteria.Service;

import Segreteria.Model.Aula;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test completa (100% statement/branch coverage) per la classe GestioneAula.
 * Esegue il backup e il ripristino automatico di eventuali dati reali presenti in
 * {@code src/main/resources/Aule.bin} per garantire l'isolamento dei test.
 *
 * @author Segreteria
 */
public class GestioneAulaTest {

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

    // --- COSTRUTTORE E CARICA ---

    //T3.1.1
    @Test
    public void testCostruttoreConArchivioVuoto() {
        GestioneAula gestione = new GestioneAula();
        assertNotNull(gestione.getTutti());
        assertTrue(gestione.getTutti().isEmpty());
    }

    //T3.1.2
    @Test
    public void testCaricaConElementiValidiENullInRepository() throws IOException {
        // Prepara un file Aule.bin contenente sia aule valide sia un elemento null
        // per coprire entrambi i rami di "if (a != null)" in carica()
        Files.createDirectories(PATH_AULE.getParent());
        Aula a1 = new Aula("AUL-00000001", "AULA 1", "EDIFICIO A", "PIANO 1", 40);
        Aula a2 = new Aula("AUL-00000002", "AULA 2", "EDIFICIO B", "PIANO 2", 80);

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PATH_AULE.toFile()))) {
            oos.writeObject(Arrays.asList(a1, null, a2));
        }

        GestioneAula gestione = new GestioneAula();
        List<Aula> caricate = gestione.getTutti();

        assertEquals(2, caricate.size());
        assertEquals(a1, caricate.get(0));
        assertEquals(a2, caricate.get(1));
    }

    //T3.1.3
    @Test
    public void testCaricaQuandoRepositoryRestituisceNull() throws IOException {
        // Un file corrotto fa restituire null a FileAule.caricaTutti(),
        // coprendo il ramo false di "if (caricate != null)" in carica()
        Files.createDirectories(PATH_AULE.getParent());
        Files.write(PATH_AULE, "dati-corrotti".getBytes(StandardCharsets.UTF_8));

        GestioneAula gestione = new GestioneAula();
        assertTrue(gestione.getTutti().isEmpty());
    }

    // --- VALIDA E STANDARDIZZA ---

    //T3.1.4
    @Test
    public void testValidaEStandardizzaValidoENonAlteraArchivio() {
        GestioneAula gestione = new GestioneAula();

        Aula aula = gestione.validaEStandardizza("  aula magna  ", "  edificio centrale  ", "  piano terra  ", 250);

        assertNotNull(aula);
        assertTrue(aula.getCodice().matches("^AUL-[0-9A-F]{8}$"));
        assertEquals("AULA MAGNA", aula.getNome());
        assertEquals("EDIFICIO CENTRALE", aula.getEdificio());
        assertEquals("PIANO TERRA", aula.getPiano());
        assertEquals(250, aula.getCapienza());

        // Non deve aver inserito l'aula in archivio né creato il file
        assertTrue(gestione.getTutti().isEmpty());
        assertFalse(Files.exists(PATH_AULE));
    }

    //T3.1.5
    @Test
    public void testValidaEStandardizzaParametriNonValidi() {
        GestioneAula gestione = new GestioneAula();

        assertThrows(IllegalArgumentException.class,
                () -> gestione.validaEStandardizza(null, "Edificio A", "Piano 1", 30));
        assertThrows(IllegalArgumentException.class,
                () -> gestione.validaEStandardizza("Aula 1", "", "Piano 1", 30));
        assertThrows(IllegalArgumentException.class,
                () -> gestione.validaEStandardizza("Aula 1", "Edificio A", "   ", 30));
        assertThrows(IllegalArgumentException.class,
                () -> gestione.validaEStandardizza("Aula 1", "Edificio A", "Piano 1", 0));
    }

    // --- AGGIUNGI ---

    //T3.1.6
    @Test
    public void testAggiungiTuttiIRami() {
        GestioneAula gestione = new GestioneAula();

        // Ramo 1: elemento == null
        assertFalse(gestione.aggiungi(null));
        assertTrue(gestione.getTutti().isEmpty());

        // Ramo 2: inserimento valido con standardizzazione e persistenza su file
        Aula nuova = new Aula("aul-00000001", "aula 101", "edificio a", "piano 1", 50);
        assertTrue(gestione.aggiungi(nuova));

        // Verifica standardizzazione in maiuscolo sull'oggetto inserito
        assertEquals("AULA 101", nuova.getNome());
        assertEquals("EDIFICIO A", nuova.getEdificio());
        assertEquals("PIANO 1", nuova.getPiano());
        assertEquals(1, gestione.getTutti().size());

        // Verifica persistenza tramite nuova istanza del servizio
        GestioneAula gestioneRicaricata = new GestioneAula();
        Aula persistita = gestioneRicaricata.getPerCodice("AUL-00000001");
        assertNotNull(persistita);
        assertEquals("AULA 101", persistita.getNome());

        // Ramo 3: codice duplicato (aule.containsKey(elemento.getCodice()) == true)
        Aula duplicata = new Aula("AUL-00000001", "Altra Aula", "Edificio Z", "Piano 9", 99);
        assertFalse(gestione.aggiungi(duplicata));
        assertEquals(1, gestione.getTutti().size());
        assertEquals("AULA 101", gestione.getPerCodice("AUL-00000001").getNome());
    }

    // --- MODIFICA ---

    //T3.1.7
    @Test
    public void testModificaTuttiIRami() {
        GestioneAula gestione = new GestioneAula();
        Aula originale = new Aula("AUL-00000001", "Aula Vecchia", "Edificio A", "Piano 1", 30);
        gestione.aggiungi(originale);

        // Ramo 1: elemento == null
        assertFalse(gestione.modifica(null));

        // Ramo 2: codice inesistente in archivio (esistente == null)
        Aula inesistente = new Aula("AUL-99999999", "Aula Fantasma", "Edificio X", "Piano 0", 20);
        assertFalse(gestione.modifica(inesistente));

        // Ramo 3: modifica valida su aula esistente
        Aula aggiornata = new Aula("aul-00000001", "aula nuova", "edificio b", "piano 3", 120);
        assertTrue(gestione.modifica(aggiornata));

        // Verifica aggiornamento in memoria (sulla stessa istanza registrata)
        Aula inMemoria = gestione.getPerCodice("AUL-00000001");
        assertSame(originale, inMemoria);
        assertEquals("AULA NUOVA", inMemoria.getNome());
        assertEquals("EDIFICIO B", inMemoria.getEdificio());
        assertEquals("PIANO 3", inMemoria.getPiano());
        assertEquals(120, inMemoria.getCapienza());

        // Verifica persistenza su file
        GestioneAula gestioneRicaricata = new GestioneAula();
        Aula persistita = gestioneRicaricata.getPerCodice("AUL-00000001");
        assertNotNull(persistita);
        assertEquals("AULA NUOVA", persistita.getNome());
        assertEquals(120, persistita.getCapienza());
    }

    // --- RIMUOVI ---

    //T3.1.8
    @Test
    public void testRimuoviTuttiIRami() {
        GestioneAula gestione = new GestioneAula();
        gestione.aggiungi(new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 40));

        // Ramo 1: id nullo o vuoto/blank
        assertFalse(gestione.rimuovi(null));
        assertFalse(gestione.rimuovi(""));
        assertFalse(gestione.rimuovi("   \t  "));

        // Ramo 2: codice non presente in archivio (rimossa == null)
        assertFalse(gestione.rimuovi("AUL-99999999"));
        assertEquals(1, gestione.getTutti().size());

        // Ramo 3: rimozione valida con normalizzazione (spazi e minuscole)
        assertTrue(gestione.rimuovi("  aul-00000001  "));
        assertTrue(gestione.getTutti().isEmpty());

        // Verifica persistenza della rimozione su file
        GestioneAula gestioneRicaricata = new GestioneAula();
        assertTrue(gestioneRicaricata.getTutti().isEmpty());
    }

    // --- GET TUTTI, ESISTE CODICE, GET PER CODICE ---

    //T3.1.9
    @Test
    public void testGetTuttiOrdinamentoECopiaDifensiva() {
        GestioneAula gestione = new GestioneAula();
        Aula a2 = new Aula("AUL-00000002", "Aula B", "Edificio A", "Piano 1", 30);
        Aula a1 = new Aula("AUL-00000001", "Aula A", "Edificio A", "Piano 1", 30);

        gestione.aggiungi(a2);
        gestione.aggiungi(a1);

        List<Aula> lista = gestione.getTutti();
        assertEquals(2, lista.size());
        // TreeMap mantiene l'ordinamento naturale per codice
        assertEquals("AUL-00000001", lista.get(0).getCodice());
        assertEquals("AUL-00000002", lista.get(1).getCodice());

        // La modifica della lista restituita non deve alterare l'archivio interno
        lista.clear();
        assertEquals(2, gestione.getTutti().size());
    }

    //T3.1.10
    @Test
    public void testEsisteCodiceTuttiIRami() {
        GestioneAula gestione = new GestioneAula();
        gestione.aggiungi(new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 40));

        // Rami null / empty / blank
        assertFalse(gestione.esisteCodice(null));
        assertFalse(gestione.esisteCodice(""));
        assertFalse(gestione.esisteCodice("   "));

        // Codice presente (case-insensitive e con spazi) e codice assente
        assertTrue(gestione.esisteCodice("AUL-00000001"));
        assertTrue(gestione.esisteCodice("  aul-00000001  "));
        assertFalse(gestione.esisteCodice("AUL-00000002"));
    }

    //T3.1.11
    @Test
    public void testGetPerCodiceTuttiIRami() {
        GestioneAula gestione = new GestioneAula();
        Aula aula = new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 40);
        gestione.aggiungi(aula);

        // Rami null / empty / blank
        assertNull(gestione.getPerCodice(null));
        assertNull(gestione.getPerCodice(""));
        assertNull(gestione.getPerCodice("   "));

        // Codice presente (case-insensitive e con spazi) e codice assente
        assertEquals(aula, gestione.getPerCodice("AUL-00000001"));
        assertEquals(aula, gestione.getPerCodice("  aul-00000001  "));
        assertNull(gestione.getPerCodice("AUL-00000002"));
    }
}