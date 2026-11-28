package semillasflorecen.vista;

import java.awt.Window;
import javax.swing.JTextField;
import semillasflorecen.clases.Validaciones;
import semillasflorecen.dao.CategoriaDAO;
import semillasflorecen.excepciones.ValidacionException;
import semillasflorecen.modelo.Categoria;

// formulario para crear o editar una categoria
public class DlgCategoria extends DlgBase {

    private final JTextField txtNombre = new JTextField(25);
    private final JTextField txtDescripcion = new JTextField();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final Categoria categoria;

    // si categoria viene en null es nueva, si no es para editar
    public DlgCategoria(Window duenno, Categoria categoria) {
        super(duenno, categoria == null ? "Nueva categoria" : "Editar categoria");
        this.categoria = categoria;

        agregarFila("nombre", "Nombre:", txtNombre);
        agregarFila(null, "Descripcion:", txtDescripcion);

        if (categoria != null) {
            txtNombre.setText(categoria.getNombre());
            txtDescripcion.setText(categoria.getDescripcion());
        }
        terminar(420);
    }

    @Override
    // valida y guarda en segundo plano
    protected void guardar() {
        Categoria c = new Categoria(categoria == null ? 0 : categoria.getId(),
                txtNombre.getText().trim(), txtDescripcion.getText().trim());
        try {
            Validaciones.validarCategoria(c);
        } catch (ValidacionException ex) {
            mostrarValidacion(ex);
            return;
        }

        ocupado(true);
        Tarea.ejecutar(this, () -> {
            // antes de guardar se revisa que el nombre no exista
            if (categoriaDAO.existeNombre(c.getNombre(), c.getId())) {
                throw new ValidacionException("nombre", "Ya existe una categoria llamada " + c.getNombre() + ".");
            }
            if (categoria == null) {
                categoriaDAO.insertar(c);
            } else {
                categoriaDAO.actualizar(c);
            }
            return null;
        }, r -> marcarGuardado(), error -> {
            ocupado(false);
            Tarea.mostrarError(this, error);
        });
    }
}
