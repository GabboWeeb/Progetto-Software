/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Segreteria.Repository;

import java.util.List;

/**
 *
 * @author gabri
 */
public interface Repository<T> {
    
    public List<T> caricatutti();
    public void salvaTutti(List<T> elementi);
    
}
