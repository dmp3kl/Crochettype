import {
  CrochetProject,
  PlacedStitch,
  STITCH_BY_TYPE,
  StitchType,
  YarnColor,
  formatYarnShort,
  getAllVisibleStitches,
  getColor
} from '../model/types';

export interface RowSummary {
  rowOrRound: number;
  totalStitches: number;
  readableInstructionEs: string;
}

export interface PatternSummary {
  totalStitches: number;
  byStitchType: Array<{ type: StitchType; count: number }>;
  byColor: Array<{ yarn: YarnColor; count: number }>;
  rows: RowSummary[];
}

export function summarizePattern(project: CrochetProject): PatternSummary {
  const stitches = getAllVisibleStitches(project).map((x) => x.stitch);
  const typeMap = new Map<StitchType, number>();
  const colorMap = new Map<string, number>();
  const rowMap = new Map<number, PlacedStitch[]>();

  for (const s of stitches) {
    typeMap.set(s.type, (typeMap.get(s.type) ?? 0) + 1);
    colorMap.set(s.colorId, (colorMap.get(s.colorId) ?? 0) + 1);
    const list = rowMap.get(s.rowOrRound) ?? [];
    list.push(s);
    rowMap.set(s.rowOrRound, list);
  }

  const byStitchType = Array.from(typeMap.entries()).map(([type, count]) => ({ type, count }));
  const byColor = Array.from(colorMap.entries()).map(([cid, count]) => ({
    yarn: getColor(project, cid),
    count
  }));

  const rowPrefix = project.canvasMode === 'RADIAL_ROUNDS' ? 'Vuelta' : 'Fila';
  const sortedRows = Array.from(rowMap.keys()).sort((a, b) => a - b);

  const rows: RowSummary[] = sortedRows.map((rowNum) => {
    const raw = rowMap.get(rowNum) ?? [];
    const ordered = orderStitches(project, rowNum, raw);
    const rle = buildRle(ordered, project);
    return {
      rowOrRound: rowNum,
      totalStitches: ordered.length,
      readableInstructionEs: `${rowPrefix} ${rowNum} (${ordered.length} pts): ${rle}`
    };
  });

  return {
    totalStitches: stitches.length,
    byStitchType,
    byColor,
    rows
  };
}

function orderStitches(project: CrochetProject, rowNum: number, stitches: PlacedStitch[]): PlacedStitch[] {
  const copy = [...stitches];
  if (project.canvasMode === 'RADIAL_ROUNDS') {
    return copy.sort((a, b) => {
      const aa = ((Math.atan2(a.y, a.x) * 180) / Math.PI + 450) % 360;
      const ba = ((Math.atan2(b.y, b.x) * 180) / Math.PI + 450) % 360;
      return aa - ba;
    });
  }
  if (project.canvasMode === 'GRID_ROWS') {
    return rowNum % 2 === 1 ? copy.sort((a, b) => b.x - a.x) : copy.sort((a, b) => a.x - b.x);
  }
  return copy.sort((a, b) => a.x - b.x);
}

function buildRle(ordered: PlacedStitch[], project: CrochetProject): string {
  if (ordered.length === 0) return 'Sin puntos';
  const multiColor = new Set(ordered.map((s) => s.colorId)).size > 1;
  const tokens: string[] = [];
  let i = 0;
  while (i < ordered.length) {
    const cur = ordered[i];
    let count = 1;
    while (
      i + count < ordered.length &&
      ordered[i + count].type === cur.type &&
      (!multiColor || ordered[i + count].colorId === cur.colorId)
    ) {
      count++;
    }
    const colorSuffix = multiColor ? ` [${formatYarnShort(getColor(project, cur.colorId))}]` : '';
    tokens.push(`${count} ${STITCH_BY_TYPE[cur.type].abbrEs}${colorSuffix}`);
    i += count;
  }
  return tokens.join(', ');
}
