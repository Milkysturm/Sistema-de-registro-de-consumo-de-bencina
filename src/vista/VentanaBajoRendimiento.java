package vista;

import controlador.VehiculoControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import modelo.Vehiculo;

/**
 * Esta ventana muestra solamente los vehículos con bajo
 * rendimiento, es decir, los que rinden menos de 10 km/L.
 *
 * El filtro lo hace el controlador antes de devolver la lista,
 * así que esta ventana ya recibe solo los vehículos que cumplen
 * la condición. Lo único que hace es mostrarlos en la tabla.
 *
 * Es muy parecida a la ventana de listado completo, pero con
 * tres diferencias:
 *   - Solo muestra los vehículos con rendimiento bajo.
 *   - Tiene un subtítulo en cursiva que explica el filtro.
 *   - Si no hay vehículos con bajo rendimiento, muestra un
 *     mensaje informativo distinto al del listado completo.
 *
 * @author [Olga Rivas]
 */
public class VentanaBajoRendimiento extends JFrame {

    private JTable tabla;
    // Estructura interna que guarda los datos de la tabla
    private DefaultTableModel modelo;
    // Etiqueta que muestra cuántos vehículos cumplen el filtro
    private JLabel lblTotal;

    /**
     * Constructor: arma la interfaz y carga los vehículos filtrados
     * al abrir la ventana.
     */
    public VentanaBajoRendimiento() {
        // ---------- Configuración general ----------
        setTitle("Vehículos con Bajo Rendimiento");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Panel de título con título + subtítulo ----------
        // Usamos un panel separado porque queremos dos textos:
        // un título grande y un subtítulo más pequeño abajo.
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));

        JLabel titulo = new JLabel("Vehículos con Bajo Rendimiento", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        panelTitulo.add(titulo, BorderLayout.NORTH);

        // Subtítulo en cursiva con el criterio del filtro,
        // para que quede claro qué se está mostrando
        JLabel subtitulo = new JLabel("Filtro: rendimiento menor a 10 km/L", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Arial", Font.ITALIC, 12));
        // Color rojo apagado para que destaque sin ser agresivo
        subtitulo.setForeground(new Color(150, 50, 50));
        panelTitulo.add(subtitulo, BorderLayout.SOUTH);

        add(panelTitulo, BorderLayout.NORTH);

        // ---------- Tabla con sus 5 columnas ----------
        // Mismas columnas que en VentanaListado para que el
        // usuario vea la misma información en ambas ventanas
        String[] columnas = {"Patente", "Kilómetros", "Litros", "Rendimiento (km/L)", "Categoría"};

        // Sobreescribimos isCellEditable para que el usuario no
        // pueda modificar los datos haciendo doble clic en una celda
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setRowHeight(25);
        tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabla.setFont(new Font("Arial", Font.PLAIN, 13));

        // Le ponemos JScrollPane para que la tabla tenga
        // barras de desplazamiento si los datos no entran
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
        add(scroll, BorderLayout.CENTER);

        // ---------- Panel inferior con contador y botones ----------
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        lblTotal = new JLabel("Vehículos encontrados: 0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 13));
        panelInferior.add(lblTotal, BorderLayout.WEST);

        JPanel panelBotones = new JPanel();
        JButton btnRecargar = new JButton("Recargar");
        JButton btnCerrar = new JButton("Cerrar");
        panelBotones.add(btnRecargar);
        panelBotones.add(btnCerrar);
        panelInferior.add(panelBotones, BorderLayout.EAST);

        add(panelInferior, BorderLayout.SOUTH);

        // ---------- Acciones ----------
        btnRecargar.addActionListener(e -> cargarDatos());
        btnCerrar.addActionListener(e -> dispose());

        // Cargamos los datos apenas se abre la ventana
        cargarDatos();
    }

    /**
     * Pide al controlador la lista YA FILTRADA (solo los vehículos
     * con bajo rendimiento) y la muestra en la tabla.
     *
     * Como el filtro lo hace el controlador, esta ventana solo
     * recibe los vehículos que ya cumplen la condición. No
     * necesita revisar uno por uno si rinde menos de 10.
     *
     * Si no hay coincidencias, muestra un mensaje informativo
     * en lugar de dejar la tabla vacía.
     */
    private void cargarDatos() {
        // Borramos las filas actuales antes de recargar
        modelo.setRowCount(0);

        // Pedimos al controlador la lista FILTRADA.
        // El método obtenerBajoRendimiento() ya devuelve solo
        // los vehículos con rendimiento menor a 10.
        ArrayList<Vehiculo> bajos = VehiculoControlador.obtenerBajoRendimiento();

        // Si no hay vehículos con bajo rendimiento, mostramos un
        // mensaje informativo. Esto puede pasar por dos razones:
        //   - No hay vehículos registrados en absoluto.
        //   - Todos los vehículos tienen rendimiento aceptable.
        if (bajos.isEmpty()) {
            lblTotal.setText("Vehículos encontrados: 0");
            JOptionPane.showMessageDialog(
                this,
                "No hay vehículos con rendimiento menor a 10 km/L.\n\n" +
                "Esto puede significar que:\n" +
                " • No hay registros en el archivo, o\n" +
                " • Todos los vehículos tienen rendimiento aceptable.",
                "Sin coincidencias",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        // Recorremos la lista filtrada y agregamos cada vehículo
        // como una fila de la tabla. Cada fila tiene 5 columnas.
        for (int i = 0; i < bajos.size(); i++) {
            Vehiculo v = bajos.get(i);
            Object[] fila = {
                v.getPatente(),
                String.format("%.1f", v.getKilometros()),
                String.format("%.2f", v.getLitros()),
                String.format("%.2f", v.getRendimiento()),
                v.getCategoria()
            };
            modelo.addRow(fila);
        }

        // Actualizamos el contador con el total de coincidencias
        lblTotal.setText("Vehículos encontrados: " + bajos.size());
    }
}
