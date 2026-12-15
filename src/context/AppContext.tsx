import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from 'react';
import {
  applyThemeModeToDom,
  buildFoldersWithCounts,
  filterQuotesByMood,
  getDeduplicatedCorpus,
  getSimilarVerifiedQuotes,
  loadFavoriteIds,
  loadFolderLinks,
  loadFolders,
  loadPreferences,
  pickDailyQuote,
  saveFavoriteIds,
  saveFolderLinks,
  saveFolders,
  savePreferences,
  searchQuotesRanked,
  type QuoteFolderLinks,
} from '../data/quotesRepository';
import type {
  AppPreferences,
  DeduplicationAuditReport,
  FavoriteFolder,
  FolderWithCount,
  MainCategoryCode,
  MoodCode,
  QuoteEntity,
  ThemeMode,
} from '../types/pakpak';
import { generateUuid, type DesignProject } from '../types/design';

export type AppRoute =
  | { name: 'beranda' }
  | { name: 'kategori'; initialMain?: MainCategoryCode }
  | { name: 'acak' }
  | { name: 'favorit' }
  | { name: 'karya' }
  | { name: 'pengaturan' }
  | { name: 'pencarian' }
  | { name: 'mood'; moodCode: MoodCode }
  | { name: 'detail'; quoteId: string }
  | { name: 'poster'; quoteId?: string }
  | { name: 'kreator'; launchMode?: 'BLANK' | 'PHOTO' | 'PROJECT' | 'POSTER'; projectId?: string; initialPhotoDataUrl?: string; initialPhotoAspect?: number; initialPosterProject?: DesignProject }
  | { name: 'galeri_karya' };

export interface PendingCreatorLaunch {
  mode: 'BLANK' | 'PHOTO' | 'PROJECT' | 'POSTER';
  projectId?: string;
  photoDataUrl?: string;
  photoAspect?: number;
  posterProject?: DesignProject;
  nonce: number;
}

interface AppContextValue {
  route: AppRoute;
  navigate: (next: AppRoute) => void;
  goBack: () => void;
  quotes: QuoteEntity[];
  dedupReport: DeduplicationAuditReport;
  dailyQuote: QuoteEntity | null;
  randomQuote: QuoteEntity | null;
  pickNewRandomQuote: (categoryFilter: MainCategoryCode | null, moodFilter: MoodCode | null) => void;
  favoriteQuotes: QuoteEntity[];
  toggleFavorite: (quoteId: string) => void;
  folders: FolderWithCount[];
  folderLinks: QuoteFolderLinks;
  createFolder: (name: string) => void;
  renameFolder: (folderId: string, newName: string) => void;
  deleteFolder: (folderId: string) => void;
  getFolderIdsForQuote: (quoteId: string) => string[];
  setQuoteFolders: (quoteId: string, folderIds: string[]) => void;
  preferences: AppPreferences;
  setThemeMode: (mode: ThemeMode) => void;
  setDailyNotificationEnabled: (enabled: boolean) => void;
  setDailyNotificationTime: (hour: number, minute: number) => void;
  setShowPosterTopLogo: (show: boolean) => void;
  searchQuotes: (query: string, categoryFilter: MainCategoryCode | null) => QuoteEntity[];
  getMoodQuotes: (moodCode: MoodCode) => QuoteEntity[];
  getSimilarQuotes: (quote: QuoteEntity) => QuoteEntity[];
  getQuoteById: (quoteId: string) => QuoteEntity | undefined;
  copyQuoteText: (quote: QuoteEntity) => Promise<void>;
  shareQuoteText: (quote: QuoteEntity) => Promise<void>;
  showMessage: (msg: string) => void;
  toastMessage: string | null;
  dismissToast: () => void;
  pendingCreatorLaunch: PendingCreatorLaunch | null;
  launchBlankCreator: () => void;
  launchCreatorWithPhoto: (dataUrl: string, aspectRatio: number) => void;
  launchCreatorWithProjectId: (projectId: string) => void;
  launchCreatorWithPosterProject: (project: DesignProject) => void;
  clearCreatorLaunch: () => void;
}

const AppContext = createContext<AppContextValue | null>(null);

