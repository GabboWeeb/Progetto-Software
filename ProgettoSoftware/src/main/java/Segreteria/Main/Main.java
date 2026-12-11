/**
 * @file Main.java
 * @brief Punto di ingresso dell'applicazione JavaFX di gestione della segreteria.
 *
 * @details Estende @c javafx.application.Application, carica la vista principale
 * @c Home.fxml, imposta l'icona della finestra e avvia lo @c Stage primario.
 *
 * @date Dicembre 05, 2026
 * @version 1.0
 */
package Segreteria.Main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;


/**
 * @class Main
 * @brief Classe di avvio dell'applicazione JavaFX Segreteria.
 *
 * @details Inizializza l'interfaccia grafica caricando la vista @c Home.fxml,
 * imposta l'icona della finestra e visualizza lo @c Stage principale.
 */
public class Main extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/Segreteria/UI/View/Home.fxml"));
        
        Scene scene = new Scene(root);
        
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/icon.png")));
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
    
}
