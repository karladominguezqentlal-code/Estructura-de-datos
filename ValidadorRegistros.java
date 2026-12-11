/**
 * Convierte una línea de texto CSV en un RegistroSensor y aplica las reglas de validación.
 * Formato: id,marcaTiempo,ubicacion,temperatura,humedad,tipo,calibrado
 *
 * PROPIEDADES DEL ALGORITMO (parsear):
 *  - Precisión: cada paso es una verificación concreta (sin ambigüedad).
 *  - Finitud: solo usa for sobre un arreglo de tamaño fijo (7) y sin recursión: siempre termina.
 *  - Entrada/Salida: ENTRADA = String; SALIDA = RegistroSensor válido o RegistroInvalidoException.
 */
public class ValidadorRegistros {

    // Constantes (static final) = límites de las reglas, definidos en un solo lugar
    public static final int CAMPOS_ESPERADOS = 7;
    public static final int ID_MIN = 1, ID_MAX = 9999;
    public static final double TEMP_MIN = -50.0, TEMP_MAX = 60.0;
    public static final int HUM_MIN = 0, HUM_MAX = 100;

    private static final String[] NOMBRES_CAMPOS = {
        "id", "marcaTiempo", "ubicacion", "temperatura", "humedad", "tipo", "calibrado"
    };

    public static RegistroSensor parsear(String linea) throws RegistroInvalidoException {
        // 1) Línea nula o vacía
        if (linea == null || linea.trim().isEmpty()) {
            throw new RegistroInvalidoException("Línea vacía o nula");
        }

        // 2) Separar por comas. El -1 conserva campos vacíos al final ("a,,")
        String[] c = linea.split(",", -1);
        if (c.length != CAMPOS_ESPERADOS) {
            throw new RegistroInvalidoException(
                "Se esperaban " + CAMPOS_ESPERADOS + " campos y llegaron " + c.length);
        }

        // 3) Datos faltantes: ningún campo puede venir vacío
        for (int i = 0; i < c.length; i++) {
            c[i] = c[i].trim(); // quita espacios al inicio y final
            if (c[i].isEmpty()) {
                throw new RegistroInvalidoException("Dato faltante: " + NOMBRES_CAMPOS[i]);
            }
        }

        // 4) id (int) + rango
        int id;
        try {
            id = Integer.parseInt(c[0]); // lanza NumberFormatException si no es entero
        } catch (NumberFormatException e) {
            throw new RegistroInvalidoException("id no es un entero: '" + c[0] + "'");
        }
        if (id < ID_MIN || id > ID_MAX) {
            throw new RegistroInvalidoException("id fuera de rango (" + ID_MIN + ".." + ID_MAX + "): " + id);
        }

        // 5) Formato de la marca de tiempo
        validarMarcaTiempo(c[1]);

        // 6) ubicación: ya sabemos que no está vacía (paso 3)
        String ubicacion = c[2];

        // 7) temperatura (double) + rango
        double temp;
        try {
            temp = Double.parseDouble(c[3]);
        } catch (NumberFormatException e) {
            throw new RegistroInvalidoException("temperatura no es un número: '" + c[3] + "'");
        }
        // Escrito con "!" para que NaN (no es un número) también sea rechazado
        if (!(temp >= TEMP_MIN && temp <= TEMP_MAX)) {
            throw new RegistroInvalidoException(
                "temperatura fuera de rango (" + TEMP_MIN + ".." + TEMP_MAX + "): " + temp);
        }

        // 8) humedad (int) + rango
        int hum;
        try {
            hum = Integer.parseInt(c[4]);
        } catch (NumberFormatException e) {
            throw new RegistroInvalidoException("humedad no es un entero: '" + c[4] + "'");
        }
        if (hum < HUM_MIN || hum > HUM_MAX) {
            throw new RegistroInvalidoException("humedad fuera de rango (0..100): " + hum);
        }

        // 9) tipo (char): un solo carácter, 'I' o 'E'
        if (c[5].length() != 1) {
            throw new RegistroInvalidoException("tipo debe ser 1 carácter: '" + c[5] + "'");
        }
        char tipo = Character.toUpperCase(c[5].charAt(0));
        if (tipo != 'I' && tipo != 'E') {
            throw new RegistroInvalidoException("tipo debe ser 'I' o 'E': '" + tipo + "'");
        }

        // 10) calibrado (boolean): solo "true" o "false"
        // (Boolean.parseBoolean acepta cualquier texto, por eso lo comprobamos nosotros)
        boolean calibrado;
        if (c[6].equalsIgnoreCase("true")) {
            calibrado = true;
        } else if (c[6].equalsIgnoreCase("false")) {
            calibrado = false;
        } else {
            throw new RegistroInvalidoException("calibrado debe ser true/false: '" + c[6] + "'");
        }
        if (!calibrado) {
            throw new RegistroInvalidoException("El sensor no está calibrado");
        }

        // Si llegó aquí, todo es válido: se construye el objeto
        return new RegistroSensor(id, c[1], ubicacion, temp, hum, tipo, calibrado);
    }

    /** Verifica el formato "aaaa-mm-dd hh:mm" y que mes/día/hora/minuto sean razonables. */
    private static void validarMarcaTiempo(String t) throws RegistroInvalidoException {
        // \\d{4} = 4 dígitos, etc. matches() exige que TODO el texto cumpla el patrón
        if (!t.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) {
            throw new RegistroInvalidoException("marcaTiempo con formato inválido (aaaa-mm-dd hh:mm): '" + t + "'");
        }
        int mes = Integer.parseInt(t.substring(5, 7));
        int dia = Integer.parseInt(t.substring(8, 10));
        int hora = Integer.parseInt(t.substring(11, 13));
        int min = Integer.parseInt(t.substring(14, 16));
        if (mes < 1 || mes > 12 || dia < 1 || dia > 31 || hora > 23 || min > 59) {
            throw new RegistroInvalidoException("marcaTiempo con valores fuera de rango: '" + t + "'");
        }
    }
}
