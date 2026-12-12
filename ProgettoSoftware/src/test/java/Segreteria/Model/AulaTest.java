package Segreteria.Model;

import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test completa (100% statement/branch coverage) per la classe Aula.
 *
 * @author Segreteria
 */
public class AulaTest {

    private Aula nuovaAulaBase() {
        return new Aula("Aula 101", "Edificio A", "Piano 1", 30);
    }

    // --- COSTRUTTORI E VALIDAZIONI ---

    // Test 1.1.1
    @Test
    public void testCostruttoreAutoCodiceValido() {
        Aula a = new Aula("  Aula 101  ", "  Edificio A  ", "  Piano 1  ", 1);

        assertNotNull(a.getCodice());
        assertTrue(a.getCodice().matches("^AUL-[0-9A-F]{8}$"),
                "Il codice deve rispettare il formato AUL-XXXXXXXX");
        // Verifica trim sugli attributi testuali e valore minimo valido (1) per capienza
        assertEquals("Aula 101", a.getNome());
        assertEquals("Edificio A", a.getEdificio());
        assertEquals("Piano 1", a.getPiano());
        assertEquals(1, a.getCapienza());
    }

    // Test 1.1.2
    @Test
    public void testCostruttoreAutoCodiceUnivocita() {
        Aula a1 = nuovaAulaBase();
        Aula a2 = nuovaAulaBase();
        assertNotEquals(a1.getCodice(), a2.getCodice());
    }

    // Test 1.1.3
    @Test
    public void testCostruttoreConCodiceEsplicitoENormalizzazione() {
        Aula a = new Aula("  aul-1a2b3c4d  ", "  Lab Info  ", "  Edificio B  ", "  Piano Terra  ", 50);

        assertEquals("AUL-1A2B3C4D", a.getCodice());
        assertEquals("Lab Info", a.getNome());
        assertEquals("Edificio B", a.getEdificio());
        assertEquals("Piano Terra", a.getPiano());
        assertEquals(50, a.getCapienza());
    }

