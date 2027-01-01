# Graballamadas

> This software is a fork of ShizuCallRecorder, available at https://github.com/kitsumed/ShizuCallRecorder.

**Fork no oficial** (versión modificada) de ShizuCallRecorder, de kitsumed. Su autor no lo respalda: no le envíes a él los fallos de esta versión.

Licencia: GPL v3 o posterior, con los términos adicionales del archivo [LICENSE](LICENSE). Parte del commit `bd972aa`.

## Cambios (2027-01-01)

- El cierre de una grabación ya no espera sin límite si el codificador se cuelga (`AudioEncoder.kt`).
- Si la app muere o se desinstala mientras graba, su proceso suelta el micrófono y la captura sin depender de Shizuku (`ShellRecordingEngine.kt`).
- Si la limpieza se atasca más de 15 segundos, el proceso se cierra a la fuerza y Android libera el audio (`ExitWatchdog.kt`, `ShellService.kt`).
- Se retira la fuente «Remote submix», que desvía el sonido del altavoz.
- Nombre, icono e identificador propios, y aviso de fork en Ajustes. Sin la web ni la documentación del original.

El cierre se ha probado con un simulador de audio, **no en un móvil**. No se ha demostrado que estos fallos causen la pérdida del altavoz.

## Compilar

La acción «Compilar APK» publica el APK como pre-release. Sin clave propia, cada compilación lleva una firma distinta: para actualizar hay que desinstalar antes la versión anterior.
