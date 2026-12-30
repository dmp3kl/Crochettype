# Memoria de Cambios — CrochetDroid

Registro cronológico de la arquitectura, decisiones técnicas y cambios aplicados en **CrochetDroid** (`d:\Aplicaciones\CrochetDroid`).

* **Repositorio GitHub:** https://github.com/dmp3kl/Crochettype
* **ID de aplicación Android:** `com.crochetdroid.app`
* **Stack actual:** React 19 + TypeScript + Vite 6 + Capacitor 6 (Web + Android APK)

---

## Historial de Versiones

### `v1.2.0` — Paletas Revesderecho, extractor desde imagen y español neutro
* **Commit:** `1a827d9` · **Tag:** `v1.2.0` · **APK:** `3.97 MB` (`versionCode 2`, `versionName 1.2.0`)
* **Cambios realizados:**
  * **Ampliación del catálogo de hilos (de 5 a 17 paletas)** en `src/model/types.ts`:
    * Cartas de marca con códigos oficiales: **Revesderecho · Bamboo** (14 colores, `0001`–`0109`, incluido `0068 Naranjo`) y **Revesderecho · Cotton** (14 colores, `0001`, `0039`, `0049`, `0122`, `0106`, etc.).
    * 10 paletas temáticas nuevas: *Bosque & Musgo*, *Atardecer Mediterráneo*, *Granny Retro 70s*, *Bebé & Ajuar*, *Otoño & Especias*, *Lavanda & Provenza*, *Marino & Costa*, *Boho & Neutros*, *Neón & Pop* y *Navidad & Invierno*.
  * **Metadatos de marca y código por hilo:** campos opcionales `brand` y `code` en `YarnColor`, junto con `formatYarnLabel()` y `formatYarnShort()`. Se muestran en los tooltips del editor, debajo de cada muestra en el modal de paletas, en el resumen escrito por fila/vuelta y en las leyendas exportadas a **PNG, SVG y PDF**.
  * **Selector visual de paletas mejorado** (`src/components/EditorModals.tsx`):
    * Previsualización de bolitas de color para cada paleta tanto al crear un proyecto como en el editor.
    * Acciones **`+ Sumar`** (agrega tonos a la paleta actual) y **`Usar`** (reemplaza la paleta), más botón `×` para quitar hilos individuales y campos de marca/código al crear un hilo personalizado.
  * **Extractor de paleta desde foto o carta de colores** (`src/engine/imageToChart.ts` + `src/components/EditorModals.tsx`): permite subir una foto de ovillos o una captura de cualquier carta de colores, elegir entre 3 y 14 tonos mediante K-Means, asignar nombre de marca y aplicarla al proyecto.
  * **Corrección en plantillas iniciales** (`src/data/starterTemplates.ts`): búsqueda de paletas por `id` en lugar de índice de arreglo para evitar desplazamientos al agregar nuevas paletas.
  * **Español neutro:** estandarización de textos de la interfaz y documentación eliminando expresiones de voseo.
  * **Pruebas:** ampliadas a **8 pruebas unitarias** en Vitest (`src/__tests__/engines.test.ts`), cubriendo extracción de paleta RGBA y verificación de códigos Revesderecho.

---

### `v1.1.0` — Migración a React + TypeScript + Vite + Capacitor (Web + Android)
* **Commit:** `0905e92` · **Tag:** `v1.1.0` · **APK:** `3.96 MB`
* **Motivación:** permitir probar y diseñar la aplicación al instante en el navegador de PC (`http://localhost:5173`) manteniendo la generación automática de `.apk` para Android con el mismo código base.
* **Cambios realizados:**
  * **Reescritura modular en TypeScript + React + Vite:**
    * `src/model/types.ts`: catálogo de 20 símbolos estándar CYC, modos de lienzo, simetría, capas y utilidades de coordenadas.
    * `src/engine/stitchVectors.ts`: geometría vectorial unificada para Canvas 2D y SVG.
    * `src/engine/symmetry.ts`, `src/engine/history.ts`, `src/engine/imageToChart.ts`, `src/engine/patternSummary.ts`.
    * `src/export/bounds.ts`, `svgExporter.ts`, `pngExporter.ts`, `pdfExporter.ts` (usando `jsPDF` para A4 multipágina) y `downloadOrShare.ts` (descarga directa en navegador y compartir nativo en Android).
    * `src/data/storage.ts` y `src/data/starterTemplates.ts` (persistencia en `localStorage` + 3 proyectos de ejemplo).
  * **Interfaz web/móvil artesanal** (`src/styles/app.css`, `HomeView.tsx`, `EditorView.tsx`, `ChartCanvas.tsx`, `EditorModals.tsx`, `CrochetModeView.tsx`):
    * Tema claro cálido (lino/terracota/salvia) y selector manual de modo oscuro cálido.
    * Interacción dual: mouse + rueda de zoom + atajos de teclado en PC (`Ctrl+Z`, `Ctrl+Y`, `B`, `E`, `V`, `H`, `0`) y gestos multitouch (pellizco y arrastre) en Android.
    * Modo Tejido con Wake Lock API, vibración háptica vía Capacitor y contador táctil.
  * **Integración Capacitor 6 (`android/`):** plugins `@capacitor/filesystem`, `@capacitor/haptics` y `@capacitor/share`. Reducción del tamaño del APK de ~16.4 MB a ~3.96 MB.
  * **CI/CD actualizado** (`.github/workflows/android-release.yml`): instala Node, corre Vitest (`npm test`), compila Vite (`npm run build`), sincroniza Capacitor (`npx cap sync android`), compila el APK con JDK 17 + Gradle y publica la Release en tags `v*`.
  * **Pruebas:** 6 pruebas unitarias en Vitest aprobadas.

