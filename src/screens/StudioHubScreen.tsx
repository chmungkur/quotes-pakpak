import React, { useEffect, useRef, useState } from 'react';
import {
  Camera,
  ChevronRight,
  FolderOpen,
  Image as ImageIcon,
  Layers,
  PlusSquare,
  Search,
  Settings,
  ShieldCheck,
  Sparkles,
  X,
} from 'lucide-react';
import { createProjectFromTemplateAndQuote } from '../canvas/designRenderer';
import { PakpakOlesBorder, PakpakSapoCrest } from '../components/PakpakOrnaments';
import { useApp } from '../context/AppContext';
import {
  getStatusLabel,
  importPickedPhotoFile,
  listSavedDesignProjects,
} from '../data/designProjectsStore';
import {
  argbToHex,
  getCanvasRatioMeta,
  POSTER_TEMPLATES,
  type PosterTemplateMeta,
  type SavedDesignSummary,
} from '../types/design';
import { getMainCategoryMeta, type QuoteEntity } from '../types/pakpak';

export const StudioHubScreen: React.FC = () => {
  const {
    quotes,
    navigate,
    launchBlankCreator,
    launchCreatorWithPhoto,
    launchCreatorWithProjectId,
    launchCreatorWithPosterProject,
    showMessage,
  } = useApp();

  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [recentProjects, setRecentProjects] = useState<SavedDesignSummary[]>([]);
  const [showWizard, setShowWizard] = useState(false);
  const [wizardStep, setWizardStep] = useState<1 | 2>(1);
  const [pickedTemplate, setPickedTemplate] = useState<PosterTemplateMeta>(POSTER_TEMPLATES[0]);
  const [quoteSearch, setQuoteSearch] = useState('');

  useEffect(() => {
    let active = true;
    listSavedDesignProjects().then((list) => {
      if (active) setRecentProjects(list.slice(0, 3));
    });
    return () => {
      active = false;
    };
  }, []);

  const handlePhotoPicked = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const res = await importPickedPhotoFile(file);
      launchCreatorWithPhoto(res.localPath, res.aspectRatio);
    } catch (err) {
      showMessage(err instanceof Error ? err.message : 'Gagal memuat foto.');
    }
  };

  const filteredWizardQuotes = quotes
    .filter((q) => {
      const term = quoteSearch.trim().toLowerCase();
      if (!term) return true;
      return (
        q.pakpakText.toLowerCase().includes(term) ||
        q.indonesianTranslation.toLowerCase().includes(term) ||
        q.title.toLowerCase().includes(term)
      );
    })
    .slice(0, 60);

  return (
    <div className="space-y-6 pb-8">
      {/* Header Banner */}
      <section className="rounded-3xl bg-[#1C1714] text-[#FAF6EE] border border-[#E3BE4B]/35 overflow-hidden shadow-sm">
        <PakpakOlesBorder height={6} />
        <div className="p-5 sm:p-6 flex items-start justify-between gap-4">
          <div className="flex items-start gap-3.5">
            <div className="rounded-2xl bg-[#9E1B1E]/30 border border-[#E3BE4B]/40 p-3 shrink-0">
              <PakpakSapoCrest size={28} roofColor="#E3BE4B" />
            </div>
            <div>
              <span className="text-[11px] font-bold tracking-[0.16em] text-[#E3BE4B] uppercase">
                Studio Karya &amp; Desain Luring
              </span>
              <h1 className="text-xl sm:text-2xl font-bold text-[#FAF6EE] mt-0.5">
                Ciptakan Karya Quotes Pakpak
              </h1>
              <p className="text-xs sm:text-sm text-[#DCD1C2] mt-1">
                Gabungkan foto pribadi, tipografi Pakpak, ornamen Sapo &amp; Oles dalam kanvas multi-layer beresolusi HD.
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => navigate({ name: 'pengaturan' })}
            aria-label="Pengaturan"
            className="min-h-[44px] min-w-[44px] inline-flex items-center justify-center rounded-2xl bg-white/10 hover:bg-white/20 text-[#FAF6EE] shrink-0"
          >
            <Settings className="w-5 h-5" />
          </button>
        </div>
      </section>

      <input
        ref={fileInputRef}
        type="file"
        accept="image/*"
        onChange={handlePhotoPicked}
        className="hidden"
      />

      {/* 3 Primary Creation Methods + Quick Poster */}
      <section className="space-y-3">
        <h2 className="text-base sm:text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
          Pilih Cara Mulai Berkarya
        </h2>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
          {/* 1. Photo from Gallery */}
          <button
            type="button"
            onClick={() => fileInputRef.current?.click()}
            className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 text-left hover:border-[#9E1B1E] dark:hover:border-[#E3BE4B] transition flex items-start gap-4"
          >
            <div className="rounded-2xl bg-[#FDE8E8] dark:bg-[#5A1114]/60 text-[#9E1B1E] dark:text-[#E3BE4B] p-3 shrink-0">
              <Camera className="w-6 h-6" />
            </div>
            <div className="min-w-0 flex-1">
              <div className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Edit Foto dari Galeri
              </div>
              <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] mt-1">
                Impor foto dari perangkat lalu tambahkan kata-kata Pakpak, filter, dimmer, dan bingkai adat.
              </p>
            </div>
          </button>

          {/* 2. Template + Quote */}
          <button
            type="button"
            onClick={() => {
              setWizardStep(1);
              setQuoteSearch('');
              setShowWizard(true);
            }}
            className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 text-left hover:border-[#9E1B1E] dark:hover:border-[#E3BE4B] transition flex items-start gap-4"
          >
            <div className="rounded-2xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] p-3 shrink-0">
              <Sparkles className="w-6 h-6" />
            </div>
            <div className="min-w-0 flex-1">
              <div className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Template &amp; Kutipan Pakpak
              </div>
              <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] mt-1">
                Pilih 15 template siap pakai lalu padukan dengan kutipan atau pantun pilihan, siap diedit lanjut.
              </p>
            </div>
          </button>

          {/* 3. Blank Pro Canvas */}
          <button
            type="button"
            onClick={launchBlankCreator}
            className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 text-left hover:border-[#9E1B1E] dark:hover:border-[#E3BE4B] transition flex items-start gap-4"
          >
            <div className="rounded-2xl bg-[#E8F0FE] dark:bg-[#1E2B45] text-[#1A4B8C] dark:text-[#93B4F5] p-3 shrink-0">
              <PlusSquare className="w-6 h-6" />
            </div>
            <div className="min-w-0 flex-1">
              <div className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Kanvas Kosong (Pro)
              </div>
              <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] mt-1">
                Mulai dari kanvas kustom multi-layer dengan kontrol penuh posisi, rotasi, stiker, dan tekstur.
              </p>
            </div>
          </button>

          {/* 4. Poster Cepat */}
          <button
            type="button"
            onClick={() => navigate({ name: 'poster' })}
            className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 text-left hover:border-[#9E1B1E] dark:hover:border-[#E3BE4B] transition flex items-start gap-4"
          >
            <div className="rounded-2xl bg-[#E8F5E9] dark:bg-[#183324] text-[#1E6B43] dark:text-[#6BD69B] p-3 shrink-0">
              <ImageIcon className="w-6 h-6" />
            </div>
            <div className="min-w-0 flex-1">
              <div className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Poster Cepat (Studio Otomatis)
              </div>
              <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] mt-1">
                Hasilkan poster instan dalam format Instagram, Story WA, Wallpaper, atau Facebook.
              </p>
            </div>
          </button>
        </div>
      </section>

      {/* Recent Creations & Drafts */}
      <section className="space-y-3">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <FolderOpen className="w-4 h-4 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            <h2 className="text-base sm:text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Galeri Karya &amp; Draft Saya
            </h2>
          </div>
          <button
            type="button"
            onClick={() => navigate({ name: 'galeri_karya' })}
            className="inline-flex items-center gap-1 text-xs font-bold text-[#9E1B1E] dark:text-[#E3BE4B] hover:underline"
          >
            Lihat Semua <ChevronRight className="w-4 h-4" />
          </button>
        </div>

        {recentProjects.length === 0 ? (
          <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-6 text-center space-y-2">
            <Layers className="w-7 h-7 mx-auto text-[#685B52]/60" />
            <p className="text-sm font-semibold text-[#1C1714] dark:text-[#F7F2EA]">
              Belum Ada Karya Tersimpan
            </p>
            <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
              Setiap draft atau karya yang Anda buat akan otomatis muncul di sini untuk dilanjutkan kapan saja.
            </p>
          </div>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            {recentProjects.map((proj) => {
              const ratioMeta = getCanvasRatioMeta(proj.ratio);
              return (
                <button
                  key={proj.id}
                  type="button"
                  onClick={() => launchCreatorWithProjectId(proj.id)}
                  className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden text-left hover:border-[#9E1B1E] dark:hover:border-[#E3BE4B] transition"
                >
                  <div className="h-36 bg-[#14110F] flex items-center justify-center overflow-hidden">
                    {proj.thumbnailPath ? (
                      <img
                        src={proj.thumbnailPath}
                        alt={proj.title}
                        className="h-full w-full object-contain"
                      />
                    ) : (
                      <Layers className="w-8 h-8 text-[#E3BE4B]/60" />
                    )}
                  </div>
                  <div className="p-3 space-y-1">
                    <div className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA] truncate">
                      {proj.title}
                    </div>
                    <div className="flex items-center justify-between text-[11px] text-[#685B52] dark:text-[#B8ACA2]">
                      <span>{getStatusLabel(proj.status)}</span>
                      <span className="tabular-nums">
                        {ratioMeta.shortLabel} • {proj.layerCount} layer
                      </span>
                    </div>
                  </div>
                </button>
              );
            })}
          </div>
        )}
      </section>

      {/* Offline Privacy Notice */}
      <div className="rounded-2xl bg-[#1E6B43]/10 dark:bg-[#6BD69B]/10 border border-[#1E6B43]/25 p-4 flex items-start gap-3">
        <ShieldCheck className="w-5 h-5 text-[#1E6B43] dark:text-[#6BD69B] shrink-0 mt-0.5" />
        <p className="text-xs text-[#1C1714] dark:text-[#F7F2EA] leading-relaxed">
          Seluruh foto, draft, dan karya desain Anda diproses dan disimpan 100% secara luring di
          peramban perangkat ini tanpa unggahan ke server luar.
        </p>
      </div>

      {/* Template & Quote Wizard Dialog */}
      {showWizard && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/65 p-4"
          onClick={() => setShowWizard(false)}
        >
          <div
            className="w-full max-w-2xl max-h-[85vh] flex flex-col rounded-3xl bg-[#FAF6EE] dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <PakpakOlesBorder height={6} />
            <div className="p-4 sm:p-5 border-b border-[#DCD1C2]/60 dark:border-[#3F352E]/60 flex items-center justify-between gap-3">
              <div>
                <h3 className="text-base sm:text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                  {wizardStep === 1
                    ? 'Langkah 1/2: Pilih Template Desain'
                    : `Langkah 2/2: Pilih Kutipan (${pickedTemplate.label})`}
                </h3>
                <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
                  {wizardStep === 1
                    ? 'Ketuk salah satu dari 15 gaya visual khas Pakpak'
                    : 'Ketuk kutipan untuk langsung membuka Editor Kanvas Pro'}
                </p>
              </div>
              <button type="button" onClick={() => setShowWizard(false)} className="p-2">
                <X className="w-5 h-5" />
              </button>
            </div>

            {wizardStep === 1 ? (
              <div className="p-4 sm:p-5 overflow-y-auto grid grid-cols-2 sm:grid-cols-3 gap-3">
                {POSTER_TEMPLATES.map((tpl) => (
                  <button
                    key={tpl.id}
                    type="button"
                    onClick={() => {
                      setPickedTemplate(tpl);
                      setWizardStep(2);
                    }}
                    className="rounded-2xl overflow-hidden border border-[#DCD1C2] dark:border-[#3F352E] text-left hover:border-[#9E1B1E] transition"
                  >
                    <div
                      className="h-20 p-2.5 flex items-center justify-center text-center text-xs font-semibold"
                      style={{
                        background: `linear-gradient(135deg, ${argbToHex(tpl.previewBgStartArgb)}, ${argbToHex(tpl.previewBgEndArgb)})`,
                        color: tpl.isLightBackground ? '#1C1714' : '#FAF6EE',
                      }}
                    >
                      “Njuah-njuah…”
                    </div>
                    <div className="p-2.5 bg-white dark:bg-[#14110F]">
                      <div className="text-xs font-bold text-[#1C1714] dark:text-[#F7F2EA] truncate">
                        {tpl.label}
                      </div>
                      <div className="text-[10px] text-[#685B52] dark:text-[#B8ACA2] line-clamp-1">
                        {tpl.tagline}
                      </div>
                    </div>
                  </button>
                ))}
              </div>
            ) : (
              <div className="flex-1 flex flex-col overflow-hidden">
                <div className="p-4 pb-2 flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => setWizardStep(1)}
                    className="rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] px-3 py-2 text-xs font-bold"
                  >
                    Ganti Template
                  </button>
                  <div className="relative flex-1">
                    <Search className="w-4 h-4 text-[#685B52] absolute left-3 top-1/2 -translate-y-1/2" />
                    <input
                      type="text"
                      value={quoteSearch}
                      onChange={(e) => setQuoteSearch(e.target.value)}
                      placeholder="Cari teks Pakpak atau terjemahan..."
                      className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-white dark:bg-[#14110F] pl-9 pr-3 py-2 text-xs"
                    />
                  </div>
                </div>

                <div className="flex-1 overflow-y-auto p-4 pt-2 space-y-2.5">
                  {filteredWizardQuotes.map((q: QuoteEntity) => (
                    <button
                      key={q.id}
                      type="button"
                      onClick={() => {
                        const project = createProjectFromTemplateAndQuote(pickedTemplate, q);
                        setShowWizard(false);
                        launchCreatorWithPosterProject(project);
                      }}
                      className="w-full text-left rounded-xl bg-white dark:bg-[#14110F] border border-[#DCD1C2] dark:border-[#3F352E] p-3 hover:border-[#9E1B1E] transition"
                    >
                      <div className="text-[10px] font-bold text-[#9E1B1E] dark:text-[#E3BE4B] mb-0.5">
                        {getMainCategoryMeta(q.mainCategory).displayName}
                      </div>
                      <div className="text-sm font-medium text-[#1C1714] dark:text-[#F7F2EA] line-clamp-2">
                        “{q.pakpakText}”
                      </div>
                      {q.indonesianTranslation && (
                        <div className="text-xs italic text-[#685B52] dark:text-[#B8ACA2] line-clamp-1 mt-0.5">
                          {q.indonesianTranslation}
                        </div>
                      )}
                    </button>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};
