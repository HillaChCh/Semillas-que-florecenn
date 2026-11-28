package semillasflorecen.dao;

import semillasflorecen.clases.Conexion;
import semillasflorecen.clases.ErroresBD;
import semillasflorecen.excepciones.PersistenciaException;
import semillasflorecen.modelo.BitacoraAcceso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// guarda y consulta los intentos de inicio de sesion
public class BitacoraAccesoDAO {

    private static final String SQL_REGISTRAR =
            "INSERT INTO bitacora_acceso (correo, exitoso) VALUES (?, ?)";
    private static final String SQL_LISTAR =
            "SELECT id, correo, exitoso, fecha FROM bitacora_acceso "
            + "WHERE correo LIKE ? ORDER BY id DESC";

    // guarda un intento, exitoso o fallido
    public void registrar(String correo, boolean exitoso) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_REGISTRAR)) {
            ps.setString(1, correo);
            ps.setBoolean(2, exitoso);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo guardar la bitacora.");
        }
    }

    // trae la bitacora filtrando por correo, la mas reciente primero
    public List<BitacoraAcceso> listar(String textoCorreo) throws PersistenciaException {
        List<BitacoraAcceso> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR)) {
            // el % va en el valor, no dentro del SQL
            ps.setString(1, "%" + textoCorreo.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new BitacoraAcceso(
                            rs.getInt("id"),
                            rs.getString("correo"),
                            rs.getBoolean("exitoso"),
                            rs.getTimestamp("fecha")));
                }
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo consultar la bitacora.");
        }
        return lista;
    }
}
