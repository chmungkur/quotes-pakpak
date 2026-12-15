export type CanvasRatioId = 'RATIO_1_1' | 'RATIO_4_5' | 'RATIO_9_16' | 'RATIO_16_9';

export interface CanvasRatioMeta {
  id: CanvasRatioId;
  label: string;
  shortLabel: string;
  widthPx: number;
  heightPx: number;
  aspectRatio: number;
}

export const CANVAS_RATIOS: CanvasRatioMeta[] = [
  { id: 'RATIO_1_1', label: 'Persegi 1:1', shortLabel: '1:1', widthPx: 1080, heightPx: 1080, aspectRatio: 1 },
  { id: 'RATIO_4_5', label: 'Potret 4:5', shortLabel: '4:5', widthPx: 1080, heightPx: 1350, aspectRatio: 1080 / 1350 },
  { id: 'RATIO_9_16', label: 'Story 9:16', shortLabel: '9:16', widthPx: 1080, heightPx: 1920, aspectRatio: 1080 / 1920 },
  { id: 'RATIO_16_9', label: 'Lanskap 16:9', shortLabel: '16:9', widthPx: 1920, heightPx: 1080, aspectRatio: 1920 / 1080 },
];

export function getCanvasRatioMeta(id: CanvasRatioId): CanvasRatioMeta {
  return CANVAS_RATIOS.find((r) => r.id === id) ?? CANVAS_RATIOS[0];
}

export type ExportResolutionId = 'STANDARD' | 'HIGH' | 'ULTRA';

export interface ExportResolutionMeta {
  id: ExportResolutionId;
  label: string;
  scaleMultiplier: number;
}

export const EXPORT_RESOLUTIONS: ExportResolutionMeta[] = [
  { id: 'STANDARD', label: 'Standar', scaleMultiplier: 1.0 },
  { id: 'HIGH', label: 'Tinggi', scaleMultiplier: 1.5 },
  { id: 'ULTRA', label: 'Ultra', scaleMultiplier: 2.0 },
];

export type ExportFormatId = 'PNG' | 'JPG';

export const EXPORT_FORMATS: { id: ExportFormatId; label: string; extension: string; mimeType: string }[] = [
  { id: 'PNG', label: 'PNG (HD Tajam)', extension: 'png', mimeType: 'image/png' },
  { id: 'JPG', label: 'JPG (Hemat Ruang)', extension: 'jpg', mimeType: 'image/jpeg' },
];

export type ProjectStatus = 'DRAFT' | 'COMPLETED';

export type FontStyleGroup =
  | 'MODERN'
  | 'MINIMALIS'
  | 'ELEGAN'
  | 'KLASIK'
  | 'FORMAL'
  | 'ROMANTIS'
  | 'DEKORATIF'
  | 'KALIGRAFI';

export const FONT_STYLE_GROUPS: { id: FontStyleGroup; label: string }[] = [
  { id: 'MODERN', label: 'Modern' },
  { id: 'MINIMALIS', label: 'Minimalis' },
  { id: 'ELEGAN', label: 'Elegan' },
  { id: 'KLASIK', label: 'Klasik' },
  { id: 'FORMAL', label: 'Formal' },
  { id: 'ROMANTIS', label: 'Romantis' },
  { id: 'DEKORATIF', label: 'Dekoratif' },
  { id: 'KALIGRAFI', label: 'Kaligrafi' },
];

export type CreatorFontId =
  | 'JAKARTA'
  | 'MONTSERRAT'
  | 'INTER'
  | 'PLAYFAIR'
  | 'CORMORANT'
  | 'LORA'
  | 'MERRIWEATHER'
  | 'CINZEL'
  | 'EB_GARAMOND'
  | 'GREAT_VIBES'
  | 'ABRIL_FATFACE'
  | 'DANCING_SCRIPT';

export interface CreatorFontMeta {
  id: CreatorFontId;
  label: string;
  cssFamily: string;
  styleGroup: FontStyleGroup;
}

export const CREATOR_FONTS: CreatorFontMeta[] = [
  { id: 'JAKARTA', label: 'Plus Jakarta', cssFamily: '"Plus Jakarta Sans", sans-serif', styleGroup: 'MODERN' },
  { id: 'MONTSERRAT', label: 'Montserrat', cssFamily: '"Montserrat", sans-serif', styleGroup: 'MODERN' },
  { id: 'INTER', label: 'Inter', cssFamily: '"Inter", sans-serif', styleGroup: 'MINIMALIS' },
  { id: 'PLAYFAIR', label: 'Playfair', cssFamily: '"Playfair Display", serif', styleGroup: 'ELEGAN' },
  { id: 'CORMORANT', label: 'Cormorant', cssFamily: '"Cormorant Garamond", serif', styleGroup: 'ELEGAN' },
  { id: 'LORA', label: 'Lora', cssFamily: '"Lora", serif', styleGroup: 'KLASIK' },
  { id: 'MERRIWEATHER', label: 'Merriweather', cssFamily: '"Merriweather", serif', styleGroup: 'KLASIK' },
  { id: 'CINZEL', label: 'Cinzel', cssFamily: '"Cinzel", serif', styleGroup: 'FORMAL' },
  { id: 'EB_GARAMOND', label: 'EB Garamond', cssFamily: '"EB Garamond", serif', styleGroup: 'FORMAL' },
  { id: 'GREAT_VIBES', label: 'Great Vibes', cssFamily: '"Great Vibes", cursive', styleGroup: 'ROMANTIS' },
  { id: 'ABRIL_FATFACE', label: 'Abril Fatface', cssFamily: '"Abril Fatface", serif', styleGroup: 'DEKORATIF' },
  { id: 'DANCING_SCRIPT', label: 'Dancing Script', cssFamily: '"Dancing Script", cursive', styleGroup: 'KALIGRAFI' },
];

export function getCreatorFontMeta(id: CreatorFontId): CreatorFontMeta {
  return CREATOR_FONTS.find((f) => f.id === id) ?? CREATOR_FONTS[3];
}

export type CreatorTextAlign = 'LEFT' | 'CENTER' | 'RIGHT';
export type CreatorPhotoFilter = 'NONE' | 'WARM' | 'COOL' | 'BW' | 'SEPIA' | 'VIVID';
export type CreatorBlendMode = 'NORMAL' | 'MULTIPLY' | 'SCREEN' | 'OVERLAY' | 'DARKEN' | 'LIGHTEN';
export type CropAspectPresetId = 'FREE' | 'SQUARE' | 'PORTRAIT' | 'CLASSIC' | 'WIDE';
export type CreatorTexture = 'NONE' | 'PAPER' | 'CANVAS' | 'GRAIN' | 'OLES_WEAVE';
export type BackgroundMode = 'SOLID' | 'GRADIENT' | 'IMAGE';

