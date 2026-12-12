package Segreteria.Service;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import Segreteria.Repository.Repository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test completa (100% statement/branch coverage) per la classe GestionePrenotazione.
 * Utilizza un repository stub in memoria e un {@link Clock} fisso per test deterministici,
 * proteggendo inoltre eventuali file reali in {@code src/main/resources/Prenotazioni.csv}
 * durante il test del costruttore predefinito.
 *
 * @author Segreteria
 */
public class GestionePrenotazioneTest {

    private static final Path PATH_PRENOTAZIONI = Paths.get("src", "main", "resources", "Prenotazioni.csv");
    private static final ZoneId ZONA = ZoneId.of("Europe/Rome");

    // Lunedì 5 Ottobre 2026 ore 10:00 come istante fisso di riferimento del Clock
    private static final LocalDate LUNEDI_BASE = LocalDate.of(2026, 10, 5);
    private static final LocalDateTime ADESSO_FISSO = LocalDateTime.of(LUNEDI_BASE, LocalTime.of(10, 0));
    private static final Clock CLOCK_FISSO = Clock.fixed(ADESSO_FISSO.atZone(ZONA).toInstant(), ZONA);

    private byte[] backupOriginale;
    private boolean fileEsistevaPrima;

    /**
     * Repository stub in memoria che consente di ispezionare le chiamate a salvaTutti()
     * e simulare dati caricati o valori nulli.
     */
    private static class StubRepositoryPrenotazioni implements Repository<Prenotazione> {
        private List<Prenotazione> datiIniziali;
        private List<Prenotazione> ultimoSalvataggio;
        private int conteggioSalvataggi = 0;

        public StubRepositoryPrenotazioni(List<Prenotazione> datiIniziali) {
            this.datiIniziali = datiIniziali;
        }

        @Override
        public List<Prenotazione> caricaTutti() {
            return datiIniziali == null ? null : new ArrayList<>(datiIniziali);
        }

        @Override
        public void salvaTutti(List<Prenotazione> elementi) {
            conteggioSalvataggi++;
            ultimoSalvataggio = elementi == null ? null : new ArrayList<>(elementi);
            datiIniziali = ultimoSalvataggio;
        }

        public int getConteggioSalvataggi() {
            return conteggioSalvataggi;
        }

        public List<Prenotazione> getUltimoSalvataggio() {
            return ultimoSalvataggio;
        }
    }

    @BeforeEach
    public void setUp() throws IOException {
        if (Files.exists(PATH_PRENOTAZIONI) && Files.isRegularFile(PATH_PRENOTAZIONI)) {
            fileEsistevaPrima = true;
            backupOriginale = Files.readAllBytes(PATH_PRENOTAZIONI);
            Files.delete(PATH_PRENOTAZIONI);
        } else {
            fileEsistevaPrima = false;
            backupOriginale = null;
            eliminaSeEsiste(PATH_PRENOTAZIONI.toFile());
        }
    }

    @AfterEach
    public void tearDown() throws IOException {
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

    private Docente docente1() {
        return new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    private Docente docente2() {
        return new Docente("luigi.verdi@unisa.it", "Luigi", "Verdi");
    }

    private Aula aula1() {
        return new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 50);
    }

    private Aula aula2() {
        return new Aula("AUL-00000002", "Aula Magna", "Edificio B", "Piano Terra", 200);
    }

    private GestionePrenotazione nuovoGestoreVuoto(StubRepositoryPrenotazioni repo) {
        return new GestionePrenotazione(repo, CLOCK_FISSO);
    }

    // --- COSTRUTTORI E CARICA ---

    //T3.3.1
    @Test
    public void testCostruttoreConFunzioniDiRisoluzione() {
        // Parametri nulli propagano IllegalArgumentException da RepositoryFactory
        assertThrows(IllegalArgumentException.class,
                () -> new GestionePrenotazione(null, codice -> null));
        assertThrows(IllegalArgumentException.class,
                () -> new GestionePrenotazione(email -> null, null));

        // Parametri validi inizializzano correttamente il gestore
        GestionePrenotazione gp = new GestionePrenotazione(email -> null, codice -> null);
        assertNotNull(gp.getTutti());
        assertTrue(gp.getTutti().isEmpty());
    }

    //T3.3.2
    @Test
    public void testCostruttoreConRepositoryEClockNulli() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());

