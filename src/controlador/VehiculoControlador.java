package controlador;

import java.util.ArrayList;
import modelo.Vehiculo;

/**
 * Esta clase es la "coordinadora" del sistema. Es el puente entre
 * las ventanas que ve el usuario y la lógica que hace el trabajo
 * por detrás (validar, guardar, leer, calcular).
 *
 * La idea es que las ventanas Swing solo tengan que hablar con
 * esta clase, y no con el archivo, ni con el validador, ni con
 * el calculador de estadísticas directamente. Esto hace que el
 * código sea más ordenado y más fácil de cambiar después.
 *
 * Por ejemplo, si la ventana de registro quiere guardar un
 * vehículo, simplemente llama a "registrar()" sin preocuparse
 * por cómo se valida ni cómo se escribe en el archivo. Esta
 * clase se encarga de coordinar todos esos pasos.
 *
 * @author [Olga Rivas]
 */
public class VehiculoControlador {

    /**
     * Registra un nuevo vehículo en el sistema.
     *
     * Recibe los tres datos como texto (porque vienen directo
     * desde los campos de texto de la ventana) y se encarga de:
     *   1. Convertir los textos a números, validando que sean correctos.
     *   2. Verificar que la patente y los números cumplan las reglas.
     *   3. Crear el objeto Vehiculo (que calcula su rendimiento solo).
     *   4. Pedir al ArchivoManager que lo guarde en el archivo.
     *
     * Si cualquier paso falla, devuelve null para que la ventana
     * sepa que el registro no se hizo y muestre un mensaje de error.
     *
     * @param patente     patente del vehículo (texto del formulario)
     * @param kmTexto     kilómetros como texto (vienen del JTextField)
     * @param litrosTexto litros como texto (vienen del JTextField)
     * @return el vehículo creado si todo salió bien, o null si los
     *         datos son inválidos o no se pudo guardar
     */
    public static Vehiculo registrar(String patente, String kmTexto, String litrosTexto) {
        // Paso 1: convertir los textos a números.
        // Si alguno no se puede convertir, devuelve -1.
        double km = Validador.parsearDoublePositivo(kmTexto);
        double litros = Validador.parsearDoublePositivo(litrosTexto);

        // Paso 2: validar todos los datos juntos.
        // Si km o litros valieran -1, esta validación los detecta
        // porque pide que ambos sean mayores a 0.
        if (!Validador.datosVehiculoValidos(patente, km, litros)) {
            return null;
        }

        // Paso 3: crear el vehículo. Le pasamos la patente en
        // mayúsculas para que todas las patentes se guarden con
        // el mismo formato (así "abcd12" y "ABCD12" se vuelven iguales).
        Vehiculo nuevo = new Vehiculo(patente.trim().toUpperCase(), km, litros);

        // Paso 4: guardar en el archivo
        boolean guardado = ArchivoManager.guardarVehiculo(nuevo);

        if (guardado) {
            return nuevo;
        }
        return null;
    }

    /**
     * Devuelve la lista completa de vehículos registrados en el
     * sistema, leyéndolos directamente del archivo.
     *
     * Este método lo usan las ventanas que necesitan mostrar
     * todos los vehículos (como la ventana de listado o la
     * de eliminar para llenar el combo de patentes).
     *
     * @return lista con todos los vehículos del archivo
     *         (vacía si no hay datos)
     */
    public static ArrayList<Vehiculo> obtenerTodos() {
        return ArchivoManager.leerVehiculos();
    }

    /**
     * Calcula y devuelve las estadísticas de rendimiento de todos
     * los vehículos: promedio, mínimo, máximo y cantidad total.
     *
     * Internamente lee la lista del archivo y le pide al
     * EstadisticasCalculator que haga los cálculos.
     *
     * @return objeto Estadisticas con los valores calculados,
     *         o null si no hay vehículos en el archivo
     */
    public static EstadisticasCalculator.Estadisticas obtenerEstadisticas() {
        ArrayList<Vehiculo> lista = ArchivoManager.leerVehiculos();
        return EstadisticasCalculator.calcular(lista);
    }

    /**
     * Devuelve solo los vehículos con bajo rendimiento, es decir,
     * los que rinden menos de 10 km/L.
     *
     * Este método lo usa la ventana de bajo rendimiento para
     * mostrar la tabla filtrada.
     *
     * @return lista solo con los vehículos de bajo rendimiento
     */
    public static ArrayList<Vehiculo> obtenerBajoRendimiento() {
        ArrayList<Vehiculo> lista = ArchivoManager.leerVehiculos();
        return EstadisticasCalculator.filtrarBajoRendimiento(lista);
    }

    /**
     * Elimina un vehículo del sistema según su patente.
     *
     * Antes de eliminar, valida que la patente tenga un formato
     * razonable. Si la patente es inválida, no toca el archivo.
     *
     * @param patente la patente del vehículo a eliminar
     * @return true si se eliminó, false si la patente no existía
     *         o si hubo algún error
     */
    public static boolean eliminar(String patente) {
        // Validamos primero la patente, antes de tocar el archivo
        if (!Validador.esPatenteValida(patente)) {
            return false;
        }
        return ArchivoManager.eliminarPorPatente(patente);
    }
}