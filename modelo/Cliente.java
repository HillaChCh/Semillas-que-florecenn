package semillasflorecen.modelo;

// cliente que hace pedidos, tambien hereda de Persona
public class Cliente extends Persona {

    private int id;
    private String cedula;
    private String correo;
    private String direccion;
    private boolean activo = true;

    public Cliente() {
    }

    @Override
    // se describe con el nombre y la cedula
    public String getDescripcion() {
        return nombre + " - " + cedula;
    }

    @Override
    // el JComboBox del pedido muestra lo que devuelve toString
    public String toString() {
        return getDescripcion();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
