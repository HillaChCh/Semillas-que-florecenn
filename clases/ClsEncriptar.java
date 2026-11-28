package semillasflorecen.clases;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

// clase para encriptar las contrasenas con SHA-256 y salt
public class ClsEncriptar {

    // genera un salt al azar de 16 bytes
    // cada usuario tiene su propio salt, asi dos claves iguales no quedan con el mismo hash
    public static String generarSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return aHex(bytes);
    }

    // saca el hash SHA-256 de salt + texto
    public static String hash(String salt, String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] resultado = md.digest((salt + texto).getBytes(StandardCharsets.UTF_8));
            return aHex(resultado);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    // para el login: vuelve a sacar el hash de lo que escribio el usuario y lo compara con el guardado
    public static boolean verificar(String texto, String salt, String hashGuardado) {
        return hash(salt, texto).equals(hashGuardado);
    }

    // la respuesta de seguridad se guarda sin espacios y en minuscula para que no importe como la escriban
    public static String hashRespuesta(String salt, String respuesta) {
        return hash(salt, respuesta.trim().toLowerCase());
    }

    // pasa los bytes del hash a texto en hexadecimal para guardarlo en la base
    private static String aHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
