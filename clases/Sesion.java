package semillasflorecen.clases;

import semillasflorecen.modelo.Rol;
import semillasflorecen.modelo.Usuario;

// guarda el usuario que inicio sesion para usarlo en todo el programa
public class Sesion {

    private static Usuario usuarioActual;

    // se llama cuando el login sale bien
    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    // se llama al cerrar sesion
    public static void cerrar() {
        usuarioActual = null;
    }

    public static Usuario getUsuario() {
        return usuarioActual;
    }

    // sirve para saber si se muestran las opciones de administrador
    public static boolean esAdministrador() {
        return usuarioActual != null && usuarioActual.getRol() == Rol.ADMINISTRADOR;
    }
}
