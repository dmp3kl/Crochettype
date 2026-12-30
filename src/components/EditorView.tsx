import React, { useEffect, useMemo, useState } from 'react';
import {
  ArrowLeft,
  CircleDot,
  Eraser,
  FlipHorizontal2,
  Grid,
  Hand,
  Image as ImageIcon,
  Layers,
  Maximize2,
  MousePointer,
  PenTool,
  Pipette,
  Play,
  Plus,
  Redo2,
  RotateCcw,
  RotateCw,
  Share2,
  Trash2,
  Undo2
} from 'lucide-react';
import { ImageConversionResult } from '../engine/imageToChart';
import {
  CrochetProject,
  EditorTool,
  STITCH_BY_TYPE,
  STITCH_CATALOG,
  STITCH_CATEGORIES,
  SYMMETRY_LABELS,
  StitchCategory,
  StitchType,
  SymmetryMode,
  YarnColor,
  formatYarnLabel,
  getActiveLayer,
  getColor
} from '../model/types';
import { ChartCanvas, Viewport } from './ChartCanvas';
import {
  ExportModal,
  FillRoundModal,
  LayersModal,
  PaletteModal,
  PhotoToChartModal,
  SymmetryModal
} from './EditorModals';
import { StitchIcon } from './StitchIcon';

interface EditorViewProps {
  project: CrochetProject;
  canUndo: boolean;
  canRedo: boolean;
  tool: EditorTool;
  selectedStitchType: StitchType;
  selectedColorId: string;
  selectedPlacedId: string | null;
  showGuides: boolean;
  showSymmetryAxes: boolean;
  onBack: () => void;
  onOpenCrochetMode: () => void;
  onUndo: () => void;
  onRedo: () => void;
  onSetTool: (tool: EditorTool) => void;
  onSetStitchType: (type: StitchType) => void;
  onSetColor: (colorId: string) => void;
  onToggleGuides: () => void;
  onToggleSymmetryAxes: () => void;
  onWorldTap: (wx: number, wy: number) => void;
  onWorldDragPaint: (wx: number, wy: number) => void;
  onRotateSelected: (delta: number) => void;
  onDeleteSelected: () => void;
  onFillRadialRound: (round: number, count: number) => void;
  onSetSymmetry: (mode: SymmetryMode, radialOrder?: number) => void;
  onAddLayer: (name: string) => void;
  onSelectLayer: (id: string) => void;
  onToggleLayerVis: (id: string) => void;
  onToggleLayerLock: (id: string) => void;
  onLayerOpacity: (id: string, op: number) => void;
  onMoveLayer: (id: string, delta: number) => void;
  onDeleteLayer: (id: string) => void;
  onApplyCuratedPalette: (paletteId: string, replace: boolean) => void;
  onApplyCustomPalette: (colors: YarnColor[], label: string, replace: boolean) => void;
  onAddCustomColor: (name: string, hex: string, brand?: string, code?: string) => void;
  onRemoveColor: (colorId: string) => void;
  onApplyPhoto: (result: ImageConversionResult, replace: boolean) => void;
  onStatus: (msg: string) => void;
}