export const PHOTO_FILTERS: { id: CreatorPhotoFilter; label: string }[] = [
  { id: 'NONE', label: 'Asli' },
  { id: 'WARM', label: 'Hangat' },
  { id: 'COOL', label: 'Sejuk' },
  { id: 'BW', label: 'B&W' },
  { id: 'SEPIA', label: 'Sepia' },
  { id: 'VIVID', label: 'Tajam' },
];

export const BLEND_MODES: { id: CreatorBlendMode; label: string }[] = [
  { id: 'NORMAL', label: 'Normal' },
  { id: 'MULTIPLY', label: 'Multiply' },
  { id: 'SCREEN', label: 'Screen' },
  { id: 'OVERLAY', label: 'Overlay' },
  { id: 'DARKEN', label: 'Darken' },
  { id: 'LIGHTEN', label: 'Lighten' },
];

export const CROP_PRESETS: { id: CropAspectPresetId; label: string; targetAspectRatio: number | null }[] = [
  { id: 'FREE', label: 'Bebas', targetAspectRatio: null },
  { id: 'SQUARE', label: '1:1', targetAspectRatio: 1 },
  { id: 'PORTRAIT', label: '4:5', targetAspectRatio: 0.8 },
  { id: 'CLASSIC', label: '4:3', targetAspectRatio: 4 / 3 },
  { id: 'WIDE', label: '16:9', targetAspectRatio: 16 / 9 },
];

export const CREATOR_TEXTURES: { id: CreatorTexture; label: string }[] = [
  { id: 'NONE', label: 'Tanpa Tekstur' },
  { id: 'PAPER', label: 'Kertas Serat' },
  { id: 'CANVAS', label: 'Kanvas Lukis' },
  { id: 'GRAIN', label: 'Film Halus' },
  { id: 'OLES_WEAVE', label: 'Tenun Pakpak' },
];

export type OrnamentCategoryId = 'PAKPAK' | 'FRAME' | 'GEOMETRIC' | 'STICKERS' | 'DECOR';

export const ORNAMENT_CATEGORIES: { id: OrnamentCategoryId; label: string }[] = [
  { id: 'PAKPAK', label: 'Budaya & Logo Pakpak' },
  { id: 'FRAME', label: 'Bingkai' },
  { id: 'GEOMETRIC', label: 'Bentuk Geometris' },
  { id: 'STICKERS', label: 'Stiker' },
  { id: 'DECOR', label: 'Garis & Dekorasi' },
];

export type PakpakOrnamentElementId =
  | 'LOGO_QUOTES_PAKPAK'
  | 'SAPO_PAKPAK'
  | 'OLES_PAKPAK_STRIP'
  | 'BINTANG_NJUAH'
  | 'PUNCAK_SAPO'
  | 'STIKER_NJUAH'
  | 'STIKER_LIAS_ATE'
  | 'STIKER_SEGEL_PAKPAK'
  | 'BINGKAI_EMAS_GANDA'
  | 'BINGKAI_SIKU_KLASIK'
  | 'BINGKAI_GARIS_HALUS'
  | 'BINGKAI_POLAROID'
  | 'BINGKAI_EDITORIAL'
  | 'KOTAK_ISI'
  | 'KOTAK_GARIS'
  | 'LINGKARAN_ISI'
  | 'LINGKARAN_CINCIN'
  | 'BELAH_KETUPAT'
  | 'SEGITIGA'
  | 'KAPSUL_ISI'
  | 'HEKSAGON'
  | 'STIKER_PITA_EMAS'
  | 'STIKER_BINTANG_5'
  | 'STIKER_DELENG'
  | 'GARIS_BERLIAN'
  | 'GARIS_TUNGGAL'
  | 'TANDA_KUTIP'
  | 'LENCANA_PILL'
  | 'SIMBOL_KILAU'
  | 'SIMBOL_HATI'
  | 'DEKOR_SUDUT_MODERN';

export interface OrnamentElementMeta {
  id: PakpakOrnamentElementId;
  label: string;
  category: OrnamentCategoryId;
  defaultPrimaryColor: number;
  defaultSecondaryColor: number;
}

