// Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet.
import controlador.SistemaControlador;
import persistencia.GestorArchivos;
import modelo.*;
import vista.VistaConsola;
import java.nio.file.*;
import java.time.LocalDate;
import java.io.IOException;

public class PruebaPersistencia {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
        System.out.println("OK: " + mensaje);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("aero-pruebas-");
        Path archivo = dir.resolve("registros.txt");
        GestorArchivos gestor = new GestorArchivos(archivo);
        try {
            SistemaControlador c = new SistemaControlador(new VistaConsola());
            c.poblarDatosIniciales();
            Cliente cliente = c.getClientes().get(1);
            Vuelo vuelo = c.getVuelos().get(1);
            Pasaje p = c.reservar(cliente,vuelo,vuelo.getAsientos().get(0),false,0,"Efectivo");
            Encomienda e = c.enviar(cliente,vuelo,2,"Débito");
            LocalDate fecha = p.fechaVenta;
            c.getClientes().add(new Cliente("TEST-1","José Ñancu",0,false));
            gestor.guardar(c);
            verificar(Files.readString(archivo).contains("José Ñancu"),"archivo de texto UTF-8");

            SistemaControlador reinicio = new SistemaControlador(new VistaConsola());
            gestor.cargar(reinicio);
            Vuelo v = reinicio.getVuelos().get(1);
            verificar(reinicio.getDestinos().size()==13 && reinicio.getAviones().size()==3 &&
                reinicio.getClientes().size()==4 && reinicio.getVuelos().size()==5,"recuperación de datos base y nuevo cliente");
            verificar(reinicio.pasajes.size()==1 && reinicio.encomiendas.size()==1,"recuperación de pasaje y encomienda");
            verificar(v.contarAsientosDisponibles()==8 && v.getAsientos().get(0).isOcupado() &&
                !reinicio.getVuelos().get(3).getAsientos().get(0).isOcupado(),"ocupación por vuelo restaurada");
            verificar(v.getCargaDisponibleKg()==1313,"carga restaurada (1313 kg)");
            verificar(reinicio.totalVentas(fecha)==43000 && reinicio.totalVentas(fecha.minusDays(1))==0,
                "ventas por fecha ($43.000)");
            verificar(reinicio.pasajes.get(0).pago.equals("Efectivo") &&
                reinicio.encomiendas.get(0).pago.equals("Débito"),"medios de pago recuperados");
            Pasaje anterior = reinicio.pasajes.get(0);
            reinicio.modificarPasaje(anterior,anterior.cliente,v,v.getAsientos().get(1),false,20,"Transferencia");
            verificar(!v.getAsientos().get(0).isOcupado() && v.getAsientos().get(1).isOcupado() &&
                reinicio.pasajes.get(0).precio==24000 && reinicio.pasajes.get(0).fechaVenta.equals(fecha),"modificación de reserva y fecha original");
            Encomienda anteriorE = reinicio.encomiendas.get(0);
            try {
                reinicio.modificarEncomienda(anteriorE,anteriorE.cliente,v,2000,"Débito");
                throw new AssertionError("Se aceptó una modificación inválida");
            } catch (IllegalArgumentException esperado) {
                verificar(reinicio.encomiendas.contains(anteriorE) && v.getCargaDisponibleKg()==1313,"modificación inválida conserva envío");
            }
            reinicio.modificarEncomienda(anteriorE,anteriorE.cliente,v,3,"Débito");
            gestor.guardar(reinicio);
            gestor.cargar(reinicio);
            verificar(reinicio.totalVentas(fecha)==48000 && reinicio.getVuelos().get(1).getCargaDisponibleKg()==1312,
                "cambios persistentes y total recalculado ($48.000)");
            reinicio.cancelar(reinicio.pasajes.get(0)); reinicio.cancelar(reinicio.encomiendas.get(0));
            reinicio.getClientes().removeIf(cl->cl.getRut().equals("TEST-1"));
            gestor.guardar(reinicio);
            gestor.cargar(reinicio);
            verificar(reinicio.pasajes.isEmpty() && reinicio.encomiendas.isEmpty() &&
                reinicio.getVuelos().get(1).contarAsientosDisponibles()==9 &&
                reinicio.getVuelos().get(1).getCargaDisponibleKg()==1315 && reinicio.getClientes().size()==3,
                "bajas persistentes y capacidad recuperada");
            Files.writeString(archivo,"AEROCHINQUIHUE\t1\nVUELO\tINCOMPLETO\n");
            try { gestor.cargar(reinicio); throw new AssertionError("Archivo inválido aceptado"); }
            catch (IOException esperado) { verificar(reinicio.getVuelos().size()==5,"archivo inválido no reemplaza listas"); }
            gestor.guardar(new SistemaControlador(new VistaConsola()));
            gestor.cargar(reinicio);
            verificar(reinicio.getVuelos().isEmpty() && reinicio.getClientes().isEmpty(),"archivo vacío válido no repuebla datos");
            System.out.println("Todas las pruebas de persistencia correctas.");
        } finally {
            Files.deleteIfExists(archivo); Files.deleteIfExists(dir);
        }
    }
}
