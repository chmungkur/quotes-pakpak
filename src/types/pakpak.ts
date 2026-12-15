export type MainCategoryCode = 'QUOTES_PAKPAK' | 'UMPAMA_PAKPAK' | 'PANTUN_PAKPAK';

export type SubCategoryCode =
  | 'CINTA_ROMANTIS'
  | 'MOTIVASI'
  | 'BIJAK'
  | 'NASIHAT'
  | 'KEHIDUPAN'
  | 'PERSAHABATAN'
  | 'KELUARGA'
  | 'LUCU_HUMOR'
  | 'SINDIRAN'
  | 'SEDIH_MENYENTUH'
  | 'CAPTION_PAKPAK'
  | 'KATA_KIASAN'
  | 'STORY_PAKPAK'
  | 'RINDU_KAMPUNG'
  | 'SEMANGAT_PERJUANGAN'
  | 'UMPAMA_TRADISIONAL'
  | 'PERUMPAMAAN'
  | 'PERIBAHASA_PEPATAH'
  | 'UNGKAPAN_FILOSOFI'
  | 'PANTUN_NASIHAT'
  | 'PANTUN_ADAT'
  | 'PANTUN_KASIH_RINDU'
  | 'PANTUN_CANDA';

export type MoodCode =
  | 'BAHAGIA'
  | 'SEMANGAT'
  | 'RINDU'
  | 'REFLEKTIF'
  | 'KELUARGA'
  | 'TEGURAN';

export type VerificationStatusCode = 'TERVERIFIKASI' | 'BELUM_TERVERIFIKASI';

export type ThemeMode = 'SYSTEM' | 'LIGHT' | 'DARK';

export interface MainCategoryMeta {
  code: MainCategoryCode;
  displayName: string;
  shortLabel: string;
  description: string;
  defaultSubCategoryCode: SubCategoryCode;
}

export const MAIN_CATEGORIES: MainCategoryMeta[] = [
  {
    code: 'QUOTES_PAKPAK',
    displayName: 'Quotes Pakpak',
    shortLabel: 'Quotes',
    description: 'Ungkapan inspiratif, sapaan, perasaan, caption, dan kisah berbahasa Pakpak.',
    defaultSubCategoryCode: 'BIJAK',
  },
  {
    code: 'UMPAMA_PAKPAK',
    displayName: 'Umpama Pakpak',
    shortLabel: 'Umpama',
    description: 'Umpama, perumpamaan, peribahasa, pepatah, dan filosofi adat tradisional Pakpak.',
    defaultSubCategoryCode: 'UMPAMA_TRADISIONAL',
  },
  {
    code: 'PANTUN_PAKPAK',
    displayName: 'Pantun Pakpak',
    shortLabel: 'Pantun',
    description: 'Pantun berima tradisional Pakpak Dairi berisi nasihat, adat, kasih, rindu kampung, dan canda.',
    defaultSubCategoryCode: 'PANTUN_NASIHAT',
  },
];

export function getMainCategoryMeta(code: string): MainCategoryMeta {
  return MAIN_CATEGORIES.find((c) => c.code === code) ?? MAIN_CATEGORIES[0];
}

export interface SubCategoryMeta {
  code: SubCategoryCode;
  mainCategory: MainCategoryCode;
  displayName: string;
  orderIndex: number;
}

