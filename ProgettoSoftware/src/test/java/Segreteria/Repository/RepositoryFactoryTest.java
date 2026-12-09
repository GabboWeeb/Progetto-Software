/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Repository;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import java.util.function.Function;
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
public class RepositoryFactoryTest {
    
    public RepositoryFactoryTest() {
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
     * Test of creaRepositoryDocenti method, of class RepositoryFactory.
     */
    @Test
    public void testCreaRepositoryDocenti() {
        System.out.println("creaRepositoryDocenti");
        Repository<Docente> expResult = null;
        Repository<Docente> result = RepositoryFactory.creaRepositoryDocenti();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of creaRepositoryAule method, of class RepositoryFactory.
     */
    @Test
    public void testCreaRepositoryAule() {
        System.out.println("creaRepositoryAule");
        Repository<Aula> expResult = null;
        Repository<Aula> result = RepositoryFactory.creaRepositoryAule();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of creaRepositoryPrenotazioni method, of class RepositoryFactory.
     */
    @Test
    public void testCreaRepositoryPrenotazioni() {
        System.out.println("creaRepositoryPrenotazioni");
        Function<String, Docente> risolviDocente = null;
        Function<String, Aula> risolviAula = null;
        Repository<Prenotazione> expResult = null;
        Repository<Prenotazione> result = RepositoryFactory.creaRepositoryPrenotazioni(risolviDocente, risolviAula);
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
