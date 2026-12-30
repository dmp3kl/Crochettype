import React, { useCallback, useEffect, useRef } from 'react';
import { drawStitchOnCanvas2D } from '../engine/stitchVectors';
import { CrochetProject, EditorTool, getColor, gridToWorld } from '../model/types';

export interface Viewport {
  zoom: number;
  panX: number;
  panY: number;
}

interface ChartCanvasProps {
  project: CrochetProject;
  tool: EditorTool;
  selectedStitchId: string | null;
  showGuides: boolean;
  showSymmetryAxes: boolean;
  viewport: Viewport;
  onViewportChange: (next: Viewport) => void;
  highlightRowOrRound?: number | null;
  readOnlyPanZoom?: boolean;
  onWorldTap?: (wx: number, wy: number) => void;
  onWorldDragPaint?: (wx: number, wy: number) => void;
}

const BASE_UNIT_PX = 42;

export const ChartCanvas: React.FC<ChartCanvasProps> = ({
  project,
  tool,
  selectedStitchId,
  showGuides,
  showSymmetryAxes,
  viewport,
  onViewportChange,
  highlightRowOrRound = null,
  readOnlyPanZoom = false,
  onWorldTap,
  onWorldDragPaint
}) => {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const pointersRef = useRef<Map<number, { x: number; y: number }>>(new Map());
  const gestureRef = useRef<{
    downX: number;
    downY: number;
    moved: number;
    isMulti: boolean;
    lastPinchDist: number | null;
    lastPinchMid: { x: number; y: number } | null;
    lastPaintWorld: [number, number] | null;
  }>({
    downX: 0,
    downY: 0,
    moved: 0,
    isMulti: false,
    lastPinchDist: null,
    lastPinchMid: null,
    lastPaintWorld: null
  });

  const screenToWorld = useCallback(
    (clientX: number, clientY: number): [number, number] => {
      const rect = containerRef.current?.getBoundingClientRect();
      if (!rect) return [0, 0];
      const lx = clientX - rect.left;
      const ly = clientY - rect.top;
      const unit = BASE_UNIT_PX * viewport.zoom;
      const cx = rect.width / 2 + viewport.panX;
      const cy = rect.height / 2 + viewport.panY;
      return [(lx - cx) / unit, (ly - cy) / unit];
    },
    [viewport]
  );

  // Render loop on changes & resize
  const draw = useCallback(() => {
    const container = containerRef.current;
    const canvas = canvasRef.current;
    if (!container || !canvas) return;

    const rect = container.getBoundingClientRect();
    const dpr = window.devicePixelRatio || 1;
    const w = Math.max(1, Math.floor(rect.width));
    const h = Math.max(1, Math.floor(rect.height));
    if (canvas.width !== Math.floor(w * dpr) || canvas.height !== Math.floor(h * dpr)) {
      canvas.width = Math.floor(w * dpr);
      canvas.height = Math.floor(h * dpr);
    }

    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const styles = getComputedStyle(document.documentElement);
    const bgHex = styles.getPropertyValue('--surface-card').trim() || '#FFFFFF';
    const guideHex = styles.getPropertyValue('--outline-soft').trim() || '#E5DACB';
    const strongGuideHex = styles.getPropertyValue('--outline').trim() || '#D4C7B7';
    const primaryHex = styles.getPropertyValue('--primary').trim() || '#C4623F';
    const mutedHex = styles.getPropertyValue('--ink-muted').trim() || '#6D625A';

    ctx.save();
    ctx.scale(dpr, dpr);
    ctx.fillStyle = bgHex;
    ctx.fillRect(0, 0, w, h);

    const unit = BASE_UNIT_PX * viewport.zoom;
    const ox = w / 2 + viewport.panX;
    const oy = h / 2 + viewport.panY;
    const wx = (x: number) => ox + x * unit;
    const wy = (y: number) => oy + y * unit;

    // 1. Guides
    if (showGuides) {
      if (project.canvasMode === 'GRID_ROWS') {
        const yTop = wy(((project.gridRows - 1) / 2 - (project.gridRows - 1) - 0.5) * project.stitchAspectRatio);
        const yBot = wy(((project.gridRows - 1) / 2 + 0.5) * project.stitchAspectRatio);
        const xLeft = wx(-project.gridCols / 2);
        const xRight = wx(project.gridCols / 2);

        if (highlightRowOrRound !== null && highlightRowOrRound >= 1 && highlightRowOrRound <= project.gridRows) {
          const [, rowCenterY] = gridToWorld(project, 0, highlightRowOrRound);
          const halfBand = 0.5 * project.stitchAspectRatio * unit;
          ctx.fillStyle = 'rgba(196, 98, 63, 0.14)';
          ctx.fillRect(xLeft, wy(rowCenterY) - halfBand, xRight - xLeft, halfBand * 2);
        }

        for (let c = 0; c <= project.gridCols; c++) {
          const x = wx(c - project.gridCols / 2);
          ctx.strokeStyle = c % 5 === 0 ? strongGuideHex : guideHex;
          ctx.lineWidth = c % 5 === 0 ? 1.5 : 1;
          ctx.beginPath();
          ctx.moveTo(x, yTop);
          ctx.lineTo(x, yBot);
          ctx.stroke();
        }
        for (let r = 0; r <= project.gridRows; r++) {
          const y = wy(((project.gridRows - 1) / 2 - r + 0.5) * project.stitchAspectRatio);
          ctx.strokeStyle = r % 5 === 0 ? strongGuideHex : guideHex;
          ctx.lineWidth = r % 5 === 0 ? 1.5 : 1;
          ctx.beginPath();
          ctx.moveTo(xLeft, y);
          ctx.lineTo(xRight, y);
          ctx.stroke();
        }

        if (unit > 18) {
          ctx.fillStyle = mutedHex;
          ctx.font = `500 ${Math.max(10, Math.min(14, unit * 0.32))}px sans-serif`;
          ctx.textBaseline = 'middle';
          for (let r = 1; r <= project.gridRows; r++) {
            const [, rowY] = gridToWorld(project, 0, r);
            const label = String(r);
            const lx = r % 2 === 1 ? xRight + 8 : xLeft - ctx.measureText(label).width - 8;
            ctx.fillText(label, lx, wy(rowY));
          }
        }
      } else if (project.canvasMode === 'RADIAL_ROUNDS') {
        for (let round = 1; round <= project.radialRounds; round++) {
          const radius = round * project.ringSpacing * unit;
          const isHigh = highlightRowOrRound === round;
          ctx.save();
          ctx.strokeStyle = isHigh ? primaryHex : guideHex;
          ctx.lineWidth = isHigh ? 2.6 : 1.2;
          if (!isHigh) ctx.setLineDash([7, 6]);
          ctx.beginPath();
          ctx.arc(ox, oy, radius, 0, Math.PI * 2);
          ctx.stroke();
          ctx.restore();

          if (unit > 16) {
            ctx.fillStyle = isHigh ? primaryHex : mutedHex;
            ctx.font = `600 ${Math.max(10, Math.min(13, unit * 0.28))}px sans-serif`;
            ctx.fillText(`V${round}`, ox + 6, oy - radius - 4);
          }
        }
        ctx.fillStyle = strongGuideHex;
        ctx.beginPath();
        ctx.arc(ox, oy, 3.2, 0, Math.PI * 2);
        ctx.fill();
      } else {
        ctx.fillStyle = guideHex;
        for (let gx = -16; gx <= 16; gx++) {
          for (let gy = -16; gy <= 16; gy++) {
            ctx.beginPath();
            ctx.arc(wx(gx), wy(gy), 1.6, 0, Math.PI * 2);
            ctx.fill();
          }
        }
      }
    }

    // 2. Symmetry Axes
    if (showSymmetryAxes && !readOnlyPanZoom && project.symmetryMode !== 'NONE') {
      ctx.save();
      ctx.strokeStyle = primaryHex;
      ctx.globalAlpha = 0.42;
      ctx.lineWidth = 1.6;
      ctx.setLineDash([10, 7]);
      const span = Math.max(w, h) * 1.2;
      if (project.symmetryMode === 'HORIZONTAL' || project.symmetryMode === 'QUAD') {
        ctx.beginPath();
        ctx.moveTo(ox, oy - span);
        ctx.lineTo(ox, oy + span);
        ctx.stroke();
      }
      if (project.symmetryMode === 'VERTICAL' || project.symmetryMode === 'QUAD') {
        ctx.beginPath();
        ctx.moveTo(ox - span, oy);
        ctx.lineTo(ox + span, oy);
        ctx.stroke();
      }
      if (project.symmetryMode === 'RADIAL') {
        const n = Math.max(2, Math.min(16, project.radialSymmetryOrder));
        const rMax = (project.radialRounds + 1.2) * project.ringSpacing * unit;
        for (let k = 0; k < n; k++) {
          const rad = (((360 / n) * k - 90) * Math.PI) / 180;
          ctx.beginPath();
          ctx.moveTo(ox, oy);
          ctx.lineTo(ox + Math.cos(rad) * rMax, oy + Math.sin(rad) * rMax);
          ctx.stroke();
        }
      }
      ctx.restore();
    }

    // 3. Stitches layer by layer
    for (const layer of project.layers) {
      if (!layer.visible) continue;
      for (const st of layer.stitches) {
        const yarn = getColor(project, st.colorId);
        const dim = highlightRowOrRound !== null && st.rowOrRound !== highlightRowOrRound ? 0.18 : 1;
        drawStitchOnCanvas2D(
          ctx,
          st.type,
          wx(st.x),
          wy(st.y),
          unit * st.scale,
          st.rotationDeg,
          yarn.hex,
          Math.max(0.08, Math.min(1, layer.opacity * dim)),
          !readOnlyPanZoom && st.id === selectedStitchId
        );
      }
    }

    ctx.restore();
  }, [project, selectedStitchId, showGuides, showSymmetryAxes, viewport, highlightRowOrRound, readOnlyPanZoom]);

  useEffect(() => {
    draw();
  }, [draw]);

  useEffect(() => {
    const el = containerRef.current;
    if (!el) return;
    const ro = new ResizeObserver(() => draw());
    ro.observe(el);
    return () => ro.disconnect();
  }, [draw]);

  const handleWheel = (e: React.WheelEvent<HTMLDivElement>) => {
    e.preventDefault();
    const factor = e.deltaY < 0 ? 1.12 : 0.89;
    const nextZoom = Math.max(0.28, Math.min(4.5, viewport.zoom * factor));
    const rect = containerRef.current?.getBoundingClientRect();
    if (!rect) {
      onViewportChange({ ...viewport, zoom: nextZoom });
      return;
    }
    const mx = e.clientX - rect.left - rect.width / 2;
    const my = e.clientY - rect.top - rect.height / 2;
    const scaleRatio = nextZoom / viewport.zoom;
    onViewportChange({
      zoom: nextZoom,
      panX: mx - (mx - viewport.panX) * scaleRatio,
      panY: my - (my - viewport.panY) * scaleRatio
    });
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    (e.currentTarget as HTMLDivElement).setPointerCapture(e.pointerId);
    pointersRef.current.set(e.pointerId, { x: e.clientX, y: e.clientY });

    if (pointersRef.current.size === 1) {
      gestureRef.current = {
        downX: e.clientX,
        downY: e.clientY,
        moved: 0,
        isMulti: false,
        lastPinchDist: null,
        lastPinchMid: null,
        lastPaintWorld: null
      };
    } else if (pointersRef.current.size === 2) {
      const pts = Array.from(pointersRef.current.values());
      gestureRef.current.isMulti = true;
      gestureRef.current.lastPinchDist = Math.hypot(pts[1].x - pts[0].x, pts[1].y - pts[0].y);
      gestureRef.current.lastPinchMid = { x: (pts[0].x + pts[1].x) / 2, y: (pts[0].y + pts[1].y) / 2 };
    }
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    const prev = pointersRef.current.get(e.pointerId);
    if (!prev) return;
    const dx = e.clientX - prev.x;
    const dy = e.clientY - prev.y;
    pointersRef.current.set(e.pointerId, { x: e.clientX, y: e.clientY });

    if (pointersRef.current.size >= 2) {
      const pts = Array.from(pointersRef.current.values());
      const dist = Math.hypot(pts[1].x - pts[0].x, pts[1].y - pts[0].y);
      const mid = { x: (pts[0].x + pts[1].x) / 2, y: (pts[0].y + pts[1].y) / 2 };
      const prevDist = gestureRef.current.lastPinchDist ?? dist;
      const prevMid = gestureRef.current.lastPinchMid ?? mid;
      const zoomFactor = prevDist > 4 ? dist / prevDist : 1;
      onViewportChange({
        zoom: Math.max(0.28, Math.min(4.5, viewport.zoom * zoomFactor)),
        panX: viewport.panX + (mid.x - prevMid.x),
        panY: viewport.panY + (mid.y - prevMid.y)
      });
      gestureRef.current.lastPinchDist = dist;
      gestureRef.current.lastPinchMid = mid;
      return;
    }

    gestureRef.current.moved += Math.hypot(dx, dy);
    const isMiddlePan = e.buttons === 4 || e.buttons === 2;
    if (readOnlyPanZoom || tool === 'PAN' || isMiddlePan) {
      onViewportChange({ ...viewport, panX: viewport.panX + dx, panY: viewport.panY + dy });
      return;
    }

    if ((tool === 'DRAW' || tool === 'ERASE') && !gestureRef.current.isMulti && gestureRef.current.moved > 10) {
      const [wx, wy] = screenToWorld(e.clientX, e.clientY);
      const lp = gestureRef.current.lastPaintWorld;
      if (!lp || Math.hypot(wx - lp[0], wy - lp[1]) > 0.62) {
        onWorldDragPaint?.(wx, wy);
        gestureRef.current.lastPaintWorld = [wx, wy];
      }
    }
  };

  const handlePointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    pointersRef.current.delete(e.pointerId);
    if (pointersRef.current.size === 0) {
      if (!gestureRef.current.isMulti && !readOnlyPanZoom && gestureRef.current.moved <= 10 && e.button === 0) {
        const [wx, wy] = screenToWorld(e.clientX, e.clientY);
        onWorldTap?.(wx, wy);
      }
      gestureRef.current.lastPinchDist = null;
      gestureRef.current.lastPinchMid = null;
      gestureRef.current.lastPaintWorld = null;
    }
  };

  const cursor = readOnlyPanZoom || tool === 'PAN' ? 'grab' : tool === 'DRAW' ? 'crosshair' : 'pointer';

  return (
    <div
      ref={containerRef}
      className="canvas-stage"
      style={{ cursor }}
      onWheel={handleWheel}
      onPointerDown={handlePointerDown}
      onPointerMove={handlePointerMove}
      onPointerUp={handlePointerUp}
      onPointerCancel={handlePointerUp}
      onContextMenu={(e) => e.preventDefault()}
    >
      <canvas ref={canvasRef} />
    </div>
  );
};
