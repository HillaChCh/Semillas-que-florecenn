package semillasflorecen.vista;

import java.awt.Window;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import semillasflorecen.clases.Validaciones;
import semillasflorecen.dao.UsuarioDAO;
import semillasflorecen.excepciones.ValidacionException;
import semillasflorecen.modelo.Rol;
import semillasflorecen.modelo.Usuario;

// formulario para registrarse, el usuario nuevo siempre queda con rol USUARIO
public class DlgRegistro extends DlgBase {

    // las preguntas de seguridad que se pueden escoger
    public static final String[] PREGUNTAS = {
        "Como se llama tu primera mascota?",
        "En que ciudad naciste?",
        "Cual es tu comida favorita?"
    };

    private final JTextField txtNombre = new JTextField(25);
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtDato = new JTextField();
    private final JTextField txtCorreo = new JTextField();
    private final JPasswordField txtClave = new JPasswordField();
    private final JPasswordField txtConfirmar = new JPasswordField();
    private final JComboBox<String> cboPregunta = new JComboBox<>(PREGUNTAS);
    private final JTextField txtRespuesta = new JTextField();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public DlgRegistro(Window duenno) {
        super(duenno, "Registro de usuario");
        btnGuardar.setText("Registrarse");

        agregarFila("nombre", "Nombre completo:", txtNombre);
        agregarFila("telefono", "Telefono:", txtTelefono);
        agregarFila("dato", "Empresa o puesto:", txtDato);
        agregarFila("correo", "Correo:", txtCorreo);
        agregarFila("clave", "Contrasena:", txtClave);
        agregarFila("confirmar", "Confirmar contrasena:", txtConfirmar);
        agregarFila(null, "Pregunta de seguridad:", cboPregunta);
        agregarFila("respuesta", "Respuesta:", txtRespuesta);

        terminar(450);
    }

    @Override
    // valida los datos y registra el usuario
    protected void guardar() {
        Usuario u = new Usuario(txtNombre.getText(), txtTelefono.getText(), txtDato.getText(), txtCorreo.getText());
        String clave = new String(txtClave.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());

        try {
            // validaciones de formato y campos obligatorios
            Validaciones.validarUsuario(u);
            Validaciones.clave("clave", clave);
            // las dos contrasenas tienen que ser iguales
            if (!clave.equals(confirmar)) {
                throw new ValidacionException("confirmar", "Las contrasenas no coinciden.");
            }
            Validaciones.obligatorio("respuesta", txtRespuesta.getText(), "respuesta de seguridad");
        } catch (ValidacionException ex) {
            mostrarValidacion(ex);
            return;
        }

        u.setClave(clave);
        u.setRol(Rol.USUARIO);
        u.setActivo(true);
        u.setPreguntaSeguridad((String) cboPregunta.getSelectedItem());
        u.setRespuestaSeguridad(txtRespuesta.getText());

        ocupado(true);
        Tarea.ejecutar(this, () -> {
            // antes de guardar se revisa que el correo no exista
            if (usuarioDAO.existeCorreo(u.getCorreo(), 0)) {
                throw new ValidacionException("correo", "Ya existe un usuario con el correo " + u.getCorreo() + ".");
            }
            return usuarioDAO.insertar(u);
        },
                id -> {
                    JOptionPane.showMessageDialog(this, "Usuario registrado correctamente.\nYa puede iniciar sesion.",
                            "Registro", JOptionPane.INFORMATION_MESSAGE);
                    marcarGuardado();
                },
                error -> {
                    ocupado(false);
                    Tarea.mostrarError(this, error);
                });
    }
}
