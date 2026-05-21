package modelo;

/**
 * Esta clase representa un vehículo en el sistema.
 *
 * Cada vehículo guarda 4 datos:
 *   - patente: el código único que identifica al vehículo.
 *   - kilometros: la cantidad de kilómetros que el vehículo
 *                 recorre con la bencina cargada.
 *   - litros: la cantidad de bencina que se cargó al vehículo.
 *   - rendimiento: cuántos kilómetros puede recorrer el vehículo
 *                  por cada litro de bencina.
 *
 * Los primeros tres datos los ingresa el usuario en el formulario
 * de registro. El rendimiento se calcula solo dividiendo los
 * kilómetros por los litros, y sirve para saber qué tan eficiente
 * es el vehículo: mientras más alto, mejor.
 *
 * @author [Olga Rivas]
 */
public class Vehiculo {

    // Los 4 datos que componen un vehículo.
    // Son "private" porque solo se pueden leer/cambiar desde dentro
    // de esta misma clase, así nadie los modifica por error desde fuera.
    private final String patente;
    private final double kilometros;
    private final double litros;
    private final double rendimiento;

    /**
     * Crea un nuevo vehículo con los datos que ingresa el usuario.
     *
     * Recibe la patente, los kilómetros y los litros, y calcula
     * automáticamente el rendimiento.
     *
     * @param patente    código único del vehículo (ejemplo: "ABCD12")
     * @param kilometros kilómetros que recorrió el vehículo
     * @param litros     litros de bencina que se cargaron
     */
    public Vehiculo(String patente, double kilometros, double litros) {
        this.patente = patente;
        this.kilometros = kilometros;
        this.litros = litros;
        // El rendimiento no lo ingresa el usuario, se calcula solo
        this.rendimiento = calcularRendimiento();
    }

    /**
     * Calcula el rendimiento dividiendo kilómetros por litros.
     *
     * Si por alguna razón los litros son 0, devuelve 0 para evitar
     * que el programa se rompa al dividir entre cero.
     *
     * @return el rendimiento en km/L
     */
    private double calcularRendimiento() {
        if (litros > 0) {
            return kilometros / litros;
        }
        return 0;
    }

    /**
     * Devuelve una categoría que dice qué tan eficiente es el vehículo.
     *
     * La clasificación está basada en rendimientos reales de autos en Chile:
     *   - Excelente: rinde 15 km/L o más (autos pequeños modernos)
     *   - Bueno:     rinde entre 12 y 15 km/L (autos medianos)
     *   - Regular:   rinde entre 10 y 12 km/L (SUV livianos)
     *   - Bajo:      rinde menos de 10 km/L (vehículos poco eficientes)
     *
     * @return texto con la categoría que le corresponde al vehículo
     */
    public String getCategoria() {
        if (rendimiento >= 15) {
            return "Excelente";
        } else if (rendimiento >= 12 && rendimiento < 15) {
            return "Bueno";
        } else if (rendimiento >= 10 && rendimiento < 12) {
            return "Regular";
        } else {
            return "Bajo";
        }
    }

    /**
     * Convierte el vehículo en una línea de texto para guardar
     * en el archivo "vehiculos.txt".
     *
     * El formato usa punto y coma como separador, por ejemplo:
     *   ABCD12;15000.0;1200.0;12.5
     *
     * @return el vehículo en formato de texto, listo para guardar
     */
    public String aLineaArchivo() {
        return patente + ";" + kilometros + ";" + litros + ";" + rendimiento;
    }

    /**
     * Hace lo contrario que aLineaArchivo: toma una línea de texto
     * leída del archivo y la convierte de vuelta en un objeto Vehiculo.
     *
     * Ejemplo: si recibe "ABCD12;15000.0;1200.0;12.5", devuelve un
     * Vehiculo con esos datos.
     *
     * @param linea la línea de texto leída del archivo
     * @return un nuevo Vehiculo construido con los datos de la línea
     */
    public static Vehiculo desdeLineaArchivo(String linea) {
        // Separamos la línea por el ";" para obtener los 4 datos
        String[] partes = linea.split(";");
        return new Vehiculo(
            partes[0],
            Double.parseDouble(partes[1]),
            Double.parseDouble(partes[2])
        );
    }

    /**
     * Devuelve los datos del vehículo como una frase legible.
     * Se usa cuando queremos mostrar el vehículo en pantalla
     * o imprimirlo en consola para verificar.
     *
     * @return texto con todos los datos del vehículo
     */
    @Override
    public String toString() {
        return String.format(
            "Patente: %s | Km: %.1f | Litros: %.2f | Rendimiento: %.2f km/L",
            patente, kilometros, litros, rendimiento
        );
    }

    // ---------- Métodos para leer los datos desde otras clases ----------
    // Como los datos son "private", necesitamos estos métodos llamados
    // "getters" para que las ventanas puedan acceder a ellos.

    public String getPatente() {
        return patente;
    }

    public double getKilometros() {
        return kilometros;
    }

    public double getLitros() {
        return litros;
    }

    public double getRendimiento() {
        return rendimiento;
    }
}
