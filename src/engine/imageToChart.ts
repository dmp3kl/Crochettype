import { ChartLayer, PlacedStitch, StitchType, YarnColor, uid } from '../model/types';

export interface ImageConversionConfig {
  targetCols: number;
  maxColors: number;
  stitchType: StitchType;
  stitchAspectRatio: number;
  skipNearWhiteBackground: boolean;
}

export interface ImageConversionResult {
  cols: number;
  rows: number;
  palette: YarnColor[];
  layer: ChartLayer;
}

export function convertImageElement(
  img: HTMLImageElement,
  config: ImageConversionConfig,
  layerName = 'Imagen convertida'
): ImageConversionResult {
  const cols = Math.max(6, Math.min(100, Math.round(config.targetCols)));
  const rawAspect = img.naturalHeight / Math.max(1, img.naturalWidth);
  const ratio = Math.max(0.5, Math.min(2.0, config.stitchAspectRatio));
  const rows = Math.max(6, Math.min(100, Math.round((cols * rawAspect) / ratio)));

  const canvas = document.createElement('canvas');
  canvas.width = cols;
  canvas.height = rows;
  const ctx = canvas.getContext('2d');
  if (!ctx) throw new Error('No se pudo inicializar el contexto 2D');
  ctx.imageSmoothingEnabled = true;
  ctx.drawImage(img, 0, 0, cols, rows);
  const { data } = ctx.getImageData(0, 0, cols, rows);

  return convertRgbaGrid(data, cols, rows, config, layerName);
}

export function extractPaletteFromImage(
  img: HTMLImageElement,
  maxColors = 8,
  brandName?: string
): YarnColor[] {
  const sampleW = 64;
  const sampleH = Math.max(16, Math.min(64, Math.round((sampleW * img.naturalHeight) / Math.max(1, img.naturalWidth))));
  const canvas = document.createElement('canvas');
  canvas.width = sampleW;
  canvas.height = sampleH;
  const ctx = canvas.getContext('2d');
  if (!ctx) throw new Error('No se pudo inicializar el contexto 2D');
  ctx.drawImage(img, 0, 0, sampleW, sampleH);
  const { data } = ctx.getImageData(0, 0, sampleW, sampleH);
  return extractPaletteFromRgba(data, maxColors, brandName);
}

export function extractPaletteFromRgba(
  rgba: Uint8ClampedArray,
  maxColors = 8,
  brandName?: string
): YarnColor[] {
  const k = Math.max(2, Math.min(16, Math.round(maxColors)));
  const samples: Array<[number, number, number]> = [];
  for (let i = 0; i < rgba.length; i += 4) {
    const r = rgba[i];
    const g = rgba[i + 1];
    const b = rgba[i + 2];
    const a = rgba[i + 3];
    if (a < 64) continue;
    samples.push([r, g, b]);
  }
  const centroids =
    samples.length === 0
      ? ([[43, 38, 35]] as Array<[number, number, number]>)
      : runKMeans(samples, Math.min(k, samples.length));

  const cleanBrand = brandName?.trim() || undefined;
  return centroids.map((rgb, idx) => ({
    id: uid(`ext_c${idx + 1}`),
    name: `Tono ${idx + 1}`,
    hex: rgbToHex(rgb[0], rgb[1], rgb[2]),
    brand: cleanBrand,
    code: String(idx + 1).padStart(2, '0')
  }));
}

