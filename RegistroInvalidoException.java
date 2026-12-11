/**
 * Excepción propia: se lanza cuando un registro no cumple las reglas de validación.
 * "extends Exception" = es una excepción verificada (el compilador obliga a manejarla).
 */
public class RegistroInvalidoException extends Exception {
    public RegistroInvalidoException(String mensaje) {
        super(mensaje); // guarda el mensaje de error en la clase padre
    }
}
