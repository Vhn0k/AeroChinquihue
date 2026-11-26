package modelo;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias
 */
public class Cliente {
    private String rut;
    private String nombre;
    private int vuelosRealizados;
    private boolean esPersonalEmergencia;

    public Cliente(String rut, String nombre, int vuelosRealizados, boolean esPersonalEmergencia) {
        this.rut = rut;
        this.nombre = nombre;
        this.vuelosRealizados = vuelosRealizados;
        this.esPersonalEmergencia = esPersonalEmergencia;
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public int getVuelosRealizados() {
        return vuelosRealizados;
    }

    public boolean isEsPersonalEmergencia() {
        return esPersonalEmergencia;
    }

    public boolean aplicaDescuentoFrecuente() {
        return vuelosRealizados > 10;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ") - Vuelos: " + vuelosRealizados
                + (aplicaDescuentoFrecuente() ? " [10% Desc. Frecuente]" : "")
                + (esPersonalEmergencia ? " [Emergencia]" : "");
    }
}