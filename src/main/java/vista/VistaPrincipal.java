package vista;
import controlador.SistemaControlador;
import modelo.*;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.beans.property.SimpleStringProperty;
import java.time.*;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;

/** Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet. */
public class VistaPrincipal {
 private final SistemaControlador c;
 private final Stage stage;
 private final BorderPane centro=new BorderPane();
 private String pagina="Vuelos";
 private LocalDate fechaResumen=LocalDate.now();
 private boolean todasLasFechas=false;
 public VistaPrincipal(SistemaControlador c, Stage stage){
 this.c=c;this.stage=stage;
 // BorderPane distribuye el encabezado, menú lateral y contenido central.
 BorderPane root=new BorderPane();
 Label titulo=new Label("AeroChinquihue | Aeródromo La Paloma");
 titulo.setMaxWidth(Double.MAX_VALUE);titulo.setPadding(new Insets(18));
 titulo.setStyle("-fx-background-color: #14375a; -fx-text-fill: white; -fx-font-size: 22px;");
 root.setTop(titulo);
 VBox menu=new VBox(8);menu.setPadding(new Insets(12));
 // Cada botón del menú cambia la sección visible mediante un evento de JavaFX.
 for(String n:new String[]{"Vuelos","Destinos","Aviones","Clientes","Pasajes","Encomiendas","Asientos","Resumen"}){
 Button b=new Button(n);b.setMaxWidth(Double.MAX_VALUE);b.setOnAction(e->{pagina=n;mostrar();});menu.getChildren().add(b);}
 Button guardar=new Button("Guardar datos");guardar.setMaxWidth(Double.MAX_VALUE);guardar.setOnAction(e->accion(()->{}));menu.getChildren().add(guardar);
 root.setLeft(menu);centro.setPadding(new Insets(15));root.setCenter(centro);
 stage.setOnCloseRequest(e->{try{c.guardarDatos();}catch(IOException ex){e.consume();error(ex);}});
 stage.setTitle("AeroChinquihue - Sistema de gestión aérea");stage.setScene(new Scene(root,1100,650));mostrar();stage.show();
 }
 private String dinero(double n){return String.format(new Locale("es","CL"),"$%,.0f",n);}
 private void error(Exception e){aviso(e.getMessage());}
 // Ejecuta la acción, actualiza la pantalla y muestra un aviso si ocurre un error.
 private void accion(Runnable r){try{r.run();c.guardarDatos();mostrar();}catch(IOException e){mostrar();aviso("No se pudieron guardar los cambios. Usa Guardar datos para reintentar. "+e.getMessage());}catch(Exception e){mostrar();error(e);}}
 private Button boton(String n,Runnable r){Button b=new Button(n);b.setOnAction(e->accion(r));return b;}
 // Reconstruye el contenido central según el módulo seleccionado.
 private void mostrar(){centro.setCenter(null);centro.setBottom(null);Label t=new Label(pagina);t.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");centro.setTop(t);
 switch(pagina){
 case "Destinos": tabla(c.getDestinos(),new String[]{"Destino","Pasaje","Encomienda/kg"},o->{Destino d=(Destino)o;return new Object[]{d.getNombre(),dinero(d.getPrecioPasaje()),dinero(d.getPrecioEncomiendaKg())};});break;
 case "Aviones":tabla(c.getAviones(),new String[]{"Matrícula","Modelo","Cupos","Carga kg"},o->{Avion a=(Avion)o;return new Object[]{a.getMatricula(),a.getModelo(),a.getCapacidadPasajeros(),a.getCapacidadCargaKg()};});break;
 case "Clientes":tabla(c.getClientes(),new String[]{"RUT","Nombre","Vuelos realizados","Emergencia"},o->{Cliente a=(Cliente)o;return new Object[]{a.getRut(),a.getNombre(),a.getVuelosRealizados(),a.isEsPersonalEmergencia()};});break;
 case "Vuelos":tabla(c.getVuelos(),new String[]{"Código","Destino","Avión","Fecha","Hora","Cupos libres","Carga libre kg","Extraordinario"},o->{Vuelo v=(Vuelo)o;return new Object[]{v.getCodigoVuelo(),v.getDestino().getNombre(),v.getAvion().getMatricula(),v.getFecha(),v.getHora(),v.contarAsientosDisponibles(),v.getCargaDisponibleKg(),v.isEsExtraordinario()};});break;
 case "Pasajes":tabla(c.pasajes,new String[]{"Cliente","Vuelo","Asiento","Total","Pago","Fecha venta"},o->{Pasaje p=(Pasaje)o;return new Object[]{p.cliente.getNombre(),p.vuelo.getCodigoVuelo(),p.asiento.getCodigo(),dinero(p.precio),p.pago,p.fechaVenta};});break;
 case "Encomiendas":tabla(c.encomiendas,new String[]{"Cliente","Destino","Vuelo","Entrega estimada","Peso kg","Total","Pago","Fecha venta"},o->{Encomienda e=(Encomienda)o;return new Object[]{e.cliente.getNombre(),e.vuelo.getDestino().getNombre(),e.vuelo.getCodigoVuelo(),e.vuelo.getFecha(),e.peso,dinero(e.precio),e.pago,e.fechaVenta};});break;
 case "Asientos":
 ComboBox<Vuelo> f=combo(c.getVuelos(),null);
 FlowPane g=new FlowPane(8,8);
 Runnable actualizar=()->{g.getChildren().clear();Vuelo v=f.getValue();if(v!=null)for(Asiento a:v.getAsientos()){Button b=new Button(a.toString());b.setDisable(a.isOcupado());b.setStyle(a.isOcupado()?"-fx-background-color: lightgray;":"-fx-background-color: lightgreen;");b.setOnAction(e->accion(()->venta(false,null,v,a)));g.getChildren().add(b);}};
 f.setOnAction(e->actualizar.run());actualizar.run();centro.setCenter(new VBox(12,f,g));break;
 default: mostrarResumen();
 }}
 // El resumen utiliza la fecha de venta, no la fecha de salida del vuelo.
 private void mostrarResumen(){
 DatePicker fecha=new DatePicker(fechaResumen);
 CheckBox todas=new CheckBox("Todas las fechas"); todas.setSelected(todasLasFechas);
 fecha.setDisable(todasLasFechas);
 TextArea resumen=new TextArea(); resumen.setEditable(false);
 Runnable actualizar=()->{
 LocalDate f=todas.isSelected()?null:fecha.getValue();
 long p=c.pasajes.stream().filter(x->f==null||f.equals(x.fechaVenta)).count();
 long en=c.encomiendas.stream().filter(x->f==null||f.equals(x.fechaVenta)).count();
 StringBuilder detalle=new StringBuilder();
 int cupos=0; double carga=0;
 List<Vuelo> vuelos=c.vuelosPorFecha(f);
 for(Vuelo v:vuelos){
  cupos+=v.contarAsientosDisponibles(); carga+=v.getCargaDisponibleKg();
  detalle.append(v.getFecha()).append(" ").append(v.getHora()).append(" | ")
    .append(v.getCodigoVuelo()).append(" | ").append(v.getDestino().getNombre())
    .append(" | ").append(v.contarAsientosDisponibles()).append(" cupos libres | ")
    .append(String.format(Locale.ROOT,"%.2f",v.getCargaDisponibleKg())).append(" kg libres\n");
 }
 resumen.setText("Ventas: "+(f==null?"Todas las fechas":f)+"\nPasajes: "+p+"\nEncomiendas: "+en+
 "\nTotal de ventas: "+dinero(c.totalVentas(f))+
 "\n\nDISPONIBILIDAD DE VUELOS (fecha de salida)\nVuelos programados: "+vuelos.size()+
 "\nCupos libres: "+cupos+"\nCarga libre total: "+String.format(Locale.ROOT,"%.2f kg",carga)+
 "\n\n"+(vuelos.isEmpty()?"No hay vuelos para esta fecha.":detalle.toString()));
 };
 fecha.setOnAction(e->{if(fecha.getValue()==null)fecha.setValue(LocalDate.now());fechaResumen=fecha.getValue();actualizar.run();});
 todas.setOnAction(e->{todasLasFechas=todas.isSelected();fecha.setDisable(todasLasFechas);actualizar.run();});
 actualizar.run();
 Button extraordinario=boton("Programar vuelo extraordinario",()->{pagina="Vuelos";editar(null,true);});
 VBox caja=new VBox(12,new HBox(10,new Label("Fecha de consulta"),fecha,todas),resumen,extraordinario);
 VBox.setVgrow(resumen,Priority.ALWAYS);centro.setCenter(caja);
 }
 private void aviso(String mensaje){Alert a=new Alert(Alert.AlertType.INFORMATION,mensaje);a.initOwner(stage);a.showAndWait();}
 private boolean confirmar(String mensaje){Alert a=new Alert(Alert.AlertType.CONFIRMATION,mensaje,ButtonType.YES,ButtonType.NO);a.initOwner(stage);return a.showAndWait().orElse(ButtonType.NO)==ButtonType.YES;}
 // Reutiliza una misma tabla para los distintos modelos, recibiendo sus columnas y datos.
 private void tabla(List<?> lista,String[] columnas,Function<Object,Object[]> fila){
 TableView<Object> t=new TableView<>();
 for(int i=0;i<columnas.length;i++){final int indice=i;TableColumn<Object,String> col=new TableColumn<>(columnas[i]);col.setCellValueFactory(d->new SimpleStringProperty(String.valueOf(fila.apply(d.getValue())[indice])));t.getColumns().add(col);}
 t.getItems().addAll(lista);t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);centro.setCenter(t);
 if(pagina.equals("Vuelos")){
  TextField buscar=new TextField();buscar.setPromptText("Código o destino");
  DatePicker fecha=new DatePicker();fecha.setPromptText("Fecha de vuelo");
  ComboBox<String> tipo=combo(Arrays.asList("Todos","Regulares","Extraordinarios"),null);
  Runnable filtrar=()->{
   t.getItems().clear();
   String q=buscar.getText().strip().toLowerCase(Locale.ROOT);
   for(Object o:lista){Vuelo v=(Vuelo)o;
    if((fecha.getValue()==null||fecha.getValue().equals(v.getFecha())) &&
       ("Todos".equals(tipo.getValue())||("Extraordinarios".equals(tipo.getValue())==v.isEsExtraordinario())) &&
       (v.getCodigoVuelo().toLowerCase(Locale.ROOT).contains(q)||v.getDestino().getNombre().toLowerCase(Locale.ROOT).contains(q))) t.getItems().add(v);
   }
  };
  buscar.textProperty().addListener((obs,antes,ahora)->filtrar.run());fecha.setOnAction(e->filtrar.run());tipo.setOnAction(e->filtrar.run());
  Button limpiar=new Button("Limpiar");limpiar.setOnAction(e->{buscar.clear();fecha.setValue(null);tipo.getSelectionModel().selectFirst();filtrar.run();});
  VBox caja=new VBox(10,new HBox(8,new Label("Buscar"),buscar,fecha,tipo,limpiar),t);VBox.setVgrow(t,Priority.ALWAYS);centro.setCenter(caja);
 }
 // Los botones CRUD operan sobre el registro seleccionado en la tabla.
 HBox b=new HBox(8);b.setPadding(new Insets(12,0,0,0));
 b.getChildren().addAll(boton("Agregar",()->editar(null)),boton("Consultar",()->aviso(Arrays.toString(fila.apply(seleccion(t))))),boton("Modificar",()->editar(seleccion(t))),boton("Eliminar",()->{Object o=seleccion(t);if(confirmar("¿Eliminar registro?")){if(o instanceof Pasaje)c.cancelar((Pasaje)o);else if(o instanceof Encomienda)c.cancelar((Encomienda)o);else{if(c.usado(o))throw new IllegalArgumentException("Registro asociado a otro registro");lista.remove(o);}}}));
 if(pagina.equals("Vuelos"))b.getChildren().addAll(boton("Reservar pasaje",()->venta(false,null,(Vuelo)seleccion(t),null)),boton("Enviar encomienda",()->venta(true,null,(Vuelo)seleccion(t),null)));centro.setBottom(b);
 }
 private Object seleccion(TableView<Object> t){Object o=t.getSelectionModel().getSelectedItem();if(o==null)throw new IllegalArgumentException("Selecciona un registro");return o;}
 private <T> ComboBox<T> combo(List<T> l,T seleccionado){ComboBox<T> b=new ComboBox<>();b.getItems().addAll(l);if(seleccionado!=null)b.setValue(seleccionado);else b.getSelectionModel().selectFirst();return b;}
 private TextField campo(Object x){return new TextField(x==null?"":x.toString());}
 // Construye formularios reutilizables con GridPane y espera la confirmación del usuario.
 private boolean dialogo(String titulo,Object... campos){Dialog<ButtonType> d=new Dialog<>();d.initOwner(stage);d.setTitle(titulo);GridPane g=new GridPane();g.setHgap(10);g.setVgap(10);g.setPadding(new Insets(12));for(int i=0;i<campos.length;i+=2){g.add(new Label(campos[i].toString()),0,i/2);g.add((Node)campos[i+1],1,i/2);}d.getDialogPane().setContent(g);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);return d.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK;}
 private String texto(TextField f){String s=f.getText().trim();if(s.contains("\t")||s.contains("\n")||s.contains("\r"))throw new IllegalArgumentException("Campo con separador inválido");if(s.isEmpty())throw new IllegalArgumentException("Completa los campos");return s;}
 private double numero(TextField f){double n=Double.parseDouble(texto(f));if(!Double.isFinite(n)||n<0)throw new IllegalArgumentException("Número inválido");return n;}
 private int entero(TextField f){int n=Integer.parseInt(texto(f));if(n<0)throw new IllegalArgumentException("Número inválido");return n;}
 // Evita identificadores repetidos al agregar o modificar un registro.
 private void unico(List<?> l,Object actual,String id,java.util.function.Function<Object,String> key){for(Object x:l)if(x!=actual&&key.apply(x).equalsIgnoreCase(id))throw new IllegalArgumentException("Identificador duplicado");}
 // Selecciona el formulario según el módulo; un objeto nulo indica que se está creando un registro.
 private void editar(Object o){editar(o,false);}
 private void editar(Object o,boolean extraordinario){switch(pagina){
 case "Destinos":{Destino d=(Destino)o;TextField n=campo(d==null?null:d.getNombre()),p=campo(d==null?null:d.getPrecioPasaje()),k=campo(d==null?null:d.getPrecioEncomiendaKg());if(dialogo("Destino","Nombre",n,"Pasaje",p,"Precio/kg",k)){String s=texto(n);double a=numero(p),b=numero(k);unico(c.getDestinos(),d,s,x->((Destino)x).getNombre());if(d==null)c.getDestinos().add(new Destino(s,a,b));else d.actualizar(s,a,b);}break;}
 case "Clientes":{Cliente d=(Cliente)o;TextField n=campo(d==null?null:d.getRut()),p=campo(d==null?null:d.getNombre()),k=campo(d==null?0:d.getVuelosRealizados());CheckBox e=new CheckBox("Sí");e.setSelected(d!=null&&d.isEsPersonalEmergencia());if(dialogo("Cliente","RUT",n,"Nombre",p,"Vuelos realizados",k,"Emergencia",e)){String s=texto(n),a=texto(p);int b=entero(k);unico(c.getClientes(),d,s,x->((Cliente)x).getRut());if(d==null)c.getClientes().add(new Cliente(s,a,b,e.isSelected()));else d.actualizar(s,a,b,e.isSelected());}break;}
 case "Aviones":{Avion d=(Avion)o;if(d!=null&&c.usado(d))throw new IllegalArgumentException("Avión asociado a vuelos; elimina primero esas asociaciones");TextField n=campo(d==null?null:d.getMatricula()),p=campo(d==null?null:d.getModelo()),k=campo(d==null?null:d.getCapacidadPasajeros()),g=campo(d==null?null:d.getCapacidadCargaKg());if(dialogo("Avión","Matrícula",n,"Modelo",p,"Cupos",k,"Carga kg",g)){String s=texto(n),a=texto(p);int b=entero(k);double z=numero(g);if(b==0||z==0)throw new IllegalArgumentException("Capacidad positiva requerida");unico(c.getAviones(),d,s,x->((Avion)x).getMatricula());if(d==null)c.getAviones().add(new Avion(s,a,b,z));else d.actualizar(s,a,b,z);}break;}
 case "Vuelos":{Vuelo d=(Vuelo)o;if(d!=null&&c.usado(d))throw new IllegalArgumentException("Vuelo con reservas; cancélalas primero");TextField n=campo(d==null?null:d.getCodigoVuelo()),f=campo(d==null?LocalDate.now():d.getFecha()),h=campo(d==null?"08:30":d.getHora());ComboBox<Destino> de=combo(c.getDestinos(),d==null?null:d.getDestino());ComboBox<Avion> av=combo(c.getAviones(),d==null?null:d.getAvion());CheckBox ex=new CheckBox("Sí");ex.setSelected(d!=null?d.isEsExtraordinario():extraordinario);if(dialogo("Vuelo","Código",n,"Destino",de,"Avión",av,"Fecha AAAA-MM-DD",f,"Hora HH:MM",h,"Extraordinario",ex)){String s=texto(n);Destino a=(Destino)de.getValue();Avion b=(Avion)av.getValue();LocalDate fecha=LocalDate.parse(texto(f));LocalTime hora=LocalTime.parse(texto(h));if(a==null||b==null)throw new IllegalArgumentException("Falta destino o avión");unico(c.getVuelos(),d,s,x->((Vuelo)x).getCodigoVuelo());for(Vuelo v:c.getVuelos())if(v!=d&&v.getAvion()==b&&v.getFecha().equals(fecha)&&v.getHora().equals(hora))throw new IllegalArgumentException("Avión ya programado a esa hora");if(d==null)c.getVuelos().add(new Vuelo(s,a,b,fecha,hora,ex.isSelected()));else d.actualizar(s,a,b,fecha,hora,ex.isSelected());}break;}
 case "Pasajes":venta(false,o,null,null);break;case "Encomiendas":venta(true,o,null,null);break;
 }}
 // Prepara el formulario de pasajes o encomiendas y actualiza los asientos disponibles al cambiar de vuelo.
 private void venta(boolean carga,Object anterior,Vuelo inicial,Asiento asientoInicial){Pasaje p=anterior instanceof Pasaje?(Pasaje)anterior:null;Encomienda en=anterior instanceof Encomienda?(Encomienda)anterior:null;ComboBox<Cliente> cli=combo(c.getClientes(),p!=null?p.cliente:en!=null?en.cliente:null);ComboBox<Vuelo> vue=combo(c.getVuelos(),p!=null?p.vuelo:en!=null?en.vuelo:inicial);ComboBox<Asiento> asi=new ComboBox<>();Runnable llenar=()->{asi.getItems().clear();Vuelo v=(Vuelo)vue.getValue();if(v!=null)for(Asiento a:v.getAsientos())if(!a.isOcupado()||(p!=null&&a==p.asiento))asi.getItems().add(a);if(!asi.getItems().isEmpty())asi.getSelectionModel().selectFirst();};vue.setOnAction(e->llenar.run());llenar.run();if(p!=null)asi.setValue(p.asiento);else if(asientoInicial!=null)asi.setValue(asientoInicial);TextField kg=campo(en==null?1:en.peso),desc=campo(p==null?0:p.descuentoAutorizado);CheckBox em=new CheckBox("Estado de emergencia");em.setSelected(p!=null&&p.emergencia);ComboBox<String> pago=combo(Arrays.asList("Efectivo","Débito","Crédito","Transferencia"),null);if(p!=null)pago.setValue(p.pago);if(en!=null)pago.setValue(en.pago);
 // Valida los datos, calcula el total y solicita confirmación antes de registrar o reemplazar la operación.
 boolean ok=carga?dialogo("Encomienda","Cliente",cli,"Vuelo",vue,"Peso kg",kg,"Medio de pago",pago):dialogo("Pasaje","Cliente",cli,"Vuelo",vue,"Asiento",asi,"Emergencia",em,"Descuento autorizado (%)",desc,"Medio de pago",pago);if(!ok)return;Cliente cl=(Cliente)cli.getValue();Vuelo v=(Vuelo)vue.getValue();Asiento a=(Asiento)asi.getValue();if(cl==null||v==null||(!carga&&a==null))throw new IllegalArgumentException("No hay disponibilidad o faltan datos");double peso=carga?numero(kg):0;double descuento=carga?0:numero(desc);if(carga&&(peso<=0||peso>v.getCargaDisponibleKg()+(en!=null&&en.vuelo==v?en.peso:0)))throw new IllegalArgumentException("Peso fuera de capacidad");double total=carga?v.getDestino().calcularCostoEncomienda(peso):c.precioPasaje(cl,v,em.isSelected(),descuento);String detalles="Total: "+dinero(total);
 if(carga)detalles+="\nRetiro en aeródromo de "+v.getDestino().getNombre()+
  "\nEntrega estimada: "+v.getFecha()+" (vuelo "+v.getCodigoVuelo()+" a las "+v.getHora()+")";
 if(!confirmar(detalles+"\n¿Confirmar?"))return;String medio=(String)pago.getValue();if(carga){if(en==null)c.enviar(cl,v,peso,medio);else c.modificarEncomienda(en,cl,v,peso,medio);}else {if(p==null)c.reservar(cl,v,a,em.isSelected(),descuento,medio);else c.modificarPasaje(p,cl,v,a,em.isSelected(),descuento,medio);}}
}
