/**
* @file Main.java
* @brief 
*
* @details 
*
* @date Dicembre 05, 2026
* @version 1.0
*/
package Segreteria.Main;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Stage;

public class Main extends Application {
    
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
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/Segreteria/UI/View/Home.fxml"));
        
        Scene scene = new Scene(root);
        
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/icon.png")));
        stage.setScene(scene);
        stage.show();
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
    public static void main(String[] args) {
        launch(args);
    }
    
}
