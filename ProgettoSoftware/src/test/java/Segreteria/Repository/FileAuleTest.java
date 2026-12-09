/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Repository;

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
public class FileAuleTest {
    
    public FileAuleTest() {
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
     * Test of caricaTutti method, of class FileAule.
     */
    @Test
    public void testCaricaTutti() {
        System.out.println("caricaTutti");
        FileAule instance = new FileAule();
        List<Aula> expResult = null;
        List<Aula> result = instance.caricaTutti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of salvaTutti method, of class FileAule.
     */
    @Test
    public void testSalvaTutti() {
        System.out.println("salvaTutti");
        List<Aula> aule = null;
        FileAule instance = new FileAule();
        instance.salvaTutti(aule);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
