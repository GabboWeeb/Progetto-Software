/*
* @file Gestore.java
* @brief
*
* @details 
*
* @date Dicembre 05, 2026
* @version 1.0
*/
package Segreteria.Service;

public interface Gestore<K, T> {
    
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
    public List<T> getTutti();
    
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
    public List<T> cerca();
    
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
    public boolean aggiungi(T elemento);
    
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
    public boolean rimuovi(K id);
    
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
    public void salva();
    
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
    public void carica();
}