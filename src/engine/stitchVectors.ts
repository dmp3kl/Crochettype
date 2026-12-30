import { STITCH_BY_TYPE, StitchType } from '../model/types';

export type VectorPrimitive =
  | { kind: 'line'; x1: number; y1: number; x2: number; y2: number; strokeFactor?: number }
  | { kind: 'oval'; cx: number; cy: number; rx: number; ry: number; filled?: boolean; strokeFactor?: number }
  | { kind: 'quad'; x1: number; y1: number; cx: number; cy: number; x2: number; y2: number; strokeFactor?: number }
  | { kind: 'roundRect'; left: number; top: number; right: number; bottom: number; radius: number; filled?: boolean; alphaFactor?: number; strokeFactor?: number };

export function primitivesFor(type: StitchType): VectorPrimitive[] {
  const h = STITCH_BY_TYPE[type].heightUnits;
  const top = -h * 0.44;
  const bottom = h * 0.44;

  switch (type) {
    case 'CHAIN':
      return [{ kind: 'oval', cx: 0, cy: 0, rx: 0.36, ry: 0.19, filled: false, strokeFactor: 1.05 }];

    case 'SLIP_STITCH':
      return [{ kind: 'oval', cx: 0, cy: 0, rx: 0.17, ry: 0.17, filled: true }];

    case 'SINGLE_CROCHET':
      return [
        { kind: 'line', x1: -0.3, y1: -0.3, x2: 0.3, y2: 0.3, strokeFactor: 1.15 },
        { kind: 'line', x1: 0.3, y1: -0.3, x2: -0.3, y2: 0.3, strokeFactor: 1.15 }
      ];

    case 'HALF_DOUBLE_CROCHET':
      return [
        { kind: 'line', x1: 0, y1: top, x2: 0, y2: bottom, strokeFactor: 1.1 },
        { kind: 'line', x1: -0.28, y1: top, x2: 0.28, y2: top, strokeFactor: 1.15 }
      ];

    case 'DOUBLE_CROCHET':
      return [
        { kind: 'line', x1: 0, y1: top, x2: 0, y2: bottom, strokeFactor: 1.1 },
        { kind: 'line', x1: -0.28, y1: top, x2: 0.28, y2: top, strokeFactor: 1.15 },
        { kind: 'line', x1: -0.22, y1: 0.1, x2: 0.22, y2: -0.1, strokeFactor: 1.0 }
      ];

    case 'TREBLE_CROCHET':
      return [
        { kind: 'line', x1: 0, y1: top, x2: 0, y2: bottom, strokeFactor: 1.1 },
        { kind: 'line', x1: -0.28, y1: top, x2: 0.28, y2: top, strokeFactor: 1.15 },
        { kind: 'line', x1: -0.22, y1: -0.06, x2: 0.22, y2: -0.26, strokeFactor: 1.0 },
        { kind: 'line', x1: -0.22, y1: 0.24, x2: 0.22, y2: 0.04, strokeFactor: 1.0 }
      ];

    case 'DOUBLE_TREBLE_CROCHET':
      return [
        { kind: 'line', x1: 0, y1: top, x2: 0, y2: bottom, strokeFactor: 1.1 },
        { kind: 'line', x1: -0.28, y1: top, x2: 0.28, y2: top, strokeFactor: 1.15 },
        { kind: 'line', x1: -0.22, y1: -0.22, x2: 0.22, y2: -0.4, strokeFactor: 1.0 },
        { kind: 'line', x1: -0.22, y1: 0.06, x2: 0.22, y2: -0.12, strokeFactor: 1.0 },
        { kind: 'line', x1: -0.22, y1: 0.34, x2: 0.22, y2: 0.16, strokeFactor: 1.0 }
      ];

    case 'MAGIC_RING':
      return [
        { kind: 'oval', cx: 0, cy: 0, rx: 0.44, ry: 0.44, filled: false, strokeFactor: 1.0 },
        { kind: 'oval', cx: 0, cy: 0, rx: 0.24, ry: 0.24, filled: false, strokeFactor: 0.85 },
        { kind: 'oval', cx: 0, cy: 0, rx: 0.08, ry: 0.08, filled: true }
      ];

    case 'SC_INCREASE':
      return [
        { kind: 'line', x1: 0, y1: bottom, x2: -0.32, y2: top, strokeFactor: 1.1 },
        { kind: 'line', x1: 0, y1: bottom, x2: 0.32, y2: top, strokeFactor: 1.1 },
        { kind: 'line', x1: -0.34, y1: -0.02, x2: -0.04, y2: -0.16, strokeFactor: 0.95 },
        { kind: 'line', x1: 0.34, y1: -0.02, x2: 0.04, y2: -0.16, strokeFactor: 0.95 }
      ];

    case 'SC_DECREASE':
      return [
        { kind: 'line', x1: -0.32, y1: bottom, x2: 0, y2: top, strokeFactor: 1.1 },
        { kind: 'line', x1: 0.32, y1: bottom, x2: 0, y2: top, strokeFactor: 1.1 },
        { kind: 'line', x1: -0.3, y1: 0.04, x2: 0, y2: 0.18, strokeFactor: 0.95 },
        { kind: 'line', x1: 0.3, y1: 0.04, x2: 0, y2: 0.18, strokeFactor: 0.95 }
      ];

    case 'DC_INCREASE':
      return [
        { kind: 'line', x1: 0, y1: bottom, x2: -0.28, y2: top, strokeFactor: 1.05 },
        { kind: 'line', x1: 0, y1: bottom, x2: 0.28, y2: top, strokeFactor: 1.05 },
        { kind: 'line', x1: -0.44, y1: top, x2: -0.12, y2: top, strokeFactor: 1.1 },
        { kind: 'line', x1: 0.12, y1: top, x2: 0.44, y2: top, strokeFactor: 1.1 },
        { kind: 'line', x1: -0.3, y1: 0.08, x2: -0.02, y2: -0.08, strokeFactor: 0.95 },
        { kind: 'line', x1: 0.02, y1: 0.08, x2: 0.3, y2: -0.08, strokeFactor: 0.95 }
      ];

    case 'DC_DECREASE':
      return [
        { kind: 'line', x1: -0.28, y1: bottom, x2: 0, y2: top, strokeFactor: 1.05 },
        { kind: 'line', x1: 0.28, y1: bottom, x2: 0, y2: top, strokeFactor: 1.05 },
        { kind: 'line', x1: -0.24, y1: top, x2: 0.24, y2: top, strokeFactor: 1.15 },
        { kind: 'line', x1: -0.3, y1: 0.14, x2: -0.02, y2: 0, strokeFactor: 0.95 },
        { kind: 'line', x1: 0.02, y1: 0.14, x2: 0.3, y2: 0, strokeFactor: 0.95 }
      ];

    case 'SHELL_3DC':
      return [
        { kind: 'line', x1: 0, y1: bottom, x2: -0.44, y2: top, strokeFactor: 1.0 },
        { kind: 'line', x1: 0, y1: bottom, x2: 0, y2: top, strokeFactor: 1.0 },
        { kind: 'line', x1: 0, y1: bottom, x2: 0.44, y2: top, strokeFactor: 1.0 },
        { kind: 'line', x1: -0.56, y1: top, x2: -0.32, y2: top, strokeFactor: 1.05 },
        { kind: 'line', x1: -0.14, y1: top, x2: 0.14, y2: top, strokeFactor: 1.05 },
        { kind: 'line', x1: 0.32, y1: top, x2: 0.56, y2: top, strokeFactor: 1.05 },
        { kind: 'line', x1: -0.36, y1: 0.06, x2: -0.14, y2: -0.08, strokeFactor: 0.85 },
        { kind: 'line', x1: -0.12, y1: 0.06, x2: 0.12, y2: -0.08, strokeFactor: 0.85 },
        { kind: 'line', x1: 0.14, y1: 0.06, x2: 0.36, y2: -0.08, strokeFactor: 0.85 }
      ];

    case 'CLUSTER_3DC':
      return [
        { kind: 'quad', x1: 0, y1: bottom, cx: -0.42, cy: 0, x2: 0, y2: top, strokeFactor: 1.0 },
        { kind: 'line', x1: 0, y1: bottom, x2: 0, y2: top, strokeFactor: 1.0 },
        { kind: 'quad', x1: 0, y1: bottom, cx: 0.42, cy: 0, x2: 0, y2: top, strokeFactor: 1.0 },
        { kind: 'line', x1: -0.24, y1: top, x2: 0.24, y2: top, strokeFactor: 1.15 },
        { kind: 'line', x1: -0.32, y1: 0.1, x2: 0.32, y2: -0.1, strokeFactor: 0.95 }
      ];

    case 'PUFF_STITCH':
      return [
        { kind: 'quad', x1: 0, y1: bottom, cx: -0.48, cy: 0, x2: 0, y2: top, strokeFactor: 1.0 },
        { kind: 'quad', x1: 0, y1: bottom, cx: -0.2, cy: 0, x2: 0, y2: top, strokeFactor: 0.9 },
        { kind: 'quad', x1: 0, y1: bottom, cx: 0.2, cy: 0, x2: 0, y2: top, strokeFactor: 0.9 },
        { kind: 'quad', x1: 0, y1: bottom, cx: 0.48, cy: 0, x2: 0, y2: top, strokeFactor: 1.0 },
        { kind: 'line', x1: -0.22, y1: top, x2: 0.22, y2: top, strokeFactor: 1.1 }
      ];

    case 'POPCORN_STITCH':
      return [
        { kind: 'line', x1: 0, y1: bottom, x2: -0.38, y2: top + 0.14, strokeFactor: 0.95 },
        { kind: 'line', x1: 0, y1: bottom, x2: -0.13, y2: top + 0.08, strokeFactor: 0.95 },
        { kind: 'line', x1: 0, y1: bottom, x2: 0.13, y2: top + 0.08, strokeFactor: 0.95 },
        { kind: 'line', x1: 0, y1: bottom, x2: 0.38, y2: top + 0.14, strokeFactor: 0.95 },
        { kind: 'quad', x1: -0.42, y1: top + 0.14, cx: 0, cy: top - 0.24, x2: 0.42, y2: top + 0.14, strokeFactor: 1.15 },
        { kind: 'line', x1: -0.28, y1: 0.14, x2: 0.28, y2: -0.04, strokeFactor: 0.9 }
      ];

    case 'FRONT_POST_DC':
      return [
        { kind: 'line', x1: 0, y1: top, x2: 0, y2: bottom - 0.24, strokeFactor: 1.1 },
        { kind: 'line', x1: -0.28, y1: top, x2: 0.28, y2: top, strokeFactor: 1.15 },
        { kind: 'line', x1: -0.22, y1: 0.04, x2: 0.22, y2: -0.14, strokeFactor: 1.0 },
        { kind: 'quad', x1: 0, y1: bottom - 0.24, cx: 0.3, cy: bottom - 0.1, x2: 0, y2: bottom + 0.08, strokeFactor: 1.1 }
      ];

    case 'BACK_POST_DC':
      return [
        { kind: 'line', x1: 0, y1: top, x2: 0, y2: bottom - 0.24, strokeFactor: 1.1 },
        { kind: 'line', x1: -0.28, y1: top, x2: 0.28, y2: top, strokeFactor: 1.15 },
        { kind: 'line', x1: -0.22, y1: 0.04, x2: 0.22, y2: -0.14, strokeFactor: 1.0 },
        { kind: 'quad', x1: 0, y1: bottom - 0.24, cx: -0.3, cy: bottom - 0.1, x2: 0, y2: bottom + 0.08, strokeFactor: 1.1 }
      ];

    case 'PICOT':
      return [
        { kind: 'oval', cx: 0, cy: bottom - 0.12, rx: 0.11, ry: 0.11, filled: true },
        { kind: 'oval', cx: -0.2, cy: 0.06, rx: 0.13, ry: 0.08, filled: false, strokeFactor: 0.9 },
        { kind: 'oval', cx: 0, cy: top + 0.14, rx: 0.13, ry: 0.09, filled: false, strokeFactor: 0.9 },
        { kind: 'oval', cx: 0.2, cy: 0.06, rx: 0.13, ry: 0.08, filled: false, strokeFactor: 0.9 }
      ];

    case 'COLOR_BLOCK':
      return [
        { kind: 'roundRect', left: -0.44, top: -0.44, right: 0.44, bottom: 0.44, radius: 0.14, filled: true, alphaFactor: 0.88, strokeFactor: 0.7 },
        { kind: 'line', x1: -0.2, y1: -0.16, x2: 0.2, y2: 0.16, strokeFactor: 0.55 },
        { kind: 'line', x1: 0.2, y1: -0.16, x2: -0.2, y2: 0.16, strokeFactor: 0.55 }
      ];
  }
}

