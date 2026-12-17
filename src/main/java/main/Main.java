package main;
import controlador.SistemaControlador;
import vista.*;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.application.Platform;
import java.io.IOException;
/** Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet */
public class Main extends Application {
 // JavaFX llama a start para inicializar el controlador y mostrar la ventana principal.
 @Override public void start(Stage stage){
  SistemaControlador c=new SistemaControlador(new VistaConsola());
  try { c.cargarDatos(); }
  catch (IOException e) {
   new Alert(Alert.AlertType.ERROR, "No se pudieron cargar los datos. El archivo original no se modificó. " + e.getMessage()).showAndWait();
   Platform.exit(); return;
  }
  new VistaPrincipal(c,stage);
 }
 public static void main(String[] args){launch(args);}
}
