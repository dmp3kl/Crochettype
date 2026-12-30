# CrochetDroid

Aplicación **Web + Android** (**React + TypeScript + Vite + Capacitor**) para diseñar diagramas de crochet con símbolos estándar, probar los cambios al instante en el navegador de tu PC y compilar el `.apk` de Android con el mismo código.

Repositorio oficial: https://github.com/dmp3kl/Crochettype

## Funcionalidades

- **20 símbolos vectoriales estándar (CYC):** cadeneta, punto deslizado, punto bajo, medio punto alto, punto alto, doble y triple, anillo mágico, aumentos y disminuciones, abanico, cluster, puff, popcorn, relieve delantero/trasero, picot y bloque de color.
- **Tres modos de lienzo:** En redondo (radial con anillos guía y generador automático de vueltas), Filas (cuadrícula con numeración alterna de crochet) y Libre.
- **Editor completo (mouse + táctil):** zoom con rueda o pellizco, capas con visibilidad/bloqueo/opacidad/orden, simetría (horizontal, vertical, cuádruple y radial de 3 a 12 ejes), deshacer/rehacer (`Ctrl+Z` / `Ctrl+Y`) y paletas de hilos personalizables.
- **Foto a gráfico editable:** cuantización K-Means con vista previa en vivo, cantidad de colores y tipo de punto configurables.
- **Modo Tejido:** resaltado de fila o vuelta activa, resumen automático de puntos, contador táctil con vibración háptica, notas por vuelta y pantalla siempre encendida.
- **Exportación:** PNG HD, SVG vectorial y PDF imprimible (A4 con diagrama, leyenda y resumen fila por fila).

## Uso rápido en PC (navegador)

```powershell
npm install
npm run dev
```

Abre `http://localhost:5173` en tu navegador para probar y diseñar en tiempo real.

## Pruebas y compilación del APK Android

```powershell
# Pruebas unitarias (Vitest)
npm test

# Compilar web + sincronizar Capacitor + generar APK
npm run android:apk
```

El APK queda en `android/app/build/outputs/apk/debug/app-debug.apk`.

## Publicar una Release con APK en GitHub

```powershell
git tag v1.1.0
git push origin v1.1.0
```
