package semillasflorecen.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import semillasflorecen.clases.Conexion;
import semillasflorecen.clases.ErroresBD;
import semillasflorecen.excepciones.PersistenciaException;
import semillasflorecen.modelo.Cliente;

// los clientes vienen cargados desde el script, aqui solo se consultan para el pedido
public class ClienteDAO {

    private static final String SQL_ACTIVOS = "SELECT * FROM cliente WHERE activo = TRUE ORDER BY nombre";

    // trae los clientes activos ordenados por nombre
    public List<Cliente> listarActivos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTIVOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente c = new Cliente();
                c.setId(rs.getInt("id"));
                c.setCedula(rs.getString("cedula"));
                c.setNombre(rs.getString("nombre"));
                c.setTelefono(rs.getString("telefono"));
                c.setCorreo(rs.getString("correo"));
                c.setDireccion(rs.getString("direccion"));
                c.setActivo(rs.getBoolean("activo"));
                lista.add(c);
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo consultar los clientes.");
        }
        return lista;
    }
}
