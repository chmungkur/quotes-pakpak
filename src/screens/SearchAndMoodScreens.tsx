import React, { useMemo, useState } from 'react';
import { ArrowLeft, Search, X } from 'lucide-react';
import { PakpakOlesBorder } from '../components/PakpakOrnaments';
import { QuoteCard } from '../components/QuoteComponents';
import { useApp } from '../context/AppContext';
import {
  getMoodMeta,
  MAIN_CATEGORIES,
  MOOD_TYPES,
  type MainCategoryCode,
  type MoodCode,
} from '../types/pakpak';

export const SearchScreen: React.FC = () => {
  const { searchQuotes, navigate, goBack, toggleFavorite, copyQuoteText, shareQuoteText } = useApp();
  const [query, setQuery] = useState('');
  const [catFilter, setCatFilter] = useState<MainCategoryCode | null>(null);

  const results = useMemo(() => searchQuotes(query, catFilter), [searchQuotes, query, catFilter]);

  return (
    <div className="space-y-4 pb-8">
      {/* Top Bar */}
      <div className="flex items-center gap-2">
        <button
          type="button"
          onClick={goBack}
          aria-label="Kembali"
          className="min-h-[44px] min-w-[44px] inline-flex items-center justify-center rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E]"
        >
          <ArrowLeft className="w-5 h-5" />
        </button>

        <div className="relative flex-1">
          <Search className="w-4 h-4 text-[#9E1B1E] dark:text-[#E3BE4B] absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            autoFocus
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Cari kata Pakpak, terjemahan, atau kata kunci..."
            className="w-full min-h-[44px] rounded-xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] pl-10 pr-10 py-2 text-sm text-[#1C1714] dark:text-[#F7F2EA]"
          />
          {query && (
            <button
              type="button"
              onClick={() => setQuery('')}
              aria-label="Bersihkan pencarian"
              className="absolute right-2.5 top-1/2 -translate-y-1/2 p-1 text-[#685B52]"
            >
              <X className="w-4 h-4" />
            </button>
          )}
        </div>
      </div>

      {/* Category Filter Chips */}
      <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
        <button
          type="button"
          onClick={() => setCatFilter(null)}
          className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border ${
            catFilter === null
              ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
              : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
          }`}
        >
          Semua
        </button>
        {MAIN_CATEGORIES.map((c) => (
          <button
            key={c.code}
            type="button"
            onClick={() => setCatFilter(c.code)}
            className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border ${
              catFilter === c.code
                ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
                : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
            }`}
          >
            {c.shortLabel}
          </button>
        ))}
      </div>

      {/* Count Header */}
      <div className="text-xs font-semibold text-[#685B52] dark:text-[#B8ACA2] tabular-nums">
        {query.trim()
          ? `Ditemukan ${results.length} hasil untuk “${query.trim()}”`
          : `Menampilkan ${results.length} kutipan luring`}
      </div>

      {results.length === 0 ? (
        <div className="rounded-3xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-8 text-center space-y-2">
          <p className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA]">
            Tidak Ada Hasil Ditemukan
          </p>
          <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
            Coba kata kunci lain seperti njuah-njuah, rindu, keluarga, atau ubah filter kategori.
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-3.5">
          {results.map((q) => (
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
      )}
    </div>
  );
};

export const MoodQuotesScreen: React.FC<{ initialMoodCode: MoodCode }> = ({ initialMoodCode }) => {
  const { getMoodQuotes, navigate, goBack, toggleFavorite, copyQuoteText, shareQuoteText } = useApp();
  const [activeMood, setActiveMood] = useState<MoodCode>(initialMoodCode);

  const moodMeta = getMoodMeta(activeMood);
  const moodQuotes = useMemo(() => getMoodQuotes(activeMood), [getMoodQuotes, activeMood]);

  return (
    <div className="space-y-5 pb-8">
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
          <h1 className="text-xl font-bold text-[#1C1714] dark:text-[#F7F2EA]">Suasana Hati</h1>
          <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
            Kutipan yang selaras dengan perasaan Anda saat ini
          </p>
        </div>
      </div>

      {/* Horizontal Mood Switcher */}
      <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
        {MOOD_TYPES.map((m) => (
          <button
            key={m.code}
            type="button"
            onClick={() => setActiveMood(m.code)}
            className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border transition ${
              activeMood === m.code
                ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
                : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
            }`}
          >
            {m.displayName}
          </button>
        ))}
      </div>

      {/* Mood Banner */}
      <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden">
        <PakpakOlesBorder height={5} />
        <div className="p-4 sm:p-5 flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              {moodMeta.displayName}
            </h2>
            <p className="text-xs sm:text-sm text-[#685B52] dark:text-[#B8ACA2] mt-0.5">
              {moodMeta.subtitle}
            </p>
          </div>
          <span className="rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] px-3 py-1.5 text-xs font-bold tabular-nums">
            {moodQuotes.length} Kutipan
          </span>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-3.5">
        {moodQuotes.map((q) => (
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
    </div>
  );
};