export const SUB_CATEGORIES: SubCategoryMeta[] = [
  { code: 'CINTA_ROMANTIS', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Cinta dan Romantis', orderIndex: 1 },
  { code: 'MOTIVASI', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Motivasi', orderIndex: 2 },
  { code: 'BIJAK', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Bijak', orderIndex: 3 },
  { code: 'NASIHAT', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Nasihat', orderIndex: 4 },
  { code: 'KEHIDUPAN', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Kehidupan', orderIndex: 5 },
  { code: 'PERSAHABATAN', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Persahabatan', orderIndex: 6 },
  { code: 'KELUARGA', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Keluarga', orderIndex: 7 },
  { code: 'LUCU_HUMOR', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Lucu dan Humor', orderIndex: 8 },
  { code: 'SINDIRAN', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Sindiran', orderIndex: 9 },
  { code: 'SEDIH_MENYENTUH', mainCategory: 'QUOTES_PAKPAK', displayName: 'Quotes Sedih dan Menyentuh Hati', orderIndex: 10 },
  { code: 'CAPTION_PAKPAK', mainCategory: 'QUOTES_PAKPAK', displayName: 'Caption Pakpak', orderIndex: 11 },
  { code: 'KATA_KIASAN', mainCategory: 'QUOTES_PAKPAK', displayName: 'Kata-Kata Kiasan Pakpak', orderIndex: 12 },
  { code: 'STORY_PAKPAK', mainCategory: 'QUOTES_PAKPAK', displayName: 'Story Pakpak', orderIndex: 13 },
  { code: 'RINDU_KAMPUNG', mainCategory: 'QUOTES_PAKPAK', displayName: 'Kerinduan Kampung Halaman', orderIndex: 14 },
  { code: 'SEMANGAT_PERJUANGAN', mainCategory: 'QUOTES_PAKPAK', displayName: 'Semangat dan Perjuangan', orderIndex: 15 },
  { code: 'UMPAMA_TRADISIONAL', mainCategory: 'UMPAMA_PAKPAK', displayName: 'Umpama Tradisional Pakpak', orderIndex: 16 },
  { code: 'PERUMPAMAAN', mainCategory: 'UMPAMA_PAKPAK', displayName: 'Perumpamaan Pakpak', orderIndex: 17 },
  { code: 'PERIBAHASA_PEPATAH', mainCategory: 'UMPAMA_PAKPAK', displayName: 'Peribahasa & Pepatah Pakpak', orderIndex: 18 },
  { code: 'UNGKAPAN_FILOSOFI', mainCategory: 'UMPAMA_PAKPAK', displayName: 'Ungkapan Filosofi & Adat', orderIndex: 19 },
  { code: 'PANTUN_NASIHAT', mainCategory: 'PANTUN_PAKPAK', displayName: 'Pantun Nasihat & Budi Pekerti', orderIndex: 20 },
  { code: 'PANTUN_ADAT', mainCategory: 'PANTUN_PAKPAK', displayName: 'Pantun Adat & Kekerabatan', orderIndex: 21 },
  { code: 'PANTUN_KASIH_RINDU', mainCategory: 'PANTUN_PAKPAK', displayName: 'Pantun Kasih & Rindu Kuta', orderIndex: 22 },
  { code: 'PANTUN_CANDA', mainCategory: 'PANTUN_PAKPAK', displayName: 'Pantun Canda & Persahabatan', orderIndex: 23 },
];

export function getSubCategoryMeta(code: string): SubCategoryMeta {
  return SUB_CATEGORIES.find((s) => s.code === code) ?? SUB_CATEGORIES[2];
}

export function getSubCategoriesByMain(mainCategory: MainCategoryCode): SubCategoryMeta[] {
  return SUB_CATEGORIES.filter((s) => s.mainCategory === mainCategory).sort(
    (a, b) => a.orderIndex - b.orderIndex,
  );
}

export interface MoodMeta {
  code: MoodCode;
  displayName: string;
  subtitle: string;
  relatedSubCategories: SubCategoryCode[];
}

export const MOOD_TYPES: MoodMeta[] = [
  {
    code: 'BAHAGIA',
    displayName: 'Bahagia & Bersyukur',
    subtitle: 'Senyum, doa keselamatan, dan rasa syukur',
    relatedSubCategories: ['CAPTION_PAKPAK', 'SEMANGAT_PERJUANGAN', 'PERSAHABATAN', 'PANTUN_ADAT', 'PANTUN_CANDA'],
  },
  {
    code: 'SEMANGAT',
    displayName: 'Butuh Semangat',
    subtitle: 'Etos kerja, ketekunan, dan daya juang',
    relatedSubCategories: ['SEMANGAT_PERJUANGAN', 'MOTIVASI', 'UMPAMA_TRADISIONAL', 'KATA_KIASAN', 'PANTUN_NASIHAT'],
  },
  {
    code: 'RINDU',
    displayName: 'Sedih & Rindu',
    subtitle: 'Rindu kampung halaman (kuta) dan curahan hati',
    relatedSubCategories: ['SEDIH_MENYENTUH', 'RINDU_KAMPUNG', 'STORY_PAKPAK', 'PANTUN_KASIH_RINDU'],
  },
  {
    code: 'REFLEKTIF',
    displayName: 'Tenang & Reflektif',
    subtitle: 'Filosofi hidup, kebijaksanaan, dan budi pekerti',
    relatedSubCategories: ['BIJAK', 'NASIHAT', 'KEHIDUPAN', 'UNGKAPAN_FILOSOFI', 'PERIBAHASA_PEPATAH', 'PANTUN_NASIHAT', 'PANTUN_ADAT'],
  },
  {
    code: 'KELUARGA',
    displayName: 'Kasih & Keluarga',
    subtitle: 'Doa orang tua, kasih sayang, dan cinta tulus',
    relatedSubCategories: ['KELUARGA', 'CINTA_ROMANTIS', 'UMPAMA_TRADISIONAL', 'PANTUN_KASIH_RINDU', 'PANTUN_ADAT'],
  },
  {
    code: 'TEGURAN',
    displayName: 'Canda & Teguran Halus',
    subtitle: 'Humor segar dan perumpamaan penyadar sikap',
    relatedSubCategories: ['LUCU_HUMOR', 'SINDIRAN', 'PERUMPAMAAN', 'PANTUN_CANDA'],
  },
];

export function getMoodMeta(code: string): MoodMeta {
  return MOOD_TYPES.find((m) => m.code === code) ?? MOOD_TYPES[3];
}

export interface QuoteEntity {
  id: string;
  mainCategory: MainCategoryCode;
  subCategory: SubCategoryCode;
  title: string;
  pakpakText: string;
  indonesianTranslation: string;
  meaningExplanation: string;
  keywords: string;
  moodTags: string;
  verificationStatus: VerificationStatusCode;
  collectedDate: string;
  normalizedKey: string;
  isFavorite: boolean;
}

export interface FavoriteFolder {
  id: string;
  name: string;
  createdAt: number;
}

export interface FolderWithCount {
  folder: FavoriteFolder;
  itemCount: number;
}

export interface AppPreferences {
  dailyNotificationEnabled: boolean;
  dailyNotificationHour: number;
  dailyNotificationMinute: number;
  dailyQuoteDate: string;
  dailyQuoteId: string;
  showPosterTopLogo: boolean;
  themeMode: ThemeMode;
}

export type DuplicationStatus =
  | { type: 'UNIQUE' }
  | { type: 'EXACT_DUPLICATE'; matchedQuoteId: string; reason: string }
  | { type: 'NEAR_TEXT_DUPLICATE'; matchedQuoteId: string; similarity: number; reason: string }
  | { type: 'SIMILAR_MEANING_WARNING'; matchedQuoteId: string; similarity: number; reason: string };

export interface SimilarMeaningWarning {
  matchedQuoteId: string;
  similarity: number;
  reason: string;
}

export interface DeduplicationAuditReport {
  totalInput: number;
  acceptedCount: number;
  rejectedExactCount: number;
  rejectedNearTextCount: number;
  meaningWarnings: SimilarMeaningWarning[];
}
