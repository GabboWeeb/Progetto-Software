package Segreteria.Model;

import org.junit.jupiter.api.Test;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test completa (100% statement/branch coverage) per la classe Prenotazione.
 *
 * @author Segreteria
 */
public class PrenotazioneTest {

    // Lunedì 5 Ottobre 2026 (riferimento fisso per testare ricorrenze settimanali)
    private static final LocalDate LUNEDI_BASE = LocalDate.of(2026, 10, 5);
    private static final LocalTime ORA_09 = LocalTime.of(9, 0);
    private static final LocalTime ORA_11 = LocalTime.of(11, 0);

    private Docente docenteBase() {
        return new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    private Aula aulaBase() {
        return new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 50);
    }

    private Prenotazione prenotazioneSingolaBase() {
        return new Prenotazione("PRE-00000001", "Lezione", "Ingegneria del Software",
                docenteBase(), aulaBase(), LUNEDI_BASE, ORA_09, ORA_11, false);
    }

    private Prenotazione prenotazioneRicorrenteBase() {
        return new Prenotazione("PRE-00000002", "Lezione", "Programmazione I",
                docenteBase(), aulaBase(), LUNEDI_BASE, ORA_09, ORA_11, true);
    }

    // --- COSTRUTTORI E VALIDAZIONI ---

    // Test 1.2.1
    @Test
    public void testCostruttoreAutoCodiceValidoEUnivocita() {
        Docente doc = docenteBase();
        Aula aula = aulaBase();

        Prenotazione p1 = new Prenotazione("  Lezione  ", "  Analisi I  ",
                doc, aula, LUNEDI_BASE, ORA_09, ORA_11, true);
        Prenotazione p2 = new Prenotazione("Esame", "Analisi I",
                doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false);

        assertNotNull(p1.getCodice());
        assertTrue(p1.getCodice().matches("^PRE-[0-9A-F]{8}$"),
                "Il codice deve rispettare il formato PRE-XXXXXXXX");
        assertNotEquals(p1.getCodice(), p2.getCodice());

        assertEquals("Lezione", p1.getTipoAttivita());
        assertEquals("Analisi I", p1.getDenominazione());
        assertEquals(doc, p1.getDocente());
        assertEquals(aula, p1.getAula());
        assertEquals(LUNEDI_BASE, p1.getData());
        assertEquals(ORA_09, p1.getOraInizio());
        assertEquals(ORA_11, p1.getOraFine());
        assertTrue(p1.isRicorrente());
        assertFalse(p2.isRicorrente());
    }

    // Test 1.2.2
    @Test
    public void testCostruttoreConCodiceEsplicitoENormalizzazione() {
        Prenotazione p = new Prenotazione("  pre-1a2b3c4d  ", "  Seminario  ", "  AI Moderna  ",
                docenteBase(), aulaBase(), LUNEDI_BASE, ORA_09, ORA_11, false);

        assertEquals("PRE-1A2B3C4D", p.getCodice());
        assertEquals("Seminario", p.getTipoAttivita());
        assertEquals("AI Moderna", p.getDenominazione());
    }

    // Test 1.2.3
    @Test
    public void testCostruttoreOggettiNulli() {
        Docente doc = docenteBase();
        Aula aula = aulaBase();

        // Docente nullo
        IllegalArgumentException exDoc = assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", "Corso", null, aula, LUNEDI_BASE, ORA_09, ORA_11, false));
        assertTrue(exDoc.getMessage().contains("docente"));

        // Aula nulla
        IllegalArgumentException exAula = assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", "Corso", doc, null, LUNEDI_BASE, ORA_09, ORA_11, false));
        assertTrue(exAula.getMessage().contains("aula"));

        // Data nulla
        IllegalArgumentException exData = assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", "Corso", doc, aula, null, ORA_09, ORA_11, false));
        assertTrue(exData.getMessage().contains("data"));
    }

