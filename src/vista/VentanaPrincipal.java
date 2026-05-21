package vista;

import controlador.VehiculoControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Esta es la ventana principal del sistema, la primera que ve
 * el usuario cuando abre el programa.
 *
 * Funciona como el menú principal: muestra los 5 botones que
 * llevan a cada función del sistema:
 *
 *   - Registrar consumo: para agregar un vehículo nuevo.
 *   - Ver registros: para ver la tabla con todos los vehículos.
 *   - Ver estadísticas: para ver promedio, mínimo y máximo.
 *   - Vehículos con bajo rendimiento: muestra los que rinden menos de 10 km/L.
 *   - Eliminar vehículo: para borrar un registro del archivo.
 *
 * También muestra un contador con la cantidad de vehículos que
 * hay registrados, y este contador se actualiza automáticamente
 * cuando se cierra una ventana que pudo haber modificado los datos
 * (la de registrar o la de eliminar).
 *
 * @author [Olga Rivas]
 */
public class VentanaPrincipal extends JFrame {

    // Etiqueta que muestra el número de vehículos registrados.
    // Se guarda como atributo para poder actualizarla desde
    // distintos métodos de la clase.
    private JLabel lblContador;

    /**
     * Constructor: arma toda la interfaz de la ventana principal
     * cuando se crea por primera vez.
     *
     * Aquí se configuran el título, el tamaño, los botones, las
     * acciones de cada botón y el contador de vehículos.
     */
    public VentanaPrincipal() {
        // ---------- Configuración general de la ventana ----------
        setTitle("Sistema de Registro de Consumo de Bencina");
        setSize(450, 510);
        // Centrar la ventana en la pantalla del usuario
        setLocationRelativeTo(null);
        // Cuando se cierra esta ventana, termina todo el programa
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // No permitir que el usuario cambie el tamaño de la ventana
        setResizable(false);
        // BorderLayout divide la ventana en 5 zonas: norte, sur, centro,
        // este y oeste. Aquí usamos norte (título), centro (botones)
        // y sur (pie de página).
        setLayout(new BorderLayout(10, 10));

        // ---------- Panel superior: título + contador ----------
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(20, 10, 5, 10));

        JLabel titulo = new JLabel("Menú Principal", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        panelSuperior.add(titulo, BorderLayout.NORTH);

        // El contador empieza en 0 y se actualiza apenas termine
        // de armarse la ventana (al final del constructor)
        lblContador = new JLabel("Vehículos registrados: 0", SwingConstants.CENTER);
        lblContador.setFont(new Font("Arial", Font.PLAIN, 13));
        lblContador.setForeground(new Color(80, 80, 80));
        lblContador.setBorder(BorderFactory.createEmptyBorder(8, 5, 5, 5));
        panelSuperior.add(lblContador, BorderLayout.SOUTH);

        add(panelSuperior, BorderLayout.NORTH);

        // ---------- Panel central con los 5 botones ----------
        // GridLayout(5, 1, ...) hace una grilla de 5 filas y 1 columna,
        // así los botones quedan apilados uno encima del otro.
        JPanel panelBotones = new JPanel(new GridLayout(5, 1, 10, 10));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));

        JButton btnRegistrar = new JButton("Registrar consumo");
        JButton btnListar = new JButton("Ver registros");
        JButton btnEstadisticas = new JButton("Ver estadísticas");
        JButton btnFiltrar = new JButton("Vehículos con bajo rendimiento");
        JButton btnEliminar = new JButton("Eliminar vehículo");

        // Le ponemos la misma fuente a todos los botones para que
        // se vean uniformes
        Font fuenteBoton = new Font("Arial", Font.PLAIN, 14);
        btnRegistrar.setFont(fuenteBoton);
        btnListar.setFont(fuenteBoton);
        btnEstadisticas.setFont(fuenteBoton);
        btnFiltrar.setFont(fuenteBoton);
        btnEliminar.setFont(fuenteBoton);

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnListar);
        panelBotones.add(btnEstadisticas);
        panelBotones.add(btnFiltrar);
        panelBotones.add(btnEliminar);

        add(panelBotones, BorderLayout.CENTER);

        // ---------- Pie de página ----------
        JLabel pie = new JLabel("Fundamentos de Programación - EFT", SwingConstants.CENTER);
        pie.setFont(new Font("Arial", Font.ITALIC, 11));
        pie.setBorder(BorderFactory.createEmptyBorder(5, 5, 15, 5));
        add(pie, BorderLayout.SOUTH);

        // ---------- Acciones de los botones ----------
        // Cada botón tiene un "ActionListener" que es el código que
        // se ejecuta cuando el usuario hace clic. En este caso,
        // cada uno abre su ventana correspondiente.

        btnRegistrar.addActionListener(e -> {
            VentanaRegistro v = new VentanaRegistro();
            // Como esta ventana SÍ modifica los datos, le ponemos
            // un "espía" que detecta cuando se cierra para que el
            // contador del menú principal se actualice.
            v.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent we) {
                    actualizarContador();
                }
            });
            v.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            v.setVisible(true);
        });

        btnListar.addActionListener(e -> {
            // Esta ventana solo MUESTRA datos, no los cambia,
            // así que no necesita actualizar el contador.
            VentanaListado v = new VentanaListado();
            v.setVisible(true);
        });

        btnEstadisticas.addActionListener(e -> {
            VentanaEstadisticas v = new VentanaEstadisticas();
            v.setVisible(true);
        });

        btnFiltrar.addActionListener(e -> {
            VentanaBajoRendimiento v = new VentanaBajoRendimiento();
            v.setVisible(true);
        });

        btnEliminar.addActionListener(e -> {
            VentanaEliminar v = new VentanaEliminar();
            // Esta ventana también modifica datos, así que le
            // ponemos el mismo "espía" que detecta el cierre
            // para actualizar el contador.
            v.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent we) {
                    actualizarContador();
                }
            });
            v.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            v.setVisible(true);
        });

        // Mostrar el contador correcto al abrir la ventana por
        // primera vez (en vez de dejarlo en 0 si ya hay datos)
        actualizarContador();
    }

    /**
     * Lee la cantidad de vehículos del archivo y actualiza el
     * texto del contador que se muestra en el menú principal.
     *
     * Se llama en dos momentos:
     *   1. Cuando se abre la ventana principal por primera vez.
     *   2. Cada vez que se cierra la ventana de registrar o
     *      la de eliminar (porque pudieron haber cambiado los datos).
     */
    private void actualizarContador() {
        int total = VehiculoControlador.obtenerTodos().size();
        lblContador.setText("Vehículos registrados: " + total);
    }
}