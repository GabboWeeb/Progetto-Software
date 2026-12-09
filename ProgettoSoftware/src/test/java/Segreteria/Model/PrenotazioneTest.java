package Segreteria.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per la classe Prenotazione.
 * @author gionb
 */
public class PrenotazioneTest {

    private Docente nuovoDocente() {
        return new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    private Aula nuovaAula() {
        return new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 30);
    }

    private Prenotazione nuovaPrenotazioneSingola() {
        return new Prenotazione(
                "Lezione",
                "Analisi 1",
                nuovoDocente(),
                nuovaAula(),
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                false
        );
    }

    private Prenotazione nuovaPrenotazioneRicorrente() {
        return new Prenotazione(
                "Lezione",
                "Programmazione",
                nuovoDocente(),
                nuovaAula(),
                LocalDate.of(2026, 12, 7), // Lunedì
                LocalTime.of(10, 0),
                LocalTime.of(12, 0),
                true
        );
    }

    // --- GETTER ---

    @Test
    public void testGetCodice() {
        Prenotazione p = nuovaPrenotazioneSingola();
        assertNotNull(p.getCodice());
        assertTrue(p.getCodice().startsWith("PRE-"));
    }

    @Test
    public void testGetAttributi() {
        Docente d = nuovoDocente();
        Aula a = nuovaAula();
        LocalDate data = LocalDate.of(2026, 12, 10);
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        Prenotazione p = new Prenotazione("PRE-100", "Esame", "Fisica 1", d, a, data, inizio, fine, false);

        assertAll(
            () -> assertEquals("PRE-100", p.getCodice()),
            () -> assertEquals("Esame", p.getTipoAttivita()),
            () -> assertEquals("Fisica 1", p.getDenominazione()),
            () -> assertEquals(d, p.getDocente()),
            () -> assertEquals(a, p.getAula()),
            () -> assertEquals(data, p.getData()),
            () -> assertEquals(inizio, p.getOraInizio()),
            () -> assertEquals(fine, p.getOraFine()),
            () -> assertFalse(p.isRicorrente())
        );
    }

    // --- VALIDAZIONE COSTRUTTORE ---

