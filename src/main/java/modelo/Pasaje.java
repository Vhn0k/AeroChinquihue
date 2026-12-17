// Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet.
package modelo;

import java.time.LocalDate;
// Relaciona al cliente con el vuelo y el asiento reservado, guardando el precio y medio de pago.
public class Pasaje {
    public final Cliente cliente; public final Vuelo vuelo; public final Asiento asiento;
    public final double precio; public final String pago;
    public final LocalDate fechaVenta;
    public final boolean emergencia;
    public final double descuentoAutorizado;
    public Pasaje(Cliente c, Vuelo v, Asiento a, double p, String m) { this(c,v,a,p,m,LocalDate.now(),false,0); }
    public Pasaje(Cliente c, Vuelo v, Asiento a, double p, String m, LocalDate fecha, boolean emergencia, double descuento) {
        cliente=c; vuelo=v; asiento=a; precio=p; pago=m; fechaVenta=fecha; this.emergencia=emergencia; descuentoAutorizado=descuento;
    }
}
