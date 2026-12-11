# Validador de registros y modelado de entidades (Java)

Programa en Java que lee registros de **sensores ambientales** (en formato texto/CSV), los **valida** y los guarda en una estructura de datos básica (arreglo). Contrasta el uso de **tipos primitivos** (`int`, `double`, `boolean`, `char`) con **clases/objetos** (`RegistroSensor`, `String`) y con **arreglos**.

## Estructura del proyecto

```
src/
├── Main.java                       # Ejecuta los casos de prueba y muestra resultados
├── RegistroSensor.java             # Entidad: una lectura de sensor (primitivos + String)
├── ValidadorRegistros.java         # Convierte texto en RegistroSensor y aplica reglas
├── ContenedorRegistros.java        # Arreglo que guarda los registros válidos
└── RegistroInvalidoException.java  # Excepción propia para registros inválidos
```

## Formato de cada registro

`id,marcaTiempo,ubicacion,temperatura,humedad,tipo,calibrado`

Ejemplo: `1,2026-12-10 08:30,Laboratorio,22.5,45,I,true`

## Reglas de validación

| Campo | Tipo Java | Regla |
|---|---|---|
| id | `int` | Entero entre 1 y 9999 |
| marcaTiempo | `String` | Formato `aaaa-mm-dd hh:mm`, mes 1-12, día 1-31, hora 0-23, minuto 0-59 |
| ubicacion | `String` | No vacía |
| temperatura | `double` | Número entre -50.0 y 60.0 (°C) |
| humedad | `int` | Entero entre 0 y 100 (%) |
| tipo | `char` | `'I'` (interior) o `'E'` (exterior); acepta minúscula |
| calibrado | `boolean` | `true` o `false`; solo se aceptan sensores calibrados (`true`) |

Además: línea vacía/nula, cantidad incorrecta de campos y campos vacíos (datos faltantes) se rechazan.

## Flujo del programa

1. `Main` define un arreglo de líneas de texto (casos de prueba válidos e inválidos).
2. Crea un `ContenedorRegistros` (arreglo de tamaño fijo).
3. Recorre cada línea con un `for`.
4. Llama a `ValidadorRegistros.parsear(linea)`.
5. Si la línea es válida, se obtiene un `RegistroSensor` y se agrega al contenedor.
6. Si no, se lanza `RegistroInvalidoException` con el motivo y `Main` lo muestra.
7. Al final se imprime el resumen: total, válidos, inválidos y temperatura promedio de los válidos.

## Descripción de los pasos de `parsear`

1. Verifica que la línea no sea nula ni vacía.
2. Separa por comas y verifica que haya exactamente 7 campos.
3. Verifica que ningún campo esté vacío (datos faltantes).
4. Convierte y valida `id` (`int`, rango).
5. Valida formato y valores de `marcaTiempo`.
6. Convierte y valida `temperatura` (`double`, rango, rechaza `NaN`).
7. Convierte y valida `humedad` (`int`, rango).
8. Valida `tipo` (`char`, solo `I`/`E`).
9. Valida `calibrado` (`boolean`, solo `true`/`false` y debe ser `true`).
10. Construye y devuelve el `RegistroSensor`.

## Propiedades de los algoritmos

- **Precisión/definición:** cada paso es una comprobación concreta y sin ambigüedad.
- **Finitud:** solo se usan ciclos `for` sobre arreglos de tamaño fijo, sin recursión ni `while` indefinidos; siempre terminan.
- **Entrada/salida especificada:** `parsear` recibe un `String` y devuelve un `RegistroSensor` válido o lanza `RegistroInvalidoException`. `promedioTemperatura` no recibe parámetros y devuelve un `double` (0.0 si no hay datos).

## Tabla comparativa de memoria y rango

| Tipo | Tamaño | Rango / precisión | Uso en el proyecto | Justificación |
|---|---|---|---|---|
| `int` | 4 bytes | -2,147,483,648 a 2,147,483,647 | `id`, `humedad` | Son enteros pequeños; `int` es el entero estándar. (`short` o `byte` ahorrarían memoria, pero son menos cómodos de usar) |
| `double` | 8 bytes | ±1.7×10³⁰⁸, ~15-16 dígitos decimales | `temperatura` | Necesita decimales; `double` tiene más precisión que `float` (4 bytes, ~7 dígitos) |
| `char` | 2 bytes | 0 a 65,535 (un carácter Unicode) | `tipo` | Un solo símbolo ('I' o 'E') |
| `boolean` | 1 bit lógico (la JVM suele usar 1 byte) | `true` / `false` | `calibrado` | Solo dos estados |
| `String` (objeto) | 16-24 bytes de cabecera + 1 byte por carácter (aprox.) | Texto de longitud variable | `marcaTiempo`, `ubicacion` | Texto, no cabe en un primitivo |
| `RegistroSensor` (objeto) | Cabecera del objeto + suma de sus campos + referencias | Agrupa los 7 atributos | Una lectura completa | Un objeto reúne datos relacionados en una sola entidad |
| `RegistroSensor[]` (arreglo) | 4 u 8 bytes por referencia + cabecera | Tamaño fijo al crearse | `ContenedorRegistros` | Estructura básica para agrupar registros |

**Primitivos vs objetos:** un primitivo guarda el valor directamente (rápido y ligero). Un objeto vive en el *heap* y se accede por una referencia; permite agrupar datos y definir comportamiento (métodos), pero ocupa más memoria.

