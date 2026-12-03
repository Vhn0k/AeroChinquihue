package modelo;
// Guarda los datos del envío y el vuelo encargado de transportarlo.
public class Encomienda {
    public final Cliente cliente; public final Vuelo vuelo; public final double peso, precio; public final String pago;
    public Encomienda(Cliente c, Vuelo v, double k, double p, String m) { cliente=c; vuelo=v; peso=k; precio=p; pago=m; }
}