export const PAKPAK_ORNAMENTS: OrnamentElementMeta[] = [
  { id: 'LOGO_QUOTES_PAKPAK', label: 'Logo QUOTES PAKPAK', category: 'PAKPAK', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff9e1b1e },
  { id: 'SAPO_PAKPAK', label: 'Siluet Sapo Pakpak', category: 'PAKPAK', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff9e1b1e },
  { id: 'OLES_PAKPAK_STRIP', label: 'Pita 4 Warna Pakpak', category: 'PAKPAK', defaultPrimaryColor: 0xff9e1b1e, defaultSecondaryColor: 0xffe3be4b },
  { id: 'BINTANG_NJUAH', label: 'Bintang Penjuru Njuah', category: 'PAKPAK', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xfffaf6ee },
  { id: 'PUNCAK_SAPO', label: 'Mahkota Atap Sapo', category: 'PAKPAK', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff9e1b1e },
  { id: 'STIKER_NJUAH', label: 'Stiker Njuah-njuah!', category: 'PAKPAK', defaultPrimaryColor: 0xff9e1b1e, defaultSecondaryColor: 0xffe3be4b },
  { id: 'STIKER_LIAS_ATE', label: 'Stiker Lias Ate!', category: 'PAKPAK', defaultPrimaryColor: 0xff1c1714, defaultSecondaryColor: 0xffe3be4b },
  { id: 'STIKER_SEGEL_PAKPAK', label: 'Segel Asli Pakpak', category: 'PAKPAK', defaultPrimaryColor: 0xff9e1b1e, defaultSecondaryColor: 0xffe3be4b },
  { id: 'BINGKAI_EMAS_GANDA', label: 'Bingkai Emas Ganda', category: 'FRAME', defaultPrimaryColor: 0xffd4af37, defaultSecondaryColor: 0xff9e1b1e },
  { id: 'BINGKAI_SIKU_KLASIK', label: 'Bingkai Siku Klasik', category: 'FRAME', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xfffaf6ee },
  { id: 'BINGKAI_GARIS_HALUS', label: 'Bingkai Garis Halus', category: 'FRAME', defaultPrimaryColor: 0xfffaf6ee, defaultSecondaryColor: 0xffe3be4b },
  { id: 'BINGKAI_POLAROID', label: 'Bingkai Polaroid', category: 'FRAME', defaultPrimaryColor: 0xfffaf6ee, defaultSecondaryColor: 0xff1c1714 },
  { id: 'BINGKAI_EDITORIAL', label: 'Bingkai Editorial', category: 'FRAME', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff9e1b1e },
  { id: 'KOTAK_ISI', label: 'Kotak Penuh', category: 'GEOMETRIC', defaultPrimaryColor: 0xff9e1b1e, defaultSecondaryColor: 0xffe3be4b },
  { id: 'KOTAK_GARIS', label: 'Kotak Bingkai', category: 'GEOMETRIC', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xffffffff },
  { id: 'LINGKARAN_ISI', label: 'Lingkaran Penuh', category: 'GEOMETRIC', defaultPrimaryColor: 0xff9e1b1e, defaultSecondaryColor: 0xffe3be4b },
  { id: 'LINGKARAN_CINCIN', label: 'Cincin Lingkaran', category: 'GEOMETRIC', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xfffaf6ee },
  { id: 'BELAH_KETUPAT', label: 'Belah Ketupat', category: 'GEOMETRIC', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff9e1b1e },
  { id: 'SEGITIGA', label: 'Segitiga', category: 'GEOMETRIC', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff1c1714 },
  { id: 'KAPSUL_ISI', label: 'Kapsul Penuh', category: 'GEOMETRIC', defaultPrimaryColor: 0xff9e1b1e, defaultSecondaryColor: 0xffe3be4b },
  { id: 'HEKSAGON', label: 'Heksagon', category: 'GEOMETRIC', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff1c1714 },
  { id: 'STIKER_PITA_EMAS', label: 'Pita Emas', category: 'STICKERS', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff9e1b1e },
  { id: 'STIKER_BINTANG_5', label: 'Bintang Lima', category: 'STICKERS', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xfffaf6ee },
  { id: 'STIKER_DELENG', label: 'Siluet Bukit Deleng', category: 'STICKERS', defaultPrimaryColor: 0xff1b3b2b, defaultSecondaryColor: 0xffe3be4b },
  { id: 'GARIS_BERLIAN', label: 'Garis Berlian', category: 'DECOR', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff9e1b1e },
  { id: 'GARIS_TUNGGAL', label: 'Garis Lurus', category: 'DECOR', defaultPrimaryColor: 0xfffaf6ee, defaultSecondaryColor: 0xffe3be4b },
  { id: 'TANDA_KUTIP', label: 'Tanda Kutip', category: 'DECOR', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff9e1b1e },
  { id: 'LENCANA_PILL', label: 'Pita Lencana', category: 'DECOR', defaultPrimaryColor: 0xff1c1714, defaultSecondaryColor: 0xffe3be4b },
  { id: 'SIMBOL_KILAU', label: 'Simbol Kilau', category: 'DECOR', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xfffaf6ee },
  { id: 'SIMBOL_HATI', label: 'Simbol Hati', category: 'DECOR', defaultPrimaryColor: 0xff9e1b1e, defaultSecondaryColor: 0xffe3be4b },
  { id: 'DEKOR_SUDUT_MODERN', label: 'Dekor Sudut Modern', category: 'DECOR', defaultPrimaryColor: 0xffe3be4b, defaultSecondaryColor: 0xff9e1b1e },
];

export function getOrnamentMeta(id: PakpakOrnamentElementId): OrnamentElementMeta {
  return PAKPAK_ORNAMENTS.find((o) => o.id === id) ?? PAKPAK_ORNAMENTS[1];
}

export type ColorPaletteGroupId = 'MERAH' | 'HITAM' | 'PUTIH' | 'EMAS' | 'PASTEL' | 'ELEGAN' | 'MODERN';

export interface ColorComboPreset {
  name: string;
  bgStartArgb: number;
  bgEndArgb: number;
  textColorArgb: number;
  accentColorArgb: number;
}

export const CREATOR_PALETTE_GROUPS: {
  id: ColorPaletteGroupId;
  label: string;
  colors: { name: string; argb: number }[];
}[] = [
  {
    id: 'MERAH',
    label: 'Merah',
    colors: [
      { name: 'Merah Pakpak', argb: 0xff9e1b1e },
      { name: 'Merah Marun', argb: 0xff6b1014 },
      { name: 'Merah Karmin', argb: 0xffc62828 },
      { name: 'Terakota', argb: 0xff8c3b2b },
    ],
  },
  {
    id: 'HITAM',
    label: 'Hitam',
    colors: [
      { name: 'Hitam Obsidian', argb: 0xff14110f },
      { name: 'Hitam Arang', argb: 0xff1e1916 },
      { name: 'Abu Gelap', argb: 0xff2d2724 },
      { name: 'Grafit', argb: 0xff3a3a40 },
    ],
  },
  {
    id: 'PUTIH',
    label: 'Putih',
    colors: [
      { name: 'Putih Murni', argb: 0xffffffff },
      { name: 'Putih Gading', argb: 0xfffaf6ee },
      { name: 'Krem Hangat', argb: 0xfff3ebdd },
      { name: 'Abu Terang', argb: 0xffe8eaed },
    ],
  },
  {
    id: 'EMAS',
    label: 'Emas',
    colors: [
      { name: 'Emas Pakpak', argb: 0xffe3be4b },
      { name: 'Emas Klasik', argb: 0xffd4af37 },
      { name: 'Kuning Madu', argb: 0xfff2c94c },
      { name: 'Perunggu Hangat', argb: 0xffb88e1a },
    ],
  },
  {
    id: 'PASTEL',
    label: 'Pastel',
    colors: [
      { name: 'Pastel Mawar', argb: 0xfff8d7da },
      { name: 'Pastel Persik', argb: 0xffffe5cc },
      { name: 'Pastel Sage', argb: 0xffd8e8d8 },
      { name: 'Pastel Langit', argb: 0xffd6e6f2 },
      { name: 'Pastel Lavender', argb: 0xffe4ddf4 },
    ],
  },
  {
    id: 'ELEGAN',
    label: 'Elegan',
    colors: [
      { name: 'Zamrud Gelap', argb: 0xff1b3b2b },
      { name: 'Biru Tengah Malam', argb: 0xff16243d },
      { name: 'Burgundy', argb: 0xff5d1d2c },
      { name: 'Sampanye', argb: 0xffe8d8b9 },
    ],
  },
  {
    id: 'MODERN',
    label: 'Modern',
    colors: [
      { name: 'Biru Elektrik', argb: 0xff2563eb },
      { name: 'Teal Modern', argb: 0xff0d9488 },
      { name: 'Koral Cerah', argb: 0xffe11d48 },
      { name: 'Perak Dingin', argb: 0xffd9dee5 },
    ],
  },
];

