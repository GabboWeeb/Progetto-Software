/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
public class PrenotazioneTest {
    
    public PrenotazioneTest() {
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
     * Test of getCodice method, of class Prenotazione.
     */
    @Test
    public void testGetCodice() {
        System.out.println("getCodice");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getCodice();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTipoAttivita method, of class Prenotazione.
     */
    @Test
    public void testGetTipoAttivita() {
        System.out.println("getTipoAttivita");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getTipoAttivita();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDenominazione method, of class Prenotazione.
     */
    @Test
    public void testGetDenominazione() {
        System.out.println("getDenominazione");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.getDenominazione();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getDocente method, of class Prenotazione.
     */
    @Test
    public void testGetDocente() {
        System.out.println("getDocente");
        Prenotazione instance = null;
        Docente expResult = null;
        Docente result = instance.getDocente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAula method, of class Prenotazione.
     */
    @Test
    public void testGetAula() {
        System.out.println("getAula");
        Prenotazione instance = null;
        Aula expResult = null;
        Aula result = instance.getAula();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getData method, of class Prenotazione.
     */
    @Test
    public void testGetData() {
        System.out.println("getData");
        Prenotazione instance = null;
        LocalDate expResult = null;
        LocalDate result = instance.getData();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOraInizio method, of class Prenotazione.
     */
    @Test
    public void testGetOraInizio() {
        System.out.println("getOraInizio");
        Prenotazione instance = null;
        LocalTime expResult = null;
        LocalTime result = instance.getOraInizio();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOraFine method, of class Prenotazione.
     */
    @Test
    public void testGetOraFine() {
        System.out.println("getOraFine");
        Prenotazione instance = null;
        LocalTime expResult = null;
        LocalTime result = instance.getOraFine();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isRicorrente method, of class Prenotazione.
     */
    @Test
    public void testIsRicorrente() {
        System.out.println("isRicorrente");
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.isRicorrente();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isScaduta method, of class Prenotazione.
     */
    @Test
    public void testIsScaduta() {
        System.out.println("isScaduta");
        LocalDateTime adesso = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.isScaduta(adesso);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of isInCorso method, of class Prenotazione.
     */
    @Test
    public void testIsInCorso() {
        System.out.println("isInCorso");
        LocalDateTime adesso = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.isInCorso(adesso);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of siSovrappone method, of class Prenotazione.
     */
    @Test
    public void testSiSovrappone() {
        System.out.println("siSovrappone");
        LocalDate data = null;
        LocalTime inizio = null;
        LocalTime fine = null;
        boolean ricorrente = false;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.siSovrappone(data, inizio, fine, ricorrente);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of equals method, of class Prenotazione.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Object obj = null;
        Prenotazione instance = null;
        boolean expResult = false;
        boolean result = instance.equals(obj);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of hashCode method, of class Prenotazione.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        Prenotazione instance = null;
        int expResult = 0;
        int result = instance.hashCode();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of compareTo method, of class Prenotazione.
     */
    @Test
    public void testCompareTo() {
        System.out.println("compareTo");
        Prenotazione other = null;
        Prenotazione instance = null;
        int expResult = 0;
        int result = instance.compareTo(other);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class Prenotazione.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        Prenotazione instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
