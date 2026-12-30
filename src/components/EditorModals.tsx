import React, { useEffect, useRef, useState } from 'react';
import {
  ArrowDown,
  ArrowUp,
  Download,
  Eye,
  EyeOff,
  Image as ImageIcon,
  Lock,
  Plus,
  Trash2,
  Unlock,
  X
} from 'lucide-react';
import { ImageConversionResult, convertImageElement, extractPaletteFromImage } from '../engine/imageToChart';
import { summarizePattern } from '../engine/patternSummary';
import { drawStitchOnCanvas2D } from '../engine/stitchVectors';
import { ExportFormat, exportAndDeliver } from '../export/downloadOrShare';
import {
  CANVAS_MODE_LABELS,
  CanvasMode,
  CrochetProject,
  SYMMETRY_LABELS,
  StitchType,
  SymmetryMode,
  YARN_PALETTES,
  YarnColor,
  formatYarnLabel
} from '../model/types';

/* 1. New Project Modal */
export const NewProjectModal: React.FC<{
  initialMode: CanvasMode;
  onClose: () => void;
  onCreate: (cfg: {
    name: string;
    mode: CanvasMode;
    cols: number;
    rows: number;
    rounds: number;
    symmetry: SymmetryMode;
    radialOrder: number;
    hook: string;
    paletteId: string;
  }) => void;
}> = ({ initialMode, onClose, onCreate }) => {
  const [name, setName] = useState('');
  const [mode, setMode] = useState<CanvasMode>(initialMode);
  const [cols, setCols] = useState(20);
  const [rows, setRows] = useState(16);
  const [rounds, setRounds] = useState(6);
  const [symmetry, setSymmetry] = useState<SymmetryMode>(initialMode === 'RADIAL_ROUNDS' ? 'RADIAL' : 'NONE');
  const [radialOrder, setRadialOrder] = useState(6);
  const [hook, setHook] = useState('3.5 mm');
  const [paletteId, setPaletteId] = useState(YARN_PALETTES[0].id);

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3 className="modal-title">Nuevo patrón de crochet</h3>
          <button className="icon-btn" onClick={onClose} aria-label="Cerrar"><X size={18} /></button>
        </div>

        <div className="field">
          <label>Nombre</label>
          <input
            className="text-input"
            placeholder="Ej. Granny Primavera"
            value={name}
            onChange={(e) => setName(e.target.value)}
            autoFocus
          />
        </div>

        <div className="field">
          <label>Modo de lienzo</label>
          <div className="dock-row">
            {(['RADIAL_ROUNDS', 'GRID_ROWS', 'FREEFORM'] as CanvasMode[]).map((m) => (
              <button
                key={m}
                className={`chip ${mode === m ? 'active' : ''}`}
                onClick={() => {
                  setMode(m);
                  if (m === 'RADIAL_ROUNDS') setSymmetry('RADIAL');
                }}
              >
                {CANVAS_MODE_LABELS[m].short}
              </button>
            ))}
          </div>
        </div>

        {mode === 'GRID_ROWS' && (
          <>
            <div className="field">
              <label>Columnas: {cols} · Filas: {rows}</label>
              <input type="range" min={8} max={48} value={cols} onChange={(e) => setCols(Number(e.target.value))} />
              <input type="range" min={6} max={48} value={rows} onChange={(e) => setRows(Number(e.target.value))} />
            </div>
          </>
        )}

        {mode === 'RADIAL_ROUNDS' && (
          <div className="field">
            <label>Vueltas guía: {rounds} · Simetría radial: {radialOrder} ejes</label>
            <input type="range" min={3} max={14} value={rounds} onChange={(e) => setRounds(Number(e.target.value))} />
            <input type="range" min={3} max={12} value={radialOrder} onChange={(e) => setRadialOrder(Number(e.target.value))} />
          </div>
        )}

        <div className="field">
          <label>Ganchillo</label>
          <input className="text-input" value={hook} onChange={(e) => setHook(e.target.value)} />
        </div>

        <div className="field">
          <label>Paleta de hilos ({YARN_PALETTES.length} disponibles)</label>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 6, maxHeight: 160, overflowY: 'auto' }}>
            {YARN_PALETTES.map((p) => (
              <button
                key={p.id}
                className={`chip ${paletteId === p.id ? 'active' : ''}`}
                style={{ justifyContent: 'space-between', padding: '7px 12px', borderRadius: 12 }}
                onClick={() => setPaletteId(p.id)}
              >
                <span>{p.name}</span>
                <span style={{ display: 'inline-flex', gap: 3 }}>
                  {p.colors.slice(0, 6).map((c) => (
                    <span
                      key={c.id}
                      style={{
                        width: 12,
                        height: 12,
                        borderRadius: '50%',
                        background: c.hex,
                        border: '1px solid rgba(0,0,0,0.2)'
                      }}
                    />
                  ))}
                </span>
              </button>
            ))}
          </div>
        </div>

        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 8, marginTop: 4 }}>
          <button className="btn btn-tonal" onClick={onClose}>Cancelar</button>
          <button
            className="btn btn-primary"
            onClick={() =>
              onCreate({
                name: name.trim() || (mode === 'RADIAL_ROUNDS' ? 'Mandala nuevo' : mode === 'GRID_ROWS' ? 'Gráfico en filas' : 'Diagrama libre'),
                mode,
                cols,
                rows,
                rounds,
                symmetry,
                radialOrder,
                hook,
                paletteId
              })
            }
          >
            Crear patrón
          </button>
        </div>
      </div>
    </div>
  );
};

