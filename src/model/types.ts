export type StitchCategory = 'BASIC' | 'SHAPING' | 'TEXTURE' | 'COLORWORK';

export const STITCH_CATEGORIES: { id: StitchCategory; labelEs: string }[] = [
  { id: 'BASIC', labelEs: 'Básicos' },
  { id: 'SHAPING', labelEs: 'Forma' },
  { id: 'TEXTURE', labelEs: 'Textura' },
  { id: 'COLORWORK', labelEs: 'Color' }
];

export type StitchType =
  | 'CHAIN'
  | 'SLIP_STITCH'
  | 'SINGLE_CROCHET'
  | 'HALF_DOUBLE_CROCHET'
  | 'DOUBLE_CROCHET'
  | 'TREBLE_CROCHET'
  | 'DOUBLE_TREBLE_CROCHET'
  | 'MAGIC_RING'
  | 'SC_INCREASE'
  | 'SC_DECREASE'
  | 'DC_INCREASE'
  | 'DC_DECREASE'
  | 'SHELL_3DC'
  | 'CLUSTER_3DC'
  | 'PUFF_STITCH'
  | 'POPCORN_STITCH'
  | 'FRONT_POST_DC'
  | 'BACK_POST_DC'
  | 'PICOT'
  | 'COLOR_BLOCK';

export interface StitchMeta {
  type: StitchType;
  labelEs: string;
  abbrEs: string;
  abbrEn: string;
  category: StitchCategory;
  heightUnits: number;
  widthUnits: number;
  descriptionEs: string;
}

