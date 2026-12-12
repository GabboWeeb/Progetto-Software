package Segreteria.Repository;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import org.junit.jupiter.api.Test;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test completa (100% statement/branch coverage) per la classe RepositoryFactory.
 *
 * @author Segreteria
 */
public class RepositoryFactoryTest {

    //T2.4.1
    @Test
    public void testCostruttoreDefault() {
        assertDoesNotThrow(RepositoryFactory::new);
    }

    //T2.4.2
    @Test
    public void testCreaRepositoryDocenti() {
        Repository<Docente> repo1 = RepositoryFactory.creaRepositoryDocenti();
        Repository<Docente> repo2 = RepositoryFactory.creaRepositoryDocenti();

        assertNotNull(repo1);
        assertTrue(repo1 instanceof FileDocenti);
        assertNotSame(repo1, repo2, "Ogni chiamata deve restituire una nuova istanza");
    }

    //T2.4.3
    @Test
    public void testCreaRepositoryAule() {
        Repository<Aula> repo1 = RepositoryFactory.creaRepositoryAule();
        Repository<Aula> repo2 = RepositoryFactory.creaRepositoryAule();

        assertNotNull(repo1);
        assertTrue(repo1 instanceof FileAule);
        assertNotSame(repo1, repo2, "Ogni chiamata deve restituire una nuova istanza");
    }

    //T2.4.4
    @Test
    public void testCreaRepositoryPrenotazioniValido() {
        Function<String, Docente> risolviDocente = email -> null;
        Function<String, Aula> risolviAula = codice -> null;

        Repository<Prenotazione> repo1 = RepositoryFactory.creaRepositoryPrenotazioni(risolviDocente, risolviAula);
        Repository<Prenotazione> repo2 = RepositoryFactory.creaRepositoryPrenotazioni(risolviDocente, risolviAula);

        assertNotNull(repo1);
        assertTrue(repo1 instanceof FilePrenotazioni);
        assertNotSame(repo1, repo2, "Ogni chiamata deve restituire una nuova istanza");
    }

    //T2.4.5
    @Test
    public void testCreaRepositoryPrenotazioniParametriNulli() {
        Function<String, Docente> risolviDocente = email -> null;
        Function<String, Aula> risolviAula = codice -> null;

        assertThrows(IllegalArgumentException.class,
                () -> RepositoryFactory.creaRepositoryPrenotazioni(null, risolviAula));
        assertThrows(IllegalArgumentException.class,
                () -> RepositoryFactory.creaRepositoryPrenotazioni(risolviDocente, null));
        assertThrows(IllegalArgumentException.class,
                () -> RepositoryFactory.creaRepositoryPrenotazioni(null, null));
    }
}