/* 2. Layers Modal */
export const LayersModal: React.FC<{
  project: CrochetProject;
  onClose: () => void;
  onAdd: (name: string) => void;
  onSelect: (id: string) => void;
  onToggleVis: (id: string) => void;
  onToggleLock: (id: string) => void;
  onOpacity: (id: string, opacity: number) => void;
  onMove: (id: string, delta: number) => void;
  onDelete: (id: string) => void;
}> = ({ project, onClose, onAdd, onSelect, onToggleVis, onToggleLock, onOpacity, onMove, onDelete }) => {
  const [name, setName] = useState('');

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3 className="modal-title">Capas del diagrama</h3>
          <button className="icon-btn" onClick={onClose}><X size={18} /></button>
        </div>

        <div style={{ display: 'flex', gap: 8 }}>
          <input
            className="text-input"
            placeholder="Ej. Bordes, Calado, Detalles"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
          <button
            className="btn btn-primary"
            onClick={() => {
              onAdd(name);
              setName('');
            }}
          >
            <Plus size={16} /> Nueva
          </button>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {[...project.layers].reverse().map((layer) => {
            const active = layer.id === project.activeLayerId;
            return (
              <div key={layer.id} className={`layer-item ${active ? 'active' : ''}`} onClick={() => onSelect(layer.id)}>
                <div className="layer-item-top">
                  <div>
                    <div style={{ fontWeight: 700, fontSize: '0.9rem' }}>{layer.name}</div>
                    <div style={{ fontSize: '0.72rem', color: 'var(--ink-muted)' }}>
                      {layer.stitches.length} puntos · {Math.round(layer.opacity * 100)}%
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: 2 }} onClick={(e) => e.stopPropagation()}>
                    <button className="icon-btn" onClick={() => onToggleVis(layer.id)} title="Visibilidad">
                      {layer.visible ? <Eye size={16} /> : <EyeOff size={16} />}
                    </button>
                    <button className="icon-btn" onClick={() => onToggleLock(layer.id)} title="Bloquear">
                      {layer.locked ? <Lock size={16} /> : <Unlock size={16} />}
                    </button>
                    <button className="icon-btn" onClick={() => onMove(layer.id, 1)} title="Subir">
                      <ArrowUp size={16} />
                    </button>
                    <button className="icon-btn" onClick={() => onMove(layer.id, -1)} title="Bajar">
                      <ArrowDown size={16} />
                    </button>
                    {project.layers.length > 1 && (
                      <button className="icon-btn" onClick={() => onDelete(layer.id)} title="Eliminar">
                        <Trash2 size={16} />
                      </button>
                    )}
                  </div>
                </div>
                <input
                  type="range"
                  min={0.15}
                  max={1}
                  step={0.05}
                  value={layer.opacity}
                  onClick={(e) => e.stopPropagation()}
                  onChange={(e) => onOpacity(layer.id, Number(e.target.value))}
                />
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};

/* 3. Symmetry Modal */
export const SymmetryModal: React.FC<{
  project: CrochetProject;
  showAxes: boolean;
  onToggleAxes: () => void;
  onChange: (mode: SymmetryMode, radialOrder?: number) => void;
  onClose: () => void;
}> = ({ project, showAxes, onToggleAxes, onChange, onClose }) => (
  <div className="modal-backdrop" onClick={onClose}>
    <div className="modal-sheet" onClick={(e) => e.stopPropagation()}>
      <div className="modal-header">
        <h3 className="modal-title">Simetría de dibujo</h3>
        <button className="icon-btn" onClick={onClose}><X size={18} /></button>
      </div>
      <div style={{ fontSize: '0.84rem', color: 'var(--ink-muted)' }}>
        Cada punto que coloques o borres se refleja automáticamente según el eje elegido.
      </div>
      <div className="dock-row" style={{ flexWrap: 'wrap' }}>
        {(['NONE', 'HORIZONTAL', 'VERTICAL', 'QUAD', 'RADIAL'] as SymmetryMode[]).map((m) => (
          <button
            key={m}
            className={`chip ${project.symmetryMode === m ? 'active' : ''}`}
            onClick={() => onChange(m)}
          >
            {SYMMETRY_LABELS[m]}
          </button>
        ))}
      </div>
      {project.symmetryMode === 'RADIAL' && (
        <div className="field">
          <label>Cantidad de ejes radiales: {project.radialSymmetryOrder}</label>
          <input
            type="range"
            min={3}
            max={12}
            value={project.radialSymmetryOrder}
            onChange={(e) => onChange('RADIAL', Number(e.target.value))}
          />
        </div>
      )}
      <label className="switch-row">
        <span>Mostrar líneas guía de simetría</span>
        <input type="checkbox" checked={showAxes} onChange={onToggleAxes} />
      </label>
    </div>
  </div>
);

/* 4. Palette Modal */
export const PaletteModal: React.FC<{
  project: CrochetProject;
  selectedColorId: string;
  onSelectColor: (id: string) => void;
  onApplyCurated: (paletteId: string, replace: boolean) => void;
  onApplyCustomPalette: (colors: YarnColor[], label: string, replace: boolean) => void;
  onAddCustom: (name: string, hex: string, brand?: string, code?: string) => void;
  onRemoveColor: (id: string) => void;
  onClose: () => void;
}> = ({
  project,
  selectedColorId,
  onSelectColor,
  onApplyCurated,
  onApplyCustomPalette,
  onAddCustom,
  onRemoveColor,
  onClose
}) => {
  const [customName, setCustomName] = useState('');
  const [customBrand, setCustomBrand] = useState('');
  const [customCode, setCustomCode] = useState('');
  const [customHex, setCustomHex] = useState('#E36B2C');

  const [extractImg, setExtractImg] = useState<HTMLImageElement | null>(null);
  const [extractCount, setExtractCount] = useState(8);
  const [extractBrand, setExtractBrand] = useState('Revesderecho');
  const [extractedColors, setExtractedColors] = useState<YarnColor[]>([]);

  const handleExtractFile = (file: File | undefined) => {
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const img = new Image();
      img.onload = () => setExtractImg(img);
      img.src = String(reader.result);
    };
    reader.readAsDataURL(file);
  };

  useEffect(() => {
    if (!extractImg) return;
    setExtractedColors(extractPaletteFromImage(extractImg, extractCount, extractBrand));
  }, [extractImg, extractCount, extractBrand]);

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3 className="modal-title">Paleta de hilos</h3>
          <button className="icon-btn" onClick={onClose}><X size={18} /></button>
        </div>

        <div className="field">
          <label>Hilos en este proyecto ({project.palette.length})</label>
          <div className="dock-row" style={{ flexWrap: 'wrap', gap: 10 }}>
            {project.palette.map((yarn) => (
              <div
                key={yarn.id}
                title={formatYarnLabel(yarn)}
                style={{
                  position: 'relative',
                  display: 'flex',
                  flexDirection: 'column',
                  alignItems: 'center',
                  gap: 2
                }}
              >
                <button
                  onClick={() => onSelectColor(yarn.id)}
                  style={{ background: 'none', border: 'none', padding: 0, cursor: 'pointer' }}
                >
                  <span
                    className={`swatch ${yarn.id === selectedColorId ? 'active' : ''}`}
                    style={{ background: yarn.hex, width: 34, height: 34, display: 'block' }}
                  />
                </button>
                {project.palette.length > 1 && (
                  <button
                    onClick={() => onRemoveColor(yarn.id)}
                    title="Quitar hilo"
                    style={{
                      position: 'absolute',
                      top: -4,
                      right: -4,
                      width: 16,
                      height: 16,
                      borderRadius: '50%',
                      border: '1px solid var(--outline)',
                      background: 'var(--bg)',
                      fontSize: '0.62rem',
                      lineHeight: 1,
                      cursor: 'pointer',
                      display: 'inline-flex',
                      alignItems: 'center',
                      justifyContent: 'center'
                    }}
                  >
                    ×
                  </button>
                )}
                <span style={{ fontSize: '0.68rem', color: 'var(--ink)', maxWidth: 62, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                  {yarn.name}
                </span>
                {yarn.code && (
                  <span style={{ fontSize: '0.6rem', color: 'var(--ink-muted)' }}>{yarn.code}</span>
                )}
              </div>
            ))}
          </div>
        </div>

        <div className="field">
          <label>Catálogo de paletas y cartas ({YARN_PALETTES.length})</label>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 8, maxHeight: 200, overflowY: 'auto' }}>
            {YARN_PALETTES.map((p) => (
              <div
                key={p.id}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  gap: 8,
                  padding: '8px 10px',
                  borderRadius: 12,
                  background: 'var(--surface)',
                  border: '1px solid var(--outline-soft)'
                }}
              >
                <div style={{ minWidth: 0 }}>
                  <div style={{ fontWeight: 600, fontSize: '0.84rem' }}>
                    {p.name}{' '}
                    <span style={{ fontSize: '0.7rem', color: 'var(--ink-muted)', fontWeight: 400 }}>
                      ({p.colors.length})
                    </span>
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: 4, marginTop: 4 }}>
                    {p.colors.slice(0, 10).map((c) => (
                      <span
                        key={c.id}
                        title={formatYarnLabel(c)}
                        style={{
                          width: 14,
                          height: 14,
                          borderRadius: '50%',
                          background: c.hex,
                          border: '1px solid rgba(0,0,0,0.22)'
                        }}
                      />
                    ))}
                  </div>
                </div>
                <div style={{ display: 'flex', gap: 4, flexShrink: 0 }}>
                  <button
                    className="btn btn-tonal"
                    style={{ padding: '5px 9px', fontSize: '0.74rem' }}
                    onClick={() => onApplyCurated(p.id, false)}
                  >
                    + Sumar
                  </button>
                  <button
                    className="btn btn-primary"
                    style={{ padding: '5px 9px', fontSize: '0.74rem' }}
                    onClick={() => onApplyCurated(p.id, true)}
                  >
                    Usar
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Extract palette from photo or yarn color chart screenshot */}
        <div
          className="field"
          style={{
            padding: 10,
            borderRadius: 14,
            background: 'var(--surface)',
            border: '1px solid var(--outline-soft)',
            gap: 8
          }}
        >
          <label>Extraer paleta desde foto de ovillos o carta de colores</label>
          <div style={{ display: 'flex', gap: 8 }}>
            <label className="btn btn-tonal" style={{ flex: 1, fontSize: '0.8rem', padding: '7px 10px' }}>
              <ImageIcon size={15} />
              {extractImg ? 'Cambiar foto/carta' : 'Subir foto o captura'}
              <input
                type="file"
                accept="image/*"
                style={{ display: 'none' }}
                onChange={(e) => handleExtractFile(e.target.files?.[0])}
              />
            </label>
            <input
              className="text-input"
              style={{ flex: 1, padding: '6px 10px', fontSize: '0.8rem' }}
              placeholder="Marca (ej. Revesderecho)"
              value={extractBrand}
              onChange={(e) => setExtractBrand(e.target.value)}
            />
          </div>

          {extractImg && (
            <>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', fontSize: '0.75rem' }}>
                <span>Colores a extraer: {extractCount}</span>
                <input
                  type="range"
                  min={3}
                  max={14}
                  value={extractCount}
                  onChange={(e) => setExtractCount(Number(e.target.value))}
                  style={{ width: '55%' }}
                />
              </div>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
                {extractedColors.map((c) => (
                  <span
                    key={c.id}
                    title={`${c.name} ${c.hex}`}
                    style={{
                      width: 24,
                      height: 24,
                      borderRadius: '50%',
                      background: c.hex,
                      border: '1.5px solid var(--outline)'
                    }}
                  />
                ))}
              </div>
              <div style={{ display: 'flex', gap: 6, justifyContent: 'flex-end' }}>
                <button
                  className="btn btn-tonal"
                  style={{ padding: '6px 10px', fontSize: '0.76rem' }}
                  onClick={() => onApplyCustomPalette(extractedColors, extractBrand || 'Imagen', false)}
                >
                  + Sumar extraídos
                </button>
                <button
                  className="btn btn-primary"
                  style={{ padding: '6px 10px', fontSize: '0.76rem' }}
                  onClick={() => onApplyCustomPalette(extractedColors, extractBrand || 'Imagen', true)}
                >
                  Usar paleta extraída
                </button>
              </div>
            </>
          )}
        </div>

        <div className="field">
          <label>Crear hilo personalizado (con marca y código opcional)</label>
          <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
            <input
              type="color"
              value={customHex}
              onChange={(e) => setCustomHex(e.target.value)}
              style={{ width: 42, height: 40, borderRadius: 10, border: '1px solid var(--outline)', cursor: 'pointer', padding: 2 }}
            />
            <input
              className="text-input"
              placeholder="Color (ej. Naranjo)"
              value={customName}
              onChange={(e) => setCustomName(e.target.value)}
            />
            <button
              className="btn btn-primary"
              onClick={() => {
                onAddCustom(
                  customName.trim() || 'Hilo nuevo',
                  customHex.toUpperCase(),
                  customBrand.trim() || undefined,
                  customCode.trim() || undefined
                );
                setCustomName('');
                setCustomCode('');
              }}
            >
              Sumar
            </button>
          </div>
          <div style={{ display: 'flex', gap: 8, marginTop: 4 }}>
            <input
              className="text-input"
              style={{ fontSize: '0.8rem', padding: '7px 10px' }}
              placeholder="Marca / Línea (ej. Revesderecho Bamboo)"
              value={customBrand}
              onChange={(e) => setCustomBrand(e.target.value)}
            />
            <input
              className="text-input"
              style={{ width: 110, fontSize: '0.8rem', padding: '7px 10px' }}
              placeholder="Cód. 0068"
              value={customCode}
              onChange={(e) => setCustomCode(e.target.value)}
            />
          </div>
        </div>
      </div>
    </div>
  );
};