    @Test
    public void testCostruttoreParametriNonValidi() {
        Docente d = nuovoDocente();
        Aula a = nuovaAula();
        LocalDate data = LocalDate.of(2026, 12, 10);
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("", "Lezione", "Analisi", d, a, data, inizio, fine, false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("   ", "Lezione", "Analisi", d, a, data, inizio, fine, false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione(null, "Analisi", d, a, data, inizio, fine, false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("Lezione", "  ", d, a, data, inizio, fine, false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("Lezione", "Analisi", null, a, data, inizio, fine, false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("Lezione", "Analisi", d, null, data, inizio, fine, false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("Lezione", "Analisi", d, a, null, inizio, fine, false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("Lezione", "Analisi", d, a, data, null, fine, false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("Lezione", "Analisi", d, a, data, inizio, null, false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("Lezione", "Analisi", d, a, data, LocalTime.of(11, 0), LocalTime.of(11, 0), false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("Lezione", "Analisi", d, a, data, LocalTime.of(12, 0), LocalTime.of(10, 0), false))
        );
    }

    // --- IS SCADUTA ---

    @Test
    public void testIsScaduta() {
        Prenotazione singola = nuovaPrenotazioneSingola(); // 2026-12-10 09:00 - 11:00
        Prenotazione ricorrente = nuovaPrenotazioneRicorrente();

        assertAll(
            () -> assertFalse(singola.isScaduta(LocalDateTime.of(2026, 12, 10, 10, 59))),
            () -> assertFalse(singola.isScaduta(LocalDateTime.of(2026, 12, 10, 11, 0))),
            () -> assertTrue(singola.isScaduta(LocalDateTime.of(2026, 12, 10, 11, 1))),
            () -> assertFalse(ricorrente.isScaduta(LocalDateTime.of(2027, 6, 1, 15, 0))),
            () -> assertThrows(IllegalArgumentException.class, () -> singola.isScaduta(null))
        );
    }

    // --- IS IN CORSO ---

    @Test
    public void testIsInCorso() {
        Prenotazione singola = nuovaPrenotazioneSingola(); // 2026-12-10 09:00 - 11:00
        Prenotazione ricorrente = nuovaPrenotazioneRicorrente(); // Dal lunedì 2026-12-07 10:00 - 12:00

        assertAll(
            () -> assertTrue(singola.isInCorso(LocalDateTime.of(2026, 12, 10, 9, 0))),
            () -> assertTrue(singola.isInCorso(LocalDateTime.of(2026, 12, 10, 10, 30))),
            () -> assertFalse(singola.isInCorso(LocalDateTime.of(2026, 12, 10, 11, 0))),
            () -> assertFalse(singola.isInCorso(LocalDateTime.of(2026, 12, 11, 10, 0))),
            () -> assertTrue(ricorrente.isInCorso(LocalDateTime.of(2026, 12, 14, 10, 30))), // Lunedì successivo
            () -> assertFalse(ricorrente.isInCorso(LocalDateTime.of(2026, 12, 8, 10, 30))), // Martedì
            () -> assertFalse(ricorrente.isInCorso(LocalDateTime.of(2026, 11, 30, 10, 30))), // Lunedì precedente alla data iniziale
            () -> assertThrows(IllegalArgumentException.class, () -> singola.isInCorso(null))
        );
    }

    // --- SI SOVRAPPONE ---

    @Test
    public void testSiSovrappone() {
        Prenotazione singola = nuovaPrenotazioneSingola(); // 2026-12-10 09:00 - 11:00
        Prenotazione ricorrente = nuovaPrenotazioneRicorrente(); // Dal lunedì 2026-12-07 10:00 - 12:00

        assertAll(
            // Singola vs fasce singole
            () -> assertTrue(singola.siSovrappone(LocalDate.of(2026, 12, 10), LocalTime.of(10, 0), LocalTime.of(12, 0), false)),
            () -> assertFalse(singola.siSovrappone(LocalDate.of(2026, 12, 10), LocalTime.of(11, 0), LocalTime.of(12, 0), false)),
            () -> assertFalse(singola.siSovrappone(LocalDate.of(2026, 12, 11), LocalTime.of(9, 0), LocalTime.of(11, 0), false)),
            // Ricorrente vs fascia singola o ricorrente
            () -> assertTrue(ricorrente.siSovrappone(LocalDate.of(2026, 12, 14), LocalTime.of(11, 0), LocalTime.of(13, 0), false)),
            () -> assertFalse(ricorrente.siSovrappone(LocalDate.of(2026, 11, 30), LocalTime.of(10, 0), LocalTime.of(12, 0), false)),
            () -> assertTrue(ricorrente.siSovrappone(LocalDate.of(2026, 12, 21), LocalTime.of(9, 0), LocalTime.of(10, 30), true)),
            // Parametri non validi
            () -> assertThrows(IllegalArgumentException.class, () ->
                singola.siSovrappone(null, LocalTime.of(9, 0), LocalTime.of(10, 0), false)),
            () -> assertThrows(IllegalArgumentException.class, () ->
                singola.siSovrappone(LocalDate.of(2026, 12, 10), LocalTime.of(11, 0), LocalTime.of(10, 0), false))
        );
    }

    // --- EQUALS, HASHCODE, COMPARETO, TOSTRING ---

    @Test
    public void testEqualsEHashCode() {
        Docente d = nuovoDocente();
        Aula a = nuovaAula();
        Prenotazione p1 = new Prenotazione("PRE-00000001", "Lezione", "Analisi", d, a,
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0), false);
        Prenotazione pStessoCodice = new Prenotazione("pre-00000001", "Esame", "Altro", d, a,
                LocalDate.of(2026, 12, 15), LocalTime.of(14, 0), LocalTime.of(16, 0), true);
        Prenotazione pDiversoCodice = new Prenotazione("PRE-00000002", "Lezione", "Analisi", d, a,
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(11, 0), false);

        assertAll(
            () -> assertEquals(p1, pStessoCodice),
            () -> assertEquals(p1.hashCode(), pStessoCodice.hashCode()),
            () -> assertNotEquals(p1, pDiversoCodice),
            () -> assertNotEquals(p1, null)
        );
    }

    @Test
    public void testCompareTo() {
        Docente d = nuovoDocente();
        Aula a = nuovaAula();
        LocalDate data = LocalDate.of(2026, 12, 10);

        Prenotazione prima = new Prenotazione("PRE-00000001", "Lezione", "A", d, a,
                data, LocalTime.of(9, 0), LocalTime.of(10, 0), false);
        Prenotazione seconda = new Prenotazione("PRE-00000002", "Lezione", "B", d, a,
                data, LocalTime.of(10, 0), LocalTime.of(11, 0), false);
        Prenotazione stessaPrima = new Prenotazione("PRE-00000001", "Lezione", "A", d, a,
                data, LocalTime.of(9, 0), LocalTime.of(10, 0), false);

        assertAll(
            () -> assertTrue(prima.compareTo(seconda) < 0),
            () -> assertTrue(seconda.compareTo(prima) > 0),
            () -> assertEquals(0, prima.compareTo(stessaPrima)),
            () -> assertThrows(NullPointerException.class, () -> prima.compareTo(null))
        );
    }

    @Test
    public void testToString() {
        Docente d = nuovoDocente();
        Aula a = nuovaAula();
        LocalDate data = LocalDate.of(2026, 12, 10);
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        Prenotazione p = new Prenotazione("PRE-00000005", "Lezione", "Analisi 1", d, a, data, inizio, fine, true);
        String expected = "Prenotazione{codice='PRE-00000005', tipoAttivita='Lezione', denominazione='Analisi 1', " +
                "docente='mario.rossi@unisa.it', aula='AUL-00000001', data=2026-12-10, oraInizio=09:00, oraFine=11:00, ricorrente=true}";

        assertEquals(expected, p.toString());
    }
}