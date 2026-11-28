package semillasflorecen.vista;

import java.awt.Window;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import semillasflorecen.clases.Sesion;
import semillasflorecen.clases.Validaciones;
import semillasflorecen.dao.UsuarioDAO;
import semillasflorecen.excepciones.ValidacionException;
import semillasflorecen.modelo.Rol;
import semillasflorecen.modelo.Usuario;

// formulario para que el administrador edite un usuario y su rol
public class DlgUsuario extends DlgBase {

    private final JTextField txtNombre = new JTextField(25);
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtDato = new JTextField();
    private final JTextField txtCorreo = new JTextField();
    private final JComboBox<Rol> cboRol = new JComboBox<>(Rol.values());
    private final JCheckBox chkActivo = new JCheckBox("Activo");
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final Usuario usuario;

    public DlgUsuario(Window duenno, Usuario usuario) {
        super(duenno, "Editar usuario");
        this.usuario = usuario;

        agregarFila("nombre", "Nombre:", txtNombre);
        agregarFila("telefono", "Telefono:", txtTelefono);
        agregarFila("dato", "Empresa o puesto:", txtDato);
        agregarFila("correo", "Correo:", txtCorreo);
        agregarFila(null, "Rol:", cboRol);
        agregarFila(null, "Estado:", chkActivo);

        txtNombre.setText(usuario.getNombre());
        txtTelefono.setText(usuario.getTelefono());
        txtDato.setText(usuario.getDatoAdicional());
        txtCorreo.setText(usuario.getCorreo());
        cboRol.setSelectedItem(usuario.getRol());
        chkActivo.setSelected(usuario.isActivo());

        // el administrador no puede quitarse su propio rol ni desactivarse
        if (usuario.getId() == Sesion.getUsuario().getId()) {
            cboRol.setEnabled(false);
            chkActivo.setEnabled(false);
        }
        terminar(450);
    }

    @Override
    // valida y guarda en segundo plano
    protected void guardar() {
        Usuario u = new Usuario(txtNombre.getText().trim(), txtTelefono.getText().trim(),
                txtDato.getText().trim(), txtCorreo.getText().trim());
        u.setId(usuario.getId());
        u.setRol((Rol) cboRol.getSelectedItem());
        u.setActivo(chkActivo.isSelected());

        try {
            Validaciones.validarUsuario(u);
        } catch (ValidacionException ex) {
            mostrarValidacion(ex);
            return;
        }

        ocupado(true);
        Tarea.ejecutar(this, () -> {
            // antes de guardar se revisa que el correo no lo tenga otro usuario
            if (usuarioDAO.existeCorreo(u.getCorreo(), u.getId())) {
                throw new ValidacionException("correo", "Ya existe un usuario con el correo " + u.getCorreo() + ".");
            }
            usuarioDAO.actualizar(u);
            return null;
        }, r -> marcarGuardado(), error -> {
            ocupado(false);
            Tarea.mostrarError(this, error);
        });
    }
}
