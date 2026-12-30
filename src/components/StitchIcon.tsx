import React, { useEffect, useRef } from 'react';
import { drawStitchOnCanvas2D, stitchToSvgGroup } from '../engine/stitchVectors';
import { calculateWorldBounds } from '../export/bounds';
import { CrochetProject, STITCH_BY_TYPE, StitchType, getColor } from '../model/types';

interface StitchIconProps {
  type: StitchType;
  color: string;
  size?: number;
}

export const StitchIcon: React.FC<StitchIconProps> = ({ type, color, size = 34 }) => {
  const meta = STITCH_BY_TYPE[type];
  const unit = (size * 0.74) / Math.max(meta.heightUnits, meta.widthUnits, 1);
  const markup = stitchToSvgGroup(type, size / 2, size / 2, unit, 0, color, 1);

  return (
    <svg
      width={size}
      height={size}
      viewBox={`0 0 ${size} ${size}`}
      aria-label={meta.labelEs}
      dangerouslySetInnerHTML={{ __html: markup }}
    />
  );
};

interface ProjectThumbnailProps {
  project: CrochetProject;
}

export const ProjectThumbnail: React.FC<ProjectThumbnailProps> = ({ project }) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const dpr = window.devicePixelRatio || 1;
    const w = 98;
    const h = 98;
    canvas.width = w * dpr;
    canvas.height = h * dpr;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    ctx.scale(dpr, dpr);
    ctx.clearRect(0, 0, w, h);

    const bounds = calculateWorldBounds(project);
    const pad = 8;
    const unit = Math.min((w - pad * 2) / bounds.width, (h - pad * 2) / bounds.height);
    const ox = (w - bounds.width * unit) / 2;
    const oy = (h - bounds.height * unit) / 2;
    const wx = (x: number) => ox + (x - bounds.minX) * unit;
    const wy = (y: number) => oy + (y - bounds.minY) * unit;

    if (project.canvasMode === 'RADIAL_ROUNDS') {
      ctx.save();
      ctx.strokeStyle = 'rgba(180, 165, 150, 0.5)';
      ctx.lineWidth = 0.8;
      ctx.setLineDash([3, 3]);
      for (let r = 1; r <= project.radialRounds; r++) {
        ctx.beginPath();
        ctx.arc(wx(0), wy(0), r * project.ringSpacing * unit, 0, Math.PI * 2);
        ctx.stroke();
      }
      ctx.restore();
    }

    for (const layer of project.layers) {
      if (!layer.visible) continue;
      for (const st of layer.stitches) {
        const yarn = getColor(project, st.colorId);
        drawStitchOnCanvas2D(ctx, st.type, wx(st.x), wy(st.y), unit * st.scale, st.rotationDeg, yarn.hex, layer.opacity);
      }
    }
  }, [project]);

  return <canvas ref={canvasRef} style={{ width: '100%', height: '100%', display: 'block' }} />;
};
