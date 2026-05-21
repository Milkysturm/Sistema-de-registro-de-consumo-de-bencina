package vista;

import controlador.VehiculoControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.Vehiculo;

/**
 * Esta ventana muestra todos los vehículos registrados en una
 * tabla con cinco columnas:
 *
 *   - Patente
 *   - Kilómetros recorridos
 *   - Litros cargados
 *   - Rendimiento en km/L
 *   - Categoría (Excelente, Bueno, Regular o Bajo)
 *
 * Tiene una característica especial: las filas de los vehículos
 * con rendimiento menor a 10 km/L aparecen pintadas con fondo
 * rojo claro automáticamente. Así el usuario ve a simple vista
 * cuáles son los vehículos con bajo rendimiento sin necesidad
 * de abrir otra ventana.
 *
 * También tiene un botón de "Recargar" que vuelve a leer el
 * archivo, por si se registraron vehículos nuevos en otra ventana
 * mientras esta estaba abierta.
 *
 * @author [Olga Rivas]
 */
public class VentanaListado extends JFrame {

    // La tabla donde se muestran los vehículos
    private JTable tabla;

    // El "modelo" de la tabla: es la estructura interna que
    // guarda los datos. La tabla solo sabe cómo dibujarlos,
    // pero los datos en sí los maneja el modelo.
    private DefaultTableModel modelo;

    // Etiqueta que muestra el total de vehículos en la parte de abajo
    private JLabel lblTotal;

    // Color rojo claro que usaremos para resaltar las filas de
    // bajo rendimiento. Lo definimos como constante porque se
    // usa en varios lugares y así si lo queremos cambiar es un
    // solo cambio.
    private static final Color COLOR_BAJO_RENDIMIENTO = new Color(255, 220, 220);

