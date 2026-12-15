import React, { useEffect, useState } from 'react';
import { CheckCircle2, Download, Share2, X, ZoomIn } from 'lucide-react';
import {
  argbToHex,
  getPosterFormatMeta,
  POSTER_FONTS,
  POSTER_TEMPLATES,
  POSTER_TEXT_COLORS,
  type PosterFormatId,
  type PosterTemplateId,
} from '../types/design';
import { getMainCategoryMeta, MAIN_CATEGORIES, type MainCategoryCode, type QuoteEntity } from '../types/pakpak';
import { PakpakOlesBorder } from './PakpakOrnaments';

type GalleryFilter = 'ALL' | 'DARK' | 'LIGHT' | 'PAKPAK';

export const PosterTemplateGalleryDialog: React.FC<{
  selectedTemplate: PosterTemplateId;
  hasCustomPhoto: boolean;
  previewQuoteText: string;
  onSelectTemplate: (templateId: PosterTemplateId) => void;
  onDismiss: () => void;
}> = ({ selectedTemplate, hasCustomPhoto, previewQuoteText, onSelectTemplate, onDismiss }) => {
  const [filter, setFilter] = useState<GalleryFilter>('ALL');

  const filtered = POSTER_TEMPLATES.filter((t) => {
    if (filter === 'DARK') return !t.isLightBackground;
    if (filter === 'LIGHT') return t.isLightBackground;
    if (filter === 'PAKPAK')
      return t.defaultOrnament === 'GEOMETRIC_PAKPAK' || t.defaultOrnament === 'GOLD_FRAME';
    return true;
  });

  const clean = previewQuoteText.trim() || 'Njuah-njuah mo kita karina';
  const snippet = clean.length > 46 ? `“${clean.slice(0, 43)}…”` : `“${clean}”`;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/65 p-4"
      onClick={onDismiss}
    >
      <div
        className="w-full max-w-2xl max-h-[86vh] flex flex-col rounded-3xl bg-[#FAF6EE] dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <PakpakOlesBorder height={6} />
        <div className="p-4 sm:p-5 flex items-start justify-between gap-3 border-b border-[#DCD1C2]/60 dark:border-[#3F352E]/60">
          <div>
            <h3 className="text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Pilih Template Poster (15 Gaya)
            </h3>
            <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] mt-0.5">
              Pratinjau warna, tipografi, dan ornamen dengan kutipan Anda.
            </p>
          </div>
          <button
            type="button"
            onClick={onDismiss}
            aria-label="Tutup galeri template"
            className="p-2 rounded-xl text-[#685B52] dark:text-[#B8ACA2] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="px-4 sm:px-5 pt-3 flex gap-2 overflow-x-auto no-scrollbar shrink-0">
          {[
            { id: 'ALL' as const, label: 'Semua' },
            { id: 'DARK' as const, label: 'Gelap Elegan' },
            { id: 'LIGHT' as const, label: 'Terang Klasik' },
            { id: 'PAKPAK' as const, label: 'Budaya & Emas' },
          ].map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setFilter(tab.id)}
              className={`shrink-0 px-3 py-1.5 rounded-xl text-xs font-semibold border transition ${
                filter === tab.id
                  ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
                  : 'bg-white dark:bg-[#14110F] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        <div className="p-4 sm:p-5 overflow-y-auto grid grid-cols-2 sm:grid-cols-3 gap-3">
          {filtered.map((tpl) => {
            const isSelected = selectedTemplate === tpl.id && !hasCustomPhoto;
            const accentColor = tpl.isLightBackground ? '#9E1B1E' : '#E3BE4B';
            const fontMeta = POSTER_FONTS.find((f) => f.id === tpl.defaultFont) ?? POSTER_FONTS[0];
            const colorMeta =
              POSTER_TEXT_COLORS.find((c) => c.id === tpl.defaultTextColor) ?? POSTER_TEXT_COLORS[0];

            return (
              <button
                key={tpl.id}
                type="button"
                onClick={() => {
                  onSelectTemplate(tpl.id);
                  onDismiss();
                }}
                className={`text-left rounded-2xl overflow-hidden border-2 transition ${
                  isSelected
                    ? 'border-[#9E1B1E] dark:border-[#E3BE4B] shadow-md'
                    : 'border-[#DCD1C2] dark:border-[#3F352E] hover:border-[#9E1B1E]/50'
                }`}
              >
                <div
                  className="relative h-24 p-2.5 flex flex-col items-center justify-center text-center"
                  style={{
                    background: `linear-gradient(135deg, ${argbToHex(tpl.previewBgStartArgb)}, ${argbToHex(tpl.previewBgEndArgb)})`,
                  }}
                >
                  <div
                    className="w-7 h-0.5 rounded-full mb-1.5"
                    style={{ backgroundColor: accentColor }}
                  />
                  <span
                    className="text-xs leading-snug line-clamp-2"
                    style={{
                      fontFamily: fontMeta.cssFamily,
                      color: argbToHex(colorMeta.argb),
                    }}
                  >
                    {snippet}
                  </span>
                  {isSelected && (
                    <span className="absolute top-2 right-2 rounded-full bg-white/90 p-0.5 text-[#9E1B1E]">
                      <CheckCircle2 className="w-4 h-4" />
                    </span>
                  )}
                </div>
                <div className="p-2.5 bg-white dark:bg-[#14110F]">
                  <div className="text-xs font-bold text-[#1C1714] dark:text-[#F7F2EA] truncate">
                    {tpl.label}
                  </div>
                  <div className="text-[10px] text-[#9E1B1E] dark:text-[#E3BE4B] truncate mt-0.5">
                    {fontMeta.label}
                  </div>
                  <div className="text-[10px] text-[#685B52] dark:text-[#B8ACA2] line-clamp-2 mt-0.5">
                    {tpl.tagline}
                  </div>
                </div>
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
};

export const PosterFullscreenPreviewDialog: React.FC<{
  imageDataUrl: string;
  formatId: PosterFormatId;
  isExporting: boolean;
  onSave: () => void;
  onShare: () => void;
  onDismiss: () => void;
}> = ({ imageDataUrl, formatId, isExporting, onSave, onShare, onDismiss }) => {
  const [zoomed, setZoomed] = useState(false);
  const fmt = getPosterFormatMeta(formatId);

  return (
    <div className="fixed inset-0 z-50 flex flex-col bg-[#14110F] text-[#FAF6EE] p-4">
      <div className="flex items-center justify-between gap-3">
        <div>
          <h3 className="text-base font-bold">Pratinjau Studio ({fmt.label})</h3>
          <p className="text-xs text-[#E3BE4B] tabular-nums">
            {fmt.widthPx} × {fmt.heightPx} px • Ketuk gambar untuk zoom
          </p>
        </div>
        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => setZoomed((z) => !z)}
            className="inline-flex items-center gap-1 rounded-xl px-2.5 py-1.5 text-xs font-semibold text-[#E3BE4B] border border-[#E3BE4B]/40"
          >
            <ZoomIn className="w-3.5 h-3.5" />
            {zoomed ? '100%' : 'Zoom'}
          </button>
          <button
            type="button"
            onClick={onDismiss}
            aria-label="Tutup pratinjau penuh"
            className="p-2 rounded-xl hover:bg-white/10"
          >
            <X className="w-5 h-5" />
          </button>
        </div>
      </div>

      <div
        className="flex-1 my-3 overflow-auto flex items-center justify-center rounded-2xl bg-black/40"
        onClick={() => setZoomed((z) => !z)}
      >
        <img
          src={imageDataUrl}
          alt="Pratinjau Layar Penuh Poster QUOTES PAKPAK"
          className={`transition-transform duration-200 rounded-xl shadow-2xl ${
            zoomed ? 'scale-150 cursor-zoom-out' : 'max-h-full max-w-full object-contain cursor-zoom-in'
          }`}
        />
      </div>

      <div className="flex gap-3 max-w-md mx-auto w-full">
        <button
          type="button"
          disabled={isExporting}
          onClick={onSave}
          className="flex-1 min-h-[48px] inline-flex items-center justify-center gap-2 rounded-xl border border-[#E3BE4B]/70 text-[#FAF6EE] text-sm font-semibold hover:bg-white/10 disabled:opacity-50"
        >
          <Download className="w-4 h-4" />
          Simpan
        </button>
        <button
          type="button"
          disabled={isExporting}
          onClick={onShare}
          className="flex-1 min-h-[48px] inline-flex items-center justify-center gap-2 rounded-xl bg-[#9E1B1E] text-white text-sm font-semibold hover:brightness-110 disabled:opacity-50"
        >
          <Share2 className="w-4 h-4" />
          Bagikan
        </button>
      </div>
    </div>
  );
};

export const PosterEditTextDialog: React.FC<{
  initialLabel: string;
  initialPakpak: string;
  initialIndo: string;
  activeQuote: QuoteEntity;
  onApply: (label: string, pakpak: string, indo: string) => void;
  onReset: () => void;
  onDismiss: () => void;
}> = ({ initialLabel, initialPakpak, initialIndo, activeQuote, onApply, onReset, onDismiss }) => {
  const [draftLabel, setDraftLabel] = useState(initialLabel);
  const [draftPakpak, setDraftPakpak] = useState(initialPakpak);
  const [draftIndo, setDraftIndo] = useState(initialIndo);

  useEffect(() => {
    setDraftLabel(initialLabel);
    setDraftPakpak(initialPakpak);
    setDraftIndo(initialIndo);
  }, [initialLabel, initialPakpak, initialIndo]);

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
      onClick={onDismiss}
    >
      <div
        className="w-full max-w-md rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <h3 className="text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
          Sunting Teks Poster
        </h3>
        <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
          Perubahan ini hanya berlaku untuk desain poster saat ini dan tidak mengubah database koleksi utama.
        </p>

        <div className="space-y-3">
          <div>
            <label className="block text-xs font-semibold mb-1 text-[#1C1714] dark:text-[#F7F2EA]">
              Label Atas / Kategori
            </label>
            <input
              type="text"
              value={draftLabel}
              onChange={(e) => setDraftLabel(e.target.value)}
              className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold mb-1 text-[#1C1714] dark:text-[#F7F2EA]">
              Teks Utama (Pakpak)
            </label>
            <textarea
              rows={3}
              value={draftPakpak}
              onChange={(e) => setDraftPakpak(e.target.value)}
              className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-semibold mb-1 text-[#1C1714] dark:text-[#F7F2EA]">
              Terjemahan / Keterangan
            </label>
            <textarea
              rows={2}
              value={draftIndo}
              onChange={(e) => setDraftIndo(e.target.value)}
              className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2 text-sm"
            />
          </div>
        </div>

        <div className="flex items-center justify-between gap-2 pt-1">
          <button
            type="button"
            onClick={onReset}
            className="text-xs font-semibold text-[#9E1B1E] dark:text-[#E3BE4B] px-2 py-2"
          >
            Reset Teks
          </button>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onDismiss}
              className="px-3 py-2 rounded-xl text-xs font-semibold text-[#685B52] dark:text-[#B8ACA2] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
            >
              Batal
            </button>
            <button
              type="button"
              onClick={() =>
                onApply(
                  draftLabel.trim() || initialLabel,
                  draftPakpak.trim() || activeQuote.pakpakText,
                  draftIndo.trim(),
                )
              }
              className="px-4 py-2 rounded-xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white text-xs font-semibold"
            >
              Terapkan
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export const PosterQuotePickerDialog: React.FC<{
  availableQuotes: QuoteEntity[];
  activeQuoteId?: string;
  onSelectQuote: (quoteId: string) => void;
  onOpenCustomCreator: () => void;
  onDismiss: () => void;
}> = ({ availableQuotes, activeQuoteId, onSelectQuote, onOpenCustomCreator, onDismiss }) => {
  const [catFilter, setCatFilter] = useState<MainCategoryCode | null>(null);
  const filtered = catFilter
    ? availableQuotes.filter((q) => q.mainCategory === catFilter)
    : availableQuotes;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
      onClick={onDismiss}
    >
      <div
        className="w-full max-w-lg max-h-[82vh] flex flex-col rounded-3xl bg-[#FAF6EE] dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <PakpakOlesBorder height={6} />
        <div className="p-4 border-b border-[#DCD1C2]/60 dark:border-[#3F352E]/60 space-y-2.5">
          <div>
            <h3 className="text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Pilih Kutipan Poster
            </h3>
            <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
              Ketuk salah satu Quotes, Umpama, atau Pantun Pakpak
            </p>
          </div>
          <div className="flex gap-1.5 overflow-x-auto no-scrollbar">
            <button
              type="button"
              onClick={() => setCatFilter(null)}
              className={`shrink-0 px-3 py-1.5 rounded-xl text-xs font-semibold border ${
                catFilter === null
                  ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                  : 'bg-white dark:bg-[#14110F] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
              }`}
            >
              Semua
            </button>
            {MAIN_CATEGORIES.map((cat) => (
              <button
                key={cat.code}
                type="button"
                onClick={() => setCatFilter(cat.code)}
                className={`shrink-0 px-3 py-1.5 rounded-xl text-xs font-semibold border ${
                  catFilter === cat.code
                    ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                    : 'bg-white dark:bg-[#14110F] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
                }`}
              >
                {cat.shortLabel}
              </button>
            ))}
          </div>
        </div>

        <div className="flex-1 overflow-y-auto p-4 space-y-2.5">
          {filtered.slice(0, 120).map((item) => {
            const isSelected = item.id === activeQuoteId;
            const catMeta = getMainCategoryMeta(item.mainCategory);
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => {
                  onSelectQuote(item.id);
                  onDismiss();
                }}
                className={`w-full text-left rounded-xl p-3 border transition ${
                  isSelected
                    ? 'border-[#9E1B1E] dark:border-[#E3BE4B] bg-[#FDE8E8]/50 dark:bg-[#5A1114]/40'
                    : 'border-[#DCD1C2] dark:border-[#3F352E] bg-white dark:bg-[#14110F] hover:border-[#9E1B1E]/40'
                }`}
              >
                <div className="flex items-center justify-between gap-2 mb-1">
                  <span className="text-[10px] font-bold px-2 py-0.5 rounded bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B]">
                    {catMeta.displayName}
                  </span>
                  {isSelected && <CheckCircle2 className="w-4 h-4 text-[#9E1B1E] dark:text-[#E3BE4B]" />}
                </div>
                <div className="text-sm font-medium text-[#1C1714] dark:text-[#F7F2EA] line-clamp-2">
                  “{item.pakpakText}”
                </div>
                {item.indonesianTranslation && (
                  <div className="text-xs italic text-[#685B52] dark:text-[#B8ACA2] line-clamp-1 mt-1">
                    {item.indonesianTranslation}
                  </div>
                )}
              </button>
            );
          })}
        </div>

        <div className="p-3 border-t border-[#DCD1C2]/60 dark:border-[#3F352E]/60 flex items-center justify-between">
          <button
            type="button"
            onClick={() => {
              onDismiss();
              onOpenCustomCreator();
            }}
            className="text-xs font-semibold text-[#9E1B1E] dark:text-[#E3BE4B] px-3 py-2"
          >
            Buat Kata Sendiri
          </button>
          <button
            type="button"
            onClick={onDismiss}
            className="text-xs font-semibold text-[#685B52] dark:text-[#B8ACA2] px-3 py-2"
          >
            Tutup
          </button>
        </div>
      </div>
    </div>
  );
};