export const STITCH_CATALOG: StitchMeta[] = [
  { type: 'CHAIN', labelEs: 'Cadeneta', abbrEs: 'cad', abbrEn: 'ch', category: 'BASIC', heightUnits: 0.55, widthUnits: 0.95, descriptionEs: 'Óvalo base para inicios y espacios calados' },
  { type: 'SLIP_STITCH', labelEs: 'Punto deslizado', abbrEs: 'pd', abbrEn: 'sl st', category: 'BASIC', heightUnits: 0.5, widthUnits: 0.5, descriptionEs: 'Punto raso para cerrar vueltas o unir piezas' },
  { type: 'SINGLE_CROCHET', labelEs: 'Punto bajo', abbrEs: 'pb', abbrEn: 'sc', category: 'BASIC', heightUnits: 0.95, widthUnits: 0.95, descriptionEs: 'Punto compacto ideal para amigurumis y tapestry' },
  { type: 'HALF_DOUBLE_CROCHET', labelEs: 'Medio punto alto', abbrEs: 'mpa', abbrEn: 'hdc', category: 'BASIC', heightUnits: 1.35, widthUnits: 0.95, descriptionEs: 'Altura intermedia con textura mullida' },
  { type: 'DOUBLE_CROCHET', labelEs: 'Punto alto', abbrEs: 'pa', abbrEn: 'dc', category: 'BASIC', heightUnits: 1.75, widthUnits: 0.95, descriptionEs: 'Vareta clásica con una lazada' },
  { type: 'TREBLE_CROCHET', labelEs: 'Punto alto doble', abbrEs: 'pad', abbrEn: 'tr', category: 'BASIC', heightUnits: 2.15, widthUnits: 0.95, descriptionEs: 'Vareta doble con dos lazadas' },
  { type: 'DOUBLE_TREBLE_CROCHET', labelEs: 'Punto alto triple', abbrEs: 'pat', abbrEn: 'dtr', category: 'BASIC', heightUnits: 2.5, widthUnits: 0.95, descriptionEs: 'Vareta triple con tres lazadas' },
  { type: 'MAGIC_RING', labelEs: 'Anillo mágico', abbrEs: 'am', abbrEn: 'mr', category: 'SHAPING', heightUnits: 1.15, widthUnits: 1.15, descriptionEs: 'Inicio ajustable para tejido en redondo' },
  { type: 'SC_INCREASE', labelEs: 'Aumento pb', abbrEs: 'aum', abbrEn: 'inc', category: 'SHAPING', heightUnits: 1.05, widthUnits: 1.1, descriptionEs: 'Dos puntos bajos en un mismo punto base' },
  { type: 'SC_DECREASE', labelEs: 'Disminución pb', abbrEs: 'dism', abbrEn: 'sc2tog', category: 'SHAPING', heightUnits: 1.05, widthUnits: 1.1, descriptionEs: 'Dos puntos bajos cerrados juntos' },
  { type: 'DC_INCREASE', labelEs: 'Aumento pa', abbrEs: '2pa', abbrEn: 'dc inc', category: 'SHAPING', heightUnits: 1.75, widthUnits: 1.15, descriptionEs: 'Dos puntos altos en el mismo punto base' },
  { type: 'DC_DECREASE', labelEs: 'Disminución pa', abbrEs: 'pa2j', abbrEn: 'dc2tog', category: 'SHAPING', heightUnits: 1.75, widthUnits: 1.15, descriptionEs: 'Dos puntos altos cerrados juntos arriba' },
  { type: 'SHELL_3DC', labelEs: 'Abanico 3 pa', abbrEs: 'ab3', abbrEn: '3-dc sh', category: 'SHAPING', heightUnits: 1.8, widthUnits: 1.35, descriptionEs: 'Tres puntos altos saliendo del mismo punto' },
  { type: 'CLUSTER_3DC', labelEs: 'Cluster 3 pa', abbrEs: 'cl3', abbrEn: '3-dc cl', category: 'TEXTURE', heightUnits: 1.8, widthUnits: 1.2, descriptionEs: 'Tres varetas incompletas cerradas juntas' },
  { type: 'PUFF_STITCH', labelEs: 'Punto puff', abbrEs: 'puff', abbrEn: 'puff', category: 'TEXTURE', heightUnits: 1.7, widthUnits: 1.1, descriptionEs: 'Punto esponjoso de lazadas cerradas juntas' },
  { type: 'POPCORN_STITCH', labelEs: 'Punto popcorn', abbrEs: 'pop', abbrEn: 'pc', category: 'TEXTURE', heightUnits: 1.75, widthUnits: 1.25, descriptionEs: 'Grupo de varetas cerradas con relieve' },
  { type: 'FRONT_POST_DC', labelEs: 'Relieve delantero', abbrEs: 'paRD', abbrEn: 'fpdc', category: 'TEXTURE', heightUnits: 1.8, widthUnits: 1.0, descriptionEs: 'Punto alto tomado por delante del cuerpo' },
  { type: 'BACK_POST_DC', labelEs: 'Relieve trasero', abbrEs: 'paRT', abbrEn: 'bpdc', category: 'TEXTURE', heightUnits: 1.8, widthUnits: 1.0, descriptionEs: 'Punto alto tomado por detrás del cuerpo' },
  { type: 'PICOT', labelEs: 'Picot', abbrEs: 'pic', abbrEn: 'picot', category: 'TEXTURE', heightUnits: 1.0, widthUnits: 0.95, descriptionEs: 'Borde decorativo de 3 cadenetas cerradas' },
  { type: 'COLOR_BLOCK', labelEs: 'Bloque color', abbrEs: 'col', abbrEn: 'blk', category: 'COLORWORK', heightUnits: 1.0, widthUnits: 1.0, descriptionEs: 'Celda sólida para tapestry, C2C, filet o fotos' }
];

export const STITCH_BY_TYPE: Record<StitchType, StitchMeta> = Object.fromEntries(
  STITCH_CATALOG.map((m) => [m.type, m])
) as Record<StitchType, StitchMeta>;

export interface YarnColor {
  id: string;
  name: string;
  hex: string;
  weight?: string;
}

