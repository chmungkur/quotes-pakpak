import {
  createDesignProject,
  generateUuid,
  type DesignLayer,
  type DesignProject,
  type ProjectStatus,
  type SavedDesignSummary,
} from '../types/design';

const PROJECTS_KEY = 'quotes_pakpak_design_projects_v1';
const ACTIVE_DRAFT_ID_KEY = 'quotes_pakpak_active_draft_id_v1';
const DB_NAME = 'quotes_pakpak_assets_db';
const DB_STORE = 'assets';

// In-memory cache of loaded HTMLImageElements keyed by path/url
const loadedImageCache = new Map<string, HTMLImageElement>();
const pendingImageLoads = new Map<string, Promise<HTMLImageElement | null>>();
const assetDataUrlCache = new Map<string, string>();

let dbPromise: Promise<IDBDatabase> | null = null;

function openAssetsDb(): Promise<IDBDatabase> {
  if (dbPromise) return dbPromise;
  dbPromise = new Promise((resolve, reject) => {
    if (typeof indexedDB === 'undefined') {
      reject(new Error('IndexedDB unavailable'));
      return;
    }
    const req = indexedDB.open(DB_NAME, 1);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(DB_STORE)) {
        db.createObjectStore(DB_STORE);
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error ?? new Error('IndexedDB open error'));
  });
  return dbPromise;
}

async function putAssetInDb(key: string, dataUrl: string): Promise<void> {
  assetDataUrlCache.set(key, dataUrl);
  try {
    const db = await openAssetsDb();
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(DB_STORE, 'readwrite');
      tx.objectStore(DB_STORE).put(dataUrl, key);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
  } catch {
    try {
      localStorage.setItem(`asset_${key}`, dataUrl);
    } catch {
      // ignore fallback quota errors
    }
  }
}

async function getAssetFromDb(key: string): Promise<string | null> {
  const cached = assetDataUrlCache.get(key);
  if (cached) return cached;
  if (key.startsWith('data:') || key.startsWith('/') || key.startsWith('http')) {
    return key;
  }
  try {
    const db = await openAssetsDb();
    const val = await new Promise<string | null>((resolve) => {
      const tx = db.transaction(DB_STORE, 'readonly');
      const req = tx.objectStore(DB_STORE).get(key);
      req.onsuccess = () => resolve(typeof req.result === 'string' ? req.result : null);
      req.onerror = () => resolve(null);
    });
    if (val) {
      assetDataUrlCache.set(key, val);
      return val;
    }
  } catch {
    // fallback below
  }
  try {
    const ls = localStorage.getItem(`asset_${key}`);
    if (ls) {
      assetDataUrlCache.set(key, ls);
      return ls;
    }
  } catch {
    // ignore
  }
  return null;
}

async function deleteAssetFromDb(key: string): Promise<void> {
  assetDataUrlCache.delete(key);
  loadedImageCache.delete(key);
  try {
    const db = await openAssetsDb();
    await new Promise<void>((resolve) => {
      const tx = db.transaction(DB_STORE, 'readwrite');
      tx.objectStore(DB_STORE).delete(key);
      tx.oncomplete = () => resolve();
      tx.onerror = () => resolve();
    });
  } catch {
    // ignore
  }
  try {
    localStorage.removeItem(`asset_${key}`);
  } catch {
    // ignore
  }
}

export function getCachedImageSync(path: string | null | undefined): HTMLImageElement | null {
  if (!path) return null;
  const img = loadedImageCache.get(path);
  return img && img.complete && img.naturalWidth > 0 ? img : null;
}

export function loadImageAsset(path: string | null | undefined): Promise<HTMLImageElement | null> {
  if (!path) return Promise.resolve(null);
  const existing = getCachedImageSync(path);
  if (existing) return Promise.resolve(existing);

  const inFlight = pendingImageLoads.get(path);
  if (inFlight) return inFlight;

  const task = (async () => {
    const resolvedSrc = await getAssetFromDb(path);
    if (!resolvedSrc) return null;
    return await new Promise<HTMLImageElement | null>((resolve) => {
      const img = new Image();
      img.crossOrigin = 'anonymous';
      img.onload = () => {
        loadedImageCache.set(path, img);
        resolve(img);
      };
      img.onerror = () => resolve(null);
      img.src = resolvedSrc;
    });
  })().finally(() => {
    pendingImageLoads.delete(path);
  });

  pendingImageLoads.set(path, task);
  return task;
}

