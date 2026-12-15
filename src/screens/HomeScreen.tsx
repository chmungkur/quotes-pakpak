import React, { useMemo } from 'react';
import {
  ChevronRight,
  Copy,
  Image as ImageIcon,
  Layers,
  Search,
  Settings,
  Share2,
  Sparkles,
} from 'lucide-react';
import { PakpakOlesBorder, PakpakSapoCrest } from '../components/PakpakOrnaments';
import { QuoteCard, VerificationBadge } from '../components/QuoteComponents';
import { useApp } from '../context/AppContext';
import {
  getMainCategoryMeta,
  getSubCategoryMeta,
  MAIN_CATEGORIES,
  MOOD_TYPES,
  type QuoteEntity,
} from '../types/pakpak';

export const HomeScreen: React.FC = () => {
  const {
    quotes,
    dailyQuote,
    navigate,
    toggleFavorite,
    copyQuoteText,
    shareQuoteText,
  } = useApp();

  const counts = useMemo(() => {
    let q = 0;
    let u = 0;
    let p = 0;
    for (const item of quotes) {
      if (item.mainCategory === 'QUOTES_PAKPAK') q++;
      else if (item.mainCategory === 'UMPAMA_PAKPAK') u++;
      else if (item.mainCategory === 'PANTUN_PAKPAK') p++;
    }
    return { q, u, p };
  }, [quotes]);

  const featuredQuotes = useMemo(() => {
    const byCat = (cat: QuoteEntity['mainCategory']) => {
      const verified = quotes.filter((i) => i.mainCategory === cat && i.verificationStatus === 'TERVERIFIKASI');
      const pool = verified.length >= 3 ? verified : quotes.filter((i) => i.mainCategory === cat);
      return pool.slice(0, 3);
    };
    return {
      umpama: byCat('UMPAMA_PAKPAK'),
      pantun: byCat('PANTUN_PAKPAK'),
      quotes: byCat('QUOTES_PAKPAK'),
    };
  }, [quotes]);

  return (
    <div className="space-y-6 pb-8">
      {/* Hero Header */}
      <section className="relative overflow-hidden rounded-3xl border border-[#DCD1C2] dark:border-[#3F352E] shadow-sm bg-[#1C1714] text-[#FAF6EE]">
        <img
          src="/assets/img_pakpak_hero.jpg"
          alt=""
          className="absolute inset-0 h-full w-full object-cover opacity-35"
        />
        <div className="absolute inset-0 bg-gradient-to-br from-[#14110F]/92 via-[#2B1214]/86 to-[#14110F]/94" />
        <PakpakOlesBorder height={6} className="relative z-10" />

        <div className="relative z-10 p-5 sm:p-7 space-y-5">
          <div className="flex items-start justify-between gap-4">
            <div className="flex items-center gap-3.5 min-w-0">
              <img
                src="/assets/ic_pakpak_emblem.jpg"
                alt="Lambang Quotes Pakpak"
                className="w-12 h-12 sm:w-14 sm:h-14 rounded-2xl object-cover border-2 border-[#E3BE4B] shrink-0 shadow"
              />
              <div className="min-w-0">
                <span className="inline-block text-[11px] font-bold tracking-[0.18em] text-[#E3BE4B] uppercase">
                  Njuah-njuah mo kita karina
                </span>
                <h1 className="font-pakpak-display text-2xl sm:text-3xl font-bold tracking-wide text-[#FAF6EE] leading-tight">
                  QUOTES PAKPAK
                </h1>
                <p className="text-xs sm:text-sm text-[#DCD1C2] mt-0.5">
                  Khazanah Quotes, Umpama &amp; Pantun Pakpak Dairi
                </p>
              </div>
            </div>

            <button
              type="button"
              onClick={() => navigate({ name: 'pengaturan' })}
              aria-label="Pengaturan"
              className="min-h-[44px] min-w-[44px] inline-flex items-center justify-center rounded-2xl bg-white/10 hover:bg-white/20 text-[#FAF6EE] transition shrink-0"
            >
              <Settings className="w-5 h-5" />
            </button>
          </div>

          {/* 3 Count Tiles */}
          <div className="grid grid-cols-3 gap-2.5 sm:gap-3">
            {[
              { code: 'QUOTES_PAKPAK' as const, label: 'Quotes', count: counts.q },
              { code: 'UMPAMA_PAKPAK' as const, label: 'Umpama', count: counts.u },
              { code: 'PANTUN_PAKPAK' as const, label: 'Pantun', count: counts.p },
            ].map((tile) => (
              <button
                key={tile.code}
                type="button"
                onClick={() => navigate({ name: 'kategori', initialMain: tile.code })}
                className="rounded-2xl bg-white/10 hover:bg-white/15 border border-[#E3BE4B]/30 px-3 py-2.5 text-left transition"
              >
                <div className="text-xl sm:text-2xl font-bold text-[#E3BE4B] tabular-nums">
                  {tile.count}
                </div>
                <div className="text-xs font-medium text-[#FAF6EE]/90">{tile.label}</div>
              </button>
            ))}
          </div>
        </div>
      </section>

      {/* Search Bar Trigger */}
      <button
        type="button"
        onClick={() => navigate({ name: 'pencarian' })}
        className="w-full min-h-[48px] flex items-center gap-3 rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-4 py-3 text-left text-sm text-[#685B52] dark:text-[#B8ACA2] hover:border-[#9E1B1E]/60 dark:hover:border-[#E3BE4B]/60 transition shadow-xs"
      >
        <Search className="w-4 h-4 text-[#9E1B1E] dark:text-[#E3BE4B] shrink-0" />
        <span className="truncate">Cari quotes, umpama, pantun, atau arti Indonesia...</span>
      </button>

      {/* Daily Quote Card */}
      {dailyQuote && (
        <section
          onClick={() => navigate({ name: 'detail', quoteId: dailyQuote.id })}
          className="cursor-pointer rounded-3xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden shadow-xs hover:border-[#9E1B1E]/50 dark:hover:border-[#E3BE4B]/50 transition"
        >
          <PakpakOlesBorder height={6} />
          <div className="p-5 sm:p-6 space-y-3.5">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="inline-flex items-center gap-2 text-xs font-bold tracking-[0.14em] text-[#9E1B1E] dark:text-[#E3BE4B] uppercase">
                <Sparkles className="w-4 h-4" />
                QUOTES HARIAN
              </div>
              <VerificationBadge status={dailyQuote.verificationStatus} />
            </div>

            <div className="text-xs font-medium text-[#685B52] dark:text-[#B8ACA2]">
              {getMainCategoryMeta(dailyQuote.mainCategory).displayName} •{' '}
              {getSubCategoryMeta(dailyQuote.subCategory).displayName}
            </div>

            <blockquote className="font-pakpak-quote text-xl sm:text-2xl font-medium text-[#1C1714] dark:text-[#F7F2EA] leading-relaxed whitespace-pre-line">
              “{dailyQuote.pakpakText}”
            </blockquote>

            {dailyQuote.indonesianTranslation && (
              <p className="text-sm sm:text-base text-[#685B52] dark:text-[#B8ACA2] leading-relaxed whitespace-pre-line border-t border-[#DCD1C2]/60 dark:border-[#3F352E]/60 pt-3">
                {dailyQuote.indonesianTranslation}
              </p>
            )}

            <div
              className="flex flex-wrap items-center gap-2 pt-2"
              onClick={(e) => e.stopPropagation()}
            >
              <button
                type="button"
                onClick={() => copyQuoteText(dailyQuote)}
                className="min-h-[40px] inline-flex items-center gap-1.5 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] px-3 py-1.5 text-xs font-semibold text-[#1C1714] dark:text-[#F7F2EA] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
              >
                <Copy className="w-3.5 h-3.5" />
                Salin
              </button>
              <button
                type="button"
                onClick={() => shareQuoteText(dailyQuote)}
                className="min-h-[40px] inline-flex items-center gap-1.5 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] px-3 py-1.5 text-xs font-semibold text-[#1C1714] dark:text-[#F7F2EA] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
              >
                <Share2 className="w-3.5 h-3.5" />
                Bagikan
              </button>
              <button
                type="button"
                onClick={() => navigate({ name: 'poster', quoteId: dailyQuote.id })}
                className="min-h-[40px] ml-auto inline-flex items-center gap-1.5 rounded-xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white px-4 py-1.5 text-xs font-semibold hover:brightness-110"
              >
                <ImageIcon className="w-3.5 h-3.5" />
                Buat Poster
              </button>
            </div>
          </div>
        </section>
      )}

      {/* Dark Custom Creator Studio CTA Card */}
      <section className="rounded-3xl bg-[#1C1714] dark:bg-[#1E1916] text-[#FAF6EE] border border-[#E3BE4B]/35 p-5 sm:p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4 shadow-sm">
        <div className="flex items-start gap-3.5">
          <div className="rounded-2xl bg-[#9E1B1E]/25 border border-[#E3BE4B]/30 p-3 shrink-0">
            <PakpakSapoCrest size={28} roofColor="#E3BE4B" />
          </div>
          <div>
            <span className="text-[11px] font-bold tracking-[0.14em] text-[#E3BE4B] uppercase">
              Studio Karya Luring
            </span>
            <h2 className="text-base sm:text-lg font-bold text-[#FAF6EE] mt-0.5">
              CIPTAKAN GAMBAR &amp; KATA SENDIRI
            </h2>
            <p className="text-xs sm:text-sm text-[#DCD1C2] mt-1">
              Edit foto galeri, pilih template adat, tambahkan ornamen Sapo &amp; Oles Pakpak di kanvas multi-layer.
            </p>
          </div>
        </div>
        <button
          type="button"
          onClick={() => navigate({ name: 'karya' })}
          className="min-h-[44px] inline-flex items-center justify-center gap-2 rounded-2xl bg-[#E3BE4B] text-[#14110F] px-5 py-2.5 text-sm font-bold hover:brightness-95 transition shrink-0"
        >
          <Layers className="w-4 h-4" />
          Buka Studio Karya
        </button>
      </section>

      {/* Mood Horizontal Strip */}
      <section className="space-y-3">
        <div className="flex items-center justify-between">
          <h2 className="text-base sm:text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
            Pilih Sesuai Suasana Hati
          </h2>
        </div>
        <div className="flex gap-2.5 overflow-x-auto no-scrollbar pb-1">
          {MOOD_TYPES.map((mood) => (
            <button
              key={mood.code}
              type="button"
              onClick={() => navigate({ name: 'mood', moodCode: mood.code })}
              className="shrink-0 w-52 rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-3.5 text-left hover:border-[#9E1B1E]/60 dark:hover:border-[#E3BE4B]/60 transition"
            >
              <div className="text-sm font-bold text-[#9E1B1E] dark:text-[#E3BE4B] truncate">
                {mood.displayName}
              </div>
              <div className="text-xs text-[#685B52] dark:text-[#B8ACA2] line-clamp-2 mt-1">
                {mood.subtitle}
              </div>
            </button>
          ))}
        </div>
      </section>

      {/* Category Quick Cards */}
      <section className="space-y-3">
        <h2 className="text-base sm:text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
          Jelajahi Kategori Utama
        </h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
          {MAIN_CATEGORIES.map((cat) => {
            const count =
              cat.code === 'QUOTES_PAKPAK'
                ? counts.q
                : cat.code === 'UMPAMA_PAKPAK'
                  ? counts.u
                  : counts.p;
            return (
              <button
                key={cat.code}
                type="button"
                onClick={() => navigate({ name: 'kategori', initialMain: cat.code })}
                className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 text-left hover:border-[#9E1B1E] dark:hover:border-[#E3BE4B] transition flex flex-col justify-between gap-2"
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                    {cat.displayName}
                  </span>
                  <span className="rounded-lg bg-[#FDE8E8] dark:bg-[#5A1114]/60 text-[#9E1B1E] dark:text-[#E3BE4B] px-2 py-0.5 text-xs font-bold tabular-nums">
                    {count}
                  </span>
                </div>
                <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] line-clamp-2">
                  {cat.description}
                </p>
                <span className="inline-flex items-center gap-1 text-xs font-semibold text-[#9E1B1E] dark:text-[#E3BE4B]">
                  Buka Kategori <ChevronRight className="w-3.5 h-3.5" />
                </span>
              </button>
            );
          })}
        </div>
      </section>

      {/* Featured Umpama, Pantun, Quotes */}
      {[
        { title: 'Umpama Pilihan', main: 'UMPAMA_PAKPAK' as const, items: featuredQuotes.umpama },
        { title: 'Pantun Pilihan', main: 'PANTUN_PAKPAK' as const, items: featuredQuotes.pantun },
        { title: 'Quotes Pilihan', main: 'QUOTES_PAKPAK' as const, items: featuredQuotes.quotes },
      ].map((section) => (
        <section key={section.main} className="space-y-3">
          <div className="flex items-center justify-between gap-2">
            <h2 className="text-base sm:text-lg font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              {section.title}
            </h2>
            <button
              type="button"
              onClick={() => navigate({ name: 'kategori', initialMain: section.main })}
              className="inline-flex items-center gap-1 text-xs font-semibold text-[#9E1B1E] dark:text-[#E3BE4B] hover:underline"
            >
              Lihat Semua <ChevronRight className="w-3.5 h-3.5" />
            </button>
          </div>
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-3">
            {section.items.map((item) => (
              <QuoteCard
                key={item.id}
                quote={item}
                onClick={() => navigate({ name: 'detail', quoteId: item.id })}
                onToggleFavorite={() => toggleFavorite(item.id)}
                onCopy={() => copyQuoteText(item)}
                onShare={() => shareQuoteText(item)}
                onCreatePoster={() => navigate({ name: 'poster', quoteId: item.id })}
              />
            ))}
          </div>
        </section>
      ))}
    </div>
  );
};
