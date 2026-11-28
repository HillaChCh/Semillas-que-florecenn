package semillasflorecen.clases;

import java.sql.SQLException;
import semillasflorecen.excepciones.PersistenciaException;

// convierte los errores de MySQL en mensajes que el usuario entienda
public class ErroresBD {

    // error 1451: se quiere borrar algo que otra tabla esta usando (por la llave foranea)
    public static boolean esRegistroEnUso(SQLException e) {
        return e.getErrorCode() == 1451;
    }

    // revisa el codigo del error y devuelve un mensaje claro en vez del error tecnico
    public static PersistenciaException traducir(SQLException e, String mensajeGeneral) {
        switch (e.getErrorCode()) {
            // 1062: dato repetido (choca con un UNIQUE)
            case 1062:
                return new PersistenciaException("Ya existe un registro con ese dato.", e);
            // 1451: el registro tiene otros registros que dependen de el
            case 1451:
                return new PersistenciaException("No se puede eliminar porque tiene registros relacionados.\n"
                        + "Puede desactivarlo en lugar de eliminarlo.", e);
            // 1452: la llave foranea apunta a algo que no existe
            case 1452:
                return new PersistenciaException("El dato relacionado que selecciono no existe.", e);
            // cualquier otro error se muestra con el mensaje general
            default:
                return new PersistenciaException(mensajeGeneral + "\n" + e.getMessage(), e);
        }
    }
}