export async function preloadProjectAssets(project: DesignProject): Promise<void> {
  const keys = new Set<string>();
  keys.add('/assets/ic_pakpak_emblem.jpg');
  if (project.background.imageLocalPath) keys.add(project.background.imageLocalPath);
  for (const layer of project.layers) {
    if (layer.type === 'IMAGE' && layer.localPath) keys.add(layer.localPath);
  }
  await Promise.all([...keys].map((k) => loadImageAsset(k)));
}

export interface ImportedImageResult {
  localPath: string;
  aspectRatio: number;
}

export async function importPickedPhotoFile(
  file: File,
  maxDimPx = 1440,
): Promise<ImportedImageResult> {
  const bitmap = await createImageBitmap(file).catch(() => null);
  let srcWidth = 0;
  let srcHeight = 0;
  let drawSource: CanvasImageSource | null = null;

  if (bitmap) {
    srcWidth = bitmap.width;
    srcHeight = bitmap.height;
    drawSource = bitmap;
  } else {
    const rawDataUrl = await new Promise<string>((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(String(reader.result || ''));
      reader.onerror = () => reject(new Error('Foto tidak dapat dibaca.'));
      reader.readAsDataURL(file);
    });
    const img = await new Promise<HTMLImageElement>((resolve, reject) => {
      const el = new Image();
      el.onload = () => resolve(el);
      el.onerror = () => reject(new Error('Gagal memuat gambar.'));
      el.src = rawDataUrl;
    });
    srcWidth = img.naturalWidth;
    srcHeight = img.naturalHeight;
    drawSource = img;
  }

  if (!drawSource || srcWidth <= 0 || srcHeight <= 0) {
    throw new Error('Foto tidak dapat dibaca.');
  }

  const scale = Math.min(1, maxDimPx / Math.max(srcWidth, srcHeight));
  const outW = Math.max(1, Math.round(srcWidth * scale));
  const outH = Math.max(1, Math.round(srcHeight * scale));

  const canvas = document.createElement('canvas');
  canvas.width = outW;
  canvas.height = outH;
  const ctx = canvas.getContext('2d');
  if (!ctx) throw new Error('Canvas 2D tidak tersedia.');
  ctx.drawImage(drawSource, 0, 0, outW, outH);
  if (bitmap && typeof bitmap.close === 'function') {
    bitmap.close();
  }

  // Check if transparent pixels exist to decide PNG vs JPEG
  let hasAlpha = false;
  try {
    const sample = ctx.getImageData(0, 0, outW, outH).data;
    const step = Math.max(1, Math.floor((outW * outH) / 576));
    for (let idx = 3; idx < sample.length; idx += 4 * step) {
      if (sample[idx] < 250) {
        hasAlpha = true;
        break;
      }
    }
  } catch {
    hasAlpha = file.type === 'image/png';
  }

  const dataUrl = hasAlpha ? canvas.toDataURL('image/png') : canvas.toDataURL('image/jpeg', 0.9);
  const assetKey = `asset_img_${generateUuid()}`;
  await putAssetInDb(assetKey, dataUrl);
  await loadImageAsset(assetKey);

  return {
    localPath: assetKey,
    aspectRatio: Math.max(0.25, Math.min(4, outW / outH)),
  };
}

function readAllProjectsMap(): Record<string, DesignProject> {
  try {
    const raw = localStorage.getItem(PROJECTS_KEY);
    if (!raw) return {};
    const parsed = JSON.parse(raw);
    return parsed && typeof parsed === 'object' ? (parsed as Record<string, DesignProject>) : {};
  } catch {
    return {};
  }
}

function writeAllProjectsMap(map: Record<string, DesignProject>): void {
  try {
    localStorage.setItem(PROJECTS_KEY, JSON.stringify(map));
  } catch {
    // ignore
  }
}

export async function listSavedDesignProjects(): Promise<SavedDesignSummary[]> {
  const map = readAllProjectsMap();
  const list: SavedDesignSummary[] = [];
  for (const proj of Object.values(map)) {
    if (!proj || !proj.id) continue;
    const thumbKey = proj.thumbnailPath || `thumb_${proj.id}`;
    const thumbData = await getAssetFromDb(thumbKey);
    list.push({
      id: proj.id,
      title: (proj.title || '').trim() || 'Tanpa Judul',
      status: proj.status === 'COMPLETED' ? 'COMPLETED' : 'DRAFT',
      createdAtMs: proj.createdAtMs || Date.now(),
      updatedAtMs: proj.updatedAtMs || Date.now(),
      ratio: proj.canvasRatio || 'RATIO_1_1',
      layerCount: Array.isArray(proj.layers) ? proj.layers.length : 0,
      thumbnailPath: thumbData,
    });
  }
  return list.sort((a, b) => b.updatedAtMs - a.updatedAtMs);
}

