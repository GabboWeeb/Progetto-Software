package Segreteria.Repository;

import Segreteria.Model.Aula;
import Segreteria.Model.Docente;
import Segreteria.Model.Prenotazione;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RepositoryFactoryTest {

    // RF01 - Creazione repository aule
    @Test
    public void testCreaRepositoryAule() {
        Repository<Aula> repository =
                RepositoryFactory.creaRepositoryAule();

        assertNotNull(repository);
        assertTrue(repository instanceof FileAule);
    }

    // RF02 - Creazione repository docenti
    @Test
    public void testCreaRepositoryDocenti() {
        Repository<Docente> repository =
                RepositoryFactory.creaRepositoryDocenti();

        assertNotNull(repository);
        assertTrue(repository instanceof FileDocenti);
    }

    // RF03 - Creazione repository prenotazioni
    @Test
    public void testCreaRepositoryPrenotazioni() {
        Repository<Prenotazione> repository =
                RepositoryFactory.creaRepositoryPrenotazioni(
                        email -> null,
                        codice -> null
                );

        assertNotNull(repository);
        assertTrue(repository instanceof FilePrenotazioni);
    }

    // RF04 - Funzione docente nulla
    @Test
    public void testCreaRepositoryDocenteNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            RepositoryFactory.creaRepositoryPrenotazioni(
                    null, codice -> null);
        });
    }

    // RF05 - Funzione aula nulla
    @Test
    public void testCreaRepositoryAulaNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            RepositoryFactory.creaRepositoryPrenotazioni(
                    email -> null, null);
        });
    }

    // RF06 - Entrambe le funzioni nulle
    @Test
    public void testCreaRepositoryEntrambeNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            RepositoryFactory.creaRepositoryPrenotazioni(null, null);
        });
    }

    // RF07 - Istanze distinte di FileAule
    @Test
    public void testIstanzeDistinteAule() {
        Repository<Aula> r1 =
                RepositoryFactory.creaRepositoryAule();

        Repository<Aula> r2 =
                RepositoryFactory.creaRepositoryAule();

        assertNotSame(r1, r2);
    }

    // RF08 - Istanze distinte di FileDocenti
    @Test
    public void testIstanzeDistinteDocenti() {
        Repository<Docente> r1 =
                RepositoryFactory.creaRepositoryDocenti();

        Repository<Docente> r2 =
                RepositoryFactory.creaRepositoryDocenti();

        assertNotSame(r1, r2);
    }

    // RF09 - Istanze distinte di FilePrenotazioni
    @Test
    public void testIstanzeDistintePrenotazioni() {
        Repository<Prenotazione> r1 =
                RepositoryFactory.creaRepositoryPrenotazioni(
                        email -> null, codice -> null);

        Repository<Prenotazione> r2 =
                RepositoryFactory.creaRepositoryPrenotazioni(
                        email -> null, codice -> null);

        assertNotSame(r1, r2);
    }
}