        assertThrows(IllegalArgumentException.class, () -> new GestionePrenotazione(null, CLOCK_FISSO));
        assertThrows(IllegalArgumentException.class, () -> new GestionePrenotazione(repo, null));
        assertThrows(IllegalArgumentException.class, () -> new GestionePrenotazione((Repository<Prenotazione>) null, null));
    }

    //T3.3.3
    @Test
    public void testCaricaTuttiIRami() {
        // 1. Repository restituisce null -> ramo false di "if (caricate != null)"
        StubRepositoryPrenotazioni repoNull = new StubRepositoryPrenotazioni(null);
        GestionePrenotazione gpNull = new GestionePrenotazione(repoNull, CLOCK_FISSO);
        assertTrue(gpNull.getTutti().isEmpty());

        // 2. Repository contiene: elemento nullo, stub con codice nullo, stub con codice blank, e elemento valido
        Prenotazione valida = new Prenotazione("pre-00000001", "Lezione", "Analisi I",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false);

        Prenotazione stubCodiceNull = new Prenotazione("PRE-TMP1", "Lezione", "Tmp",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(12, 0), false) {
            @Override
            public String getCodice() {
                return null;
            }
        };

        Prenotazione stubCodiceBlank = new Prenotazione("PRE-TMP2", "Lezione", "Tmp",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(12, 0), LocalTime.of(13, 0), false) {
            @Override
            public String getCodice() {
                return "   ";
            }
        };

        StubRepositoryPrenotazioni repoMisto = new StubRepositoryPrenotazioni(
                Arrays.asList(null, stubCodiceNull, stubCodiceBlank, valida)
        );
        GestionePrenotazione gpMisto = new GestionePrenotazione(repoMisto, CLOCK_FISSO);

        assertEquals(1, gpMisto.getTutti().size());
        assertEquals(valida, gpMisto.getPerCodice("PRE-00000001"));
    }

    // --- VALIDA E STANDARDIZZA ---

    //T3.3.4
    @Test
    public void testValidaEStandardizzaValidoENonAlteraArchivio() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        // Nota l'ordine parametri: (denominazione, tipoAttivita, docente, aula, data, inizio, fine, ricorrente)
        Prenotazione p = gp.validaEStandardizza(
                "  ingegneria del Software II  ",
                "  lEzIoNe  ",
                docente1(),
                aula1(),
                LUNEDI_BASE,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                true
        );

        assertNotNull(p);
        assertTrue(p.getCodice().matches("^PRE-[0-9A-F]{8}$"));
        // tipoAttivita: capitalizza (solo iniziale maiuscola, resto minuscolo)
        assertEquals("Lezione", p.getTipoAttivita());
        // denominazione: capitalizzaPrimaLettera (iniziale maiuscola, resto preservato)
        assertEquals("Ingegneria del Software II", p.getDenominazione());
        assertTrue(p.isRicorrente());

        // Verifica che né archivio né repository siano stati modificati
        assertTrue(gp.getTutti().isEmpty());
        assertEquals(0, repo.getConteggioSalvataggi());
    }

    //T3.3.5
    @Test
    public void testValidaEStandardizzaParametriNonValidi() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        // denominazione nulla / vuota / blank
        assertThrows(IllegalArgumentException.class,
                () -> gp.validaEStandardizza(null, "Lezione", docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.validaEStandardizza("", "Lezione", docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.validaEStandardizza("   ", "Lezione", docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        // tipoAttivita nulla / vuota / blank
        assertThrows(IllegalArgumentException.class,
                () -> gp.validaEStandardizza("Corso", null, docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.validaEStandardizza("Corso", "", docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.validaEStandardizza("Corso", "   ", docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        // Errori propagati da Prenotazione (es. intervallo orario non valido)
        assertThrows(IllegalArgumentException.class,
                () -> gp.validaEStandardizza("Corso", "Lezione", docente1(), aula1(), LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(9, 0), false));
    }

    // --- AGGIUNGI ---

    //T3.3.6
    @Test
    public void testAggiungiTuttiIRami() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        // Ramo 1: elemento == null
        assertFalse(gp.aggiungi(null));
        assertEquals(0, repo.getConteggioSalvataggi());

        // Ramo 2: codice vuoto (via stub)
        Prenotazione stubCodiceVuoto = new Prenotazione("PRE-TMP", "Lezione", "Corso",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false) {
            @Override
            public String getCodice() {
                return "   ";
            }
        };
        assertFalse(gp.aggiungi(stubCodiceVuoto));
        assertEquals(0, repo.getConteggioSalvataggi());

        // Ramo 3: inserimento valido
        Prenotazione p1 = new Prenotazione("PRE-00000001", "Lezione", "Analisi I",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false);
        assertTrue(gp.aggiungi(p1));
        assertEquals(1, gp.getTutti().size());
        assertEquals(1, repo.getConteggioSalvataggi());

        // Ramo 4: codice duplicato (anche con docente e aula diversi)
        Prenotazione codiceDuplicato = new Prenotazione("pre-00000001", "Esame", "Fisica",
                docente2(), aula2(), LUNEDI_BASE.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0), false);
        assertFalse(gp.aggiungi(codiceDuplicato));
        assertEquals(1, repo.getConteggioSalvataggi());

        // Ramo 5: docente occupato (!docenteLibero) - stesso docente1, aula2 diversa, fascia sovrapposta
        Prenotazione conflittoDocente = new Prenotazione("PRE-00000002", "Seminario", "Extra",
                docente1(), aula2(), LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(12, 0), false);
        assertFalse(gp.aggiungi(conflittoDocente));
        assertEquals(1, repo.getConteggioSalvataggi());

        // Ramo 6: docente libero ma aula occupata (!aulaLibera) - docente2 diverso, stessa aula1, fascia sovrapposta
        Prenotazione conflittoAula = new Prenotazione("PRE-00000003", "Lezione", "Algebra",
                docente2(), aula1(), LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(12, 0), false);
        assertFalse(gp.aggiungi(conflittoAula));
        assertEquals(1, repo.getConteggioSalvataggi());

        // Ramo 7: fascia adiacente su stesso docente e stessa aula -> consentita
        Prenotazione adiacente = new Prenotazione("PRE-00000004", "Lezione", "Analisi II",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(13, 0), false);
        assertTrue(gp.aggiungi(adiacente));
        assertEquals(2, gp.getTutti().size());
        assertEquals(2, repo.getConteggioSalvataggi());
    }

    // --- RIMUOVI, GET PER CODICE, GET TUTTI ---

    //T3.3.7
    @Test
    public void testRimuoviTuttiIRami() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        Prenotazione p1 = new Prenotazione("PRE-00000001", "Lezione", "Corso",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false);
        gp.aggiungi(p1);
        assertEquals(1, repo.getConteggioSalvataggi());

        // Ramo 1: id nullo / vuoto / blank
        assertFalse(gp.rimuovi(null));
        assertFalse(gp.rimuovi(""));
        assertFalse(gp.rimuovi("   "));
        assertEquals(1, repo.getConteggioSalvataggi());

        // Ramo 2: id non presente in archivio
        assertFalse(gp.rimuovi("PRE-99999999"));
        assertEquals(1, repo.getConteggioSalvataggi());

        // Ramo 3: rimozione valida con normalizzazione
        assertTrue(gp.rimuovi("  pre-00000001  "));
        assertTrue(gp.getTutti().isEmpty());
        assertEquals(2, repo.getConteggioSalvataggi());
    }

    //T3.3.8
    @Test
    public void testGetPerCodiceEGetTuttiOrdinamentoCronologico() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        Prenotazione pTardi = new Prenotazione("PRE-00000001", "Lezione", "Pomeriggio",
                docente1(), aula1(), LUNEDI_BASE.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0), false);
        Prenotazione pPresto = new Prenotazione("PRE-00000099", "Lezione", "Mattina",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false);

        gp.aggiungi(pTardi);
        gp.aggiungi(pPresto);

        // getPerCodice
        assertNull(gp.getPerCodice(null));
        assertNull(gp.getPerCodice(""));
        assertNull(gp.getPerCodice("   "));
        assertNull(gp.getPerCodice("PRE-INESISTENTE"));
        assertEquals(pPresto, gp.getPerCodice("  pre-00000099  "));

        // getTutti ordina cronologicamente (pPresto prima di pTardi nonostante codice maggiore)
        List<Prenotazione> tutte = gp.getTutti();
        assertEquals(2, tutte.size());
        assertEquals(pPresto, tutte.get(0));
        assertEquals(pTardi, tutte.get(1));

        // Copia difensiva
        tutte.clear();
        assertEquals(2, gp.getTutti().size());
    }

    // --- DISPONIBILITA DOCENTE E AULA ---

    //T3.3.9
    @Test
    public void testDocenteDisponibileTuttiIRami() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        gp.aggiungi(new Prenotazione("PRE-00000001", "Lezione", "Corso",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        // Validazione parametri
        assertThrows(IllegalArgumentException.class,
                () -> gp.docenteDisponibile(null, LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.docenteDisponibile("   ", LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.docenteDisponibile("mario.rossi@unisa.it", null, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.docenteDisponibile("mario.rossi@unisa.it", LUNEDI_BASE, null, LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.docenteDisponibile("mario.rossi@unisa.it", LUNEDI_BASE, LocalTime.of(9, 0), null, false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.docenteDisponibile("mario.rossi@unisa.it", LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(9, 0), false));

        // Altro docente nello stesso orario -> libero
        assertTrue(gp.docenteDisponibile("luigi.verdi@unisa.it", LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        // Stesso docente in orario diverso -> libero
        assertTrue(gp.docenteDisponibile("MARIO.ROSSI@UNISA.IT", LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(13, 0), false));

        // Stesso docente in orario sovrapposto -> occupato
        assertFalse(gp.docenteDisponibile("  MARIO.ROSSI@UNISA.IT  ", LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(12, 0), false));
    }

    //T3.3.10
    @Test
    public void testAulaDisponibileTuttiIRami() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        gp.aggiungi(new Prenotazione("PRE-00000001", "Lezione", "Corso",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        // Validazione parametri
        assertThrows(IllegalArgumentException.class,
                () -> gp.aulaDisponibile(null, LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.aulaDisponibile("   ", LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.aulaDisponibile("AUL-00000001", null, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.aulaDisponibile("AUL-00000001", LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(9, 0), false));

        // Altra aula nello stesso orario -> libera
        assertTrue(gp.aulaDisponibile("AUL-00000002", LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        // Stessa aula in orario diverso -> libera
        assertTrue(gp.aulaDisponibile("aul-00000001", LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(13, 0), false));

        // Stessa aula in orario sovrapposto -> occupata
        assertFalse(gp.aulaDisponibile("  aul-00000001  ", LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(12, 0), false));
    }

    //T3.3.11
    @Test
    public void testIsAulaDisponibileTuttiIRamiECorrispondeData() {
        // Prepara prenotazioni (singola, ricorrente, e stub con aula/data nulli) nel repository
        Prenotazione singola = new Prenotazione("PRE-00000001", "Lezione", "Singola",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false);
        Prenotazione ricorrente = new Prenotazione("PRE-00000002", "Lezione", "Ricorrente",
                docente2(), aula2(), LUNEDI_BASE, LocalTime.of(14, 0), LocalTime.of(16, 0), true);

        Prenotazione stubAulaNull = new Prenotazione("PRE-00000003", "Lezione", "StubAula",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(8, 0), LocalTime.of(9, 0), false) {
            @Override
            public Aula getAula() {
                return null;
            }
        };

        Prenotazione stubDataNull = new Prenotazione("PRE-00000004", "Lezione", "StubData",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(8, 0), LocalTime.of(9, 0), false) {
            @Override
            public LocalDate getData() {
                return null;
            }
        };

        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(
                Arrays.asList(singola, ricorrente, stubAulaNull, stubDataNull)
        );
        GestionePrenotazione gp = new GestionePrenotazione(repo, CLOCK_FISSO);

        // Parametri nulli -> false
        assertFalse(gp.isAulaDisponibile(null, LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        assertFalse(gp.isAulaDisponibile("AUL-00000001", null, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        assertFalse(gp.isAulaDisponibile("AUL-00000001", LUNEDI_BASE, null, LocalTime.of(11, 0)));
        assertFalse(gp.isAulaDisponibile("AUL-00000001", LUNEDI_BASE, LocalTime.of(9, 0), null));

        // Prenotazione singola su AUL-00000001:
        // - Stesso giorno, fascia sovrapposta -> false
        assertFalse(gp.isAulaDisponibile("AUL-00000001", LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        // - Stesso giorno, fasce adiacenti (non sovrapposte) -> true
        assertTrue(gp.isAulaDisponibile("AUL-00000001", LUNEDI_BASE, LocalTime.of(7, 0), LocalTime.of(9, 0)));
        assertTrue(gp.isAulaDisponibile("AUL-00000001", LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(13, 0)));
        // - Giorno diverso (anche 7 giorni dopo) -> true
        assertTrue(gp.isAulaDisponibile("AUL-00000001", LUNEDI_BASE.plusWeeks(1), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // Prenotazione ricorrente su AUL-00000002 (da LUNEDI_BASE 14:00-16:00):
        // - Lunedì precedente all'avvio -> true (libera)
        assertTrue(gp.isAulaDisponibile("AUL-00000002", LUNEDI_BASE.minusWeeks(1), LocalTime.of(14, 0), LocalTime.of(16, 0)));
        // - Martedì successivo (giorno settimana diverso) -> true (libera)
        assertTrue(gp.isAulaDisponibile("AUL-00000002", LUNEDI_BASE.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0)));
        // - Lunedì successivo, fascia sovrapposta -> false (occupata)
        assertFalse(gp.isAulaDisponibile("AUL-00000002", LUNEDI_BASE.plusWeeks(2), LocalTime.of(15, 0), LocalTime.of(17, 0)));
        // - Lunedì successivo, fascia non sovrapposta -> true (libera)
        assertTrue(gp.isAulaDisponibile("AUL-00000002", LUNEDI_BASE.plusWeeks(2), LocalTime.of(16, 0), LocalTime.of(18, 0)));
    }

    // --- FILTRA DOCENTI E AULE DISPONIBILI ---

    //T3.3.12
    @Test
    public void testFiltraDocentiDisponibili() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        Docente d1 = docente1();
        Docente d2 = docente2();
        gp.aggiungi(new Prenotazione("PRE-00000001", "Lezione", "Corso",
                d1, aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        assertThrows(IllegalArgumentException.class,
                () -> gp.filtraDocentiDisponibili(null, LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.filtraDocentiDisponibili(Collections.emptyList(), null, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        List<Docente> candidati = Arrays.asList(d1, null, d2);
        List<Docente> disponibili = gp.filtraDocentiDisponibili(
                candidati, LUNEDI_BASE, LocalTime.of(9, 30), LocalTime.of(10, 30), false);

        assertEquals(1, disponibili.size());
        assertEquals(d2, disponibili.get(0));
    }

    //T3.3.13
    @Test
    public void testFiltraAuleDisponibili() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        Aula a1 = aula1();
        Aula a2 = aula2();
        gp.aggiungi(new Prenotazione("PRE-00000001", "Lezione", "Corso",
                docente1(), a1, LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        assertThrows(IllegalArgumentException.class,
                () -> gp.filtraAuleDisponibili(null, LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false));
        assertThrows(IllegalArgumentException.class,
                () -> gp.filtraAuleDisponibili(Collections.emptyList(), null, LocalTime.of(9, 0), LocalTime.of(11, 0), false));

        List<Aula> candidate = Arrays.asList(a1, null, a2);
        List<Aula> disponibili = gp.filtraAuleDisponibili(
                candidate, LUNEDI_BASE, LocalTime.of(9, 30), LocalTime.of(10, 30), false);

        assertEquals(1, disponibili.size());
        assertEquals(a2, disponibili.get(0));
    }

    // --- PRENOTAZIONI IN CORSO E RICERCA ---

    //T3.3.14
    @Test
    public void testGetPrenotazioniInCorsoECercaInCorsoTuttiIRami() {
        // CLOCK_FISSO = Lunedì 2026-10-05 ore 10:00
        // Attiva 1 (singola oggi 09:00-11:00)
        Prenotazione attiva1 = new Prenotazione("PRE-ATTIVA01", "Lezione", "Ingegneria del Software",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false);

        // Attiva 2 (ricorrente iniziata 2 lunedì fa, 09:30-11:30, con denominazione null via stub per testare contiene(null, ...))
        Prenotazione attiva2 = new Prenotazione("PRE-ATTIVA02", "Seminario", "Placeholder",
                docente2(), aula2(), LUNEDI_BASE.minusWeeks(2), LocalTime.of(9, 30), LocalTime.of(11, 30), true) {
            @Override
            public String getDenominazione() {
                return null;
            }
        };

        // Non attiva (pomeriggio 14:00-16:00)
        Prenotazione nonAttiva = new Prenotazione("PRE-FUTURA01", "Esame", "Basi di Dati",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(14, 0), LocalTime.of(16, 0), false);

        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(
                Arrays.asList(attiva2, nonAttiva, attiva1)
        );
        GestionePrenotazione gp = new GestionePrenotazione(repo, CLOCK_FISSO);

        // getPrenotazioniInCorso restituisce attiva1 e attiva2 ordinate cronologicamente (attiva2 ha data 2 settimane prima)
        List<Prenotazione> inCorso = gp.getPrenotazioniInCorso();
        assertEquals(2, inCorso.size());
        assertEquals(attiva2, inCorso.get(0));
        assertEquals(attiva1, inCorso.get(1));

        // cercaInCorso con filtro nullo / vuoto / blank restituisce tutte le attive
        assertEquals(2, gp.cercaInCorso(null).size());
        assertEquals(2, gp.cercaInCorso("").size());
        assertEquals(2, gp.cercaInCorso("   ").size());

        // Ricerca su ciascuno dei 9 campi supportati in corrispondeTesto:
        assertEquals(1, gp.cercaInCorso("attiva01").size());        // 1. codice
        assertEquals(1, gp.cercaInCorso("seminario").size());       // 2. tipoAttivita
        assertEquals(1, gp.cercaInCorso("ingegneria").size());      // 3. denominazione
        assertEquals(1, gp.cercaInCorso("rossi").size());           // 4. docente.cognome
        assertEquals(1, gp.cercaInCorso("luigi").size());           // 5. docente.nome
        assertEquals(1, gp.cercaInCorso("luigi.verdi@").size());    // 6. docente.email
        assertEquals(1, gp.cercaInCorso("aul-00000001").size());    // 7. aula.codice
        assertEquals(1, gp.cercaInCorso("aula magna").size());      // 8. aula.nome
        assertEquals(1, gp.cercaInCorso("2026-09-21").size());      // 9. data.toString()

        // Nessuna corrispondenza (copre anche campo == null su attiva2.getDenominazione())
        assertTrue(gp.cercaInCorso("stringa-inesistente-xyz").isEmpty());
    }

    // --- CONTEGGI E RIMOZIONI IN CASCATA ---

    //T3.3.15
    @Test
    public void testContaPerDocenteEPerAula() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        gp.aggiungi(new Prenotazione("PRE-00000001", "Lezione", "Corso 1",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(10, 0), false));
        gp.aggiungi(new Prenotazione("PRE-00000002", "Lezione", "Corso 2",
                docente1(), aula2(), LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(11, 0), false));
        gp.aggiungi(new Prenotazione("PRE-00000003", "Lezione", "Corso 3",
                docente2(), aula1(), LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(12, 0), false));

        // contaPerDocente
        assertEquals(0, gp.contaPerDocente(null));
        assertEquals(0, gp.contaPerDocente(""));
        assertEquals(0, gp.contaPerDocente("   "));
        assertEquals(0, gp.contaPerDocente("assente@unisa.it"));
        assertEquals(2, gp.contaPerDocente("  MARIO.ROSSI@UNISA.IT  "));
        assertEquals(1, gp.contaPerDocente("luigi.verdi@unisa.it"));

        // contaPerAula
        assertEquals(0, gp.contaPerAula(null));
        assertEquals(0, gp.contaPerAula(""));
        assertEquals(0, gp.contaPerAula("   "));
        assertEquals(0, gp.contaPerAula("AUL-99999999"));
        assertEquals(2, gp.contaPerAula("  aul-00000001  "));
        assertEquals(1, gp.contaPerAula("AUL-00000002"));
    }

    //T3.3.16
    @Test
    public void testRimuoviPerDocenteTuttiIRami() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        gp.aggiungi(new Prenotazione("PRE-00000001", "Lezione", "Corso 1",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(10, 0), false));
        gp.aggiungi(new Prenotazione("PRE-00000002", "Lezione", "Corso 2",
                docente1(), aula2(), LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(11, 0), false));
        gp.aggiungi(new Prenotazione("PRE-00000003", "Lezione", "Corso 3",
                docente2(), aula1(), LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(12, 0), false));
        int salvataggiPrima = repo.getConteggioSalvataggi();

        // Input null / vuoto / blank -> 0 rimosse, nessun salvataggio
        assertEquals(0, gp.rimuoviPerDocente(null));
        assertEquals(0, gp.rimuoviPerDocente(""));
        assertEquals(0, gp.rimuoviPerDocente("   "));
        assertEquals(salvataggiPrima, repo.getConteggioSalvataggi());

        // Docente senza prenotazioni -> 0 rimosse, nessun salvataggio
        assertEquals(0, gp.rimuoviPerDocente("nessuna@unisa.it"));
        assertEquals(salvataggiPrima, repo.getConteggioSalvataggi());

        // Docente con 2 prenotazioni -> rimuove entrambe e salva una volta
        assertEquals(2, gp.rimuoviPerDocente("  MARIO.ROSSI@UNISA.IT  "));
        assertEquals(1, gp.getTutti().size());
        assertEquals(salvataggiPrima + 1, repo.getConteggioSalvataggi());
    }

    //T3.3.17
    @Test
    public void testRimuoviPerAulaTuttiIRami() {
        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(Collections.emptyList());
        GestionePrenotazione gp = nuovoGestoreVuoto(repo);

        gp.aggiungi(new Prenotazione("PRE-00000001", "Lezione", "Corso 1",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(10, 0), false));
        gp.aggiungi(new Prenotazione("PRE-00000002", "Lezione", "Corso 2",
                docente2(), aula1(), LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(11, 0), false));
        gp.aggiungi(new Prenotazione("PRE-00000003", "Lezione", "Corso 3",
                docente1(), aula2(), LUNEDI_BASE, LocalTime.of(11, 0), LocalTime.of(12, 0), false));
        int salvataggiPrima = repo.getConteggioSalvataggi();

        // Input null / vuoto / blank -> 0 rimosse, nessun salvataggio
        assertEquals(0, gp.rimuoviPerAula(null));
        assertEquals(0, gp.rimuoviPerAula(""));
        assertEquals(0, gp.rimuoviPerAula("   "));
        assertEquals(salvataggiPrima, repo.getConteggioSalvataggi());

        // Aula senza prenotazioni -> 0 rimosse, nessun salvataggio
        assertEquals(0, gp.rimuoviPerAula("AUL-99999999"));
        assertEquals(salvataggiPrima, repo.getConteggioSalvataggi());

        // Aula con 2 prenotazioni -> rimuove entrambe e salva una volta
        assertEquals(2, gp.rimuoviPerAula("  aul-00000001  "));
        assertEquals(1, gp.getTutti().size());
        assertEquals(salvataggiPrima + 1, repo.getConteggioSalvataggi());
    }

    // --- PULISCI PRENOTAZIONI SCADUTE ---

    //T3.3.18
    @Test
    public void testPulisciPrenotazioniScaduteNessunaScaduta() {
        // CLOCK_FISSO = 2026-10-05 10:00
        Prenotazione attiva = new Prenotazione("PRE-00000001", "Lezione", "In Corso",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0), false);
        Prenotazione ricorrentePassata = new Prenotazione("PRE-00000002", "Lezione", "Ricorrente",
                docente2(), aula2(), LUNEDI_BASE.minusMonths(2), LocalTime.of(8, 0), LocalTime.of(9, 0), true);

        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(
                Arrays.asList(attiva, ricorrentePassata)
        );
        GestionePrenotazione gp = new GestionePrenotazione(repo, CLOCK_FISSO);

        List<Prenotazione> rimosse = gp.pulisciPrenotazioniScadute();
        assertNotNull(rimosse);
        assertTrue(rimosse.isEmpty());
        assertEquals(2, gp.getTutti().size());
        // Nessuna scaduta -> salva() non deve essere invocato
        assertEquals(0, repo.getConteggioSalvataggi());
    }

    //T3.3.19
    @Test
    public void testPulisciPrenotazioniScaduteConRimozioneESalvataggio() {
        // CLOCK_FISSO = 2026-10-05 10:00
        Prenotazione scaduta1 = new Prenotazione("PRE-SCAD0001", "Lezione", "Finita Oggi",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(8, 0), LocalTime.of(9, 59), false);
        Prenotazione scaduta2 = new Prenotazione("PRE-SCAD0002", "Esame", "Finito Ieri",
                docente2(), aula2(), LUNEDI_BASE.minusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0), false);
        Prenotazione nonScaduta = new Prenotazione("PRE-ATTIVA01", "Lezione", "Ancora In Corso",
                docente1(), aula1(), LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(12, 0), false);
        Prenotazione ricorrente = new Prenotazione("PRE-RICOR001", "Lezione", "Settimanale",
                docente2(), aula2(), LUNEDI_BASE.minusWeeks(4), LocalTime.of(8, 0), LocalTime.of(9, 0), true);

        StubRepositoryPrenotazioni repo = new StubRepositoryPrenotazioni(
                Arrays.asList(scaduta1, scaduta2, nonScaduta, ricorrente)
        );
        GestionePrenotazione gp = new GestionePrenotazione(repo, CLOCK_FISSO);

        List<Prenotazione> rimosse = gp.pulisciPrenotazioniScadute();
        assertEquals(2, rimosse.size());
        assertTrue(rimosse.contains(scaduta1));
        assertTrue(rimosse.contains(scaduta2));

        // Rimangono solo la prenotazione non scaduta e quella ricorrente
        assertEquals(2, gp.getTutti().size());
        assertNotNull(gp.getPerCodice("PRE-ATTIVA01"));
        assertNotNull(gp.getPerCodice("PRE-RICOR001"));
        assertNull(gp.getPerCodice("PRE-SCAD0001"));
        assertNull(gp.getPerCodice("PRE-SCAD0002"));

        // Salvataggio eseguito una sola volta
        assertEquals(1, repo.getConteggioSalvataggi());
        assertEquals(2, repo.getUltimoSalvataggio().size());
    }
}