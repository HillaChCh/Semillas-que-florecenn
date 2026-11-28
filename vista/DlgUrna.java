package semillasflorecen.vista;

import java.awt.Window;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import semillasflorecen.clases.Validaciones;
import semillasflorecen.dao.UrnaDAO;
import semillasflorecen.excepciones.ValidacionException;
import semillasflorecen.modelo.Categoria;
import semillasflorecen.modelo.Urna;

// formulario para crear o editar una urna
public class DlgUrna extends DlgBase {

    private final JTextField txtCodigo = new JTextField(25);
    private final JTextField txtNombre = new JTextField();
    private final JComboBox<Categoria> cboCategoria = new JComboBox<>();
    private final JTextField txtEspecie = new JTextField();
    private final JTextField txtPrecio = new JTextField();
    private final JTextField txtExistencias = new JTextField();
    private final UrnaDAO urnaDAO = new UrnaDAO();
    private final Urna urna;

    public DlgUrna(Window duenno, Urna urna, List<Categoria> categorias) {
        super(duenno, urna == null ? "Nueva urna" : "Editar urna " + urna.getCodigo());
        this.urna = urna;

        // se llena el combo con objetos Categoria
        for (Categoria c : categorias) {
            cboCategoria.addItem(c);
        }

        agregarFila("codigo", "Codigo (URN-000):", txtCodigo);
        agregarFila("nombre", "Nombre:", txtNombre);
        agregarFila("categoria", "Categoria:", cboCategoria);
        agregarFila("especie", "Especie de arbol:", txtEspecie);
        agregarFila("precio", "Precio (CRC):", txtPrecio);
        agregarFila("existencias", "Existencias:", txtExistencias);

        // si es editar se llenan los campos con los datos de la urna
        if (urna != null) {
            txtCodigo.setText(urna.getCodigo());
            txtNombre.setText(urna.getNombre());
            txtEspecie.setText(urna.getEspecieArbol());
            txtPrecio.setText(urna.getPrecio().toPlainString());
            txtExistencias.setText(String.valueOf(urna.getExistencias()));
            for (Categoria c : categorias) {
                if (c.getId() == urna.getIdCategoria()) {
                    cboCategoria.setSelectedItem(c);
                }
            }
        } else {
            txtExistencias.setText("0");
        }
        terminar(450);
    }

    // pasa lo que se escribio a un objeto Urna
    private Urna leerFormulario() throws ValidacionException {
        Urna u = new Urna();
        if (urna != null) {
            u.setId(urna.getId());
        }
        u.setCodigo(txtCodigo.getText().trim().toUpperCase());
        u.setNombre(txtNombre.getText().trim());
        u.setEspecieArbol(txtEspecie.getText().trim());

        Categoria c = (Categoria) cboCategoria.getSelectedItem();
        // del combo se saca el id de la categoria, que es la llave foranea
        u.setIdCategoria(c == null ? 0 : c.getId());

        try {
            // si el precio no es numero se avisa
            u.setPrecio(new BigDecimal(txtPrecio.getText().trim().replace(",", "")));
        } catch (NumberFormatException e) {
            throw new ValidacionException("precio", "El precio debe ser un numero (ejemplo: 85000).");
        }
        try {
            u.setExistencias(Integer.parseInt(txtExistencias.getText().trim()));
        } catch (NumberFormatException e) {
            throw new ValidacionException("existencias", "Las existencias deben ser un numero entero.");
        }
        return u;
    }

    @Override
    // valida y guarda en segundo plano
    protected void guardar() {
        Urna u;
        try {
            u = leerFormulario();
            Validaciones.validarUrna(u);
        } catch (ValidacionException ex) {
            mostrarValidacion(ex);
            return;
        }

        ocupado(true);
        Tarea.ejecutar(this, () -> {
            // antes de guardar se revisa que el codigo no exista
            if (urnaDAO.existeCodigo(u.getCodigo(), u.getId())) {
                throw new ValidacionException("codigo", "Ya existe una urna con el codigo " + u.getCodigo() + ".");
            }
            if (urna == null) {
                urnaDAO.insertar(u);
            } else {
                urnaDAO.actualizar(u);
            }
            return null;
        }, r -> marcarGuardado(), error -> {
            ocupado(false);
            Tarea.mostrarError(this, error);
        });
    }
}
