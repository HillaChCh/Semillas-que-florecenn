package semillasflorecen.vista;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

// modelo de JTable que guarda los objetos completos
// cada panel dice que se muestra en cada columna
public abstract class ModeloTabla<T> extends AbstractTableModel {

    private final String[] columnas;
    private List<T> datos = new ArrayList<>();

    public ModeloTabla(String[] columnas) {
        this.columnas = columnas;
    }

    // cambia los datos y avisa a la tabla para que se repinte
    public void setDatos(List<T> datos) {
        this.datos = datos;
        fireTableDataChanged();
    }

    public List<T> getDatos() {
        return datos;
    }

    // devuelve el objeto de la fila seleccionada
    public T getFila(int fila) {
        return datos.get(fila);
    }

    @Override
    public int getRowCount() {
        return datos.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int columna) {
        return columnas[columna];
    }

    @Override
    // la tabla pide el valor de cada celda
    public Object getValueAt(int fila, int columna) {
        return valor(datos.get(fila), columna);
    }

    // cada panel implementa este metodo con sus columnas
    protected abstract Object valor(T objeto, int columna);
}