export const AppProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { accepted: rawQuotes, report: dedupReport } = useMemo(() => getDeduplicatedCorpus(), []);

  const [favoriteIds, setFavoriteIds] = useState<Set<string>>(() => loadFavoriteIds());
  const [rawFolders, setRawFolders] = useState<FavoriteFolder[]>(() => loadFolders());
  const [folderLinks, setFolderLinks] = useState<QuoteFolderLinks>(() => loadFolderLinks());
  const [preferences, setPreferences] = useState<AppPreferences>(() => loadPreferences());
  const [history, setHistory] = useState<AppRoute[]>([{ name: 'beranda' }]);
  const [toastMessage, setToastMessage] = useState<string | null>(null);
  const [pendingCreatorLaunch, setPendingCreatorLaunch] = useState<PendingCreatorLaunch | null>(null);

  const quotes = useMemo<QuoteEntity[]>(() => {
    return rawQuotes.map((q) => ({
      ...q,
      isFavorite: favoriteIds.has(q.id),
    }));
  }, [rawQuotes, favoriteIds]);

  const dailyQuote = useMemo(() => {
    const res = pickDailyQuote(quotes, preferences);
    if (res.updatedPrefs) {
      savePreferences(res.updatedPrefs);
    }
    return res.quote;
  }, [quotes, preferences]);

  const [randomQuoteId, setRandomQuoteId] = useState<string>(() => {
    const verified = rawQuotes.filter((q) => q.verificationStatus === 'TERVERIFIKASI');
    const pool = verified.length > 0 ? verified : rawQuotes;
    return pool[0]?.id ?? '';
  });

  const randomQuote = useMemo(
    () => quotes.find((q) => q.id === randomQuoteId) ?? quotes[0] ?? null,
    [quotes, randomQuoteId],
  );

  const favoriteQuotes = useMemo(
    () => quotes.filter((q) => favoriteIds.has(q.id)),
    [quotes, favoriteIds],
  );

  const folders = useMemo(
    () => buildFoldersWithCounts(rawFolders, folderLinks, favoriteIds),
    [rawFolders, folderLinks, favoriteIds],
  );

  // Sync theme to document.documentElement
  useEffect(() => {
    applyThemeModeToDom(preferences.themeMode);
    if (preferences.themeMode !== 'SYSTEM' || !window.matchMedia) return;
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    const handler = () => applyThemeModeToDom('SYSTEM');
    mq.addEventListener('change', handler);
    return () => mq.removeEventListener('change', handler);
  }, [preferences.themeMode]);

  // Auto-hide toast
  useEffect(() => {
    if (!toastMessage) return;
    const t = setTimeout(() => setToastMessage(null), 3200);
    return () => clearTimeout(t);
  }, [toastMessage]);

  const showMessage = useCallback((msg: string) => {
    setToastMessage(msg);
  }, []);

  const dismissToast = useCallback(() => setToastMessage(null), []);

  const route = history[history.length - 1] ?? { name: 'beranda' };

  const navigate = useCallback((next: AppRoute) => {
    setHistory((prev) => {
      const top = prev[prev.length - 1];
      if (top && top.name === next.name && next.name === 'beranda') return [{ name: 'beranda' }];
      const topTabs = new Set(['beranda', 'kategori', 'acak', 'favorit', 'karya']);
      if (topTabs.has(next.name)) {
        return [{ name: 'beranda' }, ...(next.name === 'beranda' ? [] : [next])];
      }
      return [...prev.slice(-24), next];
    });
    window.scrollTo({ top: 0, behavior: 'auto' });
  }, []);

  const goBack = useCallback(() => {
    setHistory((prev) => (prev.length > 1 ? prev.slice(0, -1) : [{ name: 'beranda' }]));
  }, []);

  const pickNewRandomQuote = useCallback(
    (categoryFilter: MainCategoryCode | null, moodFilter: MoodCode | null) => {
      let pool = quotes.filter((q) => q.verificationStatus === 'TERVERIFIKASI');
      if (pool.length === 0) pool = quotes;
      if (categoryFilter) pool = pool.filter((q) => q.mainCategory === categoryFilter);
      if (moodFilter) {
        pool = filterQuotesByMood(pool, moodFilter);
      }
      if (pool.length === 0) {
        setRandomQuoteId('__EMPTY__');
        return;
      }
      const candidates = pool.length > 1 ? pool.filter((q) => q.id !== randomQuoteId) : pool;
      const chosen = candidates[Math.floor(Math.random() * candidates.length)] ?? pool[0];
      setRandomQuoteId(chosen.id);
    },
    [quotes, randomQuoteId],
  );

  const toggleFavorite = useCallback(
    (quoteId: string) => {
      setFavoriteIds((prev) => {
        const next = new Set(prev);
        if (next.has(quoteId)) {
          next.delete(quoteId);
          showMessage('Dihapus dari Favorit');
        } else {
          next.add(quoteId);
          showMessage('Disimpan ke Favorit');
        }
        saveFavoriteIds(next);
        return next;
      });
    },
    [showMessage],
  );

  const createFolder = useCallback(
    (name: string) => {
      const trimmed = name.trim().slice(0, 40);
      if (!trimmed) return;
      setRawFolders((prev) => {
        if (prev.some((f) => f.name.toLowerCase() === trimmed.toLowerCase())) {
          showMessage('Nama folder sudah ada.');
          return prev;
        }
        const next = [...prev, { id: generateUuid(), name: trimmed, createdAt: Date.now() }];
        saveFolders(next);
        showMessage(`Folder "${trimmed}" dibuat`);
        return next;
      });
    },
    [showMessage],
  );

  const renameFolder = useCallback(
    (folderId: string, newName: string) => {
      const trimmed = newName.trim().slice(0, 40);
      if (!trimmed) return;
      setRawFolders((prev) => {
        const next = prev.map((f) => (f.id === folderId ? { ...f, name: trimmed } : f));
        saveFolders(next);
        return next;
      });
      showMessage(`Folder diubah menjadi "${trimmed}"`);
    },
    [showMessage],
  );

  const deleteFolder = useCallback(
    (folderId: string) => {
      setRawFolders((prev) => {
        const next = prev.filter((f) => f.id !== folderId);
        saveFolders(next);
        return next;
      });
      setFolderLinks((prev) => {
        const next: QuoteFolderLinks = {};
        for (const [qId, fIds] of Object.entries(prev)) {
          const filtered = fIds.filter((id) => id !== folderId);
          if (filtered.length > 0) next[qId] = filtered;
        }
        saveFolderLinks(next);
        return next;
      });
      showMessage('Folder koleksi dihapus');
    },
    [showMessage],
  );

  const getFolderIdsForQuote = useCallback(
    (quoteId: string) => folderLinks[quoteId] ?? [],
    [folderLinks],
  );

  const setQuoteFolders = useCallback(
    (quoteId: string, folderIds: string[]) => {
      setFolderLinks((prev) => {
        const next = { ...prev };
        if (folderIds.length === 0) delete next[quoteId];
        else next[quoteId] = folderIds;
        saveFolderLinks(next);
        return next;
      });
      if (folderIds.length > 0) {
        setFavoriteIds((prev) => {
          if (prev.has(quoteId)) return prev;
          const next = new Set(prev);
          next.add(quoteId);
          saveFavoriteIds(next);
          return next;
        });
      }
      showMessage('Folder koleksi diperbarui');
    },
    [showMessage],
  );

  const updatePrefs = useCallback((updater: (prev: AppPreferences) => AppPreferences) => {
    setPreferences((prev) => {
      const next = updater(prev);
      savePreferences(next);
      return next;
    });
  }, []);

  const setThemeMode = useCallback(
    (themeMode: ThemeMode) => {
      updatePrefs((p) => ({ ...p, themeMode }));
    },
    [updatePrefs],
  );

  const setDailyNotificationEnabled = useCallback(
    (dailyNotificationEnabled: boolean) => {
      updatePrefs((p) => ({ ...p, dailyNotificationEnabled }));
      showMessage(
        dailyNotificationEnabled
          ? 'Pengingat kutipan harian diaktifkan.'
          : 'Pengingat kutipan harian dimatikan.',
      );
    },
    [updatePrefs, showMessage],
  );

  const setDailyNotificationTime = useCallback(
    (dailyNotificationHour: number, dailyNotificationMinute: number) => {
      updatePrefs((p) => ({ ...p, dailyNotificationHour, dailyNotificationMinute }));
      const hh = String(dailyNotificationHour).padStart(2, '0');
      const mm = String(dailyNotificationMinute).padStart(2, '0');
      showMessage(`Waktu pengingat harian diatur ke ${hh}:${mm}`);
    },
    [updatePrefs, showMessage],
  );

  const setShowPosterTopLogo = useCallback(
    (showPosterTopLogo: boolean) => {
      updatePrefs((p) => ({ ...p, showPosterTopLogo }));
    },
    [updatePrefs],
  );

  const searchQuotes = useCallback(
    (query: string, categoryFilter: MainCategoryCode | null) =>
      searchQuotesRanked(quotes, query, categoryFilter),
    [quotes],
  );

  const getMoodQuotes = useCallback(
    (moodCode: MoodCode) => filterQuotesByMood(quotes, moodCode),
    [quotes],
  );

  const getSimilarQuotes = useCallback(
    (quote: QuoteEntity) => getSimilarVerifiedQuotes(quote, quotes, 4),
    [quotes],
  );

  const getQuoteById = useCallback(
    (quoteId: string) => quotes.find((q) => q.id === quoteId),
    [quotes],
  );

  const copyQuoteText = useCallback(
    async (quote: QuoteEntity) => {
      const formatted = `“${quote.pakpakText}”\n— ${quote.indonesianTranslation}\n\n[QUOTES PAKPAK]`;
      try {
        await navigator.clipboard.writeText(formatted);
        showMessage('Teks Pakpak & terjemahan disalin');
      } catch {
        showMessage('Gagal menyalin ke papan klip');
      }
    },
    [showMessage],
  );

  const shareQuoteText = useCallback(
    async (quote: QuoteEntity) => {
      const formatted = `“${quote.pakpakText}”\n\nArtinya: ${quote.indonesianTranslation}\n\n— Dibagikan dari QUOTES PAKPAK`;
      if (typeof navigator.share === 'function') {
        try {
          await navigator.share({ title: quote.title || 'QUOTES PAKPAK', text: formatted });
          return;
        } catch (err) {
          if (err instanceof DOMException && err.name === 'AbortError') return;
        }
      }
      try {
        await navigator.clipboard.writeText(formatted);
        showMessage('Kutipan disalin untuk dibagikan');
      } catch {
        showMessage('Fitur berbagi tidak tersedia');
      }
    },
    [showMessage],
  );

  const launchBlankCreator = useCallback(() => {
    setPendingCreatorLaunch({ mode: 'BLANK', nonce: Date.now() });
    navigate({ name: 'kreator', launchMode: 'BLANK' });
  }, [navigate]);

  const launchCreatorWithPhoto = useCallback(
    (photoDataUrl: string, photoAspect: number) => {
      setPendingCreatorLaunch({
        mode: 'PHOTO',
        photoDataUrl,
        photoAspect,
        nonce: Date.now(),
      });
      navigate({ name: 'kreator', launchMode: 'PHOTO' });
    },
    [navigate],
  );

  const launchCreatorWithProjectId = useCallback(
    (projectId: string) => {
      setPendingCreatorLaunch({ mode: 'PROJECT', projectId, nonce: Date.now() });
      navigate({ name: 'kreator', launchMode: 'PROJECT', projectId });
    },
    [navigate],
  );

  const launchCreatorWithPosterProject = useCallback(
    (posterProject: DesignProject) => {
      setPendingCreatorLaunch({ mode: 'POSTER', posterProject, nonce: Date.now() });
      navigate({ name: 'kreator', launchMode: 'POSTER' });
    },
    [navigate],
  );

  const clearCreatorLaunch = useCallback(() => setPendingCreatorLaunch(null), []);

  const value: AppContextValue = {
    route,
    navigate,
    goBack,
    quotes,
    dedupReport,
    dailyQuote,
    randomQuote: randomQuoteId === '__EMPTY__' ? null : randomQuote,
    pickNewRandomQuote,
    favoriteQuotes,
    toggleFavorite,
    folders,
    folderLinks,
    createFolder,
    renameFolder,
    deleteFolder,
    getFolderIdsForQuote,
    setQuoteFolders,
    preferences,
    setThemeMode,
    setDailyNotificationEnabled,
    setDailyNotificationTime,
    setShowPosterTopLogo,
    searchQuotes,
    getMoodQuotes,
    getSimilarQuotes,
    getQuoteById,
    copyQuoteText,
    shareQuoteText,
    showMessage,
    toastMessage,
    dismissToast,
    pendingCreatorLaunch,
    launchBlankCreator,
    launchCreatorWithPhoto,
    launchCreatorWithProjectId,
    launchCreatorWithPosterProject,
    clearCreatorLaunch,
  };

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
};

export function useApp(): AppContextValue {
  const ctx = useContext(AppContext);
  if (!ctx) throw new Error('useApp must be used inside AppProvider');
  return ctx;
}
