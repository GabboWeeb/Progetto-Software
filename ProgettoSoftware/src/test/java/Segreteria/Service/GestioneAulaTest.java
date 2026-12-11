/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Service;

import Segreteria.Model.Aula;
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
public class GestioneAulaTest {
    
    public GestioneAulaTest() {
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
     * Test of validaEStandardizza method, of class GestioneAula.
     */
    @Test
    public void testValidaEStandardizza() {
        System.out.println("validaEStandardizza");
        String nome = "";
        String edificio = "";
        String piano = "";
        int capienza = 0;
        GestioneAula instance = new GestioneAula();
        Aula expResult = null;
        Aula result = instance.validaEStandardizza(nome, edificio, piano, capienza);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of esisteCodice method, of class GestioneAula.
     */
    @Test
    public void testEsisteCodice() {
        System.out.println("esisteCodice");
        String codice = "";
        GestioneAula instance = new GestioneAula();
        boolean expResult = false;
        boolean result = instance.esisteCodice(codice);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of aggiungi method, of class GestioneAula.
     */
    @Test
    public void testAggiungi() {
        System.out.println("aggiungi");
        Aula elemento = null;
        GestioneAula instance = new GestioneAula();
        boolean expResult = false;
        boolean result = instance.aggiungi(elemento);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of modifica method, of class GestioneAula.
     */
    @Test
    public void testModifica() {
        System.out.println("modifica");
        Aula elemento = null;
        GestioneAula instance = new GestioneAula();
        boolean expResult = false;
        boolean result = instance.modifica(elemento);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuovi method, of class GestioneAula.
     */
    @Test
    public void testRimuovi() {
        System.out.println("rimuovi");
        String id = "";
        GestioneAula instance = new GestioneAula();
        boolean expResult = false;
        boolean result = instance.rimuovi(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTutti method, of class GestioneAula.
     */
    @Test
    public void testGetTutti() {
        System.out.println("getTutti");
        GestioneAula instance = new GestioneAula();
        List<Aula> expResult = null;
        List<Aula> result = instance.getTutti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of salva method, of class GestioneAula.
     */
    @Test
    public void testSalva() {
        System.out.println("salva");
        GestioneAula instance = new GestioneAula();
        instance.salva();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of carica method, of class GestioneAula.
     */
    @Test
    public void testCarica() {
        System.out.println("carica");
        GestioneAula instance = new GestioneAula();
        instance.carica();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPerCodice method, of class GestioneAula.
     */
    @Test
    public void testGetPerCodice() {
        System.out.println("getPerCodice");
        String codice = "";
        GestioneAula instance = new GestioneAula();
        Aula expResult = null;
        Aula result = instance.getPerCodice(codice);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