/* 5. Photo to Chart Modal */
export const PhotoToChartModal: React.FC<{
  onApply: (result: ImageConversionResult, replaceLayers: boolean) => void;
  onClose: () => void;
}> = ({ onApply, onClose }) => {
  const [imgEl, setImgEl] = useState<HTMLImageElement | null>(null);
  const [targetCols, setTargetCols] = useState(26);
  const [maxColors, setMaxColors] = useState(6);
  const [stitchType, setStitchType] = useState<StitchType>('COLOR_BLOCK');
  const [skipWhite, setSkipWhite] = useState(false);
  const [replaceLayers, setReplaceLayers] = useState(true);
  const [result, setResult] = useState<ImageConversionResult | null>(null);
  const previewCanvasRef = useRef<HTMLCanvasElement | null>(null);

  const handleFile = (file: File | undefined) => {
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const img = new Image();
      img.onload = () => setImgEl(img);
      img.src = String(reader.result);
    };
    reader.readAsDataURL(file);
  };

  useEffect(() => {
    if (!imgEl) return;
    const res = convertImageElement(imgEl, {
      targetCols,
      maxColors,
      stitchType,
      stitchAspectRatio: 1,
      skipNearWhiteBackground: skipWhite
    });
    setResult(res);
  }, [imgEl, targetCols, maxColors, stitchType, skipWhite]);

  useEffect(() => {
    const canvas = previewCanvasRef.current;
    if (!canvas || !result) return;
    const w = 440;
    const h = 180;
    canvas.width = w;
    canvas.height = h;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;
    ctx.fillStyle = '#FBF7F0';
    ctx.fillRect(0, 0, w, h);

    const pad = 10;
    const unit = Math.min((w - pad * 2) / Math.max(1, result.cols), (h - pad * 2) / Math.max(1, result.rows));
    const cx = w / 2;
    const cy = h / 2;
    const colorMap = new Map(result.palette.map((c) => [c.id, c.hex]));
    for (const st of result.layer.stitches) {
      drawStitchOnCanvas2D(ctx, st.type, cx + st.x * unit, cy + st.y * unit, unit, 0, colorMap.get(st.colorId) ?? '#2B2623', 1);
    }
  }, [result]);

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3 className="modal-title">Foto a gráfico editable</h3>
          <button className="icon-btn" onClick={onClose}><X size={18} /></button>
        </div>

        <label className="btn btn-tonal" style={{ width: '100%' }}>
          <ImageIcon size={16} />
          {imgEl ? 'Cambiar imagen' : 'Elegir imagen desde tu dispositivo'}
          <input
            type="file"
            accept="image/*"
            style={{ display: 'none' }}
            onChange={(e) => handleFile(e.target.files?.[0])}
          />
        </label>

        {result && (
          <>
            <canvas
              ref={previewCanvasRef}
              style={{
                width: '100%',
                height: 170,
                borderRadius: 14,
                border: '1px solid var(--outline-soft)',
                objectFit: 'contain'
              }}
            />
            <div style={{ fontSize: '0.76rem', color: 'var(--ink-muted)' }}>
              Resultado: {result.cols} × {result.rows} puntos · {result.palette.length} colores detectados
            </div>
          </>
        )}

        <div className="field">
          <label>Ancho en puntos: {targetCols}</label>
          <input type="range" min={10} max={64} value={targetCols} onChange={(e) => setTargetCols(Number(e.target.value))} />
        </div>

        <div className="field">
          <label>Cantidad máxima de colores: {maxColors}</label>
          <input type="range" min={2} max={12} value={maxColors} onChange={(e) => setMaxColors(Number(e.target.value))} />
        </div>

        <div className="dock-row">
          {([
            ['COLOR_BLOCK', 'Bloque color'],
            ['SINGLE_CROCHET', 'Punto bajo'],
            ['DOUBLE_CROCHET', 'Punto alto']
          ] as Array<[StitchType, string]>).map(([st, label]) => (
            <button key={st} className={`chip ${stitchType === st ? 'active' : ''}`} onClick={() => setStitchType(st)}>
              {label}
            </button>
          ))}
        </div>

        <label className="switch-row">
          <span>Omitir fondo blanco</span>
          <input type="checkbox" checked={skipWhite} onChange={(e) => setSkipWhite(e.target.checked)} />
        </label>
        <label className="switch-row">
          <span>Reemplazar capas actuales</span>
          <input type="checkbox" checked={replaceLayers} onChange={(e) => setReplaceLayers(e.target.checked)} />
        </label>

        <button
          className="btn btn-primary"
          disabled={!result}
          onClick={() => result && onApply(result, replaceLayers)}
        >
          Aplicar al lienzo editable
        </button>
      </div>
    </div>
  );
};

