package controlador;

import java.time.LocalDate;
import java.io.IOException;
import java.nio.file.Path;
import persistencia.GestorArchivos;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import modelo.*;
import vista.VistaConsola;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet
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

    // La carpeta se mantiene fuera de target para conservar los datos al recompilar.
    private final GestorArchivos archivos = new GestorArchivos(Path.of("datos", "registros.txt"));

    public void cargarDatos() throws IOException {
        if (archivos.existe()) archivos.cargar(this);
        else { poblarDatosIniciales(); archivos.guardar(this); }
    }

    public void guardarDatos() throws IOException { archivos.guardar(this); }

    public double totalVentas(LocalDate fecha) {
        double total = 0;
        for (Pasaje p : pasajes) if (fecha == null || fecha.equals(p.fechaVenta)) total += p.precio;
        for (Encomienda e : encomiendas) if (fecha == null || fecha.equals(e.fechaVenta)) total += e.precio;
        return total;
    }

    // La disponibilidad se consulta por fecha de salida, independiente de la fecha de venta.
    public List<Vuelo> vuelosPorFecha(LocalDate fecha) {
        List<Vuelo> resultado = new ArrayList<>();
        for (Vuelo v : vuelos)
            if (fecha == null || fecha.equals(v.getFecha())) resultado.add(v);
        resultado.sort(java.util.Comparator.comparing(Vuelo::getFecha).thenComparing(Vuelo::getHora));
        return resultado;
    }

    // Carga los datos de ejemplo para iniciar el sistema sin archivos externos.
    public void poblarDatosIniciales() {
        if (!destinos.isEmpty() || !aviones.isEmpty() || !vuelos.isEmpty() || !clientes.isEmpty()) return;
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

        LocalDate hoy = LocalDate.now();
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
    // Los registros se gestionan en memoria y se guardan en un archivo de texto.
    public final List<Pasaje> pasajes = new ArrayList<>();
    public final List<Encomienda> encomiendas = new ArrayList<>();
    public List<Destino> getDestinos(){return destinos;}
    public List<Avion> getAviones(){return aviones;}
    public List<Vuelo> getVuelos(){return vuelos;}
    public List<Cliente> getClientes(){return clientes;}
    // Aplica el mayor descuento entre el beneficio por emergencia, cliente frecuente y descuento autorizado. No se acumulan.
    public double precioPasaje(Cliente c, Vuelo v, boolean emergencia, double descuento){
        if (!Double.isFinite(descuento)||descuento<0||descuento>100) throw new IllegalArgumentException("Descuento inválido");
        return v.getDestino().getPrecioPasaje()*(1-Math.max(emergencia && c.isEsPersonalEmergencia()?100:c.aplicaDescuentoFrecuente()?10:0,descuento)/100);
    }
    // Comprueba que el cliente, vuelo y asiento sean válidos antes de ocupar el asiento y registrar el pasaje.
    public Pasaje reservar(Cliente c, Vuelo v, Asiento a, boolean emergencia, double descuento, String pago){
        if (!clientes.contains(c)||!vuelos.contains(v)||!v.getAsientos().contains(a)||a.isOcupado()) throw new IllegalArgumentException("Reserva no disponible");
        if (pago == null || pago.isBlank()) throw new IllegalArgumentException("Selecciona el medio de pago");
        Pasaje p=new Pasaje(c,v,a,precioPasaje(c,v,emergencia,descuento),pago,LocalDate.now(),emergencia,descuento); a.ocupar(); pasajes.add(p); return p;
    }
    // Valida el peso y descuenta la capacidad disponible antes de registrar el envío.
    public Encomienda enviar(Cliente c, Vuelo v, double kg, String pago){
        if (!clientes.contains(c)||!vuelos.contains(v)||!Double.isFinite(kg)||kg<=0) throw new IllegalArgumentException("Datos inválidos");
        if (pago == null || pago.isBlank()) throw new IllegalArgumentException("Selecciona el medio de pago");
        double precio = v.getDestino().calcularCostoEncomienda(kg);
        if (!Double.isFinite(precio)) throw new IllegalArgumentException("Precio fuera de rango");
        v.agregarCarga(kg); Encomienda e=new Encomienda(c,v,kg,precio,pago); encomiendas.add(e); return e;
    }
    // Valida antes de quitar el registro anterior; conserva la fecha original de venta.
    public void modificarPasaje(Pasaje anterior, Cliente c, Vuelo v, Asiento a, boolean emergencia, double descuento, String pago) {
        if (!pasajes.contains(anterior) || !clientes.contains(c) || !vuelos.contains(v)
                || !v.getAsientos().contains(a) || (a.isOcupado() && a != anterior.asiento)
                || pago == null || pago.isBlank()) throw new IllegalArgumentException("Reserva no disponible");
        double precio = precioPasaje(c,v,emergencia,descuento);
        int i = pasajes.indexOf(anterior);
        anterior.asiento.liberar();
        a.ocupar();
        pasajes.set(i,new Pasaje(c,v,a,precio,pago,anterior.fechaVenta,emergencia,descuento));
    }

    public void modificarEncomienda(Encomienda anterior, Cliente c, Vuelo v, double kg, String pago) {
        double disponible = v.getCargaDisponibleKg() + (anterior.vuelo == v ? anterior.peso : 0);
        double precio = v.getDestino().calcularCostoEncomienda(kg);
        if (!encomiendas.contains(anterior) || !clientes.contains(c) || !vuelos.contains(v)
                || !Double.isFinite(kg) || kg <= 0 || kg > disponible || !Double.isFinite(precio)
                || pago == null || pago.isBlank()) throw new IllegalArgumentException("Envío inválido");
        int i = encomiendas.indexOf(anterior);
        anterior.vuelo.liberarCarga(anterior.peso);
        v.agregarCarga(kg);
        encomiendas.set(i,new Encomienda(c,v,kg,precio,pago,anterior.fechaVenta));
    }

    // Al cancelar un registro se devuelve el asiento o la capacidad de carga correspondiente.
    public void cancelar(Pasaje p){if(pasajes.remove(p))p.asiento.liberar();}
    public void cancelar(Encomienda e){if(encomiendas.remove(e))e.vuelo.liberarCarga(e.peso);}
    // Comprueba si un objeto está asociado a otros registros para evitar eliminar datos necesarios.
    public boolean usado(Object o){
        for(Pasaje p:pasajes)if(p.cliente==o||p.vuelo==o)return true;
        for(Encomienda e:encomiendas)if(e.cliente==o||e.vuelo==o)return true;
        for(Vuelo v:vuelos)if(v.getAvion()==o||v.getDestino()==o)return true;
        return false;
    }
}