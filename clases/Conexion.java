package semillasflorecen.clases;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// clase que se encarga de abrir la conexion con MySQL
public class Conexion {

    // aqui se guardan los datos de db.properties (url, usuario y clave)
    private static Properties config;

    // lee el archivo db.properties una sola vez y lo deja guardado
    private static Properties getConfig() throws SQLException {
        if (config == null) {
            Properties p = new Properties();
            try (InputStream in = Conexion.class.getResourceAsStream("/db.properties")) {
                // si no encuentra el archivo avisa con un error
                if (in == null) {
                    throw new SQLException("No se encontro el archivo db.properties");
                }
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("No se pudo leer db.properties", e);
            }
            config = p;
        }
        return config;
    }

    // cada vez que se llama abre una conexion nueva
    // no hay una conexion global, cada metodo la cierra con try-with-resources
    public static Connection getConnection() throws SQLException {
        Properties p = getConfig();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.usuario"),
                p.getProperty("db.clave"));
    }
}
