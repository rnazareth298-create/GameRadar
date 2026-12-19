# GameRadar

App Android (Kotlin + Jetpack Compose) que muestra el catálogo de juegos gratuitos de PC y navegador de [FreeToGame](https://www.freetogame.com), permite filtrarlo por género y lanza una sincronización en segundo plano con WorkManager que solo se ejecuta con wifi y cargador conectado.

Datos de FreeToGame.com.

## Estructura

```
com.pmdm.gameradar
├── data     JuegoDto, ApiService, AppContainer, JuegoMapper, JuegosRepository
├── domain   Juego
├── ui       JuegosScreen, JuegoCard, JuegosViewModel (+ JuegosState)
└── work     SincronizacionWorker, encolarSincronizacion()
```

- **Red:** Retrofit 3 + kotlinx.serialization (`ignoreUnknownKeys = true`).
- **Dominio:** `Juego` no conoce el JSON; el mapper limpia espacios y extrae el año de `release_date`.
- **UI:** el ViewModel convierte `IOException` y `HttpException` en estados `Loading / Success / Error`. Ningún archivo de `ui` usa `JuegoDto`.
- **Fondo:** `OneTimeWorkRequest` con `NetworkType.UNMETERED` y `setRequiresCharging(true)`.

## Exploración de la API (Parte 0)

| Petición | Resultado |
|---|---|
| `/api/games` | Lista de unos 419 juegos |
| `/api/games?category=shooter` | Unos 122 juegos, solo shooters |
| `/api/games?category=zzz` | **HTTP 404** con cuerpo `{"status":0,"status_message":"No category found, please check the correct parameters."}` |

## Resultados de las pruebas

- Logcat (`GameRadar`): `Recibidos 419 juegos`.
- Sincronización (`GameRadarSync`): sin cargador el trabajo se queda en `ENQUEUED`; al conectar el cargador (AC) en el emulador arranca solo y registra `Sincronizados 419 juegos`.
- Experimento `@GET("gamez")`: en la API actual `/api/gamez` no devuelve un error HTTP, sino **200 con una página HTML**, así que la app falla al parsear (excepción de serialización) en lugar de entrar por `HttpException`. Para recorrer la rama `HttpException` sirve pulsar una categoría inexistente (`?category=zzz` → 404 → "El servidor respondió 404").
- Experimento `@SerialName("resumen")`: la app se cierra con `MissingFieldException`, porque el ViewModel solo captura `IOException` y `HttpException`.

## Preguntas de comprensión

**1. ¿Qué excepción viste al quitar el permiso INTERNET? ¿Por qué no capturarla en el ViewModel?**

Se ve `java.lang.SecurityException: Permission denied (missing INTERNET permission?)`, causada por `ErrnoException: android_getaddrinfo failed: EPERM (Operation not permitted)`, en el hilo `OkHttp Dispatcher`. La app se cierra (FATAL EXCEPTION). Es un error de programación, no de conectividad: el usuario no puede hacer nada para arreglarlo (ni activando la wifi ni pulsando "Reintentar") y fallaría siempre. Si el ViewModel lo capturase y mostrase "Sin conexión", escondería el fallo y engañaría al usuario. Es mejor que la app se cierre durante el desarrollo, para que el programador lo detecte y añada el permiso al manifiesto.

**2. Si el servidor renombrase `short_description` como `summary`, ¿qué archivos tocarías y por qué la pantalla seguiría intacta?**

Solo `data/JuegoDto.kt`: cambiar `@SerialName("short_description")` por `@SerialName("summary")`. Como la propiedad Kotlin se sigue llamando `shortDescription`, ni siquiera `JuegoMapper.kt` necesita cambios. La pantalla no se entera porque solo trabaja con el modelo de dominio `Juego` (campo `resumen`), que no depende del formato del JSON. El DTO y el mapper aíslan a la UI de los cambios del servidor.

**3. ¿Por qué el trabajo se queda en ENQUEUED con la wifi apagada y quién decide cuándo ejecutarlo?**

Porque la petición tiene la restricción `NetworkType.UNMETERED` (red no medida, es decir, wifi) y, mientras no se cumpla, WorkManager no lo arranca. Lo decide el sistema: WorkManager (por debajo, JobScheduler de Android) vigila el estado de la red y de la carga, y en cuanto se cumplen todas las restricciones lo pasa a `RUNNING` por su cuenta, sin que el usuario vuelva a pulsar nada y aunque la app esté cerrada.

**4. ¿Por qué `retry()` ante `IOException` y `failure()` ante `HttpException`?**

Un `IOException` suele ser pasajero (se ha caído la red o hay mala cobertura), así que repetir más tarde probablemente funcione; `retry()` le pide a WorkManager que lo reintente con espera progresiva (backoff). Un `HttpException` significa que el servidor sí respondió, pero con un código de error (404, 400...). Repetir exactamente la misma petición dará el mismo resultado, así que reintentar solo provocaría un bucle de reintentos inútiles que gasta batería y datos. Por eso se marca como `failure()`.
