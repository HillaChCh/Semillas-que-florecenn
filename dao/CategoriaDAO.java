package semillasflorecen.dao;

import semillasflorecen.clases.Conexion;
import semillasflorecen.clases.ErroresBD;
import semillasflorecen.excepciones.PersistenciaException;
import semillasflorecen.modelo.Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// CRUD de la tabla categoria
public class CategoriaDAO implements ICrud<Categoria> {

    private static final String SQL_INSERTAR = "INSERT INTO categoria (nombre, descripcion) VALUES (?, ?)";
    private static final String SQL_SELECT = "SELECT id, nombre, descripcion FROM categoria";
    private static final String SQL_ACTUALIZAR = "UPDATE categoria SET nombre = ?, descripcion = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM categoria WHERE id = ?";
    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM categoria WHERE nombre = ? AND id <> ?";

    @Override
    // guarda una categoria nueva y devuelve el id que le dio MySQL
    public int insertar(Categoria c) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombre().trim());
            ps.setString(2, c.getDescripcion());
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                llaves.next();
                c.setId(llaves.getInt(1));
            }
            return c.getId();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe una categoria llamada " + c.getNombre() + ".", e);
            }
            throw ErroresBD.traducir(e, "No se pudo guardar la categoria.");
        }
    }

    @Override
    // busca una categoria por id
    public Optional<Categoria> buscarPorId(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo consultar la categoria.");
        }
    }

    @Override
    // lista todas las categorias
    public List<Categoria> listar() throws PersistenciaException {
        return buscar("");
    }

    // busca por nombre
    public List<Categoria> buscar(String texto) throws PersistenciaException {
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + " WHERE nombre LIKE ? ORDER BY nombre")) {
            ps.setString(1, "%" + texto.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leer(rs));
                }
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo consultar las categorias.");
        }
        return lista;
    }

    @Override
    // edita una categoria
    public void actualizar(Categoria c) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, c.getNombre().trim());
            ps.setString(2, c.getDescripcion());
            ps.setInt(3, c.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La categoria ya no existe.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe una categoria llamada " + c.getNombre() + ".", e);
            }
            throw ErroresBD.traducir(e, "No se pudo actualizar la categoria.");
        }
    }

    @Override
    // elimina la categoria, si tiene urnas la llave foranea no deja (error 1451)
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (ErroresBD.esRegistroEnUso(e)) {
                throw new PersistenciaException("No se puede eliminar la categoria porque tiene urnas asociadas.\n"
                        + "Mueva las urnas a otra categoria primero.", e);
            }
            throw ErroresBD.traducir(e, "No se pudo eliminar la categoria.");
        }
    }

    // revisa en Java si ya hay una categoria con ese nombre antes de guardar
    public boolean existeNombre(String nombre, int idExcluir) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, nombre.trim());
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo validar el nombre.");
        }
    }

    // pasa una fila del ResultSet a un objeto Categoria
    private Categoria leer(ResultSet rs) throws SQLException {
        return new Categoria(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"));
    }
}