export const COLOR_COMBINATIONS: ColorComboPreset[] = [
  { name: 'Adat Pakpak', bgStartArgb: 0xff281715, bgEndArgb: 0xff100c0b, textColorArgb: 0xfffaf6ee, accentColorArgb: 0xffe3be4b },
  { name: 'Merah Berani', bgStartArgb: 0xffa61d21, bgEndArgb: 0xff470b0d, textColorArgb: 0xffffffff, accentColorArgb: 0xffe3be4b },
  { name: 'Gading Klasik', bgStartArgb: 0xfffaf5ea, bgEndArgb: 0xffe9dfce, textColorArgb: 0xff1c1714, accentColorArgb: 0xff9e1b1e },
  { name: 'Emas Malam', bgStartArgb: 0xff33270b, bgEndArgb: 0xff130e05, textColorArgb: 0xfffff4d6, accentColorArgb: 0xffe3be4b },
  { name: 'Hutan Deleng', bgStartArgb: 0xff1b3b2b, bgEndArgb: 0xff0c1a13, textColorArgb: 0xfffaf6ee, accentColorArgb: 0xffe3be4b },
  { name: 'Senja Romantis', bgStartArgb: 0xff6b2235, bgEndArgb: 0xff280b13, textColorArgb: 0xfffaf6ee, accentColorArgb: 0xfff8d7da },
  { name: 'Pastel Lembut', bgStartArgb: 0xfffdf1ec, bgEndArgb: 0xfff5dfd6, textColorArgb: 0xff3e2723, accentColorArgb: 0xff9e1b1e },
  { name: 'Minimal Bersih', bgStartArgb: 0xffffffff, bgEndArgb: 0xfff2efe9, textColorArgb: 0xff1c1714, accentColorArgb: 0xffb88e1a },
];

export const GRADIENT_PRESETS: { name: string; startArgb: number; endArgb: number }[] = [
  { name: 'Obsidian Adat', startArgb: 0xff281715, endArgb: 0xff100c0b },
  { name: 'Merah Pakpak', startArgb: 0xffa61d21, endArgb: 0xff470b0d },
  { name: 'Emas Malam', startArgb: 0xff33270b, endArgb: 0xff130e05 },
  { name: 'Kertas Gading', startArgb: 0xfffaf5ea, endArgb: 0xffe9dfce },
  { name: 'Hutan Deleng', startArgb: 0xff1b3b2b, endArgb: 0xff0c1a13 },
  { name: 'Senja Danau', startArgb: 0xff1e3554, endArgb: 0xff0e1826 },
  { name: 'Mawar Hangat', startArgb: 0xff6b2235, endArgb: 0xff280b13 },
  { name: 'Putih Minimal', startArgb: 0xffffffff, endArgb: 0xfff2efe9 },
  { name: 'Pastel Mawar', startArgb: 0xfffbe7eb, endArgb: 0xfff3c6cf },
  { name: 'Pastel Sage', startArgb: 0xffe4f0e6, endArgb: 0xffc7dec9 },
  { name: 'Modern Slate', startArgb: 0xff1e293b, endArgb: 0xff0f172a },
  { name: 'Terakota Senja', startArgb: 0xff9c4221, endArgb: 0xff3b1509 },
];

export interface CanvasBackground {
  mode: BackgroundMode;
  solidColorArgb: number;
  gradientStartArgb: number;
  gradientEndArgb: number;
  gradientAngleDeg: number;
  imageLocalPath: string | null;
  imageDimmerAlpha: number;
  imageBlurAmount: number;
  imageScale: number;
  imageOffsetXFraction: number;
  imageOffsetYFraction: number;
  imageRotationDeg: number;
  imageFilter: CreatorPhotoFilter;
  imageBrightness: number;
  imageContrast: number;
  imageSaturation: number;
  imageExposure: number;
  imageTemperature: number;
  imageSharpness: number;
  imageVignette: number;
  texturePattern: CreatorTexture;
  textureAlpha: number;
}

export interface BaseDesignLayer {
  id: string;
  name: string;
  xFraction: number;
  yFraction: number;
  scale: number;
  rotationDeg: number;
  opacity: number;
  isLocked: boolean;
  isVisible: boolean;
}

export interface TextLayer extends BaseDesignLayer {
  type: 'TEXT';
  text: string;
  font: CreatorFontId;
  fontSizeSp: number;
  colorArgb: number;
  isBold: boolean;
  isItalic: boolean;
  isUppercase: boolean;
  alignment: CreatorTextAlign;
  lineHeightMultiplier: number;
  letterSpacingEm: number;
  outlineWidthPx: number;
  outlineColorArgb: number;
  shadowRadius: number;
  shadowOffsetX: number;
  shadowOffsetY: number;
  shadowColorArgb: number;
  backgroundColorArgb: number | null;
  backgroundAlpha: number;
  backgroundCornerRadiusDp: number;
  widthFraction: number;
}

export interface ImageLayer extends BaseDesignLayer {
  type: 'IMAGE';
  localPath: string;
  widthFraction: number;
  aspectRatio: number;
  cropLeft: number;
  cropTop: number;
  cropRight: number;
  cropBottom: number;
  cropPreset: CropAspectPresetId;
  flipHorizontal: boolean;
  flipVertical: boolean;
  cornerRadiusFraction: number;
  filter: CreatorPhotoFilter;
  brightness: number;
  contrast: number;
  saturation: number;
  exposure: number;
  temperature: number;
  sharpness: number;
  vignetteAmount: number;
  blendMode: CreatorBlendMode;
}

export interface OrnamentLayer extends BaseDesignLayer {
  type: 'ORNAMENT';
  element: PakpakOrnamentElementId;
  primaryColorArgb: number;
  secondaryColorArgb: number;
  sizeFraction: number;
}

export type DesignLayer = TextLayer | ImageLayer | OrnamentLayer;