    // Test 1.2.4
    @Test
    public void testCostruttoreIntervalloOrarioNonValido() {
        Docente doc = docenteBase();
        Aula aula = aulaBase();

        // oraInizio == null
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", "Corso", doc, aula, LUNEDI_BASE, null, ORA_11, false));

        // oraFine == null
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", "Corso", doc, aula, LUNEDI_BASE, ORA_09, null, false));

        // oraInizio == oraFine (!inizio.isBefore(fine))
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", "Corso", doc, aula, LUNEDI_BASE, ORA_09, ORA_09, false));

        // oraInizio > oraFine
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", "Corso", doc, aula, LUNEDI_BASE, ORA_11, ORA_09, false));
    }

    // Test 1.2.5
    @Test
    public void testCostruttoreCampiTestualiNonValidi() {
        Docente doc = docenteBase();
        Aula aula = aulaBase();

        // codice null / vuoto / blank
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione(null, "Lezione", "Corso", doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("", "Lezione", "Corso", doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("   ", "Lezione", "Corso", doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false));

        // tipoAttivita null / vuoto / blank
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione(null, "Corso", doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("", "Corso", doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("  \t ", "Corso", doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false));

        // denominazione null / vuoto / blank
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", null, doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", "", doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Prenotazione("Lezione", "   ", doc, aula, LUNEDI_BASE, ORA_09, ORA_11, false));
    }

    // --- IS SCADUTA ---

    // Test 1.2.6
    @Test
    public void testIsScadutaTuttiIRami() {
        Prenotazione singola = prenotazioneSingolaBase();
        Prenotazione ricorrente = prenotazioneRicorrenteBase();

        // Ramo 1: adesso == null
        assertThrows(IllegalArgumentException.class, () -> singola.isScaduta(null));

        // Ramo 2: prenotazione ricorrente (mai scaduta, anche anni dopo)
        assertFalse(ricorrente.isScaduta(LocalDateTime.of(2030, 12, 31, 23, 59)));

        // Ramo 3: prenotazione singola - prima, esattamente alla fine (boundary) e dopo la fine
        assertFalse(singola.isScaduta(LocalDateTime.of(LUNEDI_BASE, LocalTime.of(10, 59, 59))));
        assertFalse(singola.isScaduta(LocalDateTime.of(LUNEDI_BASE, ORA_11))); // isAfter(scadenza) è false se uguale
        assertTrue(singola.isScaduta(LocalDateTime.of(LUNEDI_BASE, LocalTime.of(11, 0, 1))));
        assertTrue(singola.isScaduta(LocalDateTime.of(LUNEDI_BASE.plusDays(1), ORA_09)));
    }

    // --- IS IN CORSO ---

    // Test 1.2.7
    @Test
    public void testIsInCorsoNull() {
        Prenotazione singola = prenotazioneSingolaBase();
        assertThrows(IllegalArgumentException.class, () -> singola.isInCorso(null));
    }

    // Test 1.2.8
    @Test
    public void testIsInCorsoPrenotazioneSingola() {
        Prenotazione singola = prenotazioneSingolaBase(); // Lunedì 05/10/2026 [09:00, 11:00)

        // Giorno diverso (anche 7 giorni dopo con lo stesso DayOfWeek)
        assertFalse(singola.isInCorso(LocalDateTime.of(LUNEDI_BASE.minusDays(1), LocalTime.of(10, 0))));
        assertFalse(singola.isInCorso(LocalDateTime.of(LUNEDI_BASE.plusWeeks(1), LocalTime.of(10, 0))));

        // Stesso giorno, fuori fascia oraria
        assertFalse(singola.isInCorso(LocalDateTime.of(LUNEDI_BASE, LocalTime.of(8, 59, 59))));
        assertFalse(singola.isInCorso(LocalDateTime.of(LUNEDI_BASE, ORA_11))); // Estremo superiore escluso
        assertFalse(singola.isInCorso(LocalDateTime.of(LUNEDI_BASE, LocalTime.of(12, 0))));

        // Stesso giorno, dentro fascia [09:00, 11:00)
        assertTrue(singola.isInCorso(LocalDateTime.of(LUNEDI_BASE, ORA_09))); // Estremo inferiore incluso
        assertTrue(singola.isInCorso(LocalDateTime.of(LUNEDI_BASE, LocalTime.of(10, 0))));
        assertTrue(singola.isInCorso(LocalDateTime.of(LUNEDI_BASE, LocalTime.of(10, 59, 59))));
    }

    // Test 1.2.9
    @Test
    public void testIsInCorsoPrenotazioneRicorrente() {
        Prenotazione ricorrente = prenotazioneRicorrenteBase(); // Da Lunedì 05/10/2026 ogni lunedì [09:00, 11:00)

        // Data precedente all'inizio della ricorrenza (anche se è lo stesso giorno della settimana!)
        assertFalse(ricorrente.isInCorso(LocalDateTime.of(LUNEDI_BASE.minusWeeks(1), LocalTime.of(10, 0))));

        // Data successiva ma giorno della settimana diverso (Martedì)
        assertFalse(ricorrente.isInCorso(LocalDateTime.of(LUNEDI_BASE.plusDays(1), LocalTime.of(10, 0))));

        // Primo giorno valido: dentro e fuori orario
        assertTrue(ricorrente.isInCorso(LocalDateTime.of(LUNEDI_BASE, ORA_09)));
        assertFalse(ricorrente.isInCorso(LocalDateTime.of(LUNEDI_BASE, ORA_11)));

        // Settimane successive (stesso giorno della settimana): dentro e fuori orario
        assertTrue(ricorrente.isInCorso(LocalDateTime.of(LUNEDI_BASE.plusWeeks(3), LocalTime.of(10, 15))));
        assertFalse(ricorrente.isInCorso(LocalDateTime.of(LUNEDI_BASE.plusWeeks(3), LocalTime.of(8, 30))));
    }

    // --- SI SOVRAPPONE ---

    // Test 1.2.10
    @Test
    public void testSiSovrapponeParametriNonValidi() {
        Prenotazione p = prenotazioneSingolaBase();

        assertThrows(IllegalArgumentException.class,
                () -> p.siSovrappone(null, ORA_09, ORA_11, false));
        assertThrows(IllegalArgumentException.class,
                () -> p.siSovrappone(LUNEDI_BASE, null, ORA_11, false));
        assertThrows(IllegalArgumentException.class,
                () -> p.siSovrappone(LUNEDI_BASE, ORA_09, null, false));
        assertThrows(IllegalArgumentException.class,
                () -> p.siSovrappone(LUNEDI_BASE, ORA_09, ORA_09, false));
        assertThrows(IllegalArgumentException.class,
                () -> p.siSovrappone(LUNEDI_BASE, ORA_11, ORA_09, false));
    }

    // Test 1.2.11
    @Test
    public void testSiSovrapponeCombinazioniRicorrenzaEDate() {
        Prenotazione ricorrente = prenotazioneRicorrenteBase(); // Lunedì 05/10/2026 [09:00, 11:00)
        Prenotazione singola = prenotazioneSingolaBase();       // Lunedì 05/10/2026 [09:00, 11:00)

        // 1. this.ricorrente == true && param.ricorrente == true
        assertTrue(ricorrente.siSovrappone(LUNEDI_BASE.minusWeeks(4), ORA_09, ORA_11, true));
        assertTrue(ricorrente.siSovrappone(LUNEDI_BASE.plusWeeks(4), ORA_09, ORA_11, true));
        assertFalse(ricorrente.siSovrappone(LUNEDI_BASE.plusDays(1), ORA_09, ORA_11, true)); // Martedì

        // 2. this.ricorrente == true && param.ricorrente == false
        assertTrue(ricorrente.siSovrappone(LUNEDI_BASE, ORA_09, ORA_11, false));              // Stesso giorno
        assertTrue(ricorrente.siSovrappone(LUNEDI_BASE.plusWeeks(2), ORA_09, ORA_11, false)); // Lunedì successivo
        assertFalse(ricorrente.siSovrappone(LUNEDI_BASE.minusWeeks(1), ORA_09, ORA_11, false)); // Lunedì precedente all'inizio
        assertFalse(ricorrente.siSovrappone(LUNEDI_BASE.plusDays(2), ORA_09, ORA_11, false)); // Mercoledì successivo

        // 3. this.ricorrente == false && param.ricorrente == true
        assertTrue(singola.siSovrappone(LUNEDI_BASE, ORA_09, ORA_11, true));               // Ricorrenza inizia lo stesso giorno
        assertTrue(singola.siSovrappone(LUNEDI_BASE.minusWeeks(2), ORA_09, ORA_11, true)); // Ricorrenza inizia prima della singola
        assertFalse(singola.siSovrappone(LUNEDI_BASE.plusWeeks(1), ORA_09, ORA_11, true)); // Ricorrenza inizia dopo la singola
        assertFalse(singola.siSovrappone(LUNEDI_BASE.minusDays(1), ORA_09, ORA_11, true)); // Domenica precedente

        // 4. this.ricorrente == false && param.ricorrente == false
        assertTrue(singola.siSovrappone(LUNEDI_BASE, ORA_09, ORA_11, false));
        assertFalse(singola.siSovrappone(LUNEDI_BASE.plusWeeks(1), ORA_09, ORA_11, false)); // Stesso DayOfWeek ma data diversa
        assertFalse(singola.siSovrappone(LUNEDI_BASE.plusDays(1), ORA_09, ORA_11, false));
    }

    // Test 1.2.12
    @Test
    public void testSiSovrapponeCasiLimiteIntervalliOrari() {
        Prenotazione p = prenotazioneSingolaBase(); // [09:00, 11:00)

        // Fasce adiacenti (nessuna sovrapposizione)
        assertFalse(p.siSovrappone(LUNEDI_BASE, LocalTime.of(7, 0), ORA_09, false));
        assertFalse(p.siSovrappone(LUNEDI_BASE, ORA_11, LocalTime.of(13, 0), false));

        // Fasce completamente separate
        assertFalse(p.siSovrappone(LUNEDI_BASE, LocalTime.of(7, 0), LocalTime.of(8, 30), false));
        assertFalse(p.siSovrappone(LUNEDI_BASE, LocalTime.of(12, 0), LocalTime.of(14, 0), false));

        // Sovrapposizioni parziali, contenute, contenenti e identiche
        assertTrue(p.siSovrappone(LUNEDI_BASE, LocalTime.of(8, 0), LocalTime.of(9, 1), false));
        assertTrue(p.siSovrappone(LUNEDI_BASE, LocalTime.of(10, 59), LocalTime.of(12, 0), false));
        assertTrue(p.siSovrappone(LUNEDI_BASE, LocalTime.of(9, 30), LocalTime.of(10, 30), false));
        assertTrue(p.siSovrappone(LUNEDI_BASE, LocalTime.of(8, 0), LocalTime.of(12, 0), false));
        assertTrue(p.siSovrappone(LUNEDI_BASE, ORA_09, ORA_11, false));
    }

    // --- EQUALS, HASHCODE, COMPARETO, TOSTRING ---

    // Test 1.2.13
    @Test
    public void testEqualsTuttiIRami() {
        Prenotazione p = prenotazioneSingolaBase(); // PRE-00000001
        Prenotazione stessaIstanza = p;
        Prenotazione stessoCodiceCaseDiverso = new Prenotazione("pre-00000001", "Esame", "Altro",
                docenteBase(), aulaBase(), LUNEDI_BASE.plusDays(3), LocalTime.of(14, 0), LocalTime.of(16, 0), true);
        Prenotazione codiceDiverso = prenotazioneRicorrenteBase(); // PRE-00000002

        assertFalse(p.equals(null));
        assertTrue(p.equals(stessaIstanza));
        assertFalse(p.equals("PRE-00000001"));
        assertFalse(p.equals(new Object()));
        assertTrue(p.equals(stessoCodiceCaseDiverso));
        assertFalse(p.equals(codiceDiverso));
    }

    // Test 1.2.14
    @Test
    public void testHashCode() {
        Prenotazione p1 = prenotazioneSingolaBase();
        Prenotazione p2 = new Prenotazione("pre-00000001", "Esame", "Altro",
                docenteBase(), aulaBase(), LUNEDI_BASE.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0), true);

        assertEquals(p1.hashCode(), p2.hashCode());
    }

