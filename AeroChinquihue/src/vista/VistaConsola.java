package vista;

import java.util.List;
import modelo.Avion;
import modelo.Cliente;
import modelo.Destino;
import modelo.Vuelo;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias
 */
public class VistaConsola {

    public void mostrarBienvenida() {
        System.out.println("-------------------------");
        System.out.println("   SISTEMA AEROCHINQUIHUE");
        System.out.println("-------------------------");
    }

    public void mostrarDestinos(List<Destino> destinos) {
        System.out.println("\n--- DESTINOS Y TARIFAS DESDE LA PALOMA (" + destinos.size() + ") ---");
        for (Destino d : destinos) {
            System.out.println(" • " + d);
        }
    }

    public void mostrarAviones(List<Avion> aviones) {
        System.out.println("\n--- FLOTA DE AVIONES DISPONIBLE (" + aviones.size() + ") ---");
        for (Avion a : aviones) {
            System.out.println(" • " + a);
        }
    }

    public void mostrarVuelos(List<Vuelo> vuelos) {
        System.out.println("\n--- VUELOS POBLADOS EN EL SISTEMA (" + vuelos.size() + ") ---");
        for (Vuelo v : vuelos) {
            System.out.println(" • " + v);
        }
    }

    public void mostrarClientes(List<Cliente> clientes) {
        System.out.println("\n--- CLIENTES DE PRUEBA INSTANCIADOS (" + clientes.size() + ") ---");
        for (Cliente c : clientes) {
            System.out.println(" • " + c);
        }
    }
}