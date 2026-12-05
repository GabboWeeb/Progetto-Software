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
