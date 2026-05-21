package vista;

import controlador.EstadisticasCalculator;
import controlador.VehiculoControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Esta ventana muestra las estadísticas de rendimiento del sistema
 * en cuatro tarjetas de colores:
 *
 *   - Cantidad de vehículos (gris): cuántos hay registrados.
 *   - Promedio (verde): el rendimiento promedio de todos los vehículos.
 *   - Mínimo (rojo claro): el peor rendimiento registrado.
 *   - Máximo (azul): el mejor rendimiento registrado.
 *
 * Las tarjetas hacen que los números sean fáciles de leer de un
 * vistazo. Los colores ayudan a distinguir cada estadística sin
 * tener que leer el título.
 *
 * Si no hay vehículos registrados, se muestra un mensaje
 * informativo y las tarjetas quedan con valores por defecto.
 *
 * @author [Olga Rivas]
 */
public class VentanaEstadisticas extends JFrame {

    // Estas etiquetas son las que muestran el VALOR dentro de
    // cada tarjeta (los números grandes). Los guardamos como
    // atributos para poder actualizarlos desde otros métodos.
    private JLabel lblPromedio;
    private JLabel lblMinimo;
    private JLabel lblMaximo;
    private JLabel lblCantidad;

    /**
     * Constructor: arma la interfaz con las 4 tarjetas y carga
     * las estadísticas al abrir la ventana.
     */
    public VentanaEstadisticas() {
        // ---------- Configuración general ----------
        setTitle("Estadísticas de Rendimiento");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        setLayout(new BorderLayout(10, 10));

        // ---------- Título ----------
        JLabel titulo = new JLabel("Estadísticas de Rendimiento", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(titulo, BorderLayout.NORTH);

        // ---------- Panel central con las 4 tarjetas ----------
        // GridLayout(2, 2, ...) hace una grilla de 2 filas y 2
        // columnas, así las 4 tarjetas quedan distribuidas en
        // un cuadrado de 2x2.
        JPanel panelDatos = new JPanel(new GridLayout(2, 2, 15, 15));
        panelDatos.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        // Creamos cada tarjeta usando el método auxiliar crearTarjeta().
        // El método nos devuelve la etiqueta del VALOR (el número grande)
        // para poder actualizarla después con los datos reales.
        lblCantidad = crearTarjeta("Cantidad de vehículos", "0", new Color(220, 230, 240));
        lblPromedio = crearTarjeta("Promedio", "0,00 km/L", new Color(220, 240, 220));
        lblMinimo = crearTarjeta("Mínimo", "0,00 km/L", new Color(250, 220, 220));
        lblMaximo = crearTarjeta("Máximo", "0,00 km/L", new Color(220, 235, 250));

        // Cada etiqueta de valor está dentro de un panel (la tarjeta).
        // Para agregar la tarjeta entera al panel principal, pedimos
        // el "padre" de cada etiqueta, que es el panel de la tarjeta.
        panelDatos.add((JPanel) lblCantidad.getParent());
        panelDatos.add((JPanel) lblPromedio.getParent());
        panelDatos.add((JPanel) lblMinimo.getParent());
        panelDatos.add((JPanel) lblMaximo.getParent());

        add(panelDatos, BorderLayout.CENTER);

        // ---------- Botones ----------
        JPanel panelBotones = new JPanel();
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));
        JButton btnRecargar = new JButton("Recargar");
        JButton btnCerrar = new JButton("Cerrar");
        panelBotones.add(btnRecargar);
        panelBotones.add(btnCerrar);
        add(panelBotones, BorderLayout.SOUTH);

        // ---------- Acciones ----------
        btnRecargar.addActionListener(e -> cargarEstadisticas());
        btnCerrar.addActionListener(e -> dispose());

        // Cargamos las estadísticas apenas se abre la ventana
        cargarEstadisticas();
    }

    /**
     * Crea una "tarjeta" visual con un título arriba y un valor
     * grande abajo, sobre un fondo de color.
     *
     * Cada tarjeta es un panel con dos etiquetas:
     *   - Una arriba con el título (ejemplo: "Promedio").
     *   - Una abajo con el valor grande (ejemplo: "12,50 km/L").
     *
     * El método devuelve la etiqueta del VALOR (la de abajo)
     * para que la ventana pueda actualizar el número después.
     *
     * @param titulo       texto del título (ej: "Promedio")
     * @param valorInicial valor que aparece al principio antes
     *                     de cargar los datos reales
     * @param colorFondo   color de fondo de la tarjeta
     * @return la etiqueta del valor, lista para que la actualicemos
     *         con los datos reales después
     */
    private JLabel crearTarjeta(String titulo, String valorInicial, Color colorFondo) {
        // Creamos el panel de la tarjeta
        JPanel tarjeta = new JPanel(new BorderLayout(5, 5));
        tarjeta.setBackground(colorFondo);

        // Le agregamos un borde gris fino y un padding interno
        // para que el contenido no quede pegado a los bordes
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Etiqueta del título (texto pequeño arriba)
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 13));
        tarjeta.add(lblTitulo, BorderLayout.NORTH);

        // Etiqueta del valor (texto grande abajo)
        JLabel lblValor = new JLabel(valorInicial, SwingConstants.CENTER);
        lblValor.setFont(new Font("Arial", Font.BOLD, 22));
        lblValor.setForeground(new Color(50, 50, 80));
        tarjeta.add(lblValor, BorderLayout.CENTER);

        // Devolvemos la etiqueta del valor (no la tarjeta entera)
        // porque eso es lo que la ventana va a actualizar después
        // con los números reales.
        return lblValor;
    }

    /**
     * Pide al controlador las estadísticas y actualiza los valores
     * de las cuatro tarjetas con los datos reales.
     *
     * Si no hay vehículos registrados, las tarjetas se quedan con
     * valores por defecto y se muestra un mensaje al usuario.
     */
    private void cargarEstadisticas() {
        // Pedimos al controlador el objeto Estadisticas con los
        // tres valores calculados (promedio, mínimo, máximo)
        EstadisticasCalculator.Estadisticas est = VehiculoControlador.obtenerEstadisticas();

        // Si el controlador devolvió null, significa que no hay
        // vehículos para calcular estadísticas
        if (est == null) {
            lblCantidad.setText("0");
            lblPromedio.setText("--");
            lblMinimo.setText("--");
            lblMaximo.setText("--");

            JOptionPane.showMessageDialog(
                this,
                "No hay vehículos registrados para calcular estadísticas.",
                "Sin datos",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        // Si llegamos acá, sí hay datos. Actualizamos cada tarjeta
        // con su valor correspondiente, formateando los números
        // con dos decimales para que se vean prolijos.
        lblCantidad.setText(String.valueOf(est.cantidad));
        lblPromedio.setText(String.format("%.2f km/L", est.promedio));
        lblMinimo.setText(String.format("%.2f km/L", est.minimo));
        lblMaximo.setText(String.format("%.2f km/L", est.maximo));
    }
}