// Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet.
package modelo;

import java.time.LocalDate;
// Guarda los datos del envío y el vuelo encargado de transportarlo.
public class Encomienda {
    public final Cliente cliente; public final Vuelo vuelo; public final double peso, precio; public final String pago;
    public final LocalDate fechaVenta;
    public Encomienda(Cliente c, Vuelo v, double k, double p, String m) { this(c,v,k,p,m,LocalDate.now()); }
    public Encomienda(Cliente c, Vuelo v, double k, double p, String m, LocalDate fecha) {
        cliente=c; vuelo=v; peso=k; precio=p; pago=m; fechaVenta=fecha;
    }
}
