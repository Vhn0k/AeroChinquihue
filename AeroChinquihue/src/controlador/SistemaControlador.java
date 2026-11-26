package controlador;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import modelo.*;
import vista.VistaConsola;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias
 */
public class SistemaControlador {
    private List<Destino> destinos;
    private List<Avion> aviones;
    private List<Vuelo> vuelos;
    private List<Cliente> clientes;
    private VistaConsola vista;

    public SistemaControlador(VistaConsola vista) {
        this.vista = vista;
        this.destinos = new ArrayList<>();
        this.aviones = new ArrayList<>();
        this.vuelos = new ArrayList<>();
        this.clientes = new ArrayList<>();
    }

    public void poblarDatosIniciales() {
        destinos.add(new Destino("Cochamó", 20000, 5000));
        destinos.add(new Destino("Puelo Bajo", 20000, 5000));
        destinos.add(new Destino("Contao", 20000, 5000));
        destinos.add(new Destino("Río Negro", 25000, 6000));
        destinos.add(new Destino("Pupelde", 25000, 6000));
        destinos.add(new Destino("Chepu", 30000, 8000));
        destinos.add(new Destino("Ayacara", 30000, 8000));
        destinos.add(new Destino("Pillán", 40000, 12000));
        destinos.add(new Destino("Reñihue", 40000, 12000));
        destinos.add(new Destino("Isla Quenac", 40000, 12000));
        destinos.add(new Destino("Palqui", 40000, 12000));
        destinos.add(new Destino("Chaitén", 50000, 15000));
        destinos.add(new Destino("Santa Bárbara", 50000, 15000));

        Avion cessna310 = new Avion("CC-AC1", "CESSNA 310", 5, 910);
        Avion caravan = new Avion("CC-AC2", "CESSNA 208 CARAVAN", 9, 1315);
        Avion let410 = new Avion("CC-AC3", "LET 410 UVP-E20", 19, 1800);

        aviones.add(cessna310);
        aviones.add(caravan);
        aviones.add(let410);

        LocalDate hoy = LocalDate.of(2026, 11, 25);
        vuelos.add(new Vuelo("AC-101", destinos.get(0), cessna310, hoy, LocalTime.of(8, 30), false));
        vuelos.add(new Vuelo("AC-102", destinos.get(5), caravan, hoy, LocalTime.of(10, 0), false));
        vuelos.add(new Vuelo("AC-103", destinos.get(11), let410, hoy, LocalTime.of(11, 15), false));
        vuelos.add(new Vuelo("AC-104", destinos.get(12), caravan, hoy, LocalTime.of(15, 0), false));
        vuelos.add(new Vuelo("AC-901", destinos.get(7), cessna310, hoy, LocalTime.of(17, 30), true));

        clientes.add(new Cliente("18.456.789-2", "Camila Soto", 3, false));
        clientes.add(new Cliente("15.987.654-1", "Jorge Paredes", 12, false));
        clientes.add(new Cliente("19.123.456-8", "Dra. Elena Ruiz", 2, true));
    }

    public void iniciar() {
        poblarDatosIniciales();
        vista.mostrarBienvenida();
        vista.mostrarDestinos(destinos);
        vista.mostrarAviones(aviones);
        vista.mostrarVuelos(vuelos);
        vista.mostrarClientes(clientes);
    }
}