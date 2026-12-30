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
  brand?: string;
  code?: string;
  weight?: string;
}

export function formatYarnLabel(yarn: YarnColor): string {
  const details = [yarn.brand, yarn.code].filter(Boolean).join(' · ');
  return details ? `${yarn.name} (${details})` : yarn.name;
}

export function formatYarnShort(yarn: YarnColor): string {
  return yarn.code ? `${yarn.name} · ${yarn.code}` : yarn.name;
}

export interface CuratedPalette {
  id: string;
  name: string;
  brand?: string;
  colors: YarnColor[];
}

export const YARN_PALETTES: CuratedPalette[] = [
  {
    id: 'revesderecho_bamboo',
    name: 'Revesderecho · Bamboo',
    brand: 'Revesderecho Bamboo',
    colors: [
      { id: 'rdb_0001', name: 'Blanco', hex: '#F7F5F0', brand: 'Revesderecho Bamboo', code: '0001' },
      { id: 'rdb_0049', name: 'Crudo', hex: '#EAE0CC', brand: 'Revesderecho Bamboo', code: '0049' },
      { id: 'rdb_0067', name: 'Mostaza', hex: '#D4A02E', brand: 'Revesderecho Bamboo', code: '0067' },
      { id: 'rdb_0068', name: 'Naranjo', hex: '#E36B2C', brand: 'Revesderecho Bamboo', code: '0068' },
      { id: 'rdb_0078', name: 'Rojo', hex: '#BE2F34', brand: 'Revesderecho Bamboo', code: '0078' },
      { id: 'rdb_0013', name: 'Rosa Viejo', hex: '#C98C96', brand: 'Revesderecho Bamboo', code: '0013' },
      { id: 'rdb_0063', name: 'Lila', hex: '#A894C4', brand: 'Revesderecho Bamboo', code: '0063' },
      { id: 'rdb_0021', name: 'Celeste', hex: '#8BBCD9', brand: 'Revesderecho Bamboo', code: '0021' },
      { id: 'rdb_0081', name: 'Turquesa', hex: '#2B9B9E', brand: 'Revesderecho Bamboo', code: '0081' },
      { id: 'rdb_0014', name: 'Verde Suave', hex: '#94BA9E', brand: 'Revesderecho Bamboo', code: '0014' },
      { id: 'rdb_0108', name: 'Verde', hex: '#357A52', brand: 'Revesderecho Bamboo', code: '0108' },
      { id: 'rdb_0059', name: 'Gris', hex: '#8D9194', brand: 'Revesderecho Bamboo', code: '0059' },
      { id: 'rdb_0109', name: 'Café', hex: '#6D4C3D', brand: 'Revesderecho Bamboo', code: '0109' },
      { id: 'rdb_0002', name: 'Negro', hex: '#222120', brand: 'Revesderecho Bamboo', code: '0002' }
    ]
  },
  {
    id: 'revesderecho_cotton',
    name: 'Revesderecho · Cotton',
    brand: 'Revesderecho Cotton',
    colors: [
      { id: 'rdc_0001', name: 'Blanco', hex: '#F9F8F5', brand: 'Revesderecho Cotton', code: '0001' },
      { id: 'rdc_0039', name: 'Blanco Invierno', hex: '#F1ECE1', brand: 'Revesderecho Cotton', code: '0039' },
      { id: 'rdc_0049', name: 'Crudo', hex: '#E6DBC5', brand: 'Revesderecho Cotton', code: '0049' },
      { id: 'rdc_0122', name: 'Nude', hex: '#DFC1AC', brand: 'Revesderecho Cotton', code: '0122' },
      { id: 'rdc_0005', name: 'Beige Arena', hex: '#CBB69A', brand: 'Revesderecho Cotton', code: '0005' },
      { id: 'rdc_0034', name: 'Amarillo Pastel', hex: '#F5E199', brand: 'Revesderecho Cotton', code: '0034' },
      { id: 'rdc_0067', name: 'Mostaza', hex: '#D19A2B', brand: 'Revesderecho Cotton', code: '0067' },
      { id: 'rdc_0107', name: 'Amarillo', hex: '#F2C53D', brand: 'Revesderecho Cotton', code: '0107' },
      { id: 'rdc_0106', name: 'Naranjo', hex: '#E66D2E', brand: 'Revesderecho Cotton', code: '0106' },
      { id: 'rdc_0078', name: 'Rojo', hex: '#C42E34', brand: 'Revesderecho Cotton', code: '0078' },
      { id: 'rdc_0013', name: 'Rosa Viejo', hex: '#CC8B96', brand: 'Revesderecho Cotton', code: '0013' },
      { id: 'rdc_0021', name: 'Celeste', hex: '#8ABBD8', brand: 'Revesderecho Cotton', code: '0021' },
      { id: 'rdc_0081', name: 'Turquesa', hex: '#28999E', brand: 'Revesderecho Cotton', code: '0081' },
      { id: 'rdc_0002', name: 'Negro', hex: '#21201F', brand: 'Revesderecho Cotton', code: '0002' }
    ]
  },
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
  },
  {
    id: 'forest',
    name: 'Bosque & Musgo',
    colors: [
      { id: 'f_bark', name: 'Corteza', hex: '#3B2F2A' },
      { id: 'f_pine', name: 'Abeto', hex: '#26463B' },
      { id: 'f_moss', name: 'Musgo', hex: '#5C7A52' },
      { id: 'f_euc', name: 'Eucalipto', hex: '#88A692' },
      { id: 'f_lichen', name: 'Liquen', hex: '#B9C4A3' },
      { id: 'f_acorn', name: 'Bellota', hex: '#9E6F43' },
      { id: 'f_cream', name: 'Crema', hex: '#EFE7DA' }
    ]
  },
  {
    id: 'mediterranean',
    name: 'Atardecer Mediterráneo',
    colors: [
      { id: 'med_aegean', name: 'Azul Egeo', hex: '#264E70' },
      { id: 'med_cobalt', name: 'Cobalto', hex: '#3E7CB1' },
      { id: 'med_coral', name: 'Coral Quemado', hex: '#D95D39' },
      { id: 'med_tangerine', name: 'Mandarina', hex: '#F18F3B' },
      { id: 'med_gold', name: 'Sol Dorado', hex: '#F2C14E' },
      { id: 'med_olive', name: 'Olivo', hex: '#7A8B52' },
      { id: 'med_lime', name: 'Blanco Cal', hex: '#F7F3EC' }
    ]
  },
  {
    id: 'granny70s',
    name: 'Granny Retro 70s',
    colors: [
      { id: 'g_choco', name: 'Chocolate', hex: '#4A3123' },
      { id: 'g_burnt', name: 'Naranja 70s', hex: '#D15B28' },
      { id: 'g_mustard', name: 'Mostaza', hex: '#DBA12B' },
      { id: 'g_avocado', name: 'Palta', hex: '#738236' },
      { id: 'g_teal', name: 'Turquesa Retro', hex: '#2C7A7B' },
      { id: 'g_rust', name: 'Óxido', hex: '#A43E2B' },
      { id: 'g_ecru', name: 'Crudo Vintage', hex: '#EDE2CE' }
    ]
  },
  {
    id: 'baby',
    name: 'Bebé & Ajuar',
    colors: [
      { id: 'b_pearl', name: 'Gris Perla', hex: '#8A8F99' },
      { id: 'b_cloud', name: 'Celeste Nube', hex: '#9EC5E6' },
      { id: 'b_rose', name: 'Rosa Talco', hex: '#EBB9C6' },
      { id: 'b_mint', name: 'Menta Bebé', hex: '#A7D8C9' },
      { id: 'b_vanilla', name: 'Vainilla', hex: '#F6E3A6' },
      { id: 'b_lilac', name: 'Lila Suave', hex: '#C7B8E3' },
      { id: 'b_milk', name: 'Blanco Leche', hex: '#FBF8F3' }
    ]
  },
  {
    id: 'autumn',
    name: 'Otoño & Especias',
    colors: [
      { id: 'au_plum', name: 'Ciruela Oscura', hex: '#58293A' },
      { id: 'au_cinnamon', name: 'Canela', hex: '#9E4B2E' },
      { id: 'au_pumpkin', name: 'Calabaza', hex: '#D4732B' },
      { id: 'au_amber', name: 'Ámbar', hex: '#DFAA46' },
      { id: 'au_olive', name: 'Verde Oliva', hex: '#636B3D' },
      { id: 'au_hazelnut', name: 'Avellana', hex: '#A68160' },
      { id: 'au_oat', name: 'Avena', hex: '#E8DEC8' }
    ]
  },
  {
    id: 'lavender',
    name: 'Lavanda & Provenza',
    colors: [
      { id: 'lv_deep', name: 'Violeta Profundo', hex: '#4B3A6B' },
      { id: 'lv_lav', name: 'Lavanda', hex: '#8570B3' },
      { id: 'lv_lilac', name: 'Lila', hex: '#B9A6DC' },
      { id: 'lv_mauve', name: 'Malva', hex: '#B87A96' },
      { id: 'lv_sage', name: 'Romero', hex: '#7D9681' },
      { id: 'lv_stone', name: 'Piedra Clara', hex: '#C7BFB5' },
      { id: 'lv_ivory', name: 'Marfil', hex: '#F5EFE6' }
    ]
  },
  {
    id: 'coastal',
    name: 'Marino & Costa',
    colors: [
      { id: 'co_navy', name: 'Azul Marino', hex: '#1B365D' },
      { id: 'co_petrol', name: 'Petróleo', hex: '#28667A' },
      { id: 'co_aqua', name: 'Agua Marina', hex: '#4FA3A5' },
      { id: 'co_foam', name: 'Espuma', hex: '#A8D8D8' },
      { id: 'co_sand', name: 'Arena', hex: '#DECBB1' },
      { id: 'co_shell', name: 'Caracol', hex: '#E58A73' },
      { id: 'co_salt', name: 'Blanco Sal', hex: '#F8F9FA' }
    ]
  },
  {
    id: 'boho_neutrals',
    name: 'Boho & Neutros',
    colors: [
      { id: 'bn_charcoal', name: 'Carbón', hex: '#2D2A28' },
      { id: 'bn_espresso', name: 'Espresso', hex: '#54433A' },
      { id: 'bn_taupe', name: 'Topo', hex: '#87766A' },
      { id: 'bn_latte', name: 'Café con Leche', hex: '#B59B84' },
      { id: 'bn_sand', name: 'Yute', hex: '#D1BEA8' },
      { id: 'bn_linen', name: 'Lino', hex: '#E8DFD3' },
      { id: 'bn_bone', name: 'Hueso', hex: '#F7F3EC' }
    ]
  },
  {
    id: 'neon_pop',
    name: 'Neón & Pop',
    colors: [
      { id: 'np_black', name: 'Negro', hex: '#1A1A1F' },
      { id: 'np_magenta', name: 'Fucsia Pop', hex: '#E82E8A' },
      { id: 'np_electric', name: 'Violeta Eléctrico', hex: '#7B3FE4' },
      { id: 'np_cyan', name: 'Cian Vivo', hex: '#00B4D8' },
      { id: 'np_lime', name: 'Lima', hex: '#80D42B' },
      { id: 'np_yellow', name: 'Amarillo Flúor', hex: '#FFD60A' },
      { id: 'np_white', name: 'Blanco Puro', hex: '#FFFFFF' }
    ]
  },
  {
    id: 'winter_festive',
    name: 'Navidad & Invierno',
    colors: [
      { id: 'wf_crimson', name: 'Rojo Carmesí', hex: '#B02A30' },
      { id: 'wf_burgundy', name: 'Borgoña', hex: '#6E1D2A' },
      { id: 'wf_fir', name: 'Verde Pino', hex: '#1F4D3A' },
      { id: 'wf_holly', name: 'Muérdago', hex: '#4B7F52' },
      { id: 'wf_gold', name: 'Dorado', hex: '#D4A136' },
      { id: 'wf_ice', name: 'Azul Hielo', hex: '#9EC1D6' },
      { id: 'wf_snow', name: 'Nieve', hex: '#F5F7F9' }
    ]
  }
];

export type CanvasMode = 'GRID_ROWS' | 'RADIAL_ROUNDS' | 'FREEFORM';
export type SymmetryMode = 'NONE' | 'HORIZONTAL' | 'VERTICAL' | 'QUAD' | 'RADIAL';
export type EditorTool = 'DRAW' | 'ERASE' | 'SELECT' | 'EYEDROPPER' | 'PAN';

export const CANVAS_MODE_LABELS: Record<CanvasMode, { label: string; short: string; desc: string }> = {
  RADIAL_ROUNDS: { label: 'En redondo (Radial)', short: 'En redondo', desc: 'Mandalas, grannies, posavasos y amigurumis' },
  GRID_ROWS: { label: 'Filas (Cuadrícula)', short: 'En filas', desc: 'Paños, bufandas, filet y tapestry' },
  FREEFORM: { label: 'Lienzo libre', short: 'Libre', desc: 'Coloca símbolos en cualquier posición y ángulo' }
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