/* 6. Fill Radial Round Modal */
export const FillRoundModal: React.FC<{
  maxRound: number;
  stitchLabel: string;
  onConfirm: (round: number, count: number) => void;
  onClose: () => void;
}> = ({ maxRound, stitchLabel, onConfirm, onClose }) => {
  const [round, setRound] = useState(1);
  const [count, setCount] = useState(12);

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3 className="modal-title">Llenar vuelta completa</h3>
          <button className="icon-btn" onClick={onClose}><X size={18} /></button>
        </div>
        <div style={{ fontSize: '0.84rem', color: 'var(--ink-muted)' }}>
          Distribuye <strong>{stitchLabel}</strong> uniformemente alrededor de una vuelta apuntando hacia afuera.
        </div>
        <div className="field">
          <label>Vuelta Nº {round}</label>
          <input type="range" min={1} max={Math.max(maxRound + 1, 10)} value={round} onChange={(e) => setRound(Number(e.target.value))} />
        </div>
        <div className="field">
          <label>Cantidad de puntos: {count}</label>
          <input type="range" min={4} max={48} value={count} onChange={(e) => setCount(Number(e.target.value))} />
        </div>
        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 8 }}>
          <button className="btn btn-tonal" onClick={onClose}>Cancelar</button>
          <button className="btn btn-primary" onClick={() => onConfirm(round, count)}>Completar vuelta</button>
        </div>
      </div>
    </div>
  );
};

