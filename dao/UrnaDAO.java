package semillasflorecen.dao;

import semillasflorecen.clases.Conexion;
import semillasflorecen.clases.ErroresBD;
import semillasflorecen.excepciones.PersistenciaException;
import semillasflorecen.modelo.Urna;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// CRUD de la tabla urna
public class UrnaDAO implements ICrud<Urna> {

    private static final String SQL_INSERTAR =
            "INSERT INTO urna (codigo, nombre, id_categoria, especie_arbol, precio, existencias) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    // el nombre de la categoria se trae con JOIN en una sola consulta
    private static final String SQL_SELECT =
            "SELECT u.*, c.nombre AS categoria FROM urna u JOIN categoria c ON c.id = u.id_categoria";
    private static final String SQL_ACTUALIZAR =
            "UPDATE urna SET codigo = ?, nombre = ?, id_categoria = ?, especie_arbol = ?, precio = ?, "
            + "existencias = ? WHERE id = ?";
    private static final String SQL_ACTIVO = "UPDATE urna SET activo = ? WHERE id = ?";
    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM urna WHERE codigo = ? AND id <> ?";
    private static final String SQL_ELIMINAR = "DELETE FROM urna WHERE id = ?";

    @Override
    // guarda una urna nueva y devuelve el id que le dio MySQL
    public int insertar(Urna u) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getCodigo().trim().toUpperCase());
            ps.setString(2, u.getNombre().trim());
            ps.setInt(3, u.getIdCategoria());
            ps.setString(4, u.getEspecieArbol().trim());
            ps.setBigDecimal(5, u.getPrecio());
            ps.setInt(6, u.getExistencias());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                llaves.next();
                u.setId(llaves.getInt(1));
            }
            return u.getId();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe una urna con el codigo " + u.getCodigo() + ".", e);
            }
            throw ErroresBD.traducir(e, "No se pudo guardar la urna.");
        }
    }

    @Override
    // busca una urna por id
    public Optional<Urna> buscarPorId(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + " WHERE u.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo consultar la urna.");
        }
    }

    @Override
    // lista todas las urnas
    public List<Urna> listar() throws PersistenciaException {
        return buscar("");
    }

    // busca por codigo o por nombre
    public List<Urna> buscar(String texto) throws PersistenciaException {
        List<Urna> lista = new ArrayList<>();
        String sql = SQL_SELECT + " WHERE u.codigo LIKE ? OR u.nombre LIKE ? ORDER BY u.codigo";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + texto.trim() + "%");
            ps.setString(2, "%" + texto.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leer(rs));
                }
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo consultar las urnas.");
        }
        return lista;
    }

    // revisa en Java si el codigo ya existe antes de guardar
    public boolean existeCodigo(String codigo, int idExcluir) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo.trim().toUpperCase());
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo validar el codigo.");
        }
    }

    // para el pedido: solo urnas activas que tengan existencias
    public List<Urna> listarDisponibles() throws PersistenciaException {
        List<Urna> lista = new ArrayList<>();
        String sql = SQL_SELECT + " WHERE u.activo = TRUE AND u.existencias > 0 ORDER BY u.codigo";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leer(rs));
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo consultar las urnas.");
        }
        return lista;
    }

    @Override
    // edita una urna
    public void actualizar(Urna u) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, u.getCodigo().trim().toUpperCase());
            ps.setString(2, u.getNombre().trim());
            ps.setInt(3, u.getIdCategoria());
            ps.setString(4, u.getEspecieArbol().trim());
            ps.setBigDecimal(5, u.getPrecio());
            ps.setInt(6, u.getExistencias());
            ps.setInt(7, u.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La urna ya no existe.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe una urna con el codigo " + u.getCodigo() + ".", e);
            }
            throw ErroresBD.traducir(e, "No se pudo actualizar la urna.");
        }
    }

    // dar de baja o reactivar la urna (borrado logico, la fila se queda)
    public void cambiarActivo(int id, boolean activo) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTIVO)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo cambiar el estado de la urna.");
        }
    }

    @Override
    // borrado fisico, solo lo puede hacer el administrador
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (ErroresBD.esRegistroEnUso(e)) {
                throw new PersistenciaException("No se puede eliminar la urna porque aparece en pedidos.\n"
                        + "Puede darla de baja (desactivarla) en su lugar.", e);
            }
            throw ErroresBD.traducir(e, "No se pudo eliminar la urna.");
        }
    }

    // pasa una fila del ResultSet a un objeto Urna
    private Urna leer(ResultSet rs) throws SQLException {
        Urna u = new Urna();
        u.setId(rs.getInt("id"));
        u.setCodigo(rs.getString("codigo"));
        u.setNombre(rs.getString("nombre"));
        u.setIdCategoria(rs.getInt("id_categoria"));
        u.setNombreCategoria(rs.getString("categoria"));
        u.setEspecieArbol(rs.getString("especie_arbol"));
        u.setPrecio(rs.getBigDecimal("precio"));
        u.setExistencias(rs.getInt("existencias"));
        u.setActivo(rs.getBoolean("activo"));
        return u;
    }
}