export async function saveDesignProject(
  project: DesignProject,
  thumbnailDataUrl: string | null,
  updateActiveDraftPointer = project.status === 'DRAFT',
): Promise<DesignProject> {
  const thumbKey = `thumb_${project.id}`;
  let resolvedThumbPath = project.thumbnailPath;
  if (thumbnailDataUrl) {
    await putAssetInDb(thumbKey, thumbnailDataUrl);
    resolvedThumbPath = thumbKey;
  }

  const updated: DesignProject = {
    ...project,
    updatedAtMs: Date.now(),
    thumbnailPath: resolvedThumbPath,
  };

  const map = readAllProjectsMap();
  map[updated.id] = updated;
  writeAllProjectsMap(map);

  if (updateActiveDraftPointer && updated.status === 'DRAFT') {
    localStorage.setItem(ACTIVE_DRAFT_ID_KEY, updated.id);
  } else if (updated.status === 'COMPLETED') {
    const active = localStorage.getItem(ACTIVE_DRAFT_ID_KEY);
    if (active === updated.id) {
      localStorage.removeItem(ACTIVE_DRAFT_ID_KEY);
    }
  }
  return updated;
}

export function loadDesignProjectById(projectId: string): DesignProject | null {
  const map = readAllProjectsMap();
  const found = map[projectId];
  if (!found) return null;
  // Normalize with defaults
  return createDesignProject({
    ...found,
    layers: (found.layers || []) as DesignLayer[],
  });
}

export function loadRecoverableDraft(): DesignProject | null {
  const activeId = localStorage.getItem(ACTIVE_DRAFT_ID_KEY);
  if (!activeId) return null;
  const loaded = loadDesignProjectById(activeId);
  if (loaded && loaded.status === 'DRAFT') return loaded;
  return null;
}

export function clearActiveDraftPointer(): void {
  localStorage.removeItem(ACTIVE_DRAFT_ID_KEY);
}

export async function duplicateDesignProject(projectId: string): Promise<DesignProject> {
  const source = loadDesignProjectById(projectId);
  if (!source) throw new Error('Karya tidak ditemukan.');
  const now = Date.now();
  const newId = generateUuid();
  const sourceThumb = source.thumbnailPath ? await getAssetFromDb(source.thumbnailPath) : null;
  const copy: DesignProject = {
    ...source,
    id: newId,
    title: `${(source.title || '').trim() || 'Karya Pakpak'} (Salinan)`,
    createdAtMs: now,
    updatedAtMs: now,
    thumbnailPath: null,
  };
  return saveDesignProject(copy, sourceThumb, false);
}

export async function deleteDesignProject(projectId: string): Promise<void> {
  const map = readAllProjectsMap();
  delete map[projectId];
  writeAllProjectsMap(map);

  await deleteAssetFromDb(`thumb_${projectId}`);
  const active = localStorage.getItem(ACTIVE_DRAFT_ID_KEY);
  if (active === projectId) {
    localStorage.removeItem(ACTIVE_DRAFT_ID_KEY);
  }

  // Cleanup orphaned image assets
  const referenced = new Set<string>();
  for (const p of Object.values(map)) {
    if (p.background?.imageLocalPath) referenced.add(p.background.imageLocalPath);
    for (const l of p.layers || []) {
      if (l.type === 'IMAGE' && l.localPath) referenced.add(l.localPath);
    }
  }
  // Check IndexedDB keys if possible
  try {
    const db = await openAssetsDb();
    const keys = await new Promise<string[]>((resolve) => {
      const tx = db.transaction(DB_STORE, 'readonly');
      const req = tx.objectStore(DB_STORE).getAllKeys();
      req.onsuccess = () => resolve((req.result as string[]) || []);
      req.onerror = () => resolve([]);
    });
    for (const key of keys) {
      if (typeof key === 'string' && key.startsWith('asset_img_') && !referenced.has(key)) {
        await deleteAssetFromDb(key);
      }
    }
  } catch {
    // ignore
  }
}

export function getStatusLabel(status: ProjectStatus): string {
  return status === 'COMPLETED' ? 'Karya Selesai' : 'Draft';
}
