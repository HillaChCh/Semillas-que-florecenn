package semillasflorecen.vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import semillasflorecen.clases.Sesion;
import semillasflorecen.dao.ClienteDAO;
import semillasflorecen.dao.PedidoDAO;
import semillasflorecen.dao.UrnaDAO;
import semillasflorecen.modelo.Cliente;
import semillasflorecen.modelo.DetallePedido;
import semillasflorecen.modelo.Pedido;
import semillasflorecen.modelo.Urna;

// ventana para hacer un pedido
// al guardar se usa la transaccion de PedidoDAO
public class DlgPedido extends JDialog {

    private final JComboBox<Cliente> cboCliente = new JComboBox<>();
    private final JComboBox<Urna> cboUrna = new JComboBox<>();
    private final JLabel lblInfoUrna = new JLabel(" ");
    private final JTextField txtCantidad = new JTextField("1", 5);
    private final JTextField txtObservaciones = new JTextField(30);
    private final JLabel lblTotal = new JLabel("Total: CRC 0.00");
    private final JButton btnGuardar = new JButton("Guardar pedido");
    private final JButton btnCancelar = new JButton("Cancelar");

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final UrnaDAO urnaDAO = new UrnaDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final Pedido pedido = new Pedido();
    private boolean guardado = false;

    // columnas de la tabla de lineas del pedido
    private final ModeloTabla<DetallePedido> modelo = new ModeloTabla<>(new String[]{
        "Codigo", "Urna", "Cantidad", "Precio unitario", "Subtotal"}) {
        @Override
        protected Object valor(DetallePedido d, int columna) {
            switch (columna) {
                case 0: return d.getCodigoUrna();
                case 1: return d.getNombreUrna();
                case 2: return d.getCantidad();
                case 3: return PnlBase.colones(d.getPrecioUnitario());
                default: return PnlBase.colones(d.getSubtotal());
            }
        }
    };

    public DlgPedido(Window duenno) {
        super(duenno, "Nuevo pedido", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // arriba: cliente, observaciones y la urna que se va a agregar
        JPanel pnlCliente = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlCliente.add(new JLabel("Cliente:"));
        pnlCliente.add(cboCliente);

        JPanel pnlObservaciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlObservaciones.add(new JLabel("Observaciones:"));
        pnlObservaciones.add(txtObservaciones);

        JButton btnAgregar = new JButton("Agregar");
        JPanel pnlLinea = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLinea.add(new JLabel("Urna:"));
        pnlLinea.add(cboUrna);
        pnlLinea.add(new JLabel("Cantidad:"));
        pnlLinea.add(txtCantidad);
        pnlLinea.add(btnAgregar);
        pnlLinea.add(lblInfoUrna);

        JPanel norte = new JPanel(new GridLayout(3, 1));
        norte.add(pnlCliente);
        norte.add(pnlObservaciones);
        norte.add(pnlLinea);

        JTable tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(700, 200));

        // abajo: quitar linea, total y botones
        JButton btnQuitar = new JButton("Quitar linea");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        JPanel pnlSur = new JPanel(new BorderLayout());
        JPanel pnlIzq = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlIzq.add(btnQuitar);
        pnlIzq.add(lblTotal);
        JPanel pnlDer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlDer.add(btnGuardar);
        pnlDer.add(btnCancelar);
        pnlSur.add(pnlIzq, BorderLayout.WEST);
        pnlSur.add(pnlDer, BorderLayout.EAST);

        JPanel contenido = new JPanel(new BorderLayout(5, 5));
        contenido.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        contenido.add(norte, BorderLayout.NORTH);
        contenido.add(scroll, BorderLayout.CENTER);
        contenido.add(pnlSur, BorderLayout.SOUTH);
        setContentPane(contenido);

        // al cambiar de urna se muestra su precio y cuantas hay
        cboUrna.addActionListener(e -> mostrarInfoUrna());
        btnAgregar.addActionListener(e -> agregarLinea());
        txtCantidad.addActionListener(e -> agregarLinea());
        btnQuitar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila >= 0) {
                pedido.getDetalles().remove(fila);
                refrescarLineas();
            }
        });
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(duenno);
        // los combos se llenan en segundo plano
        cargarCombos();
    }

    // trae los clientes activos y las urnas disponibles
    private void cargarCombos() {
        btnGuardar.setEnabled(false);
        Tarea.ejecutar(this, () -> clienteDAO.listarActivos(), clientes -> {
            for (Cliente c : clientes) {
                cboCliente.addItem(c);
            }
        });
        Tarea.ejecutar(this, () -> urnaDAO.listarDisponibles(), urnas -> {
            for (Urna u : urnas) {
                cboUrna.addItem(u);
            }
            btnGuardar.setEnabled(true);
            pack();
        });
    }

    // muestra precio y existencias de la urna seleccionada
    private void mostrarInfoUrna() {
        Urna u = (Urna) cboUrna.getSelectedItem();
        lblInfoUrna.setText(u == null ? " "
                : "Precio: CRC " + PnlBase.colones(u.getPrecio()) + "  |  Disponibles: " + u.getExistencias());
    }

    // agrega la urna al pedido
    private void agregarLinea() {
        Urna u = (Urna) cboUrna.getSelectedItem();
        if (u == null) {
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            cantidad = 0;
        }
        // la cantidad tiene que ser mayor que 0
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un numero mayor que 0.",
                    "Dato invalido", JOptionPane.WARNING_MESSAGE);
            txtCantidad.requestFocusInWindow();
            return;
        }

        // si la urna ya estaba se suma la cantidad
        for (DetallePedido d : pedido.getDetalles()) {
            if (d.getIdUrna() == u.getId()) {
                d.setCantidad(d.getCantidad() + cantidad);
                refrescarLineas();
                return;
            }
        }
        // aqui no se revisan las existencias, eso lo controla la transaccion al guardar
        pedido.getDetalles().add(new DetallePedido(u, cantidad));
        refrescarLineas();
    }

    // actualiza la tabla y el total
    private void refrescarLineas() {
        modelo.setDatos(pedido.getDetalles());
        BigDecimal total = pedido.calcularTotal();
        lblTotal.setText("Total: CRC " + PnlBase.colones(total));
    }

    // revisa que haya cliente y lineas y guarda con la transaccion en segundo plano
    private void guardar() {
        Cliente c = (Cliente) cboCliente.getSelectedItem();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.", "Dato invalido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pedido.getDetalles().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue al menos una urna al pedido.",
                    "Dato invalido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        pedido.setIdCliente(c.getId());
        pedido.setIdUsuario(Sesion.getUsuario().getId());
        pedido.setObservaciones(txtObservaciones.getText().trim());

        btnGuardar.setEnabled(false);
        btnCancelar.setEnabled(false);
        Tarea.ejecutar(this, () -> pedidoDAO.registrar(pedido),
                id -> {
                    JOptionPane.showMessageDialog(this, "Pedido #" + id + " registrado.\nTotal: CRC "
                            + PnlBase.colones(pedido.calcularTotal()), "Pedido", JOptionPane.INFORMATION_MESSAGE);
                    // se guardo todo
                    guardado = true;
                    dispose();
                },
                error -> {
                    // hubo rollback, no se guardo nada, se puede corregir y volver a intentar
                    btnGuardar.setEnabled(true);
                    btnCancelar.setEnabled(true);
                    JOptionPane.showMessageDialog(this, error.getMessage(),
                            "No se pudo registrar el pedido", JOptionPane.ERROR_MESSAGE);
                });
    }

    public boolean isGuardado() {
        return guardado;
    }
}