export function drawStitchOnCanvas2D(
  ctx: CanvasRenderingContext2D,
  type: StitchType,
  cx: number,
  cy: number,
  unitPx: number,
  rotationDeg: number,
  hexColor: string,
  alpha = 1,
  selected = false
): void {
  const baseStroke = Math.max(1.2, Math.min(12, unitPx * 0.095));
  const primitives = primitivesFor(type);

  ctx.save();
  ctx.translate(cx, cy);
  if (rotationDeg !== 0) {
    ctx.rotate((rotationDeg * Math.PI) / 180);
  }
  ctx.lineCap = 'round';
  ctx.lineJoin = 'round';

  if (selected) {
    const padX = unitPx * 0.58;
    const padY = unitPx * STITCH_BY_TYPE[type].heightUnits * 0.54;
    ctx.fillStyle = 'rgba(196, 98, 63, 0.20)';
    ctx.strokeStyle = 'rgba(196, 98, 63, 0.85)';
    ctx.lineWidth = 1.6;
    drawRoundedRectPath(ctx, -padX, -padY, padX * 2, padY * 2, unitPx * 0.18);
    ctx.fill();
    ctx.stroke();
  }

  for (const p of primitives) {
    if (p.kind === 'line') {
      ctx.globalAlpha = type === 'COLOR_BLOCK' ? 0.35 * alpha : alpha;
      ctx.strokeStyle = type === 'COLOR_BLOCK' ? '#FFFFFF' : hexColor;
      ctx.lineWidth = baseStroke * (p.strokeFactor ?? 1);
      ctx.beginPath();
      ctx.moveTo(p.x1 * unitPx, p.y1 * unitPx);
      ctx.lineTo(p.x2 * unitPx, p.y2 * unitPx);
      ctx.stroke();
    } else if (p.kind === 'oval') {
      ctx.globalAlpha = alpha;
      ctx.beginPath();
      ctx.ellipse(p.cx * unitPx, p.cy * unitPx, p.rx * unitPx, p.ry * unitPx, 0, 0, Math.PI * 2);
      if (p.filled) {
        ctx.fillStyle = hexColor;
        ctx.fill();
      } else {
        ctx.strokeStyle = hexColor;
        ctx.lineWidth = baseStroke * (p.strokeFactor ?? 1);
        ctx.stroke();
      }
    } else if (p.kind === 'quad') {
      ctx.globalAlpha = alpha;
      ctx.strokeStyle = hexColor;
      ctx.lineWidth = baseStroke * (p.strokeFactor ?? 1);
      ctx.beginPath();
      ctx.moveTo(p.x1 * unitPx, p.y1 * unitPx);
      ctx.quadraticCurveTo(p.cx * unitPx, p.cy * unitPx, p.x2 * unitPx, p.y2 * unitPx);
      ctx.stroke();
    } else if (p.kind === 'roundRect') {
      const x = p.left * unitPx;
      const y = p.top * unitPx;
      const w = (p.right - p.left) * unitPx;
      const h = (p.bottom - p.top) * unitPx;
      const r = p.radius * unitPx;
      drawRoundedRectPath(ctx, x, y, w, h, r);
      if (p.filled) {
        ctx.globalAlpha = (p.alphaFactor ?? 0.88) * alpha;
        ctx.fillStyle = hexColor;
        ctx.fill();
      }
      ctx.globalAlpha = alpha;
      ctx.strokeStyle = hexColor;
      ctx.lineWidth = baseStroke * (p.strokeFactor ?? 0.7);
      ctx.stroke();
    }
  }

  ctx.restore();
}

