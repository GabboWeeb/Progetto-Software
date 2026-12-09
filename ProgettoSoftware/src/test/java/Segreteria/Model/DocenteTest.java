package Segreteria.Model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per la classe Docente.
 * @author gionb
 */
public class DocenteTest {

    private Docente nuovoDocenteBase() {
        return new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    // --- GETTER ---

    @Test
    public void testGetEmail() {
        Docente d = nuovoDocenteBase();
        assertEquals("mario.rossi@unisa.it", d.getEmail());
    }

    @Test
    public void testGetEmailNormalizzata() {
        Docente d = new Docente("  MARIO.ROSSI@UNISA.IT  ", "Mario", "Rossi");
        assertEquals("mario.rossi@unisa.it", d.getEmail());
    }

    @Test
    public void testGetNome() {
        Docente d = nuovoDocenteBase();
        assertEquals("Mario", d.getNome());
    }

    @Test
    public void testGetCognome() {
        Docente d = nuovoDocenteBase();
        assertEquals("Rossi", d.getCognome());
    }

    // --- SETTER ---

    @Test
    public void testSetNome() {
        Docente d = nuovoDocenteBase();
        d.setNome("Luca");
        assertEquals("Luca", d.getNome());
    }

    @Test
    public void testSetCognome() {
        Docente d = nuovoDocenteBase();
        d.setCognome("Bianchi");
        assertEquals("Bianchi", d.getCognome());
    }

    // --- VALIDAZIONE / ECCEZIONI ---

    @Test
    public void testCostruttoreCampiNonValidi() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> new Docente(null, "Mario", "Rossi")),
            () -> assertThrows(IllegalArgumentException.class, () -> new Docente("   ", "Mario", "Rossi")),
            () -> assertThrows(IllegalArgumentException.class, () -> new Docente("email-non-valida", "Mario", "Rossi")),
            () -> assertThrows(IllegalArgumentException.class, () -> new Docente("mario.rossi@unisa.it", null, "Rossi")),
            () -> assertThrows(IllegalArgumentException.class, () -> new Docente("mario.rossi@unisa.it", "  ", "Rossi")),
            () -> assertThrows(IllegalArgumentException.class, () -> new Docente("mario.rossi@unisa.it", "Mario", null)),
            () -> assertThrows(IllegalArgumentException.class, () -> new Docente("mario.rossi@unisa.it", "Mario", "  "))
        );
    }

    @Test
    public void testSetterValoriNonValidi() {
        Docente d = nuovoDocenteBase();
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> d.setNome(null)),
            () -> assertThrows(IllegalArgumentException.class, () -> d.setNome("   ")),
            () -> assertThrows(IllegalArgumentException.class, () -> d.setCognome(null)),
            () -> assertThrows(IllegalArgumentException.class, () -> d.setCognome("   "))
        );
    }

    // --- EQUALS, HASHCODE, COMPARETO, TOSTRING ---

    @Test
    public void testEquals() {
        Docente d = nuovoDocenteBase();
        Docente docenteUguale = new Docente("MARIO.ROSSI@UNISA.IT", "Altro", "Cognome");
        Docente docenteDiverso = new Docente("luigi.verdi@unisa.it", "Mario", "Rossi");

        assertEquals(d, docenteUguale);
        assertNotEquals(d, docenteDiverso);
        assertNotEquals(d, null);
    }

    @Test
    public void testHashCode() {
        Docente d = nuovoDocenteBase();
        Docente docenteUguale = new Docente("MARIO.ROSSI@UNISA.IT", "Altro", "Cognome");
        assertEquals(d.hashCode(), docenteUguale.hashCode());
    }

    @Test
    public void testCompareTo() {
        Docente d1 = new Docente("anna.neri@unisa.it", "Anna", "Neri");
        Docente d2 = new Docente("bruno.conti@unisa.it", "Bruno", "Conti");

        assertTrue(d1.compareTo(d2) < 0);
        assertTrue(d2.compareTo(d1) > 0);
        assertEquals(0, d1.compareTo(new Docente("ANNA.NERI@UNISA.IT", "A", "N")));
        assertThrows(NullPointerException.class, () -> d1.compareTo(null));
    }

    @Test
    public void testToString() {
        Docente d = nuovoDocenteBase();
        String expected = "Docente{email='mario.rossi@unisa.it', nome='Mario', cognome='Rossi'}";
        assertEquals(expected, d.toString());
    }
}