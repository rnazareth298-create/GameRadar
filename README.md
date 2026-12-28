1. ¿Qué excepción viste al quitar el permiso INTERNET? ¿Por qué no capturarla en el ViewModel?

Aparece un java.lang.SecurityException: Permission denied (missing INTERNET permission?) en el hilo OkHttp Dispatcher, provocado por ErrnoException: android_getaddrinfo failed: EPERM (Operation not permitted), lo que cierra la app. No conviene capturarla porque es un fallo de código, no de red: el usuario no puede solucionarlo encendiendo el wifi ni dándole a "Reintentar", ya que va a fallar siempre. Si la capturáramos para mostrar un aviso de "Sin conexión", ocultaríamos el problema real y despistaríamos al usuario. Es preferible que la app falle en desarrollo para que el programador se dé cuenta y añada el permiso en el Manifest.

2. Si el servidor renombrase short_description como summary, ¿qué archivos tocarías y por qué la pantalla seguiría intacta?

Únicamente habría que modificar data/JuegoDto.kt, cambiando la anotación @SerialName("short_description") por @SerialName("summary"). Como la variable en Kotlin sigue llamándose shortDescription, no hace falta tocar ni JuegoMapper.kt. La UI ni se entera del cambio porque trabaja directamente con el modelo de dominio Juego (propiedad resumen), que es independiente de la estructura del JSON. El DTO y el mapper actúan de barrera frente a los cambios de la API.

3. ¿Por qué el trabajo se queda en ENQUEUED con la wifi apagada y quién decide cuándo ejecutarlo?

Se queda en ENQUEUED porque la tarea exige NetworkType.UNMETERED (una red no medida, es decir, wifi) y WorkManager no la inicia hasta que se cumpla esa condición. El control lo tiene el propio sistema operativo: WorkManager (apoyándose en el JobScheduler de Android) monitoriza el estado de la red y de la batería; en cuanto se dan todas las condiciones, pasa la tarea a RUNNING automáticamente, aunque la app no esté abierta y sin que el usuario tenga que hacer nada.

4. ¿Por qué retry() ante IOException y failure() ante HttpException?

Una IOException normalmente indica un problema temporal (se fue la conexión, hay poca cobertura...), así que es muy probable que funcione al intentarlo más tarde. Con retry(), WorkManager vuelve a programar la petición con un tiempo de espera progresivo (backoff). En cambio, una HttpException significa que el servidor sí ha contestado, pero devolviendo un código de error (como un 404 o 400). Volver a lanzar la misma petición dará el mismo error, provocando reintentos absurdos que solo consumen batería y datos. Por eso se devuelve failure().