    /**
     * Constructor: arma la interfaz y carga los datos al abrir
     * la ventana.
     */
    public VentanaListado() {
        // ---------- Configuración general ----------
        setTitle("Registros de Vehículos");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Título superior ----------
        JLabel titulo = new JLabel("Listado de Vehículos Registrados", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(titulo, BorderLayout.NORTH);

        // ---------- Tabla con sus 5 columnas ----------
        // Primero definimos los nombres de las columnas en un arreglo
        String[] columnas = {"Patente", "Kilómetros", "Litros", "Rendimiento (km/L)", "Categoría"};

        // Creamos el modelo de la tabla con las columnas definidas
        // y empezando con 0 filas (se llenan después).
        // Sobreescribimos isCellEditable para que el usuario no
        // pueda modificar los datos haciendo doble clic en una celda.
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Creamos la tabla usando el modelo
        tabla = new JTable(modelo);
        tabla.setRowHeight(25);
        tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabla.setFont(new Font("Arial", Font.PLAIN, 13));

        // Aplicamos un "renderer" personalizado a TODAS las columnas.
        // Un renderer es lo que decide cómo se dibuja cada celda.
        // El nuestro pinta el fondo en rojo claro si el rendimiento
        // de la fila es menor a 10. (La clase está al final del archivo.)
        TableCellRenderer rendererPersonalizado = new TableCellRenderer();
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(rendererPersonalizado);
        }

        // JScrollPane le agrega barras de desplazamiento a la tabla
        // por si llegan a haber tantos vehículos que no entran en
        // pantalla
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
        add(scroll, BorderLayout.CENTER);

        // ---------- Panel inferior con contador y botones ----------
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        lblTotal = new JLabel("Total de registros: 0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 13));
        panelInferior.add(lblTotal, BorderLayout.WEST);

        JPanel panelBotones = new JPanel();
        JButton btnRecargar = new JButton("Recargar");
        JButton btnCerrar = new JButton("Cerrar");
        panelBotones.add(btnRecargar);
        panelBotones.add(btnCerrar);
        panelInferior.add(panelBotones, BorderLayout.EAST);

        add(panelInferior, BorderLayout.SOUTH);

        // ---------- Acciones de los botones ----------
        // Recargar: vuelve a leer el archivo y refresca la tabla
        btnRecargar.addActionListener(e -> cargarDatos());
        // Cerrar: cierra solo esta ventana, sin afectar el programa
        btnCerrar.addActionListener(e -> dispose());

        // Cargamos los datos apenas se abre la ventana
        cargarDatos();
    }

    /**
     * Lee la lista de vehículos desde el controlador y rellena
     * la tabla con esos datos.
     *
     * Se llama en dos momentos:
     *   1. Al abrir la ventana (desde el constructor).
     *   2. Cada vez que el usuario hace clic en "Recargar".
     *
     * Si el archivo está vacío, muestra un mensaje informativo
     * en lugar de dejar la tabla vacía.
     */
    private void cargarDatos() {
        // Borramos todas las filas actuales antes de recargar
        // (si no hiciéramos esto, los datos se duplicarían cada
        // vez que se llama al método)
        modelo.setRowCount(0);

        // Pedimos al controlador la lista completa de vehículos
        ArrayList<Vehiculo> lista = VehiculoControlador.obtenerTodos();

        // Si no hay datos, avisamos al usuario y salimos
        if (lista.isEmpty()) {
            lblTotal.setText("Total de registros: 0");
            JOptionPane.showMessageDialog(
                this,
                "No hay vehículos registrados.",
                "Sin datos",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        // Recorremos la lista y agregamos cada vehículo como una
        // fila de la tabla. Cada fila es un arreglo con los 5
        // valores que van en sus columnas.
        for (int i = 0; i < lista.size(); i++) {
            Vehiculo v = lista.get(i);
            Object[] fila = {
                v.getPatente(),
                String.format("%.1f", v.getKilometros()),
                String.format("%.2f", v.getLitros()),
                String.format("%.2f", v.getRendimiento()),
                v.getCategoria()
            };
            modelo.addRow(fila);
        }

        // Actualizamos el contador con el total real
        lblTotal.setText("Total de registros: " + lista.size());
    }

    /**
     * Esta es una clase interna (una clase dentro de otra clase)
     * que se encarga de pintar las celdas de la tabla.
     *
     * Por defecto, todas las celdas se ven iguales: fondo blanco
     * con texto negro. Pero nosotros queremos que las filas con
     * bajo rendimiento se pinten en rojo claro. Para lograrlo,
     * extendemos DefaultTableCellRenderer y le agregamos esa
     * lógica especial.
     *
     * Cada vez que la tabla necesita dibujar una celda, llama al
     * método getTableCellRendererComponent() y le pasa los datos
     * de esa celda. Nosotros decidimos qué color usar antes de
     * devolver la celda lista para mostrar.
     */
    private class TableCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            // Primero pedimos al renderer original que arme la celda
            // como siempre (con su texto, alineación, etc.)
            Component celda = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
            );

            // Si la celda no está seleccionada (cuando el usuario
            // hace clic en una fila), decidimos el color según
            // el rendimiento. Si está seleccionada, dejamos que
            // Swing use su color azul de selección.
            if (!isSelected) {
                // El rendimiento está en la columna 3 (la cuarta).
                // Lo leemos como texto porque ya está formateado
                // con dos decimales tipo "12,50".
                String rendimientoTexto = table.getValueAt(row, 3).toString();

                // Reemplazamos la coma por punto para poder
                // convertirlo a número (Java usa el punto como
                // separador decimal, pero el formato muestra coma
                // en sistemas con idioma español)
                double rendimiento = Double.parseDouble(rendimientoTexto.replace(",", "."));

                // Si el rendimiento es bajo, fondo rojo claro;
                // si no, fondo blanco normal.
                if (rendimiento < 10) {
                    celda.setBackground(COLOR_BAJO_RENDIMIENTO);
                } else {
                    celda.setBackground(Color.WHITE);
                }
            }

            return celda;
        }
    }
}