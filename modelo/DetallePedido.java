package semillasflorecen.modelo;

import java.math.BigDecimal;

// una linea del pedido: que urna, cuantas y a que precio
public class DetallePedido {

    private int idUrna;
    private String codigoUrna;
    private String nombreUrna;
    private int cantidad;
    private BigDecimal precioUnitario;

    // se crea a partir de la urna elegida, el precio se guarda como estaba en ese momento
    public DetallePedido(Urna urna, int cantidad) {
        this.idUrna = urna.getId();
        this.codigoUrna = urna.getCodigo();
        this.nombreUrna = urna.getNombre();
        this.precioUnitario = urna.getPrecio();
        this.cantidad = cantidad;
    }

    // precio por cantidad
    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public int getIdUrna() {
        return idUrna;
    }

    public String getCodigoUrna() {
        return codigoUrna;
    }

    public String getNombreUrna() {
        return nombreUrna;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

}