export interface DesignProject {
  id: string;
  title: string;
  status: ProjectStatus;
  createdAtMs: number;
  updatedAtMs: number;
  canvasRatio: CanvasRatioId;
  background: CanvasBackground;
  showTopPakpakLogo: boolean;
  showBottomWatermark: boolean;
  thumbnailPath: string | null;
  layers: DesignLayer[];
}

export interface SavedDesignSummary {
  id: string;
  title: string;
  status: ProjectStatus;
  createdAtMs: number;
  updatedAtMs: number;
  ratio: CanvasRatioId;
  layerCount: number;
  thumbnailPath: string | null;
}

export type AutoSaveStatus = 'IDLE' | 'SAVING' | 'SAVED' | 'ERROR';
export type CreatorInspectorTab = 'ADD' | 'BACKGROUND' | 'OBJECT' | 'LAYERS' | 'EXPORT';

// ==================== POSTER STUDIO TYPES ====================

export type PosterMode = 'AUTOMATIC' | 'MANUAL';
export type PosterFormatId = 'INSTAGRAM_SQUARE' | 'STORY_9_16' | 'WALLPAPER_HP' | 'FACEBOOK_LANDSCAPE';
export type PosterLanguageMode = 'PAKPAK_ONLY' | 'PAKPAK_AND_INDONESIAN' | 'INDONESIAN_ONLY';
export type PosterTextColorId = 'IVORY' | 'WHITE' | 'GOLD' | 'OBSIDIAN' | 'CRIMSON';
export type PosterFontOptionId =
  | 'PLAYFAIR'
  | 'CINZEL'
  | 'LORA'
  | 'JAKARTA'
  | 'MONTSERRAT'
  | 'INTER'
  | 'CORMORANT'
  | 'MERRIWEATHER'
  | 'ABRIL_FATFACE'
  | 'DANCING_SCRIPT';
export type PosterVerticalPosition = 'TOP' | 'CENTER' | 'BOTTOM';
export type PosterOrnamentStyle = 'NONE' | 'MINIMAL_LINE' | 'GOLD_FRAME' | 'GEOMETRIC_PAKPAK';
export type PosterLayoutStyle = 'CLASSIC' | 'EDITORIAL_CARD' | 'MINIMAL';

export type PosterTemplateId =
  | 'BUDAYA_PAKPAK'
  | 'CINTA_ROMANTIS'
  | 'MOTIVASI'
  | 'KATA_BIJAK'
  | 'NASIHAT'
  | 'KEHIDUPAN'
  | 'PERSAHABATAN'
  | 'KELUARGA'
  | 'LUCU_HUMOR'
  | 'SEDIH_MENYENTUH'
  | 'RINDU_KAMPUNG'
  | 'SEMANGAT_PERJUANGAN'
  | 'UCAPAN_PERAYAAN'
  | 'MINIMALIS'
  | 'MODERN_ELEGAN';

export interface PosterTemplateMeta {
  id: PosterTemplateId;
  label: string;
  tagline: string;
  isLightBackground: boolean;
  previewBgStartArgb: number;
  previewBgEndArgb: number;
  defaultTextColor: PosterTextColorId;
  defaultFont: PosterFontOptionId;
  defaultOrnament: PosterOrnamentStyle;
  defaultLayout: PosterLayoutStyle;
}