/* 7. Export Modal */
export const ExportModal: React.FC<{
  project: CrochetProject;
  onStatus: (msg: string) => void;
  onClose: () => void;
}> = ({ project, onStatus, onClose }) => {
  const [format, setFormat] = useState<ExportFormat>('PDF');
  const [includeGuides, setIncludeGuides] = useState(true);
  const [includeLegend, setIncludeLegend] = useState(true);
  const [includeRowSummary, setIncludeRowSummary] = useState(true);
  const [busy, setBusy] = useState(false);

  const summary = summarizePattern(project);

  const handleExport = async () => {
    setBusy(true);
    try {
      const msg = await exportAndDeliver(project, format, {
        includeGuides,
        includeLegend,
        includeRowSummary,
        backgroundHex: '#FBF7F0'
      });
      onStatus(msg);
      onClose();
    } catch (err) {
      onStatus(`Error al exportar: ${err instanceof Error ? err.message : String(err)}`);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-sheet" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3 className="modal-title">Exportar patrón</h3>
          <button className="icon-btn" onClick={onClose}><X size={18} /></button>
        </div>

        <div style={{ fontSize: '0.8rem', color: 'var(--ink-muted)' }}>
          {summary.totalStitches} puntos · {summary.byStitchType.length} tipos · {summary.byColor.length} colores
        </div>

        <div className="dock-row">
          {(['PDF', 'PNG', 'SVG'] as ExportFormat[]).map((f) => (
            <button key={f} className={`chip ${format === f ? 'active' : ''}`} onClick={() => setFormat(f)}>
              {f}
            </button>
          ))}
        </div>

        <label className="switch-row">
          <span>Incluir guías / anillos</span>
          <input type="checkbox" checked={includeGuides} onChange={(e) => setIncludeGuides(e.target.checked)} />
        </label>
        <label className="switch-row">
          <span>Incluir leyenda de símbolos y colores</span>
          <input type="checkbox" checked={includeLegend} onChange={(e) => setIncludeLegend(e.target.checked)} />
        </label>
        {format === 'PDF' && (
          <label className="switch-row">
            <span>Incluir resumen escrito por fila/vuelta</span>
            <input type="checkbox" checked={includeRowSummary} onChange={(e) => setIncludeRowSummary(e.target.checked)} />
          </label>
        )}

        {summary.rows.length > 0 && (
          <div className="instruction-box" style={{ maxHeight: 120, overflowY: 'auto', fontSize: '0.76rem' }}>
            {summary.rows.slice(0, 6).map((r) => (
              <div key={r.rowOrRound}>{r.readableInstructionEs}</div>
            ))}
            {summary.rows.length > 6 && <div style={{ color: 'var(--ink-muted)' }}>… y {summary.rows.length - 6} filas más</div>}
          </div>
        )}

        <button className="btn btn-primary" disabled={busy} onClick={handleExport}>
          <Download size={16} />
          {busy ? 'Generando…' : `Exportar ${format}`}
        </button>
      </div>
    </div>
  );
};