---

### `v1.0.0` — Primera versión nativa Android (Kotlin + Jetpack Compose)
* **Commit:** `0ab3665` · **Tag:** `v1.0.0` · **APK:** `16.35 MB`
* **Cambios realizados:**
  * Creación inicial del proyecto Android nativo en Kotlin 2.0 + Jetpack Compose + Material 3 (`compileSdk 35`, `minSdk 26`).
  * Implementación de los **20 símbolos estándar de crochet (CYC)** en motor vectorial propio: cadeneta, punto deslizado, punto bajo, medio punto alto, punto alto, punto alto doble y triple, anillo mágico, aumentos y disminuciones de pb/pa, abanico 3 pa, cluster 3 pa, puff, popcorn, relieve delantero/trasero, picot y bloque de color.
  * Editor con modos **En redondo (radial)**, **En filas (cuadrícula)** y **Libre**, capas, simetría (H/V/Cuádruple/Radial), historial deshacer/rehacer, conversor de foto a gráfico K-Means, Modo Tejido con contador y notas, y exportadores PNG/SVG/PDF.
  * 3 plantillas iniciales (*Mandala Sol*, *Muestra Punto Calado*, *Tapestry Corazón*), 10 pruebas unitarias JUnit aprobadas.
  * Configuración del entorno local (OpenJDK 17 + Android SDK 35), inicialización de Git, conexión a `https://github.com/dmp3kl/Crochettype` y primer workflow de GitHub Actions.

---

## Arquitectura Actual (Resumen de Archivos)

```text
CrochetDroid/
├── .github/workflows/android-release.yml   # CI + Release automática del APK
├── android/                                # Proyecto nativo generado por Capacitor
├── src/
│   ├── model/types.ts                      # Símbolos CYC, 17 paletas y tipos de proyecto
│   ├── engine/
│   │   ├── stitchVectors.ts                # Dibujo vectorial (Canvas 2D y SVG)
│   │   ├── symmetry.ts                     # Motor de simetría H/V/4x/Radial
│   │   ├── history.ts                      # Pila de deshacer/rehacer
│   │   ├── imageToChart.ts                 # K-Means: foto a gráfico y extractor de paleta
│   │   └── patternSummary.ts               # Resumen escrito fila/vuelta (RLE)
│   ├── export/                             # Exportadores PNG, SVG, PDF y compartir
│   ├── data/                               # Persistencia local y plantillas iniciales
│   ├── components/                         # HomeView, EditorView, ChartCanvas, Modals, CrochetMode
│   ├── styles/app.css                      # Diseño artesanal + modo oscuro
│   └── __tests__/engines.test.ts           # Pruebas unitarias con Vitest
├── capacitor.config.ts
├── package.json
└── memoria.md                              # Este archivo
```

---

## Notas Técnicas y Operativas

* **Instalación / actualización de APKs de debug:** mientras el workflow firme los APKs con el `debug.keystore` temporal de cada corrida de GitHub Actions, al instalar una nueva versión encima de otra compilada en otro entorno Android puede rechazar la actualización por diferencia de firma. Basta con desinstalar la versión previa antes de instalar el nuevo `.apk` (o configurar un keystore fijo en *GitHub Secrets* cuando se desee actualizar sin desinstalar).
* **Comandos frecuentes:**
  * Vista web local en PC: `npm run dev` (`http://localhost:5173`)
  * Pruebas unitarias: `npm test`
  * Compilar web + sincronizar Android: `npm run android:sync`
  * Compilar APK local: `npm run android:apk`
  * Publicar nueva release en GitHub: `git tag vX.Y.Z && git push origin vX.Y.Z`
