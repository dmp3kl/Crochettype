import React, { useCallback, useEffect, useRef, useState } from 'react';
import { CrochetModeView } from './components/CrochetModeView';
import { EditorView } from './components/EditorView';
import { HomeView } from './components/HomeView';
import {
  deleteProjectRecord,
  duplicateProjectRecord,
  loadProjects,
  upsertProject
} from './data/storage';
import { HistoryManager } from './engine/history';
import { ImageConversionResult } from './engine/imageToChart';
import { expandPoint, expandStitch, normalizeAngle } from './engine/symmetry';
import {
  CanvasMode,
  CrochetProject,
  EditorTool,
  PlacedStitch,
  STITCH_BY_TYPE,
  StitchType,
  SymmetryMode,
  YARN_PALETTES,
  getActiveLayer,
  getAllVisibleStitches,
  getColor,
  getMaxRowOrRound,
  gridToWorld,
  uid,
  worldToGrid
} from './model/types';

type Screen =
  | { kind: 'home' }
  | { kind: 'editor'; projectId: string }
  | { kind: 'crochet'; projectId: string };

export const App: React.FC = () => {
  const [projects, setProjects] = useState<CrochetProject[]>(() => loadProjects());
  const [screen, setScreen] = useState<Screen>({ kind: 'home' });
  const [darkTheme, setDarkTheme] = useState<boolean>(() => localStorage.getItem('crochetdroid_theme') === 'dark');

  const [tool, setTool] = useState<EditorTool>('DRAW');
  const [selectedStitchType, setSelectedStitchType] = useState<StitchType>('DOUBLE_CROCHET');
  const [selectedColorId, setSelectedColorId] = useState<string>('');
  const [selectedPlacedId, setSelectedPlacedId] = useState<string | null>(null);
  const [showGuides, setShowGuides] = useState(true);
  const [showSymmetryAxes, setShowSymmetryAxes] = useState(true);
  const [toast, setToast] = useState<string | null>(null);
  const [, setHistoryTick] = useState(0);

  const historyRef = useRef<HistoryManager<CrochetProject> | null>(null);

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', darkTheme ? 'dark' : 'light');
    localStorage.setItem('crochetdroid_theme', darkTheme ? 'dark' : 'light');
  }, [darkTheme]);

  const showToast = useCallback((msg: string) => {
    setToast(msg);
  }, []);

  useEffect(() => {
    if (!toast) return;
    const t = setTimeout(() => setToast(null), 2600);
    return () => clearTimeout(t);
  }, [toast]);

  const activeProject =
    screen.kind === 'home' ? null : projects.find((p) => p.id === screen.projectId) ?? null;

  const commitProject = useCallback((next: CrochetProject, pushHistory = true) => {
    if (pushHistory && historyRef.current) {
      historyRef.current.push(next);
      setHistoryTick((t) => t + 1);
    }
    setProjects((prev) => upsertProject(prev, next));
  }, []);

  const openEditor = useCallback(
    (projectId: string, list: CrochetProject[] = projects) => {
      const target = list.find((p) => p.id === projectId);
      if (!target) return;
      historyRef.current = new HistoryManager(target);
      setHistoryTick((t) => t + 1);
      setSelectedStitchType(target.canvasMode === 'RADIAL_ROUNDS' ? 'DOUBLE_CROCHET' : 'SINGLE_CROCHET');
      setSelectedColorId(target.palette[0]?.id ?? '');
      setSelectedPlacedId(null);
      setTool('DRAW');
      setScreen({ kind: 'editor', projectId });
    },
    [projects]
  );

  const openCrochetMode = useCallback((projectId: string) => {
    setScreen({ kind: 'crochet', projectId });
  }, []);

  const handleCreateProject = (cfg: {
    name: string;
    mode: CanvasMode;
    cols: number;
    rows: number;
    rounds: number;
    symmetry: SymmetryMode;
    radialOrder: number;
    hook: string;
    paletteId: string;
  }) => {
    const palette = (YARN_PALETTES.find((p) => p.id === cfg.paletteId) ?? YARN_PALETTES[0]).colors;
    const now = Date.now();
    const initialStitches: PlacedStitch[] =
      cfg.mode === 'RADIAL_ROUNDS'
        ? [{ id: uid('st'), type: 'MAGIC_RING', x: 0, y: 0, rotationDeg: 0, scale: 1, colorId: palette[0].id, rowOrRound: 1 }]
        : [];

    const created: CrochetProject = {
      id: uid('proj'),
      schemaVersion: 1,
      name: cfg.name,
      description: '',
      canvasMode: cfg.mode,
      gridCols: cfg.cols,
      gridRows: cfg.rows,
      stitchAspectRatio: 1,
      radialRounds: cfg.rounds,
      ringSpacing: 1.4,
      symmetryMode: cfg.symmetry,
      radialSymmetryOrder: cfg.radialOrder,
      hookSizeMm: cfg.hook || '3.5 mm',
      yarnWeight: 'Algodón 4/6',
      palette: [...palette],
      layers: [{ id: 'layer_base', name: 'Capa base', visible: true, locked: false, opacity: 1, stitches: initialStitches }],
      activeLayerId: 'layer_base',
      progress: { currentRowOrRound: 1, currentStitchIndex: 0, completedRows: [], rowNotes: {} },
      createdAt: now,
      updatedAt: now
    };
    const nextList = upsertProject(projects, created);
    setProjects(nextList);
    openEditor(created.id, nextList);
  };

  const snapTarget = (project: CrochetProject, wx: number, wy: number) => {
    if (project.canvasMode === 'GRID_ROWS') {
      const [col, row] = worldToGrid(project, wx, wy);
      const cc = Math.max(0, Math.min(project.gridCols - 1, col));
      const cr = Math.max(1, Math.min(project.gridRows, row));
      const [sx, sy] = gridToWorld(project, cc, cr);
      return { x: sx, y: sy, rotationDeg: 0, rowOrRound: cr };
    }
    if (project.canvasMode === 'RADIAL_ROUNDS') {
      const dist = Math.hypot(wx, wy);
      const ring = Math.max(0, Math.min(project.radialRounds, Math.round(dist / project.ringSpacing)));
      if (ring === 0) return { x: 0, y: 0, rotationDeg: 0, rowOrRound: 1 };
      const radius = ring * project.ringSpacing;
      const angleDeg = (Math.atan2(wy, wx) * 180) / Math.PI;
      const snapStep =
        project.symmetryMode === 'RADIAL'
          ? Math.max(5, Math.min(30, 360 / (project.radialSymmetryOrder * 2)))
          : 15;
      const snapped = Math.round(angleDeg / snapStep) * snapStep;
      const rad = (snapped * Math.PI) / 180;
      return {
        x: Math.cos(rad) * radius,
        y: Math.sin(rad) * radius,
        rotationDeg: normalizeAngle(snapped + 90),
        rowOrRound: ring
      };
    }
    return {
      x: Math.round(wx * 2) / 2,
      y: Math.round(wy * 2) / 2,
      rotationDeg: 0,
      rowOrRound: 1
    };
  };

  const placeAt = (wx: number, wy: number) => {
    if (!activeProject) return;
    const layer = getActiveLayer(activeProject);
    if (layer.locked || !layer.visible) {
      showToast('La capa activa está bloqueada u oculta');
      return;
    }
    const target = snapTarget(activeProject, wx, wy);
    const colorId = selectedColorId || activeProject.palette[0]?.id || '';
    const base: PlacedStitch = {
      id: uid('st'),
      type: selectedStitchType,
      x: target.x,
      y: target.y,
      rotationDeg: target.rotationDeg,
      scale: 1,
      colorId,
      rowOrRound: target.rowOrRound
    };
    const expanded = expandStitch(base, activeProject.symmetryMode, activeProject.radialSymmetryOrder);
    const remaining = layer.stitches.filter(
      (ex) => !expanded.some((t) => Math.hypot(ex.x - t.x, ex.y - t.y) < 0.42)
    );
    const nextLayers = activeProject.layers.map((l) =>
      l.id === layer.id ? { ...l, stitches: [...remaining, ...expanded] } : l
    );
    commitProject({ ...activeProject, layers: nextLayers });
  };

  const eraseAt = (wx: number, wy: number) => {
    if (!activeProject) return;
    const layer = getActiveLayer(activeProject);
    if (layer.locked || !layer.visible) return;
    const pts = expandPoint(wx, wy, activeProject.symmetryMode, activeProject.radialSymmetryOrder);
    const remaining = layer.stitches.filter(
      (st) => !pts.some(([px, py]) => Math.hypot(st.x - px, st.y - py) < 0.62)
    );
    if (remaining.length === layer.stitches.length) return;
    const nextLayers = activeProject.layers.map((l) =>
      l.id === layer.id ? { ...l, stitches: remaining } : l
    );
    commitProject({ ...activeProject, layers: nextLayers });
  };

  const handleWorldTap = (wx: number, wy: number) => {
    if (!activeProject) return;
    if (tool === 'DRAW') placeAt(wx, wy);
    else if (tool === 'ERASE') eraseAt(wx, wy);
    else if (tool === 'SELECT') {
      const layer = getActiveLayer(activeProject);
      let best: PlacedStitch | null = null;
      let bestD = 0.78;
      for (const s of layer.stitches) {
        const d = Math.hypot(s.x - wx, s.y - wy);
        if (d < bestD) {
          bestD = d;
          best = s;
        }
      }
      setSelectedPlacedId(best?.id ?? null);
    } else if (tool === 'EYEDROPPER') {
      const visible = getAllVisibleStitches(activeProject).map((v) => v.stitch);
      let best: PlacedStitch | null = null;
      let bestD = 0.85;
      for (const s of visible) {
        const d = Math.hypot(s.x - wx, s.y - wy);
        if (d < bestD) {
          bestD = d;
          best = s;
        }
      }
      if (best) {
        setSelectedStitchType(best.type);
        setSelectedColorId(best.colorId);
        setTool('DRAW');
        showToast(`Tomado: ${STITCH_BY_TYPE[best.type].labelEs} · ${getColor(activeProject, best.colorId).name}`);
      }
    }
  };

  const handleUndo = () => {
    const prev = historyRef.current?.undo();
    if (!prev) return;
    setHistoryTick((t) => t + 1);
    commitProject(prev, false);
  };

  const handleRedo = () => {
    const next = historyRef.current?.redo();
    if (!next) return;
    setHistoryTick((t) => t + 1);
    commitProject(next, false);
  };

  return (
    <>
      {screen.kind === 'home' && (
        <HomeView
          projects={projects}
          darkTheme={darkTheme}
          onToggleTheme={() => setDarkTheme((v) => !v)}
          onOpenEditor={(id) => openEditor(id)}
          onOpenCrochetMode={openCrochetMode}
          onCreateProject={handleCreateProject}
          onDuplicate={(proj) => setProjects((prev) => duplicateProjectRecord(prev, proj))}
          onDelete={(id) => setProjects((prev) => deleteProjectRecord(prev, id))}
        />
      )}

      {screen.kind === 'editor' && activeProject && (
        <EditorView
          project={activeProject}
          canUndo={historyRef.current?.canUndo ?? false}
          canRedo={historyRef.current?.canRedo ?? false}
          tool={tool}
          selectedStitchType={selectedStitchType}
          selectedColorId={selectedColorId || activeProject.palette[0]?.id || ''}
          selectedPlacedId={selectedPlacedId}
          showGuides={showGuides}
          showSymmetryAxes={showSymmetryAxes}
          onBack={() => setScreen({ kind: 'home' })}
          onOpenCrochetMode={() => openCrochetMode(activeProject.id)}
          onUndo={handleUndo}
          onRedo={handleRedo}
          onSetTool={(t) => {
            setTool(t);
            if (t !== 'SELECT') setSelectedPlacedId(null);
          }}
          onSetStitchType={(st) => {
            setSelectedStitchType(st);
            if (tool === 'ERASE' || tool === 'EYEDROPPER') setTool('DRAW');
          }}
          onSetColor={setSelectedColorId}
          onToggleGuides={() => setShowGuides((v) => !v)}
          onToggleSymmetryAxes={() => setShowSymmetryAxes((v) => !v)}
          onWorldTap={handleWorldTap}
          onWorldDragPaint={(wx, wy) => {
            if (tool === 'DRAW') placeAt(wx, wy);
            else if (tool === 'ERASE') eraseAt(wx, wy);
          }}
          onRotateSelected={(delta) => {
            if (!selectedPlacedId) return;
            const activeLayer = getActiveLayer(activeProject);
            if (activeLayer.locked) return;
            const layers = activeProject.layers.map((l) =>
              l.id === activeLayer.id
                ? {
                    ...l,
                    stitches: l.stitches.map((s) =>
                      s.id === selectedPlacedId ? { ...s, rotationDeg: normalizeAngle(s.rotationDeg + delta) } : s
                    )
                  }
                : l
            );
            commitProject({ ...activeProject, layers });
          }}
          onDeleteSelected={() => {
            if (!selectedPlacedId) return;
            const activeLayer = getActiveLayer(activeProject);
            if (activeLayer.locked) return;
            const layers = activeProject.layers.map((l) =>
              l.id === activeLayer.id ? { ...l, stitches: l.stitches.filter((s) => s.id !== selectedPlacedId) } : l
            );
            setSelectedPlacedId(null);
            commitProject({ ...activeProject, layers });
          }}
          onFillRadialRound={(round, count) => {
            const activeLayer = getActiveLayer(activeProject);
            if (activeLayer.locked) return;
            const r = round * activeProject.ringSpacing;
            const cid = selectedColorId || activeProject.palette[0]?.id || '';
            const created: PlacedStitch[] = Array.from({ length: count }, (_, i) => {
              const angle = (360 / count) * i - 90;
              const rad = (angle * Math.PI) / 180;
              return {
                id: uid('st'),
                type: selectedStitchType,
                x: Math.cos(rad) * r,
                y: Math.sin(rad) * r,
                rotationDeg: normalizeAngle(angle + 90),
                scale: 1,
                colorId: cid,
                rowOrRound: round
              };
            });
            const layers = activeProject.layers.map((l) =>
              l.id === activeLayer.id
                ? {
                    ...l,
                    stitches: [
                      ...l.stitches.filter((s) => !(s.rowOrRound === round && Math.hypot(s.x, s.y) > 0.2)),
                      ...created
                    ]
                  }
                : l
            );
            commitProject({
              ...activeProject,
              radialRounds: Math.max(activeProject.radialRounds, round),
              layers
            });
            showToast(`Vuelta ${round} completada con ${count} ${STITCH_BY_TYPE[selectedStitchType].abbrEs}`);
          }}
          onSetSymmetry={(mode, order) => {
            commitProject({
              ...activeProject,
              symmetryMode: mode,
              radialSymmetryOrder: order ?? activeProject.radialSymmetryOrder
            });
          }}
          onAddLayer={(name) => {
            const layer = {
              id: uid('layer'),
              name: name.trim() || `Capa ${activeProject.layers.length + 1}`,
              visible: true,
              locked: false,
              opacity: 1,
              stitches: []
            };
            commitProject({ ...activeProject, layers: [...activeProject.layers, layer], activeLayerId: layer.id });
          }}
          onSelectLayer={(id) => commitProject({ ...activeProject, activeLayerId: id }, false)}
          onToggleLayerVis={(id) =>
            commitProject({
              ...activeProject,
              layers: activeProject.layers.map((l) => (l.id === id ? { ...l, visible: !l.visible } : l))
            })
          }
          onToggleLayerLock={(id) =>
            commitProject({
              ...activeProject,
              layers: activeProject.layers.map((l) => (l.id === id ? { ...l, locked: !l.locked } : l))
            })
          }
          onLayerOpacity={(id, op) =>
            commitProject({
              ...activeProject,
              layers: activeProject.layers.map((l) => (l.id === id ? { ...l, opacity: op } : l))
            })
          }
          onMoveLayer={(id, delta) => {
            const idx = activeProject.layers.findIndex((l) => l.id === id);
            const target = Math.max(0, Math.min(activeProject.layers.length - 1, idx + delta));
            if (idx < 0 || idx === target) return;
            const copy = [...activeProject.layers];
            const [item] = copy.splice(idx, 1);
            copy.splice(target, 0, item);
            commitProject({ ...activeProject, layers: copy });
          }}
          onDeleteLayer={(id) => {
            if (activeProject.layers.length <= 1) return;
            const remaining = activeProject.layers.filter((l) => l.id !== id);
            const nextActive = activeProject.activeLayerId === id ? remaining[remaining.length - 1].id : activeProject.activeLayerId;
            commitProject({ ...activeProject, layers: remaining, activeLayerId: nextActive });
          }}
          onApplyCuratedPalette={(paletteId, replace) => {
            const curated = YARN_PALETTES.find((p) => p.id === paletteId);
            if (!curated) return;
            const nextPalette = replace
              ? [...curated.colors]
              : [
                  ...activeProject.palette,
                  ...curated.colors.filter((c) => !activeProject.palette.some((e) => e.id === c.id))
                ];
            commitProject({ ...activeProject, palette: nextPalette });
            setSelectedColorId(curated.colors[0].id);
            showToast(replace ? `Paleta cambiada a ${curated.name}` : `Sumada paleta ${curated.name}`);
          }}
          onApplyCustomPalette={(colors, label, replace) => {
            if (colors.length === 0) return;
            const nextPalette = replace ? [...colors] : [...activeProject.palette, ...colors];
            commitProject({ ...activeProject, palette: nextPalette });
            setSelectedColorId(colors[0].id);
            showToast(replace ? `Paleta extraída (${label}) aplicada` : `Sumados ${colors.length} tonos de ${label}`);
          }}
          onAddCustomColor={(name, hex, brand, code) => {
            const color = { id: uid('yarn'), name, hex, brand, code };
            commitProject({ ...activeProject, palette: [...activeProject.palette, color] });
            setSelectedColorId(color.id);
          }}
          onRemoveColor={(colorId) => {
            if (activeProject.palette.length <= 1) return;
            const remaining = activeProject.palette.filter((c) => c.id !== colorId);
            commitProject({ ...activeProject, palette: remaining });
            if (selectedColorId === colorId) {
              setSelectedColorId(remaining[0].id);
            }
          }}
          onApplyPhoto={(res: ImageConversionResult, replace: boolean) => {
            const mergedPalette = [
              ...activeProject.palette,
              ...res.palette.filter((c) => !activeProject.palette.some((e) => e.id === c.id))
            ];
            const nextLayers = replace ? [res.layer] : [...activeProject.layers, res.layer];
            commitProject({
              ...activeProject,
              canvasMode: 'GRID_ROWS',
              gridCols: replace ? res.cols : Math.max(activeProject.gridCols, res.cols),
              gridRows: replace ? res.rows : Math.max(activeProject.gridRows, res.rows),
              palette: mergedPalette,
              layers: nextLayers,
              activeLayerId: res.layer.id
            });
            setSelectedColorId(res.palette[0]?.id ?? selectedColorId);
            showToast(`Imagen convertida: ${res.cols}×${res.rows} puntos (${res.palette.length} colores)`);
          }}
          onStatus={showToast}
        />
      )}

      {screen.kind === 'crochet' && activeProject && (
        <CrochetModeView
          project={activeProject}
          onBack={() => setScreen({ kind: 'editor', projectId: activeProject.id })}
          onSetRow={(row) => {
            const clamped = Math.max(1, Math.min(getMaxRowOrRound(activeProject), row));
            commitProject(
              {
                ...activeProject,
                progress: { ...activeProject.progress, currentRowOrRound: clamped, currentStitchIndex: 0 }
              },
              false
            );
          }}
          onStepStitch={(delta) => {
            const next = Math.max(0, activeProject.progress.currentStitchIndex + delta);
            commitProject(
              { ...activeProject, progress: { ...activeProject.progress, currentStitchIndex: next } },
              false
            );
          }}
          onResetStitch={() => {
            commitProject(
              { ...activeProject, progress: { ...activeProject.progress, currentStitchIndex: 0 } },
              false
            );
          }}
          onToggleRowCompleted={() => {
            const r = activeProject.progress.currentRowOrRound;
            const exists = activeProject.progress.completedRows.includes(r);
            const completedRows = exists
              ? activeProject.progress.completedRows.filter((x) => x !== r)
              : [...activeProject.progress.completedRows, r];
            commitProject(
              { ...activeProject, progress: { ...activeProject.progress, completedRows } },
              false
            );
          }}
          onRowNote={(row, note) => {
            const rowNotes = { ...activeProject.progress.rowNotes };
            if (!note.trim()) delete rowNotes[row];
            else rowNotes[row] = note;
            commitProject({ ...activeProject, progress: { ...activeProject.progress, rowNotes } }, false);
          }}
        />
      )}

      {toast && <div className="toast">{toast}</div>}
    </>
  );
};
