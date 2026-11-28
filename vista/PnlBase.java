package semillasflorecen.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import semillasflorecen.clases.ExportadorCsv;

// clase padre de los paneles con tabla (urnas, categorias, usuarios, bitacora)
// tiene lo que se repite: cargar en segundo plano, exportar a CSV, confirmar, etc
public abstract class PnlBase extends JPanel {

    protected final JLabel lblEstado = new JLabel(" ");
    // fila de arriba: busqueda
    protected final JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
    // segunda fila: botones
    protected final JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
    protected final JTable tabla = new JTable();

    public PnlBase() {
        super(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // solo se puede seleccionar una fila a la vez
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);
        tabla.getTableHeader().setReorderingAllowed(false);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(pnlFiltros, BorderLayout.NORTH);
        norte.add(pnlAcciones, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(lblEstado, BorderLayout.SOUTH);
    }

    // cada panel dice como carga sus datos
    public abstract void cargar();

    // carga la lista en segundo plano y la pone en la tabla
    protected <T> void cargarEnFondo(Callable<List<T>> consulta, ModeloTabla<T> modelo) {
        lblEstado.setText("Cargando...");
        Tarea.ejecutar(this, consulta,
                lista -> {
                    modelo.setDatos(lista);
                    lblEstado.setText(lista.size() + " registro(s)");
                },
                error -> {
                    lblEstado.setText("No se pudo cargar la informacion");
                    Tarea.mostrarError(this, error);
                });
    }

    // para guardar o eliminar en segundo plano, si falla muestra el error y recarga
    protected <T> void ejecutarEnFondo(String mensaje, Callable<T> trabajo, Consumer<T> alTerminar) {
        lblEstado.setText(mensaje);
        Tarea.ejecutar(this, trabajo,
                resultado -> {
                    lblEstado.setText(" ");
                    alTerminar.accept(resultado);
                },
                error -> {
                    lblEstado.setText(" ");
                    Tarea.mostrarError(this, error);
                    cargar();
                });
    }

    // devuelve la fila seleccionada, si no hay ninguna avisa y devuelve -1
    protected int filaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de la tabla.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
        }
        return fila;
    }

    // pregunta Si o No antes de hacer algo
    protected boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // crea un boton y lo agrega al panel
    protected JButton boton(String texto, JPanel destino) {
        JButton b = new JButton(texto);
        destino.add(b);
        return b;
    }

    // exporta la tabla a CSV, el usuario escoge donde guardarlo con JFileChooser
    protected void exportarCsv(String nombreSugerido) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        fc.setSelectedFile(new File(nombreSugerido + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File elegido = fc.getSelectedFile();
        // si el usuario no puso .csv se le agrega
        if (!elegido.getName().toLowerCase().endsWith(".csv")) {
            elegido = new File(elegido.getParentFile(), elegido.getName() + ".csv");
        }
        File archivo = elegido;
        lblEstado.setText("Exportando...");
        // la escritura del archivo tambien va en segundo plano
        Tarea.ejecutar(this, () -> ExportadorCsv.exportar(tabla.getModel(), archivo),
                filas -> {
                    lblEstado.setText(" ");
                    JOptionPane.showMessageDialog(this, "Se exportaron " + filas + " registro(s) a:\n"
                            + archivo.getAbsolutePath(), "Exportar CSV", JOptionPane.INFORMATION_MESSAGE);
                },
                error -> {
                    lblEstado.setText(" ");
                    String msg = (error instanceof IOException) ? "No se pudo escribir el archivo:\n" + error.getMessage()
                            : error.getMessage();
                    JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
                });
    }

    // formato para mostrar montos
    public static String colones(BigDecimal monto) {
        return monto == null ? "" : String.format("%,.2f", monto);
    }
}
