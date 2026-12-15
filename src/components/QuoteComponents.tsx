import React from 'react';
import {
  CheckCircle2,
  Clock,
  Copy,
  Heart,
  Image as ImageIcon,
  Share2,
} from 'lucide-react';
import {
  getMainCategoryMeta,
  getSubCategoryMeta,
  type QuoteEntity,
  type VerificationStatusCode,
} from '../types/pakpak';
import { PakpakOlesBorder } from './PakpakOrnaments';

export const VerificationBadge: React.FC<{ status: VerificationStatusCode }> = ({ status }) => {
  const isVerified = status === 'TERVERIFIKASI';
  return (
    <span
      className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-[11px] font-semibold tracking-tight whitespace-nowrap shrink-0 ${
        isVerified
          ? 'bg-[#1E6B43]/12 text-[#1E6B43] dark:bg-[#6BD69B]/15 dark:text-[#6BD69B]'
          : 'bg-[#A9670C]/12 text-[#A9670C] dark:bg-[#F6BF58]/15 dark:text-[#F6BF58]'
      }`}
    >
      {isVerified ? <CheckCircle2 className="w-3.5 h-3.5" /> : <Clock className="w-3.5 h-3.5" />}
      {isVerified ? 'Terverifikasi' : 'Belum Terverifikasi'}
    </span>
  );
};

interface QuoteCardProps {
  quote: QuoteEntity;
  onClick: () => void;
  onToggleFavorite: () => void;
  onCopy: () => void;
  onShare: () => void;
  onCreatePoster: () => void;
  showOlesBorder?: boolean;
}

export const QuoteCard: React.FC<QuoteCardProps> = ({
  quote,
  onClick,
  onToggleFavorite,
  onCopy,
  onShare,
  onCreatePoster,
  showOlesBorder = false,
}) => {
  const mainMeta = getMainCategoryMeta(quote.mainCategory);
  const subMeta = getSubCategoryMeta(quote.subCategory);
  const hasTranslation = quote.indonesianTranslation.trim().length > 0;

  return (
    <article
      onClick={onClick}
      className="group cursor-pointer rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] overflow-hidden shadow-xs hover:border-[#9E1B1E]/50 dark:hover:border-[#E3BE4B]/50 transition-colors"
    >
      {showOlesBorder && <PakpakOlesBorder height={6} />}
      <div className="p-4 sm:p-5 space-y-3">
        {/* Top Meta Row */}
        <div className="flex items-center justify-between gap-2">
          <div className="min-w-0 flex items-center gap-1.5 text-xs">
            <span className="font-semibold text-[#9E1B1E] dark:text-[#E3BE4B] truncate">
              {mainMeta.shortLabel}
            </span>
            <span className="text-[#685B52] dark:text-[#B8ACA2]">•</span>
            <span className="text-[#685B52] dark:text-[#B8ACA2] truncate">{subMeta.displayName}</span>
          </div>
          <VerificationBadge status={quote.verificationStatus} />
        </div>

        {/* Title */}
        {quote.title && (
          <h3 className="text-sm font-semibold text-[#685B52] dark:text-[#B8ACA2] leading-snug">
            {quote.title}
          </h3>
        )}

        {/* Pakpak Text */}
        <blockquote className="font-pakpak-quote text-[17px] sm:text-lg font-medium text-[#1C1714] dark:text-[#F7F2EA] leading-relaxed whitespace-pre-line">
          “{quote.pakpakText}”
        </blockquote>

        {/* Indonesian Translation */}
        {hasTranslation && (
          <p className="text-sm text-[#685B52] dark:text-[#B8ACA2] leading-relaxed whitespace-pre-line border-t border-[#DCD1C2]/60 dark:border-[#3F352E]/60 pt-2.5">
            {quote.indonesianTranslation}
          </p>
        )}

        {/* Actions Row */}
        <div
          className="flex flex-wrap items-center justify-between gap-2 pt-1 border-t border-[#DCD1C2]/50 dark:border-[#3F352E]/50"
          onClick={(e) => e.stopPropagation()}
        >
          <div className="flex items-center gap-1">
            <button
              type="button"
              onClick={onToggleFavorite}
              aria-label={quote.isFavorite ? 'Hapus dari favorit' : 'Simpan ke favorit'}
              className={`min-h-[40px] min-w-[40px] inline-flex items-center justify-center rounded-xl transition-colors ${
                quote.isFavorite
                  ? 'text-[#9E1B1E] dark:text-[#D3383B] bg-[#FDE8E8] dark:bg-[#5A1114]/60'
                  : 'text-[#685B52] dark:text-[#B8ACA2] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]'
              }`}
            >
              <Heart className={`w-4 h-4 ${quote.isFavorite ? 'fill-current' : ''}`} />
            </button>
            <button
              type="button"
              onClick={onCopy}
              aria-label="Salin kutipan"
              className="min-h-[40px] min-w-[40px] inline-flex items-center justify-center rounded-xl text-[#685B52] dark:text-[#B8ACA2] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D] transition-colors"
            >
              <Copy className="w-4 h-4" />
            </button>
            <button
              type="button"
              onClick={onShare}
              aria-label="Bagikan kutipan"
              className="min-h-[40px] min-w-[40px] inline-flex items-center justify-center rounded-xl text-[#685B52] dark:text-[#B8ACA2] hover:bg-[#F1EAE0] dark:hover:bg-[#28211D] transition-colors"
            >
              <Share2 className="w-4 h-4" />
            </button>
          </div>

          <button
            type="button"
            onClick={onCreatePoster}
            className="min-h-[40px] inline-flex items-center gap-1.5 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] px-3 py-1.5 text-xs font-semibold hover:brightness-95 transition whitespace-nowrap"
          >
            <ImageIcon className="w-3.5 h-3.5 shrink-0" />
            Buat Poster
          </button>
        </div>
      </div>
    </article>
  );
};
