import { describe, expect, it } from 'vitest';
import { createStarterTemplates } from '../data/starterTemplates';
import { HistoryManager } from '../engine/history';
import { convertRgbaGrid, extractPaletteFromRgba } from '../engine/imageToChart';
import { summarizePattern } from '../engine/patternSummary';
import { primitivesFor, stitchToSvgGroup } from '../engine/stitchVectors';
import { expandStitch } from '../engine/symmetry';
import { exportProjectToSvg } from '../export/svgExporter';
import { PlacedStitch, STITCH_CATALOG, YARN_PALETTES, formatYarnLabel } from '../model/types';

describe('SymmetryEngine', () => {
  it('mirrors horizontally and deduplicates axis points', () => {
    const off: PlacedStitch = { id: '1', type: 'DOUBLE_CROCHET', x: 2, y: 1, rotationDeg: 15, scale: 1, colorId: 'c1', rowOrRound: 1 };
    const res = expandStitch(off, 'HORIZONTAL');
    expect(res).toHaveLength(2);
    expect(res.some((s) => Math.abs(s.x + 2) < 0.01)).toBe(true);

    const onAxis = { ...off, x: 0 };
    expect(expandStitch(onAxis, 'HORIZONTAL')).toHaveLength(1);
  });

  it('expands 6-fold radial symmetry preserving radius and angles', () => {
    const base: PlacedStitch = { id: '1', type: 'SHELL_3DC', x: 0, y: -4, rotationDeg: 0, scale: 1, colorId: 'c1', rowOrRound: 2 };
    const res = expandStitch(base, 'RADIAL', 6);
    expect(res).toHaveLength(6);
    for (const s of res) {
      expect(Math.hypot(s.x, s.y)).toBeCloseTo(4, 2);
    }
    const angles = res.map((s) => Math.round(s.rotationDeg)).sort((a, b) => a - b);
    expect(angles).toEqual([0, 60, 120, 180, 240, 300]);
  });
});

describe('HistoryManager', () => {
  it('handles undo, redo, branch truncation, and capacity limit', () => {
    const h = new HistoryManager('v0', 3);
    expect(h.canUndo).toBe(false);
    h.push('v1');
    h.push('v2');
    expect(h.undo()).toBe('v1');
    expect(h.redo()).toBe('v2');
    expect(h.undo()).toBe('v1');
    h.push('v3');
    expect(h.canRedo).toBe(false);
    h.push('v4');
    expect(h.current).toBe('v4');
    expect(h.undo()).toBe('v3');
    expect(h.undo()).toBe('v1');
    expect(h.canUndo).toBe(false);
  });
});

describe('ImageToChartConverter', () => {
  it('quantizes RGBA grid and numbers crochet rows bottom-to-top', () => {
    // 2x2: top row terracotta, bottom row cream
    const rgba = new Uint8ClampedArray([
      196, 98, 63, 255, 196, 98, 63, 255,
      251, 247, 240, 255, 251, 247, 240, 255
    ]);
    const res = convertRgbaGrid(rgba, 2, 2, {
      targetCols: 2,
      maxColors: 2,
      stitchType: 'SINGLE_CROCHET',
      stitchAspectRatio: 1,
      skipNearWhiteBackground: false
    });
    expect(res.palette).toHaveLength(2);
    expect(res.layer.stitches).toHaveLength(4);
    const r1 = res.layer.stitches.filter((s) => s.rowOrRound === 1);
    const r2 = res.layer.stitches.filter((s) => s.rowOrRound === 2);
    expect(r1[0].y).toBeGreaterThan(r2[0].y);
  });

  it('extracts yarn palette from RGBA image data with brand metadata', () => {
    const rgba = new Uint8ClampedArray([
      227, 107, 44, 255, 227, 107, 44, 255,
      43, 155, 158, 255, 43, 155, 158, 255
    ]);
    const extracted = extractPaletteFromRgba(rgba, 2, 'Revesderecho');
    expect(extracted).toHaveLength(2);
    expect(extracted[0].brand).toBe('Revesderecho');
  });
});

describe('Brand Yarn Palettes', () => {
  it('includes Revesderecho Bamboo with code 0068 Orange', () => {
    const bamboo = YARN_PALETTES.find((p) => p.id === 'revesderecho_bamboo');
    expect(bamboo).toBeDefined();
    const orange = bamboo!.colors.find((c) => c.code === '0068');
    expect(orange).toBeDefined();
    expect(formatYarnLabel(orange!)).toContain('0068');
  });
});

describe('StitchVectors & SVG Export', () => {
  it('provides vector geometry for all 20 CYC stitches', () => {
    expect(STITCH_CATALOG).toHaveLength(20);
    for (const meta of STITCH_CATALOG) {
      expect(primitivesFor(meta.type).length).toBeGreaterThan(0);
      const svg = stitchToSvgGroup(meta.type, 40, 40, 24, 0, '#C4623F', 1);
      expect(svg.startsWith('<g ')).toBe(true);
      expect(svg.endsWith('</g>')).toBe(true);
    }
  });

  it('summarizes and exports valid SVG for all starter templates', () => {
    for (const template of createStarterTemplates()) {
      const summary = summarizePattern(template);
      expect(summary.totalStitches).toBeGreaterThan(0);
      expect(summary.rows.length).toBeGreaterThan(0);

      const svg = exportProjectToSvg(template);
      expect(svg).toContain('<svg ');
      expect(svg).toContain('</svg>');
      expect(svg).toContain(template.name);
      expect(svg).toContain('Leyenda de puntos y colores');
    }
  });
});
