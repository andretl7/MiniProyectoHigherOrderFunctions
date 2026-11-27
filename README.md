# Mini proyecto: Higher Order Functions

## Nombre

- André Tixe

## Objetivo

Crear un motor de cifrado que reciba una función de transformación
como parámetro. Se implementan los métodos César y XOR utilizando
`map`, funciones lambda y manejo de excepciones.

## 1 — Implementación de funciones

### Función de orden superior: procesarMensaje

La función recibe un mensaje, una clave y una función de cifrado
de tipo `(Char, Int) => Char`. Utiliza `map` para transformar cada
carácter y construir un nuevo mensaje.

```scala
val mensajeCifrado = mensaje.map(caracter => fCifrado(caracter, clave))
```

La lambda recibe un carácter del mensaje y llama a la función de
cifrado seleccionada. De esta manera, `procesarMensaje` puede
utilizar César o XOR sin cambiar su implementación.

El bloque `try/catch` captura las excepciones de validación y
devuelve un mensaje que explica el error.

### Cifrado César

Este cifrado desplaza cada letra del alfabeto tantas posiciones
como indique la clave. La implementación acepta letras mayúsculas
de A a Z.

Primero se obtiene la posición de la letra restando `'A'`:

```scala
val posicionActual = caracter - 'A'
```

Así, A tiene la posición 0 y Z la posición 25. Después se suma
la clave y se aplica `% 26` para volver al inicio cuando se supera
la última posición. Si el resto es negativo, se suma 26 para
obtener una posición válida.

Finalmente, la posición se convierte nuevamente en una letra:

```scala
val caracterNuevo = ('A' + nuevaPosicion).toChar
```

Para descifrar se utiliza la misma función con la clave negativa,
retrocediendo las posiciones que se avanzaron al cifrar.

### Cifrado XOR

Este cifrado utiliza el operador `^` para aplicar XOR entre
el código ASCII del carácter y la clave.

```scala
val codigoASCII = caracter.toInt
val caracterNuevo = (codigoASCII ^ clave).toChar
```

`toInt` obtiene el código numérico del carácter y `toChar`
convierte el resultado de XOR en un carácter.

Por ejemplo, `'s'` tiene código 115. Con clave 5, `115 ^ 5`
produce 118, que corresponde a `'v'`.

La función está definida como una lambda guardada en un `val`.
Para descifrar, se aplica nuevamente XOR con la misma clave.

## 2 — Pruebas de cifrado y descifrado

### Cifrado César

Se cifra el mensaje "FUNCIONAL" con clave 3. Para recuperar
el original, se aplica César al resultado con clave -3.
También se comprueba el ejemplo "AD" con clave 1.

```scala
val rCifradoCesar = procesarMensaje("FUNCIONAL", 3, cifradoCesar)
val originalCifradoCesar = procesarMensaje(rCifradoCesar, -3, cifradoCesar)
val r2CifradoCesar = procesarMensaje("AD", 1, cifradoCesar)
```

| Operación | Entrada | Clave | Resultado |
|-----------|---------|-------|-----------|
| Cifrado | FUNCIONAL | 3 | IXQFLRQDO |
| Descifrado | IXQFLRQDO | -3 | FUNCIONAL |
| Ejemplo adicional | AD | 1 | BE |

Los resultados muestran que el desplazamiento funciona y que
la clave negativa permite recuperar el mensaje original.

### Captura de ejecución de César

![Resultados del cifrado César](img/cesar.png)

### Cifrado XOR

Se cifra "scala" con clave 5. Para recuperar el original,
se aplica nuevamente XOR con la misma clave.

```scala
val rCifradoXOR = procesarMensaje("scala", 5, cifradoXOR)
val originalCifradoXOR = procesarMensaje(rCifradoXOR, 5, cifradoXOR)
```

| Operación | Entrada | Clave | Resultado |
|-----------|---------|-------|-----------|
| Cifrado | scala | 5 | vfdid |
| Descifrado | vfdid | 5 | scala |

Se recupera el mensaje original al repetir la operación,
comprobando que XOR es su propia función inversa.

### Captura de ejecución de XOR

![Resultados del cifrado XOR](img/xor.png)

## 3 — Validaciones y manejo de errores

Se implementaron las siguientes validaciones:

- **Mensaje:** no puede ser nulo ni vacío.
- **César:** solo acepta letras mayúsculas de A a Z.
- **XOR:** solo acepta caracteres ASCII y claves entre 0 y 127.

El rango elegido para XOR mantiene el resultado dentro de ASCII.
Sin embargo, algunos resultados pueden ser caracteres de control
que no se muestran como símbolos visibles.

Cuando una validación falla, se lanza `IllegalArgumentException`.
El bloque `try/catch` de `procesarMensaje` captura el error
y devuelve su descripción:

```scala
case error: IllegalArgumentException =>
  s"Error: ${error.getMessage}"
```

Se realizaron pruebas con mensajes vacíos y nulos, un símbolo
no admitido por César, la letra `ñ` en XOR y claves fuera
del rango permitido.

| Prueba | Error detectado |
|--------|-----------------|
| Mensaje vacío | El mensaje no puede ser nulo ni vacío |
| Mensaje nulo | El mensaje no puede ser nulo ni vacío |
| César con "HOLA!" | El cifrado César solo acepta letras de A a Z |
| XOR con "niño" | Solo se aceptan caracteres ASCII: sin ñ, tildes ni emojis |
| XOR con clave 128 | La clave debe estar entre 0 y 127 |
| XOR con clave -1 | La clave debe estar entre 0 y 127 |

### Captura de errores

![Resultados de las pruebas de errores](img/errores.png)

## Preguntas de reflexión

### ¿Por qué XOR es su propia función inversa, mientras César requiere invertir el signo de la clave?

XOR cambia los bits del carácter en las posiciones donde la clave
tiene un 1. Al aplicar la misma clave otra vez, esos bits vuelven
a su estado original. Por eso `(valor ^ clave) ^ clave`
recupera el valor inicial.

En César se avanza una cantidad de posiciones en el alfabeto.
Para deshacer ese desplazamiento se debe retroceder la misma
cantidad, utilizando una clave con signo contrario.

### ¿Qué ventajas ofrece map sobre un bucle for tradicional?

`map` permite expresar directamente la transformación de cada
carácter y construir un nuevo mensaje sin modificar el original.
No es necesario manejar índices ni una variable mutable
para acumular los resultados.

Además, permite reutilizar el mismo recorrido con diferentes
funciones de cifrado, haciendo el código más claro.

### ¿Cómo ayuda el tipado estático a prevenir errores al pasar funciones como argumentos?

El parámetro `fCifrado` exige una función de tipo
`(Char, Int) => Char`: debe recibir un carácter y un entero,
y devolver un carácter.

Scala comprueba estos tipos antes de ejecutar el programa.
Si se pasa una función con tipos incompatibles, se detecta
un error de compilación. Esto evita utilizar una función
que no pueda transformar los caracteres como se espera.

## Código fuente e instrucciones de ejecución
La implementación completa y las pruebas están disponibles en
[MiniProyecto.scala](MiniProyecto.scala).

1. Abrir el archivo en IntelliJ IDEA.
2. Ejecutar el archivo scala.
3. Revisar los resultados de cifrado, descifrado y las pruebas de errores.
