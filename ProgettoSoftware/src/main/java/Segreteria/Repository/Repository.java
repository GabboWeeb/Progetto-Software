/**
* @file Repository.java
* @brief 
*
* @details 
*
* @date Dicembre 05, 2026
* @version 1.0
*/
package Segreteria.Repository;

import java.util.List;

public interface Repository<T> {
    
    /**
    * @brief 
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
    public List<T> caricatutti();
    
    /**
    * @brief 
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
    public void salvaTutti(List<T> elementi);
    
}
