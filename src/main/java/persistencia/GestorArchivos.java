// Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias, Alonso Cadet.
package persistencia;

import controlador.SistemaControlador;
import modelo.*;
import vista.VistaConsola;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;

/** Guarda y recupera los objetos en un archivo de texto UTF-8. */
public class GestorArchivos {
    private final Path ruta;

    public GestorArchivos(Path ruta) { this.ruta = ruta; }
    public boolean existe() { return Files.exists(ruta); }

    // Una línea por objeto. La primera columna indica la clase del registro.
    private void linea(BufferedWriter w, Object... campos) throws IOException {
        for (int i = 0; i < campos.length; i++) {
            String valor = String.valueOf(campos[i]);
            if (valor.contains("\t") || valor.contains("\n") || valor.contains("\r"))
                throw new IOException("Un campo contiene un separador no permitido");
            if (i > 0) w.write("\t");
            w.write(valor);
        }
        w.newLine();
    }

    public void guardar(SistemaControlador c) throws IOException {
        Path destino = ruta.toAbsolutePath();
        Files.createDirectories(destino.getParent());
        Path temporal = Files.createTempFile(destino.getParent(), "registros-", ".tmp");
        try {
            try (BufferedWriter w = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                linea(w, "AEROCHINQUIHUE", 1);
                for (Destino d : c.getDestinos())
                    linea(w,"DESTINO",d.getNombre(),d.getPrecioPasaje(),d.getPrecioEncomiendaKg());
                for (Avion a : c.getAviones())
                    linea(w,"AVION",a.getMatricula(),a.getModelo(),a.getCapacidadPasajeros(),a.getCapacidadCargaKg());
                for (Cliente cl : c.getClientes())
                    linea(w,"CLIENTE",cl.getRut(),cl.getNombre(),cl.getVuelosRealizados(),cl.isEsPersonalEmergencia());
                for (Vuelo v : c.getVuelos())
                    linea(w,"VUELO",v.getCodigoVuelo(),v.getDestino().getNombre(),v.getAvion().getMatricula(),
                        v.getFecha(),v.getHora(),v.isEsExtraordinario());
                for (Pasaje p : c.pasajes)
                    linea(w,"PASAJE",p.cliente.getRut(),p.vuelo.getCodigoVuelo(),p.asiento.getCodigo(),
                        p.precio,p.pago,p.fechaVenta,p.emergencia,p.descuentoAutorizado);
                for (Encomienda e : c.encomiendas)
                    linea(w,"ENCOMIENDA",e.cliente.getRut(),e.vuelo.getCodigoVuelo(),e.peso,e.precio,e.pago,e.fechaVenta);
            }
            // Se reemplaza el archivo solo después de escribir todos los registros.
            try {
                Files.move(temporal,destino,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal,destino,StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(temporal); }
    }

    public void cargar(SistemaControlador c) throws IOException {
        // Se verifica una copia temporal antes de reemplazar las listas del programa.
        SistemaControlador datos = new SistemaControlador(new VistaConsola());
        Map<String,Destino> destinos = new HashMap<>();
        Map<String,Avion> aviones = new HashMap<>();
        Map<String,Cliente> clientes = new HashMap<>();
        Map<String,Vuelo> vuelos = new HashMap<>();
        int numero = 1;
        try (BufferedReader r = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            if (!"AEROCHINQUIHUE\t1".equals(r.readLine())) throw new IOException("Formato de archivo incorrecto");
            String linea;
            while ((linea = r.readLine()) != null) {
                numero++;
                String[] f = linea.split("\t", -1);
                switch (f[0]) {
                    case "DESTINO": {
                        cantidad(f,4);
                        Destino d = new Destino(texto(f[1]),numero(f[2]),numero(f[3]));
                        insertar(destinos,f[1],d); datos.getDestinos().add(d); break;
                    }
                    case "AVION": {
                        cantidad(f,5);
                        int cupos = Integer.parseInt(f[3]); double carga = numero(f[4]);
                        if (cupos <= 0 || carga <= 0) throw new IllegalArgumentException("Capacidad inválida");
                        Avion a = new Avion(texto(f[1]),texto(f[2]),cupos,carga);
                        insertar(aviones,f[1],a); datos.getAviones().add(a); break;
                    }
                    case "CLIENTE": {
                        cantidad(f,5);
                        int realizados = Integer.parseInt(f[3]);
                        if (realizados < 0) throw new IllegalArgumentException("Cantidad inválida");
                        Cliente cl = new Cliente(texto(f[1]),texto(f[2]),realizados,booleano(f[4]));
                        insertar(clientes,f[1],cl); datos.getClientes().add(cl); break;
                    }
                    case "VUELO": {
                        cantidad(f,7);
                        Vuelo v = new Vuelo(texto(f[1]),buscar(destinos,f[2]),buscar(aviones,f[3]),
                            LocalDate.parse(f[4]),LocalTime.parse(f[5]),booleano(f[6]));
                        for (Vuelo otro : datos.getVuelos())
                            if (otro.getAvion() == v.getAvion() && otro.getFecha().equals(v.getFecha()) && otro.getHora().equals(v.getHora()))
                                throw new IllegalArgumentException("Avión con horario duplicado");
                        insertar(vuelos,f[1],v); datos.getVuelos().add(v); break;
                    }
                    case "PASAJE": {
                        cantidad(f,9);
                        Cliente cl = buscar(clientes,f[1]); Vuelo v = buscar(vuelos,f[2]);
                        Asiento a = null;
                        for (Asiento asiento : v.getAsientos()) if (asiento.getCodigo().equals(f[3])) a = asiento;
                        if (a == null || a.isOcupado()) throw new IllegalArgumentException("Asiento inválido o duplicado");
                        double descuento = numero(f[8]);
                        if (descuento > 100) throw new IllegalArgumentException("Descuento inválido");
                        Pasaje p = new Pasaje(cl,v,a,numero(f[4]),texto(f[5]),LocalDate.parse(f[6]),booleano(f[7]),descuento);
                        a.ocupar(); datos.pasajes.add(p); break;
                    }
                    case "ENCOMIENDA": {
                        cantidad(f,7);
                        Cliente cl = buscar(clientes,f[1]); Vuelo v = buscar(vuelos,f[2]);
                        double peso = numero(f[3]);
                        if (peso <= 0) throw new IllegalArgumentException("Peso inválido");
                        Encomienda e = new Encomienda(cl,v,peso,numero(f[4]),texto(f[5]),LocalDate.parse(f[6]));
                        v.agregarCarga(peso); datos.encomiendas.add(e); break;
                    }
                    default: throw new IllegalArgumentException("Tipo de registro desconocido");
                }
            }
        } catch (RuntimeException e) {
            throw new IOException("Error en la línea " + numero + ": " + e.getMessage(), e);
        }
        c.getDestinos().clear(); c.getDestinos().addAll(datos.getDestinos());
        c.getAviones().clear(); c.getAviones().addAll(datos.getAviones());
        c.getClientes().clear(); c.getClientes().addAll(datos.getClientes());
        c.getVuelos().clear(); c.getVuelos().addAll(datos.getVuelos());
        c.pasajes.clear(); c.pasajes.addAll(datos.pasajes);
        c.encomiendas.clear(); c.encomiendas.addAll(datos.encomiendas);
    }

    private void cantidad(String[] f, int n) {
        if (f.length != n) throw new IllegalArgumentException("Cantidad de campos incorrecta");
    }
    private String texto(String s) {
        if (s.isBlank()) throw new IllegalArgumentException("Campo vacío");
        return s;
    }
    private double numero(String s) {
        double n = Double.parseDouble(s);
        if (!Double.isFinite(n) || n < 0) throw new IllegalArgumentException("Número inválido");
        return n;
    }
    private boolean booleano(String s) {
        if (!s.equals("true") && !s.equals("false")) throw new IllegalArgumentException("Valor lógico inválido");
        return Boolean.parseBoolean(s);
    }
    private <T> void insertar(Map<String,T> m, String id, T dato) {
        if (m.putIfAbsent(id.toLowerCase(Locale.ROOT), dato) != null)
            throw new IllegalArgumentException("Identificador duplicado: " + id);
    }
    private <T> T buscar(Map<String,T> m, String id) {
        T dato = m.get(id.toLowerCase(Locale.ROOT));
        if (dato == null) throw new IllegalArgumentException("Referencia no encontrada: " + id);
        return dato;
    }
}
