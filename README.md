# CrochetDroid

Aplicación Android nativa (**Kotlin + Jetpack Compose + Material 3**) para diseñar diagramas de crochet con símbolos estándar, convertir fotos en gráficos editables, tejer con seguimiento guiado y exportar patrones listos para compartir o imprimir.

Repositorio oficial: https://github.com/dmp3kl/Crochettype

## Funcionalidades

- **20 símbolos vectoriales estándar (CYC):** cadeneta, punto deslizado, punto bajo, medio punto alto, punto alto, doble y triple, anillo mágico, aumentos y disminuciones, abanico, cluster, puff, popcorn, relieve delantero/trasero, picot y bloque de color.
- **Tres modos de lienzo:** En redondo (radial con anillos guía y generador automático de vueltas), Filas (cuadrícula con numeración alterna de crochet) y Libre.
- **Editor completo:** zoom/desplazamiento multitouch, capas con visibilidad/bloqueo/opacidad/orden, simetría (horizontal, vertical, cuádruple y radial de 3 a 12 ejes), deshacer/rehacer y paletas de hilos personalizables.
- **Foto a gráfico editable:** cuantización K-Means en el dispositivo con vista previa en vivo, cantidad de colores y tipo de punto configurables.
- **Modo Tejido:** resaltado de fila o vuelta activa, resumen automático de puntos, contador táctil con vibración háptica, notas por vuelta y pantalla siempre encendida.
- **Exportación:** PNG HD, SVG vectorial y PDF imprimible (A4 con diagrama, leyenda y resumen fila por fila).

## Compilación y pruebas locales

```powershell
# Ejecutar pruebas unitarias
.\gradlew.bat testDebugUnitTest

# Compilar APK de depuración
.\gradlew.bat assembleDebug

# Instalar en un teléfono conectado por USB con depuración activa
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Publicar una nueva Release con APK en GitHub

El workflow `.github/workflows/android-release.yml` corre las pruebas unitarias, compila el APK y publica una Release automáticamente cada vez que subís una etiqueta `v*`:

```powershell
git tag v1.0.0
git push origin v1.0.0
```
