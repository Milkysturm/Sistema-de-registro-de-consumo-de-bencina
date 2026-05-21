package controlador;

import java.util.ArrayList;
import modelo.Vehiculo;

/**
 * Esta clase se encarga de hacer los cálculos matemáticos
 * sobre la lista de vehículos del sistema.
 *
 * Calcula tres cosas:
 *   - El promedio de rendimiento de todos los vehículos.
 *   - El rendimiento mínimo.
 *   - El rendimiento máximo
 *
 * Y también puede filtrar los vehículos con bajo rendimiento
 * (los que rinden menos de 10 km/L), que es lo que se muestra
 * en la ventana de bajo rendimiento.
 *
 * Una característica importante: los tres valores estadísticos
 * (promedio, mínimo y máximo) se calculan recorriendo la lista
 * UNA SOLA VEZ. Esto es más eficiente que recorrerla tres veces
 * por separado, sobre todo si hubiera muchos vehículos.
 *
 * @author [Olga Rivas]
 */
public class EstadisticasCalculator {

    /**
     * Esta es una clase pequeña que sirve solo como "envoltorio"
     * para guardar los tres valores estadísticos juntos.
     *
     * Existe porque en Java un método solo puede devolver UN dato.
     * Como nosotros necesitamos devolver tres (promedio, mínimo y
     * máximo) más la cantidad, los empaquetamos todos en este objeto
     * y así los devolvemos como uno solo.
     */
    public static class Estadisticas {
        public double promedio;
        public double minimo;
        public double maximo;
        public int cantidad;

        public Estadisticas(double promedio, double minimo, double maximo, int cantidad) {
            this.promedio = promedio;
            this.minimo = minimo;
            this.maximo = maximo;
            this.cantidad = cantidad;
        }
    }

    /**
     * Calcula el promedio, mínimo y máximo de rendimiento de
     * todos los vehículos de la lista.
     *
     * Lo hace en un solo recorrido: mientras va sumando para el
     * promedio, también va revisando si encuentra un nuevo mínimo
     * o un nuevo máximo. Así no tenemos que recorrer la lista
     * tres veces por separado.
     *
     * Si la lista viene vacía o nula, devuelve null para avisar
     * que no se pudieron calcular las estadísticas.
     *
     * @param lista la lista de vehículos sobre la cual calcular
     * @return un objeto Estadisticas con los tres valores, o null
     *         si la lista está vacía
     */
    public static Estadisticas calcular(ArrayList<Vehiculo> lista) {
        if (lista == null || lista.isEmpty()) {
            return null;
        }

        // Empezamos con el rendimiento del primer vehículo como
        // mínimo y máximo provisional. Después, si encontramos
        // valores menores o mayores, los vamos actualizando.
        double suma = 0;
        double minimo = lista.get(0).getRendimiento();
        double maximo = lista.get(0).getRendimiento();

        // Un solo recorrido para calcular las tres cosas a la vez
        for (int i = 0; i < lista.size(); i++) {
            double r = lista.get(i).getRendimiento();
            suma += r;  // sumamos para calcular el promedio después

            // ¿Este vehículo rinde menos que el mínimo actual?
            if (r < minimo) {
                minimo = r;
            }
            // ¿Este vehículo rinde más que el máximo actual?
            if (r > maximo) {
                maximo = r;
            }
        }

        // El promedio se calcula al final dividiendo la suma total
        // por la cantidad de vehículos
        double promedio = suma / lista.size();
        return new Estadisticas(promedio, minimo, maximo, lista.size());
    }

    /**
     * Devuelve solo los vehículos con rendimiento menor a 10 km/L.
     *
     * Recorre la lista completa y arma una lista nueva donde
     * solo agrega los vehículos que cumplen la condición de
     * "bajo rendimiento". Los demás los deja afuera.
     *
     * Si la lista original viene vacía, devuelve una lista vacía
     * (sin errores).
     *
     * @param lista la lista completa de vehículos
     * @return una lista nueva solo con los vehículos de bajo rendimiento
     */
    public static ArrayList<Vehiculo> filtrarBajoRendimiento(ArrayList<Vehiculo> lista) {
        ArrayList<Vehiculo> bajoRendimiento = new ArrayList<>();

        if (lista == null || lista.isEmpty()) {
            return bajoRendimiento;
        }

        // Recorremos cada vehículo y revisamos su rendimiento.
        // Si rinde menos de 10 km/L, lo agregamos a la nueva lista.
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getRendimiento() < 10) {
                bajoRendimiento.add(lista.get(i));
            }
        }

        return bajoRendimiento;
    }
}
