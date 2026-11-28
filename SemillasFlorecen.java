package semillasflorecen;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import semillasflorecen.vista.FrmLogin;

// clase principal, desde aqui arranca el programa
public class SemillasFlorecen {

    public static void main(String[] args) {
        try {
            // se le pone a las ventanas la apariencia de Windows, si falla se queda la de Java
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("No se pudo aplicar la apariencia del sistema.");
        }

        // la ventana se crea en el hilo de Swing (EDT) y lo primero que se abre es el login
        SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}
