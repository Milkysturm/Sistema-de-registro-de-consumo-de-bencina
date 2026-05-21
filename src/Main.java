import javax.swing.SwingUtilities;
import vista.VentanaPrincipal;

public class Main {

    public static void main(String[] args) {
        // SwingUtilities.invokeLater asegura que la ventana
        // se cree de forma segura. Es la forma estándar de
        // arrancar aplicaciones Swing en Java.
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal principal = new VentanaPrincipal();
            principal.setVisible(true);
        });
    }
}