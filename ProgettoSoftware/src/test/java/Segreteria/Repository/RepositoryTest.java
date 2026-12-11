/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Repository;

import com.sun.corba.se.impl.activation.RepositoryImpl;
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
public class RepositoryTest {
    
    public RepositoryTest() {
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
     * Test of caricaTutti method, of class Repository.
     */
    @Test
    public void testCaricaTutti() {
        System.out.println("caricaTutti");
        Repository instance = new RepositoryImpl();
        List expResult = null;
        List result = instance.caricaTutti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of salvaTutti method, of class Repository.
     */
    @Test
    public void testSalvaTutti() {
        System.out.println("salvaTutti");
        Repository instance = new RepositoryImpl();
        instance.salvaTutti(null);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
}

   /* public class RepositoryImpl implements Repository {

        public List<T> caricaTutti() {
            return null;
        }

        public void salvaTutti(List<T> elementi) {
        }
    }
    
}
*/
