import seedRaw from './seedCorpus.json';
import {
  getMainCategoryMeta,
  getMoodMeta,
  getSubCategoryMeta,
  type AppPreferences,
  type DeduplicationAuditReport,
  type FavoriteFolder,
  type FolderWithCount,
  type MainCategoryCode,
  type MoodCode,
  type QuoteEntity,
  type ThemeMode,
} from '../types/pakpak';
import { deduplicateBatch } from '../utils/deduplicator';

const PREFS_KEY = 'quotes_pakpak_prefs_v1';
const FAVORITES_KEY = 'quotes_pakpak_favorites_v1';
const FOLDERS_KEY = 'quotes_pakpak_folders_v1';
const FOLDER_LINKS_KEY = 'quotes_pakpak_folder_links_v1';

let cachedDeduplicated: { accepted: QuoteEntity[]; report: DeduplicationAuditReport } | null = null;

export function getDeduplicatedCorpus(): { accepted: QuoteEntity[]; report: DeduplicationAuditReport } {
  if (!cachedDeduplicated) {
    cachedDeduplicated = deduplicateBatch(seedRaw as QuoteEntity[]);
  }
  return cachedDeduplicated;
}

export function getTodayDateKey(): string {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, '0');
  const d = String(now.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function hashStringJava(str: string): number {
  let h = 0;
  for (let i = 0; i < str.length; i++) {
    h = (Math.imul(31, h) + str.charCodeAt(i)) | 0;
  }
  return h;
}

export function loadPreferences(): AppPreferences {
  const defaults: AppPreferences = {
    dailyNotificationEnabled: false,
    dailyNotificationHour: 7,
    dailyNotificationMinute: 0,
    dailyQuoteDate: '',
    dailyQuoteId: '',
    showPosterTopLogo: true,
    themeMode: 'SYSTEM',
  };
  try {
    const raw = localStorage.getItem(PREFS_KEY);
    if (!raw) return defaults;
    const parsed = JSON.parse(raw) as Partial<AppPreferences>;
    return {
      dailyNotificationEnabled: Boolean(parsed.dailyNotificationEnabled ?? defaults.dailyNotificationEnabled),
      dailyNotificationHour:
        typeof parsed.dailyNotificationHour === 'number'
          ? Math.max(0, Math.min(23, parsed.dailyNotificationHour))
          : defaults.dailyNotificationHour,
      dailyNotificationMinute:
        typeof parsed.dailyNotificationMinute === 'number'
          ? Math.max(0, Math.min(59, parsed.dailyNotificationMinute))
          : defaults.dailyNotificationMinute,
      dailyQuoteDate: typeof parsed.dailyQuoteDate === 'string' ? parsed.dailyQuoteDate : '',
      dailyQuoteId: typeof parsed.dailyQuoteId === 'string' ? parsed.dailyQuoteId : '',
      showPosterTopLogo: typeof parsed.showPosterTopLogo === 'boolean' ? parsed.showPosterTopLogo : true,
      themeMode:
        parsed.themeMode === 'LIGHT' || parsed.themeMode === 'DARK' || parsed.themeMode === 'SYSTEM'
          ? parsed.themeMode
          : 'SYSTEM',
    };
  } catch {
    return defaults;
  }
}

export function savePreferences(prefs: AppPreferences): void {
  try {
    localStorage.setItem(PREFS_KEY, JSON.stringify(prefs));
  } catch {
    // ignore storage errors
  }
}

export function loadFavoriteIds(): Set<string> {
  try {
    const raw = localStorage.getItem(FAVORITES_KEY);
    if (!raw) return new Set();
    const arr = JSON.parse(raw);
    return Array.isArray(arr) ? new Set(arr.filter((x) => typeof x === 'string')) : new Set();
  } catch {
    return new Set();
  }
}

export function saveFavoriteIds(ids: Set<string>): void {
  try {
    localStorage.setItem(FAVORITES_KEY, JSON.stringify([...ids]));
  } catch {
    // ignore
  }
}

export function loadFolders(): FavoriteFolder[] {
  try {
    const raw = localStorage.getItem(FOLDERS_KEY);
    if (!raw) return [];
    const arr = JSON.parse(raw);
    if (!Array.isArray(arr)) return [];
    return arr.filter(
      (f): f is FavoriteFolder =>
        Boolean(f) && typeof f.id === 'string' && typeof f.name === 'string' && typeof f.createdAt === 'number',
    );
  } catch {
    return [];
  }
}

export function saveFolders(folders: FavoriteFolder[]): void {
  try {
    localStorage.setItem(FOLDERS_KEY, JSON.stringify(folders));
  } catch {
    // ignore
  }
}

// Map: quoteId -> folderId[]
export type QuoteFolderLinks = Record<string, string[]>;

export function loadFolderLinks(): QuoteFolderLinks {
  try {
    const raw = localStorage.getItem(FOLDER_LINKS_KEY);
    if (!raw) return {};
    const parsed = JSON.parse(raw);
    if (!parsed || typeof parsed !== 'object') return {};
    const clean: QuoteFolderLinks = {};
    for (const [k, v] of Object.entries(parsed)) {
      if (Array.isArray(v)) {
        clean[k] = v.filter((id): id is string => typeof id === 'string');
      }
    }
    return clean;
  } catch {
    return {};
  }
}

export function saveFolderLinks(links: QuoteFolderLinks): void {
  try {
    localStorage.setItem(FOLDER_LINKS_KEY, JSON.stringify(links));
  } catch {
    // ignore
  }
}

export function buildFoldersWithCounts(
  folders: FavoriteFolder[],
  links: QuoteFolderLinks,
  favoriteIds: Set<string>,
): FolderWithCount[] {
  const counts = new Map<string, number>();
  for (const [quoteId, fIds] of Object.entries(links)) {
    if (!favoriteIds.has(quoteId)) continue;
    for (const fid of fIds) {
      counts.set(fid, (counts.get(fid) ?? 0) + 1);
    }
  }
  return folders.map((folder) => ({
    folder,
    itemCount: counts.get(folder.id) ?? 0,
  }));
}

export function pickDailyQuote(
  quotes: QuoteEntity[],
  prefs: AppPreferences,
): { quote: QuoteEntity | null; updatedPrefs?: AppPreferences } {
  const verified = quotes.filter((q) => q.verificationStatus === 'TERVERIFIKASI');
  const pool = verified.length > 0 ? verified : quotes;
  if (pool.length === 0) return { quote: null };

  const today = getTodayDateKey();
  if (prefs.dailyQuoteDate === today && prefs.dailyQuoteId) {
    const existing = pool.find((q) => q.id === prefs.dailyQuoteId);
    if (existing) return { quote: existing };
  }

  const idx = Math.abs(hashStringJava(today)) % pool.length;
  const chosen = pool[idx];
  return {
    quote: chosen,
    updatedPrefs: {
      ...prefs,
      dailyQuoteDate: today,
      dailyQuoteId: chosen.id,
    },
  };
}

export function searchQuotesRanked(
  quotes: QuoteEntity[],
  query: string,
  categoryFilter: MainCategoryCode | null,
): QuoteEntity[] {
  const scoped = categoryFilter ? quotes.filter((q) => q.mainCategory === categoryFilter) : quotes;
  const trimmed = query.trim().toLowerCase();
  if (!trimmed) return scoped;
  const tokens = trimmed.split(/\s+/).filter(Boolean);

  const scored: { item: QuoteEntity; score: number }[] = [];
  for (const q of scoped) {
    const pakpak = q.pakpakText.toLowerCase();
    const indo = q.indonesianTranslation.toLowerCase();
    const title = q.title.toLowerCase();
    const keywords = q.keywords.toLowerCase();
    const mainName = getMainCategoryMeta(q.mainCategory).displayName.toLowerCase();
    const subName = getSubCategoryMeta(q.subCategory).displayName.toLowerCase();
    const meaning = q.meaningExplanation.toLowerCase();

    let matchesAll = true;
    let score = 0;

    for (const token of tokens) {
      let tokenHit = false;
      if (pakpak.includes(token)) {
        score += 5;
        tokenHit = true;
      }
      if (indo.includes(token)) {
        score += 4;
        tokenHit = true;
      }
      if (title.includes(token) || keywords.includes(token)) {
        score += 3;
        tokenHit = true;
      }
      if (mainName.includes(token) || subName.includes(token)) {
        score += 2;
        tokenHit = true;
      }
      if (meaning.includes(token)) {
        score += 1;
        tokenHit = true;
      }
      if (!tokenHit) {
        matchesAll = false;
        break;
      }
    }

    if (matchesAll && score > 0) {
      scored.push({ item: q, score });
    }
  }

  scored.sort((a, b) => b.score - a.score);
  return scored.map((s) => s.item);
}

export function filterQuotesByMood(quotes: QuoteEntity[], moodCode: MoodCode): QuoteEntity[] {
  const mood = getMoodMeta(moodCode);
  const related = new Set<string>(mood.relatedSubCategories);
  return quotes.filter(
    (q) => q.moodTags.includes(moodCode) || related.has(q.subCategory),
  );
}

export function getSimilarVerifiedQuotes(
  target: QuoteEntity,
  allQuotes: QuoteEntity[],
  limit = 4,
): QuoteEntity[] {
  const targetTokens = new Set(
    `${target.keywords} ${target.indonesianTranslation}`
      .toLowerCase()
      .split(/[\s,;.\n]+/)
      .filter((t) => t.length > 2),
  );

  const scored: { item: QuoteEntity; score: number }[] = [];
  for (const candidate of allQuotes) {
    if (candidate.id === target.id || candidate.verificationStatus !== 'TERVERIFIKASI') continue;
    let score = 0;
    if (candidate.subCategory === target.subCategory) score += 6;
    if (candidate.mainCategory === target.mainCategory) score += 3;

    const candMoods = candidate.moodTags.split(',');
    const targetMoods = target.moodTags.split(',');
    for (const m of candMoods) {
      if (m && targetMoods.includes(m)) score += 2;
    }

    const candTokens = new Set(
      `${candidate.keywords} ${candidate.indonesianTranslation}`
        .toLowerCase()
        .split(/[\s,;.\n]+/)
        .filter((t) => t.length > 2),
    );
    let overlap = 0;
    for (const t of targetTokens) {
      if (candTokens.has(t)) overlap++;
    }
    score += overlap;
    if (score > 0) scored.push({ item: candidate, score });
  }

  scored.sort((a, b) => b.score - a.score);
  return scored.slice(0, limit).map((s) => s.item);
}

export function applyThemeModeToDom(themeMode: ThemeMode): void {
  const root = document.documentElement;
  const prefersDark =
    typeof window !== 'undefined' &&
    window.matchMedia &&
    window.matchMedia('(prefers-color-scheme: dark)').matches;
  const shouldBeDark = themeMode === 'DARK' || (themeMode === 'SYSTEM' && prefersDark);
  if (shouldBeDark) {
    root.classList.add('dark');
  } else {
    root.classList.remove('dark');
  }
}
