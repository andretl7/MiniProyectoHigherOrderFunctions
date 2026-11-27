def procesarMensaje(mensaje: String, clave: Int, fCifrado: (Char, Int) => Char): String = {
  try {
    if (mensaje == null || mensaje.isEmpty) {
      throw new IllegalArgumentException("El mensaje no puede ser nulo ni vacío")
    }

    val mensajeCifrado = mensaje.map(caracter => fCifrado(caracter, clave))
    mensajeCifrado

  } catch {
    case error: IllegalArgumentException =>
      s"Error: ${error.getMessage}"
  }
}

val cifradoCesar = (caracter: Char, clave: Int) => {
  if (caracter < 'A' || caracter > 'Z') {
    throw new IllegalArgumentException(
      "El cifrado César solo acepta letras de A a Z"
    )
  } //Validamos que la letra este entre A y Z

  val posicionActual = caracter - 'A' //Obtenemos la posicion restando caracteres

  val nuevaPosicion =
    if ((posicionActual + clave) % 26 < 0)
      ((posicionActual + clave) % 26) + 26 //Si es negativo le suma 26
    else
      (posicionActual + clave) % 26 //Sumamos cuantas posiciones me pida

  val caracterNuevo = ('A' + nuevaPosicion).toChar
  caracterNuevo
}

val cifradoXOR = (caracter: Char, clave: Int) => {
  //Validamos que el carácter pertenezca a ASCII
  if (caracter.toInt > 127) {
    throw new IllegalArgumentException(
      "Solo se aceptan caracteres ASCII: sin ñ, tildes ni emojis"
    )
  }

  //Validamos que la clave permita mantener el resultado dentro de ASCII
  if (clave < 0 || clave > 127) {
    throw new IllegalArgumentException(
      "La clave debe estar entre 0 y 127"
    )
  }

  val codigoASCII = caracter.toInt //Obtenemos su código ASCII
  val caracterNuevo = (codigoASCII ^ clave).toChar //Cifrado XOR
  caracterNuevo
}

//Pruebas de cifrado Cesar
val rCifradoCesar = procesarMensaje("FUNCIONAL", 3, cifradoCesar)
val originalCifradoCesar = procesarMensaje(rCifradoCesar, -3, cifradoCesar)

val r2CifradoCesar = procesarMensaje("AD", 1, cifradoCesar)

//Pruebas de cifrado XOR
val rCifradoXOR = procesarMensaje("scala", 5, cifradoXOR)
val originalCifradoXOR = procesarMensaje(rCifradoXOR, 5, cifradoXOR)

//Manejo de errores
//Error: mensaje vacío
println(procesarMensaje("", 3, cifradoCesar))

//Error: mensaje nulo
println(procesarMensaje(null, 3, cifradoCesar))

//Error: César solo acepta letras de A a Z
println(procesarMensaje("HOLA!", 3, cifradoCesar))

//Error: la ñ no pertenece a ASCII
println(procesarMensaje("niño", 5, cifradoXOR))

//Error: clave mayor que 127
println(procesarMensaje("scala", 128, cifradoXOR))
println(procesarMensaje("scala", -1, cifradoXOR))