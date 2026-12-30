import React, { useMemo, useState } from 'react';
import {
  CircleDot,
  Copy,
  Grid,
  Moon,
  Play,
  Plus,
  Sparkles,
  Sun,
  Trash2
} from 'lucide-react';
import { CANVAS_MODE_LABELS, CanvasMode, CrochetProject, SymmetryMode } from '../model/types';
import { NewProjectModal } from './EditorModals';
import { ProjectThumbnail } from './StitchIcon';

interface HomeViewProps {
  projects: CrochetProject[];
  darkTheme: boolean;
  onToggleTheme: () => void;
  onOpenEditor: (id: string) => void;
  onOpenCrochetMode: (id: string) => void;
  onCreateProject: (cfg: {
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
  onDuplicate: (project: CrochetProject) => void;
  onDelete: (id: string) => void;
}

export const HomeView: React.FC<HomeViewProps> = ({
  projects,
  darkTheme,
  onToggleTheme,
  onOpenEditor,
  onOpenCrochetMode,
  onCreateProject,
  onDuplicate,
  onDelete
}) => {
  const [filterMode, setFilterMode] = useState<CanvasMode | null>(null);
  const [createPreset, setCreatePreset] = useState<CanvasMode | null>(null);

  const visible = useMemo(
    () => (filterMode ? projects.filter((p) => p.canvasMode === filterMode) : projects),
    [projects, filterMode]
  );

  return (
    <div className="app-shell">
      <header className="top-bar">
        <div className="top-bar-left" style={{ flexDirection: 'column', alignItems: 'flex-start', gap: 1 }}>
          <h1 className="brand-title">CrochetDroid</h1>
          <span className="brand-sub">Taller de diagramas y patrones de crochet</span>
        </div>
        <div className="top-bar-right">
          <button className="icon-btn tonal" onClick={onToggleTheme} title="Cambiar tema claro/oscuro">
            {darkTheme ? <Sun size={18} /> : <Moon size={18} />}
          </button>
        </div>
      </header>

      <main className="home-scroll">
        <div className="home-container">
          <section className="quick-grid">
            <button className="quick-tile" onClick={() => setCreatePreset('RADIAL_ROUNDS')}>
              <CircleDot size={22} color="var(--primary)" />
              <span className="quick-tile-title">En redondo</span>
              <span className="quick-tile-sub">Mandalas y grannies</span>
            </button>
            <button className="quick-tile" onClick={() => setCreatePreset('GRID_ROWS')}>
              <Grid size={22} color="var(--primary)" />
              <span className="quick-tile-title">En filas</span>
              <span className="quick-tile-sub">Calados y tapestry</span>
            </button>
            <button className="quick-tile" onClick={() => setCreatePreset('FREEFORM')}>
              <Sparkles size={22} color="var(--primary)" />
              <span className="quick-tile-title">Libre</span>
              <span className="quick-tile-sub">Diseño sin grilla</span>
            </button>
          </section>

          <section className="filter-row">
            <button className={`chip ${filterMode === null ? 'active' : ''}`} onClick={() => setFilterMode(null)}>
              Todos ({projects.length})
            </button>
            {(['RADIAL_ROUNDS', 'GRID_ROWS', 'FREEFORM'] as CanvasMode[]).map((m) => (
              <button
                key={m}
                className={`chip ${filterMode === m ? 'active' : ''}`}
                onClick={() => setFilterMode(filterMode === m ? null : m)}
              >
                {CANVAS_MODE_LABELS[m].short}
              </button>
            ))}
          </section>

          {visible.length === 0 ? (
            <div className="instruction-box" style={{ textAlign: 'center', padding: 28 }}>
              <div style={{ fontWeight: 700, marginBottom: 4 }}>Todavía no hay patrones en esta vista</div>
              <div style={{ color: 'var(--ink-muted)' }}>
                Toca <strong>Nuevo patrón</strong> para empezar en redondo, en filas o desde una foto.
              </div>
            </div>
          ) : (
            <section className="project-grid">
              {visible.map((project) => {
                const count = project.layers.reduce((acc, l) => acc + l.stitches.length, 0);
                return (
                  <article key={project.id} className="project-card" onClick={() => onOpenEditor(project.id)}>
                    <div className="project-thumb">
                      <ProjectThumbnail project={project} />
                    </div>
                    <div className="project-info">
                      <div>
                        <div className="project-name">{project.name}</div>
                        {project.description && <div className="project-desc">{project.description}</div>}
                        <div className="project-meta">
                          <span className="badge">{CANVAS_MODE_LABELS[project.canvasMode].short}</span>
                          <span>{count} pts · {project.hookSizeMm}</span>
                        </div>
                      </div>
                      <div className="project-actions" onClick={(e) => e.stopPropagation()}>
                        <button className="icon-btn" title="Duplicar" onClick={() => onDuplicate(project)}>
                          <Copy size={16} />
                        </button>
                        <button
                          className="icon-btn"
                          title="Eliminar"
                          onClick={() => {
                            if (window.confirm(`¿Eliminar "${project.name}"?`)) onDelete(project.id);
                          }}
                        >
                          <Trash2 size={16} />
                        </button>
                        <button
                          className="icon-btn tonal"
                          title="Abrir Modo Tejido"
                          style={{ color: 'var(--primary)' }}
                          onClick={() => onOpenCrochetMode(project.id)}
                        >
                          <Play size={16} />
                        </button>
                      </div>
                    </div>
                  </article>
                );
              })}
            </section>
          )}
        </div>
      </main>

      <button className="fab" onClick={() => setCreatePreset('RADIAL_ROUNDS')}>
        <Plus size={18} />
        Nuevo patrón
      </button>

      {createPreset && (
        <NewProjectModal
          initialMode={createPreset}
          onClose={() => setCreatePreset(null)}
          onCreate={(cfg) => {
            setCreatePreset(null);
            onCreateProject(cfg);
          }}
        />
      )}
    </div>
  );
};
