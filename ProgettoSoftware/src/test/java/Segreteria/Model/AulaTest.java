package Segreteria.Model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per la classe Aula (istanze locali per metodo).
 * @author gionb
 */
public class AulaTest {

    private Aula nuovaAulaBase() {
        return new Aula("Aula 101", "Edificio A", "Piano 1", 30);
    }

    // --- GETTER ---

    @Test
    public void testGetCodice() {
        Aula a = nuovaAulaBase();
        assertNotNull(a.getCodice());
        assertTrue(a.getCodice().startsWith("AUL-"));
    }

    @Test
    public void testGetNome() {
        Aula a = nuovaAulaBase();
        assertEquals("Aula 101", a.getNome());
    }

    @Test
    public void testGetEdificio() {
        Aula a = nuovaAulaBase();
        assertEquals("Edificio A", a.getEdificio());
    }

    @Test
    public void testGetPiano() {
        Aula a = nuovaAulaBase();
        assertEquals("Piano 1", a.getPiano());
    }

    @Test
    public void testGetCapienza() {
        Aula a = nuovaAulaBase();
        assertEquals(30, a.getCapienza());
    }

    // --- SETTER ---

    @Test
    public void testSetNome() {
        Aula a = nuovaAulaBase();
        a.setNome("Aula Nuova");
        assertEquals("Aula Nuova", a.getNome());
    }

    @Test
    public void testSetEdificio() {
        Aula a = nuovaAulaBase();
        a.setEdificio("Edificio B");
        assertEquals("Edificio B", a.getEdificio());
    }

    @Test
    public void testSetPiano() {
        Aula a = nuovaAulaBase();
        a.setPiano("Piano 5");
        assertEquals("Piano 5", a.getPiano());
    }

    @Test
    public void testSetCapienza() {
        Aula a = nuovaAulaBase();
        a.setCapienza(100);
        assertEquals(100, a.getCapienza());
    }

    // --- EQUALS, HASHCODE, COMPARETO, TOSTRING ---

    @Test
    public void testEquals() {
        Aula a = nuovaAulaBase();
        Aula aulaUguale = new Aula(a.getCodice(), "Altro Nome", "Altro Edificio", "Altro Piano", 90);
        Aula aulaDiversa = new Aula("AUL-99999999", "Aula 101", "Edificio A", "Piano 1", 30);

        assertEquals(a, aulaUguale);
        assertNotEquals(a, aulaDiversa);
        assertNotEquals(a, null);
    }

    @Test
    public void testHashCode() {
        Aula a = nuovaAulaBase();
        Aula aulaUguale = new Aula(a.getCodice(), "Altro Nome", "Altro Edificio", "Altro Piano", 90);
        assertEquals(a.hashCode(), aulaUguale.hashCode());
    }

    @Test
    public void testCompareTo() {
        Aula aulaA = new Aula("AUL-00000001", "N", "E", "P", 10);
        Aula aulaB = new Aula("AUL-00000002", "N", "E", "P", 10);

        assertTrue(aulaA.compareTo(aulaB) < 0);
        assertTrue(aulaB.compareTo(aulaA) > 0);
        assertEquals(0, aulaA.compareTo(new Aula("AUL-00000001", "N", "E", "P", 10)));
        assertThrows(NullPointerException.class, () -> aulaA.compareTo(null));
    }

    @Test
    public void testToString() {
        Aula a = nuovaAulaBase();
        String expected = "Aula{codice='" + a.getCodice() + "', nome='Aula 101', edificio='Edificio A', piano='Piano 1', capienza=30}";
        assertEquals(expected, a.toString());
    }
}