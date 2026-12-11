/**
 * Programa principal: ejecuta los casos de prueba, valida cada línea,
 * guarda los válidos en el contenedor y muestra un resumen.
 */
public class Main {
    public static void main(String[] args) {
        // Casos de prueba: cada elemento es una línea CSV "cruda"
        String[] lineas = {
            // ----- VÁLIDOS -----
            "1,2026-12-10 08:30,Laboratorio,22.5,45,I,true",
            "2,2026-12-10 09:00,Patio,35.8,30,E,true",
            "3,2026-12-10 09:15,Bodega,-10.0,80,i,true",       // tipo en minúscula: se acepta
            "9999,2026-01-01 00:00,Azotea,60.0,100,E,true",    // límites máximos
            "1,2026-12-31 23:59,Sala,-50.0,0,I,TRUE",          // límites mínimos
            // ----- INVÁLIDOS -----
            "",                                                // línea vacía
            "5,2026-12-10 10:00,Oficina,21.0,50,I",            // faltan campos
            "6,2026-12-10 10:00,,21.0,50,I,true",              // ubicación vacía (dato faltante)
            "abc,2026-12-10 10:00,Oficina,21.0,50,I,true",     // id no numérico
            "0,2026-12-10 10:00,Oficina,21.0,50,I,true",       // id fuera de rango
            "7,10/12/2026 10:00,Oficina,21.0,50,I,true",       // formato de fecha incorrecto
            "8,2026-13-40 10:00,Oficina,21.0,50,I,true",       // mes y día imposibles
            "9,2026-12-10 10:00,Oficina,99.9,50,I,true",       // temperatura fuera de rango
            "10,2026-12-10 10:00,Oficina,calor,50,I,true",     // temperatura no numérica
            "11,2026-12-10 10:00,Oficina,21.0,150,I,true",     // humedad fuera de rango
            "12,2026-12-10 10:00,Oficina,21.0,50,X,true",      // tipo inválido
            "13,2026-12-10 10:00,Oficina,21.0,50,I,quizas",    // boolean inválido
            "14,2026-12-10 10:00,Oficina,21.0,50,I,false"      // sensor no calibrado
        };

        ContenedorRegistros contenedor = new ContenedorRegistros(lineas.length);
        int validos = 0;
        int invalidos = 0;

        System.out.println("=== VALIDADOR DE REGISTROS DE SENSORES ===\n");

        // for clásico: recorre el arreglo UNA vez (finitud garantizada)
        for (int i = 0; i < lineas.length; i++) {
            System.out.println("Caso " + (i + 1) + ": \"" + lineas[i] + "\"");
            try {
                RegistroSensor r = ValidadorRegistros.parsear(lineas[i]);
                contenedor.agregar(r);
                validos++;
                System.out.println("   VÁLIDO   -> " + r);
            } catch (RegistroInvalidoException e) {
                invalidos++;
                System.out.println("   INVÁLIDO -> " + e.getMessage());
            }
        }

        System.out.println("\n=== RESUMEN ===");
        System.out.println("Total procesados : " + lineas.length);
        System.out.println("Registros válidos : " + validos);
        System.out.println("Registros inválidos: " + invalidos);
        System.out.printf("Temperatura promedio (válidos): %.2f °C%n", contenedor.promedioTemperatura());
    }
}
