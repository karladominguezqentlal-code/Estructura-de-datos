/**
 * Clase que MODELA una lectura de sensor ambiental.
 * Agrupa varios tipos primitivos + un String (objeto) en una sola entidad.
 */
public class RegistroSensor {
    // "private" = solo se puede acceder desde esta clase (encapsulamiento)
    private final int id;              // 1..9999            -> int (entero, 4 bytes)
    private final String marcaTiempo;  // "aaaa-mm-dd hh:mm" -> String (objeto)
    private final String ubicacion;    // nombre del lugar   -> String (objeto)
    private final double temperatura;  // -50.0..60.0 °C     -> double (decimales)
    private final int humedad;         // 0..100 %           -> int
    private final char tipo;           // 'I' interior / 'E' exterior -> char
    private final boolean calibrado;   // true/false         -> boolean

    // Constructor: se ejecuta al hacer "new RegistroSensor(...)"
    public RegistroSensor(int id, String marcaTiempo, String ubicacion,
                          double temperatura, int humedad, char tipo, boolean calibrado) {
        this.id = id; // "this.id" es el atributo; "id" es el parámetro
        this.marcaTiempo = marcaTiempo;
        this.ubicacion = ubicacion;
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.tipo = tipo;
        this.calibrado = calibrado;
    }

    // Getters: permiten LEER los atributos privados
    public int getId() { return id; }
    public String getMarcaTiempo() { return marcaTiempo; }
    public String getUbicacion() { return ubicacion; }
    public double getTemperatura() { return temperatura; }
    public int getHumedad() { return humedad; }
    public char getTipo() { return tipo; }
    public boolean isCalibrado() { return calibrado; }

    @Override
    public String toString() { // cómo se imprime el objeto
        return "Sensor #" + id + " | " + marcaTiempo + " | " + ubicacion
                + " | " + temperatura + " °C | " + humedad + " % | tipo " + tipo;
    }
}
