package semillasflorecen.dao;

import semillasflorecen.clases.ClsEncriptar;
import semillasflorecen.clases.Conexion;
import semillasflorecen.clases.ErroresBD;
import semillasflorecen.excepciones.PersistenciaException;
import semillasflorecen.excepciones.ValidacionException;
import semillasflorecen.modelo.Rol;
import semillasflorecen.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// todo lo de la tabla usuarios
public class UsuarioDAO implements ICrud<Usuario> {

    private static final String SQL_INSERTAR =
            "INSERT INTO usuarios (nombre, telefono, dato_adicional, correo, clave, salt, rol, activo, "
            + "pregunta_seguridad, respuesta_seguridad, respuesta_salt) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
    private static final String SQL_SELECT = "SELECT * FROM usuarios";
    private static final String SQL_ACTUALIZAR =
            "UPDATE usuarios SET nombre = ?, telefono = ?, dato_adicional = ?, correo = ?, "
            + "rol = ?, activo = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM usuarios WHERE id = ?";
    private static final String SQL_ACTIVO = "UPDATE usuarios SET activo = ? WHERE id = ?";
    private static final String SQL_CLAVE = "UPDATE usuarios SET clave = ?, salt = ? WHERE id = ?";
    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM usuarios WHERE correo = ? AND id <> ?";

    // se usa para guardar cada intento de login
    private final BitacoraAccesoDAO bitacora = new BitacoraAccesoDAO();

    @Override
    // registra un usuario nuevo
    // recibe la clave y la respuesta normales y las guarda con hash + salt
    public int insertar(Usuario u) throws PersistenciaException {
        String salt = ClsEncriptar.generarSalt();
        String saltRespuesta = ClsEncriptar.generarSalt();

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre().trim());
            ps.setString(2, u.getTelefono().trim());
            ps.setString(3, u.getDatoAdicional().trim());
            ps.setString(4, u.getCorreo().trim().toLowerCase());
            ps.setString(5, ClsEncriptar.hash(salt, u.getClave()));
            ps.setString(6, salt);
            ps.setString(7, u.getRol().name());
            ps.setBoolean(8, u.isActivo());
            ps.setString(9, u.getPreguntaSeguridad());
            ps.setString(10, ClsEncriptar.hashRespuesta(saltRespuesta, u.getRespuestaSeguridad()));
            ps.setString(11, saltRespuesta);
            ps.executeUpdate();

            // se pide el id que genero el AUTO_INCREMENT
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                llaves.next();
                u.setId(llaves.getInt(1));
            }
            return u.getId();
        } catch (SQLException e) {
            // si el correo ya existe la base lo rechaza por el UNIQUE
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un usuario con el correo " + u.getCorreo() + ".", e);
            }
            throw ErroresBD.traducir(e, "No se pudo registrar el usuario.");
        }
    }

    @Override
    // busca un usuario por id
    public Optional<Usuario> buscarPorId(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo consultar el usuario.");
        }
    }

    // busca un usuario por correo (lo usan el login y recuperar contrasena)
    public Optional<Usuario> buscarPorCorreo(String correo) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + " WHERE correo = ?")) {
            ps.setString(1, correo.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo consultar el usuario.");
        }
    }

    @Override
    public List<Usuario> listar() throws PersistenciaException {
        return buscar("");
    }

    // busca por nombre o correo para la pestana Usuarios
    public List<Usuario> buscar(String texto) throws PersistenciaException {
        List<Usuario> lista = new ArrayList<>();
        String sql = SQL_SELECT + " WHERE nombre LIKE ? OR correo LIKE ? ORDER BY nombre";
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
            throw ErroresBD.traducir(e, "No se pudo consultar los usuarios.");
        }
        return lista;
    }

    @Override
    // el administrador edita los datos, el rol y si esta activo
    public void actualizar(Usuario u) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, u.getNombre().trim());
            ps.setString(2, u.getTelefono().trim());
            ps.setString(3, u.getDatoAdicional().trim());
            ps.setString(4, u.getCorreo().trim().toLowerCase());
            ps.setString(5, u.getRol().name());
            ps.setBoolean(6, u.isActivo());
            ps.setInt(7, u.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El usuario ya no existe.");
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo actualizar el usuario.");
        }
    }

    @Override
    // elimina el usuario, si tiene pedidos la base no deja
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (ErroresBD.esRegistroEnUso(e)) {
                throw new PersistenciaException("No se puede eliminar el usuario porque tiene pedidos registrados.\n"
                        + "Puede desactivarlo en su lugar.", e);
            }
            throw ErroresBD.traducir(e, "No se pudo eliminar el usuario.");
        }
    }

    // activa o desactiva el usuario
    public void cambiarActivo(int id, boolean activo) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTIVO)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo cambiar el estado del usuario.");
        }
    }

    // pone una contrasena nueva con un salt nuevo
    public void cambiarClave(int id, String nuevaClave) throws PersistenciaException {
        String salt = ClsEncriptar.generarSalt();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CLAVE)) {
            ps.setString(1, ClsEncriptar.hash(salt, nuevaClave));
            ps.setString(2, salt);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo cambiar la contrasena.");
        }
    }

    // revisa en Java si el correo ya existe antes de guardar
    // idExcluir es para que al editar no se cuente a si mismo
    public boolean existeCorreo(String correo, int idExcluir) throws PersistenciaException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, correo.trim().toLowerCase());
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "No se pudo validar el correo.");
        }
    }

    // login: revisa correo y contrasena y guarda el intento en la bitacora
    // si algo esta mal lanza ValidacionException con el mensaje
    public Usuario validarAcceso(String correo, String clave)
            throws PersistenciaException, ValidacionException {

        Optional<Usuario> encontrado = buscarPorCorreo(correo);

        // si no existe o la contrasena no coincide se guarda como fallido
        if (encontrado.isEmpty()
                || !ClsEncriptar.verificar(clave, encontrado.get().getSalt(), encontrado.get().getClave())) {
            bitacora.registrar(correo.trim().toLowerCase(), false);
            throw new ValidacionException("clave", "Correo o contrasena incorrectos.");
        }

        Usuario u = encontrado.get();
        // un usuario desactivado no puede entrar
        if (!u.isActivo()) {
            bitacora.registrar(u.getCorreo(), false);
            throw new ValidacionException("correo", "El usuario esta desactivado. Contacte al administrador.");
        }

        // todo bien: se guarda como exitoso
        bitacora.registrar(u.getCorreo(), true);
        return u;
    }

    // pasa una fila del ResultSet a un objeto Usuario
    private Usuario leer(ResultSet rs) throws SQLException {
        Usuario u = new Usuario(
                rs.getString("nombre"),
                rs.getString("telefono"),
                rs.getString("dato_adicional"),
                rs.getString("correo"));
        u.setId(rs.getInt("id"));
        u.setClave(rs.getString("clave"));
        u.setSalt(rs.getString("salt"));
        u.setRol(Rol.valueOf(rs.getString("rol")));
        u.setActivo(rs.getBoolean("activo"));
        u.setPreguntaSeguridad(rs.getString("pregunta_seguridad"));
        u.setRespuestaSeguridad(rs.getString("respuesta_seguridad"));
        u.setRespuestaSalt(rs.getString("respuesta_salt"));
        return u;
    }
}
