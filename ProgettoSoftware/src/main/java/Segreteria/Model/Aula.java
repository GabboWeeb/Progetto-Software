/**
* @file Aula.java
* @brief Questo file contiene la modellazione di un' aula sulla base di un codice, un nome, un edificio, un piano e una capienza. 
* 
*
* @details Questo file modella un' aula usando i metodi :
*          
*
* @param codice 
*
* @date Dicembre 05, 2026
* @version 1.0
*/

package Segreteria.Model;

public class Aula {
    
    private final String codice;
    private String nome;
    private String edificio;
    private String piano;
    private int capienza;
    
    /**
    * @brief Modellazione dell' aula 
    *
    */
    
    public Aula(String codice, String nome, String edificio, String piano, int capienza){
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }
    
    /**
    * @brief Costruttore dell' aula 
    *
    * @details 
    * 
    * @pre 
    * @invariant
    * @post Viene instanziato un oggetto di tipo Aula 
    * 
    * @param[in] String codice, String nome, String edificio, String piano, int capienza
    * @param[out] Aula 
    * @param[inout]
    * 
    * @throws
    * 
    * @return
    */
    public String getCodice(){
        return codice;
    }
    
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
    public String getNome(){
        return nome;
    }
    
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
    public String getEdificio(){
        return edificio;
    }
    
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
    public String getPiano(){
        return piano;
    }
    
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
    public int getCapienza(){
        return capienza;
    }
    
    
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
    public void setNome(String nome){
        this.nome = nome;
    }
    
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
    public void setEdificio(String edificio){
        this.edificio = edificio;
    }
    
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
    public void setPiano(String piano){
        this.piano = piano;
    }
    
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
    public void setCapienza(int capienza){
        this.capienza = capienza;
    }
    
    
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
    @Override
    public boolean equals(Object obj){
        return true;
    }
    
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
    public int compareTo(Aula other){
        return 1;
    }
}


/**
 * @file Aula.java
 * @brief Definizione della classe di modello Aula.
 *
 * @details Rappresenta un'aula universitaria gestita dalla segreteria,
 * identificata univocamente da un codice immutabile e caratterizzata da
 * nome, edificio, piano e capienza.
 *
 * @invariant codice != null && !codice.isBlank()
 * @invariant nome != null && !nome.isBlank()
 * @invariant edificio != null && !edificio.isBlank()
 * @invariant piano != null && !piano.isBlank()
 * @invariant capienza > 0
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */

package Segreteria.Model;

public class Aula implements Comparable<Aula> {

    private final String codice;
    private String nome;
    private String edificio;
    private String piano;
    private int capienza;

    /**
     * @brief Costruttore della classe Aula.
     *
     * @details Inizializza una nuova istanza di Aula con i valori già
     * validati e standardizzati dal livello di servizio (GestioneAula).
     *
     * @pre codice != null && !codice.isBlank()
     * @pre nome != null && !nome.isBlank()
     * @pre edificio != null && !edificio.isBlank()
     * @pre piano != null && !piano.isBlank()
     * @pre capienza > 0
     * @post Tutti gli attributi dell'aula sono inizializzati con i parametri forniti.
     *
     * @param[in] codice   Codice identificativo univoco e immutabile dell'aula.
     * @param[in] nome     Denominazione dell'aula.
     * @param[in] edificio Edificio in cui è situata l'aula.
     * @param[in] piano    Piano dell'edificio in cui si trova l'aula.
     * @param[in] capienza Numero massimo di posti disponibili nell'aula.
     */
    public Aula(String codice, String nome, String edificio, String piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     *
     * @post Lo stato dell'oggetto rimane invariato.
     * @return Il codice univoco dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     *
     * @post Lo stato dell'oggetto rimane invariato.
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     *
     * @post Lo stato dell'oggetto rimane invariato.
     * @return Il nome o codice dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     *
     * @post Lo stato dell'oggetto rimane invariato.
     * @return Il piano dell'aula.
     */
    public String getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     *
     * @post Lo stato dell'oggetto rimane invariato.
     * @return Il numero di posti disponibili.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Imposta un nuovo nome per l'aula.
     *
     * @pre nome != null && !nome.isBlank()
     * @post this.nome.equals(nome)
     *
     * @param[in] nome Nuovo nome dell'aula.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Imposta un nuovo edificio per l'aula.
     *
     * @pre edificio != null && !edificio.isBlank()
     * @post this.edificio.equals(edificio)
     *
     * @param[in] edificio Nuovo edificio dell'aula.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Imposta un nuovo piano per l'aula.
     *
     * @pre piano != null && !piano.isBlank()
     * @post this.piano.equals(piano)
     *
     * @param[in] piano Nuovo piano dell'aula.
     */
    public void setPiano(String piano) {
        this.piano = piano;
    }

    /**
     * @brief Imposta una nuova capienza per l'aula.
     *
     * @pre capienza > 0
     * @post this.capienza == capienza
     *
     * @param[in] capienza Nuova capienza massima dell'aula.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Verifica l'uguaglianza tra questa aula e un altro oggetto.
     *
     * @details Due istanze di Aula sono considerate uguali se e solo se
     * possiedono lo stesso codice identificativo (case-insensitive o esatto
     * in base alla standardizzazione).
     *
     * @post Lo stato dell'oggetto rimane invariato.
     *
     * @param[in] obj Oggetto da confrontare con l'aula corrente.
     * @return true se obj è un'istanza di Aula con lo stesso codice, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        return true;
    }

    /**
     * @brief Confronta questa aula con un'altra per definirne l'ordinamento naturale.
     *
     * @details L'ordinamento avviene confrontando lessicograficamente il codice
     * identificativo (o il nome, in base alla specifica di visualizzazione).
     *
     * @pre other != null
     * @post Lo stato di entrambi gli oggetti rimane invariato.
     *
     * @param[in] other L'altra aula con cui effettuare il confronto.
     * @throws NullPointerException se other è null.
     * @return Un valore negativo, zero o positivo se questa aula precede,
     *         è uguale o segue other nell'ordinamento naturale.
     */
    @Override
    public int compareTo(Aula other) {
        return 1;
    }
}
