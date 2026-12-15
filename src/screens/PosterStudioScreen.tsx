import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  AlertTriangle,
  ArrowLeft,
  Download,
  Edit3,
  Layers,
  Maximize2,
  RefreshCw,
  Share2,
  Trash2,
  Upload,
} from 'lucide-react';
import { createProjectFromPosterConfig } from '../canvas/designRenderer';
import { preloadPosterAssets, renderPosterToCanvas } from '../canvas/posterRenderer';
import { canvasToBlob, shareImageBlobOrFallback, triggerDownloadBlob } from '../canvas/textLayout';
import {
  PosterEditTextDialog,
  PosterFullscreenPreviewDialog,
  PosterQuotePickerDialog,
  PosterTemplateGalleryDialog,
} from '../components/PosterStudioDialogs';
import { useApp } from '../context/AppContext';
import { importPickedPhotoFile } from '../data/designProjectsStore';
import {
  argbToHex,
  getPosterFormatMeta,
  getPosterTemplateMeta,
  POSTER_FONTS,
  POSTER_FORMATS,
  POSTER_TEMPLATES,
  POSTER_TEXT_COLORS,
  type CreatorTextAlign,
  type PosterLanguageMode,
  type PosterLayoutStyle,
  type PosterMode,
  type PosterOrnamentStyle,
  type PosterRenderConfig,
  type PosterTemplateId,
  type PosterVerticalPosition,
} from '../types/design';
import { getMainCategoryMeta } from '../types/pakpak';

