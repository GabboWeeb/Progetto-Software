package Segreteria.Repository;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

public class FilePrenotazioniTest {

    private FilePrenotazioni repository;
    private Docente docente;
    private Aula aula;
    private Prenotazione p1;
    private Prenotazione p2;

    private final Path file = Paths.get(
            "src", "main", "resources", "Prenotazioni.csv");

    private final Path temporaneo =
            file.resolveSibling("Prenotazioni.csv.tmp");

    private final String intestazione =
            "codice;tipoAttivita;denominazione;emailDocente;"
            + "codiceAula;data;oraInizio;oraFine;ricorrente";

    private String rigaValida;

    private byte[] backup;
    private byte[] backupTemporaneo;

    private void setUp() throws Exception {

        docente = new Docente(
                "mario.rossi@unisa.it", "Mario", "Rossi");

        aula = new Aula(
                "AUL-001", "Aula 1", "F1", "1", 100);

        repository = new FilePrenotazioni(
                email -> docente.getEmail().equals(email) ? docente : null,
                codice -> aula.getCodice().equals(codice) ? aula : null
        );

        p1 = creaPrenotazione("PRE-001", "Informatica", false);
        p2 = creaPrenotazione("PRE-002", "Matematica", true);

        rigaValida = p1.getCodice()
                + ";" + p1.getTipoAttivita()
                + ";" + p1.getDenominazione()
                + ";" + docente.getEmail()
                + ";" + aula.getCodice()
                + ";" + p1.getData()
                + ";" + p1.getOraInizio()
                + ";" + p1.getOraFine()
                + ";false";

        backup = Files.exists(file)
                ? Files.readAllBytes(file) : null;

        backupTemporaneo = Files.exists(temporaneo)
                ? Files.readAllBytes(temporaneo) : null;

        Files.createDirectories(file.getParent());
        Files.deleteIfExists(file);
        Files.deleteIfExists(temporaneo);
    }

    private void tearDown() throws Exception {
        if (backup != null) {
            Files.write(file, backup);
        } else {
            Files.deleteIfExists(file);
        }

        if (backupTemporaneo != null) {
            Files.write(temporaneo, backupTemporaneo);
        } else {
            Files.deleteIfExists(temporaneo);
        }
    }

    // Esegue il test e ripristina i file
    private void eseguiTest(Executable test) throws Throwable {
        setUp();
        try {
            test.execute();
        } finally {
            tearDown();
        }
    }

    // Crea una prenotazione di prova
    private Prenotazione creaPrenotazione(
            String codice, String denominazione, boolean ricorrente) {

        return new Prenotazione(
                codice, "Lezione", denominazione,
                docente, aula,
                LocalDate.now().plusDays(30),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                ricorrente
        );
    }

    // Scrive manualmente il contenuto del CSV
    private void scriviCSV(String... righe) throws Exception {
        List<String> contenuto = new ArrayList<>();
        contenuto.add(intestazione);
        contenuto.addAll(Arrays.asList(righe));

        Files.write(file, contenuto, StandardCharsets.UTF_8);
    }

    // ==============================
    // TEST DEL COSTRUTTORE
    // ==============================

    // FP01 - Costruttore valido
    @Test
    public void testCostruttore() {
        assertNotNull(new FilePrenotazioni(
                email -> null, codice -> null));
    }

