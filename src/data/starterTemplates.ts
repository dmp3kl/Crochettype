import { CrochetProject, PlacedStitch, YARN_PALETTES, gridToWorld, uid } from '../model/types';

export function createStarterTemplates(): CrochetProject[] {
  return [radialMandalaTemplate(), laceRowTemplate(), tapestryHeartTemplate()];
}

function paletteById(id: string) {
  return (YARN_PALETTES.find((p) => p.id === id) ?? YARN_PALETTES[0]).colors;
}

function radialMandalaTemplate(): CrochetProject {
  const palette = paletteById('terracotta');
  const [cInk, cTerra, cOchre, cSage] = palette.map((c) => c.id);
  const spacing = 1.45;
  const now = Date.now();

  const centerStitches: PlacedStitch[] = [
    { id: uid('st'), type: 'MAGIC_RING', x: 0, y: 0, rotationDeg: 0, scale: 1, colorId: cInk, rowOrRound: 1 }
  ];

  for (let i = 0; i < 12; i++) {
    const angle = i * 30 - 90;
    const rad = (angle * Math.PI) / 180;
    centerStitches.push({
      id: uid('st'),
      type: 'SINGLE_CROCHET',
      x: Math.cos(rad) * spacing,
      y: Math.sin(rad) * spacing,
      rotationDeg: angle + 90,
      scale: 1,
      colorId: cTerra,
      rowOrRound: 1
    });
  }

  for (let i = 0; i < 24; i++) {
    const angle = i * 15 - 90;
    const rad = (angle * Math.PI) / 180;
    const isDc = i % 2 === 0;
    centerStitches.push({
      id: uid('st'),
      type: isDc ? 'DOUBLE_CROCHET' : 'CHAIN',
      x: Math.cos(rad) * spacing * 2.15,
      y: Math.sin(rad) * spacing * 2.15,
      rotationDeg: angle + 90,
      scale: 1,
      colorId: isDc ? cOchre : cInk,
      rowOrRound: 2
    });
  }

  const petalStitches: PlacedStitch[] = [];
  for (let i = 0; i < 12; i++) {
    const angle = i * 30 - 90;
    const rad = (angle * Math.PI) / 180;
    petalStitches.push({
      id: uid('st'),
      type: 'SHELL_3DC',
      x: Math.cos(rad) * spacing * 3.55,
      y: Math.sin(rad) * spacing * 3.55,
      rotationDeg: angle + 90,
      scale: 1,
      colorId: cTerra,
      rowOrRound: 3
    });
    petalStitches.push({
      id: uid('st'),
      type: 'PICOT',
      x: Math.cos(rad) * spacing * 4.75,
      y: Math.sin(rad) * spacing * 4.75,
      rotationDeg: angle + 90,
      scale: 1,
      colorId: cSage,
      rowOrRound: 4
    });
  }

  return {
    id: 'starter_mandala_sol',
    schemaVersion: 1,
    name: 'Mandala Sol (Ejemplo)',
    description: 'Posavasos radial de 4 vueltas con abanicos y borde picot.',
    canvasMode: 'RADIAL_ROUNDS',
    gridCols: 20,
    gridRows: 20,
    stitchAspectRatio: 1,
    radialRounds: 5,
    ringSpacing: spacing,
    symmetryMode: 'RADIAL',
    radialSymmetryOrder: 6,
    hookSizeMm: '3.5 mm',
    yarnWeight: 'Algodón 8/6',
    palette: [...palette],
    layers: [
      { id: 'l_center', name: 'Centro (V1-V2)', visible: true, locked: false, opacity: 1, stitches: centerStitches },
      { id: 'l_petals', name: 'Pétalos y borde (V3-V4)', visible: true, locked: false, opacity: 1, stitches: petalStitches }
    ],
    activeLayerId: 'l_petals',
    progress: { currentRowOrRound: 1, currentStitchIndex: 0, completedRows: [], rowNotes: {} },
    createdAt: now,
    updatedAt: now
  };
}

