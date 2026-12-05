/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Service;

/**
 *
 * @author gabri
 */
public interface GestoreModificabile<K, T> extends Gestore<K, T> {
    public boolean modifica(T elemento);
}




/**
 * @file GestoreModificabile.java
 * @brief Interfaccia generica per i servizi di gestione che supportano la modifica delle entità.
 *
 * @details Estende il contratto base definito da Gestore aggiungendo l'operazione
 * di aggiornamento in memoria di un'entità già esistente nell'archivio.
 *
 * @param <K> Tipo della chiave identificativa dell'entità (es. String, Integer).
 * @param <T> Tipo dell'entità gestita (es. Aula, Docente).
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Service;

public interface GestoreModificabile<K, T> extends Gestore<K, T> {

    /**
     * @brief Aggiorna i dati di un'entità già presente nell'archivio.
     *
     * @details Sostituisce l'entità esistente corrispondente all'identificativo
     * di elemento con la nuova istanza fornita, mantenendo invariata la dimensione
     * complessiva dell'archivio.
     *
     * @pre elemento != null
     * @post Se l'operazione ha successo, l'archivio contiene i dati aggiornati di elemento
     *       e il numero totale di entità rimane invariato.
     *
     * @param[in] elemento Entità contenente i dati aggiornati da sostituire in archivio.
     * @return true se l'entità è stata trovata e aggiornata con successo, false se non era presente.
     */
    public boolean modifica(T elemento);
}