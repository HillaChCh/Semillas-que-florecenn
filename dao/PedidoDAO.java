package semillasflorecen.dao;

import semillasflorecen.clases.Conexion;
import semillasflorecen.clases.ErroresBD;
import semillasflorecen.excepciones.PersistenciaException;
import semillasflorecen.modelo.DetallePedido;
import semillasflorecen.modelo.Pedido;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// guarda los pedidos, aqui esta la transaccion
public class PedidoDAO {

    private static final String SQL_PEDIDO =
            "INSERT INTO pedido (id_cliente, id_usuario, observaciones) VALUES (?, ?, ?)";
    private static final String SQL_DETALLE =
            "INSERT INTO detalle_pedido (id_pedido, id_urna, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
    // rebaja las existencias solo si alcanzan
    // si no alcanzan no actualiza ninguna fila y eso se usa para detectar el error
    private static final String SQL_REBAJAR =
            "UPDATE urna SET existencias = existencias - ? "
            + "WHERE id = ? AND activo = TRUE AND existencias >= ?";

    // TRANSACCION: inserta el pedido, sus lineas y rebaja las existencias
    // o se guarda todo o no se guarda nada
    public int registrar(Pedido p) throws PersistenciaException {
        if (p.getDetalles().isEmpty()) {
            throw new PersistenciaException("El pedido debe tener al menos una urna.");
        }

        try (Connection con = Conexion.getConnection()) {
            // 1. se apaga el autocommit para que nada se guarde hasta el commit
            con.setAutoCommit(false);
            try (PreparedStatement psPedido = con.prepareStatement(SQL_PEDIDO, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psDetalle = con.prepareStatement(SQL_DETALLE);
                 PreparedStatement psRebajar = con.prepareStatement(SQL_REBAJAR)) {

                // INSERT del pedido
                psPedido.setInt(1, p.getIdCliente());
                psPedido.setInt(2, p.getIdUsuario());
                psPedido.setString(3, p.getObservaciones());
                psPedido.executeUpdate();

                int idPedido;
                // se saca el id del pedido para usarlo en las lineas
                try (ResultSet llaves = psPedido.getGeneratedKeys()) {
                    llaves.next();
                    idPedido = llaves.getInt(1);
                }

                // por cada linea: INSERT del detalle y UPDATE de existencias
                for (DetallePedido d : p.getDetalles()) {
                    psDetalle.setInt(1, idPedido);
                    psDetalle.setInt(2, d.getIdUrna());
                    psDetalle.setInt(3, d.getCantidad());
                    psDetalle.setBigDecimal(4, d.getPrecioUnitario());
                    psDetalle.executeUpdate();

                    psRebajar.setInt(1, d.getCantidad());
                    psRebajar.setInt(2, d.getIdUrna());
                    psRebajar.setInt(3, d.getCantidad());
                    // si no se actualizo ninguna fila es porque no hay suficientes existencias
                    if (psRebajar.executeUpdate() == 0) {
                        throw new PersistenciaException("No hay existencias suficientes de "
                                + d.getCodigoUrna() + " (" + d.getNombreUrna() + ").\n"
                                + "No se guardo nada del pedido.");
                    }
                }

                // 2. todo salio bien: se confirman los cambios
                con.commit();
                p.setId(idPedido);
                return idPedido;

            } catch (SQLException e) {
                // 3. algo fallo: se deshace todo lo que se habia hecho
                con.rollback();
                // 1062 aqui significa que la misma urna esta dos veces en el pedido
                if (e.getErrorCode() == 1062) {
                    throw new PersistenciaException("La misma urna aparece dos veces en el pedido.\n"
                            + "No se guardo nada del pedido.", e);
                }
                throw ErroresBD.traducir(e, "No se pudo registrar el pedido. No se guardo nada.");
            } catch (PersistenciaException e) {
                // si no alcanzaron las existencias tambien se deshace todo
                con.rollback();
                throw e;
            } finally {
                // se deja la conexion como estaba
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo registrar el pedido.");
        }
    }
}
