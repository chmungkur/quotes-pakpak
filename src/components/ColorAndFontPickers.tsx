import React, { useState } from 'react';
import { X } from 'lucide-react';
import {
  argbToHex,
  CREATOR_FONTS,
  CREATOR_PALETTE_GROUPS,
  FONT_STYLE_GROUPS,
  hexToArgb,
  type ColorPaletteGroupId,
  type CreatorFontId,
  type FontStyleGroup,
} from '../types/design';

export const CategorizedFontPicker: React.FC<{
  selectedFont: CreatorFontId;
  onSelectFont: (font: CreatorFontId) => void;
}> = ({ selectedFont, onSelectFont }) => {
  const [activeGroup, setActiveGroup] = useState<FontStyleGroup | 'ALL'>('ALL');
  const visibleFonts =
    activeGroup === 'ALL'
      ? CREATOR_FONTS
      : CREATOR_FONTS.filter((f) => f.styleGroup === activeGroup);

  return (
    <div className="space-y-2.5">
      <div className="flex items-center justify-between gap-2">
        <span className="text-xs font-bold text-[#1C1714] dark:text-[#F7F2EA]">
          Koleksi Font Pakpak (12 Huruf)
        </span>
        <span className="text-[11px] font-semibold text-[#9E1B1E] dark:text-[#E3BE4B] truncate">
          {CREATOR_FONTS.find((f) => f.id === selectedFont)?.label}
        </span>
      </div>

      <div className="flex gap-1.5 overflow-x-auto no-scrollbar pb-1">
        <button
          type="button"
          onClick={() => setActiveGroup('ALL')}
          className={`shrink-0 px-2.5 py-1 rounded-lg text-xs font-medium border transition ${
            activeGroup === 'ALL'
              ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
              : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
          }`}
        >
          Semua
        </button>
        {FONT_STYLE_GROUPS.map((g) => (
          <button
            key={g.id}
            type="button"
            onClick={() => setActiveGroup(g.id)}
            className={`shrink-0 px-2.5 py-1 rounded-lg text-xs font-medium border transition ${
              activeGroup === g.id
                ? 'bg-[#9E1B1E] text-white border-[#9E1B1E] dark:bg-[#D3383B] dark:border-[#D3383B]'
                : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
            }`}
          >
            {g.label}
          </button>
        ))}
      </div>

      <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
        {visibleFonts.map((f) => {
          const isSelected = f.id === selectedFont;
          return (
            <button
              key={f.id}
              type="button"
              onClick={() => onSelectFont(f.id)}
              className={`shrink-0 w-28 rounded-xl p-2 text-left border transition ${
                isSelected
                  ? 'border-[#9E1B1E] dark:border-[#E3BE4B] bg-[#FDE8E8]/50 dark:bg-[#5A1114]/40'
                  : 'border-[#DCD1C2] dark:border-[#3F352E] bg-white dark:bg-[#1E1916]'
              }`}
            >
              <div
                className="text-base font-medium text-[#1C1714] dark:text-[#F7F2EA] truncate"
                style={{ fontFamily: f.cssFamily }}
              >
                Aa Pakpak
              </div>
              <div className="text-[11px] font-semibold text-[#1C1714] dark:text-[#F7F2EA] truncate mt-0.5">
                {f.label}
              </div>
              <div className="text-[10px] text-[#685B52] dark:text-[#B8ACA2] truncate">
                {FONT_STYLE_GROUPS.find((g) => g.id === f.styleGroup)?.label}
              </div>
            </button>
          );
        })}
      </div>
    </div>
  );
};