export const POSTER_TEMPLATES: PosterTemplateMeta[] = [
  { id: 'BUDAYA_PAKPAK', label: 'Budaya Pakpak', tagline: 'Merah, hitam, putih & emas khas Pakpak', isLightBackground: false, previewBgStartArgb: 0xff281715, previewBgEndArgb: 0xff100c0b, defaultTextColor: 'IVORY', defaultFont: 'CINZEL', defaultOrnament: 'GEOMETRIC_PAKPAK', defaultLayout: 'CLASSIC' },
  { id: 'CINTA_ROMANTIS', label: 'Cinta & Romantis', tagline: 'Nuansa hangat & puitis penuh kasih', isLightBackground: false, previewBgStartArgb: 0xff5d1d2c, previewBgEndArgb: 0xff240910, defaultTextColor: 'IVORY', defaultFont: 'CORMORANT', defaultOrnament: 'MINIMAL_LINE', defaultLayout: 'EDITORIAL_CARD' },
  { id: 'MOTIVASI', label: 'Motivasi', tagline: 'Tegas, modern, membangkitkan semangat', isLightBackground: false, previewBgStartArgb: 0xff1e3554, previewBgEndArgb: 0xff0e1826, defaultTextColor: 'WHITE', defaultFont: 'MONTSERRAT', defaultOrnament: 'NONE', defaultLayout: 'CLASSIC' },
  { id: 'KATA_BIJAK', label: 'Kata-Kata Bijak', tagline: 'Klasik berwibawa untuk renungan harian', isLightBackground: true, previewBgStartArgb: 0xfffaf5ea, previewBgEndArgb: 0xffe9dfce, defaultTextColor: 'OBSIDIAN', defaultFont: 'LORA', defaultOrnament: 'MINIMAL_LINE', defaultLayout: 'EDITORIAL_CARD' },
  { id: 'NASIHAT', label: 'Nasihat', tagline: 'Pesan tetua dengan bingkai emas berkelas', isLightBackground: false, previewBgStartArgb: 0xff332316, previewBgEndArgb: 0xff160e09, defaultTextColor: 'IVORY', defaultFont: 'MERRIWEATHER', defaultOrnament: 'GOLD_FRAME', defaultLayout: 'CLASSIC' },
  { id: 'KEHIDUPAN', label: 'Kehidupan', tagline: 'Nuansa alam & perenungan perjalanan hidup', isLightBackground: false, previewBgStartArgb: 0xff1b3b2b, previewBgEndArgb: 0xff0c1a13, defaultTextColor: 'WHITE', defaultFont: 'LORA', defaultOrnament: 'MINIMAL_LINE', defaultLayout: 'EDITORIAL_CARD' },
  { id: 'PERSAHABATAN', label: 'Persahabatan', tagline: 'Hangat dan akrab untuk kawan sejati', isLightBackground: false, previewBgStartArgb: 0xff8c3b2b, previewBgEndArgb: 0xff3b150d, defaultTextColor: 'IVORY', defaultFont: 'JAKARTA', defaultOrnament: 'MINIMAL_LINE', defaultLayout: 'CLASSIC' },
  { id: 'KELUARGA', label: 'Keluarga', tagline: 'Gading keemasan penuh kehangatan rumah', isLightBackground: true, previewBgStartArgb: 0xfff7efe0, previewBgEndArgb: 0xffeabdc0, defaultTextColor: 'OBSIDIAN', defaultFont: 'PLAYFAIR', defaultOrnament: 'GOLD_FRAME', defaultLayout: 'EDITORIAL_CARD' },
  { id: 'LUCU_HUMOR', label: 'Lucu & Humor', tagline: 'Ceria dengan warna merah-emas mencolok', isLightBackground: false, previewBgStartArgb: 0xffc62828, previewBgEndArgb: 0xff5d1012, defaultTextColor: 'WHITE', defaultFont: 'ABRIL_FATFACE', defaultOrnament: 'NONE', defaultLayout: 'CLASSIC' },
  { id: 'SEDIH_MENYENTUH', label: 'Sedih & Menyentuh Hati', tagline: 'Sunyi, dalam, dan menyentuh perasaan', isLightBackground: false, previewBgStartArgb: 0xff232934, previewBgEndArgb: 0xff0f1218, defaultTextColor: 'IVORY', defaultFont: 'CORMORANT', defaultOrnament: 'MINIMAL_LINE', defaultLayout: 'MINIMAL' },
  { id: 'RINDU_KAMPUNG', label: 'Kerinduan Kampung Halaman', tagline: 'Lembayung senja tanah kelahiran Pakpak', isLightBackground: false, previewBgStartArgb: 0xff213c30, previewBgEndArgb: 0xff191410, defaultTextColor: 'IVORY', defaultFont: 'LORA', defaultOrnament: 'GEOMETRIC_PAKPAK', defaultLayout: 'EDITORIAL_CARD' },
  { id: 'SEMANGAT_PERJUANGAN', label: 'Semangat & Perjuangan', tagline: 'Merah berani dan emas untuk tekad kuat', isLightBackground: false, previewBgStartArgb: 0xffa61d21, previewBgEndArgb: 0xff470b0d, defaultTextColor: 'WHITE', defaultFont: 'CINZEL', defaultOrnament: 'GOLD_FRAME', defaultLayout: 'CLASSIC' },
  { id: 'UCAPAN_PERAYAAN', label: 'Ucapan & Perayaan', tagline: 'Mewah berkaligrafi untuk momen spesial', isLightBackground: false, previewBgStartArgb: 0xff33270b, previewBgEndArgb: 0xff141008, defaultTextColor: 'GOLD', defaultFont: 'DANCING_SCRIPT', defaultOrnament: 'GOLD_FRAME', defaultLayout: 'CLASSIC' },
  { id: 'MINIMALIS', label: 'Minimalis', tagline: 'Bersih, lapang, dan fokus pada kata', isLightBackground: true, previewBgStartArgb: 0xffffffff, previewBgEndArgb: 0xfff4f1ea, defaultTextColor: 'OBSIDIAN', defaultFont: 'INTER', defaultOrnament: 'MINIMAL_LINE', defaultLayout: 'MINIMAL' },
  { id: 'MODERN_ELEGAN', label: 'Modern & Elegan', tagline: 'Obsidian hitam & aksen emas berkelas', isLightBackground: false, previewBgStartArgb: 0xff1d1814, previewBgEndArgb: 0xff0b0908, defaultTextColor: 'GOLD', defaultFont: 'PLAYFAIR', defaultOrnament: 'GOLD_FRAME', defaultLayout: 'EDITORIAL_CARD' },
];
// Fix exact KELUARGA end color from Kotlin 0xFFEADBC0
POSTER_TEMPLATES[7].previewBgEndArgb = 0xffeadbc0;

export function getPosterTemplateMeta(id: PosterTemplateId): PosterTemplateMeta {
  return POSTER_TEMPLATES.find((t) => t.id === id) ?? POSTER_TEMPLATES[0];
}

export const POSTER_FORMATS: { id: PosterFormatId; label: string; widthPx: number; heightPx: number; aspectRatio: number }[] = [
  { id: 'INSTAGRAM_SQUARE', label: 'Instagram 1:1', widthPx: 1080, heightPx: 1080, aspectRatio: 1 },
  { id: 'STORY_9_16', label: 'Story / WA 9:16', widthPx: 1080, heightPx: 1920, aspectRatio: 1080 / 1920 },
  { id: 'WALLPAPER_HP', label: 'Wallpaper HP', widthPx: 1080, heightPx: 2280, aspectRatio: 1080 / 2280 },
  { id: 'FACEBOOK_LANDSCAPE', label: 'Facebook Landscape', widthPx: 1200, heightPx: 630, aspectRatio: 1200 / 630 },
];

export function getPosterFormatMeta(id: PosterFormatId) {
  return POSTER_FORMATS.find((f) => f.id === id) ?? POSTER_FORMATS[0];
}

export const POSTER_TEXT_COLORS: { id: PosterTextColorId; label: string; argb: number }[] = [
  { id: 'IVORY', label: 'Putih Gading', argb: 0xfffaf6ee },
  { id: 'WHITE', label: 'Putih Murni', argb: 0xffffffff },
  { id: 'GOLD', label: 'Emas', argb: 0xffe3be4b },
  { id: 'OBSIDIAN', label: 'Hitam Tinta', argb: 0xff1c1714 },
  { id: 'CRIMSON', label: 'Merah Pakpak', argb: 0xff9e1b1e },
];

export const POSTER_FONTS: { id: PosterFontOptionId; label: string; cssFamily: string }[] = [
  { id: 'PLAYFAIR', label: 'Playfair', cssFamily: '"Playfair Display", serif' },
  { id: 'CINZEL', label: 'Cinzel', cssFamily: '"Cinzel", serif' },
  { id: 'LORA', label: 'Lora', cssFamily: '"Lora", serif' },
  { id: 'JAKARTA', label: 'Plus Jakarta', cssFamily: '"Plus Jakarta Sans", sans-serif' },
  { id: 'MONTSERRAT', label: 'Montserrat', cssFamily: '"Montserrat", sans-serif' },
  { id: 'INTER', label: 'Inter', cssFamily: '"Inter", sans-serif' },
  { id: 'CORMORANT', label: 'Cormorant', cssFamily: '"Cormorant Garamond", serif' },
  { id: 'MERRIWEATHER', label: 'Merriweather', cssFamily: '"Merriweather", serif' },
  { id: 'ABRIL_FATFACE', label: 'Abril Fatface', cssFamily: '"Abril Fatface", serif' },
  { id: 'DANCING_SCRIPT', label: 'Dancing Script', cssFamily: '"Dancing Script", cursive' },
];

