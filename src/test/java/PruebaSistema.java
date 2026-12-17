// Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet.
import controlador.SistemaControlador;
import modelo.*;
import java.time.LocalDate;
import java.time.LocalTime;
import vista.VistaConsola;
public class PruebaSistema {
 public static void main(String[] args){
 SistemaControlador c=new SistemaControlador(new VistaConsola());c.poblarDatosIniciales();
 Vuelo a=c.getVuelos().get(1),b=c.getVuelos().get(3);Cliente cl=c.getClientes().get(1);
 Pasaje p=c.reservar(cl,a,a.getAsientos().get(0),false,0,"Efectivo");
 if(p.precio!=27000||b.getAsientos().get(0).isOcupado())throw new AssertionError();
 try{c.reservar(cl,a,p.asiento,false,0,"Efectivo");throw new AssertionError();}catch(IllegalArgumentException ok){}
 Encomienda e=c.enviar(cl,a,2,"Débito");if(e.precio!=16000||a.getCargaDisponibleKg()!=1313)throw new AssertionError();
 try{c.enviar(cl,a,2000,"Débito");throw new AssertionError();}catch(IllegalArgumentException ok){}
 c.cancelar(p);c.cancelar(e);if(a.getCargaDisponibleKg()!=1315||a.contarAsientosDisponibles()!=9)throw new AssertionError();
 if(c.precioPasaje(c.getClientes().get(2),a,true,0)!=0)throw new AssertionError();
 // Comprueba el descuento autorizado y la regla de emergencia.
 if(c.precioPasaje(cl,a,false,25)!=22500 || c.precioPasaje(cl,a,false,100)!=0)throw new AssertionError("Descuento autorizado");
 if(c.precioPasaje(cl,a,true,0)!=27000)throw new AssertionError("Emergencia no aplicable");
 try{c.precioPasaje(cl,a,false,101);throw new AssertionError("Descuento mayor a 100");}catch(IllegalArgumentException ok){}
 // La consulta del gerente muestra los vuelos de salida, ordenados por fecha y hora.
 LocalDate hoy=LocalDate.now();
 if(c.vuelosPorFecha(hoy).size()!=5||!c.vuelosPorFecha(hoy.plusDays(1)).isEmpty())throw new AssertionError("Filtro de fecha");
 Vuelo especial=new Vuelo("AC-999",a.getDestino(),a.getAvion(),hoy.plusDays(1),LocalTime.of(9,0),true);
 c.getVuelos().add(especial);
 if(c.vuelosPorFecha(hoy.plusDays(1)).get(0)!=especial||!especial.isEsExtraordinario())throw new AssertionError("Vuelo extraordinario");
 if(c.vuelosPorFecha(null).size()!=6||c.vuelosPorFecha(hoy).get(0).getHora().compareTo(c.vuelosPorFecha(hoy).get(4).getHora())>=0)throw new AssertionError("Consulta global y orden");
 System.out.println("Pruebas correctas: reservas, envíos, cancelaciones, emergencia, descuento autorizado y disponibilidad por fecha.");
 }
}
