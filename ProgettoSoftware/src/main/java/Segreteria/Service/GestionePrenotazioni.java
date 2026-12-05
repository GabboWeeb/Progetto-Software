/**
* @file 
* @brief
*
* @details 
*
* @date Dicembre 05, 2026
* @version 1.0
*/
package Segreteria.Service;

public class GestionePrenotazione implements Gestore<String, Aula>{
    
    private Map<Integer, Prenotazione> prenotazioni;
    private Repository<Prenotazione> repository;
    private Clock clock;
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public GestionePrenotazione(Repository<Prenotazione> repository, Clock clock) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public Prenotazione validaEStandardizza(String denominazione, String tipoAttività, Docente docente, Aula aula, LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {}

    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public boolean docenteDisponibile(String emailDocente, LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {}

    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public boolean aulaDisponibile(String codice, LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public List<Docente> filtraDocentiDisponibili(List<Docente> docenti, LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public List<Aula> filtraAuleDisponibili(List<Aula> Aule, LocalDate data, LocalTime inizio, LocalTime fine, boolean ricorrente) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public List<Prenotazione> getPrenotazioniInCorso(String testo) {}

    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public List<Prenotazione> cercaInCorso(String testo) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    private List<Prenotazione> cercaPerDocente(String testo) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    private List<Prenotazione> cercaPerAula(String testo) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public int contaPerDocente(String emailDocente) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public int contaPerAula(String codice) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public int rimuoviPerDocente(String emailDocente) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public int rimuoviPerAula(String codice) {}
    
    /**
    * @brief Calculates the factorial of a number.
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post
    * 
    * @param[in]
    * @param[out]
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public List<Prenotazione> pulisciPrenotazioniScadute() {}
}
