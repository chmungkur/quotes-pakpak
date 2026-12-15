import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  Copy,
  FolderPlus,
  Heart,
  Image as ImageIcon,
  Share2,
} from 'lucide-react';
import { FolderAssignmentDialog } from '../components/FolderAssignmentDialog';
import { PakpakOlesBorder } from '../components/PakpakOrnaments';
import { QuoteCard, VerificationBadge } from '../components/QuoteComponents';
import { useApp } from '../context/AppContext';
import { getMainCategoryMeta, getSubCategoryMeta } from '../types/pakpak';

export const QuoteDetailScreen: React.FC<{ quoteId: string }> = ({ quoteId }) => {
  const {
    getQuoteById,
    getSimilarQuotes,
    folders,
    getFolderIdsForQuote,
    setQuoteFolders,
    createFolder,
    toggleFavorite,
    copyQuoteText,
    shareQuoteText,
    navigate,
    goBack,
  } = useApp();

  const [showFolderDialog, setShowFolderDialog] = useState(false);

  const quote = getQuoteById(quoteId);
  const similarQuotes = useMemo(
    () => (quote ? getSimilarQuotes(quote) : []),
    [quote, getSimilarQuotes],
  );

  if (!quote) {
    return (
      <div className="max-w-xl mx-auto py-12 text-center space-y-4">
        <p className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
          Kutipan tidak ditemukan.
        </p>
        <button
          type="button"
          onClick={goBack}
          className="rounded-xl bg-[#9E1B1E] text-white px-4 py-2 text-xs font-bold"
        >
          Kembali
        </button>
      </div>
    );
  }

  const mainMeta = getMainCategoryMeta(quote.mainCategory);
  const subMeta = getSubCategoryMeta(quote.subCategory);

  return (
    <div className="max-w-3xl mx-auto space-y-6 pb-10">
      {/* Top Bar */}
      <div className="flex items-center justify-between gap-2">
        <button
          type="button"
          onClick={goBack}
          className="min-h-[44px] inline-flex items-center gap-2 rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-3.5 py-2 text-xs font-semibold"
        >
          <ArrowLeft className="w-4 h-4" />
          Kembali
        </button>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => setShowFolderDialog(true)}
            aria-label="Kelompokkan ke folder"
            className="min-h-[44px] inline-flex items-center gap-1.5 rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-3 py-2 text-xs font-semibold"
          >
            <FolderPlus className="w-4 h-4 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            Folder
          </button>
          <button
            type="button"
            onClick={() => toggleFavorite(quote.id)}
            aria-label="Favoritkan"
            className={`min-h-[44px] min-w-[44px] inline-flex items-center justify-center rounded-xl border transition ${
              quote.isFavorite
                ? 'bg-[#FDE8E8] border-[#9E1B1E]/40 text-[#9E1B1E] dark:bg-[#5A1114]/60 dark:text-[#D3383B]'
                : 'bg-white dark:bg-[#1E1916] border-[#DCD1C2] dark:border-[#3F352E] text-[#685B52] dark:text-[#B8ACA2]'
            }`}
          >
            <Heart className={`w-5 h-5 ${quote.isFavorite ? 'fill-current' : ''}`} />
          </button>
        </div>
      </div>

      {/* Main Detail Card */}
      <article className="rounded-3xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden shadow-sm">
        <PakpakOlesBorder height={6} />
        <div className="p-5 sm:p-8 space-y-5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="text-xs font-bold text-[#9E1B1E] dark:text-[#E3BE4B]">
              {mainMeta.displayName} • {subMeta.displayName}
            </div>
            <VerificationBadge status={quote.verificationStatus} />
          </div>

          {quote.title && (
            <h1 className="text-base sm:text-lg font-bold text-[#685B52] dark:text-[#B8ACA2]">
              {quote.title}
            </h1>
          )}

          <blockquote className="font-pakpak-quote text-2xl sm:text-3xl font-medium text-[#1C1714] dark:text-[#F7F2EA] leading-relaxed whitespace-pre-line">
            “{quote.pakpakText}”
          </blockquote>

          {quote.indonesianTranslation && (
            <div className="rounded-2xl bg-[#FAF6EE] dark:bg-[#14110F] border border-[#DCD1C2]/80 dark:border-[#3F352E] p-4 space-y-1">
              <div className="text-[11px] font-bold uppercase tracking-wider text-[#9E1B1E] dark:text-[#E3BE4B]">
                Terjemahan Bahasa Indonesia
              </div>
              <p className="text-sm sm:text-base text-[#1C1714] dark:text-[#F7F2EA] leading-relaxed whitespace-pre-line">
                {quote.indonesianTranslation}
              </p>
            </div>
          )}

          {quote.meaningExplanation && (
            <div className="rounded-2xl bg-[#FAF0D4]/55 dark:bg-[#3E300B]/35 border border-[#E3BE4B]/40 p-4 space-y-1">
              <div className="text-[11px] font-bold uppercase tracking-wider text-[#7D5E08] dark:text-[#E3BE4B]">
                Makna &amp; Filosofi
              </div>
              <p className="text-sm text-[#1C1714] dark:text-[#F7F2EA] leading-relaxed whitespace-pre-line">
                {quote.meaningExplanation}
              </p>
            </div>
          )}

          {/* Action Buttons */}
          <div className="flex flex-wrap gap-2.5 pt-2">
            <button
              type="button"
              onClick={() => copyQuoteText(quote)}
              className="min-h-[44px] inline-flex items-center gap-2 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] px-4 py-2 text-xs font-bold hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
            >
              <Copy className="w-4 h-4" />
              Salin Teks
            </button>
            <button
              type="button"
              onClick={() => shareQuoteText(quote)}
              className="min-h-[44px] inline-flex items-center gap-2 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] px-4 py-2 text-xs font-bold hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
            >
              <Share2 className="w-4 h-4" />
              Bagikan
            </button>
            <button
              type="button"
              onClick={() => navigate({ name: 'poster', quoteId: quote.id })}
              className="min-h-[44px] flex-1 sm:flex-initial ml-auto inline-flex items-center justify-center gap-2 rounded-xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white px-5 py-2 text-xs font-bold hover:brightness-110"
            >
              <ImageIcon className="w-4 h-4" />
              Buat Poster &amp; Edit Lanjut
            </button>
          </div>
        </div>
      </article>

      {/* Similar Quotes */}
      {similarQuotes.length > 0 && (
        <section className="space-y-3">
          <h2 className="text-base sm:text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
            Rekomendasi Konten Serupa
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {similarQuotes.map((sim) => (
              <QuoteCard
                key={sim.id}
                quote={sim}
                onClick={() => navigate({ name: 'detail', quoteId: sim.id })}
                onToggleFavorite={() => toggleFavorite(sim.id)}
                onCopy={() => copyQuoteText(sim)}
                onShare={() => shareQuoteText(sim)}
                onCreatePoster={() => navigate({ name: 'poster', quoteId: sim.id })}
              />
            ))}
          </div>
        </section>
      )}

      {showFolderDialog && (
        <FolderAssignmentDialog
          folders={folders}
          selectedFolderIds={getFolderIdsForQuote(quote.id)}
          onSaveFolders={(ids) => setQuoteFolders(quote.id, ids)}
          onCreateFolder={createFolder}
          onDismiss={() => setShowFolderDialog(false)}
        />
      )}
    </div>
  );
};
