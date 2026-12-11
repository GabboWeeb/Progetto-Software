/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Repository;

import Segreteria.Model.Prenotazione;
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
public class FilePrenotazioniTest {
    
    public FilePrenotazioniTest() {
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
     * Test of caricaTutti method, of class FilePrenotazioni.
     */
    @Test
    public void testCaricaTutti() {
        System.out.println("caricaTutti");
        FilePrenotazioni instance = null;
        List<Prenotazione> expResult = null;
        List<Prenotazione> result = instance.caricaTutti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of salvaTutti method, of class FilePrenotazioni.
     */
    @Test
    public void testSalvaTutti() {
        System.out.println("salvaTutti");
        List<Prenotazione> prenotazioni = null;
        FilePrenotazioni instance = null;
        instance.salvaTutti(prenotazioni);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
