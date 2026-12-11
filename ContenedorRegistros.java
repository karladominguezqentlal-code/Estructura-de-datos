/**
 * Clase contenedora: guarda los registros VÁLIDOS en un ARREGLO de tamaño fijo.
 */
public class ContenedorRegistros {
    private final RegistroSensor[] registros; // arreglo de objetos
    private int cantidad;                     // cuántos espacios están ocupados

    public ContenedorRegistros(int capacidad) {
        registros = new RegistroSensor[capacidad]; // se crea con espacios en null
        cantidad = 0;
    }

    /** Agrega un registro. Devuelve false si el arreglo ya está lleno. */
    public boolean agregar(RegistroSensor r) {
        if (cantidad >= registros.length) {
            return false;
        }
        registros[cantidad] = r;
        cantidad++;
        return true;
    }

    public int getCantidad() { return cantidad; }

    public RegistroSensor obtener(int i) { return registros[i]; }

    /** Promedio de temperatura. Termina siempre: el for recorre 'cantidad' elementos. */
    public double promedioTemperatura() {
        if (cantidad == 0) {
            return 0.0; // evita dividir entre cero
        }
        double suma = 0.0;
        for (int i = 0; i < cantidad; i++) {
            suma += registros[i].getTemperatura();
        }
        return suma / cantidad;
    }
}
