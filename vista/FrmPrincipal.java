package semillasflorecen.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import semillasflorecen.clases.Sesion;
import semillasflorecen.modelo.Usuario;

// ventana principal despues del login
public class FrmPrincipal extends JFrame {

    private final JTabbedPane pestannas = new JTabbedPane();
    private final PnlUrnas pnlUrnas = new PnlUrnas();
    private final PnlCategorias pnlCategorias = new PnlCategorias();
    // estos dos solo se crean si es administrador
    private PnlUsuarios pnlUsuarios;
    private PnlBitacora pnlBitacora;

    public FrmPrincipal() {
        super("Semillas que Florecen - Sistema de gestion");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1050, 620);
        setLocationRelativeTo(null);

        Usuario u = Sesion.getUsuario();

        // arriba se muestra el nombre y el rol del usuario conectado
        JLabel lblUsuario = new JLabel("Usuario: " + u.getNombre() + "   |   Rol: " + u.getRol());
        lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 13));
        JPanel pnlEncabezado = new JPanel(new BorderLayout());
        pnlEncabezado.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        pnlEncabezado.setBackground(new Color(232, 245, 233));
        JLabel lblEmpresa = new JLabel("Semillas que Florecen");
        lblEmpresa.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblEmpresa.setForeground(new Color(46, 125, 50));
        pnlEncabezado.add(lblEmpresa, BorderLayout.WEST);
        pnlEncabezado.add(lblUsuario, BorderLayout.EAST);

        pestannas.addTab("Urnas", pnlUrnas);
        pestannas.addTab("Categorias", pnlCategorias);

        // las pestanas de administracion solo se agregan para el administrador
        if (Sesion.esAdministrador()) {
            pnlUsuarios = new PnlUsuarios();
            pnlBitacora = new PnlBitacora();
            pestannas.addTab("Usuarios", pnlUsuarios);
            pestannas.addTab("Bitacora de accesos", pnlBitacora);
        }

        add(pnlEncabezado, BorderLayout.NORTH);
        add(pestannas, BorderLayout.CENTER);
        setJMenuBar(crearMenu());

        // al cerrar con la X pregunta si quiere salir
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        // cada panel carga sus datos en su propio hilo
        pnlUrnas.cargar();
        pnlCategorias.cargar();
        if (Sesion.esAdministrador()) {
            pnlUsuarios.cargar();
            pnlBitacora.cargar();
        }
    }

    // arma el menu de arriba
    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu mnuArchivo = new JMenu("Archivo");
        mnuArchivo.setMnemonic(KeyEvent.VK_A);
        JMenuItem itmCerrarSesion = new JMenuItem("Cerrar sesion");
        itmCerrarSesion.setAccelerator(KeyStroke.getKeyStroke("control L"));
        JMenuItem itmSalir = new JMenuItem("Salir");
        itmSalir.setAccelerator(KeyStroke.getKeyStroke("control Q"));
        itmCerrarSesion.addActionListener(e -> cerrarSesion());
        itmSalir.addActionListener(e -> salir());
        mnuArchivo.add(itmCerrarSesion);
        mnuArchivo.addSeparator();
        mnuArchivo.add(itmSalir);

        // menu Negocio: urnas, categorias y nuevo pedido
        JMenu mnuNegocio = new JMenu("Negocio");
        mnuNegocio.setMnemonic(KeyEvent.VK_N);
        mnuNegocio.add(itemPestanna("Urnas", pnlUrnas));
        mnuNegocio.add(itemPestanna("Categorias", pnlCategorias));
        mnuNegocio.addSeparator();
        JMenuItem itmPedido = new JMenuItem("Nuevo pedido");
        itmPedido.setAccelerator(KeyStroke.getKeyStroke("control P"));
        itmPedido.addActionListener(e -> nuevoPedido());
        mnuNegocio.add(itmPedido);

        barra.add(mnuArchivo);
        barra.add(mnuNegocio);

        if (Sesion.esAdministrador()) {
            // el menu Administracion solo existe si es administrador
            JMenu mnuAdmin = new JMenu("Administracion");
            mnuAdmin.setMnemonic(KeyEvent.VK_D);
            mnuAdmin.add(itemPestanna("Usuarios", pnlUsuarios));
            mnuAdmin.add(itemPestanna("Bitacora de accesos", pnlBitacora));
            barra.add(mnuAdmin);
        }

        return barra;
    }

    // opcion del menu que abre una pestana y recarga sus datos
    private JMenuItem itemPestanna(String texto, PnlBase panel) {
        JMenuItem item = new JMenuItem(texto);
        item.addActionListener(e -> {
            pestannas.setSelectedComponent(panel);
            panel.cargar();
        });
        return item;
    }

    // abre el pedido y si se guardo recarga las urnas porque cambiaron las existencias
    private void nuevoPedido() {
        DlgPedido dlg = new DlgPedido(this);
        dlg.setVisible(true);
        if (dlg.isGuardado()) {
            pnlUrnas.cargar();
        }
    }

    // cierra la sesion y vuelve al login
    private void cerrarSesion() {
        if (JOptionPane.showConfirmDialog(this, "Desea cerrar la sesion?", "Cerrar sesion",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            Sesion.cerrar();
            dispose();
            new FrmLogin().setVisible(true);
        }
    }

    // pregunta antes de cerrar el programa
    private void salir() {
        if (JOptionPane.showConfirmDialog(this, "Desea salir del sistema?", "Salir",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
