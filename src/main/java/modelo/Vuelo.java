package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet
 */
public class Vuelo {
    private String codigoVuelo;
    private Destino destino;
    private Avion avion;
    private LocalDate fecha;
    private LocalTime hora;
    private boolean esExtraordinario;
    private double cargaActualKg;
    private final java.util.List<Asiento> asientos = new java.util.ArrayList<>();

    public Vuelo(String codigoVuelo, Destino destino, Avion avion, LocalDate fecha, LocalTime hora, boolean esExtraordinario) {
        this.codigoVuelo = codigoVuelo;
        this.destino = destino;
        this.avion = avion;
        this.fecha = fecha;
        this.hora = hora;
        this.esExtraordinario = esExtraordinario;
        this.cargaActualKg = 0.0;
        // Cada vuelo crea sus propios asientos para que las reservas no afecten a otros vuelos del mismo avión.
        for (int i=1;i<=avion.getCapacidadPasajeros();i++) asientos.add(new Asiento("A"+i));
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

    public java.util.List<Asiento> getAsientos() { return asientos; }
    // Cuenta únicamente los asientos que todavía no están ocupados.
    public int contarAsientosDisponibles() { return (int) asientos.stream().filter(a -> !a.isOcupado()).count(); }
    // Impide superar la capacidad de carga del avión.
    public void agregarCarga(double kg) { if (!Double.isFinite(kg) || kg < 0 || kg > getCargaDisponibleKg()) throw new IllegalArgumentException("Carga inválida"); cargaActualKg += kg; }
    public void liberarCarga(double kg) { cargaActualKg = Math.max(0, cargaActualKg-kg); }
    // Al actualizar un vuelo se reconstruyen sus asientos según la capacidad del avión seleccionado.
    public void actualizar(String codigoVuelo, Destino destino, Avion avion, java.time.LocalDate fecha, java.time.LocalTime hora, boolean esExtraordinario) { this.codigoVuelo=codigoVuelo; this.destino=destino; this.avion=avion; this.fecha=fecha; this.hora=hora; this.esExtraordinario=esExtraordinario; asientos.clear(); for(int i=1;i<=avion.getCapacidadPasajeros();i++) asientos.add(new Asiento("A"+i)); }
    @Override
    public String toString() {
        String tipo = esExtraordinario ? "[EXTRAORDINARIO] " : "";
        return tipo + codigoVuelo + " -> " + destino.getNombre()
                + " | Fecha: " + fecha + " " + hora
                + " | Avión: " + avion.getModelo()
                + " | Asientos libres: " + contarAsientosDisponibles() + "/" + avion.getCapacidadPasajeros()
                + " | Carga disp: " + (int) getCargaDisponibleKg() + " kg";
    }
}