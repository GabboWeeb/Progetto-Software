/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Service;

import Segreteria.Model.Docente;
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
public class GestioneDocenteTest {
    
    public GestioneDocenteTest() {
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
     * Test of validaEStandardizza method, of class GestioneDocente.
     */
    @Test
    public void testValidaEStandardizza() {
        System.out.println("validaEStandardizza");
        String nome = "";
        String cognome = "";
        String email = "";
        GestioneDocente instance = new GestioneDocente();
        Docente expResult = null;
        Docente result = instance.validaEStandardizza(nome, cognome, email);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of esisteEmail method, of class GestioneDocente.
     */
    @Test
    public void testEsisteEmail() {
        System.out.println("esisteEmail");
        String email = "";
        GestioneDocente instance = new GestioneDocente();
        boolean expResult = false;
        boolean result = instance.esisteEmail(email);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of aggiungi method, of class GestioneDocente.
     */
    @Test
    public void testAggiungi() {
        System.out.println("aggiungi");
        Docente elemento = null;
        GestioneDocente instance = new GestioneDocente();
        boolean expResult = false;
        boolean result = instance.aggiungi(elemento);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of modifica method, of class GestioneDocente.
     */
    @Test
    public void testModifica() {
        System.out.println("modifica");
        Docente elemento = null;
        GestioneDocente instance = new GestioneDocente();
        boolean expResult = false;
        boolean result = instance.modifica(elemento);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuovi method, of class GestioneDocente.
     */
    @Test
    public void testRimuovi() {
        System.out.println("rimuovi");
        String email = "";
        GestioneDocente instance = new GestioneDocente();
        boolean expResult = false;
        boolean result = instance.rimuovi(email);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTutti method, of class GestioneDocente.
     */
    @Test
    public void testGetTutti() {
        System.out.println("getTutti");
        GestioneDocente instance = new GestioneDocente();
        List<Docente> expResult = null;
        List<Docente> result = instance.getTutti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of salva method, of class GestioneDocente.
     */
    @Test
    public void testSalva() {
        System.out.println("salva");
        GestioneDocente instance = new GestioneDocente();
        instance.salva();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of carica method, of class GestioneDocente.
     */
    @Test
    public void testCarica() {
        System.out.println("carica");
        GestioneDocente instance = new GestioneDocente();
        instance.carica();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPerEmail method, of class GestioneDocente.
     */
    @Test
    public void testGetPerEmail() {
        System.out.println("getPerEmail");
        String email = "";
        GestioneDocente instance = new GestioneDocente();
        Docente expResult = null;
        Docente result = instance.getPerEmail(email);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
