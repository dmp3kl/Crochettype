import { CrochetProject, uid } from '../model/types';
import { createStarterTemplates } from './starterTemplates';

const STORAGE_KEY = 'crochetdroid_projects_v1';

export function loadProjects(): CrochetProject[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      const starters = createStarterTemplates();
      saveProjects(starters);
      return starters;
    }
    const parsed = JSON.parse(raw) as CrochetProject[];
    if (!Array.isArray(parsed) || parsed.length === 0) {
      const starters = createStarterTemplates();
      saveProjects(starters);
      return starters;
    }
    return parsed.sort((a, b) => b.updatedAt - a.updatedAt);
  } catch {
    return createStarterTemplates();
  }
}

export function saveProjects(projects: CrochetProject[]): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(projects));
  } catch {
    // Ignore storage quota errors gracefully
  }
}

export function upsertProject(projects: CrochetProject[], updated: CrochetProject): CrochetProject[] {
  const stamped = { ...updated, updatedAt: Date.now() };
  const idx = projects.findIndex((p) => p.id === stamped.id);
  const next = idx >= 0 ? projects.map((p) => (p.id === stamped.id ? stamped : p)) : [stamped, ...projects];
  const sorted = [...next].sort((a, b) => b.updatedAt - a.updatedAt);
  saveProjects(sorted);
  return sorted;
}

export function duplicateProjectRecord(projects: CrochetProject[], project: CrochetProject): CrochetProject[] {
  const now = Date.now();
  const copy: CrochetProject = {
    ...structuredClone(project),
    id: uid('proj'),
    name: `${project.name} (copia)`,
    createdAt: now,
    updatedAt: now
  };
  return upsertProject(projects, copy);
}

export function deleteProjectRecord(projects: CrochetProject[], projectId: string): CrochetProject[] {
  const next = projects.filter((p) => p.id !== projectId);
  saveProjects(next);
  return next;
}
