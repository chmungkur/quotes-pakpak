import React, { useEffect, useMemo, useState } from 'react';
import {
  Copy,
  Edit3,
  FolderOpen,
  FolderPlus,
  Heart,
  Image as ImageIcon,
  Share2,
  Shuffle,
  Trash2,
  X,
} from 'lucide-react';
import { PakpakOlesBorder } from '../components/PakpakOrnaments';
import { QuoteCard, VerificationBadge } from '../components/QuoteComponents';
import { useApp } from '../context/AppContext';
import {
  getMainCategoryMeta,
  getSubCategoryMeta,
  MAIN_CATEGORIES,
  MOOD_TYPES,
  type MainCategoryCode,
  type MoodCode,
} from '../types/pakpak';

export const RandomQuoteScreen: React.FC = () => {
  const {
    randomQuote,
    pickNewRandomQuote,
    navigate,
    toggleFavorite,
    copyQuoteText,
    shareQuoteText,
  } = useApp();

  const [catFilter, setCatFilter] = useState<MainCategoryCode | null>(null);
  const [moodFilter, setMoodFilter] = useState<MoodCode | null>(null);

  const handleCatChange = (next: MainCategoryCode | null) => {
    setCatFilter(next);
    pickNewRandomQuote(next, moodFilter);
  };

  const handleMoodChange = (next: MoodCode | null) => {
    setMoodFilter(next);
    pickNewRandomQuote(catFilter, next);
  };

  const handleResetFilters = () => {
    setCatFilter(null);
    setMoodFilter(null);
    pickNewRandomQuote(null, null);
  };

  return (
    <div className="max-w-2xl mx-auto space-y-5 pb-8">
      <div className="space-y-1">
        <h1 className="text-2xl font-bold text-[#1C1714] dark:text-[#F7F2EA]">Kutipan Acak</h1>
        <p className="text-sm text-[#685B52] dark:text-[#B8ACA2]">
          Temukan inspirasi spontan berdasarkan kategori atau suasana hati.
        </p>
      </div>

      {/* Category Chips */}
      <div className="space-y-2">
        <span className="text-xs font-bold uppercase tracking-wider text-[#685B52] dark:text-[#B8ACA2]">
          Filter Kategori
        </span>
        <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
          <button
            type="button"
            onClick={() => handleCatChange(null)}
            className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border transition ${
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
              onClick={() => handleCatChange(c.code)}
              className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border transition ${
                catFilter === c.code
                  ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
                  : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
              }`}
            >
              {c.shortLabel}
            </button>
          ))}
        </div>
      </div>

      {/* Mood Chips */}
      <div className="space-y-2">
        <span className="text-xs font-bold uppercase tracking-wider text-[#685B52] dark:text-[#B8ACA2]">
          Filter Suasana Hati
        </span>
        <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
          <button
            type="button"
            onClick={() => handleMoodChange(null)}
            className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border transition ${
              moodFilter === null
                ? 'bg-[#1C1714] text-[#FAF6EE] border-[#1C1714] dark:bg-[#E3BE4B] dark:text-[#14110F] dark:border-[#E3BE4B]'
                : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
            }`}
          >
            Semua Mood
          </button>
          {MOOD_TYPES.map((m) => (
            <button
              key={m.code}
              type="button"
              onClick={() => handleMoodChange(m.code)}
              className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border transition ${
                moodFilter === m.code
                  ? 'bg-[#1C1714] text-[#FAF6EE] border-[#1C1714] dark:bg-[#E3BE4B] dark:text-[#14110F] dark:border-[#E3BE4B]'
                  : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
              }`}
            >
              {m.displayName}
            </button>
          ))}
        </div>
      </div>

      {/* Animated Quote Card */}
      {randomQuote ? (
        <div
          key={randomQuote.id}
          onClick={() => navigate({ name: 'detail', quoteId: randomQuote.id })}
          className="cursor-pointer rounded-3xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden shadow-sm transition-all"
        >
          <PakpakOlesBorder height={6} />
          <div className="p-5 sm:p-7 space-y-4">
            <div className="flex items-center justify-between gap-2">
              <div className="text-xs font-semibold text-[#9E1B1E] dark:text-[#E3BE4B] truncate">
                {getMainCategoryMeta(randomQuote.mainCategory).shortLabel} •{' '}
                {getSubCategoryMeta(randomQuote.subCategory).displayName}
              </div>
              <VerificationBadge status={randomQuote.verificationStatus} />
            </div>

            {randomQuote.title && (
              <div className="text-sm font-semibold text-[#685B52] dark:text-[#B8ACA2]">
                {randomQuote.title}
              </div>
            )}

            <div className="max-h-64 overflow-y-auto pr-1 space-y-3">
              <blockquote className="font-pakpak-quote text-xl sm:text-2xl font-medium text-[#1C1714] dark:text-[#F7F2EA] leading-relaxed whitespace-pre-line">
                “{randomQuote.pakpakText}”
              </blockquote>
              {randomQuote.indonesianTranslation && (
                <p className="text-sm sm:text-base text-[#685B52] dark:text-[#B8ACA2] leading-relaxed whitespace-pre-line border-t border-[#DCD1C2]/60 dark:border-[#3F352E]/60 pt-3">
                  {randomQuote.indonesianTranslation}
                </p>
              )}
            </div>

            <div
              className="flex flex-wrap items-center justify-between gap-2 pt-2 border-t border-[#DCD1C2]/60 dark:border-[#3F352E]/60"
              onClick={(e) => e.stopPropagation()}
            >
              <div className="flex items-center gap-1.5">
                <button
                  type="button"
                  onClick={() => toggleFavorite(randomQuote.id)}
                  aria-label="Favoritkan"
                  className={`min-h-[42px] min-w-[42px] inline-flex items-center justify-center rounded-xl transition ${
                    randomQuote.isFavorite
                      ? 'bg-[#FDE8E8] text-[#9E1B1E] dark:bg-[#5A1114]/60 dark:text-[#D3383B]'
                      : 'text-[#685B52] dark:text-[#B8ACA2] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]'
                  }`}
                >
                  <Heart className={`w-4 h-4 ${randomQuote.isFavorite ? 'fill-current' : ''}`} />
                </button>
                <button
                  type="button"
                  onClick={() => copyQuoteText(randomQuote)}
                  aria-label="Salin"
                  className="min-h-[42px] min-w-[42px] inline-flex items-center justify-center rounded-xl text-[#685B52] dark:text-[#B8ACA2] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
                >
                  <Copy className="w-4 h-4" />
                </button>
                <button
                  type="button"
                  onClick={() => shareQuoteText(randomQuote)}
                  aria-label="Bagikan"
                  className="min-h-[42px] min-w-[42px] inline-flex items-center justify-center rounded-xl text-[#685B52] dark:text-[#B8ACA2] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
                >
                  <Share2 className="w-4 h-4" />
                </button>
              </div>
              <button
                type="button"
                onClick={() => navigate({ name: 'poster', quoteId: randomQuote.id })}
                className="min-h-[42px] inline-flex items-center gap-1.5 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] px-4 py-2 text-xs font-bold"
              >
                <ImageIcon className="w-4 h-4" />
                Buat Poster
              </button>
            </div>
          </div>
        </div>
      ) : (
        <div className="rounded-3xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-8 text-center space-y-3">
          <p className="text-sm font-medium text-[#685B52] dark:text-[#B8ACA2]">
            Tidak ada kutipan yang cocok dengan kombinasi filter saat ini.
          </p>
          <button
            type="button"
            onClick={handleResetFilters}
            className="min-h-[42px] rounded-xl bg-[#9E1B1E] text-white px-4 py-2 text-xs font-bold"
          >
            Reset Filter
          </button>
        </div>
      )}

      {/* Primary Randomize Button */}
      <button
        type="button"
        onClick={() => pickNewRandomQuote(catFilter, moodFilter)}
        className="w-full min-h-[52px] inline-flex items-center justify-center gap-2.5 rounded-2xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white text-sm font-bold shadow-sm hover:brightness-110 transition"
      >
        <Shuffle className="w-4 h-4" />
        Ambil Ungkapan Acak Lainnya
      </button>
    </div>
  );
};

export const FavoritesScreen: React.FC = () => {
  const {
    favoriteQuotes,
    folders,
    folderLinks,
    createFolder,
    renameFolder,
    deleteFolder,
    toggleFavorite,
    copyQuoteText,
    shareQuoteText,
    navigate,
  } = useApp();

  const [selectedFolderId, setSelectedFolderId] = useState<string | null>(null);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [newFolderName, setNewFolderName] = useState('');
  const [renamingFolderId, setRenamingFolderId] = useState<string | null>(null);
  const [renameText, setRenameText] = useState('');
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);

  useEffect(() => {
    if (selectedFolderId && !folders.some((f) => f.folder.id === selectedFolderId)) {
      setSelectedFolderId(null);
    }
  }, [folders, selectedFolderId]);

  const activeFolderMeta = useMemo(
    () => folders.find((f) => f.folder.id === selectedFolderId)?.folder ?? null,
    [folders, selectedFolderId],
  );

  const visibleQuotes = useMemo(() => {
    if (!selectedFolderId) return favoriteQuotes;
    return favoriteQuotes.filter((q) => (folderLinks[q.id] ?? []).includes(selectedFolderId));
  }, [favoriteQuotes, folderLinks, selectedFolderId]);

  return (
    <div className="space-y-5 pb-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-[#1C1714] dark:text-[#F7F2EA]">
            Favorit &amp; Folder Koleksi
          </h1>
          <p className="text-sm text-[#685B52] dark:text-[#B8ACA2]">
            Kelompokkan kutipan kesukaan Anda ke dalam folder pribadi luring.
          </p>
        </div>

        <button
          type="button"
          onClick={() => {
            setNewFolderName('');
            setShowCreateModal(true);
          }}
          className="min-h-[42px] inline-flex items-center gap-2 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] px-4 py-2 text-xs font-bold hover:brightness-95"
        >
          <FolderPlus className="w-4 h-4" />
          Folder Baru
        </button>
      </div>

      {/* Folder Filter Chips */}
      <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
        <button
          type="button"
          onClick={() => setSelectedFolderId(null)}
          className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border transition tabular-nums ${
            selectedFolderId === null
              ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
              : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
          }`}
        >
          Semua ({favoriteQuotes.length})
        </button>
        {folders.map(({ folder, itemCount }) => (
          <button
            key={folder.id}
            type="button"
            onClick={() => setSelectedFolderId(folder.id)}
            className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-xl text-xs font-semibold border transition tabular-nums ${
              selectedFolderId === folder.id
                ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
                : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
            }`}
          >
            {folder.name} ({itemCount})
          </button>
        ))}
      </div>

      {/* Rename / Delete Folder Bar */}
      {activeFolderMeta && (
        <div className="rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] px-4 py-3 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2 min-w-0">
            <FolderOpen className="w-4 h-4 text-[#9E1B1E] dark:text-[#E3BE4B] shrink-0" />
            <span className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA] truncate">
              Folder: {activeFolderMeta.name}
            </span>
          </div>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => {
                setRenamingFolderId(activeFolderMeta.id);
                setRenameText(activeFolderMeta.name);
              }}
              className="inline-flex items-center gap-1 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] px-3 py-1.5 text-xs font-semibold text-[#1C1714] dark:text-[#F7F2EA]"
            >
              <Edit3 className="w-3.5 h-3.5" />
              Ubah Nama
            </button>
            <button
              type="button"
              onClick={() => setConfirmDeleteId(activeFolderMeta.id)}
              className="inline-flex items-center gap-1 rounded-xl border border-[#BA1A1A]/40 px-3 py-1.5 text-xs font-semibold text-[#BA1A1A] dark:text-[#F28B82]"
            >
              <Trash2 className="w-3.5 h-3.5" />
              Hapus Folder
            </button>
          </div>
        </div>
      )}

      {/* Favorites List / Empty State */}
      {visibleQuotes.length === 0 ? (
        <div className="rounded-3xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-8 text-center space-y-3">
          <Heart className="w-8 h-8 mx-auto text-[#9E1B1E]/50 dark:text-[#E3BE4B]/50" />
          <h2 className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
            {selectedFolderId ? 'Folder Ini Masih Kosong' : 'Belum Ada Kutipan Favorit'}
          </h2>
          <p className="text-xs sm:text-sm text-[#685B52] dark:text-[#B8ACA2] max-w-md mx-auto">
            {selectedFolderId
              ? 'Buka detail kutipan lalu ketuk ikon folder untuk menambahkan kutipan ke folder ini.'
              : 'Ketuk ikon hati pada kartu Quotes, Umpama, atau Pantun Pakpak untuk menyimpannya di sini.'}
          </p>
          <button
            type="button"
            onClick={() => navigate({ name: 'kategori' })}
            className="min-h-[42px] rounded-xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white px-5 py-2 text-xs font-bold"
          >
            Jelajahi Koleksi
          </button>
        </div>
      ) : (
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
      )}

      {/* Create Folder Modal */}
      {showCreateModal && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setShowCreateModal(false)}
        >
          <div
            className="w-full max-w-sm rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between">
              <h3 className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Buat Folder Koleksi Baru
              </h3>
              <button type="button" onClick={() => setShowCreateModal(false)} className="p-1">
                <X className="w-4 h-4" />
              </button>
            </div>
            <input
              type="text"
              autoFocus
              value={newFolderName}
              onChange={(e) => setNewFolderName(e.target.value)}
              placeholder="Contoh: Nasihat Keluarga, Story WA..."
              className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2.5 text-sm"
            />
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowCreateModal(false)}
                className="px-4 py-2 rounded-xl text-xs font-semibold text-[#685B52] dark:text-[#B8ACA2]"
              >
                Batal
              </button>
              <button
                type="button"
                disabled={!newFolderName.trim()}
                onClick={() => {
                  createFolder(newFolderName);
                  setShowCreateModal(false);
                }}
                className="px-4 py-2 rounded-xl bg-[#9E1B1E] text-white text-xs font-bold disabled:opacity-50"
              >
                Buat Folder
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Rename Folder Modal */}
      {renamingFolderId && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setRenamingFolderId(null)}
        >
          <div
            className="w-full max-w-sm rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Ubah Nama Folder
            </h3>
            <input
              type="text"
              autoFocus
              value={renameText}
              onChange={(e) => setRenameText(e.target.value)}
              className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2.5 text-sm"
            />
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setRenamingFolderId(null)}
                className="px-4 py-2 rounded-xl text-xs font-semibold text-[#685B52] dark:text-[#B8ACA2]"
              >
                Batal
              </button>
              <button
                type="button"
                disabled={!renameText.trim()}
                onClick={() => {
                  renameFolder(renamingFolderId, renameText);
                  setRenamingFolderId(null);
                }}
                className="px-4 py-2 rounded-xl bg-[#9E1B1E] text-white text-xs font-bold disabled:opacity-50"
              >
                Simpan
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Delete Folder Confirmation Modal */}
      {confirmDeleteId && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setConfirmDeleteId(null)}
        >
          <div
            className="w-full max-w-sm rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-5 space-y-4 shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="text-base font-bold text-[#1C1714] dark:text-[#F7F2EA]">
              Hapus Folder Koleksi?
            </h3>
            <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
              Kutipan di dalamnya tetap aman di daftar Favorit utama Anda. Hanya folder pengelompokan yang dihapus.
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
                onClick={() => {
                  deleteFolder(confirmDeleteId);
                  setConfirmDeleteId(null);
                  setSelectedFolderId(null);
                }}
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