## Cómo ejecutar

Requisitos: JDK 8 o superior (`javac -version` para comprobarlo).

```bash
git clone <URL-DE-TU-REPOSITORIO>
cd <carpeta-del-repositorio>
javac -d out src/*.java
java -cp out Main
```

(En Windows funciona igual en CMD o PowerShell. Si `src/*.java` falla, escribe los 5 archivos separados por espacio.)

## Resultados esperados

Se procesan 18 casos: **5 válidos y 13 inválidos**. La salida es:

```
=== VALIDADOR DE REGISTROS DE SENSORES ===

Caso 1: "1,2026-12-10 08:30,Laboratorio,22.5,45,I,true"
   VÁLIDO   -> Sensor #1 | 2026-12-10 08:30 | Laboratorio | 22.5 °C | 45 % | tipo I
Caso 2: "2,2026-12-10 09:00,Patio,35.8,30,E,true"
   VÁLIDO   -> Sensor #2 | 2026-12-10 09:00 | Patio | 35.8 °C | 30 % | tipo E
Caso 3: "3,2026-12-10 09:15,Bodega,-10.0,80,i,true"
   VÁLIDO   -> Sensor #3 | 2026-12-10 09:15 | Bodega | -10.0 °C | 80 % | tipo I
Caso 4: "9999,2026-01-01 00:00,Azotea,60.0,100,E,true"
   VÁLIDO   -> Sensor #9999 | 2026-01-01 00:00 | Azotea | 60.0 °C | 100 % | tipo E
Caso 5: "1,2026-12-31 23:59,Sala,-50.0,0,I,TRUE"
   VÁLIDO   -> Sensor #1 | 2026-12-31 23:59 | Sala | -50.0 °C | 0 % | tipo I
Caso 6: ""
   INVÁLIDO -> Línea vacía o nula
Caso 7: "5,2026-12-10 10:00,Oficina,21.0,50,I"
   INVÁLIDO -> Se esperaban 7 campos y llegaron 6
Caso 8: "6,2026-12-10 10:00,,21.0,50,I,true"
   INVÁLIDO -> Dato faltante: ubicacion
Caso 9: "abc,2026-12-10 10:00,Oficina,21.0,50,I,true"
   INVÁLIDO -> id no es un entero: 'abc'
Caso 10: "0,2026-12-10 10:00,Oficina,21.0,50,I,true"
   INVÁLIDO -> id fuera de rango (1..9999): 0
Caso 11: "7,10/12/2026 10:00,Oficina,21.0,50,I,true"
   INVÁLIDO -> marcaTiempo con formato inválido (aaaa-mm-dd hh:mm): '10/12/2026 10:00'
Caso 12: "8,2026-13-40 10:00,Oficina,21.0,50,I,true"
   INVÁLIDO -> marcaTiempo con valores fuera de rango: '2026-13-40 10:00'
Caso 13: "9,2026-12-10 10:00,Oficina,99.9,50,I,true"
   INVÁLIDO -> temperatura fuera de rango (-50.0..60.0): 99.9
Caso 14: "10,2026-12-10 10:00,Oficina,calor,50,I,true"
   INVÁLIDO -> temperatura no es un número: 'calor'
Caso 15: "11,2026-12-10 10:00,Oficina,21.0,150,I,true"
   INVÁLIDO -> humedad fuera de rango (0..100): 150
Caso 16: "12,2026-12-10 10:00,Oficina,21.0,50,X,true"
   INVÁLIDO -> tipo debe ser 'I' o 'E': 'X'
Caso 17: "13,2026-12-10 10:00,Oficina,21.0,50,I,quizas"
   INVÁLIDO -> calibrado debe ser true/false: 'quizas'
Caso 18: "14,2026-12-10 10:00,Oficina,21.0,50,I,false"
   INVÁLIDO -> El sensor no está calibrado

=== RESUMEN ===
Total procesados : 18
Registros válidos : 5
Registros inválidos: 13
Temperatura promedio (válidos): 11.66 °C
```

> Nota: el separador decimal de `printf` depende de la configuración regional (en algunos equipos saldrá `11,66`).

## Casos de prueba

| # | Entrada | Tipo | Resultado esperado |
|---|---|---|---|
| 1-3 | Registros normales | Válido | Se acepta (el 3 usa `i` minúscula) |
| 4 | Límites máximos (id 9999, 60.0, 100) | Válido | Se acepta |
| 5 | Límites mínimos (-50.0, 0, `TRUE`) | Válido | Se acepta |
| 6 | Línea vacía | Inválido | Línea vacía o nula |
| 7 | Faltan campos | Inválido | Cantidad de campos incorrecta |
| 8 | Ubicación vacía | Inválido | Dato faltante |
| 9 | id = `abc` | Inválido | No es entero |
| 10 | id = 0 | Inválido | Fuera de rango |
| 11 | Fecha `10/12/2026 10:00` | Inválido | Formato incorrecto |
| 12 | Fecha `2026-13-40 10:00` | Inválido | Valores imposibles |
| 13 | Temperatura 99.9 | Inválido | Fuera de rango |
| 14 | Temperatura `calor` | Inválido | No es número |
| 15 | Humedad 150 | Inválido | Fuera de rango |
| 16 | Tipo `X` | Inválido | Tipo no permitido |
| 17 | calibrado `quizas` | Inválido | No es boolean |
| 18 | calibrado `false` | Inválido | Sensor no calibrado |
