package semillasflorecen.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import semillasflorecen.clases.Sesion;
import semillasflorecen.dao.UsuarioDAO;
import semillasflorecen.excepciones.ValidacionException;

// ventana de inicio de sesion
public class FrmLogin extends JFrame {

    private final JTextField txtCorreo = new JTextField(22);
    private final JPasswordField txtClave = new JPasswordField(22);
    private final JButton btnIngresar = new JButton("Iniciar sesion");
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public FrmLogin() {
        super("Semillas que Florecen - Inicio de sesion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // titulo y subtitulo de arriba
        JLabel lblTitulo = new JLabel("Semillas que Florecen", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(46, 125, 50));
        JLabel lblSub = new JLabel("Urnas biodegradables con semillas de arbol", SwingConstants.CENTER);

        JPanel pnlTitulo = new JPanel(new BorderLayout());
        pnlTitulo.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        pnlTitulo.add(lblTitulo, BorderLayout.NORTH);
        pnlTitulo.add(lblSub, BorderLayout.SOUTH);

        // campos de correo y contrasena
        JPanel pnlCampos = new JPanel(new GridBagLayout());
        pnlCampos.setBorder(BorderFactory.createEmptyBorder(10, 20, 5, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        pnlCampos.add(new JLabel("Correo:"), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        pnlCampos.add(txtCorreo, c);

        c.gridx = 0;
        c.gridy = 1;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        pnlCampos.add(new JLabel("Contrasena:"), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        pnlCampos.add(txtClave, c);

        // botones de abajo
        JButton btnRegistro = new JButton("Registrarse");
        JButton btnRecuperar = new JButton("Olvide mi contrasena");

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBotones.setBorder(BorderFactory.createEmptyBorder(0, 10, 15, 10));
        pnlBotones.add(btnIngresar);
        pnlBotones.add(btnRegistro);
        pnlBotones.add(btnRecuperar);

        add(pnlTitulo, BorderLayout.NORTH);
        add(pnlCampos, BorderLayout.CENTER);
        add(pnlBotones, BorderLayout.SOUTH);

        // con Enter se inicia sesion
        getRootPane().setDefaultButton(btnIngresar);
        btnIngresar.addActionListener(e -> iniciarSesion());
        // abren las ventanas de registro y de recuperar contrasena
        btnRegistro.addActionListener(e -> new DlgRegistro(this).setVisible(true));
        btnRecuperar.addActionListener(e -> new DlgRecuperar(this).setVisible(true));

        pack();
        setLocationRelativeTo(null);
    }

    // valida el login en segundo plano
    private void iniciarSesion() {
        String correo = txtCorreo.getText().trim();
        String clave = new String(txtClave.getPassword());

        // primero revisa que no vengan vacios
        if (correo.isBlank() || clave.isEmpty()) {
            Tarea.mostrarError(this, new ValidacionException("correo", "Ingrese el correo y la contrasena."));
            return;
        }

        // se desactiva el boton mientras revisa
        btnIngresar.setEnabled(false);
        Tarea.ejecutar(this, () -> usuarioDAO.validarAcceso(correo, clave),
                usuario -> {
                    // login correcto: se guarda la sesion, se abre la ventana principal y se cierra el login
                    Sesion.iniciar(usuario);
                    new FrmPrincipal().setVisible(true);
                    dispose();
                },
                error -> {
                    // login incorrecto: se limpia la contrasena y se muestra el error
                    btnIngresar.setEnabled(true);
                    txtClave.setText("");
                    txtClave.requestFocusInWindow();
                    Tarea.mostrarError(this, error);
                });
    }
}
