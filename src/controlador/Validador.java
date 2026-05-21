package controlador;

/**
 * Esta clase se encarga de revisar que los datos que ingresa
 * el usuario sean válidos antes de aceptarlos en el sistema.
 *
 * Por ejemplo, si el usuario escribe "abc" cuando se le pide
 * un número, esta clase detecta el error y avisa que no sirve.
 * Lo mismo pasa si escribe un número negativo o deja un campo vacío.
 *
 * Tener todas las validaciones en un solo lugar hace que el
 * código sea más fácil de mantener: si mañana queremos cambiar
 * una regla (por ejemplo, aceptar patentes de 6 caracteres en vez
 * de 10), lo cambiamos solo aquí y no en cada ventana.
 *
 * @author [Olga Rivas]
 */
public class Validador {

    /**
     * Revisa si una patente es válida.
     *
     * Una patente se considera válida si:
     *   - No es nula (existe).
     *   - No está vacía después de quitarle los espacios.
     *   - Tiene como máximo 10 caracteres.
     *
     * @param patente la patente que se quiere revisar
     * @return true si la patente es válida, false si no lo es
     */
    public static boolean esPatenteValida(String patente) {
        if (patente == null) {
            return false;
        }
        // Quitamos los espacios al inicio y al final para que
        // patentes como "  ABCD12  " se acepten igual que "ABCD12"
        String p = patente.trim();
        return !p.isEmpty() && p.length() <= 10;
    }

    /**
     * Convierte un texto en un número decimal positivo.
     *
     * Esto sirve cuando el usuario escribe los kilómetros o los litros
     * en el formulario: el usuario los escribe como texto, pero
     * nosotros los necesitamos como número para hacer cálculos.
     *
     * Si todo sale bien, devuelve el número convertido.
     * Si algo sale mal, devuelve -1 como una "señal de alarma".
     *
     * Usamos -1 porque es un número imposible en este sistema:
     * no existen kilómetros ni litros negativos. Entonces, cuando
     * otro método después pregunte "¿este número es mayor a 0?",
     * el -1 va a quedar afuera automáticamente, y así sabemos que
     * el dato no era válido.
     *
     * Ejemplos:
     *   - "1500"   devuelve  1500.0  (válido)
     *   - "abc"    devuelve  -1      (no es un número)
     *   - "-100"   devuelve  -1      (es negativo)
     *   - ""       devuelve  -1      (está vacío)
     *
     * @param texto el texto que escribió el usuario
     * @return el número convertido si es válido, o -1 si no lo es
     */
    public static double parsearDoublePositivo(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return -1;
        }
        try {
            // Double.parseDouble convierte texto a número.
            // Si el texto no es un número válido, lanza una excepción
            // que atrapamos en el "catch" de más abajo.
            double valor = Double.parseDouble(texto.trim());
            if (valor > 0) {
                return valor;
            }
            return -1;
        } catch (NumberFormatException e) {
            // Si llegamos aquí es porque el texto no era un número
            // (por ejemplo, el usuario escribió "abc")
            return -1;
        }
    }

    /**
     * Revisa si los tres datos de un vehículo son válidos al mismo tiempo.
     *
     * Para que un vehículo se pueda registrar tienen que cumplirse
     * todas estas condiciones: la patente debe ser válida, los
     * kilómetros deben ser mayores a 0, y los litros también.
     *
     * Si cualquiera de las tres falla, el vehículo no se registra.
     *
     * @param patente patente del vehículo
     * @param km      kilómetros recorridos
     * @param litros  litros cargados
     * @return true solo si los tres datos son válidos
     */
    public static boolean datosVehiculoValidos(String patente, double km, double litros) {
        // Esta línea es una "expresión booleana compuesta":
        // junta tres condiciones con && (que significa "Y")
        return esPatenteValida(patente) && km > 0 && litros > 0;
    }
}