export function convertRgbaGrid(
  rgba: Uint8ClampedArray,
  cols: number,
  rows: number,
  config: ImageConversionConfig,
  layerName = 'Imagen convertida'
): ImageConversionResult {
  if (rgba.length !== cols * rows * 4) {
    throw new Error('La longitud del buffer RGBA debe ser cols * rows * 4');
  }
  const k = Math.max(2, Math.min(16, Math.round(config.maxColors)));

  const samples: Array<[number, number, number]> = [];
  for (let i = 0; i < rgba.length; i += 4) {
    const r = rgba[i];
    const g = rgba[i + 1];
    const b = rgba[i + 2];
    const a = rgba[i + 3];
    if (a < 64) continue;
    if (config.skipNearWhiteBackground && r > 242 && g > 242 && b > 242) continue;
    samples.push([r, g, b]);
  }

  const centroids =
    samples.length === 0 ? ([[43, 38, 35]] as Array<[number, number, number]>) : runKMeans(samples, Math.min(k, samples.length));

  const palette: YarnColor[] = centroids.map((rgb, idx) => ({
    id: uid(`img_c${idx + 1}`),
    name: `Hilo ${idx + 1}`,
    hex: rgbToHex(rgb[0], rgb[1], rgb[2])
  }));

  const stitches: PlacedStitch[] = [];
  for (let imgY = 0; imgY < rows; imgY++) {
    const crochetRow = rows - imgY;
    const worldY = ((rows - 1) / 2 - (crochetRow - 1)) * config.stitchAspectRatio;
    for (let imgX = 0; imgX < cols; imgX++) {
      const base = (imgY * cols + imgX) * 4;
      const r = rgba[base];
      const g = rgba[base + 1];
      const b = rgba[base + 2];
      const a = rgba[base + 3];
      if (a < 64) continue;
      if (config.skipNearWhiteBackground && r > 242 && g > 242 && b > 242) continue;

      const nearest = nearestCentroidIndex(r, g, b, centroids);
      stitches.push({
        id: uid('st'),
        type: config.stitchType,
        x: imgX - (cols - 1) / 2,
        y: worldY,
        rotationDeg: 0,
        scale: 1,
        colorId: palette[nearest].id,
        rowOrRound: crochetRow
      });
    }
  }

  return {
    cols,
    rows,
    palette,
    layer: {
      id: uid('layer_img'),
      name: layerName,
      visible: true,
      locked: false,
      opacity: 1,
      stitches
    }
  };
}

function runKMeans(samples: Array<[number, number, number]>, k: number, iterations = 10): Array<[number, number, number]> {
  const centroids: Array<[number, number, number]> = [[...samples[0]]];

  while (centroids.length < k) {
    let best = samples[0];
    let bestDist = -1;
    for (const s of samples) {
      let minDist = Infinity;
      for (const c of centroids) {
        const d = sqDist(s[0], s[1], s[2], c[0], c[1], c[2]);
        if (d < minDist) minDist = d;
      }
      if (minDist > bestDist) {
        bestDist = minDist;
        best = s;
      }
    }
    if (bestDist <= 0) break;
    centroids.push([...best]);
  }

  const actualK = centroids.length;
  for (let iter = 0; iter < iterations; iter++) {
    const sumR = new Float64Array(actualK);
    const sumG = new Float64Array(actualK);
    const sumB = new Float64Array(actualK);
    const count = new Int32Array(actualK);

    for (const s of samples) {
      const idx = nearestCentroidIndex(s[0], s[1], s[2], centroids);
      sumR[idx] += s[0];
      sumG[idx] += s[1];
      sumB[idx] += s[2];
      count[idx]++;
    }

    for (let i = 0; i < actualK; i++) {
      if (count[i] > 0) {
        centroids[i] = [
          Math.round(sumR[i] / count[i]),
          Math.round(sumG[i] / count[i]),
          Math.round(sumB[i] / count[i])
        ];
      }
    }
  }
  return centroids;
}

function nearestCentroidIndex(r: number, g: number, b: number, centroids: Array<[number, number, number]>): number {
  let best = 0;
  let bestDist = Infinity;
  for (let i = 0; i < centroids.length; i++) {
    const c = centroids[i];
    const d = sqDist(r, g, b, c[0], c[1], c[2]);
    if (d < bestDist) {
      bestDist = d;
      best = i;
    }
  }
  return best;
}

function sqDist(r1: number, g1: number, b1: number, r2: number, g2: number, b2: number): number {
  const dr = r1 - r2;
  const dg = g1 - g2;
  const db = b1 - b2;
  return 2 * dr * dr + 4 * dg * dg + 3 * db * db;
}

function rgbToHex(r: number, g: number, b: number): string {
  const h = (n: number) => Math.max(0, Math.min(255, Math.round(n))).toString(16).padStart(2, '0').toUpperCase();
  return `#${h(r)}${h(g)}${h(b)}`;
}
