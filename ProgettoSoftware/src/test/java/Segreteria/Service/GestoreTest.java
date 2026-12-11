/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Service;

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
public class GestoreTest {
    
    public GestoreTest() {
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
     * Test of getTutti method, of class Gestore.
     */
    @Test
    public void testGetTutti() {
        System.out.println("getTutti");
        Gestore instance = new GestoreImpl();
        List expResult = null;
        List result = instance.getTutti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of aggiungi method, of class Gestore.
     */
    @Test
    public void testAggiungi() {
        System.out.println("aggiungi");
        Object elemento = null;
        Gestore instance = new GestoreImpl();
        boolean expResult = false;
        boolean result = instance.aggiungi(elemento);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rimuovi method, of class Gestore.
     */
    @Test
    public void testRimuovi() {
        System.out.println("rimuovi");
        Object id = null;
        Gestore instance = new GestoreImpl();
        boolean expResult = false;
        boolean result = instance.rimuovi(id);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of salva method, of class Gestore.
     */
    @Test
    public void testSalva() {
        System.out.println("salva");
        Gestore instance = new GestoreImpl();
        instance.salva();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of carica method, of class Gestore.
     */
    @Test
    public void testCarica() {
        System.out.println("carica");
        Gestore instance = new GestoreImpl();
        instance.carica();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    public class GestoreImpl implements Gestore {

        public List<T> getTutti() {
            return null;
        }

        public boolean aggiungi(T elemento) {
            return false;
        }

        public boolean rimuovi(K id) {
            return false;
        }

        public void salva() {
        }

        public void carica() {
        }
    }
    
}
