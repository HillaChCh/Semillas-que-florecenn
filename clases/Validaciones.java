package semillasflorecen.clases;

import java.math.BigDecimal;
import semillasflorecen.excepciones.ValidacionException;
import semillasflorecen.modelo.Categoria;
import semillasflorecen.modelo.Urna;
import semillasflorecen.modelo.Usuario;

// aqui estan las validaciones de los formularios antes de guardar
public class Validaciones {

    // revisa que el campo no venga vacio
    public static void obligatorio(String campo, String valor, String nombreCampo) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException(campo, "El campo " + nombreCampo + " es obligatorio.");
        }
    }

    // revisa que el correo tenga algo antes del @, un punto despues y que no tenga espacios
    public static void correo(String campo, String valor) throws ValidacionException {
        obligatorio(campo, valor, "correo");
        String c = valor.trim();
        int arroba = c.indexOf("@");
        if (arroba <= 0 || c.contains(" ") || c.indexOf(".", arroba) == -1 || c.endsWith(".")) {
            throw new ValidacionException(campo, "El correo no tiene un formato valido.");
        }
    }

    // el telefono tiene que tener 8 numeros, con o sin guion
    public static void telefono(String campo, String valor) throws ValidacionException {
        obligatorio(campo, valor, "telefono");
        String numero = valor.trim().replace("-", "");
        if (numero.length() != 8 || !esNumero(numero)) {
            throw new ValidacionException(campo, "El telefono debe tener 8 digitos (ejemplo: 8888-8888).");
        }
    }

    // la contrasena tiene que tener minimo 6 caracteres
    public static void clave(String campo, String valor) throws ValidacionException {
        if (valor == null || valor.length() < 6) {
            throw new ValidacionException(campo, "La contrasena debe tener al menos 6 caracteres.");
        }
    }

    // valida todos los datos de un usuario
    public static void validarUsuario(Usuario u) throws ValidacionException {
        obligatorio("nombre", u.getNombre(), "nombre");
        telefono("telefono", u.getTelefono());
        obligatorio("dato", u.getDatoAdicional(), "empresa o puesto");
        correo("correo", u.getCorreo());
    }

    // la categoria necesita nombre y maximo 60 caracteres
    public static void validarCategoria(Categoria c) throws ValidacionException {
        obligatorio("nombre", c.getNombre(), "nombre");
        if (c.getNombre().trim().length() > 60) {
            throw new ValidacionException("nombre", "El nombre no puede tener mas de 60 caracteres.");
        }
    }

    // valida todos los campos de la urna
    public static void validarUrna(Urna u) throws ValidacionException {
        obligatorio("codigo", u.getCodigo(), "codigo");
        String codigo = u.getCodigo().trim().toUpperCase();
        // el codigo tiene que ser URN- y 3 numeros, por ejemplo URN-001
        if (codigo.length() != 7 || !codigo.startsWith("URN-") || !esNumero(codigo.substring(4))) {
            throw new ValidacionException("codigo", "El codigo debe tener el formato URN-000.");
        }
        obligatorio("nombre", u.getNombre(), "nombre");
        obligatorio("especie", u.getEspecieArbol(), "especie de arbol");
        if (u.getIdCategoria() <= 0) {
            throw new ValidacionException("categoria", "Debe seleccionar una categoria.");
        }
        // el precio tiene que ser mayor que 0
        if (u.getPrecio() == null || u.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacionException("precio", "El precio debe ser mayor que 0.");
        }
        // las existencias no pueden ser negativas
        if (u.getExistencias() < 0) {
            throw new ValidacionException("existencias", "Las existencias no pueden ser negativas.");
        }
    }

    // revisa que el texto sean solo numeros, si no se puede convertir no es numero
    private static boolean esNumero(String texto) {
        try {
            Long.parseLong(texto);
            return !texto.startsWith("-") && !texto.startsWith("+");
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
