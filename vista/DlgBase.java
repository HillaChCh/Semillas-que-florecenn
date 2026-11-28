package semillasflorecen.vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import semillasflorecen.excepciones.ValidacionException;

// clase padre de los formularios
// arma las filas con GridBagLayout y trae los botones Guardar y Cancelar
public abstract class DlgBase extends JDialog {

    private final JPanel pnlCampos = new JPanel(new GridBagLayout());
    private final GridBagConstraints c = new GridBagConstraints();
    // se guardan los campos por nombre para poner el cursor en el que tenga el error
    private final Map<String, JComponent> campos = new HashMap<>();
    private int fila = 0;
    // queda en true si se guardo, asi el panel sabe si tiene que recargar
    private boolean guardado = false;

    protected final JButton btnGuardar = new JButton("Guardar");
    protected final JButton btnCancelar = new JButton("Cancelar");

    public DlgBase(Window duenno, String titulo) {
        // modal: mientras este abierto no se puede usar la ventana de atras
        super(duenno, titulo, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        c.insets = new Insets(4, 4, 4, 4);
        pnlCampos.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBotones.add(btnGuardar);
        pnlBotones.add(btnCancelar);

        add(pnlCampos, BorderLayout.CENTER);
        add(pnlBotones, BorderLayout.SOUTH);

        // con Enter se guarda
        getRootPane().setDefaultButton(btnGuardar);
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
    }

    // agrega una fila: la etiqueta a la izquierda y el campo a la derecha
    protected void agregarFila(String campo, String texto, JComponent componente) {
        c.gridy = fila++;

        c.gridx = 0;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.WEST;
        pnlCampos.add(new JLabel(texto), c);

        c.gridx = 1;
        // el campo se estira a lo ancho
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        pnlCampos.add(componente, c);

        if (campo != null) {
            campos.put(campo, componente);
        }
    }

    // ajusta el tamano y centra el formulario
    protected void terminar(int ancho) {
        pack();
        setSize(new Dimension(Math.max(ancho, getWidth()), getHeight()));
        setLocationRelativeTo(getOwner());
    }

    // cada formulario dice como se guarda
    protected abstract void guardar();

    // muestra el error y pone el cursor en el campo que esta mal
    protected void mostrarValidacion(ValidacionException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Dato invalido", JOptionPane.WARNING_MESSAGE);
        JComponent componente = campos.get(ex.getCampo());
        if (componente != null) {
            componente.requestFocusInWindow();
        }
    }

    // desactiva los botones mientras se guarda para que no le den dos veces
    protected void ocupado(boolean ocupado) {
        btnGuardar.setEnabled(!ocupado);
        btnCancelar.setEnabled(!ocupado);
    }

    // se guardo bien: se marca y se cierra
    protected void marcarGuardado() {
        guardado = true;
        dispose();
    }

    public boolean isGuardado() {
        return guardado;
    }
}
