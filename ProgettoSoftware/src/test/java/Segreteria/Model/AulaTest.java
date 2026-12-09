/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Model;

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
/*
*/
public class AulaTest {
    
    Aula a = new Aula("Aula 101","Edificio A","Piano 1",30);
    
    
   

    /**
- Test of getCodice method, of class Aula.
     */
    @Test
    public void testGetNome() {
        System.out.println("getCodice"); 

        assertEquals("Aula 101", a.getNome());
      
    }

   

    /**
- Test of getEdificio method, of class Aula.
     */
    @Test
    public void testGetEdificio() {
         System.out.println("getEdificio"); 

        assertEquals("Edificio A", a.getEdificio());
       
    }

    /**
- Test of getPiano method, of class Aula.
     */
    @Test
    public void testGetPiano() {
        System.out.println("getPiano"); 

        assertEquals("Piano 1", a.getPiano());
        
    }

    /**
- Test of getCapienza method, of class Aula.
     */
    @Test
    public void testGetCapienza() {
         System.out.println("getCapienza"); 
        assertEquals(30, a.getCapienza());
    }

    /**
- Test of setNome method, of class Aula.
     */
    @Test
    public void testSetNome() {
        System.out.println("setNome");
       a.setNome("Aula 2");
       assertEquals("Aula 2", a.getNome());
    }

    /**
- Test of setEdificio method, of class Aula.
     */
    @Test
    public void testSetEdificio() {
         System.out.println("setEdificio");
       a.setEdificio("22");
       assertEquals("22", a.getEdificio());
    }

    /**
- Test of setPiano method, of class Aula.
     */
    @Test
    public void testSetPiano() {
        System.out.println("setPiano");
       a.setPiano("22");
       assertEquals("22", a.getPiano());
       
    }

    /**
- Test of setCapienza method, of class Aula.
     */
    @Test
    public void testSetCapienza() {
        System.out.println("setCapienza");
         a.setCapienza(300);
       assertEquals(300, a.getCapienza());
    }

    /**
- Test of equals method, of class Aula.
     */
    @Test
    public void testEquals() {
        System.out.println("equals");
        Aula aulaUguale = new Aula(a.getCodice(), "Aula 101", "Edificio A", "Piano 1", 30);
        Aula aulaDiversa = new Aula("COD-DIVERSO", "Aula 101", "Edificio A", "Piano 1", 30);
        assertTrue(a.equals(aulaUguale));
        assertFalse(a.equals(aulaDiversa));
        assertFalse(a.equals(null));
    }

    /**
- Test of hashCode method, of class Aula.
     */
    @Test
    public void testHashCode() {
        System.out.println("hashCode");
        Aula aulaUguale = new Aula(a.getCodice(), "Aula 101", "Edificio A", "Piano 1", 30);
        assertEquals(a.hashCode(), aulaUguale.hashCode());
    }

    /**
- Test of compareTo method, of class Aula.
     */
    @Test
    public void testCompareTo() {
        System.out.println("compareTo");
        Aula aulaA = new Aula("A_CODE", "N", "E", "P", 10);
        Aula aulaB = new Aula("B_CODE", "N", "E", "P", 10);
        assertTrue(aulaA.compareTo(aulaB) < 0);
        assertTrue(aulaB.compareTo(aulaA) > 0);
        assertEquals(0, aulaA.compareTo(new Aula("A_CODE", "N", "E", "P", 10)));
    }

    /**
- Test of toString method, of class Aula.
     */
    @Test
    public void testToString() {
        System.out.println("toString");
        String expected = "Aula{codice='" + a.getCodice() + "', nome='Aula 101', edificio='Edificio A', piano='Piano 1', capienza=30}";
        assertEquals(expected, a.toString());
    }
    
}