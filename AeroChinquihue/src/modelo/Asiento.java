package modelo;

/**
 * Integrantes: Cesar Berger, Chey Tellez, Benjamin Covarrubias
 */
public class Asiento {
    private String codigo;
    private boolean ocupado;

    public Asiento(String codigo) {
        this.codigo = codigo;
        this.ocupado = false;
    }

    public String getCodigo() {
        return codigo;
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public void ocupar() {
        this.ocupado = true;
    }

    public void liberar() {
        this.ocupado = false;
    }

    @Override
    public String toString() {
        return codigo + (ocupado ? " [Ocupado]" : " [Libre]");
    }
}