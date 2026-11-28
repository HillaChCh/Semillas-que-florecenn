package semillasflorecen.vista;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import semillasflorecen.clases.Sesion;
import semillasflorecen.dao.CategoriaDAO;
import semillasflorecen.dao.UrnaDAO;
import semillasflorecen.modelo.Urna;

// pestana de urnas: buscar, nueva, editar, dar de baja, eliminar y exportar
public class PnlUrnas extends PnlBase {

    private final UrnaDAO urnaDAO = new UrnaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private final JTextField txtBuscar = new JTextField(20);
    private final JButton btnBaja = new JButton("Dar de baja");

    // columnas de la tabla
    private final ModeloTabla<Urna> modelo = new ModeloTabla<>(new String[]{
        "Codigo", "Nombre", "Categoria", "Especie de arbol", "Precio (CRC)", "Existencias", "Estado"}) {
        @Override
        protected Object valor(Urna u, int columna) {
            switch (columna) {
                case 0: return u.getCodigo();
                case 1: return u.getNombre();
                case 2: return u.getNombreCategoria();
                case 3: return u.getEspecieArbol();
                case 4: return colones(u.getPrecio());
                case 5: return u.getExistencias();
                default: return u.isActivo() ? "Activa" : "De baja";
            }
        }
    };

    public PnlUrnas() {
        tabla.setModel(modelo);

        pnlFiltros.add(new JLabel("Codigo o nombre:"));
        pnlFiltros.add(txtBuscar);
        JButton btnBuscar = boton("Buscar", pnlFiltros);

        JButton btnNuevo = boton("Nueva", pnlAcciones);
        JButton btnEditar = boton("Editar", pnlAcciones);
        pnlAcciones.add(btnBaja);
        JButton btnEliminar = boton("Eliminar", pnlAcciones);
        JButton btnExportar = boton("Exportar CSV", pnlAcciones);

        // dar de baja lo puede hacer cualquiera, eliminar solo el administrador
        btnEliminar.setVisible(Sesion.esAdministrador());

        btnBuscar.addActionListener(e -> cargar());
        txtBuscar.addActionListener(e -> cargar());
        btnNuevo.addActionListener(e -> abrirFormulario(null));
        btnEditar.addActionListener(e -> editar());
        btnBaja.addActionListener(e -> cambiarEstado());
        btnEliminar.addActionListener(e -> eliminar());
        btnExportar.addActionListener(e -> exportarCsv("urnas"));

        // el boton cambia a Reactivar si la urna seleccionada esta de baja
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                btnBaja.setText(modelo.getFila(fila).isActivo() ? "Dar de baja" : "Reactivar");
            }
        });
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
    // busca las urnas en segundo plano
    public void cargar() {
        String texto = txtBuscar.getText();
        cargarEnFondo(() -> urnaDAO.buscar(texto), modelo);
    }

    private void editar() {
        int fila = filaSeleccionada();
        if (fila >= 0) {
            abrirFormulario(modelo.getFila(fila));
        }
    }

    // primero trae las categorias actualizadas y despues abre el formulario
    private void abrirFormulario(Urna urna) {
        Tarea.ejecutar(this, () -> categoriaDAO.listar(), categorias -> {
            DlgUrna dlg = new DlgUrna(SwingUtilities.getWindowAncestor(this), urna, categorias);
            dlg.setVisible(true);
            if (dlg.isGuardado()) {
                cargar();
            }
        });
    }

    // dar de baja o reactivar con confirmacion
    private void cambiarEstado() {
        int fila = filaSeleccionada();
        if (fila < 0) {
            return;
        }
        Urna u = modelo.getFila(fila);
        boolean activar = !u.isActivo();
        String accion = activar ? "reactivar" : "dar de baja";
        if (confirmar("Desea " + accion + " la urna " + u.getCodigo() + "?")) {
            ejecutarEnFondo("Guardando...", () -> {
                urnaDAO.cambiarActivo(u.getId(), activar);
                return null;
            }, r -> cargar());
        }
    }

    // elimina con confirmacion, si esta en pedidos sale el mensaje claro
    private void eliminar() {
        int fila = filaSeleccionada();
        if (fila < 0) {
            return;
        }
        Urna u = modelo.getFila(fila);
        if (confirmar("Desea ELIMINAR definitivamente la urna " + u.getCodigo() + "?\n"
                + "Si aparece en pedidos no se podra eliminar.")) {
            ejecutarEnFondo("Eliminando...", () -> {
                urnaDAO.eliminar(u.getId());
                return null;
            }, r -> cargar());
        }
    }
}