export interface CuratedPalette {
  id: string;
  name: string;
  colors: YarnColor[];
}

export const YARN_PALETTES: CuratedPalette[] = [
  {
    id: 'terracotta',
    name: 'Tierra & Terracota',
    colors: [
      { id: 'c_ink', name: 'Grafito', hex: '#2B2623' },
      { id: 'c_terra', name: 'Terracota', hex: '#C4623F' },
      { id: 'c_ochre', name: 'Ocre Miel', hex: '#D49A3A' },
      { id: 'c_sage', name: 'Verde Salvia', hex: '#6B8A6E' },
      { id: 'c_cream', name: 'Crudo Lino', hex: '#E8DCCB' },
      { id: 'c_clay', name: 'Arcilla Rosa', hex: '#D89A89' },
      { id: 'c_indigo', name: 'Índigo Suave', hex: '#425B76' }
    ]
  },
  {
    id: 'pastel',
    name: 'Algodón Pastel',
    colors: [
      { id: 'p_charcoal', name: 'Plomo', hex: '#3A3A40' },
      { id: 'p_blush', name: 'Rosa Viejo', hex: '#E2A7B2' },
      { id: 'p_mint', name: 'Menta', hex: '#8CC4B3' },
      { id: 'p_butter', name: 'Manteca', hex: '#F2D680' },
      { id: 'p_lavender', name: 'Lavanda', hex: '#A698CC' },
      { id: 'p_sky', name: 'Celeste', hex: '#8CB9D9' },
      { id: 'p_ivory', name: 'Marfil', hex: '#F4EDE1' }
    ]
  },
  {
    id: 'nordic',
    name: 'Nórdico',
    colors: [
      { id: 'n_navy', name: 'Azul Noche', hex: '#20334A' },
      { id: 'n_pine', name: 'Pino', hex: '#2F5249' },
      { id: 'n_berry', name: 'Arándano', hex: '#9C3D4A' },
      { id: 'n_mustard', name: 'Mostaza', hex: '#C89B3C' },
      { id: 'n_stone', name: 'Piedra', hex: '#8E9499' },
      { id: 'n_oat', name: 'Avena', hex: '#DFD5C5' }
    ]
  },
  {
    id: 'amigurumi',
    name: 'Amigurumi Vivo',
    colors: [
      { id: 'a_black', name: 'Negro', hex: '#222222' },
      { id: 'a_coral', name: 'Coral', hex: '#E65C4F' },
      { id: 'a_sun', name: 'Sol', hex: '#F5B72F' },
      { id: 'a_leaf', name: 'Hoja', hex: '#4CA66B' },
      { id: 'a_ocean', name: 'Océano', hex: '#3682B8' },
      { id: 'a_plum', name: 'Ciruela', hex: '#8C52A3' },
      { id: 'a_peach', name: 'Durazno', hex: '#F5C5A3' }
    ]
  },
  {
    id: 'monochrome',
    name: 'Clásico / Filet',
    colors: [
      { id: 'm_black', name: 'Tinta Negra', hex: '#1E1E1E' },
      { id: 'm_slate', name: 'Gris Oscuro', hex: '#5A5A5A' },
      { id: 'm_accent', name: 'Rojo Guía', hex: '#C44536' },
      { id: 'm_blue', name: 'Azul Guía', hex: '#2D6A9F' }
    ]
  }
];

export type CanvasMode = 'GRID_ROWS' | 'RADIAL_ROUNDS' | 'FREEFORM';
export type SymmetryMode = 'NONE' | 'HORIZONTAL' | 'VERTICAL' | 'QUAD' | 'RADIAL';
export type EditorTool = 'DRAW' | 'ERASE' | 'SELECT' | 'EYEDROPPER' | 'PAN';