export interface PosterRenderConfig {
  pakpakText: string;
  indonesianTranslation: string;
  categoryLabel: string;
  template: PosterTemplateId;
  format: PosterFormatId;
  languageMode: PosterLanguageMode;
  textColor: PosterTextColorId;
  fontOption: PosterFontOptionId;
  fontSizeMultiplier: number;
  textAlignment: CreatorTextAlign;
  verticalPosition: PosterVerticalPosition;
  ornamentStyle: PosterOrnamentStyle;
  layoutStyle: PosterLayoutStyle;
  showTopLogo: boolean;
  showAppLogo: boolean;
  customPhotoDataUrl: string | null;
}

// ==================== HELPERS & OPERATIONS ====================

export function argbToCssRgba(argb: number, alphaMultiply = 1): string {
  const a = (((argb >>> 24) & 0xff) / 255) * Math.max(0, Math.min(1, alphaMultiply));
  const r = (argb >>> 16) & 0xff;
  const g = (argb >>> 8) & 0xff;
  const b = argb & 0xff;
  return `rgba(${r}, ${g}, ${b}, ${a.toFixed(4)})`;
}

export function argbToHex(argb: number): string {
  const r = ((argb >>> 16) & 0xff).toString(16).padStart(2, '0');
  const g = ((argb >>> 8) & 0xff).toString(16).padStart(2, '0');
  const b = (argb & 0xff).toString(16).padStart(2, '0');
  return `#${r}${g}${b}`.toUpperCase();
}

export function hexToArgb(hex: string, fallback = 0xff1c1714): number {
  const clean = hex.trim().replace(/^#/, '');
  if (/^[0-9a-fA-F]{6}$/.test(clean)) {
    return (0xff000000 | parseInt(clean, 16)) >>> 0;
  }
  if (/^[0-9a-fA-F]{8}$/.test(clean)) {
    return parseInt(clean, 16) >>> 0;
  }
  return fallback >>> 0;
}

export function colorLuminance(argb: number): number {
  const r = ((argb >>> 16) & 0xff) / 255;
  const g = ((argb >>> 8) & 0xff) / 255;
  const b = (argb & 0xff) / 255;
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

export function generateUuid(): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID();
  }
  return `id_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`;
}

export function createDefaultBackground(partial?: Partial<CanvasBackground>): CanvasBackground {
  return {
    mode: 'SOLID',
    solidColorArgb: 0xffffffff,
    gradientStartArgb: 0xff281715,
    gradientEndArgb: 0xff100c0b,
    gradientAngleDeg: 135,
    imageLocalPath: null,
    imageDimmerAlpha: 0.28,
    imageBlurAmount: 0,
    imageScale: 1,
    imageOffsetXFraction: 0,
    imageOffsetYFraction: 0,
    imageRotationDeg: 0,
    imageFilter: 'NONE',
    imageBrightness: 0,
    imageContrast: 1,
    imageSaturation: 1,
    imageExposure: 0,
    imageTemperature: 0,
    imageSharpness: 0,
    imageVignette: 0,
    texturePattern: 'NONE',
    textureAlpha: 0.22,
    ...partial,
  };
}

export function createTextLayer(partial?: Partial<TextLayer>): TextLayer {
  return {
    type: 'TEXT',
    id: generateUuid(),
    name: 'Teks',
    xFraction: 0.5,
    yFraction: 0.48,
    scale: 1.0,
    rotationDeg: 0,
    opacity: 1.0,
    isLocked: false,
    isVisible: true,
    text: 'Njuah-njuah mo kita karina',
    font: 'PLAYFAIR',
    fontSizeSp: 44,
    colorArgb: 0xff1c1714,
    isBold: false,
    isItalic: false,
    isUppercase: false,
    alignment: 'CENTER',
    lineHeightMultiplier: 1.2,
    letterSpacingEm: 0,
    outlineWidthPx: 0,
    outlineColorArgb: 0xff1c1714,
    shadowRadius: 0,
    shadowOffsetX: 0,
    shadowOffsetY: 2,
    shadowColorArgb: 0x99000000,
    backgroundColorArgb: null,
    backgroundAlpha: 0.72,
    backgroundCornerRadiusDp: 16,
    widthFraction: 0.8,
    ...partial,
  };
}

export function createImageLayer(localPath: string, partial?: Partial<ImageLayer>): ImageLayer {
  return {
    type: 'IMAGE',
    id: generateUuid(),
    name: 'Foto',
    xFraction: 0.5,
    yFraction: 0.5,
    scale: 1.0,
    rotationDeg: 0,
    opacity: 1.0,
    isLocked: false,
    isVisible: true,
    localPath,
    widthFraction: 0.56,
    aspectRatio: 1.0,
    cropLeft: 0,
    cropTop: 0,
    cropRight: 1,
    cropBottom: 1,
    cropPreset: 'FREE',
    flipHorizontal: false,
    flipVertical: false,
    cornerRadiusFraction: 0.04,
    filter: 'NONE',
    brightness: 0,
    contrast: 1,
    saturation: 1,
    exposure: 0,
    temperature: 0,
    sharpness: 0,
    vignetteAmount: 0,
    blendMode: 'NORMAL',
    ...partial,
  };
}

export function createOrnamentLayer(element: PakpakOrnamentElementId, partial?: Partial<OrnamentLayer>): OrnamentLayer {
  const meta = getOrnamentMeta(element);
  return {
    type: 'ORNAMENT',
    id: generateUuid(),
    name: meta.label,
    xFraction: 0.5,
    yFraction: 0.5,
    scale: 1.0,
    rotationDeg: 0,
    opacity: 1.0,
    isLocked: false,
    isVisible: true,
    element,
    primaryColorArgb: meta.defaultPrimaryColor,
    secondaryColorArgb: meta.defaultSecondaryColor,
    sizeFraction: 0.24,
    ...partial,
  };
}

