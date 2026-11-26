package main;

import controlador.SistemaControlador;
import vista.VistaConsola;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias
 */
public class Main {
    public static void main(String[] args) {
        VistaConsola vista = new VistaConsola();
        SistemaControlador controlador = new SistemaControlador(vista);
        controlador.iniciar();
    }
}