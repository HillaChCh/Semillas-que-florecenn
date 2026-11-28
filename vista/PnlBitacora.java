package semillasflorecen.vista;

import java.text.SimpleDateFormat;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import semillasflorecen.clases.Sesion;
import semillasflorecen.dao.BitacoraAccesoDAO;
import semillasflorecen.modelo.BitacoraAcceso;

// pestana de bitacora de accesos, solo para el administrador
public class PnlBitacora extends PnlBase {

    private static final SimpleDateFormat FORMATO_FECHA = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    private final BitacoraAccesoDAO bitacoraDAO = new BitacoraAccesoDAO();
    private final JTextField txtCorreo = new JTextField(20);

    // columnas: fecha, correo y si entro o no
    private final ModeloTabla<BitacoraAcceso> modelo = new ModeloTabla<>(new String[]{
        "Fecha y hora", "Correo", "Resultado"}) {
        @Override
        protected Object valor(BitacoraAcceso b, int columna) {
            switch (columna) {
                case 0: return FORMATO_FECHA.format(b.getFecha());
                case 1: return b.getCorreo();
                default: return b.isExitoso() ? "Correcto" : "Fallido";
            }
        }
    };

    public PnlBitacora() {
        // si alguien que no es admin intenta abrirla no lo deja
        if (!Sesion.esAdministrador()) {
            throw new IllegalStateException("Solo el administrador puede ver la bitacora.");
        }
        tabla.setModel(modelo);

        pnlFiltros.add(new JLabel("Correo:"));
        pnlFiltros.add(txtCorreo);
        JButton btnBuscar = boton("Buscar", pnlFiltros);

        JButton btnRefrescar = boton("Refrescar", pnlAcciones);
        JButton btnExportar = boton("Exportar CSV", pnlAcciones);

        btnBuscar.addActionListener(e -> cargar());
        txtCorreo.addActionListener(e -> cargar());
        btnRefrescar.addActionListener(e -> cargar());
        btnExportar.addActionListener(e -> exportarCsv("bitacora_accesos"));
    }

    @Override
    // trae la bitacora en segundo plano, se puede filtrar por correo
    public void cargar() {
        String correo = txtCorreo.getText();
        cargarEnFondo(() -> bitacoraDAO.listar(correo), modelo);
    }
}
