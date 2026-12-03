package modelo;
// Relaciona al cliente con el vuelo y el asiento reservado, guardando el precio y medio de pago.
public class Pasaje {
    public final Cliente cliente; public final Vuelo vuelo; public final Asiento asiento;
    public final double precio; public final String pago;
    public Pasaje(Cliente c, Vuelo v, Asiento a, double p, String m) { cliente=c; vuelo=v; asiento=a; precio=p; pago=m; }
}