export const CANVAS_MODE_LABELS: Record<CanvasMode, { label: string; short: string; desc: string }> = {
  RADIAL_ROUNDS: { label: 'En redondo (Radial)', short: 'En redondo', desc: 'Mandalas, grannies, posavasos y amigurumis' },
  GRID_ROWS: { label: 'Filas (Cuadrícula)', short: 'En filas', desc: 'Paños, bufandas, filet y tapestry' },
  FREEFORM: { label: 'Lienzo libre', short: 'Libre', desc: 'Colocá símbolos en cualquier posición y ángulo' }
};

export const SYMMETRY_LABELS: Record<SymmetryMode, string> = {
  NONE: 'Sin simetría',
  HORIZONTAL: 'Espejo H',
  VERTICAL: 'Espejo V',
  QUAD: 'Cuádruple 4×',
  RADIAL: 'Radial'
};

export interface PlacedStitch {
  id: string;
  type: StitchType;
  x: number;
  y: number;
  rotationDeg: number;
  scale: number;
  colorId: string;
  rowOrRound: number;
}

export interface ChartLayer {
  id: string;
  name: string;
  visible: boolean;
  locked: boolean;
  opacity: number;
  stitches: PlacedStitch[];
}

export interface CrochetProgress {
  currentRowOrRound: number;
  currentStitchIndex: number;
  completedRows: number[];
  rowNotes: Record<number, string>;
}

export interface CrochetProject {
  id: string;
  schemaVersion: number;
  name: string;
  description: string;
  canvasMode: CanvasMode;
  gridCols: number;
  gridRows: number;
  stitchAspectRatio: number;
  radialRounds: number;
  ringSpacing: number;
  symmetryMode: SymmetryMode;
  radialSymmetryOrder: number;
  hookSizeMm: string;
  yarnWeight: string;
  palette: YarnColor[];
  layers: ChartLayer[];
  activeLayerId: string;
  progress: CrochetProgress;
  createdAt: number;
  updatedAt: number;
}

export function uid(prefix = 'id'): string {
  return `${prefix}_${Math.random().toString(36).slice(2, 9)}${Date.now().toString(36).slice(-4)}`;
}

export function getActiveLayer(project: CrochetProject): ChartLayer {
  return project.layers.find((l) => l.id === project.activeLayerId) ?? project.layers[0];
}

export function getColor(project: CrochetProject, colorId: string): YarnColor {
  return (
    project.palette.find((c) => c.id === colorId) ??
    project.palette[0] ?? { id: 'fallback', name: 'Grafito', hex: '#2B2623' }
  );
}

export function getAllVisibleStitches(project: CrochetProject): Array<{ layer: ChartLayer; stitch: PlacedStitch }> {
  const out: Array<{ layer: ChartLayer; stitch: PlacedStitch }> = [];
  for (const layer of project.layers) {
    if (!layer.visible) continue;
    for (const stitch of layer.stitches) {
      out.push({ layer, stitch });
    }
  }
  return out;
}

export function getMaxRowOrRound(project: CrochetProject): number {
  let maxRow = 1;
  for (const layer of project.layers) {
    for (const s of layer.stitches) {
      if (s.rowOrRound > maxRow) maxRow = s.rowOrRound;
    }
  }
  if (project.canvasMode === 'GRID_ROWS') return Math.max(maxRow, project.gridRows);
  if (project.canvasMode === 'RADIAL_ROUNDS') return Math.max(maxRow, project.radialRounds);
  return maxRow;
}

export function gridToWorld(project: CrochetProject, col: number, row: number): [number, number] {
  const x = col - (project.gridCols - 1) / 2;
  const y = ((project.gridRows - 1) / 2 - (row - 1)) * project.stitchAspectRatio;
  return [x, y];
}

export function worldToGrid(project: CrochetProject, x: number, y: number): [number, number] {
  const col = Math.round(x + (project.gridCols - 1) / 2);
  const row = Math.round((project.gridRows - 1) / 2 - y / project.stitchAspectRatio) + 1;
  return [col, row];
}
