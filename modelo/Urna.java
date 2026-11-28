package semillasflorecen.modelo;

import java.math.BigDecimal;

// urna biodegradable, cada una pertenece a una categoria
public class Urna {

    private int id;
    private String codigo;
    private String nombre;
    // llave foranea hacia categoria
    private int idCategoria;
    // el nombre de la categoria se trae con JOIN, no se guarda en la tabla urna
    private String nombreCategoria;
    private String especieArbol;
    // para dinero se usa BigDecimal y no double
    private BigDecimal precio;
    private int existencias;
    // si esta en false la urna esta dada de baja (borrado logico)
    private boolean activo = true;

    public Urna() {
    }

    @Override
    // asi se ve en el JComboBox del pedido
    public String toString() {
        return codigo + " - " + nombre;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public String getEspecieArbol() {
        return especieArbol;
    }

    public void setEspecieArbol(String especieArbol) {
        this.especieArbol = especieArbol;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getExistencias() {
        return existencias;
    }

    public void setExistencias(int existencias) {
        this.existencias = existencias;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

}
