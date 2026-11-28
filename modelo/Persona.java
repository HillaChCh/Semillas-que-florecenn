package semillasflorecen.modelo;

// clase padre de Usuario y Cliente, tiene lo que comparten los dos
// es abstracta porque no se crean personas solas
public abstract class Persona {

    protected String nombre;
    protected String telefono;

    public Persona() {
    }

    public Persona(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // cada clase hija dice como se describe (polimorfismo)
    public abstract String getDescripcion();
}
