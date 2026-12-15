import React, { useEffect, useMemo, useState } from 'react';
import {
  ArrowLeft,
  Copy,
  Download,
  Edit3,
  Eye,
  Layers,
  Plus,
  Search,
  Share2,
  Trash2,
  X,
} from 'lucide-react';
import { renderProjectToCanvas } from '../canvas/designRenderer';
import { canvasToBlob, shareImageBlobOrFallback, triggerDownloadBlob } from '../canvas/textLayout';
import { PakpakOlesBorder } from '../components/PakpakOrnaments';
import { useApp } from '../context/AppContext';
import {
  deleteDesignProject,
  duplicateDesignProject,
  listSavedDesignProjects,
  loadDesignProjectById,
  preloadProjectAssets,
} from '../data/designProjectsStore';
import { getCanvasRatioMeta, type ProjectStatus, type SavedDesignSummary } from '../types/design';

export const MyCreationsGalleryScreen: React.FC = () => {
  const { goBack, launchBlankCreator, launchCreatorWithProjectId, showMessage } = useApp();
  const [projects, setProjects] = useState<SavedDesignSummary[]>([]);
  const [activeTab, setActiveTab] = useState<ProjectStatus>('COMPLETED');
  const [searchTerm, setSearchTerm] = useState('');
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);
  const [previewProject, setPreviewProject] = useState<{
    summary: SavedDesignSummary;
    imageUrl: string;
  } | null>(null);

  const refreshList = async () => {
    const list = await listSavedDesignProjects();
    setProjects(list);
  };

  useEffect(() => {
    void refreshList();
  }, []);

  const completedCount = useMemo(
    () => projects.filter((p) => p.status === 'COMPLETED').length,
    [projects],
  );
  const draftCount = useMemo(
    () => projects.filter((p) => p.status === 'DRAFT').length,
    [projects],
  );

  const visibleProjects = useMemo(() => {
    const term = searchTerm.trim().toLowerCase();
    return projects.filter((p) => {
      if (p.status !== activeTab) return false;
      if (!term) return true;
      return p.title.toLowerCase().includes(term);
    });
  }, [projects, activeTab, searchTerm]);

  const handleRenderProjectBlob = async (projectId: string) => {
    const proj = loadDesignProjectById(projectId);
    if (!proj) throw new Error('Proyek tidak ditemukan.');
    await preloadProjectAssets(proj);
    const canvas = document.createElement('canvas');
    renderProjectToCanvas(canvas, proj, 1.5);
    return await canvasToBlob(canvas, 'image/png', 0.96);
  };

  const handleOpenPreview = async (summary: SavedDesignSummary) => {
    try {
      const proj = loadDesignProjectById(summary.id);
      if (!proj) return;
      await preloadProjectAssets(proj);
      const canvas = document.createElement('canvas');
      renderProjectToCanvas(canvas, proj, 1.0);
      setPreviewProject({ summary, imageUrl: canvas.toDataURL('image/png') });
    } catch {
      showMessage('Gagal merender pratinjau karya.');
    }
  };

  const handleDownload = async (summary: SavedDesignSummary) => {
    try {
      const blob = await handleRenderProjectBlob(summary.id);
      const safeName = summary.title.toLowerCase().replace(/[^a-z0-9]+/g, '_') || 'karya_pakpak';
      triggerDownloadBlob(blob, `${safeName}.png`);
      showMessage('Karya diunduh sebagai PNG HD');
    } catch {
      showMessage('Gagal mengekspor karya.');
    }
  };

  const handleShare = async (summary: SavedDesignSummary) => {
    try {
      const blob = await handleRenderProjectBlob(summary.id);
      const safeName = summary.title.toLowerCase().replace(/[^a-z0-9]+/g, '_') || 'karya_pakpak';
      const outcome = await shareImageBlobOrFallback(
        blob,
        `${safeName}.png`,
        summary.title,
        'Dibuat dengan Studio Karya QUOTES PAKPAK',
      );
      if (outcome === 'downloaded') showMessage('Gambar diunduh untuk dibagikan');
    } catch (err) {
      if (err instanceof DOMException && err.name === 'AbortError') return;
      showMessage('Gagal membagikan karya.');
    }
  };

  const handleDuplicate = async (projectId: string) => {
    try {
      await duplicateDesignProject(projectId);
      await refreshList();
      showMessage('Karya berhasil diduplikasi');
    } catch {
      showMessage('Gagal menduplikasi karya.');
    }
  };

  const handleConfirmDelete = async () => {
    if (!confirmDeleteId) return;
    await deleteDesignProject(confirmDeleteId);
    setConfirmDeleteId(null);
    await refreshList();
    showMessage('Karya dihapus');
  };

  return (
    <div className="space-y-5 pb-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={goBack}
            aria-label="Kembali"
            className="min-h-[44px] min-w-[44px] inline-flex items-center justify-center rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E]"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <div>
            <h1 className="text-xl font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Galeri Karya &amp; Draft Saya
            </h1>
            <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
              Kelola desain poster &amp; draft luring Anda
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={launchBlankCreator}
          className="min-h-[42px] inline-flex items-center gap-1.5 rounded-xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white px-4 py-2 text-xs font-bold"
        >
          <Plus className="w-4 h-4" />
          Karya Baru
        </button>
      </div>

      {/* Tabs KARYA SAYA vs DRAFT SAYA */}
      <div className="grid grid-cols-2 gap-2 rounded-2xl bg-[#F1EAE0] dark:bg-[#1E1916] p-1.5 border border-[#DCD1C2] dark:border-[#3F352E]">
        <button
          type="button"
          onClick={() => setActiveTab('COMPLETED')}
          className={`min-h-[42px] rounded-xl text-xs sm:text-sm font-bold tabular-nums transition ${
            activeTab === 'COMPLETED'
              ? 'bg-[#9E1B1E] text-white shadow-xs'
              : 'text-[#685B52] dark:text-[#B8ACA2]'
          }`}
        >
          KARYA SAYA ({completedCount})
        </button>
        <button
          type="button"
          onClick={() => setActiveTab('DRAFT')}
          className={`min-h-[42px] rounded-xl text-xs sm:text-sm font-bold tabular-nums transition ${
            activeTab === 'DRAFT'
              ? 'bg-[#9E1B1E] text-white shadow-xs'
              : 'text-[#685B52] dark:text-[#B8ACA2]'
          }`}
        >
          DRAFT SAYA ({draftCount})
        </button>
      </div>

      {/* Search Bar */}
      <div className="relative">
        <Search className="w-4 h-4 text-[#685B52] absolute left-3.5 top-1/2 -translate-y-1/2" />
        <input
          type="text"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          placeholder="Cari judul karya atau draft..."
          className="w-full min-h-[42px] rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] pl-10 pr-4 py-2 text-sm"
        />
      </div>

      {visibleProjects.length === 0 ? (
        <div className="rounded-3xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-10 text-center space-y-3">
          <Layers className="w-8 h-8 mx-auto text-[#685B52]/60" />
          <h2 className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
            {activeTab === 'COMPLETED' ? 'Belum Ada Karya Selesai' : 'Belum Ada Draft Tersimpan'}
          </h2>
          <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] max-w-sm mx-auto">
            Mulai desain di Editor Kanvas Pro, lalu simpan atau ekspor agar tersimpan di tab ini.
          </p>
          <button
            type="button"
            onClick={launchBlankCreator}
            className="rounded-xl bg-[#9E1B1E] text-white px-5 py-2 text-xs font-bold"
          >
            Buka Editor Kanvas
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {visibleProjects.map((proj) => {
            const ratio = getCanvasRatioMeta(proj.ratio);
            return (
              <div
                key={proj.id}
                className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden flex flex-col"
              >
                <div
                  onClick={() => void handleOpenPreview(proj)}
                  className="cursor-pointer h-48 bg-[#14110F] flex items-center justify-center overflow-hidden"
                >
                  {proj.thumbnailPath ? (
                    <img
                      src={proj.thumbnailPath}
                      alt={proj.title}
                      className="h-full w-full object-contain"
                    />
                  ) : (
                    <Layers className="w-10 h-10 text-[#E3BE4B]/60" />
                  )}
                </div>

                <div className="p-4 flex-1 flex flex-col justify-between gap-3">
                  <div>
                    <h3 className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA] truncate">
                      {proj.title}
                    </h3>
                    <div className="text-[11px] text-[#685B52] dark:text-[#B8ACA2] mt-0.5 tabular-nums">
                      {ratio.shortLabel} • {proj.layerCount} layer •{' '}
                      {new Date(proj.updatedAtMs).toLocaleDateString('id-ID')}
                    </div>
                  </div>

                  <div className="flex flex-wrap items-center gap-1.5 pt-2 border-t border-[#DCD1C2]/50 dark:border-[#3F352E]/50">
                    <button
                      type="button"
                      onClick={() => launchCreatorWithProjectId(proj.id)}
                      className="flex-1 min-h-[36px] inline-flex items-center justify-center gap-1.5 rounded-xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white px-3 py-1.5 text-xs font-bold"
                    >
                      <Edit3 className="w-3.5 h-3.5" />
                      {proj.status === 'DRAFT' ? 'Lanjutkan' : 'Edit Kembali'}
                    </button>
                    <button
                      type="button"
                      onClick={() => void handleOpenPreview(proj)}
                      title="Lihat Penuh"
                      className="min-h-[36px] min-w-[36px] inline-flex items-center justify-center rounded-xl border border-[#DCD1C2] dark:border-[#3F352E]"
                    >
                      <Eye className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() => void handleDuplicate(proj.id)}
                      title="Duplikasi"
                      className="min-h-[36px] min-w-[36px] inline-flex items-center justify-center rounded-xl border border-[#DCD1C2] dark:border-[#3F352E]"
                    >
                      <Copy className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() => void handleShare(proj)}
                      title="Bagikan"
                      className="min-h-[36px] min-w-[36px] inline-flex items-center justify-center rounded-xl border border-[#DCD1C2] dark:border-[#3F352E]"
                    >
                      <Share2 className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() => setConfirmDeleteId(proj.id)}
                      title="Hapus"
                      className="min-h-[36px] min-w-[36px] inline-flex items-center justify-center rounded-xl border border-[#BA1A1A]/35 text-[#BA1A1A] dark:text-[#F28B82]"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Fullscreen View Modal */}
      {previewProject && (
        <div className="fixed inset-0 z-50 flex flex-col bg-[#14110F] text-[#FAF6EE] p-4">
          <PakpakOlesBorder height={4} />
          <div className="flex items-center justify-between gap-3 py-3">
            <div className="min-w-0">
              <h3 className="text-base font-bold truncate">{previewProject.summary.title}</h3>
              <p className="text-xs text-[#E3BE4B]">
                {getCanvasRatioMeta(previewProject.summary.ratio).label}
              </p>
            </div>
            <button
              type="button"
              onClick={() => setPreviewProject(null)}
              className="p-2 rounded-xl hover:bg-white/10"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
          <div className="flex-1 overflow-hidden flex items-center justify-center bg-black/30 rounded-2xl p-2">
            <img
              src={previewProject.imageUrl}
              alt={previewProject.summary.title}
              className="max-h-full max-w-full object-contain rounded-xl shadow-2xl"
            />
          </div>
          <div className="flex flex-wrap gap-2.5 max-w-lg mx-auto w-full pt-3">
            <button
              type="button"
              onClick={() => void handleDownload(previewProject.summary)}
              className="flex-1 min-h-[44px] inline-flex items-center justify-center gap-2 rounded-xl border border-[#E3BE4B]/60 text-xs font-bold"
            >
              <Download className="w-4 h-4" />
              Unduh PNG
            </button>
            <button
              type="button"
              onClick={() => void handleShare(previewProject.summary)}
              className="flex-1 min-h-[44px] inline-flex items-center justify-center gap-2 rounded-xl border border-[#DCD1C2]/40 text-xs font-bold"
            >
              <Share2 className="w-4 h-4" />
              Bagikan
            </button>
            <button
              type="button"
              onClick={() => {
                const id = previewProject.summary.id;
                setPreviewProject(null);
                launchCreatorWithProjectId(id);
              }}
              className="flex-1 min-h-[44px] inline-flex items-center justify-center gap-2 rounded-xl bg-[#9E1B1E] text-white text-xs font-bold"
            >
              <Edit3 className="w-4 h-4" />
              Edit Kembali
            </button>
          </div>
        </div>
      )}

      {/* Delete Confirmation Modal */}
      {confirmDeleteId && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setConfirmDeleteId(null)}
        >
          <div
            className="w-full max-w-sm rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">Hapus Karya Ini?</h3>
            <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
              Karya atau draft yang dihapus tidak dapat dipulihkan kembali.
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmDeleteId(null)}
                className="px-4 py-2 rounded-xl text-xs font-semibold text-[#685B52] dark:text-[#B8ACA2]"
              >
                Batal
              </button>
              <button
                type="button"
                onClick={() => void handleConfirmDelete()}
                className="px-4 py-2 rounded-xl bg-[#BA1A1A] text-white text-xs font-bold"
              >
                Hapus
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