    // FP02 - Funzione docente nulla
    @Test
    public void testCostruttoreDocenteNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new FilePrenotazioni(null, codice -> null);
        });
    }

    // FP03 - Funzione aula nulla
    @Test
    public void testCostruttoreAulaNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new FilePrenotazioni(email -> null, null);
        });
    }

    // FP04 - Entrambe le funzioni nulle
    @Test
    public void testCostruttoreEntrambeNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new FilePrenotazioni(null, null);
        });
    }

    // ==============================
    // TEST DEL CARICAMENTO
    // ==============================

    // FP05 - File inesistente
    @Test
    public void testCaricamentoFileInesistente() throws Throwable {
        eseguiTest(() -> {
            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP06 - File vuoto
    @Test
    public void testCaricamentoFileVuoto() throws Throwable {
        eseguiTest(() -> {
            Files.createFile(file);

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP07 - File con sola intestazione
    @Test
    public void testCaricamentoSoloIntestazione() throws Throwable {
        eseguiTest(() -> {
            scriviCSV();

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP08 - Prenotazioni valide
    @Test
    public void testCaricamentoPrenotazioni() throws Throwable {
        eseguiTest(() -> {
            repository.salvaTutti(Arrays.asList(p1, p2));

            assertEquals(2, repository.caricaTutti().size());
        });
    }

    // FP09 - Righe vuote
    @Test
    public void testCaricamentoRigheVuote() throws Throwable {
        eseguiTest(() -> {
            scriviCSV("", rigaValida, "", "   ");

            assertEquals(1, repository.caricaTutti().size());
        });
    }

    // FP10 - Colonne insufficienti
    @Test
    public void testCaricamentoColonneInsufficienti() throws Throwable {
        eseguiTest(() -> {
            scriviCSV("PRE-001;Lezione;Informatica");

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP11 - Colonne eccessive
    @Test
    public void testCaricamentoColonneEccessive() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida + ";campoExtra");

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP12 - Data non valida
    @Test
    public void testCaricamentoDataNonValida() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida.replace(
                    p1.getData().toString(), "2027-02-30"));

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP13 - Orario non valido
    @Test
    public void testCaricamentoOrarioNonValido() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida.replace("09:00", "25:00"));

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP14 - Prenotazione ricorrente
    @Test
    public void testCaricamentoRicorrenteTrue() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida.replace("false", "true"));

            assertTrue(repository.caricaTutti().get(0).isRicorrente());
        });
    }

    // FP15 - Prenotazione non ricorrente
    @Test
    public void testCaricamentoRicorrenteFalse() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida);

            assertFalse(repository.caricaTutti().get(0).isRicorrente());
        });
    }

    // FP16 - Booleano maiuscolo
    @Test
    public void testCaricamentoBooleanoMaiuscolo() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida.replace("false", "TRUE"));

            assertTrue(repository.caricaTutti().get(0).isRicorrente());
        });
    }

    // FP17 - Booleano non valido
    @Test
    public void testCaricamentoBooleanoNonValido() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida.replace("false", "si"));

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP18 - Docente inesistente
    @Test
    public void testCaricamentoDocenteInesistente() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida.replace(
                    docente.getEmail(), "inesistente@unisa.it"));

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP19 - Aula inesistente
    @Test
    public void testCaricamentoAulaInesistente() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida.replace(
                    aula.getCodice(), "AUL-999"));

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // FP20 - Righe valide e non valide
    @Test
    public void testCaricamentoRigheMiste() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(
                    "rigaNonValida",
                    rigaValida,
                    rigaValida.replace("09:00", "25:00")
            );

            assertEquals(1, repository.caricaTutti().size());
        });
    }

    // FP22 - Associazione docente e aula
    @Test
    public void testAssociazioniPrenotazione() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida);

            Prenotazione risultato =
                    repository.caricaTutti().get(0);

            assertSame(docente, risultato.getDocente());
            assertSame(aula, risultato.getAula());
        });
    }

    // Intervallo temporale non valido
    @Test
    public void testIntervalloOrarioNonValido() throws Throwable {
        eseguiTest(() -> {
            scriviCSV(rigaValida.replace("09:00", "12:00"));

            assertTrue(repository.caricaTutti().isEmpty());
        });
    }

    // ==============================
    // TEST DEL SALVATAGGIO
    // ==============================

    // FP23 - Salvataggio prenotazioni
    @Test
    public void testSalvataggioPrenotazioni() throws Throwable {
        eseguiTest(() -> {
            repository.salvaTutti(Arrays.asList(p1, p2));

            assertTrue(Files.exists(file));

            List<String> righe = Files.readAllLines(
                    file, StandardCharsets.UTF_8);

            assertEquals(3, righe.size());
            assertEquals(intestazione, righe.get(0));
        });
    }

    // FP24 - Lista vuota
    @Test
    public void testSalvataggioListaVuota() throws Throwable {
        eseguiTest(() -> {
            repository.salvaTutti(new ArrayList<Prenotazione>());

            List<String> righe = Files.readAllLines(
                    file, StandardCharsets.UTF_8);

            assertEquals(1, righe.size());
            assertEquals(intestazione, righe.get(0));
        });
    }

    // FP25 - Lista nulla
    @Test
    public void testSalvataggioListaNull() {
        FilePrenotazioni r = new FilePrenotazioni(
                email -> null, codice -> null);

        assertThrows(IllegalArgumentException.class, () -> {
            r.salvaTutti(null);
        });
    }

    // FP26 - Elementi nulli
    @Test
    public void testSalvataggioElementiNull() throws Throwable {
        eseguiTest(() -> {
            repository.salvaTutti(Arrays.asList(p1, null, p2));

            assertEquals(2, repository.caricaTutti().size());
        });
    }

    // FP27 - Sovrascrittura file
    @Test
    public void testSovrascritturaFile() throws Throwable {
        eseguiTest(() -> {
            repository.salvaTutti(Arrays.asList(p1, p2));
            repository.salvaTutti(Arrays.asList(p2));

            List<Prenotazione> risultato = repository.caricaTutti();

            assertEquals(1, risultato.size());
            assertEquals(p2.getCodice(), risultato.get(0).getCodice());
        });
    }

    // FP29 - Separatore nella denominazione
    @Test
    public void testSalvataggioSeparatore() throws Throwable {
        eseguiTest(() -> {
            Prenotazione p = creaPrenotazione(
                    "PRE-003", "Java; Informatica", false);

            repository.salvaTutti(Arrays.asList(p));

            String riga = Files.readAllLines(
                    file, StandardCharsets.UTF_8).get(1);

            assertTrue(riga.contains("\"Java; Informatica\""));

            assertEquals(p.getDenominazione(),
                    repository.caricaTutti().get(0).getDenominazione());
        });
    }

    // FP30 - Virgolette nella denominazione
    @Test
    public void testSalvataggioVirgolette() throws Throwable {
        eseguiTest(() -> {
            Prenotazione p = creaPrenotazione(
                    "PRE-003", "Corso \"Java\"", false);

            repository.salvaTutti(Arrays.asList(p));

            String riga = Files.readAllLines(
                    file, StandardCharsets.UTF_8).get(1);

            assertTrue(riga.contains("\"Corso \"\"Java\"\"\""));

            assertEquals(p.getDenominazione(),
                    repository.caricaTutti().get(0).getDenominazione());
        });
    }

    // FP31 - Ritorno a capo
    @Test
    public void testSalvataggioRitornoACapo() throws Throwable {
        eseguiTest(() -> {
            Prenotazione p = creaPrenotazione(
                    "PRE-003", "Corso\nJava", false);

            repository.salvaTutti(Arrays.asList(p));

            assertEquals("Corso Java",
                    repository.caricaTutti().get(0).getDenominazione());
        });
    }

    // FP33 - Eliminazione file temporaneo
    @Test
    public void testFileTemporaneo() throws Throwable {
        eseguiTest(() -> {
            repository.salvaTutti(Arrays.asList(p1));

            assertTrue(Files.exists(file));
            assertFalse(Files.exists(temporaneo));
        });
    }

    // ==============================
    // TEST COMBINATI
    // ==============================

    // FP34 - Salvataggio e caricamento
    @Test
    public void testSalvataggioECaricamento() throws Throwable {
        eseguiTest(() -> {
            repository.salvaTutti(Arrays.asList(p1));

            Prenotazione risultato =
                    repository.caricaTutti().get(0);

            assertEquals(p1.getCodice(), risultato.getCodice());
            assertEquals(p1.getTipoAttivita(), risultato.getTipoAttivita());
            assertEquals(p1.getDenominazione(), risultato.getDenominazione());
            assertEquals(p1.getDocente(), risultato.getDocente());
            assertEquals(p1.getAula(), risultato.getAula());
            assertEquals(p1.getData(), risultato.getData());
            assertEquals(p1.getOraInizio(), risultato.getOraInizio());
            assertEquals(p1.getOraFine(), risultato.getOraFine());
            assertEquals(p1.isRicorrente(), risultato.isRicorrente());
        });
    }

    // FP35 - Caratteri speciali
    @Test
    public void testCaratteriSpeciali() throws Throwable {
        eseguiTest(() -> {
            Prenotazione p = creaPrenotazione(
                    "PRE-003", "Corso \"Java\"; Informatica", false);

            repository.salvaTutti(Arrays.asList(p));

            assertEquals(p.getDenominazione(),
                    repository.caricaTutti().get(0).getDenominazione());
        });
    }

    // FP36 - Codifica UTF-8
    @Test
    public void testCodificaUTF8() throws Throwable {
        eseguiTest(() -> {
            Prenotazione p = creaPrenotazione(
                    "PRE-003", "Probabilità e Statistica", false);

            repository.salvaTutti(Arrays.asList(p));

            assertEquals(p.getDenominazione(),
                    repository.caricaTutti().get(0).getDenominazione());
        });
    }

    // Verifica integrita' del file
    @Test
    public void testIntegritaFile() throws Throwable {
        eseguiTest(() -> {
            repository.salvaTutti(Arrays.asList(p1, p2));

            byte[] prima = Files.readAllBytes(file);

            repository.caricaTutti();

            byte[] dopo = Files.readAllBytes(file);

            assertArrayEquals(prima, dopo);
        });
    }
}