    // Test 1.2.15
    @Test
    public void testCompareToTuttiIRami() {
        Docente doc = docenteBase();
        Aula aula = aulaBase();

        Prenotazione base = new Prenotazione("PRE-00000005", "Lezione", "Corso",
                doc, aula, LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(12, 0), false);

        // Ramo 1: other == null
        assertThrows(NullPointerException.class, () -> base.compareTo(null));

        // Ramo 2: stesso codice (ritorna 0 anche se date/orari differiscono)
        Prenotazione stessoCodice = new Prenotazione("pre-00000005", "Esame", "Altro",
                doc, aula, LUNEDI_BASE.plusDays(10), LocalTime.of(8, 0), LocalTime.of(9, 0), true);
        assertEquals(0, base.compareTo(stessoCodice));

        // Ramo 3: data diversa
        Prenotazione dataPrima = new Prenotazione("PRE-00000099", "Lezione", "Corso",
                doc, aula, LUNEDI_BASE.minusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 0), false);
        assertTrue(dataPrima.compareTo(base) < 0);
        assertTrue(base.compareTo(dataPrima) > 0);

        // Ramo 4: stessa data, oraInizio diversa
        Prenotazione inizioPrima = new Prenotazione("PRE-00000099", "Lezione", "Corso",
                doc, aula, LUNEDI_BASE, LocalTime.of(9, 0), LocalTime.of(12, 0), false);
        assertTrue(inizioPrima.compareTo(base) < 0);
        assertTrue(base.compareTo(inizioPrima) > 0);