export const PosterStudioScreen: React.FC<{ initialQuoteId?: string }> = ({ initialQuoteId }) => {
  const {
    quotes,
    getQuoteById,
    preferences,
    setShowPosterTopLogo,
    goBack,
    launchCreatorWithPosterProject,
    launchBlankCreator,
    showMessage,
  } = useApp();

  const initialQuote = useMemo(
    () => (initialQuoteId ? getQuoteById(initialQuoteId) : undefined) ?? quotes[0],
    [initialQuoteId, getQuoteById, quotes],
  );

  const [activeQuoteId, setActiveQuoteId] = useState(initialQuote?.id ?? '');
  const activeQuote = useMemo(
    () => getQuoteById(activeQuoteId) ?? initialQuote ?? quotes[0],
    [activeQuoteId, getQuoteById, initialQuote, quotes],
  );

  const [mode, setMode] = useState<PosterMode>('AUTOMATIC');
  const [config, setConfig] = useState<PosterRenderConfig>(() => {
    const q = initialQuote ?? quotes[0];
    const tpl = getPosterTemplateMeta('BUDAYA_PAKPAK');
    return {
      pakpakText: q?.pakpakText ?? 'Njuah-njuah mo kita karina',
      indonesianTranslation: q?.indonesianTranslation ?? '',
      categoryLabel: q ? getMainCategoryMeta(q.mainCategory).displayName : 'Quotes Pakpak',
      template: tpl.id,
      format: 'INSTAGRAM_SQUARE',
      languageMode: 'PAKPAK_AND_INDONESIAN',
      textColor: tpl.defaultTextColor,
      fontOption: tpl.defaultFont,
      fontSizeMultiplier: 1.0,
      textAlignment: 'CENTER',
      verticalPosition: 'CENTER',
      ornamentStyle: tpl.defaultOrnament,
      layoutStyle: tpl.defaultLayout,
      showTopLogo: preferences.showPosterTopLogo,
      showAppLogo: true,
      customPhotoDataUrl: null,
    };
  });

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const photoInputRef = useRef<HTMLInputElement | null>(null);
  const [assetsReadyNonce, setAssetsReadyNonce] = useState(0);
  const [isExporting, setIsExporting] = useState(false);

  const [showTemplateGallery, setShowTemplateGallery] = useState(false);
  const [showQuotePicker, setShowQuotePicker] = useState(false);
  const [showEditText, setShowEditText] = useState(false);
  const [fullscreenImageUrl, setFullscreenImageUrl] = useState<string | null>(null);

  const selectQuote = (quoteId: string) => {
    const q = getQuoteById(quoteId);
    if (!q) return;
    setActiveQuoteId(q.id);
    setConfig((prev) => ({
      ...prev,
      pakpakText: q.pakpakText,
      indonesianTranslation: q.indonesianTranslation,
      categoryLabel: getMainCategoryMeta(q.mainCategory).displayName,
    }));
  };

  const applyTemplate = (templateId: PosterTemplateId) => {
    const tpl = getPosterTemplateMeta(templateId);
    setConfig((prev) => ({
      ...prev,
      template: tpl.id,
      textColor: tpl.defaultTextColor,
      fontOption: tpl.defaultFont,
      ornamentStyle: tpl.defaultOrnament,
      layoutStyle: tpl.defaultLayout,
      customPhotoDataUrl: null,
    }));
  };

  useEffect(() => {
    let active = true;
    preloadPosterAssets({ customPhotoDataUrl: config.customPhotoDataUrl }).then(() => {
      if (active) setAssetsReadyNonce((n) => n + 1);
    });
    return () => {
      active = false;
    };
  }, [config.customPhotoDataUrl]);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    renderPosterToCanvas(canvas, config, 0.65);
  }, [config, assetsReadyNonce]);

  const activeTpl = getPosterTemplateMeta(config.template);
  const activeFmt = getPosterFormatMeta(config.format);

  // Contrast check warning
  const lowContrastWarning =
    !config.customPhotoDataUrl &&
    ((activeTpl.isLightBackground &&
      (config.textColor === 'IVORY' || config.textColor === 'WHITE' || config.textColor === 'GOLD')) ||
      (!activeTpl.isLightBackground &&
        config.textColor === 'OBSIDIAN' &&
        config.layoutStyle !== 'EDITORIAL_CARD'));

  const renderHdBlob = async () => {
    await preloadPosterAssets(config);
    const exportCanvas = document.createElement('canvas');
    renderPosterToCanvas(exportCanvas, config, 1.0);
    return await canvasToBlob(exportCanvas, 'image/png', 0.98);
  };

  const handleSave = async () => {
    setIsExporting(true);
    try {
      const blob = await renderHdBlob();
      triggerDownloadBlob(blob, `poster_pakpak_${config.format.toLowerCase()}.png`);
      showMessage('Poster PNG resolusi penuh disimpan');
    } catch {
      showMessage('Gagal merender poster.');
    } finally {
      setIsExporting(false);
    }
  };

  const handleShare = async () => {
    setIsExporting(true);
    try {
      const blob = await renderHdBlob();
      const outcome = await shareImageBlobOrFallback(
        blob,
        `poster_pakpak_${config.format.toLowerCase()}.png`,
        'Poster QUOTES PAKPAK',
        `“${config.pakpakText}”`,
      );
      if (outcome === 'downloaded') showMessage('Poster diunduh untuk dibagikan');
    } catch (err) {
      if (err instanceof DOMException && err.name === 'AbortError') return;
      showMessage('Gagal membagikan poster.');
    } finally {
      setIsExporting(false);
    }
  };

  const handleOpenFullscreen = async () => {
    await preloadPosterAssets(config);
    const canvas = document.createElement('canvas');
    renderPosterToCanvas(canvas, config, 0.9);
    setFullscreenImageUrl(canvas.toDataURL('image/png'));
  };

  const handleCustomPhotoPicked = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const res = await importPickedPhotoFile(file);
      setConfig((prev) => ({
        ...prev,
        customPhotoDataUrl: res.localPath,
        textColor: prev.textColor === 'OBSIDIAN' ? 'IVORY' : prev.textColor,
      }));
    } catch (err) {
      showMessage(err instanceof Error ? err.message : 'Gagal memuat foto.');
    }
  };

  return (
    <div className="space-y-5 pb-10">
      {/* Top Bar */}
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
            <h1 className="text-xl font-bold text-[#1C1714] dark:text-[#F7F2EA]">Studio Poster</h1>
            <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] tabular-nums">
              {activeFmt.label} • {activeFmt.widthPx} × {activeFmt.heightPx} px
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={() => {
            const proj = createProjectFromPosterConfig(config, config.customPhotoDataUrl);
            launchCreatorWithPosterProject(proj);
          }}
          className="min-h-[42px] inline-flex items-center gap-1.5 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] px-3.5 py-2 text-xs font-bold"
        >
          <Layers className="w-4 h-4" />
          Edit Lanjut (Pro Layer)
        </button>
      </div>

      {/* Mode Switch + Quote Controls */}
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="inline-flex rounded-xl bg-[#F1EAE0] dark:bg-[#1E1916] p-1 border border-[#DCD1C2] dark:border-[#3F352E]">
          {(
            [
              { id: 'AUTOMATIC' as PosterMode, label: 'Mode Otomatis' },
              { id: 'MANUAL' as PosterMode, label: 'Mode Manual' },
            ] as const
          ).map((m) => (
            <button
              key={m.id}
              type="button"
              onClick={() => setMode(m.id)}
              className={`px-3.5 py-1.5 rounded-lg text-xs font-bold transition ${
                mode === m.id
                  ? 'bg-[#9E1B1E] text-white'
                  : 'text-[#685B52] dark:text-[#B8ACA2]'
              }`}
            >
              {m.label}
            </button>
          ))}
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => setShowQuotePicker(true)}
            className="min-h-[38px] inline-flex items-center gap-1.5 rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-3 py-1.5 text-xs font-semibold"
          >
            <RefreshCw className="w-3.5 h-3.5 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            Ganti Kutipan
          </button>
          <button
            type="button"
            onClick={() => setShowEditText(true)}
            className="min-h-[38px] inline-flex items-center gap-1.5 rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-3 py-1.5 text-xs font-semibold"
          >
            <Edit3 className="w-3.5 h-3.5 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            Sunting Teks
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-start">
        {/* Left: Live Preview Stage */}
        <div className="lg:col-span-5 space-y-3">
          <div className="relative rounded-3xl bg-[#14110F] border border-[#3F352E] p-4 flex items-center justify-center min-h-[320px] max-h-[520px]">
            <canvas
              ref={canvasRef}
              onClick={() => void handleOpenFullscreen()}
              className="cursor-pointer max-h-[470px] max-w-full rounded-xl shadow-2xl object-contain"
              style={{ aspectRatio: `${activeFmt.widthPx} / ${activeFmt.heightPx}` }}
            />
            <button
              type="button"
              onClick={() => void handleOpenFullscreen()}
              aria-label="Pratinjau Penuh"
              className="absolute top-3 right-3 rounded-xl bg-black/60 text-white p-2 hover:bg-black/80"
            >
              <Maximize2 className="w-4 h-4" />
            </button>
          </div>

          {/* Primary Save / Share Row */}
          <div className="grid grid-cols-2 gap-3">
            <button
              type="button"
              disabled={isExporting}
              onClick={() => void handleSave()}
              className="min-h-[46px] inline-flex items-center justify-center gap-2 rounded-2xl border border-[#9E1B1E] dark:border-[#E3BE4B] text-[#9E1B1E] dark:text-[#E3BE4B] text-xs font-bold hover:bg-[#9E1B1E]/5 disabled:opacity-50"
            >
              <Download className="w-4 h-4" />
              Simpan PNG
            </button>
            <button
              type="button"
              disabled={isExporting}
              onClick={() => void handleShare()}
              className="min-h-[46px] inline-flex items-center justify-center gap-2 rounded-2xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white text-xs font-bold hover:brightness-110 disabled:opacity-50"
            >
              <Share2 className="w-4 h-4" />
              Bagikan
            </button>
          </div>
        </div>

        {/* Right: Controls */}
        <div className="lg:col-span-7 space-y-4">
          {lowContrastWarning && (
            <div className="rounded-2xl bg-[#A9670C]/12 border border-[#A9670C]/35 p-3.5 flex items-center justify-between gap-3">
              <div className="flex items-start gap-2.5 text-xs text-[#1C1714] dark:text-[#F7F2EA]">
                <AlertTriangle className="w-4 h-4 text-[#A9670C] shrink-0 mt-0.5" />
                <span>Kontras warna teks dan latar terlalu tipis sehingga sulit terbaca.</span>
              </div>
              <button
                type="button"
                onClick={() =>
                  setConfig((p) => ({
                    ...p,
                    textColor: activeTpl.isLightBackground ? 'OBSIDIAN' : 'IVORY',
                  }))
                }
                className="shrink-0 rounded-xl bg-[#A9670C] text-white px-3 py-1.5 text-[11px] font-bold"
              >
                Perbaiki
              </button>
            </div>
          )}

          {/* Format Chips */}
          <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 space-y-2.5">
            <span className="text-xs font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Ukuran &amp; Rasio Poster
            </span>
            <div className="flex flex-wrap gap-2">
              {POSTER_FORMATS.map((fmt) => (
                <button
                  key={fmt.id}
                  type="button"
                  onClick={() => setConfig((p) => ({ ...p, format: fmt.id }))}
                  className={`px-3 py-2 rounded-xl text-xs font-semibold border transition ${
                    config.format === fmt.id
                      ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                      : 'bg-[#FAF6EE] dark:bg-[#14110F] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
                  }`}
                >
                  {fmt.label}
                </button>
              ))}
            </div>
          </div>

          {/* Templates Strip */}
          <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 space-y-2.5">
            <div className="flex items-center justify-between gap-2">
              <span className="text-xs font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Template Desain ({POSTER_TEMPLATES.length})
              </span>
              <button
                type="button"
                onClick={() => setShowTemplateGallery(true)}
                className="text-xs font-bold text-[#9E1B1E] dark:text-[#E3BE4B] hover:underline"
              >
                Lihat Semua Template
              </button>
            </div>
            <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
              {POSTER_TEMPLATES.map((tpl) => {
                const selected = config.template === tpl.id && !config.customPhotoDataUrl;
                return (
                  <button
                    key={tpl.id}
                    type="button"
                    onClick={() => applyTemplate(tpl.id)}
                    className={`shrink-0 w-28 rounded-xl overflow-hidden border-2 text-left transition ${
                      selected
                        ? 'border-[#9E1B1E] dark:border-[#E3BE4B]'
                        : 'border-[#DCD1C2] dark:border-[#3F352E]'
                    }`}
                  >
                    <div
                      className="h-12 flex items-center justify-center text-[11px] font-bold"
                      style={{
                        background: `linear-gradient(135deg, ${argbToHex(tpl.previewBgStartArgb)}, ${argbToHex(tpl.previewBgEndArgb)})`,
                        color: tpl.isLightBackground ? '#1C1714' : '#FAF6EE',
                      }}
                    >
                      Aa
                    </div>
                    <div className="p-1.5 bg-[#FAF6EE] dark:bg-[#14110F] text-[10px] font-bold truncate text-[#1C1714] dark:text-[#F7F2EA]">
                      {tpl.label}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Language & Branding */}
          <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 space-y-3.5">
            <div className="space-y-2">
              <span className="text-xs font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Bahasa di Poster
              </span>
              <div className="flex flex-wrap gap-2">
                {(
                  [
                    { id: 'PAKPAK_ONLY' as PosterLanguageMode, label: 'Pakpak Saja' },
                    { id: 'PAKPAK_AND_INDONESIAN' as PosterLanguageMode, label: 'Pakpak + Indonesia' },
                    { id: 'INDONESIAN_ONLY' as PosterLanguageMode, label: 'Indonesia Saja' },
                  ] as const
                ).map((l) => (
                  <button
                    key={l.id}
                    type="button"
                    onClick={() => setConfig((p) => ({ ...p, languageMode: l.id }))}
                    className={`px-3 py-1.5 rounded-xl text-xs font-semibold border ${
                      config.languageMode === l.id
                        ? 'bg-[#1C1714] text-[#FAF6EE] border-[#1C1714] dark:bg-[#E3BE4B] dark:text-[#14110F]'
                        : 'bg-[#FAF6EE] dark:bg-[#14110F] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
                    }`}
                  >
                    {l.label}
                  </button>
                ))}
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2 border-t border-[#DCD1C2]/60 dark:border-[#3F352E]/60">
              <label className="flex items-center justify-between gap-2 text-xs font-semibold cursor-pointer">
                <span>Logo Atas Quotes Pakpak</span>
                <input
                  type="checkbox"
                  checked={config.showTopLogo}
                  onChange={(e) => {
                    const checked = e.target.checked;
                    setConfig((p) => ({ ...p, showTopLogo: checked }));
                    setShowPosterTopLogo(checked);
                  }}
                  className="w-4 h-4 accent-[#9E1B1E]"
                />
              </label>
              <label className="flex items-center justify-between gap-2 text-xs font-semibold cursor-pointer">
                <span>Watermark Bawah</span>
                <input
                  type="checkbox"
                  checked={config.showAppLogo}
                  onChange={(e) => setConfig((p) => ({ ...p, showAppLogo: e.target.checked }))}
                  className="w-4 h-4 accent-[#9E1B1E]"
                />
              </label>
            </div>
          </div>

          {/* Manual Mode Panel */}
          {mode === 'MANUAL' && (
            <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 space-y-4">
              <input
                ref={photoInputRef}
                type="file"
                accept="image/*"
                onChange={handleCustomPhotoPicked}
                className="hidden"
              />

              {/* Custom Photo Background */}
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="text-xs font-bold">Foto Latar Kustom</span>
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => photoInputRef.current?.click()}
                    className="inline-flex items-center gap-1.5 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] px-3 py-1.5 text-xs font-bold"
                  >
                    <Upload className="w-3.5 h-3.5" />
                    Unggah Foto
                  </button>
                  {config.customPhotoDataUrl && (
                    <button
                      type="button"
                      onClick={() => setConfig((p) => ({ ...p, customPhotoDataUrl: null }))}
                      className="inline-flex items-center gap-1 rounded-xl border border-[#BA1A1A]/40 text-[#BA1A1A] px-2.5 py-1.5 text-xs font-semibold"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                      Hapus Foto
                    </button>
                  )}
                </div>
              </div>

              {/* Font Selection */}
              <div className="space-y-1.5">
                <span className="text-xs font-bold">Jenis Huruf (10 Font)</span>
                <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
                  {POSTER_FONTS.map((f) => (
                    <button
                      key={f.id}
                      type="button"
                      onClick={() => setConfig((p) => ({ ...p, fontOption: f.id }))}
                      className={`shrink-0 px-3 py-2 rounded-xl border text-xs ${
                        config.fontOption === f.id
                          ? 'border-[#9E1B1E] dark:border-[#E3BE4B] bg-[#FDE8E8]/60 dark:bg-[#5A1114]/40 font-bold'
                          : 'border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F]'
                      }`}
                      style={{ fontFamily: f.cssFamily }}
                    >
                      {f.label}
                    </button>
                  ))}
                </div>
              </div>

              {/* Font Scale Slider */}
              <div className="space-y-1">
                <div className="flex justify-between text-xs">
                  <span className="font-bold">Ukuran Huruf</span>
                  <span className="font-mono tabular-nums">
                    {Math.round(config.fontSizeMultiplier * 100)}%
                  </span>
                </div>
                <input
                  type="range"
                  min={75}
                  max={130}
                  value={Math.round(config.fontSizeMultiplier * 100)}
                  onChange={(e) =>
                    setConfig((p) => ({
                      ...p,
                      fontSizeMultiplier: Number(e.target.value) / 100,
                    }))
                  }
                  className="w-full accent-[#9E1B1E]"
                />
              </div>

              {/* Text Color */}
              <div className="space-y-1.5">
                <span className="text-xs font-bold">Warna Teks</span>
                <div className="flex flex-wrap gap-2">
                  {POSTER_TEXT_COLORS.map((c) => (
                    <button
                      key={c.id}
                      type="button"
                      onClick={() => setConfig((p) => ({ ...p, textColor: c.id }))}
                      className={`inline-flex items-center gap-1.5 px-2.5 py-1.5 rounded-xl border text-xs font-semibold ${
                        config.textColor === c.id
                          ? 'border-[#9E1B1E] dark:border-[#E3BE4B]'
                          : 'border-[#DCD1C2] dark:border-[#3F352E]'
                      }`}
                    >
                      <span
                        className="w-3.5 h-3.5 rounded-full border border-black/20"
                        style={{ backgroundColor: argbToHex(c.argb) }}
                      />
                      {c.label}
                    </button>
                  ))}
                </div>
              </div>

              {/* Alignment & Vertical Position */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div className="space-y-1.5">
                  <span className="text-xs font-bold">Perataan Teks</span>
                  <div className="grid grid-cols-3 gap-1.5">
                    {(['LEFT', 'CENTER', 'RIGHT'] as CreatorTextAlign[]).map((align) => (
                      <button
                        key={align}
                        type="button"
                        onClick={() => setConfig((p) => ({ ...p, textAlignment: align }))}
                        className={`py-1.5 rounded-xl text-xs font-semibold border ${
                          config.textAlignment === align
                            ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                            : 'border-[#DCD1C2] dark:border-[#3F352E]'
                        }`}
                      >
                        {align === 'LEFT' ? 'Kiri' : align === 'CENTER' ? 'Tengah' : 'Kanan'}
                      </button>
                    ))}
                  </div>
                </div>

                <div className="space-y-1.5">
                  <span className="text-xs font-bold">Posisi Vertikal</span>
                  <div className="grid grid-cols-3 gap-1.5">
                    {(['TOP', 'CENTER', 'BOTTOM'] as PosterVerticalPosition[]).map((pos) => (
                      <button
                        key={pos}
                        type="button"
                        onClick={() => setConfig((p) => ({ ...p, verticalPosition: pos }))}
                        className={`py-1.5 rounded-xl text-xs font-semibold border ${
                          config.verticalPosition === pos
                            ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                            : 'border-[#DCD1C2] dark:border-[#3F352E]'
                        }`}
                      >
                        {pos === 'TOP' ? 'Atas' : pos === 'CENTER' ? 'Tengah' : 'Bawah'}
                      </button>
                    ))}
                  </div>
                </div>
              </div>

              {/* Ornament & Layout */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div className="space-y-1.5">
                  <span className="text-xs font-bold">Ornamen Bingkai</span>
                  <div className="grid grid-cols-2 gap-1.5">
                    {(
                      [
                        { id: 'NONE' as PosterOrnamentStyle, label: 'Polos' },
                        { id: 'MINIMAL_LINE' as PosterOrnamentStyle, label: 'Garis Halus' },
                        { id: 'GOLD_FRAME' as PosterOrnamentStyle, label: 'Bingkai Emas' },
                        { id: 'GEOMETRIC_PAKPAK' as PosterOrnamentStyle, label: 'Pita Pakpak' },
                      ] as const
                    ).map((o) => (
                      <button
                        key={o.id}
                        type="button"
                        onClick={() => setConfig((p) => ({ ...p, ornamentStyle: o.id }))}
                        className={`py-1.5 px-2 rounded-xl text-xs font-semibold border ${
                          config.ornamentStyle === o.id
                            ? 'bg-[#1C1714] text-[#FAF6EE] dark:bg-[#E3BE4B] dark:text-[#14110F]'
                            : 'border-[#DCD1C2] dark:border-[#3F352E]'
                        }`}
                      >
                        {o.label}
                      </button>
                    ))}
                  </div>
                </div>

                <div className="space-y-1.5">
                  <span className="text-xs font-bold">Gaya Tata Letak</span>
                  <div className="grid grid-cols-3 gap-1.5">
                    {(
                      [
                        { id: 'CLASSIC' as PosterLayoutStyle, label: 'Klasik' },
                        { id: 'EDITORIAL_CARD' as PosterLayoutStyle, label: 'Kartu' },
                        { id: 'MINIMAL' as PosterLayoutStyle, label: 'Minimal' },
                      ] as const
                    ).map((l) => (
                      <button
                        key={l.id}
                        type="button"
                        onClick={() => setConfig((p) => ({ ...p, layoutStyle: l.id }))}
                        className={`py-1.5 px-2 rounded-xl text-xs font-semibold border ${
                          config.layoutStyle === l.id
                            ? 'bg-[#1C1714] text-[#FAF6EE] dark:bg-[#E3BE4B] dark:text-[#14110F]'
                            : 'border-[#DCD1C2] dark:border-[#3F352E]'
                        }`}
                      >
                        {l.label}
                      </button>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Dialogs */}
      {showTemplateGallery && (
        <PosterTemplateGalleryDialog
          selectedTemplate={config.template}
          hasCustomPhoto={Boolean(config.customPhotoDataUrl)}
          previewQuoteText={config.pakpakText}
          onSelectTemplate={applyTemplate}
          onDismiss={() => setShowTemplateGallery(false)}
        />
      )}

      {showQuotePicker && (
        <PosterQuotePickerDialog
          availableQuotes={quotes}
          activeQuoteId={activeQuote?.id}
          onSelectQuote={selectQuote}
          onOpenCustomCreator={launchBlankCreator}
          onDismiss={() => setShowQuotePicker(false)}
        />
      )}

      {showEditText && activeQuote && (
        <PosterEditTextDialog
          initialLabel={config.categoryLabel}
          initialPakpak={config.pakpakText}
          initialIndo={config.indonesianTranslation}
          activeQuote={activeQuote}
          onApply={(label, pakpak, indo) => {
            setConfig((p) => ({
              ...p,
              categoryLabel: label,
              pakpakText: pakpak,
              indonesianTranslation: indo,
            }));
            setShowEditText(false);
          }}
          onReset={() => {
            setConfig((p) => ({
              ...p,
              categoryLabel: getMainCategoryMeta(activeQuote.mainCategory).displayName,
              pakpakText: activeQuote.pakpakText,
              indonesianTranslation: activeQuote.indonesianTranslation,
            }));
            setShowEditText(false);
          }}
          onDismiss={() => setShowEditText(false)}
        />
      )}

      {fullscreenImageUrl && (
        <PosterFullscreenPreviewDialog
          imageDataUrl={fullscreenImageUrl}
          formatId={config.format}
          isExporting={isExporting}
          onSave={() => void handleSave()}
          onShare={() => void handleShare()}
          onDismiss={() => setFullscreenImageUrl(null)}
        />
      )}
    </div>
  );
};
