package semillasflorecen.excepciones;

// excepcion para los errores de la base de datos (guardar, consultar, eliminar)
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