    // Test 1.1.4
    @Test
    public void testCostruttoreCodiceNonValido() {
        // Ramo valore == null
        IllegalArgumentException exNull = assertThrows(IllegalArgumentException.class,
                () -> new Aula(null, "Aula 101", "Edificio A", "Piano 1", 30));
        assertTrue(exNull.getMessage().contains("codice"));

        // Ramo valore.trim().isEmpty()
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("", "Aula 101", "Edificio A", "Piano 1", 30));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("   \t\n  ", "Aula 101", "Edificio A", "Piano 1", 30));
    }

    // Test 1.1.5
    @Test
    public void testCostruttoreNomeNonValido() {
        IllegalArgumentException exNull = assertThrows(IllegalArgumentException.class,
                () -> new Aula(null, "Edificio A", "Piano 1", 30));
        assertTrue(exNull.getMessage().contains("nome"));

        assertThrows(IllegalArgumentException.class,
                () -> new Aula("", "Edificio A", "Piano 1", 30));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("   ", "Edificio A", "Piano 1", 30));
    }

    // Test 1.1.6
    @Test
    public void testCostruttoreEdificioNonValido() {
        IllegalArgumentException exNull = assertThrows(IllegalArgumentException.class,
                () -> new Aula("Aula 101", null, "Piano 1", 30));
        assertTrue(exNull.getMessage().contains("edificio"));

        assertThrows(IllegalArgumentException.class,
                () -> new Aula("Aula 101", "", "Piano 1", 30));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("Aula 101", "   ", "Piano 1", 30));
    }

    // Test 1.1.7 
    @Test
    public void testCostruttorePianoNonValido() {
        IllegalArgumentException exNull = assertThrows(IllegalArgumentException.class,
                () -> new Aula("Aula 101", "Edificio A", null, 30));
        assertTrue(exNull.getMessage().contains("piano"));

        assertThrows(IllegalArgumentException.class,
                () -> new Aula("Aula 101", "Edificio A", "", 30));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("Aula 101", "Edificio A", "   ", 30));
    }

    // Test 1.1.8
    @Test
    public void testCostruttoreCapienzaNonValida() {
        // Boundary: 0 e valori negativi
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("Aula 101", "Edificio A", "Piano 1", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("Aula 101", "Edificio A", "Piano 1", -1));
        assertThrows(IllegalArgumentException.class,
                () -> new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", Integer.MIN_VALUE));
    }

    // --- SETTER (CASI VALIDI E INVALIDI) ---

    // Test 1.1.9 
    @Test
    public void testSetNomeValidoENonValido() {
        Aula a = nuovaAulaBase();

        a.setNome("  Aula Magna  ");
        assertEquals("Aula Magna", a.getNome());

        assertThrows(IllegalArgumentException.class, () -> a.setNome(null));
        assertThrows(IllegalArgumentException.class, () -> a.setNome(""));
        assertThrows(IllegalArgumentException.class, () -> a.setNome("   "));
        // Verifica che lo stato precedente non sia stato corrotto
        assertEquals("Aula Magna", a.getNome());
    }

    // Test 1.1.10
    @Test
    public void testSetEdificioValidoENonValido() {
        Aula a = nuovaAulaBase();

        a.setEdificio("  Edificio C  ");
        assertEquals("Edificio C", a.getEdificio());

        assertThrows(IllegalArgumentException.class, () -> a.setEdificio(null));
        assertThrows(IllegalArgumentException.class, () -> a.setEdificio(""));
        assertThrows(IllegalArgumentException.class, () -> a.setEdificio("   "));
        assertEquals("Edificio C", a.getEdificio());
    }

    // Test 1.1.11
    @Test
    public void testSetPianoValidoENonValido() {
        Aula a = nuovaAulaBase();

        a.setPiano("  Piano 5  ");
        assertEquals("Piano 5", a.getPiano());

        assertThrows(IllegalArgumentException.class, () -> a.setPiano(null));
        assertThrows(IllegalArgumentException.class, () -> a.setPiano(""));
        assertThrows(IllegalArgumentException.class, () -> a.setPiano("   "));
        assertEquals("Piano 5", a.getPiano());
    }

    // Test 1.1.11 
    @Test
    public void testSetCapienzaValidaENonValida() {
        Aula a = nuovaAulaBase();

        a.setCapienza(1); // Valore minimo consentito
        assertEquals(1, a.getCapienza());

        a.setCapienza(250);
        assertEquals(250, a.getCapienza());

        assertThrows(IllegalArgumentException.class, () -> a.setCapienza(0));
        assertThrows(IllegalArgumentException.class, () -> a.setCapienza(-20));
        assertEquals(250, a.getCapienza());
    }

    // --- EQUALS, HASHCODE, COMPARETO, TOSTRING ---

    // Test 1.1.12
    @Test
    public void testEqualsTuttiIRami() {
        Aula a = new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 30);
        Aula stessaIstanza = a;
        Aula stessoCodiceDiversiDati = new Aula("aul-00000001", "Altro Nome", "Altro Edificio", "Altro Piano", 90);
        Aula codiceDiverso = new Aula("AUL-99999999", "Aula 101", "Edificio A", "Piano 1", 30);

        // Ramo 1: obj == null
        assertFalse(a.equals(null));

        // Ramo 2: this == obj
        assertTrue(a.equals(stessaIstanza));

        // Ramo 3: !(obj instanceof Aula)
        assertFalse(a.equals("AUL-00000001"));
        assertFalse(a.equals(new Object()));

        // Ramo 4: confronto campo codice (true e false)
        assertTrue(a.equals(stessoCodiceDiversiDati));
        assertFalse(a.equals(codiceDiverso));
    }

    // Test 1.1.13
    @Test
    public void testHashCode() {
        Aula a = new Aula("AUL-00000001", "Aula 101", "Edificio A", "Piano 1", 30);
        Aula aulaUguale = new Aula("aul-00000001", "Altro Nome", "Altro Edificio", "Altro Piano", 90);

        assertEquals(a.hashCode(), aulaUguale.hashCode());
    }

    // Test 1.1.14
    @Test
    public void testCompareTo() {
        Aula aulaA = new Aula("AUL-00000001", "N", "E", "P", 10);
        Aula aulaB = new Aula("AUL-00000002", "N", "E", "P", 10);
        Aula aulaAUguale = new Aula("aul-00000001", "Altro", "Altro", "Altro", 50);

        assertTrue(aulaA.compareTo(aulaB) < 0);
        assertTrue(aulaB.compareTo(aulaA) > 0);
        assertEquals(0, aulaA.compareTo(aulaAUguale));
        assertThrows(NullPointerException.class, () -> aulaA.compareTo(null));
    }

    // Test 1.1.15
    @Test
    public void testToString() {
        Aula a = new Aula("AUL-1234ABCD", "Aula 101", "Edificio A", "Piano 1", 30);
        String expected = "Aula{codice='AUL-1234ABCD', nome='Aula 101', edificio='Edificio A', piano='Piano 1', capienza=30}";
        assertEquals(expected, a.toString());
    }

    // --- SERIALIZZAZIONE ---

    // Test 1.1.16
    @Test
    public void testSerializzazione() throws IOException, ClassNotFoundException {
        Aula originale = new Aula("AUL-ABCDEF12", "Aula Magna", "Edificio Centrale", "Piano Terra", 300);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(originale);
        }

        Aula deserializzata;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserializzata = (Aula) ois.readObject();
        }

        assertEquals(originale, deserializzata);
        assertEquals(originale.getCodice(), deserializzata.getCodice());
        assertEquals(originale.getNome(), deserializzata.getNome());
        assertEquals(originale.getEdificio(), deserializzata.getEdificio());
        assertEquals(originale.getPiano(), deserializzata.getPiano());
        assertEquals(originale.getCapienza(), deserializzata.getCapienza());
    }
}