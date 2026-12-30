import React, { useEffect, useMemo, useState } from 'react';
import { Capacitor } from '@capacitor/core';
import { Haptics, ImpactStyle } from '@capacitor/haptics';
import {
  ArrowLeft,
  CheckCircle2,
  ChevronLeft,
  ChevronRight,
  Circle,
  Minus,
  Plus,
  RotateCcw,
  Sun
} from 'lucide-react';
import { summarizePattern } from '../engine/patternSummary';
import { CrochetProject, getMaxRowOrRound } from '../model/types';
import { ChartCanvas, Viewport } from './ChartCanvas';

interface CrochetModeViewProps {
  project: CrochetProject;
  onBack: () => void;
  onSetRow: (row: number) => void;
  onStepStitch: (delta: number) => void;
  onResetStitch: () => void;
  onToggleRowCompleted: () => void;
  onRowNote: (row: number, note: string) => void;
}

async function triggerHaptic(): Promise<void> {
  try {
    if (Capacitor.isNativePlatform()) {
      await Haptics.impact({ style: ImpactStyle.Light });
    } else if (navigator.vibrate) {
      navigator.vibrate(15);
    }
  } catch {
    // Haptics unavailable
  }
}

export const CrochetModeView: React.FC<CrochetModeViewProps> = ({
  project,
  onBack,
  onSetRow,
  onStepStitch,
  onResetStitch,
  onToggleRowCompleted,
  onRowNote
}) => {
  const [viewport, setViewport] = useState<Viewport>({ zoom: 1, panX: 0, panY: 0 });
  const [keepAwake, setKeepAwake] = useState(true);

  // Screen Wake Lock API (supported in modern Chrome & Android WebView)
  useEffect(() => {
    let sentinel: { release?: () => Promise<void> } | null = null;
    if (keepAwake && 'wakeLock' in navigator) {
      const nav = navigator as unknown as { wakeLock: { request: (type: string) => Promise<{ release?: () => Promise<void> }> } };
      nav.wakeLock.request('screen').then((s) => { sentinel = s; }).catch(() => {});
    }
    return () => {
      sentinel?.release?.().catch(() => {});
    };
  }, [keepAwake]);

  const summary = useMemo(() => summarizePattern(project), [project]);
  const currentRow = project.progress.currentRowOrRound;
  const maxRow = getMaxRowOrRound(project);
  const rowPrefix = project.canvasMode === 'RADIAL_ROUNDS' ? 'Vuelta' : 'Fila';
  const rowSummary = summary.rows.find((r) => r.rowOrRound === currentRow);
  const isCompleted = project.progress.completedRows.includes(currentRow);
  const progressPct = Math.min(100, Math.round((project.progress.completedRows.length / Math.max(1, maxRow)) * 100));

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="top-bar-left">
          <button className="icon-btn" onClick={onBack} title="Volver"><ArrowLeft size={19} /></button>
          <div style={{ minWidth: 0 }}>
            <div className="bar-title">Modo Tejido</div>
            <div className="bar-sub">{project.name} · Ganchillo {project.hookSizeMm}</div>
          </div>
        </div>
        <div className="top-bar-right">
          <button
            className={`icon-btn ${keepAwake ? 'tonal' : ''}`}
            style={{ color: keepAwake ? 'var(--primary)' : 'var(--ink-muted)' }}
            onClick={() => setKeepAwake((v) => !v)}
            title="Mantener pantalla encendida"
          >
            <Sun size={18} />
          </button>
        </div>
      </header>

      <div className="progress-track">
        <div className="progress-fill" style={{ width: `${progressPct}%` }} />
      </div>

      <div style={{ position: 'relative', flex: 1, minHeight: 0, display: 'flex' }}>
        <ChartCanvas
          project={project}
          tool="PAN"
          selectedStitchId={null}
          showGuides={true}
          showSymmetryAxes={false}
          viewport={viewport}
          onViewportChange={setViewport}
          highlightRowOrRound={currentRow}
          readOnlyPanZoom={true}
        />
        <div className="floating-tl">
          <span className="floating-pill">
            {project.progress.completedRows.length}/{maxRow} completadas ({progressPct}%)
          </span>
        </div>
      </div>

      <footer className="crochet-deck">
        <div className="crochet-row-nav">
          <button
            className="icon-btn tonal"
            disabled={currentRow <= 1}
            onClick={() => {
              triggerHaptic();
              onSetRow(currentRow - 1);
            }}
          >
            <ChevronLeft size={20} />
          </button>

          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <strong style={{ fontSize: '1.15rem' }}>{rowPrefix} {currentRow} / {maxRow}</strong>
            <button
              className="icon-btn"
              onClick={() => {
                triggerHaptic();
                onToggleRowCompleted();
              }}
              title="Marcar fila/vuelta como completada"
              style={{ color: isCompleted ? 'var(--secondary)' : 'var(--ink-muted)' }}
            >
              {isCompleted ? <CheckCircle2 size={22} /> : <Circle size={22} />}
            </button>
          </div>

          <button
            className="icon-btn tonal"
            disabled={currentRow >= maxRow}
            onClick={() => {
              triggerHaptic();
              onSetRow(currentRow + 1);
            }}
          >
            <ChevronRight size={20} />
          </button>
        </div>

        <div className="instruction-box">
          {rowSummary?.readableInstructionEs ?? `${rowPrefix} ${currentRow}: sin puntos registrados`}
        </div>

        <div className="counter-row">
          <button
            className="btn btn-tonal"
            style={{ height: 50, minWidth: 58 }}
            onClick={() => {
              triggerHaptic();
              onStepStitch(-1);
            }}
          >
            <Minus size={20} />
          </button>

          <div className="counter-readout">
            <div className="counter-num">
              {rowSummary && rowSummary.totalStitches > 0
                ? `${project.progress.currentStitchIndex} / ${rowSummary.totalStitches}`
                : project.progress.currentStitchIndex}
            </div>
            <div style={{ fontSize: '0.7rem', color: 'var(--ink-muted)' }}>Contador de puntos</div>
          </div>

          <button className="icon-btn" onClick={onResetStitch} title="Reiniciar contador">
            <RotateCcw size={18} />
          </button>

          <button
            className="btn btn-primary"
            style={{ height: 50, minWidth: 82 }}
            onClick={() => {
              triggerHaptic();
              onStepStitch(1);
            }}
          >
            <Plus size={22} />
          </button>
        </div>

        <input
          className="text-input"
          placeholder={`Nota rápida para ${rowPrefix} ${currentRow}...`}
          value={project.progress.rowNotes[currentRow] ?? ''}
          onChange={(e) => onRowNote(currentRow, e.target.value)}
        />
      </footer>
    </div>
  );
};
