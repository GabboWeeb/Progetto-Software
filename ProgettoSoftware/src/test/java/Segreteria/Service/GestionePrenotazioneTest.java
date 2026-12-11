package Segreteria.Service;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import Segreteria.Repository.Repository;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GestionePrenotazioneTest {

    private GestionePrenotazione gestione;
    private RepositoryMemoria repository;

    private Docente docente1;
    private Docente docente2;
    private Aula aula1;
    private Aula aula2;
    private Prenotazione p1;
    private Prenotazione p2;

    private final LocalDate data = LocalDate.now().plusDays(30);
    private final LocalTime inizio = LocalTime.of(9, 0);
    private final LocalTime fine = LocalTime.of(11, 0);

    // Repository fittizio per non modificare i file originali
    private static class RepositoryMemoria
            implements Repository<Prenotazione> {

        private List<Prenotazione> dati = new ArrayList<>();

        @Override
        public List<Prenotazione> caricaTutti() {
            return new ArrayList<>(dati);
        }

        @Override
        public void salvaTutti(List<Prenotazione> elementi) {
            dati = new ArrayList<>(elementi);
        }
    }

    // Inizializzazione dei dati di prova
    private void setUp() {

        repository = new RepositoryMemoria();

        Clock clock = Clock.fixed(
                data.atTime(10, 0).toInstant(ZoneOffset.UTC),
                ZoneOffset.UTC);

        gestione = new GestionePrenotazione(repository, clock);

        docente1 = new Docente(
                "mario.rossi@unisa.it", "Mario", "Rossi");

        docente2 = new Docente(
                "anna.bianchi@unisa.it", "Anna", "Bianchi");

        aula1 = new Aula("AUL-001", "Aula 1", "F1", "1", 100);
        aula2 = new Aula("AUL-002", "Aula 2", "F2", "2", 150);

        p1 = new Prenotazione(
                "PRE-001", "Lezione", "Informatica",
                docente1, aula1, data, inizio, fine, false);

        p2 = new Prenotazione(
                "PRE-002", "Esame", "Matematica",
                docente2, aula2, data, inizio, fine, false);
    }

    // GP01 - Costruttore con repository e clock
    @Test
    public void testCostruttore() {
        setUp();

        assertNotNull(gestione);
        assertTrue(gestione.getTutti().isEmpty());

        assertThrows(IllegalArgumentException.class, () -> {
            new GestionePrenotazione(repository, null);
        });
    }

    // GP02 - Costruttore con funzioni di risoluzione
    @Test
    public void testCostruttoreFunzioni() {
        assertThrows(IllegalArgumentException.class, () -> {
            new GestionePrenotazione(null, codice -> null);
        });
    }

    // GP03 - Validazione e standardizzazione
    @Test
    public void testValidaEStandardizza() {
        setUp();

        Prenotazione p = gestione.validaEStandardizza(
                "informatica", "lEZIONE", docente1,
                aula1, data, inizio, fine, false);

        assertEquals("Informatica", p.getDenominazione());
        assertEquals("Lezione", p.getTipoAttivita());

        assertThrows(IllegalArgumentException.class, () -> {
            gestione.validaEStandardizza(
                    "", "Lezione", docente1, aula1,
                    data, inizio, fine, false);
        });
    }

    // GP04 - Inserimento, duplicati e sovrapposizioni
    @Test
    public void testAggiungi() {
        setUp();

        assertTrue(gestione.aggiungi(p1));
        assertFalse(gestione.aggiungi(p1));
        assertFalse(gestione.aggiungi(null));

        Prenotazione sovrapposta = new Prenotazione(
                "PRE-003", "Esame", "Fisica",
                docente1, aula1, data, inizio, fine, false);

        assertFalse(gestione.aggiungi(sovrapposta));
        assertTrue(gestione.aggiungi(p2));
        assertEquals(2, gestione.getTutti().size());
    }

    // GP05 - Rimozione prenotazione
    @Test
    public void testRimuovi() {
        setUp();
        gestione.aggiungi(p1);

        assertTrue(gestione.rimuovi(p1.getCodice()));
        assertFalse(gestione.rimuovi(p1.getCodice()));
        assertTrue(gestione.getTutti().isEmpty());
    }

    // GP06 - Visualizzazione delle prenotazioni
    @Test
    public void testGetTutti() {
        setUp();
        gestione.aggiungi(p1);
        gestione.aggiungi(p2);

        List<Prenotazione> lista = gestione.getTutti();

        assertEquals(2, lista.size());
        assertTrue(lista.contains(p1));
        assertTrue(lista.contains(p2));
    }

    // GP07 - Salvataggio delle prenotazioni
    @Test
    public void testSalva() {
        setUp();
        gestione.aggiungi(p1);

        repository.salvaTutti(new ArrayList<Prenotazione>());
        gestione.salva();

        assertEquals(1, repository.caricaTutti().size());
        assertEquals(p1, repository.caricaTutti().get(0));
    }

    // GP08 - Caricamento delle prenotazioni
    @Test
    public void testCarica() {
        setUp();

        repository.salvaTutti(Arrays.asList(p1, p2));
        gestione.carica();

        assertEquals(2, gestione.getTutti().size());
    }

    // GP09 - Ricerca per codice
    @Test
    public void testGetPerCodice() {
        setUp();
        gestione.aggiungi(p1);

        assertSame(p1, gestione.getPerCodice(p1.getCodice()));
        assertNull(gestione.getPerCodice("INESISTENTE"));
        assertNull(gestione.getPerCodice(null));
    }

    // GP10 - Disponibilita' del docente
    @Test
    public void testDocenteDisponibile() {
        setUp();
        gestione.aggiungi(p1);

        assertFalse(gestione.docenteDisponibile(
                docente1.getEmail(), data, inizio, fine, false));

        assertTrue(gestione.docenteDisponibile(
                docente2.getEmail(), data, inizio, fine, false));
    }

    // GP11 - Disponibilita' dell'aula
    @Test
    public void testAulaDisponibile() {
        setUp();
        gestione.aggiungi(p1);

        assertFalse(gestione.aulaDisponibile(
                aula1.getCodice(), data, inizio, fine, false));

        assertTrue(gestione.aulaDisponibile(
                aula2.getCodice(), data, inizio, fine, false));
    }

    // GP12 - Disponibilita' aula nella fascia oraria
    @Test
    public void testIsAulaDisponibile() {
        setUp();
        gestione.aggiungi(p1);

        assertFalse(gestione.isAulaDisponibile(
                aula1.getCodice(), data, inizio, fine));

        assertTrue(gestione.isAulaDisponibile(
                aula2.getCodice(), data, inizio, fine));
    }

    // GP13 - Filtraggio dei docenti disponibili
    @Test
    public void testFiltraDocentiDisponibili() {
        setUp();
        gestione.aggiungi(p1);

        List<Docente> disponibili =
                gestione.filtraDocentiDisponibili(
                        Arrays.asList(docente1, docente2),
                        data, inizio, fine, false);

        assertEquals(1, disponibili.size());
        assertEquals(docente2, disponibili.get(0));
    }

    // GP14 - Filtraggio delle aule disponibili
    @Test
    public void testFiltraAuleDisponibili() {
        setUp();
        gestione.aggiungi(p1);

        List<Aula> disponibili =
                gestione.filtraAuleDisponibili(
                        Arrays.asList(aula1, aula2),
                        data, inizio, fine, false);

        assertEquals(1, disponibili.size());
        assertEquals(aula2, disponibili.get(0));
    }

    // GP15 - Prenotazioni attualmente in corso
    @Test
    public void testGetPrenotazioniInCorso() {
        setUp();
        gestione.aggiungi(p1);

        Prenotazione futura = new Prenotazione(
                "PRE-003", "Lezione", "Fisica",
                docente1, aula1, data.plusDays(1),
                inizio, fine, false);

        gestione.aggiungi(futura);

        List<Prenotazione> attive =
                gestione.getPrenotazioniInCorso();

        assertEquals(1, attive.size());
        assertEquals(p1, attive.get(0));
    }

    // GP16 - Ricerca tra le prenotazioni in corso
    @Test
    public void testCercaInCorso() {
        setUp();
        gestione.aggiungi(p1);
        gestione.aggiungi(p2);

        List<Prenotazione> risultati =
                gestione.cercaInCorso("informatica");

        assertEquals(1, risultati.size());
        assertEquals(p1, risultati.get(0));

        assertTrue(gestione.cercaInCorso("inesistente").isEmpty());
    }

    // GP17 - Conteggio prenotazioni per docente
    @Test
    public void testContaPerDocente() {
        setUp();
        gestione.aggiungi(p1);

        assertEquals(1,
                gestione.contaPerDocente(docente1.getEmail()));

        assertEquals(0,
                gestione.contaPerDocente(docente2.getEmail()));
    }

    // GP18 - Conteggio prenotazioni per aula
    @Test
    public void testContaPerAula() {
        setUp();
        gestione.aggiungi(p1);

        assertEquals(1,
                gestione.contaPerAula(aula1.getCodice()));

        assertEquals(0,
                gestione.contaPerAula(aula2.getCodice()));
    }

    // GP19 - Rimozione in cascata per docente
    @Test
    public void testRimuoviPerDocente() {
        setUp();
        gestione.aggiungi(p1);
        gestione.aggiungi(p2);

        assertEquals(1,
                gestione.rimuoviPerDocente(docente1.getEmail()));

        assertEquals(1, gestione.getTutti().size());
        assertNull(gestione.getPerCodice(p1.getCodice()));
        assertNotNull(gestione.getPerCodice(p2.getCodice()));
    }

    // GP20 - Rimozione in cascata per aula
    @Test
    public void testRimuoviPerAula() {
        setUp();
        gestione.aggiungi(p1);
        gestione.aggiungi(p2);

        assertEquals(1,
                gestione.rimuoviPerAula(aula1.getCodice()));

        assertEquals(1, gestione.getTutti().size());
        assertNull(gestione.getPerCodice(p1.getCodice()));
        assertNotNull(gestione.getPerCodice(p2.getCodice()));
    }

    // GP21 - Eliminazione delle prenotazioni scadute
    @Test
    public void testPulisciPrenotazioniScadute() {
        setUp();

        Prenotazione scaduta = new Prenotazione(
                "PRE-003", "Lezione", "Fisica",
                docente1, aula1, data.minusDays(1),
                inizio, fine, false);

        gestione.aggiungi(scaduta);
        gestione.aggiungi(p1);

        List<Prenotazione> rimosse =
                gestione.pulisciPrenotazioniScadute();

        assertEquals(1, rimosse.size());
        assertEquals(scaduta, rimosse.get(0));
        assertEquals(1, gestione.getTutti().size());
        assertNotNull(gestione.getPerCodice(p1.getCodice()));
    }
}