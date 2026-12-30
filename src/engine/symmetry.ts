import { PlacedStitch, SymmetryMode, uid } from '../model/types';

const DEDUP_EPS = 0.08;

export function normalizeAngle(deg: number): number {
  let r = deg % 360;
  if (r < 0) r += 360;
  return Math.abs(r - 360) < 0.001 ? 0 : r;
}

export function expandStitch(
  base: PlacedStitch,
  mode: SymmetryMode,
  radialOrder = 6
): PlacedStitch[] {
  const candidates: PlacedStitch[] = [];

  if (mode === 'NONE') {
    candidates.push(base);
  } else if (mode === 'HORIZONTAL') {
    candidates.push(base, {
      ...base,
      id: uid('st'),
      x: -base.x,
      rotationDeg: normalizeAngle(-base.rotationDeg)
    });
  } else if (mode === 'VERTICAL') {
    candidates.push(base, {
      ...base,
      id: uid('st'),
      y: -base.y,
      rotationDeg: normalizeAngle(180 - base.rotationDeg)
    });
  } else if (mode === 'QUAD') {
    candidates.push(
      base,
      { ...base, id: uid('st'), x: -base.x, rotationDeg: normalizeAngle(-base.rotationDeg) },
      { ...base, id: uid('st'), y: -base.y, rotationDeg: normalizeAngle(180 - base.rotationDeg) },
      { ...base, id: uid('st'), x: -base.x, y: -base.y, rotationDeg: normalizeAngle(base.rotationDeg + 180) }
    );
  } else if (mode === 'RADIAL') {
    const n = Math.max(2, Math.min(24, Math.round(radialOrder)));
    const step = 360 / n;
    for (let k = 0; k < n; k++) {
      if (k === 0) {
        candidates.push(base);
      } else {
        const deg = step * k;
        const rad = (deg * Math.PI) / 180;
        const c = Math.cos(rad);
        const s = Math.sin(rad);
        candidates.push({
          ...base,
          id: uid('st'),
          x: base.x * c - base.y * s,
          y: base.x * s + base.y * c,
          rotationDeg: normalizeAngle(base.rotationDeg + deg)
        });
      }
    }
  }

  const unique: PlacedStitch[] = [];
  for (const cand of candidates) {
    if (!unique.some((u) => Math.hypot(u.x - cand.x, u.y - cand.y) < DEDUP_EPS)) {
      unique.push(cand);
    }
  }
  return unique;
}

export function expandPoint(
  x: number,
  y: number,
  mode: SymmetryMode,
  radialOrder = 6
): Array<[number, number]> {
  const dummy: PlacedStitch = {
    id: 'tmp',
    type: 'SINGLE_CROCHET',
    x,
    y,
    rotationDeg: 0,
    scale: 1,
    colorId: '',
    rowOrRound: 1
  };
  return expandStitch(dummy, mode, radialOrder).map((s) => [s.x, s.y]);
}
