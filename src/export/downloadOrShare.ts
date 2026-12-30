import { Capacitor } from '@capacitor/core';
import { Directory, Encoding, Filesystem } from '@capacitor/filesystem';
import { Share } from '@capacitor/share';
import { CrochetProject } from '../model/types';
import { ExportOptions } from './bounds';
import { exportProjectToPdfBase64 } from './pdfExporter';
import { exportProjectToPngDataUrl } from './pngExporter';
import { exportProjectToSvg } from './svgExporter';

export type ExportFormat = 'PNG' | 'SVG' | 'PDF';

function safeFileName(name: string, ext: string): string {
  const slug = name
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-z0-9]+/g, '_')
    .replace(/^_|_$/g, '');
  return `${slug || 'patron_crochet'}.${ext}`;
}

export async function exportAndDeliver(
  project: CrochetProject,
  format: ExportFormat,
  options: ExportOptions
): Promise<string> {
  const ext = format.toLowerCase();
  const filename = safeFileName(project.name, ext);

  if (Capacitor.isNativePlatform()) {
    if (format === 'SVG') {
      const svg = exportProjectToSvg(project, options);
      const written = await Filesystem.writeFile({
        path: filename,
        data: svg,
        directory: Directory.Cache,
        encoding: Encoding.UTF8
      });
      await Share.share({ title: project.name, url: written.uri });
      return `SVG listo para compartir (${filename})`;
    }
    if (format === 'PNG') {
      const dataUrl = exportProjectToPngDataUrl(project, options);
      const base64 = dataUrl.split(',')[1] ?? '';
      const written = await Filesystem.writeFile({
        path: filename,
        data: base64,
        directory: Directory.Cache
      });
      await Share.share({ title: project.name, url: written.uri });
      return `PNG listo para compartir (${filename})`;
    }
    const base64Pdf = exportProjectToPdfBase64(project, options);
    const written = await Filesystem.writeFile({
      path: filename,
      data: base64Pdf,
      directory: Directory.Cache
    });
    await Share.share({ title: project.name, url: written.uri });
    return `PDF listo para compartir (${filename})`;
  }

  // Web browser download
  if (format === 'SVG') {
    const svg = exportProjectToSvg(project, options);
    triggerBrowserDownload(new Blob([svg], { type: 'image/svg+xml;charset=utf-8' }), filename);
    return `Descargado ${filename}`;
  }
  if (format === 'PNG') {
    const dataUrl = exportProjectToPngDataUrl(project, options);
    const a = document.createElement('a');
    a.href = dataUrl;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    a.remove();
    return `Descargado ${filename}`;
  }
  const base64Pdf = exportProjectToPdfBase64(project, options);
  const bytes = Uint8Array.from(atob(base64Pdf), (c) => c.charCodeAt(0));
  triggerBrowserDownload(new Blob([bytes], { type: 'application/pdf' }), filename);
  return `Descargado ${filename}`;
}

function triggerBrowserDownload(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1500);
}