function laceRowTemplate(): CrochetProject {
  const palette = paletteById('nordic');
  const cNavy = palette[0].id;
  const cPine = palette[1].id;
  const cMustard = palette[3].id;
  const cols = 13;
  const rows = 6;
  const now = Date.now() - 1000;

  const project: CrochetProject = {
    id: 'starter_calado_filas',
    schemaVersion: 1,
    name: 'Muestra Punto Calado',
    description: 'Diagrama en filas combinando cadenetas, varetas y abanicos.',
    canvasMode: 'GRID_ROWS',
    gridCols: cols,
    gridRows: rows,
    stitchAspectRatio: 1.6,
    radialRounds: 6,
    ringSpacing: 1.4,
    symmetryMode: 'HORIZONTAL',
    radialSymmetryOrder: 6,
    hookSizeMm: '4.0 mm',
    yarnWeight: 'Algodón peinado',
    palette: [...palette],
    layers: [{ id: 'l_rows', name: 'Trama principal', visible: true, locked: false, opacity: 1, stitches: [] }],
    activeLayerId: 'l_rows',
    progress: { currentRowOrRound: 1, currentStitchIndex: 0, completedRows: [], rowNotes: {} },
    createdAt: now,
    updatedAt: now
  };

  const stitches: PlacedStitch[] = [];
  for (let c = 0; c < cols; c++) {
    const [x1, y1] = gridToWorld(project, c, 1);
    stitches.push({ id: uid('st'), type: 'CHAIN', x: x1, y: y1, rotationDeg: 0, scale: 1, colorId: cNavy, rowOrRound: 1 });
    const [x2, y2] = gridToWorld(project, c, 2);
    stitches.push({ id: uid('st'), type: 'SINGLE_CROCHET', x: x2, y: y2, rotationDeg: 0, scale: 1, colorId: cNavy, rowOrRound: 2 });
    const [x3, y3] = gridToWorld(project, c, 3);
    stitches.push({
      id: uid('st'),
      type: c % 2 === 0 ? 'DOUBLE_CROCHET' : 'CHAIN',
      x: x3,
      y: y3,
      rotationDeg: 0,
      scale: 1,
      colorId: cPine,
      rowOrRound: 3
    });
    const [x4, y4] = gridToWorld(project, c, 4);
    const t4 = c === 0 || c === cols - 1 ? 'DOUBLE_CROCHET' : c % 4 === 2 ? 'SHELL_3DC' : c % 4 === 0 ? 'SINGLE_CROCHET' : null;
    if (t4) stitches.push({ id: uid('st'), type: t4, x: x4, y: y4, rotationDeg: 0, scale: 1, colorId: cMustard, rowOrRound: 4 });
    const [x5, y5] = gridToWorld(project, c, 5);
    const t5 = c === 0 || c === cols - 1 ? 'DOUBLE_CROCHET' : c % 4 === 0 ? 'CLUSTER_3DC' : c % 2 === 1 ? 'CHAIN' : null;
    if (t5) stitches.push({ id: uid('st'), type: t5, x: x5, y: y5, rotationDeg: 0, scale: 1, colorId: cPine, rowOrRound: 5 });
  }

  project.layers[0].stitches = stitches;
  return project;
}

function tapestryHeartTemplate(): CrochetProject {
  const palette = paletteById('terracotta');
  const cInk = palette[0].id;
  const cTerra = palette[1].id;
  const cCream = palette[4].id;
  const mask = [
    '.............',
    '..xxx...xxx..',
    '.xxxxx.xxxxx.',
    '.xxxxxxxxxxx.',
    '.xxxxxxxxxxx.',
    '..xxxxxxxxx..',
    '...xxxxxxx...',
    '....xxxxx....',
    '.....xxx.....',
    '......x......',
    '.............'
  ];
  const rows = mask.length;
  const cols = mask[0].length;
  const now = Date.now() - 2000;

  const project: CrochetProject = {
    id: 'starter_tapestry_corazon',
    schemaVersion: 1,
    name: 'Tapestry Corazón',
    description: 'Cuadrícula de colorwork lista para editar o tejer en Modo Tejido.',
    canvasMode: 'GRID_ROWS',
    gridCols: cols,
    gridRows: rows,
    stitchAspectRatio: 1.0,
    radialRounds: 6,
    ringSpacing: 1.4,
    symmetryMode: 'HORIZONTAL',
    radialSymmetryOrder: 6,
    hookSizeMm: '3.0 mm',
    yarnWeight: 'Algodón 8/3',
    palette: [...palette],
    layers: [{ id: 'l_tap', name: 'Tapestry', visible: true, locked: false, opacity: 1, stitches: [] }],
    activeLayerId: 'l_tap',
    progress: { currentRowOrRound: 1, currentStitchIndex: 0, completedRows: [], rowNotes: {} },
    createdAt: now,
    updatedAt: now
  };

  const stitches: PlacedStitch[] = [];
  for (let imgY = 0; imgY < rows; imgY++) {
    const r = rows - imgY;
    for (let c = 0; c < cols; c++) {
      const [wx, wy] = gridToWorld(project, c, r);
      const isBorder = imgY === 0 || imgY === rows - 1 || c === 0 || c === cols - 1;
      const colorId = mask[imgY][c] === 'x' ? cTerra : isBorder ? cInk : cCream;
      stitches.push({ id: uid('st'), type: 'COLOR_BLOCK', x: wx, y: wy, rotationDeg: 0, scale: 1, colorId, rowOrRound: r });
    }
  }
  project.layers[0].stitches = stitches;
  return project;
}
