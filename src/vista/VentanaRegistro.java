package vista;

import controlador.VehiculoControlador;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelo.Vehiculo;

/**
 * Esta es la ventana donde el usuario registra un vehículo nuevo.
 *
 * Tiene un formulario simple con tres campos para escribir:
 *   - Patente
 *   - Kilómetros recorridos
 *   - Litros cargados
 *
 * Y tres botones:
 *   - Registrar: envía los datos para guardarlos en el archivo.
 *   - Limpiar: borra los campos para empezar de nuevo.
 *   - Cerrar: cierra la ventana sin guardar nada.
 *
 * Antes de guardar, los datos pasan por una validación. Si algo
 * está mal (un campo vacío, letras en vez de números, número
 * negativo), se le muestra un mensaje al usuario y no se guarda
 * nada. Si todo está bien, se guarda y se muestra el rendimiento
 * que se calculó automáticamente.
 *
 * @author [Olga Rivas]
 */
public class VentanaRegistro extends JFrame {

    // Los tres campos de texto donde escribe el usuario.
    // Se guardan como atributos de la clase para poder acceder
    // a ellos desde otros métodos (no solo desde el constructor).
    private JTextField txtPatente;
    private JTextField txtKilometros;
    private JTextField txtLitros;

    /**
     * Constructor: arma toda la interfaz del formulario cuando
     * se crea la ventana por primera vez.
     */
    public VentanaRegistro() {
        // ---------- Configuración general ----------
        setTitle("Registrar Consumo");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        // GridBagLayout es un tipo de layout que permite alinear
        // componentes en filas y columnas con mucha flexibilidad.
        // Lo usamos aquí para que las etiquetas (Patente, Kilómetros)
        // queden bien alineadas con sus campos de texto al lado.
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        // "insets" es el margen interno que rodea cada componente.
        // Aquí le ponemos 8 píxeles por lado para que los campos
        // no queden pegados unos a otros.
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ---------- Título ----------
        JLabel titulo = new JLabel("Datos del Vehículo", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        // gridwidth = 2 hace que el título ocupe DOS columnas
        // (en vez de una sola), así queda centrado sobre los campos.
        gbc.gridwidth = 2;
        panel.add(titulo, gbc);

        // ---------- Campo: Patente ----------
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Patente:"), gbc);

        txtPatente = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtPatente, gbc);

        // ---------- Campo: Kilómetros ----------
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Kilómetros recorridos:"), gbc);

        txtKilometros = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtKilometros, gbc);

        // ---------- Campo: Litros ----------
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Litros cargados:"), gbc);

        txtLitros = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtLitros, gbc);

        // ---------- Botones ----------
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnCerrar = new JButton("Cerrar");

        gbc.gridx = 0;
        gbc.gridy = 4;
        // Le ponemos más margen arriba para separar los botones
        // de los campos de texto
        gbc.insets = new Insets(20, 8, 8, 8);
        panel.add(btnRegistrar, gbc);

        gbc.gridx = 1;
        panel.add(btnLimpiar, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 8, 8, 8);
        panel.add(btnCerrar, gbc);

        add(panel);

        // ---------- Acciones de los botones ----------
        // Cada botón tiene un código que se ejecuta al hacerle clic.
        // Aquí solo decimos qué método llamar; la lógica está
        // en métodos aparte para que sea más ordenado.

        btnRegistrar.addActionListener(e -> registrarVehiculo());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        btnCerrar.addActionListener(e -> dispose());
    }

    /**
     * Toma los datos que escribió el usuario y los envía al
     * controlador para guardarlos.
     *
     * El proceso es:
     *   1. Lee lo que escribió el usuario en cada campo.
     *   2. Verifica que ningún campo esté vacío.
     *   3. Le pide al controlador que valide y guarde el vehículo.
     *   4. Según el resultado, muestra un mensaje de éxito o error.
     *
     * Si algo falla (campos vacíos, datos inválidos), se le muestra
     * al usuario un mensaje claro de qué tiene que corregir, y los
     * datos NO se guardan.
     */
    private void registrarVehiculo() {
        // Paso 1: leer los textos de los tres campos
        String patente = txtPatente.getText();
        String km = txtKilometros.getText();
        String litros = txtLitros.getText();

        // Paso 2: revisar que ninguno esté vacío.
        // El "trim()" quita los espacios para que no se cuele
        // un campo "lleno" con solo espacios en blanco.
        if (patente.trim().isEmpty() || km.trim().isEmpty() || litros.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Debe completar todos los campos.",
                "Campos vacíos",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Paso 3: pedirle al controlador que valide y guarde.
        // Si el controlador devuelve null, algo salió mal en
        // la validación profunda (números negativos, letras, etc.).
        Vehiculo nuevo = VehiculoControlador.registrar(patente, km, litros);

        if (nuevo == null) {
            // Mensaje de error con instrucciones claras de qué
            // tiene que verificar el usuario
            JOptionPane.showMessageDialog(
                this,
                "Datos inválidos.\n\n" +
                "Verifique que:\n" +
                " • La patente no esté vacía\n" +
                " • Los kilómetros sean un número mayor a 0\n" +
                " • Los litros sean un número mayor a 0",
                "Error de validación",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Paso 4: si llegamos acá, todo salió bien.
        // Mostramos un mensaje de éxito que incluye el rendimiento
        // que se calculó automáticamente al crear el vehículo.
        JOptionPane.showMessageDialog(
            this,
            "Vehículo registrado correctamente.\n\n" +
            "Patente: " + nuevo.getPatente() + "\n" +
            String.format("Rendimiento: %.2f km/L", nuevo.getRendimiento()),
            "Registro exitoso",
            JOptionPane.INFORMATION_MESSAGE
        );

        // Limpiamos los campos para que el usuario pueda registrar
        // otro vehículo sin tener que borrar los datos anteriores
        limpiarCampos();
    }

    /**
     * Borra el contenido de los tres campos del formulario y
     * pone el cursor en el campo de patente, listo para que
     * el usuario empiece a escribir un nuevo registro.
     */
    private void limpiarCampos() {
        txtPatente.setText("");
        txtKilometros.setText("");
        txtLitros.setText("");
        // requestFocus() pone el cursor en el campo, así el
        // usuario puede empezar a escribir sin tener que
        // hacerle clic primero
        txtPatente.requestFocus();
    }
}