import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  Download,
  FolderOpen,
  Grid,
  Hand,
  Layers,
  Maximize2,
  Plus,
  Redo2,
  RotateCcw,
  Save,
  Share2,
  Undo2,
  X,
  ZoomIn,
  ZoomOut,
} from 'lucide-react';
import {
  computeSafeExportScale,
  generateProjectThumbnailDataUrl,
  renderProjectToCanvas,
} from '../canvas/designRenderer';
import { canvasToBlob, shareImageBlobOrFallback, triggerDownloadBlob } from '../canvas/textLayout';
import { CreatorInspectorPanels } from '../components/creator/CreatorInspectorPanels';
import { CreatorStageCanvas } from '../components/creator/CreatorStageCanvas';
import { PakpakOlesBorder } from '../components/PakpakOrnaments';
import { PosterQuotePickerDialog } from '../components/PosterStudioDialogs';
import { useApp } from '../context/AppContext';
import {
  clearActiveDraftPointer,
  getStatusLabel,
  importPickedPhotoFile,
  listSavedDesignProjects,
  loadDesignProjectById,
  loadRecoverableDraft,
  preloadProjectAssets,
  saveDesignProject,
} from '../data/designProjectsStore';
import {
  createDefaultBackground,
  createDefaultStarterLayers,
  createDesignProject,
  createImageLayer,
  createOrnamentLayer,
  createTextLayer,
  DesignProjectOps,
  EXPORT_FORMATS,
  EXPORT_RESOLUTIONS,
  getCanvasRatioMeta,
  type AutoSaveStatus,
  type CreatorInspectorTab,
  type DesignLayer,
  type DesignProject,
  type ExportFormatId,
  type ExportResolutionId,
  type PakpakOrnamentElementId,
  type ProjectStatus,
  type SavedDesignSummary,
} from '../types/design';

function buildInitialBlankProject(): DesignProject {
  return createDesignProject({
    title: 'Karya Pakpak',
    canvasRatio: 'RATIO_1_1',
    background: createDefaultBackground({
      mode: 'GRADIENT',
      gradientStartArgb: 0xff281715,
      gradientEndArgb: 0xff100c0b,
      gradientAngleDeg: 140,
    }),
    layers: createDefaultStarterLayers(),
  });
}

function buildPhotoProject(localPath: string, aspectRatio: number): DesignProject {
  const ratio = aspectRatio >= 1.25 ? 'RATIO_16_9' : aspectRatio <= 0.72 ? 'RATIO_9_16' : 'RATIO_4_5';
  return createDesignProject({
    title: 'Karya Foto Pakpak',
    canvasRatio: ratio,
    background: createDefaultBackground({
      mode: 'IMAGE',
      imageLocalPath: localPath,
      imageDimmerAlpha: 0.34,
    }),
    layers: [
      createTextLayer({
        name: 'Teks Utama',
        xFraction: 0.5,
        yFraction: 0.76,
        text: 'Njuah-njuah mo kita karina',
        font: 'PLAYFAIR',
        fontSizeSp: 44,
        colorArgb: 0xfffaf6ee,
        shadowRadius: 10,
      }),
    ],
  });
}

type FilePickerTarget =
  | { kind: 'ADD_IMAGE_LAYER' }
  | { kind: 'BG_PHOTO' }
  | { kind: 'REPLACE_IMAGE_LAYER'; layerId: string };

