import controlador.SistemaControlador;
import modelo.*;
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
 System.out.println("Pruebas correctas");
 }
}