export function createDefaultStarterLayers(): DesignLayer[] {
  return [
    createOrnamentLayer('BINGKAI_EMAS_GANDA', {
      id: 'starter_frame',
      name: 'Bingkai Emas',
      xFraction: 0.5,
      yFraction: 0.5,
      sizeFraction: 0.9,
      primaryColorArgb: 0xffd4af37,
      secondaryColorArgb: 0xff9e1b1e,
    }),
    createOrnamentLayer('SAPO_PAKPAK', {
      id: 'starter_sapo',
      name: 'Siluet Sapo Pakpak',
      xFraction: 0.5,
      yFraction: 0.24,
      sizeFraction: 0.2,
      primaryColorArgb: 0xffe3be4b,
      secondaryColorArgb: 0xff9e1b1e,
    }),
    createTextLayer({
      id: 'starter_quote',
      name: 'Teks Utama',
      xFraction: 0.5,
      yFraction: 0.52,
      text: 'Njuah-njuah mo kita karina,\ntetaplah rendah hati di mana pun melangkah.',
      font: 'PLAYFAIR',
      fontSizeSp: 44,
      colorArgb: 0xfffaf6ee,
    }),
    createTextLayer({
      id: 'starter_caption',
      name: 'Subteks / Penulis',
      xFraction: 0.5,
      yFraction: 0.77,
      text: '— Karya Anak Pakpak —',
      font: 'JAKARTA',
      fontSizeSp: 24,
      colorArgb: 0xffe3be4b,
      letterSpacingEm: 0.08,
    }),
  ];
}

export function createDesignProject(partial?: Partial<DesignProject>): DesignProject {
  const now = Date.now();
  return {
    id: generateUuid(),
    title: 'Karya Pakpak',
    status: 'DRAFT',
    createdAtMs: now,
    updatedAtMs: now,
    canvasRatio: 'RATIO_1_1',
    background: createDefaultBackground(),
    showTopPakpakLogo: false,
    showBottomWatermark: false,
    thumbnailPath: null,
    layers: [],
    ...partial,
  };
}

export type LayerHorizontalAlign = 'LEFT' | 'CENTER' | 'RIGHT';
export type LayerVerticalAlign = 'TOP' | 'CENTER' | 'BOTTOM';

export const DesignProjectOps = {
  addLayer(project: DesignProject, layer: DesignLayer): DesignProject {
    return { ...project, layers: [...project.layers, layer] };
  },
  updateLayer(project: DesignProject, layerId: string, transform: (layer: DesignLayer) => DesignLayer): DesignProject {
    let changed = false;
    const layers = project.layers.map((l) => {
      if (l.id === layerId) {
        changed = true;
        return transform(l);
      }
      return l;
    });
    return changed ? { ...project, layers } : project;
  },
  renameLayer(project: DesignProject, layerId: string, newName: string): DesignProject {
    const trimmed = newName.trim().slice(0, 48);
    if (!trimmed) return project;
    return this.updateLayer(project, layerId, (l) => ({ ...l, name: trimmed }));
  },
  alignLayer(
    project: DesignProject,
    layerId: string,
    horizontal?: LayerHorizontalAlign,
    vertical?: LayerVerticalAlign,
  ): DesignProject {
    return this.updateLayer(project, layerId, (l) => ({
      ...l,
      xFraction: horizontal === 'LEFT' ? 0.22 : horizontal === 'CENTER' ? 0.5 : horizontal === 'RIGHT' ? 0.78 : l.xFraction,
      yFraction: vertical === 'TOP' ? 0.2 : vertical === 'CENTER' ? 0.5 : vertical === 'BOTTOM' ? 0.8 : l.yFraction,
    }));
  },
  applyCropPreset(layer: ImageLayer, preset: CropAspectPresetId): ImageLayer {
    const meta = CROP_PRESETS.find((c) => c.id === preset);
    const targetRatio = meta?.targetAspectRatio ?? null;
    if (targetRatio == null) {
      return { ...layer, cropPreset: 'FREE', cropLeft: 0, cropTop: 0, cropRight: 1, cropBottom: 1 };
    }
    const nativeAspect = Math.max(0.25, Math.min(4, layer.aspectRatio));
    if (nativeAspect > targetRatio) {
      const keptWidthFrac = Math.max(0.2, Math.min(1, targetRatio / nativeAspect));
      const trimEachSide = Math.max(0, Math.min(0.4, (1 - keptWidthFrac) / 2));
      return { ...layer, cropPreset: preset, cropLeft: trimEachSide, cropRight: 1 - trimEachSide, cropTop: 0, cropBottom: 1 };
    }
    const keptHeightFrac = Math.max(0.2, Math.min(1, nativeAspect / targetRatio));
    const trimEachSide = Math.max(0, Math.min(0.4, (1 - keptHeightFrac) / 2));
    return { ...layer, cropPreset: preset, cropLeft: 0, cropRight: 1, cropTop: trimEachSide, cropBottom: 1 - trimEachSide };
  },
  bringForward(project: DesignProject, layerId: string): DesignProject {
    const idx = project.layers.findIndex((l) => l.id === layerId);
    if (idx < 0 || idx >= project.layers.length - 1) return project;
    const next = [...project.layers];
    const [item] = next.splice(idx, 1);
    next.splice(idx + 1, 0, item);
    return { ...project, layers: next };
  },
  sendBackward(project: DesignProject, layerId: string): DesignProject {
    const idx = project.layers.findIndex((l) => l.id === layerId);
    if (idx <= 0) return project;
    const next = [...project.layers];
    const [item] = next.splice(idx, 1);
    next.splice(idx - 1, 0, item);
    return { ...project, layers: next };
  },
  duplicateLayer(project: DesignProject, layerId: string): [DesignProject, string | null] {
    const idx = project.layers.findIndex((l) => l.id === layerId);
    if (idx < 0) return [project, null];
    const src = project.layers[idx];
    const copy: DesignLayer = {
      ...src,
      id: generateUuid(),
      name: `${src.name} (Salinan)`,
      xFraction: Math.max(0.08, Math.min(0.92, src.xFraction + 0.04)),
      yFraction: Math.max(0.08, Math.min(0.92, src.yFraction + 0.04)),
      isLocked: false,
    };
    const next = [...project.layers];
    next.splice(idx + 1, 0, copy);
    return [{ ...project, layers: next }, copy.id];
  },
  deleteLayer(project: DesignProject, layerId: string): DesignProject {
    const filtered = project.layers.filter((l) => l.id !== layerId);
    return filtered.length === project.layers.length ? project : { ...project, layers: filtered };
  },
  toggleLock(project: DesignProject, layerId: string): DesignProject {
    return this.updateLayer(project, layerId, (l) => ({ ...l, isLocked: !l.isLocked }));
  },
  toggleVisibility(project: DesignProject, layerId: string): DesignProject {
    return this.updateLayer(project, layerId, (l) => ({ ...l, isVisible: !l.isVisible }));
  },
};
