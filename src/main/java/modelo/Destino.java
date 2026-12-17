package modelo;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet
 */
public class Destino {
    private String nombre;
    private double precioPasaje;
    private double precioEncomiendaKg;

    public Destino(String nombre, double precioPasaje, double precioEncomiendaKg) {
        this.nombre = nombre;
        this.precioPasaje = precioPasaje;
        this.precioEncomiendaKg = precioEncomiendaKg;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecioPasaje() {
        return precioPasaje;
    }

    public double getPrecioEncomiendaKg() {
        return precioEncomiendaKg;
    }

    public double calcularCostoEncomienda(double pesoKg) {
        return pesoKg * precioEncomiendaKg;
    }

    public void actualizar(String nombre, double precioPasaje, double precioEncomiendaKg) { this.nombre=nombre; this.precioPasaje=precioPasaje; this.precioEncomiendaKg=precioEncomiendaKg;  }
    @Override
    public String toString() {
        return nombre + " | Pasaje: $" + (int) precioPasaje + " | Encomienda/kg: $" + (int) precioEncomiendaKg;
    }
}