function drawRoundedRectPath(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  w: number,
  h: number,
  r: number
): void {
  const rad = Math.min(r, w / 2, h / 2);
  ctx.beginPath();
  ctx.moveTo(x + rad, y);
  ctx.lineTo(x + w - rad, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + rad);
  ctx.lineTo(x + w, y + h - rad);
  ctx.quadraticCurveTo(x + w, y + h, x + w - rad, y + h);
  ctx.lineTo(x + rad, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - rad);
  ctx.lineTo(x, y + rad);
  ctx.quadraticCurveTo(x, y, x + rad, y);
  ctx.closePath();
}

export function stitchToSvgGroup(
  type: StitchType,
  cx: number,
  cy: number,
  unitPx: number,
  rotationDeg: number,
  hexColor: string,
  alpha = 1
): string {
  const baseStroke = Math.max(1.2, Math.min(12, unitPx * 0.095));
  const primitives = primitivesFor(type);
  const f = (n: number) => n.toFixed(2);
  const rot = rotationDeg !== 0 ? ` rotate(${f(rotationDeg)})` : '';
  const op = alpha < 0.99 ? ` opacity="${f(alpha)}"` : '';
  const parts: string[] = [`<g transform="translate(${f(cx)},${f(cy)})${rot}"${op}>`];

  for (const p of primitives) {
    if (p.kind === 'line') {
      const stroke = type === 'COLOR_BLOCK' ? '#FFFFFF' : hexColor;
      const strokeOp = type === 'COLOR_BLOCK' ? ' stroke-opacity="0.35"' : '';
      parts.push(
        `<line x1="${f(p.x1 * unitPx)}" y1="${f(p.y1 * unitPx)}" x2="${f(p.x2 * unitPx)}" y2="${f(p.y2 * unitPx)}" stroke="${stroke}" stroke-width="${f(baseStroke * (p.strokeFactor ?? 1))}" stroke-linecap="round"${strokeOp}/>`
      );
    } else if (p.kind === 'oval') {
      if (p.filled) {
        parts.push(
          `<ellipse cx="${f(p.cx * unitPx)}" cy="${f(p.cy * unitPx)}" rx="${f(p.rx * unitPx)}" ry="${f(p.ry * unitPx)}" fill="${hexColor}"/>`
        );
      } else {
        parts.push(
          `<ellipse cx="${f(p.cx * unitPx)}" cy="${f(p.cy * unitPx)}" rx="${f(p.rx * unitPx)}" ry="${f(p.ry * unitPx)}" fill="none" stroke="${hexColor}" stroke-width="${f(baseStroke * (p.strokeFactor ?? 1))}"/>`
        );
      }
    } else if (p.kind === 'quad') {
      parts.push(
        `<path d="M ${f(p.x1 * unitPx)} ${f(p.y1 * unitPx)} Q ${f(p.cx * unitPx)} ${f(p.cy * unitPx)} ${f(p.x2 * unitPx)} ${f(p.y2 * unitPx)}" fill="none" stroke="${hexColor}" stroke-width="${f(baseStroke * (p.strokeFactor ?? 1))}" stroke-linecap="round" stroke-linejoin="round"/>`
      );
    } else if (p.kind === 'roundRect') {
      const x = p.left * unitPx;
      const y = p.top * unitPx;
      const w = (p.right - p.left) * unitPx;
      const h = (p.bottom - p.top) * unitPx;
      const r = p.radius * unitPx;
      const fillAttr = p.filled ? `fill="${hexColor}" fill-opacity="${f(p.alphaFactor ?? 0.88)}"` : 'fill="none"';
      parts.push(
        `<rect x="${f(x)}" y="${f(y)}" width="${f(w)}" height="${f(h)}" rx="${f(r)}" ${fillAttr} stroke="${hexColor}" stroke-width="${f(baseStroke * (p.strokeFactor ?? 0.7))}"/>`
      );
    }
  }

  parts.push('</g>');
  return parts.join('');
}
