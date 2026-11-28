package semillasflorecen.vista;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Window;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import semillasflorecen.excepciones.PersistenciaException;
import semillasflorecen.excepciones.ValidacionException;

// corre el trabajo con la base de datos en segundo plano con SwingWorker
// asi la ventana no se congela mientras consulta o guarda
public class Tarea {

    // version corta: si falla muestra el error con JOptionPane
    public static <T> void ejecutar(Component origen, Callable<T> trabajo, Consumer<T> alTerminar) {
        ejecutar(origen, trabajo, alTerminar, null);
    }

    public static <T> void ejecutar(Component origen, Callable<T> trabajo,
            // trabajo: lo que se hace en el hilo de fondo (JDBC)
            // alTerminar: lo que se hace con el resultado en la ventana
            // alFallar: lo que se hace si hubo error
            Consumer<T> alTerminar, Consumer<Throwable> alFallar) {

        Window ventana = (origen instanceof Window) ? (Window) origen : SwingUtilities.getWindowAncestor(origen);
        if (ventana != null) {
            // mientras trabaja se pone el cursor de espera
            ventana.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }

        new SwingWorker<T, Void>() {
            @Override
            // esto corre en otro hilo, aqui van las consultas a la base
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            @Override
            // esto corre en el hilo de Swing cuando termina, aqui ya se puede tocar la ventana
            protected void done() {
                if (ventana != null) {
                    // se quita el cursor de espera
                    ventana.setCursor(Cursor.getDefaultCursor());
                }
                try {
                    alTerminar.accept(get());
                // si el trabajo lanzo una excepcion llega aqui, la real viene en getCause
                } catch (ExecutionException e) {
                    if (alFallar != null) {
                        alFallar.accept(e.getCause());
                    } else {
                        mostrarError(origen, e.getCause());
                    }
                } catch (InterruptedException e) {
                    mostrarError(origen, e);
                }
            }
        }.execute();
    }

    // muestra el error con el tipo de mensaje que corresponde
    public static void mostrarError(Component origen, Throwable e) {
        if (e instanceof ValidacionException) {
            JOptionPane.showMessageDialog(origen, e.getMessage(), "Dato invalido", JOptionPane.WARNING_MESSAGE);
        } else if (e instanceof PersistenciaException) {
            JOptionPane.showMessageDialog(origen, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(origen, "Ocurrio un error inesperado:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
