package semillasflorecen.excepciones;

// excepcion para cuando el usuario escribe un dato mal en un formulario
public class ValidacionException extends Exception {

    // guarda cual campo fallo para poner el cursor ahi
    private final String campo;

    public ValidacionException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