export const CustomCreatorScreen: React.FC = () => {
  const {
    quotes,
    getQuoteById,
    goBack,
    navigate,
    pendingCreatorLaunch,
    clearCreatorLaunch,
    showMessage,
  } = useApp();

  const [project, setProject] = useState<DesignProject>(() => {
    if (pendingCreatorLaunch?.mode === 'PHOTO' && pendingCreatorLaunch.photoDataUrl) {
      return buildPhotoProject(
        pendingCreatorLaunch.photoDataUrl,
        pendingCreatorLaunch.photoAspect ?? 1,
      );
    }
    if (pendingCreatorLaunch?.mode === 'PROJECT' && pendingCreatorLaunch.projectId) {
      const loaded = loadDesignProjectById(pendingCreatorLaunch.projectId);
      if (loaded) return loaded;
    }
    if (pendingCreatorLaunch?.mode === 'POSTER' && pendingCreatorLaunch.posterProject) {
      return pendingCreatorLaunch.posterProject;
    }
    return buildInitialBlankProject();
  });

  const [recoverableDraft, setRecoverableDraft] = useState<DesignProject | null>(() => {
    if (pendingCreatorLaunch?.mode === 'BLANK' || !pendingCreatorLaunch) {
      return loadRecoverableDraft();
    }
    return null;
  });

  useEffect(() => {
    if (pendingCreatorLaunch) {
      clearCreatorLaunch();
    }
  }, [pendingCreatorLaunch, clearCreatorLaunch]);

  const [undoStack, setUndoStack] = useState<DesignProject[]>([]);
  const [redoStack, setRedoStack] = useState<DesignProject[]>([]);
  const [selectedLayerId, setSelectedLayerId] = useState<string | null>(
    () => project.layers[project.layers.length - 1]?.id ?? null,
  );
  const [activeTab, setActiveTab] = useState<CreatorInspectorTab>('ADD');
  const [showGrid, setShowGrid] = useState(false);
  const [zoom, setZoom] = useState(1.0);
  const [panMode, setPanMode] = useState(false);
  const [autoSaveStatus, setAutoSaveStatus] = useState<AutoSaveStatus>('IDLE');

  const [exportResolution, setExportResolution] = useState<ExportResolutionId>('HIGH');
  const [exportFormat, setExportFormat] = useState<ExportFormatId>('PNG');
  const [jpgQuality, setJpgQuality] = useState(92);
  const [isExporting, setIsExporting] = useState(false);

  // Modals
  const [editingTextLayerId, setEditingTextLayerId] = useState<string | null>(null);
  const [draftTextModalValue, setDraftTextModalValue] = useState('');
  const [showQuotePicker, setShowQuotePicker] = useState(false);
  const [showSaveDialog, setShowSaveDialog] = useState(false);
  const [saveTitleInput, setSaveTitleInput] = useState(project.title);
  const [saveStatusInput, setSaveStatusInput] = useState<ProjectStatus>('COMPLETED');
  const [showOpenProjectsDialog, setShowOpenProjectsDialog] = useState(false);
  const [savedList, setSavedList] = useState<SavedDesignSummary[]>([]);
  const [showResetConfirm, setShowResetConfirm] = useState(false);
  const [exportPreviewModal, setExportPreviewModal] = useState<{
    dataUrl: string;
    blob: Blob;
    filename: string;
  } | null>(null);
  const [fullscreenUrl, setFullscreenUrl] = useState<string | null>(null);

  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const fileTargetRef = useRef<FilePickerTarget>({ kind: 'ADD_IMAGE_LAYER' });
  const isGestureActiveRef = useRef(false);
  const skipFirstAutosaveRef = useRef(true);

  const selectedLayer = useMemo(
    () => project.layers.find((l) => l.id === selectedLayerId) ?? null,
    [project.layers, selectedLayerId],
  );

  // Commit state change with undo history
  const commitProjectChange = useCallback(
    (updater: (prev: DesignProject) => DesignProject) => {
      setProject((prev) => {
        const next = updater(prev);
        if (next === prev) return prev;
        setUndoStack((u) => [...u.slice(-39), prev]);
        setRedoStack([]);
        return next;
      });
    },
    [],
  );

  const handleUndo = () => {
    setUndoStack((u) => {
      if (u.length === 0) return u;
      const previous = u[u.length - 1];
      setRedoStack((r) => [...r, project]);
      setProject(previous);
      return u.slice(0, -1);
    });
  };

  const handleRedo = () => {
    setRedoStack((r) => {
      if (r.length === 0) return r;
      const next = r[r.length - 1];
      setUndoStack((u) => [...u, project]);
      setProject(next);
      return r.slice(0, -1);
    });
  };

  // Live gesture hooks for smooth dragging/resizing/rotating
  const handleBeginDragGesture = useCallback(() => {
    isGestureActiveRef.current = true;
    setProject((curr) => {
      setUndoStack((u) => [...u.slice(-39), curr]);
      setRedoStack([]);
      return curr;
    });
  }, []);

  const handleUpdateLayerLive = useCallback(
    (layerId: string, updater: (layer: DesignLayer) => DesignLayer) => {
      setProject((prev) => DesignProjectOps.updateLayer(prev, layerId, updater));
    },
    [],
  );

  const handleCommitDragGesture = useCallback(() => {
    isGestureActiveRef.current = false;
  }, []);

  // Debounced autosave (650ms)
  useEffect(() => {
    if (skipFirstAutosaveRef.current) {
      skipFirstAutosaveRef.current = false;
      return;
    }
    if (isGestureActiveRef.current) return;

    setAutoSaveStatus('SAVING');
    const timer = setTimeout(() => {
      void (async () => {
        try {
          await preloadProjectAssets(project);
          const thumb = generateProjectThumbnailDataUrl(project);
          await saveDesignProject(project, thumb, project.status === 'DRAFT');
          setAutoSaveStatus('SAVED');
        } catch {
          setAutoSaveStatus('ERROR');
        }
      })();
    }, 650);

    return () => clearTimeout(timer);
  }, [project]);

  const handleSelectLayer = useCallback((id: string | null) => {
    setSelectedLayerId(id);
    if (id) setActiveTab((curr) => (curr === 'LAYERS' || curr === 'EXPORT' ? curr : 'OBJECT'));
  }, []);

  const handleAddTextLayer = () => {
    const newLayer = createTextLayer({
      name: `Teks ${project.layers.filter((l) => l.type === 'TEXT').length + 1}`,
      text: 'Ketuk untuk menyunting teks',
      colorArgb:
        project.background.mode === 'SOLID' && project.background.solidColorArgb === 0xffffffff
          ? 0xff1c1714
          : 0xfffaf6ee,
    });
    commitProjectChange((p) => DesignProjectOps.addLayer(p, newLayer));
    setSelectedLayerId(newLayer.id);
    setActiveTab('OBJECT');
  };

  const handleAddOrnamentLayer = (elementId: PakpakOrnamentElementId) => {
    const newLayer = createOrnamentLayer(elementId);
    commitProjectChange((p) => DesignProjectOps.addLayer(p, newLayer));
    setSelectedLayerId(newLayer.id);
    setActiveTab('OBJECT');
  };

  const handleInsertQuote = (quoteId: string) => {
    const q = getQuoteById(quoteId);
    if (!q) return;
    const isLight =
      project.background.mode === 'SOLID' && project.background.solidColorArgb === 0xffffffff;
    const mainTxt = createTextLayer({
      name: 'Kutipan Pakpak',
      xFraction: 0.5,
      yFraction: 0.46,
      text: `“${q.pakpakText}”`,
      font: 'PLAYFAIR',
      fontSizeSp: 38,
      colorArgb: isLight ? 0xff1c1714 : 0xfffaf6ee,
    });
    const transTxt = q.indonesianTranslation.trim()
      ? createTextLayer({
          name: 'Terjemahan',
          xFraction: 0.5,
          yFraction: 0.68,
          text: q.indonesianTranslation.trim(),
          font: 'JAKARTA',
          fontSizeSp: 22,
          colorArgb: isLight ? 0xff685b52 : 0xffe3be4b,
        })
      : null;

    commitProjectChange((p) => {
      let next = DesignProjectOps.addLayer(p, mainTxt);
      if (transTxt) next = DesignProjectOps.addLayer(next, transTxt);
      return next;
    });
    setSelectedLayerId(mainTxt.id);
    setActiveTab('OBJECT');
    showMessage('Kutipan ditambahkan ke kanvas');
  };

  const triggerFileInput = (target: FilePickerTarget) => {
    fileTargetRef.current = target;
    fileInputRef.current?.click();
  };

  const handleFilePicked = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const res = await importPickedPhotoFile(file);
      const target = fileTargetRef.current;
      if (target.kind === 'ADD_IMAGE_LAYER') {
        const imgLayer = createImageLayer(res.localPath, {
          name: `Foto ${project.layers.filter((l) => l.type === 'IMAGE').length + 1}`,
          aspectRatio: res.aspectRatio,
        });
        commitProjectChange((p) => DesignProjectOps.addLayer(p, imgLayer));
        setSelectedLayerId(imgLayer.id);
        setActiveTab('OBJECT');
      } else if (target.kind === 'BG_PHOTO') {
        commitProjectChange((p) => ({
          ...p,
          background: {
            ...p.background,
            mode: 'IMAGE',
            imageLocalPath: res.localPath,
          },
        }));
        setActiveTab('BACKGROUND');
      } else if (target.kind === 'REPLACE_IMAGE_LAYER') {
        commitProjectChange((p) =>
          DesignProjectOps.updateLayer(p, target.layerId, (l) =>
            l.type === 'IMAGE' ? { ...l, localPath: res.localPath, aspectRatio: res.aspectRatio } : l,
          ),
        );
      }
    } catch (err) {
      showMessage(err instanceof Error ? err.message : 'Gagal memuat foto.');
    }
  };

  const openTextEditorModal = (layerId: string) => {
    const layer = project.layers.find((l) => l.id === layerId);
    if (!layer || layer.type !== 'TEXT') return;
    setEditingTextLayerId(layerId);
    setDraftTextModalValue(layer.text);
  };

  const renderExportResult = async (scaleOverride?: number) => {
    await preloadProjectAssets(project);
    const resMeta = EXPORT_RESOLUTIONS.find((r) => r.id === exportResolution) ?? EXPORT_RESOLUTIONS[1];
    const fmtMeta = EXPORT_FORMATS.find((f) => f.id === exportFormat) ?? EXPORT_FORMATS[0];
    const reqScale = scaleOverride ?? resMeta.scaleMultiplier;
    const safeScale = computeSafeExportScale(project.canvasRatio, reqScale);

    const canvas = document.createElement('canvas');
    renderProjectToCanvas(canvas, project, safeScale);
    const blob = await canvasToBlob(
      canvas,
      fmtMeta.mimeType,
      exportFormat === 'JPG' ? jpgQuality / 100 : 0.98,
    );
    const safeTitle = project.title.toLowerCase().replace(/[^a-z0-9]+/g, '_') || 'karya_pakpak';
    return {
      dataUrl: canvas.toDataURL(fmtMeta.mimeType, exportFormat === 'JPG' ? jpgQuality / 100 : 0.96),
      blob,
      filename: `${safeTitle}.${fmtMeta.extension}`,
    };
  };

  const handleOpenExportPreview = async () => {
    setIsExporting(true);
    try {
      const result = await renderExportResult();
      setExportPreviewModal(result);
    } catch {
      showMessage('Gagal mengekspor desain.');
    } finally {
      setIsExporting(false);
    }
  };

  const handleDirectShare = async () => {
    setIsExporting(true);
    try {
      const result = await renderExportResult();
      const outcome = await shareImageBlobOrFallback(
        result.blob,
        result.filename,
        project.title,
        'Dibuat dengan Editor Kanvas QUOTES PAKPAK',
      );
      if (outcome === 'downloaded') showMessage('Karya diunduh untuk dibagikan');
    } catch (err) {
      if (err instanceof DOMException && err.name === 'AbortError') return;
      showMessage('Gagal membagikan karya.');
    } finally {
      setIsExporting(false);
    }
  };

  const handleSaveProjectConfirm = async () => {
    try {
      await preloadProjectAssets(project);
      const nextProj: DesignProject = {
        ...project,
        title: saveTitleInput.trim() || 'Karya Pakpak',
        status: saveStatusInput,
      };
      const thumb = generateProjectThumbnailDataUrl(nextProj);
      const saved = await saveDesignProject(nextProj, thumb, nextProj.status === 'DRAFT');
      setProject(saved);
      setShowSaveDialog(false);
      setAutoSaveStatus('SAVED');
      showMessage(
        saved.status === 'COMPLETED'
          ? 'Karya disimpan ke tab Karya Saya'
          : 'Draft disimpan ke tab Draft Saya',
      );
    } catch {
      showMessage('Gagal menyimpan proyek.');
    }
  };

  const handleStartNewProject = () => {
    clearActiveDraftPointer();
    const fresh = buildInitialBlankProject();
    setProject(fresh);
    setUndoStack([]);
    setRedoStack([]);
    setSelectedLayerId(fresh.layers[fresh.layers.length - 1]?.id ?? null);
    setRecoverableDraft(null);
    showMessage('Kanvas baru dimulai');
  };

  const autoSaveText =
    autoSaveStatus === 'SAVING'
      ? 'Menyimpan...'
      : autoSaveStatus === 'SAVED'
        ? 'Tersimpan luring'
        : autoSaveStatus === 'ERROR'
          ? 'Gagal simpan'
          : 'Siap';

  const ratioMeta = getCanvasRatioMeta(project.canvasRatio);

  return (
    <div className="space-y-3 pb-8">
      <input
        ref={fileInputRef}
        type="file"
        accept="image/*"
        onChange={handleFilePicked}
        className="hidden"
      />

      {/* Top Header Bar */}
      <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-3 flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2 min-w-0">
          <button
            type="button"
            onClick={goBack}
            aria-label="Kembali"
            className="min-h-[40px] min-w-[40px] inline-flex items-center justify-center rounded-xl border border-[#DCD1C2] dark:border-[#3F352E]"
          >
            <ArrowLeft className="w-4 h-4" />
          </button>
          <div className="min-w-0">
            <h1 className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA] truncate">
              {project.title}
            </h1>
            <div className="text-[11px] text-[#685B52] dark:text-[#B8ACA2] tabular-nums">
              {ratioMeta.label} • {autoSaveText}
            </div>
          </div>
        </div>

        <div className="flex items-center gap-1.5">
          <button
            type="button"
            disabled={undoStack.length === 0}
            onClick={handleUndo}
            title="Undo"
            className="min-h-[38px] min-w-[38px] inline-flex items-center justify-center rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] disabled:opacity-35"
          >
            <Undo2 className="w-4 h-4" />
          </button>
          <button
            type="button"
            disabled={redoStack.length === 0}
            onClick={handleRedo}
            title="Redo"
            className="min-h-[38px] min-w-[38px] inline-flex items-center justify-center rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] disabled:opacity-35"
          >
            <Redo2 className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={() => {
              setSaveTitleInput(project.title);
              setSaveStatusInput(project.status);
              setShowSaveDialog(true);
            }}
            className="min-h-[38px] inline-flex items-center gap-1.5 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] px-3 py-1.5 text-xs font-bold"
          >
            <Save className="w-3.5 h-3.5" />
            Simpan
          </button>
        </div>
      </div>

      {/* Sub-Action Strip */}
      <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
        <div className="flex flex-wrap items-center gap-1.5">
          <button
            type="button"
            onClick={() => navigate({ name: 'galeri_karya' })}
            className="inline-flex items-center gap-1 rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-2.5 py-1.5 font-semibold"
          >
            <Layers className="w-3.5 h-3.5 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            Galeri
          </button>
          <button
            type="button"
            onClick={() => {
              void listSavedDesignProjects().then((list) => {
                setSavedList(list);
                setShowOpenProjectsDialog(true);
              });
            }}
            className="inline-flex items-center gap-1 rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-2.5 py-1.5 font-semibold"
          >
            <FolderOpen className="w-3.5 h-3.5" />
            Buka
          </button>
          <button
            type="button"
            onClick={handleStartNewProject}
            className="inline-flex items-center gap-1 rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-2.5 py-1.5 font-semibold"
          >
            <Plus className="w-3.5 h-3.5" />
            Baru
          </button>
          <button
            type="button"
            onClick={() => setShowResetConfirm(true)}
            className="inline-flex items-center gap-1 rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-2.5 py-1.5 font-semibold text-[#BA1A1A] dark:text-[#F28B82]"
          >
            <RotateCcw className="w-3.5 h-3.5" />
            Reset
          </button>
        </div>
      </div>

      {/* Recoverable Draft Banner */}
      {recoverableDraft && recoverableDraft.id !== project.id && (
        <div className="rounded-2xl bg-[#FAF0D4] dark:bg-[#3E300B] border border-[#E3BE4B]/50 p-3 flex flex-wrap items-center justify-between gap-2">
          <span className="text-xs font-semibold text-[#1C1714] dark:text-[#FAF6EE]">
            Ditemukan draft terakhir “{recoverableDraft.title}”. Lanjutkan?
          </span>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => setRecoverableDraft(null)}
              className="text-xs font-semibold text-[#685B52] dark:text-[#DCD1C2] px-2 py-1"
            >
              Abaikan
            </button>
            <button
              type="button"
              onClick={() => {
                setProject(recoverableDraft);
                setUndoStack([]);
                setRedoStack([]);
                setSelectedLayerId(recoverableDraft.layers[recoverableDraft.layers.length - 1]?.id ?? null);
                setRecoverableDraft(null);
                showMessage('Draft dipulihkan');
              }}
              className="rounded-xl bg-[#9E1B1E] text-white px-3 py-1.5 text-xs font-bold"
            >
              Pulihkan Draft
            </button>
          </div>
        </div>
      )}

      {/* Main Editor Workspace: Responsive Side-by-side on Desktop */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 items-start">
        {/* Stage + Stage Toolbar */}
        <div className="lg:col-span-6 space-y-2.5">
          <CreatorStageCanvas
            project={project}
            selectedLayerId={selectedLayerId}
            showGrid={showGrid}
            zoom={zoom}
            panMode={panMode}
            onSelectLayer={handleSelectLayer}
            onBeginDragGesture={handleBeginDragGesture}
            onUpdateLayerLive={handleUpdateLayerLive}
            onCommitDragGesture={handleCommitDragGesture}
            onDoubleClickTextLayer={openTextEditorModal}
          />

          {/* Stage Zoom & Grid Controls */}
          <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-3 py-2 flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-1">
              <button
                type="button"
                onClick={() => setZoom((z) => Math.max(0.7, +(z - 0.15).toFixed(2)))}
                className="p-2 rounded-lg hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
                title="Perkecil"
              >
                <ZoomOut className="w-4 h-4" />
              </button>
              <button
                type="button"
                onClick={() => setZoom(1.0)}
                className="px-2 py-1 rounded-lg text-xs font-mono tabular-nums font-bold"
                title="Reset Zoom 100%"
              >
                {Math.round(zoom * 100)}%
              </button>
              <button
                type="button"
                onClick={() => setZoom((z) => Math.min(3.0, +(z + 0.15).toFixed(2)))}
                className="p-2 rounded-lg hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
                title="Perbesar"
              >
                <ZoomIn className="w-4 h-4" />
              </button>
            </div>

            <div className="flex items-center gap-1.5">
              <button
                type="button"
                onClick={() => setShowGrid((g) => !g)}
                className={`inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl text-xs font-semibold border ${
                  showGrid
                    ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                    : 'border-[#DCD1C2] dark:border-[#3F352E]'
                }`}
              >
                <Grid className="w-3.5 h-3.5" />
                Grid
              </button>
              <button
                type="button"
                onClick={() => setPanMode((p) => !p)}
                className={`inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl text-xs font-semibold border ${
                  panMode
                    ? 'bg-[#1C1714] text-[#FAF6EE] dark:bg-[#E3BE4B] dark:text-[#14110F]'
                    : 'border-[#DCD1C2] dark:border-[#3F352E]'
                }`}
              >
                <Hand className="w-3.5 h-3.5" />
                Geser
              </button>
              <button
                type="button"
                onClick={() => {
                  void renderExportResult(0.9).then((r) => setFullscreenUrl(r.dataUrl));
                }}
                className="p-2 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E]"
                title="Pratinjau Layar Penuh"
              >
                <Maximize2 className="w-3.5 h-3.5" />
              </button>
            </div>
          </div>

          {/* Primary Bottom Action Row */}
          <div className="grid grid-cols-2 gap-3">
            <button
              type="button"
              disabled={isExporting}
              onClick={() => void handleOpenExportPreview()}
              className="min-h-[46px] inline-flex items-center justify-center gap-2 rounded-2xl border border-[#9E1B1E] dark:border-[#E3BE4B] text-[#9E1B1E] dark:text-[#E3BE4B] text-xs font-bold hover:bg-[#9E1B1E]/5 disabled:opacity-50"
            >
              <Download className="w-4 h-4" />
              Ekspor {exportFormat}
            </button>
            <button
              type="button"
              disabled={isExporting}
              onClick={() => void handleDirectShare()}
              className="min-h-[46px] inline-flex items-center justify-center gap-2 rounded-2xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white text-xs font-bold hover:brightness-110 disabled:opacity-50"
            >
              <Share2 className="w-4 h-4" />
              Bagikan
            </button>
          </div>
        </div>

        {/* Inspector Panel */}
        <div className="lg:col-span-6 rounded-3xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden shadow-xs">
          {/* 5 Tabs */}
          <div className="grid grid-cols-5 border-b border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F]">
            {(
              [
                { id: 'ADD' as CreatorInspectorTab, label: 'Tambah' },
                { id: 'BACKGROUND' as CreatorInspectorTab, label: 'Latar' },
                { id: 'OBJECT' as CreatorInspectorTab, label: 'Objek' },
                { id: 'LAYERS' as CreatorInspectorTab, label: 'Layer' },
                { id: 'EXPORT' as CreatorInspectorTab, label: 'Ekspor' },
              ] as const
            ).map((tab) => {
              const active = activeTab === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  onClick={() => setActiveTab(tab.id)}
                  className={`min-h-[44px] text-xs font-bold border-b-2 transition ${
                    active
                      ? 'border-[#9E1B1E] dark:border-[#E3BE4B] text-[#9E1B1E] dark:text-[#E3BE4B] bg-white dark:bg-[#1E1916]'
                      : 'border-transparent text-[#685B52] dark:text-[#B8ACA2]'
                  }`}
                >
                  {tab.label}
                </button>
              );
            })}
          </div>

          <div className="p-4 max-h-[540px] overflow-y-auto">
            <CreatorInspectorPanels
              activeTab={activeTab}
              project={project}
              selectedLayer={selectedLayer}
              selectedLayerId={selectedLayerId}
              exportResolution={exportResolution}
              exportFormat={exportFormat}
              jpgQuality={jpgQuality}
              onChangeProject={commitProjectChange}
              onSelectLayer={handleSelectLayer}
              onAddTextLayer={handleAddTextLayer}
              onTriggerAddImageLayer={() => triggerFileInput({ kind: 'ADD_IMAGE_LAYER' })}
              onOpenQuotePicker={() => setShowQuotePicker(true)}
              onAddOrnamentLayer={handleAddOrnamentLayer}
              onTriggerPickBgPhoto={() => triggerFileInput({ kind: 'BG_PHOTO' })}
              onTriggerReplaceImageLayer={(layerId) =>
                triggerFileInput({ kind: 'REPLACE_IMAGE_LAYER', layerId })
              }
              onOpenEditTextModal={openTextEditorModal}
              onChangeExportResolution={setExportResolution}
              onChangeExportFormat={setExportFormat}
              onChangeJpgQuality={setJpgQuality}
              onOpenFullscreen={() => {
                void renderExportResult(0.9).then((r) => setFullscreenUrl(r.dataUrl));
              }}
              onOpenSaveDialog={() => {
                setSaveTitleInput(project.title);
                setSaveStatusInput(project.status);
                setShowSaveDialog(true);
              }}
            />
          </div>
        </div>
      </div>

      {/* Large Text Editor Modal */}
      {editingTextLayerId && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setEditingTextLayerId(null)}
        >
          <div
            className="w-full max-w-md rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="text-base font-bold">Sunting Teks Layer</h3>
            <textarea
              rows={5}
              autoFocus
              value={draftTextModalValue}
              onChange={(e) => setDraftTextModalValue(e.target.value)}
              className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] p-3 text-sm"
            />
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setEditingTextLayerId(null)}
                className="px-4 py-2 rounded-xl text-xs font-semibold text-[#685B52]"
              >
                Batal
              </button>
              <button
                type="button"
                onClick={() => {
                  const id = editingTextLayerId;
                  commitProjectChange((p) =>
                    DesignProjectOps.updateLayer(p, id, (l) =>
                      l.type === 'TEXT' ? { ...l, text: draftTextModalValue } : l,
                    ),
                  );
                  setEditingTextLayerId(null);
                }}
                className="px-4 py-2 rounded-xl bg-[#9E1B1E] text-white text-xs font-bold"
              >
                Terapkan
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Quote Picker Modal */}
      {showQuotePicker && (
        <PosterQuotePickerDialog
          availableQuotes={quotes}
          onSelectQuote={handleInsertQuote}
          onOpenCustomCreator={() => setShowQuotePicker(false)}
          onDismiss={() => setShowQuotePicker(false)}
        />
      )}

      {/* Save Project Dialog */}
      {showSaveDialog && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setShowSaveDialog(false)}
        >
          <div
            className="w-full max-w-sm rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="text-base font-bold">Simpan Proyek Karya</h3>
            <div className="space-y-3">
              <div>
                <label className="block text-xs font-semibold mb-1">Judul Karya</label>
                <input
                  type="text"
                  value={saveTitleInput}
                  onChange={(e) => setSaveTitleInput(e.target.value)}
                  className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2 text-sm"
                />
              </div>
              <div className="grid grid-cols-2 gap-2">
                {(
                  [
                    { id: 'COMPLETED' as ProjectStatus, label: 'Karya Selesai' },
                    { id: 'DRAFT' as ProjectStatus, label: 'Simpan sbg Draft' },
                  ] as const
                ).map((st) => (
                  <button
                    key={st.id}
                    type="button"
                    onClick={() => setSaveStatusInput(st.id)}
                    className={`py-2 rounded-xl text-xs font-bold border ${
                      saveStatusInput === st.id
                        ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                        : 'border-[#DCD1C2] dark:border-[#3F352E]'
                    }`}
                  >
                    {st.label}
                  </button>
                ))}
              </div>
            </div>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowSaveDialog(false)}
                className="px-4 py-2 rounded-xl text-xs font-semibold text-[#685B52]"
              >
                Batal
              </button>
              <button
                type="button"
                onClick={() => void handleSaveProjectConfirm()}
                className="px-4 py-2 rounded-xl bg-[#9E1B1E] text-white text-xs font-bold"
              >
                Simpan
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Open Saved Project Dialog */}
      {showOpenProjectsDialog && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setShowOpenProjectsDialog(false)}
        >
          <div
            className="w-full max-w-md max-h-[80vh] flex flex-col rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <PakpakOlesBorder height={5} />
            <div className="p-4 border-b border-[#DCD1C2]/60 dark:border-[#3F352E]/60 flex items-center justify-between">
              <h3 className="text-base font-bold">Buka Karya &amp; Draft Tersimpan</h3>
              <button type="button" onClick={() => setShowOpenProjectsDialog(false)} className="p-1">
                <X className="w-4 h-4" />
              </button>
            </div>
            <div className="flex-1 overflow-y-auto p-4 space-y-2">
              {savedList.length === 0 ? (
                <p className="text-xs text-[#685B52] py-6 text-center">Belum ada proyek tersimpan.</p>
              ) : (
                savedList.map((item) => (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => {
                      const loaded = loadDesignProjectById(item.id);
                      if (loaded) {
                        setProject(loaded);
                        setUndoStack([]);
                        setRedoStack([]);
                        setSelectedLayerId(loaded.layers[loaded.layers.length - 1]?.id ?? null);
                        setShowOpenProjectsDialog(false);
                        showMessage(`Memuat "${loaded.title}"`);
                      }
                    }}
                    className="w-full text-left rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] p-3 flex items-center gap-3 hover:border-[#9E1B1E]"
                  >
                    {item.thumbnailPath ? (
                      <img
                        src={item.thumbnailPath}
                        alt=""
                        className="w-12 h-12 rounded-lg object-cover bg-[#14110F] shrink-0"
                      />
                    ) : (
                      <div className="w-12 h-12 rounded-lg bg-[#14110F] flex items-center justify-center shrink-0">
                        <Layers className="w-5 h-5 text-[#E3BE4B]" />
                      </div>
                    )}
                    <div className="min-w-0 flex-1">
                      <div className="text-sm font-bold truncate">{item.title}</div>
                      <div className="text-[11px] text-[#685B52] dark:text-[#B8ACA2]">
                        {getStatusLabel(item.status)} • {item.layerCount} layer
                      </div>
                    </div>
                  </button>
                ))
              )}
            </div>
          </div>
        </div>
      )}

      {/* Reset Confirmation Dialog */}
      {showResetConfirm && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setShowResetConfirm(false)}
        >
          <div
            className="w-full max-w-sm rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="text-base font-bold">Reset Kanvas?</h3>
            <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
              Seluruh perubahan pada kanvas saat ini akan dikembalikan ke tata letak awal.
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowResetConfirm(false)}
                className="px-4 py-2 rounded-xl text-xs font-semibold text-[#685B52]"
              >
                Batal
              </button>
              <button
                type="button"
                onClick={() => {
                  const fresh = buildInitialBlankProject();
                  commitProjectChange(() => fresh);
                  setSelectedLayerId(fresh.layers[fresh.layers.length - 1]?.id ?? null);
                  setShowResetConfirm(false);
                }}
                className="px-4 py-2 rounded-xl bg-[#BA1A1A] text-white text-xs font-bold"
              >
                Reset Kanvas
              </button>
            </div>
          </div>
        </div>
      )}

      {/* HD Export Preview Modal */}
      {exportPreviewModal && (
        <div className="fixed inset-0 z-50 flex flex-col bg-[#14110F] text-[#FAF6EE] p-4">
          <div className="flex items-center justify-between gap-3">
            <div>
              <h3 className="text-base font-bold">Hasil Render HD Siap Ekspor</h3>
              <p className="text-xs text-[#E3BE4B]">{exportPreviewModal.filename}</p>
            </div>
            <button
              type="button"
              onClick={() => setExportPreviewModal(null)}
              className="p-2 rounded-xl hover:bg-white/10"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
          <div className="flex-1 my-3 overflow-hidden flex items-center justify-center bg-black/40 rounded-2xl p-2">
            <img
              src={exportPreviewModal.dataUrl}
              alt="Hasil Ekspor"
              className="max-h-full max-w-full object-contain rounded-xl shadow-2xl"
            />
          </div>
          <div className="flex gap-3 max-w-md mx-auto w-full">
            <button
              type="button"
              onClick={() => {
                triggerDownloadBlob(exportPreviewModal.blob, exportPreviewModal.filename);
                showMessage(`Berhasil mengunduh ${exportPreviewModal.filename}`);
              }}
              className="flex-1 min-h-[46px] inline-flex items-center justify-center gap-2 rounded-xl border border-[#E3BE4B] text-xs font-bold"
            >
              <Download className="w-4 h-4" />
              Unduh {exportFormat}
            </button>
            <button
              type="button"
              onClick={() => {
                void shareImageBlobOrFallback(
                  exportPreviewModal.blob,
                  exportPreviewModal.filename,
                  project.title,
                  'Dibuat dengan Studio Karya QUOTES PAKPAK',
                ).catch(() => {});
              }}
              className="flex-1 min-h-[46px] inline-flex items-center justify-center gap-2 rounded-xl bg-[#9E1B1E] text-white text-xs font-bold"
            >
              <Share2 className="w-4 h-4" />
              Bagikan
            </button>
          </div>
        </div>
      )}

      {/* Fullscreen Preview */}
      {fullscreenUrl && (
        <div
          className="fixed inset-0 z-50 flex flex-col bg-[#14110F] text-[#FAF6EE] p-4"
          onClick={() => setFullscreenUrl(null)}
        >
          <div className="flex items-center justify-between">
            <span className="text-sm font-bold text-[#E3BE4B]">Pratinjau Penuh — {project.title}</span>
            <button type="button" onClick={() => setFullscreenUrl(null)} className="p-2">
              <X className="w-5 h-5" />
            </button>
          </div>
          <div className="flex-1 flex items-center justify-center overflow-hidden p-2">
            <img
              src={fullscreenUrl}
              alt="Pratinjau Kanvas"
              className="max-h-full max-w-full object-contain rounded-xl shadow-2xl"
            />
          </div>
        </div>
      )}
    </div>
  );
};
