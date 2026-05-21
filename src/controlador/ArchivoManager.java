package controlador;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import modelo.Vehiculo;

/**
 * Esta clase se encarga de guardar y leer los vehículos en el
 * archivo de texto "vehiculos.txt".
 *
 * El archivo se guarda dentro de una carpeta llamada "data" en
 * la raíz del proyecto. Si la carpeta no existe, esta clase la
 * crea automáticamente la primera vez que se guarda algo.
 *
 * El formato que usa el archivo es: una línea por vehículo, con
 * los datos separados por punto y coma. Por ejemplo:
 *
 *   ABCD12;15000.0;1200.0;12.5
 *   XYZW99;8000.0;900.0;8.88
 *
 * Esta clase tiene tres operaciones principales:
 *   - Guardar un vehículo nuevo (sin borrar los anteriores).
 *   - Leer todos los vehículos del archivo.
 *   - Eliminar un vehículo específico por su patente.
 *
 * @author [Olga Rivas]
 */
public class ArchivoManager {

    // La ruta donde se guarda el archivo. Se define una sola vez aquí
    // para no andar repitiendo el texto "data/vehiculos.txt" en cada
    // método. Si mañana queremos cambiar el nombre o la ubicación,
    // lo cambiamos solo aquí.
    private static final String CARPETA = "data";
    private static final String RUTA_ARCHIVO = CARPETA + "/vehiculos.txt";

    /**
     * Guarda un vehículo nuevo al final del archivo, sin borrar
     * los vehículos que ya estaban guardados.
     *
     * Si la carpeta "data" no existe, la crea primero.
     *
     * Lo importante de este método es que usa el "modo append".
     * Eso significa que cada nuevo vehículo se agrega al final del
     * archivo, no reemplaza el contenido. Así los registros antiguos
     * se mantienen y solo se suman los nuevos.
     *
     * Si por alguna razón no se puede escribir en el archivo
     * (por ejemplo, el disco está lleno o no hay permisos),
     * el método devuelve false en lugar de romper el programa.
     *
     * @param vehiculo el vehículo que queremos guardar
     * @return true si se guardó bien, false si hubo algún error
     */
    public static boolean guardarVehiculo(Vehiculo vehiculo) {
        // Antes de escribir, revisamos que la carpeta exista.
        // Si no existe, la creamos.
        File carpeta = new File(CARPETA);
        if (!carpeta.exists()) {
            carpeta.mkdir();
        }

        // El "true" al final del FileWriter es lo que activa el
        // modo append (agregar al final). Si pusiéramos "false",
        // cada vez que guardáramos un vehículo se borrarían todos
        // los anteriores.
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RUTA_ARCHIVO, true))) {
            bw.write(vehiculo.aLineaArchivo());
            bw.newLine();
            return true;
        } catch (IOException e) {
            // Si llegamos aquí es porque algo salió mal con el
            // archivo (no se pudo abrir, no hay permisos, etc.)
            System.err.println("Error al escribir en archivo: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lee todos los vehículos del archivo y los devuelve como una lista.
     *
     * El proceso es:
     *   1. Abre el archivo "vehiculos.txt".
     *   2. Lee línea por línea hasta el final.
     *   3. Por cada línea, reconstruye un objeto Vehiculo.
     *   4. Devuelve la lista completa.
     *
     * Si el archivo no existe (porque es la primera vez que se
     * ejecuta el programa), devuelve una lista vacía sin error.
     *
     * Si alguna línea del archivo tiene formato dañado, esa línea
     * se ignora pero las demás se siguen leyendo. Así un dato malo
     * no rompe todo el sistema.
     *
     * @return lista con todos los vehículos del archivo
     *         (vacía si no hay datos o el archivo no existe)
     */
    public static ArrayList<Vehiculo> leerVehiculos() {
        ArrayList<Vehiculo> lista = new ArrayList<>();
        File archivo = new File(RUTA_ARCHIVO);

        // Si el archivo no existe, no hay nada que leer.
        // Devolvemos la lista vacía sin lanzar error.
        if (!archivo.exists()) {
            return lista;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(RUTA_ARCHIVO))) {
            String linea;
            // El bucle while sigue leyendo línea por línea hasta
            // que readLine() devuelva null, que significa "ya no
            // hay más líneas, llegamos al final del archivo".
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    try {
                        // Convertimos la línea de texto en un objeto Vehiculo
                        lista.add(Vehiculo.desdeLineaArchivo(linea));
                    } catch (Exception e) {
                        // Si la línea está dañada (por ejemplo, le faltan
                        // datos o tiene letras donde debería haber números),
                        // la saltamos y seguimos leyendo el resto.
                        System.err.println("Línea con formato inválido ignorada: " + linea);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer archivo: " + e.getMessage());
        }

        return lista;
    }

    /**
     * Elimina un vehículo del archivo según su patente.
     *
     * Aquí hay un detalle importante: un archivo de texto NO permite
     * borrar una línea individual. La única forma de "eliminar"
     * un registro es:
     *
     *   1. Leer todos los vehículos del archivo.
     *   2. Crear una lista nueva sin el vehículo que queremos eliminar.
     *   3. Reescribir el archivo desde cero con la lista nueva.
     *
     * En el paso 3 NO usamos modo append (no agregamos al final).
     * Esta vez sí queremos sobrescribir el archivo completo, por eso
     * el FileWriter va con "false".
     *
     * La búsqueda de la patente no distingue entre mayúsculas y
     * minúsculas, así "abcd12" coincide con "ABCD12".
     *
     * @param patente la patente del vehículo que queremos eliminar
     * @return true si se eliminó el vehículo, false si la patente
     *         no existía en el archivo o si hubo un error
     */
    public static boolean eliminarPorPatente(String patente) {
        if (patente == null || patente.trim().isEmpty()) {
            return false;
        }

        // Dejamos la patente en mayúsculas y sin espacios para
        // hacer la comparación más confiable
        String patenteBuscada = patente.trim().toUpperCase();

        // Paso 1: leer todos los vehículos actuales
        ArrayList<Vehiculo> todos = leerVehiculos();

        if (todos.isEmpty()) {
            return false; // archivo vacío, no hay nada que eliminar
        }

        // Paso 2: armar una lista nueva con los que SE QUEDAN
        // (todos menos el que queremos eliminar)
        ArrayList<Vehiculo> conservados = new ArrayList<>();
        boolean encontrado = false;

        for (int i = 0; i < todos.size(); i++) {
            Vehiculo v = todos.get(i);
            if (v.getPatente().equalsIgnoreCase(patenteBuscada)) {
                // Este es el vehículo a eliminar: NO lo agregamos
                // a la lista nueva, y marcamos que sí lo encontramos
                encontrado = true;
            } else {
                // Este vehículo NO se elimina, así que lo conservamos
                conservados.add(v);
            }
        }

        // Si nunca encontramos la patente, no hay nada que reescribir
        if (!encontrado) {
            return false;
        }

        // Paso 3: reescribir el archivo desde cero con los vehículos
        // que se conservan. El "false" en el FileWriter hace que
        // se borre todo lo anterior antes de escribir lo nuevo.
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RUTA_ARCHIVO, false))) {
            for (int i = 0; i < conservados.size(); i++) {
                bw.write(conservados.get(i).aLineaArchivo());
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error al reescribir archivo: " + e.getMessage());
            return false;
        }
    }
}
