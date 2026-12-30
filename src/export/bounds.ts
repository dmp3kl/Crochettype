import { CrochetProject, STITCH_BY_TYPE, getAllVisibleStitches, gridToWorld } from '../model/types';

export interface WorldBounds {
  minX: number;
  maxX: number;
  minY: number;
  maxY: number;
  width: number;
  height: number;
}

export interface ExportOptions {
  includeGuides: boolean;
  includeLegend: boolean;
  includeRowSummary: boolean;
  backgroundHex?: string;
}

export const DEFAULT_EXPORT_OPTIONS: ExportOptions = {
  includeGuides: true,
  includeLegend: true,
  includeRowSummary: true,
  backgroundHex: '#FBF7F0'
};

export function calculateWorldBounds(project: CrochetProject): WorldBounds {
  let minX = Infinity;
  let maxX = -Infinity;
  let minY = Infinity;
  let maxY = -Infinity;

  const visible = getAllVisibleStitches(project);
  for (const { stitch } of visible) {
    const meta = STITCH_BY_TYPE[stitch.type];
    const hw = meta.widthUnits * stitch.scale * 0.7;
    const hh = meta.heightUnits * stitch.scale * 0.7;
    if (stitch.x - hw < minX) minX = stitch.x - hw;
    if (stitch.x + hw > maxX) maxX = stitch.x + hw;
    if (stitch.y - hh < minY) minY = stitch.y - hh;
    if (stitch.y + hh > maxY) maxY = stitch.y + hh;
  }

  if (project.canvasMode === 'GRID_ROWS') {
    const [gx0, gyTop] = gridToWorld(project, 0, project.gridRows);
    const [gx1, gyBot] = gridToWorld(project, project.gridCols - 1, 1);
    minX = Math.min(minX, gx0 - 0.8);
    maxX = Math.max(maxX, gx1 + 0.8);
    minY = Math.min(minY, gyTop - 0.8);
    maxY = Math.max(maxY, gyBot + 0.8);
  } else if (project.canvasMode === 'RADIAL_ROUNDS') {
    const maxR = project.radialRounds * project.ringSpacing + 1.1;
    minX = Math.min(minX, -maxR);
    maxX = Math.max(maxX, maxR);
    minY = Math.min(minY, -maxR);
    maxY = Math.max(maxY, maxR);
  } else if (visible.length === 0) {
    minX = -5;
    maxX = 5;
    minY = -5;
    maxY = 5;
  }

  const pad = 0.9;
  minX -= pad;
  maxX += pad;
  minY -= pad;
  maxY += pad;
  return {
    minX,
    maxX,
    minY,
    maxY,
    width: Math.max(2, maxX - minX),
    height: Math.max(2, maxY - minY)
  };
}