export const CategorizedColorPicker: React.FC<{
  title: string;
  selectedArgb: number;
  onSelectArgb: (argb: number) => void;
}> = ({ title, selectedArgb, onSelectArgb }) => {
  const [group, setGroup] = useState<ColorPaletteGroupId>('MERAH');
  const [hexInput, setHexInput] = useState(() => argbToHex(selectedArgb));
  const [showCustomModal, setShowCustomModal] = useState(false);

  const activeColors =
    CREATOR_PALETTE_GROUPS.find((g) => g.id === group)?.colors ?? CREATOR_PALETTE_GROUPS[0].colors;

  const currentHex = argbToHex(selectedArgb);

  return (
    <div className="space-y-2">
      <div className="flex items-center justify-between gap-2">
        <span className="text-xs font-bold text-[#1C1714] dark:text-[#F7F2EA]">{title}</span>
        <div className="flex items-center gap-2">
          <span className="text-[11px] font-mono text-[#685B52] dark:text-[#B8ACA2]">{currentHex}</span>
          <button
            type="button"
            onClick={() => {
              setHexInput(currentHex);
              setShowCustomModal(true);
            }}
            className="inline-flex items-center gap-1.5 rounded-lg border border-[#DCD1C2] dark:border-[#3F352E] px-2 py-1 text-[11px] font-semibold bg-white dark:bg-[#1E1916]"
          >
            <span
              className="w-3.5 h-3.5 rounded-full border border-black/20"
              style={{ backgroundColor: currentHex }}
            />
            Kustom
          </button>
        </div>
      </div>

      <div className="flex gap-1.5 overflow-x-auto no-scrollbar pb-1">
        {CREATOR_PALETTE_GROUPS.map((g) => (
          <button
            key={g.id}
            type="button"
            onClick={() => setGroup(g.id)}
            className={`shrink-0 px-2.5 py-1 rounded-lg text-[11px] font-medium border transition ${
              group === g.id
                ? 'bg-[#1C1714] text-[#FAF6EE] border-[#1C1714] dark:bg-[#E3BE4B] dark:text-[#14110F] dark:border-[#E3BE4B]'
                : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
            }`}
          >
            {g.label}
          </button>
        ))}
      </div>

      <div className="flex flex-wrap gap-2">
        {activeColors.map((c) => {
          const isSelected = (c.argb >>> 0) === (selectedArgb >>> 0);
          const hex = argbToHex(c.argb);
          return (
            <button
              key={c.name}
              type="button"
              title={`${c.name} (${hex})`}
              onClick={() => onSelectArgb(c.argb)}
              className={`w-8 h-8 rounded-full border-2 transition ${
                isSelected
                  ? 'border-[#9E1B1E] dark:border-[#E3BE4B] scale-110 ring-2 ring-[#9E1B1E]/25'
                  : 'border-[#DCD1C2] dark:border-[#3F352E]'
              }`}
              style={{ backgroundColor: hex }}
            />
          );
        })}
      </div>

      {showCustomModal && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={() => setShowCustomModal(false)}
        >
          <div
            className="w-full max-w-xs rounded-2xl bg-white dark:bg-[#1E1916] border border-[#DCD1C2] dark:border-[#3F352E] p-4 space-y-3 shadow-xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between">
              <h4 className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA]">
                Pilih Warna Kustom
              </h4>
              <button
                type="button"
                onClick={() => setShowCustomModal(false)}
                className="p-1 rounded-lg hover:bg-[#F1EAE0] dark:hover:bg-[#28211D]"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <input
              type="color"
              value={hexInput.length === 7 ? hexInput : '#9E1B1E'}
              onChange={(e) => {
                const next = e.target.value.toUpperCase();
                setHexInput(next);
                onSelectArgb(hexToArgb(next, selectedArgb));
              }}
              className="w-full h-14 rounded-xl cursor-pointer border border-[#DCD1C2] dark:border-[#3F352E]"
            />

            <div>
              <label className="block text-[11px] font-medium text-[#685B52] dark:text-[#B8ACA2] mb-1">
                Kode Hex (#RRGGBB)
              </label>
              <input
                type="text"
                value={hexInput}
                onChange={(e) => {
                  const val = e.target.value.toUpperCase();
                  setHexInput(val);
                  if (/^#[0-9A-F]{6}$/.test(val)) {
                    onSelectArgb(hexToArgb(val, selectedArgb));
                  }
                }}
                className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2 text-sm font-mono"
              />
            </div>

            <button
              type="button"
              onClick={() => setShowCustomModal(false)}
              className="w-full rounded-xl bg-[#9E1B1E] dark:bg-[#D3383B] text-white py-2 text-sm font-semibold"
            >
              Terapkan
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
