package semillasflorecen.clases;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.table.TableModel;

// exporta cualquier tabla a un archivo CSV separado por punto y coma
public class ExportadorCsv {

    // recibe el modelo de la tabla y el archivo donde se va a guardar, devuelve cuantas filas exporto
    public static int exportar(TableModel modelo, File archivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {

            // primera fila: los nombres de las columnas
            for (int c = 0; c < modelo.getColumnCount(); c++) {
                if (c > 0) {
                    bw.write(";");
                }
                bw.write(modelo.getColumnName(c));
            }
            bw.newLine();

            // despues una fila por cada registro de la tabla
            for (int f = 0; f < modelo.getRowCount(); f++) {
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    if (c > 0) {
                        bw.write(";");
                    }
                    Object valor = modelo.getValueAt(f, c);
                    // si el dato trae punto y coma se cambia por coma para no romper las columnas
                    bw.write(valor == null ? "" : valor.toString().replace(";", ","));
                }
                bw.newLine();
            }
            return modelo.getRowCount();
        }
    }
}
