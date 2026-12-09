/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Service;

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
public class GestoreModificabileTest {
    
    public GestoreModificabileTest() {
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
     * Test of modifica method, of class GestoreModificabile.
     */
    @Test
    public void testModifica() {
        System.out.println("modifica");
        Object elemento = null;
        GestoreModificabile instance = new GestoreModificabileImpl();
        boolean expResult = false;
        boolean result = instance.modifica(elemento);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    public class GestoreModificabileImpl implements GestoreModificabile {

        public boolean modifica(T elemento) {
            return false;
        }
    }
    
}
