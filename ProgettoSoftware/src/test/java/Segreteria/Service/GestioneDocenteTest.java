package Segreteria.Service;

import Segreteria.Model.Docente;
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
 * Suite di test completa (100% statement/branch coverage) per la classe GestioneDocente.
 * Esegue il backup e il ripristino automatico di eventuali dati reali presenti in
 * {@code src/main/resources/Docenti.bin} per garantire l'isolamento dei test.
 *
 * @author Segreteria
 */
public class GestioneDocenteTest {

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
        // Garantisce l'esistenza della directory padre per FileDocenti.salvaTutti()
        if (PATH_DOCENTI.getParent() != null) {
            Files.createDirectories(PATH_DOCENTI.getParent());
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

    // --- COSTRUTTORE E CARICA ---
    //T3.2.1
    @Test
    public void testCostruttoreConArchivioVuoto() {
        GestioneDocente gestione = new GestioneDocente();
        assertNotNull(gestione.getTutti());
        assertTrue(gestione.getTutti().isEmpty());
    }
    //T3.2.2
    @Test
    public void testCaricaConElementiValidiENullInRepository() throws IOException {
        // Prepara Docenti.bin con istanze valide e un elemento null per coprire "if (d != null)"
        Docente d1 = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PATH_DOCENTI.toFile()))) {
            oos.writeObject(Arrays.asList(d1, null, d2));
        }

        GestioneDocente gestione = new GestioneDocente();
        List<Docente> caricati = gestione.getTutti();

        assertEquals(2, caricati.size());
        // getTutti() ordina per cognome, nome, email (Bianchi prima di Rossi)
        assertEquals(d2, caricati.get(0));
        assertEquals(d1, caricati.get(1));
    }
    //T3.2.3
    @Test
    public void testCaricaQuandoRepositoryRestituisceNull() throws IOException {
        // File corrotto -> FileDocenti.caricaTutti() restituisce null -> copre ramo false di "if (caricate != null)"
        Files.write(PATH_DOCENTI, "dati-binari-corrotti".getBytes(StandardCharsets.UTF_8));

        GestioneDocente gestione = new GestioneDocente();
        assertTrue(gestione.getTutti().isEmpty());
    }

    // --- VALIDA E STANDARDIZZA ---
    
    //T3.2.4
    @Test
    public void testValidaEStandardizzaValidoENonAlteraArchivio() {
        GestioneDocente gestione = new GestioneDocente();

        // Nota l'ordine dei parametri: (nome, cognome, email)
        Docente d1 = gestione.validaEStandardizza("  mArIo  ", "  rOsSi  ", "  MARIO.ROSSI@UNISA.IT  ");
        assertNotNull(d1);
        assertEquals("Mario", d1.getNome());
        assertEquals("Rossi", d1.getCognome());
        assertEquals("mario.rossi@unisa.it", d1.getEmail());

        // Caso limite: nome e cognome di un solo carattere
        Docente d2 = gestione.validaEStandardizza("a", "b", "a.b@unisa.it");
        assertEquals("A", d2.getNome());
        assertEquals("B", d2.getCognome());

        // Non deve aver inserito i docenti in archivio né creato Docenti.bin
        assertTrue(gestione.getTutti().isEmpty());
        assertFalse(Files.exists(PATH_DOCENTI));
    }
    //T3.2.5
    @Test
    public void testValidaEStandardizzaParametriNonValidi() {
        GestioneDocente gestione = new GestioneDocente();

        assertThrows(IllegalArgumentException.class,
                () -> gestione.validaEStandardizza(null, "Rossi", "mario.rossi@unisa.it"));
        assertThrows(IllegalArgumentException.class,
                () -> gestione.validaEStandardizza("Mario", "", "mario.rossi@unisa.it"));
        assertThrows(IllegalArgumentException.class,
                () -> gestione.validaEStandardizza("Mario", "Rossi", "email-non-valida"));
    }

    // --- AGGIUNGI ---
    
    //T3.2.6
    @Test
    public void testAggiungiTuttiIRami() {
        GestioneDocente gestione = new GestioneDocente();

        // Ramo 1: elemento == null
        assertFalse(gestione.aggiungi(null));
        assertTrue(gestione.getTutti().isEmpty());

        // Ramo 2: inserimento valido con capitalizzazione e persistenza su disco
        Docente nuovo = new Docente("MARIO.ROSSI@UNISA.IT", "gIaNlUcA", "dE lUcA");
        assertTrue(gestione.aggiungi(nuovo));

        assertEquals("Gianluca", nuovo.getNome());
        assertEquals("De luca", nuovo.getCognome());
        assertEquals("mario.rossi@unisa.it", nuovo.getEmail());
        assertEquals(1, gestione.getTutti().size());

        // Verifica persistenza tramite ricaricamento da disco
        GestioneDocente gestioneRicaricata = new GestioneDocente();
        Docente persistito = gestioneRicaricata.getPerEmail("mario.rossi@unisa.it");
        assertNotNull(persistito);
        assertEquals("Gianluca", persistito.getNome());
        assertEquals("De luca", persistito.getCognome());

        // Ramo 3: e-mail duplicata (docenti.containsKey(elemento.getEmail()) == true)
        Docente duplicato = new Docente("mario.rossi@unisa.it", "Altro", "Docente");
        assertFalse(gestione.aggiungi(duplicato));
        assertEquals(1, gestione.getTutti().size());
        assertEquals("Gianluca", gestione.getPerEmail("mario.rossi@unisa.it").getNome());
    }

    // --- MODIFICA ---
    
    //T3.2.7
    @Test
    public void testModificaTuttiIRami() {
        GestioneDocente gestione = new GestioneDocente();
        Docente originale = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        gestione.aggiungi(originale);

        // Ramo 1: elemento == null
        assertFalse(gestione.modifica(null));

        // Ramo 2: elemento.getEmail() == null (tramite stub che aggira l'invariante di Docente)
        Docente stubEmailNull = new Docente("stub@unisa.it", "Nome", "Cognome") {
            @Override
            public String getEmail() {
                return null;
            }
        };
        assertFalse(gestione.modifica(stubEmailNull));

        // Ramo 3: docente non presente in archivio (esistente == null)
        Docente inesistente = new Docente("sconosciuto@unisa.it", "Luca", "Neri");
        assertFalse(gestione.modifica(inesistente));

        // Ramo 4: esistente != elemento (nuova istanza con stessa e-mail e nuovi dati anagrafici)
        Docente aggiornato = new Docente("MARIO.ROSSI@UNISA.IT", "mArIo aLbErTo", "bIaNcHi");
        assertTrue(gestione.modifica(aggiornato));

        Docente inMemoria = gestione.getPerEmail("mario.rossi@unisa.it");
        assertSame(originale, inMemoria);
        assertEquals("Mario alberto", inMemoria.getNome());
        assertEquals("Bianchi", inMemoria.getCognome());

        // Ramo 5: esistente == elemento (modifica diretta sulla stessa istanza già in mappa)
        inMemoria.setNome("gIuSePpE");
        inMemoria.setCognome("vErDi");
        assertTrue(gestione.modifica(inMemoria));
        assertEquals("Giuseppe", inMemoria.getNome());
        assertEquals("Verdi", inMemoria.getCognome());

        // Verifica persistenza su file dell'ultimo aggiornamento
        GestioneDocente gestioneRicaricata = new GestioneDocente();
        Docente persistito = gestioneRicaricata.getPerEmail("mario.rossi@unisa.it");
        assertNotNull(persistito);
        assertEquals("Giuseppe", persistito.getNome());
        assertEquals("Verdi", persistito.getCognome());
    }

    // --- RIMUOVI ---
    
    //T3.2.8
    @Test
    public void testRimuoviTuttiIRami() {
        GestioneDocente gestione = new GestioneDocente();
        gestione.aggiungi(new Docente("mario.rossi@unisa.it", "Mario", "Rossi"));

        // Ramo 1: email nulla o vuota/blank
        assertFalse(gestione.rimuovi(null));
        assertFalse(gestione.rimuovi(""));
        assertFalse(gestione.rimuovi("   \t  "));

        // Ramo 2: email non presente in archivio (rimosso == null)
        assertFalse(gestione.rimuovi("inesistente@unisa.it"));
        assertEquals(1, gestione.getTutti().size());

        // Ramo 3: rimozione valida con normalizzazione (spazi e maiuscole)
        assertTrue(gestione.rimuovi("  MARIO.ROSSI@UNISA.IT  "));
        assertTrue(gestione.getTutti().isEmpty());

        // Verifica persistenza della rimozione su file
        GestioneDocente gestioneRicaricata = new GestioneDocente();
        assertTrue(gestioneRicaricata.getTutti().isEmpty());
    }

    // --- GET TUTTI, ESISTE EMAIL, GET PER EMAIL ---
    
    //T3.2.9
    @Test
    public void testGetTuttiOrdinamentoPerCognomeNomeECopiaDifensiva() {
        GestioneDocente gestione = new GestioneDocente();
        Docente dVerdi = new Docente("a.verdi@unisa.it", "Alberto", "Verdi");
        Docente dRossiMario = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente dRossiAnna = new Docente("z.rossi@unisa.it", "Anna", "Rossi");

        gestione.aggiungi(dVerdi);
        gestione.aggiungi(dRossiMario);
        gestione.aggiungi(dRossiAnna);

        List<Docente> lista = gestione.getTutti();
        assertEquals(3, lista.size());
        // Ordinamento naturale di Docente: Rossi Anna -> Rossi Mario -> Verdi Alberto
        assertEquals(dRossiAnna, lista.get(0));
        assertEquals(dRossiMario, lista.get(1));
        assertEquals(dVerdi, lista.get(2));

        // La modifica della lista restituita non altera l'archivio interno
        lista.clear();
        assertEquals(3, gestione.getTutti().size());
    }
    
    //T3.2.10
    @Test
    public void testEsisteEmailTuttiIRami() {
        GestioneDocente gestione = new GestioneDocente();
        gestione.aggiungi(new Docente("mario.rossi@unisa.it", "Mario", "Rossi"));

        assertFalse(gestione.esisteEmail(null));
        assertFalse(gestione.esisteEmail(""));
        assertFalse(gestione.esisteEmail("   "));

        assertTrue(gestione.esisteEmail("mario.rossi@unisa.it"));
        assertTrue(gestione.esisteEmail("  MARIO.ROSSI@UNISA.IT  "));
        assertFalse(gestione.esisteEmail("altro@unisa.it"));
    }

    //T3.2.11
    @Test
    public void testGetPerEmailTuttiIRami() {
        GestioneDocente gestione = new GestioneDocente();
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        gestione.aggiungi(docente);

        assertNull(gestione.getPerEmail(null));
        assertNull(gestione.getPerEmail(""));
        assertNull(gestione.getPerEmail("   "));

        assertEquals(docente, gestione.getPerEmail("mario.rossi@unisa.it"));
        assertEquals(docente, gestione.getPerEmail("  MARIO.ROSSI@UNISA.IT  "));
        assertNull(gestione.getPerEmail("altro@unisa.it"));
    }
}