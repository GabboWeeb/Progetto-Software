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
import Segreteria.Service.GestioneAula;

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
    String nome = "Aula 1";
    String edificio = "A";
    String piano = "1";
    int capienza = 30;

    GestioneAula instance = new GestioneAula();
    Aula aula = instance.validaEStandardizza(nome, edificio, piano, capienza);

    assertEquals(nome.toUpperCase(), aula.getNome());
    assertEquals(edificio.toUpperCase(), aula.getEdificio());
    assertEquals(piano.toUpperCase(), aula.getPiano());
    assertEquals(capienza, aula.getCapienza());
}


    /**
     * Test of esisteCodice method, of class GestioneAula.
     */
    @Test
    public void testEsisteCodice() 
    {
    String codice = "AULA1";

    GestioneAula instance = new GestioneAula();
    instance.aggiungi(new Aula("Aula 1", "A", "1", 30));

    assertTrue(instance.esisteCodice(codice));
    }


    /**
     * Test of aggiungi method, of class GestioneAula.
     */
    @Test
    public void testAggiungi() {
    Aula aula = new Aula("Aula 2", "B", "2", 30);

    GestioneAula instance = new GestioneAula();
    assertTrue(instance.aggiungi(aula));
    assertEquals(aula, instance.getPerCodice(aula.getCodice()));
    }


    /**
     * Test of modifica method, of class GestioneAula.
     */
    @Test
    public void testModifica() {
    Aula aula = new Aula("Aula 3", "C", "3", 30);
    GestioneAula instance = new GestioneAula();

    instance.aggiungi(aula);

    aula.setNome("Aula 3 Modificata");
    assertTrue(instance.modifica(aula));
    assertEquals(aula.getNome(), instance.getPerCodice(aula.getCodice()).getNome());
    }


    /**
     * Test of rimuovi method, of class GestioneAula.
     */
    @Test
    public void testRimuovi() {
    GestioneAula instance = new GestioneAula();

    instance.aggiungi(new Aula("Aula 4", "D", "4", 30));

    assertTrue(instance.rimuovi(instance.getPerCodice("AULA4").getCodice()));
    assertNull(instance.getPerCodice("AULA4"));
}


    /**
     * Test of getTutti method, of class GestioneAula.
     */
    @Test
    public void testCarica() 
    {
    GestioneAula instance = new GestioneAula();

    instance.aggiungi(new Aula("Aula 8", "H", "8", 30));
    instance.salva();

    GestioneAula instance2 = new GestioneAula();
    instance2.carica();
    assertEquals(1, instance2.getTutti().size());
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
     * Test of getPerCodice method, of class GestioneAula.
     */
   @Test
    public void testGetPerCodice() {
    GestioneAula instance = new GestioneAula();
    instance.aggiungi(new Aula("Aula 9", "I", "9", 30));

    assertEquals(instance.getPerCodice("AULA9"), instance.getTutti().get(0));
}

}
