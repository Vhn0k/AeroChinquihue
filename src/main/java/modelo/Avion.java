package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet
 */
public class Avion {
    private String matricula;
    private String modelo;
    private int capacidadPasajeros;
    private double capacidadCargaKg;
    private List<Asiento> asientos;

    public Avion(String matricula, String modelo, int capacidadPasajeros, double capacidadCargaKg) {
        this.matricula = matricula;
        this.modelo = modelo;
        this.capacidadPasajeros = capacidadPasajeros;
        this.capacidadCargaKg = capacidadCargaKg;
        this.asientos = new ArrayList<>();
        inicializarAsientos();
    }

    // Genera los asientos según la capacidad del avión; la ocupación de las reservas se controla en Vuelo.
    private void inicializarAsientos() {
        for (int i = 1; i <= capacidadPasajeros; i++) {
            asientos.add(new Asiento("A" + i));
        }
    }

    public String getMatricula() {
        return matricula;
    }

    public String getModelo() {
        return modelo;
    }

    public int getCapacidadPasajeros() {
        return capacidadPasajeros;
    }

    public double getCapacidadCargaKg() {
        return capacidadCargaKg;
    }

    public List<Asiento> getAsientos() {
        return asientos;
    }

    public int contarAsientosDisponibles() {
        int libres = 0;
        for (Asiento a : asientos) {
            if (!a.isOcupado()) {
                libres++;
            }
        }
        return libres;
    }

    public void actualizar(String matricula, String modelo, int capacidadPasajeros, double capacidadCargaKg) { this.matricula=matricula; this.modelo=modelo; this.capacidadPasajeros=capacidadPasajeros; this.capacidadCargaKg=capacidadCargaKg; asientos.clear(); inicializarAsientos(); }
    @Override
    public String toString() {
        return modelo + " (" + matricula + ") - Cap: " + capacidadPasajeros + " pax / " + (int) capacidadCargaKg + " kg";
    }
}