package Segreteria.Model;

import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test completa (100% statement/branch coverage) per la classe Docente.
 *
 * @author Segreteria
 */
public class DocenteTest {

    private Docente nuovoDocenteBase() {
        return new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    // --- COSTRUTTORE E VALIDAZIONI ---

    // Test 1.2.1
    @Test
    public void testCostruttoreValidoENormalizzazione() {
        Docente d = new Docente("  MARIO.Rossi123@Dip.Unisa.IT  ", "  Mario  ", "  Rossi  ");

        assertEquals("mario.rossi123@dip.unisa.it", d.getEmail());
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
    }

    // Test 1.2.2
    @Test
    public void testCostruttoreEmailNullaOVuota() {
        // Ramo valore == null in validaTesto
        IllegalArgumentException exNull = assertThrows(IllegalArgumentException.class,
                () -> new Docente(null, "Mario", "Rossi"));
        assertTrue(exNull.getMessage().contains("email"));

        // Ramo valore.trim().isEmpty() in validaTesto
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("   \t\n  ", "Mario", "Rossi"));
    }

    // Test 1.2.3
    @Test
    public void testCostruttoreEmailFormatoNonValido() {
        // Ramo !pulita.matches(EMAIL_REGEX) in validaEmail
        String[] emailNonValide = {
                "mariorossi.unisa.it",      // Senza @
                "@unisa.it",                // Parte locale mancante
                "mario@",                   // Dominio mancante
                "mario@unisa",              // Punto nel dominio mancante
                "mario@unisa.",             // Estensione dopo il punto mancante
                "mario@.it",                // Nome dominio mancante tra @ e .
                "mario@@unisa.it",          // Doppio @
                "mario@rossi@unisa.it",     // Più simboli @
                "mario rossi@unisa.it",     // Spazio nella parte locale
                "mario@uni sa.it"           // Spazio nel dominio
        };

        for (String emailErrata : emailNonValide) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> new Docente(emailErrata, "Mario", "Rossi"),
                    "Dovrebbe rifiutare l'email: " + emailErrata);
            assertTrue(ex.getMessage().contains("non ha un formato valido"));
        }
    }

    // Test 1.2.4
    @Test
    public void testCostruttoreNomeNonValido() {
        IllegalArgumentException exNull = assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", null, "Rossi"));
        assertTrue(exNull.getMessage().contains("nome"));

        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", "", "Rossi"));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", "   ", "Rossi"));
    }

    // Test 1.2.5
    @Test
    public void testCostruttoreCognomeNonValido() {
        IllegalArgumentException exNull = assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", "Mario", null));
        assertTrue(exNull.getMessage().contains("cognome"));

        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", "Mario", ""));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", "Mario", "   "));
    }

    // --- SETTER (CASI VALIDI E INVALIDI) ---

    // Test 1.2.6
    @Test
    public void testSetNomeValidoENonValido() {
        Docente d = nuovoDocenteBase();

        d.setNome("  Luigi  ");
        assertEquals("Luigi", d.getNome());

        assertThrows(IllegalArgumentException.class, () -> d.setNome(null));
        assertThrows(IllegalArgumentException.class, () -> d.setNome(""));
        assertThrows(IllegalArgumentException.class, () -> d.setNome("   "));
        // Verifica che lo stato precedente non sia stato alterato
        assertEquals("Luigi", d.getNome());
    }

    // Test 1.2.7
    @Test
    public void testSetCognomeValidoENonValido() {
        Docente d = nuovoDocenteBase();

        d.setCognome("  Verdi  ");
        assertEquals("Verdi", d.getCognome());

        assertThrows(IllegalArgumentException.class, () -> d.setCognome(null));
        assertThrows(IllegalArgumentException.class, () -> d.setCognome(""));
        assertThrows(IllegalArgumentException.class, () -> d.setCognome("   "));
        assertEquals("Verdi", d.getCognome());
    }

    // --- EQUALS, HASHCODE, COMPARETO, TOSTRING ---

    // Test 1.2.8
    @Test
    public void testEqualsTuttiIRami() {
        Docente d = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente stessaIstanza = d;
        Docente stessaEmailCaseDiverso = new Docente("MARIO.ROSSI@UNISA.IT", "Altro", "Docente");
        Docente emailDiversa = new Docente("luigi.verdi@unisa.it", "Mario", "Rossi");

        // Ramo 1: obj == null
        assertFalse(d.equals(null));

        // Ramo 2: this == obj
        assertTrue(d.equals(stessaIstanza));

        // Ramo 3: !(obj instanceof Docente)
        assertFalse(d.equals("mario.rossi@unisa.it"));
        assertFalse(d.equals(new Object()));

        // Ramo 4: confronto campo email (true e false)
        assertTrue(d.equals(stessaEmailCaseDiverso));
        assertFalse(d.equals(emailDiversa));
    }

    // Test 1.2.9
    @Test
    public void testHashCode() {
        Docente d1 = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("MARIO.ROSSI@UNISA.IT", "Altro", "Nome");

        assertEquals(d1.hashCode(), d2.hashCode());
    }

    // Test 1.2.10
    @Test
    public void testCompareToTuttiIRami() {
        // Ramo 1: other == null
        Docente base = nuovoDocenteBase();
        assertThrows(NullPointerException.class, () -> base.compareTo(null));

        // Ramo 2: cognomi diversi (cmp != 0 al primo controllo)
        Docente bianchi = new Docente("a.bianchi@unisa.it", "Luca", "Bianchi");
        Docente rossi = new Docente("z.rossi@unisa.it", "Andrea", "Rossi");
        assertTrue(bianchi.compareTo(rossi) < 0);
        assertTrue(rossi.compareTo(bianchi) > 0);

        // Ramo 3: stesso cognome (case-insensitive), nomi diversi (cmp != 0 al secondo controllo)
        Docente annaRossi = new Docente("z.rossi@unisa.it", "Anna", "rossi");
        Docente marioRossi = new Docente("a.rossi@unisa.it", "Mario", "ROSSI");
        assertTrue(annaRossi.compareTo(marioRossi) < 0);
        assertTrue(marioRossi.compareTo(annaRossi) > 0);

        // Ramo 4: stesso cognome e stesso nome (case-insensitive), email diverse (tie-breaker finale)
        Docente marioRossi1 = new Docente("a.rossi@unisa.it", "mario", "rossi");
        Docente marioRossi2 = new Docente("m.rossi@unisa.it", "MARIO", "ROSSI");
        assertTrue(marioRossi1.compareTo(marioRossi2) < 0);
        assertTrue(marioRossi2.compareTo(marioRossi1) > 0);

        // Ramo 5: identici su tutti e tre i campi (ritorna 0)
        Docente marioRossiClone = new Docente("M.ROSSI@UNISA.IT", "Mario", "Rossi");
        assertEquals(0, marioRossi2.compareTo(marioRossiClone));
    }

    // Test 1.2.11
    @Test
    public void testToString() {
        Docente d = new Docente("MARIO.ROSSI@UNISA.IT", "Mario", "Rossi");
        String expected = "Docente{email='mario.rossi@unisa.it', nome='Mario', cognome='Rossi'}";
        assertEquals(expected, d.toString());
    }

    // --- SERIALIZZAZIONE ---

    // Test 1.2.12
    @Test
    public void testSerializzazione() throws IOException, ClassNotFoundException {
        Docente originale = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(originale);
        }

        Docente deserializzato;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserializzato = (Docente) ois.readObject();
        }

        assertEquals(originale, deserializzato);
        assertEquals(originale.getEmail(), deserializzato.getEmail());
        assertEquals(originale.getNome(), deserializzato.getNome());
        assertEquals(originale.getCognome(), deserializzato.getCognome());
    }
}