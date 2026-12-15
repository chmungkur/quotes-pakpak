import React, { useEffect, useMemo, useState } from 'react';
import { Layers } from 'lucide-react';
import { PakpakOlesBorder } from '../components/PakpakOrnaments';
import { QuoteCard } from '../components/QuoteComponents';
import { useApp } from '../context/AppContext';
import {
  getMainCategoryMeta,
  getSubCategoriesByMain,
  MAIN_CATEGORIES,
  type MainCategoryCode,
  type SubCategoryCode,
} from '../types/pakpak';

export const CategoriesScreen: React.FC<{ initialMain?: MainCategoryCode }> = ({ initialMain }) => {
  const { quotes, navigate, toggleFavorite, copyQuoteText, shareQuoteText } = useApp();
  const [selectedMain, setSelectedMain] = useState<MainCategoryCode>(initialMain ?? 'QUOTES_PAKPAK');
  const [selectedSub, setSelectedSub] = useState<SubCategoryCode | null>(null);

  useEffect(() => {
    if (initialMain) {
      setSelectedMain(initialMain);
      setSelectedSub(null);
    }
  }, [initialMain]);

  const subCategories = useMemo(() => getSubCategoriesByMain(selectedMain), [selectedMain]);
  const mainMeta = getMainCategoryMeta(selectedMain);

  const mainScopedQuotes = useMemo(
    () => quotes.filter((q) => q.mainCategory === selectedMain),
    [quotes, selectedMain],
  );

  const subCounts = useMemo(() => {
    const map = new Map<string, number>();
    for (const q of mainScopedQuotes) {
      map.set(q.subCategory, (map.get(q.subCategory) ?? 0) + 1);
    }
    return map;
  }, [mainScopedQuotes]);

  const visibleQuotes = useMemo(
    () =>
      selectedSub
        ? mainScopedQuotes.filter((q) => q.subCategory === selectedSub)
        : mainScopedQuotes,
    [mainScopedQuotes, selectedSub],
  );

  return (
    <div className="space-y-5 pb-8">
      <div className="space-y-1">
        <h1 className="text-2xl font-bold text-[#1C1714] dark:text-[#F7F2EA]">Kategori Koleksi</h1>
        <p className="text-sm text-[#685B52] dark:text-[#B8ACA2]">
          Jelajahi seluruh {quotes.length} entri luring Quotes, Umpama, dan Pantun Pakpak.
        </p>
      </div>

      {/* Main Category Segmented Tabs */}
      <div className="grid grid-cols-3 gap-2 rounded-2xl bg-[#F1EAE0] dark:bg-[#1E1916] p-1.5 border border-[#DCD1C2] dark:border-[#3F352E]">
        {MAIN_CATEGORIES.map((cat) => {
          const active = selectedMain === cat.code;
          return (
            <button
              key={cat.code}
              type="button"
              onClick={() => {
                setSelectedMain(cat.code);
                setSelectedSub(null);
              }}
              className={`min-h-[42px] rounded-xl px-3 py-2 text-xs sm:text-sm font-bold transition ${
                active
                  ? 'bg-[#9E1B1E] dark:bg-[#D3383B] text-white shadow-xs'
                  : 'text-[#685B52] dark:text-[#B8ACA2] hover:text-[#1C1714] dark:hover:text-[#F7F2EA]'
              }`}
            >
              {cat.shortLabel}
            </button>
          );
        })}
      </div>

      {/* Category Summary Card */}
      <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden">
        <PakpakOlesBorder height={5} />
        <div className="p-4 sm:p-5 flex flex-wrap items-center justify-between gap-3">
          <div className="min-w-0 flex-1">
            <h2 className="text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              {mainMeta.displayName}
            </h2>
            <p className="text-xs sm:text-sm text-[#685B52] dark:text-[#B8ACA2] mt-0.5">
              {mainMeta.description}
            </p>
          </div>
          <span className="rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] px-3 py-1.5 text-xs font-bold tabular-nums shrink-0">
            {visibleQuotes.length} Kutipan
          </span>
        </div>
      </div>

      {/* Subcategory Filter Chips */}
      <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
        <button
          type="button"
          onClick={() => setSelectedSub(null)}
          className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border transition ${
            selectedSub === null
              ? 'bg-[#1C1714] text-[#FAF6EE] border-[#1C1714] dark:bg-[#E3BE4B] dark:text-[#14110F] dark:border-[#E3BE4B]'
              : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
          }`}
        >
          Semua ({mainScopedQuotes.length})
        </button>
        {subCategories.map((sub) => {
          const count = subCounts.get(sub.code) ?? 0;
          const active = selectedSub === sub.code;
          return (
            <button
              key={sub.code}
              type="button"
              onClick={() => setSelectedSub(sub.code)}
              className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border transition ${
                active
                  ? 'bg-[#1C1714] text-[#FAF6EE] border-[#1C1714] dark:bg-[#E3BE4B] dark:text-[#14110F] dark:border-[#E3BE4B]'
                  : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
              }`}
            >
              {sub.displayName} ({count})
            </button>
          );
        })}
      </div>

      {/* Quotes List */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-3.5">
        {visibleQuotes.map((q) => (
          <QuoteCard
            key={q.id}
            quote={q}
            onClick={() => navigate({ name: 'detail', quoteId: q.id })}
            onToggleFavorite={() => toggleFavorite(q.id)}
            onCopy={() => copyQuoteText(q)}
            onShare={() => shareQuoteText(q)}
            onCreatePoster={() => navigate({ name: 'poster', quoteId: q.id })}
          />
        ))}
      </div>

      {/* Studio Karya CTA Footer */}
      <div className="rounded-2xl bg-[#1C1714] text-[#FAF6EE] p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4 border border-[#E3BE4B]/30">
        <div>
          <h3 className="text-sm font-bold text-[#E3BE4B]">Ingin membuat karya dengan kata-kata sendiri?</h3>
          <p className="text-xs text-[#DCD1C2] mt-0.5">
            Gunakan Studio Karya Multi-Layer untuk mendesain poster bebas dengan foto atau template Pakpak.
          </p>
        </div>
        <button
          type="button"
          onClick={() => navigate({ name: 'karya' })}
          className="min-h-[42px] inline-flex items-center justify-center gap-2 rounded-xl bg-[#9E1B1E] text-white px-4 py-2 text-xs font-bold shrink-0"
        >
          <Layers className="w-4 h-4" />
          Buka Studio Karya
        </button>
      </div>
    </div>
  );
};
