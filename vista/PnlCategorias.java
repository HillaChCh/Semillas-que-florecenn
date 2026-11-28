package semillasflorecen.vista;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import semillasflorecen.clases.Sesion;
import semillasflorecen.dao.CategoriaDAO;
import semillasflorecen.modelo.Categoria;

// pestana de categorias: buscar, nueva, editar, eliminar y exportar
public class PnlCategorias extends PnlBase {

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final JTextField txtBuscar = new JTextField(20);
    // columnas de la tabla
    private final ModeloTabla<Categoria> modelo = new ModeloTabla<>(new String[]{"Nombre", "Descripcion"}) {
        @Override
        protected Object valor(Categoria c, int columna) {
            return columna == 0 ? c.getNombre() : c.getDescripcion();
        }
    };

    public PnlCategorias() {
        tabla.setModel(modelo);

        pnlFiltros.add(new JLabel("Buscar por nombre:"));
        pnlFiltros.add(txtBuscar);
        JButton btnBuscar = boton("Buscar", pnlFiltros);

        JButton btnNuevo = boton("Nueva", pnlAcciones);
        JButton btnEditar = boton("Editar", pnlAcciones);
        JButton btnEliminar = boton("Eliminar", pnlAcciones);
        JButton btnExportar = boton("Exportar CSV", pnlAcciones);

        // solo el administrador ve el boton eliminar
        btnEliminar.setVisible(Sesion.esAdministrador());

        btnBuscar.addActionListener(e -> cargar());
        txtBuscar.addActionListener(e -> cargar());
        btnNuevo.addActionListener(e -> abrirFormulario(null));
        btnEditar.addActionListener(e -> editar());
        btnEliminar.addActionListener(e -> eliminar());
        btnExportar.addActionListener(e -> exportarCsv("categorias"));

        // doble clic en una fila para editar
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
    // busca las categorias en segundo plano
    public void cargar() {
        String texto = txtBuscar.getText();
        cargarEnFondo(() -> categoriaDAO.buscar(texto), modelo);
    }

    private void editar() {
        int fila = filaSeleccionada();
        if (fila >= 0) {
            abrirFormulario(modelo.getFila(fila));
        }
    }

    // abre el formulario y si se guardo recarga la tabla
    private void abrirFormulario(Categoria categoria) {
        DlgCategoria dlg = new DlgCategoria(SwingUtilities.getWindowAncestor(this), categoria);
        dlg.setVisible(true);
        if (dlg.isGuardado()) {
            cargar();
        }
    }

    // elimina con confirmacion, si tiene urnas sale el mensaje claro
    private void eliminar() {
        int fila = filaSeleccionada();
        if (fila < 0) {
            return;
        }
        Categoria c = modelo.getFila(fila);
        if (confirmar("Desea eliminar la categoria " + c.getNombre() + "?")) {
            ejecutarEnFondo("Eliminando...", () -> {
                categoriaDAO.eliminar(c.getId());
                return null;
            }, r -> cargar());
        }
    }
}
