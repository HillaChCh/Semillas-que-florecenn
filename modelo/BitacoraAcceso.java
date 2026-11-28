package semillasflorecen.modelo;

import java.sql.Timestamp;

// un registro de la bitacora: quien intento entrar, si pudo y cuando
public class BitacoraAcceso {

    private int id;
    private String correo;
    private boolean exitoso;
    private Timestamp fecha;

    public BitacoraAcceso(int id, String correo, boolean exitoso, Timestamp fecha) {
        this.id = id;
        this.correo = correo;
        this.exitoso = exitoso;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public String getCorreo() {
        return correo;
    }

    public boolean isExitoso() {
        return exitoso;
    }

    public Timestamp getFecha() {
        return fecha;
    }
}
