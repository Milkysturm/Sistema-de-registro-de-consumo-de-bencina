package vista;

import controlador.VehiculoControlador;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelo.Vehiculo;

/**
 * Esta es la ventana donde el usuario elimina un vehículo
 * del sistema.
 *
 * El usuario tiene dos formas de elegir qué patente borrar:
 *
 *   1. Escribirla a mano en el campo de texto.
 *   2. Seleccionarla de una lista desplegable que muestra
 *      automáticamente todas las patentes registradas.
 *
 * Cuando el usuario elige una patente del desplegable, se
 * copia automáticamente al campo de texto. Así el sistema
 * siempre lee la patente desde el mismo lugar (el campo).
 *
 * Antes de borrar, se le pide confirmación al usuario con
 * un cuadro de diálogo. Si el usuario dice "Sí", se elimina;
 * si dice "No" o cierra el cuadro, no pasa nada.
 *
 * @author [Olga Rivas]
 */
public class VentanaEliminar extends JFrame {

    // Campo de texto donde el usuario escribe la patente
    // (o donde se copia la patente seleccionada del combo).
    private JTextField txtPatente;

    // Lista desplegable que muestra todas las patentes registradas.
    // Es solo una ayuda visual: la patente final siempre se lee
    // del campo de texto, no del combo directamente.
    private JComboBox<String> comboPatentes;

    /**
     * Constructor: arma la interfaz y carga las patentes
     * en el desplegable cuando se abre la ventana.
     */
    public VentanaEliminar() {
        // ---------- Configuración general ----------
        setTitle("Eliminar Vehículo");
        setSize(450, 340);
        setLocationRelativeTo(null);
        setResizable(false);

        // GridBagLayout para alinear etiquetas con sus campos
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ---------- Título ----------
        JLabel titulo = new JLabel("Eliminar Vehículo", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titulo, gbc);

        // ---------- Mensaje informativo ----------
        JLabel info = new JLabel("Ingrese la patente o selecciónela de la lista:", SwingConstants.CENTER);
        info.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridy = 1;
        panel.add(info, gbc);

        // ---------- Campo de texto: patente manual ----------
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Patente:"), gbc);

        txtPatente = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtPatente, gbc);

        // ---------- Combo desplegable: selección visual ----------
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("o seleccione:"), gbc);

        comboPatentes = new JComboBox<>();
        gbc.gridx = 1;
        panel.add(comboPatentes, gbc);

        // ---------- Botones ----------
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnCerrar = new JButton("Cerrar");

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.insets = new Insets(20, 8, 8, 8);
        panel.add(btnEliminar, gbc);

        gbc.gridx = 1;
        panel.add(btnCerrar, gbc);

        add(panel);

        // ---------- Acciones ----------
        btnEliminar.addActionListener(e -> eliminarVehiculo());
        btnCerrar.addActionListener(e -> dispose());

        // Cuando el usuario selecciona una patente del combo,
        // se copia automáticamente al campo de texto.
        // Así el método de eliminar siempre lee del campo, sin
        // importar si el usuario escribió o seleccionó.
        comboPatentes.addActionListener(e -> {
            String seleccion = (String) comboPatentes.getSelectedItem();
            // Solo copiamos si el usuario seleccionó una patente real,
            // no si seleccionó la opción "-- Seleccione --" que es
            // solo un texto guía
            if (seleccion != null && !seleccion.startsWith("--")) {
                txtPatente.setText(seleccion);
            }
        });

        // Cargamos las patentes en el combo apenas se abre la ventana
        cargarPatentesEnCombo();
    }

    /**
     * Lee todos los vehículos del archivo y carga sus patentes
     * en el desplegable.
     *
     * Este método se llama en dos momentos:
     *   1. Al abrir la ventana, para que el combo se llene.
     *   2. Después de eliminar un vehículo, para que la patente
     *      borrada desaparezca del combo.
     *
     * Si no hay vehículos registrados, el combo queda deshabilitado
     * con un mensaje que avisa que no hay datos.
     */
    private void cargarPatentesEnCombo() {
        // Borramos el contenido actual del combo antes de recargar
        // (si no hiciéramos esto, las patentes se duplicarían cada
        // vez que se llama al método)
        comboPatentes.removeAllItems();

        ArrayList<Vehiculo> lista = VehiculoControlador.obtenerTodos();

        if (lista.isEmpty()) {
            // No hay vehículos: dejamos el combo con un mensaje
            // informativo y lo deshabilitamos para que el usuario
            // no pueda interactuar con él
            comboPatentes.addItem("-- Sin vehículos registrados --");
            comboPatentes.setEnabled(false);
            return;
        }

        // Si hay vehículos: primero agregamos un texto guía como
        // placeholder, y después todas las patentes una por una
        comboPatentes.addItem("-- Seleccione una patente --");
        comboPatentes.setEnabled(true);

        for (int i = 0; i < lista.size(); i++) {
            comboPatentes.addItem(lista.get(i).getPatente());
        }
    }

    /**
     * Toma la patente del campo de texto, le pide confirmación
     * al usuario y, si confirma, elimina el vehículo del archivo.
     *
     * El proceso es:
     *   1. Lee la patente del campo de texto.
     *   2. Verifica que el campo no esté vacío.
     *   3. Muestra un cuadro de "¿Estás seguro?" para evitar
     *      borrados por error.
     *   4. Si el usuario confirma, llama al controlador para
     *      hacer la eliminación.
     *   5. Muestra un mensaje según el resultado y refresca el combo.
     */
    private void eliminarVehiculo() {
        String patente = txtPatente.getText();

        // Paso 2: validar que el campo no esté vacío
        if (patente == null || patente.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Debe ingresar o seleccionar una patente.",
                "Campo vacío",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Paso 3: pedir confirmación con un cuadro de diálogo.
        // showConfirmDialog devuelve un número que indica qué
        // botón apretó el usuario (Sí, No o cerrar la ventana).
        int confirmacion = JOptionPane.showConfirmDialog(
            this,
            "¿Está seguro que desea eliminar el vehículo con patente '"
                + patente.trim().toUpperCase() + "'?\n\n"
                + "Esta acción no se puede deshacer.",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        // Si el usuario hizo clic en "No" o cerró el cuadro,
        // salimos del método sin hacer nada
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        // Paso 4: pedir al controlador que elimine
        boolean eliminado = VehiculoControlador.eliminar(patente);

        // Paso 5: avisar al usuario según el resultado
        if (eliminado) {
            JOptionPane.showMessageDialog(
                this,
                "Vehículo eliminado correctamente.",
                "Eliminación exitosa",
                JOptionPane.INFORMATION_MESSAGE
            );
            txtPatente.setText("");
            // Recargamos el combo para que la patente eliminada
            // ya no aparezca en la lista desplegable
            cargarPatentesEnCombo();
            txtPatente.requestFocus();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "No se encontró ningún vehículo con la patente '"
                    + patente.trim().toUpperCase() + "'.",
                "Patente no encontrada",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}