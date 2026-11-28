package semillasflorecen.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// pedido de un cliente, tiene varias lineas (DetallePedido)
public class Pedido {

    private int id;
    private int idCliente;
    private int idUsuario;
    private String observaciones;
    private List<DetallePedido> detalles = new ArrayList<>();

    public Pedido() {
    }

    // suma los subtotales de las lineas, el total no se guarda en la base
    public BigDecimal calcularTotal() {
        BigDecimal suma = BigDecimal.ZERO;
        for (DetallePedido d : detalles) {
            suma = suma.add(d.getSubtotal());
        }
        return suma;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }
}
