package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias
 */
public class Vuelo {
    private String codigoVuelo;
    private Destino destino;
    private Avion avion;
    private LocalDate fecha;
    private LocalTime hora;
    private boolean esExtraordinario;
    private double cargaActualKg;

    public Vuelo(String codigoVuelo, Destino destino, Avion avion, LocalDate fecha, LocalTime hora, boolean esExtraordinario) {
        this.codigoVuelo = codigoVuelo;
        this.destino = destino;
        this.avion = avion;
        this.fecha = fecha;
        this.hora = hora;
        this.esExtraordinario = esExtraordinario;
        this.cargaActualKg = 0.0;
    }

    public String getCodigoVuelo() {
        return codigoVuelo;
    }

    public Destino getDestino() {
        return destino;
    }

    public Avion getAvion() {
        return avion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public boolean isEsExtraordinario() {
        return esExtraordinario;
    }

    public double getCargaDisponibleKg() {
        return avion.getCapacidadCargaKg() - cargaActualKg;
    }

    @Override
    public String toString() {
        String tipo = esExtraordinario ? "[EXTRAORDINARIO] " : "";
        return tipo + codigoVuelo + " -> " + destino.getNombre()
                + " | Fecha: " + fecha + " " + hora
                + " | Avión: " + avion.getModelo()
                + " | Asientos libres: " + avion.contarAsientosDisponibles() + "/" + avion.getCapacidadPasajeros()
                + " | Carga disp: " + (int) getCargaDisponibleKg() + " kg";
    }
}