export const EditorView: React.FC<EditorViewProps> = ({
  project,
  canUndo,
  canRedo,
  tool,
  selectedStitchType,
  selectedColorId,
  selectedPlacedId,
  showGuides,
  showSymmetryAxes,
  onBack,
  onOpenCrochetMode,
  onUndo,
  onRedo,
  onSetTool,
  onSetStitchType,
  onSetColor,
  onToggleGuides,
  onToggleSymmetryAxes,
  onWorldTap,
  onWorldDragPaint,
  onRotateSelected,
  onDeleteSelected,
  onFillRadialRound,
  onSetSymmetry,
  onAddLayer,
  onSelectLayer,
  onToggleLayerVis,
  onToggleLayerLock,
  onLayerOpacity,
  onMoveLayer,
  onDeleteLayer,
  onApplyCuratedPalette,
  onApplyCustomPalette,
  onAddCustomColor,
  onRemoveColor,
  onApplyPhoto,
  onStatus
}) => {
  const [viewport, setViewport] = useState<Viewport>({ zoom: 1, panX: 0, panY: 0 });
  const [category, setCategory] = useState<StitchCategory>('BASIC');
  const [modal, setModal] = useState<'layers' | 'symmetry' | 'palette' | 'photo' | 'export' | 'fillRound' | null>(null);

  const activeLayer = getActiveLayer(project);
  const activeColor = getColor(project, selectedColorId);
  const totalStitches = useMemo(() => project.layers.reduce((a, l) => a + l.stitches.length, 0), [project.layers]);
  const categoryStitches = useMemo(() => STITCH_CATALOG.filter((s) => s.category === category), [category]);

  // Desktop keyboard shortcuts
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement) return;
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'z') {
        e.preventDefault();
        if (e.shiftKey) onRedo();
        else onUndo();
      } else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'y') {
        e.preventDefault();
        onRedo();
      } else if (e.key.toLowerCase() === 'b') {
        onSetTool('DRAW');
      } else if (e.key.toLowerCase() === 'e') {
        onSetTool('ERASE');
      } else if (e.key.toLowerCase() === 'v') {
        onSetTool('SELECT');
      } else if (e.key.toLowerCase() === 'h') {
        onSetTool('PAN');
      } else if (e.key === '0') {
        setViewport({ zoom: 1, panX: 0, panY: 0 });
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onUndo, onRedo, onSetTool]);

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="top-bar-left">
          <button className="icon-btn" onClick={onBack} title="Volver"><ArrowLeft size={19} /></button>
          <div style={{ minWidth: 0 }}>
            <div className="bar-title">{project.name}</div>
            <div className="bar-sub">{activeLayer.name} · {totalStitches} pts</div>
          </div>
        </div>

        <div className="top-bar-right">
          <button className="icon-btn" onClick={onUndo} disabled={!canUndo} title="Deshacer (Ctrl+Z)">
            <Undo2 size={18} />
          </button>
          <button className="icon-btn" onClick={onRedo} disabled={!canRedo} title="Rehacer (Ctrl+Y)">
            <Redo2 size={18} />
          </button>
          <button
            className="icon-btn tonal"
            onClick={onOpenCrochetMode}
            title="Modo Tejido"
            style={{ color: 'var(--primary)' }}
          >
            <Play size={18} />
          </button>
          <button className="icon-btn primary" onClick={() => setModal('export')} title="Exportar PNG / SVG / PDF">
            <Share2 size={17} />
          </button>
        </div>
      </header>

      <div style={{ position: 'relative', flex: 1, minHeight: 0, display: 'flex' }}>
        <ChartCanvas
          project={project}
          tool={tool}
          selectedStitchId={selectedPlacedId}
          showGuides={showGuides}
          showSymmetryAxes={showSymmetryAxes}
          viewport={viewport}
          onViewportChange={setViewport}
          onWorldTap={onWorldTap}
          onWorldDragPaint={onWorldDragPaint}
        />

        <div className="floating-tl">
          <button
            className={`floating-pill ${project.symmetryMode !== 'NONE' ? 'accent' : ''}`}
            onClick={() => setModal('symmetry')}
          >
            <FlipHorizontal2 size={14} />
            {project.symmetryMode === 'RADIAL'
              ? `Radial ${project.radialSymmetryOrder}×`
              : SYMMETRY_LABELS[project.symmetryMode]}
          </button>

          {project.canvasMode === 'RADIAL_ROUNDS' && (
            <button className="floating-pill accent" onClick={() => setModal('fillRound')}>
              <CircleDot size={14} />
              Llenar vuelta
            </button>
          )}
        </div>

        <div className="floating-tr">
          <button className="icon-btn tonal" onClick={onToggleGuides} title="Mostrar u ocultar guías">
            <Grid size={17} />
          </button>
          <button
            className="icon-btn tonal"
            onClick={() => setViewport({ zoom: 1, panX: 0, panY: 0 })}
            title="Centrar vista (0)"
          >
            <Maximize2 size={16} />
          </button>
          <div
            style={{
              fontSize: '0.68rem',
              fontWeight: 700,
              textAlign: 'center',
              color: 'var(--ink-muted)',
              background: 'var(--bg)',
              borderRadius: 8,
              padding: '2px 4px',
              border: '1px solid var(--outline-soft)'
            }}
          >
            {Math.round(viewport.zoom * 100)}%
          </div>
        </div>

        {selectedPlacedId && (
          <div className="selection-bar">
            <button className="icon-btn" onClick={() => onRotateSelected(-15)} title="Rotar -15°">
              <RotateCcw size={17} />
            </button>
            <button className="icon-btn" onClick={() => onRotateSelected(15)} title="Rotar +15°">
              <RotateCw size={17} />
            </button>
            <button className="icon-btn" onClick={onDeleteSelected} title="Eliminar punto" style={{ color: 'var(--danger)' }}>
              <Trash2 size={17} />
            </button>
          </div>
        )}
      </div>

      <footer className="studio-dock">
        {/* Tools + Sheets */}
        <div className="dock-row">
          <button className={`chip ${tool === 'DRAW' ? 'active' : ''}`} onClick={() => onSetTool('DRAW')}>
            <PenTool size={14} /> Dibujar
          </button>
          <button className={`chip ${tool === 'ERASE' ? 'active' : ''}`} onClick={() => onSetTool('ERASE')}>
            <Eraser size={14} /> Borrar
          </button>
          <button className={`chip ${tool === 'SELECT' ? 'active' : ''}`} onClick={() => onSetTool('SELECT')}>
            <MousePointer size={14} /> Seleccionar
          </button>
          <button className={`chip ${tool === 'EYEDROPPER' ? 'active' : ''}`} onClick={() => onSetTool('EYEDROPPER')}>
            <Pipette size={14} /> Gotero
          </button>
          <button className={`chip ${tool === 'PAN' ? 'active' : ''}`} onClick={() => onSetTool('PAN')}>
            <Hand size={14} /> Mover
          </button>
          <button className="chip" onClick={() => setModal('layers')}>
            <Layers size={14} /> Capas ({project.layers.length})
          </button>
          <button className="chip" onClick={() => setModal('photo')}>
            <ImageIcon size={14} /> Foto→Gráfico
          </button>
        </div>

        {/* Yarn Swatches */}
        <div className="dock-row" style={{ gap: 8 }}>
          {project.palette.map((yarn) => (
            <button
              key={yarn.id}
              className={`swatch ${yarn.id === selectedColorId ? 'active' : ''}`}
              style={{ background: yarn.hex }}
              title={formatYarnLabel(yarn)}
              onClick={() => onSetColor(yarn.id)}
            />
          ))}
          <button className="swatch-add" onClick={() => setModal('palette')} title="Gestionar paleta de hilos">
            <Plus size={14} />
          </button>
        </div>

        {/* Categories */}
        <div className="dock-row">
          {STITCH_CATEGORIES.map((cat) => (
            <button
              key={cat.id}
              className={`chip ${category === cat.id ? 'active' : ''}`}
              style={{ padding: '4px 10px', fontSize: '0.72rem' }}
              onClick={() => setCategory(cat.id)}
            >
              {cat.labelEs}
            </button>
          ))}
        </div>

        {/* Live Vector Stitch Picker */}
        <div className="dock-row" style={{ gap: 8 }}>
          {categoryStitches.map((meta) => (
            <button
              key={meta.type}
              className={`stitch-card ${selectedStitchType === meta.type ? 'active' : ''}`}
              title={`${meta.labelEs} (${meta.abbrEs} / ${meta.abbrEn}) — ${meta.descriptionEs}`}
              onClick={() => onSetStitchType(meta.type)}
            >
              <StitchIcon type={meta.type} color={activeColor.hex} size={30} />
              <span className="stitch-card-abbr">{meta.abbrEs}</span>
            </button>
          ))}
        </div>
      </footer>

      {modal === 'layers' && (
        <LayersModal
          project={project}
          onClose={() => setModal(null)}
          onAdd={onAddLayer}
          onSelect={onSelectLayer}
          onToggleVis={onToggleLayerVis}
          onToggleLock={onToggleLayerLock}
          onOpacity={onLayerOpacity}
          onMove={onMoveLayer}
          onDelete={onDeleteLayer}
        />
      )}

      {modal === 'symmetry' && (
        <SymmetryModal
          project={project}
          showAxes={showSymmetryAxes}
          onToggleAxes={onToggleSymmetryAxes}
          onChange={onSetSymmetry}
          onClose={() => setModal(null)}
        />
      )}

      {modal === 'palette' && (
        <PaletteModal
          project={project}
          selectedColorId={selectedColorId}
          onSelectColor={onSetColor}
          onApplyCurated={onApplyCuratedPalette}
          onApplyCustomPalette={onApplyCustomPalette}
          onAddCustom={onAddCustomColor}
          onRemoveColor={onRemoveColor}
          onClose={() => setModal(null)}
        />
      )}

      {modal === 'photo' && (
        <PhotoToChartModal
          onApply={(res, replace) => {
            onApplyPhoto(res, replace);
            setModal(null);
          }}
          onClose={() => setModal(null)}
        />
      )}

      {modal === 'fillRound' && (
        <FillRoundModal
          maxRound={project.radialRounds}
          stitchLabel={STITCH_BY_TYPE[selectedStitchType].labelEs}
          onConfirm={(round, count) => {
            onFillRadialRound(round, count);
            setModal(null);
          }}
          onClose={() => setModal(null)}
        />
      )}

      {modal === 'export' && (
        <ExportModal project={project} onStatus={onStatus} onClose={() => setModal(null)} />
      )}
    </div>
  );
};
