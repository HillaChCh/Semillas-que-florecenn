package semillasflorecen.vista;

import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import semillasflorecen.clases.ClsEncriptar;
import semillasflorecen.clases.Validaciones;
import semillasflorecen.dao.UsuarioDAO;
import semillasflorecen.excepciones.ValidacionException;
import semillasflorecen.modelo.Usuario;

// recuperar contrasena: se responde la pregunta de seguridad y se pone una nueva
// la contrasena vieja no se puede mostrar porque esta guardada con hash
public class DlgRecuperar extends DlgBase {

    private final JTextField txtCorreo = new JTextField(25);
    private final JButton btnBuscar = new JButton("Buscar");
    private final JLabel lblPregunta = new JLabel("(primero busque su correo)");
    private final JTextField txtRespuesta = new JTextField();
    private final JPasswordField txtNueva = new JPasswordField();
    private final JPasswordField txtConfirmar = new JPasswordField();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Usuario usuario;

    public DlgRecuperar(Window duenno) {
        super(duenno, "Recuperar contrasena");
        btnGuardar.setText("Cambiar contrasena");

        agregarFila("correo", "Correo:", txtCorreo);
        agregarFila(null, "", btnBuscar);
        agregarFila(null, "Pregunta:", lblPregunta);
        agregarFila("respuesta", "Respuesta:", txtRespuesta);
        agregarFila("clave", "Contrasena nueva:", txtNueva);
        agregarFila("confirmar", "Confirmar contrasena:", txtConfirmar);

        // hasta que no se busque el correo no se puede responder
        habilitarPaso2(false);
        btnBuscar.addActionListener(e -> buscar());
        getRootPane().setDefaultButton(btnBuscar);

        terminar(450);
    }

    private void habilitarPaso2(boolean habilitar) {
        txtRespuesta.setEnabled(habilitar);
        txtNueva.setEnabled(habilitar);
        txtConfirmar.setEnabled(habilitar);
        btnGuardar.setEnabled(habilitar);
    }

    // paso 1: busca el correo y muestra su pregunta
    private void buscar() {
        String correo = txtCorreo.getText().trim();
        if (correo.isBlank()) {
            mostrarValidacion(new ValidacionException("correo", "Ingrese su correo."));
            return;
        }
        Tarea.ejecutar(this, () -> usuarioDAO.buscarPorCorreo(correo),
                encontrado -> {
                    if (encontrado.isEmpty()) {
                        usuario = null;
                        habilitarPaso2(false);
                        lblPregunta.setText("(primero busque su correo)");
                        JOptionPane.showMessageDialog(this, "No existe un usuario con ese correo.",
                                "Aviso", JOptionPane.WARNING_MESSAGE);
                    } else {
                        usuario = encontrado.get();
                        lblPregunta.setText(usuario.getPreguntaSeguridad());
                        habilitarPaso2(true);
                        getRootPane().setDefaultButton(btnGuardar);
                        txtRespuesta.requestFocusInWindow();
                        pack();
                    }
                });
    }

    @Override
    // paso 2: revisa la respuesta y cambia la contrasena
    protected void guardar() {
        if (usuario == null) {
            return;
        }
        String nueva = new String(txtNueva.getPassword());
        try {
            Validaciones.obligatorio("respuesta", txtRespuesta.getText(), "respuesta");
            // se compara el hash de la respuesta escrita con el guardado
            String hash = ClsEncriptar.hashRespuesta(usuario.getRespuestaSalt(), txtRespuesta.getText());
            if (!hash.equals(usuario.getRespuestaSeguridad())) {
                throw new ValidacionException("respuesta", "La respuesta de seguridad no es correcta.");
            }
            Validaciones.clave("clave", nueva);
            if (!nueva.equals(new String(txtConfirmar.getPassword()))) {
                throw new ValidacionException("confirmar", "Las contrasenas no coinciden.");
            }
        } catch (ValidacionException ex) {
            mostrarValidacion(ex);
            return;
        }

        ocupado(true);
        int id = usuario.getId();
        Tarea.ejecutar(this, () -> {
            usuarioDAO.cambiarClave(id, nueva);
            return null;
        }, r -> {
            JOptionPane.showMessageDialog(this, "La contrasena se cambio correctamente.",
                    "Recuperar contrasena", JOptionPane.INFORMATION_MESSAGE);
            marcarGuardado();
        }, error -> {
            ocupado(false);
            Tarea.mostrarError(this, error);
        });
    }
}
