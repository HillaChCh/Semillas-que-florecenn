package semillasflorecen.vista;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import semillasflorecen.clases.Sesion;
import semillasflorecen.dao.UsuarioDAO;
import semillasflorecen.modelo.Usuario;

// pestana de usuarios, solo para el administrador
public class PnlUsuarios extends PnlBase {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final JTextField txtBuscar = new JTextField(20);
    private final JButton btnEstado = new JButton("Desactivar");

    // no se muestran la contrasena, el hash ni el salt
    private final ModeloTabla<Usuario> modelo = new ModeloTabla<>(new String[]{
        "Nombre", "Correo", "Telefono", "Empresa o puesto", "Rol", "Estado"}) {
        @Override
        protected Object valor(Usuario u, int columna) {
            switch (columna) {
                case 0: return u.getNombre();
                case 1: return u.getCorreo();
                case 2: return u.getTelefono();
                case 3: return u.getDatoAdicional();
                case 4: return u.getRol();
                default: return u.isActivo() ? "Activo" : "Inactivo";
            }
        }
    };

    public PnlUsuarios() {
        // si alguien que no es admin intenta abrirla no lo deja
        if (!Sesion.esAdministrador()) {
            throw new IllegalStateException("Solo el administrador puede administrar usuarios.");
        }
        tabla.setModel(modelo);

        pnlFiltros.add(new JLabel("Nombre o correo:"));
        pnlFiltros.add(txtBuscar);
        JButton btnBuscar = boton("Buscar", pnlFiltros);

        JButton btnEditar = boton("Editar", pnlAcciones);
        pnlAcciones.add(btnEstado);
        JButton btnExportar = boton("Exportar CSV", pnlAcciones);

        btnBuscar.addActionListener(e -> cargar());
        txtBuscar.addActionListener(e -> cargar());
        btnEditar.addActionListener(e -> editar());
        btnEstado.addActionListener(e -> cambiarEstado());
        btnExportar.addActionListener(e -> exportarCsv("usuarios"));

        // el boton cambia a Activar si el usuario esta inactivo
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                btnEstado.setText(modelo.getFila(fila).isActivo() ? "Desactivar" : "Activar");
            }
        });
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editar();
                }
            }
        });
    }

    @Override
    // busca por nombre o correo en segundo plano
    public void cargar() {
        String texto = txtBuscar.getText();
        cargarEnFondo(() -> usuarioDAO.buscar(texto), modelo);
    }

    // abre el formulario para editar datos y rol
    private void editar() {
        int fila = filaSeleccionada();
        if (fila < 0) {
            return;
        }
        DlgUsuario dlg = new DlgUsuario(SwingUtilities.getWindowAncestor(this), modelo.getFila(fila));
        dlg.setVisible(true);
        if (dlg.isGuardado()) {
            cargar();
        }
    }

    // activa o desactiva, el admin no se puede desactivar a si mismo
    private void cambiarEstado() {
        int fila = filaSeleccionada();
        if (fila < 0) {
            return;
        }
        Usuario u = modelo.getFila(fila);
        if (u.getId() == Sesion.getUsuario().getId()) {
            JOptionPane.showMessageDialog(this, "No puede desactivar su propio usuario.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean activar = !u.isActivo();
        if (confirmar("Desea " + (activar ? "activar" : "desactivar") + " al usuario " + u.getCorreo() + "?")) {
            ejecutarEnFondo("Guardando...", () -> {
                usuarioDAO.cambiarActivo(u.getId(), activar);
                return null;
            }, r -> cargar());
        }
    }
}
