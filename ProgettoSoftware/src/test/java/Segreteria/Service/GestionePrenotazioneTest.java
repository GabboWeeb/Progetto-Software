/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Service;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gionb
 */
public class GestionePrenotazioneTest {
    
    public GestionePrenotazioneTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
    }
    
    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of validaEStandardizza method, of class GestionePrenotazione.
     */
    @Test
    public void testValidaEStandardizza() {
        System.out.println("validaEStandardizza");
        String denominazione = "";
        String tipoAttivita = "";
        Docente docente = null;
        Aula aula = null;
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        boolean ricorrente = false;
        GestionePrenotazione instance = null;
        Prenotazione expResult = null;
        Prenotazione result = instance.validaEStandardizza(denominazione, tipoAttivita, docente, aula, data, inizio, fine, ricorrente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPerCodice method, of class GestionePrenotazione.
     */
    @Test
    public void testGetPerCodice() {
        System.out.println("getPerCodice");
        String codice = "";
        GestionePrenotazione instance = null;
        Prenotazione expResult = null;
        Prenotazione result = instance.getPerCodice(codice);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of docenteDisponibile method, of class GestionePrenotazione.
     */
    @Test
    public void testDocenteDisponibile() {
        System.out.println("docenteDisponibile");
        String emailDocente = "";
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        boolean ricorrente = false;
        GestionePrenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.docenteDisponibile(emailDocente, data, inizio, fine, ricorrente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of aulaDisponibile method, of class GestionePrenotazione.
     */
    @Test
    public void testAulaDisponibile() {
        System.out.println("aulaDisponibile");
        String codice = "";
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        boolean ricorrente = false;
        GestionePrenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.aulaDisponibile(codice, data, inizio, fine, ricorrente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of filtraDocentiDisponibili method, of class GestionePrenotazione.
     */
    @Test
    public void testFiltraDocentiDisponibili() {
        System.out.println("filtraDocentiDisponibili");
        List<Docente> docenti = null;
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        boolean ricorrente = false;
        GestionePrenotazione instance = null;
        List<Docente> expResult = null;
        List<Docente> result = instance.filtraDocentiDisponibili(docenti, data, inizio, fine, ricorrente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of filtraAuleDisponibili method, of class GestionePrenotazione.
     */
    @Test
    public void testFiltraAuleDisponibili() {
        System.out.println("filtraAuleDisponibili");
        List<Aula> aule = null;
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        boolean ricorrente = false;
        GestionePrenotazione instance = null;
        List<Aula> expResult = null;
        List<Aula> result = instance.filtraAuleDisponibili(aule, data, inizio, fine, ricorrente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPrenotazioniInCorso method, of class GestionePrenotazione.
     */
    @Test
    public void testGetPrenotazioniInCorso() {
        System.out.println("getPrenotazioniInCorso");
        GestionePrenotazione instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.getPrenotazioniInCorso();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of cercaInCorso method, of class GestionePrenotazione.
     */
    @Test
    public void testCercaInCorso() {
        System.out.println("cercaInCorso");
        String testo = "";
        GestionePrenotazione instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.cercaInCorso(testo);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of contaPerDocente method, of class GestionePrenotazione.
     */
    @Test
    public void testContaPerDocente() {
        System.out.println("contaPerDocente");
        String emailDocente = "";
        GestionePrenotazione instance = null;
        int expResult = 0;
        int result = instance.contaPerDocente(emailDocente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of contaPerAula method, of class GestionePrenotazione.
     */
    @Test
    public void testContaPerAula() {
        System.out.println("contaPerAula");
        String codice = "";
        GestionePrenotazione instance = null;
        int expResult = 0;
        int result = instance.contaPerAula(codice);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuoviPerDocente method, of class GestionePrenotazione.
     */
    @Test
    public void testRimuoviPerDocente() {
        System.out.println("rimuoviPerDocente");
        String emailDocente = "";
        GestionePrenotazione instance = null;
        int expResult = 0;
        int result = instance.rimuoviPerDocente(emailDocente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuoviPerAula method, of class GestionePrenotazione.
     */
    @Test
    public void testRimuoviPerAula() {
        System.out.println("rimuoviPerAula");
        String codice = "";
        GestionePrenotazione instance = null;
        int expResult = 0;
        int result = instance.rimuoviPerAula(codice);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of pulisciPrenotazioniScadute method, of class GestionePrenotazione.
     */
    @Test
    public void testPulisciPrenotazioniScadute() {
        System.out.println("pulisciPrenotazioniScadute");
        GestionePrenotazione instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.pulisciPrenotazioniScadute();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTutti method, of class GestionePrenotazione.
     */
    @Test
    public void testGetTutti() {
        System.out.println("getTutti");
        GestionePrenotazione instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.getTutti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of aggiungi method, of class GestionePrenotazione.
     */
    @Test
    public void testAggiungi() {
        System.out.println("aggiungi");
        Prenotazione elemento = null;
        GestionePrenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.aggiungi(elemento);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuovi method, of class GestionePrenotazione.
     */
    @Test
    public void testRimuovi() {
        System.out.println("rimuovi");
        String id = "";
        GestionePrenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.rimuovi(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of salva method, of class GestionePrenotazione.
     */
    @Test
    public void testSalva() {
        System.out.println("salva");
        GestionePrenotazione instance = null;
        instance.salva();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of carica method, of class GestionePrenotazione.
     */
    @Test
    public void testCarica() {
        System.out.println("carica");
        GestionePrenotazione instance = null;
        instance.carica();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
