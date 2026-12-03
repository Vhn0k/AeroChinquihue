package main;
import controlador.SistemaControlador;
import vista.*;
import javafx.application.Application;
import javafx.stage.Stage;
/** Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias */
public class Main extends Application {
 // JavaFX llama a start para inicializar el controlador y mostrar la ventana principal.
 @Override public void start(Stage stage){
  SistemaControlador c=new SistemaControlador(new VistaConsola());
  c.poblarDatosIniciales();
  new VistaPrincipal(c,stage);
 }
 public static void main(String[] args){launch(args);}
}