        // Ramo 5: stessa data e oraInizio, oraFine diversa
        Prenotazione finePrima = new Prenotazione("PRE-00000099", "Lezione", "Corso",
                doc, aula, LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(11, 0), false);
        assertTrue(finePrima.compareTo(base) < 0);
        assertTrue(base.compareTo(finePrima) > 0);

        // Ramo 6: stessa data, oraInizio e oraFine, codice diverso (tie-breaker finale)
        Prenotazione codicePrima = new Prenotazione("PRE-00000001", "Lezione", "Corso",
                doc, aula, LUNEDI_BASE, LocalTime.of(10, 0), LocalTime.of(12, 0), false);
        assertTrue(codicePrima.compareTo(base) < 0);
        assertTrue(base.compareTo(codicePrima) > 0);
    }

    // Test 1.2.16
    @Test
    public void testToString() {
        Prenotazione p = prenotazioneSingolaBase();
        String expected = "Prenotazione{codice='PRE-00000001', tipoAttivita='Lezione', denominazione='Ingegneria del Software', " +
                "docente='mario.rossi@unisa.it', aula='AUL-00000001', data=2026-10-05, oraInizio=09:00, oraFine=11:00, ricorrente=false}";
        assertEquals(expected, p.toString());
    }

    // --- SERIALIZZAZIONE ---

    // Test 1.2.17
    @Test
    public void testSerializzazione() throws IOException, ClassNotFoundException {
        Prenotazione originale = prenotazioneRicorrenteBase();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(originale);
        }

        Prenotazione deserializzata;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserializzata = (Prenotazione) ois.readObject();
        }

        assertEquals(originale, deserializzata);
        assertEquals(originale.getCodice(), deserializzata.getCodice());
        assertEquals(originale.getTipoAttivita(), deserializzata.getTipoAttivita());
        assertEquals(originale.getDenominazione(), deserializzata.getDenominazione());
        assertEquals(originale.getDocente(), deserializzata.getDocente());
        assertEquals(originale.getAula(), deserializzata.getAula());
        assertEquals(originale.getData(), deserializzata.getData());
        assertEquals(originale.getOraInizio(), deserializzata.getOraInizio());
        assertEquals(originale.getOraFine(), deserializzata.getOraFine());
        assertEquals(originale.isRicorrente(), deserializzata.isRicorrente());
    }
}