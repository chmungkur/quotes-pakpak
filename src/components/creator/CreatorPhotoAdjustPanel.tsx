import React from 'react';
import { RotateCcw } from 'lucide-react';
import { PHOTO_FILTERS, type CreatorPhotoFilter } from '../../types/design';

export interface PhotoAdjustValues {
  filter: CreatorPhotoFilter;
  brightness: number;
  contrast: number;
  saturation: number;
  exposure: number;
  temperature: number;
  sharpness: number;
  vignette: number;
}

export const CreatorPhotoAdjustPanel: React.FC<{
  title: string;
  values: PhotoAdjustValues;
  onChange: (next: PhotoAdjustValues) => void;
}> = ({ title, values, onChange }) => {
  const sliders: {
    key: keyof Omit<PhotoAdjustValues, 'filter'>;
    label: string;
    min: number;
    max: number;
    step: number;
    format: (v: number) => string;
  }[] = [
    {
      key: 'brightness',
      label: 'Kecerahan',
      min: -0.5,
      max: 0.5,
      step: 0.02,
      format: (v) => `${v >= 0 ? '+' : ''}${Math.round(v * 100)}`,
    },
    {
      key: 'contrast',
      label: 'Kontras',
      min: 0.5,
      max: 1.7,
      step: 0.02,
      format: (v) => `${Math.round(v * 100)}%`,
    },
    {
      key: 'saturation',
      label: 'Saturasi',
      min: 0,
      max: 2,
      step: 0.02,
      format: (v) => `${Math.round(v * 100)}%`,
    },
    {
      key: 'exposure',
      label: 'Exposure',
      min: -0.7,
      max: 0.7,
      step: 0.02,
      format: (v) => `${v >= 0 ? '+' : ''}${v.toFixed(2)}`,
    },
    {
      key: 'temperature',
      label: 'Temperatur Warna',
      min: -0.6,
      max: 0.6,
      step: 0.02,
      format: (v) => `${v >= 0 ? '+' : ''}${Math.round(v * 100)}`,
    },
    {
      key: 'sharpness',
      label: 'Ketajaman',
      min: 0,
      max: 1,
      step: 0.02,
      format: (v) => `${Math.round(v * 100)}%`,
    },
    {
      key: 'vignette',
      label: 'Vignette Gelap',
      min: 0,
      max: 1,
      step: 0.02,
      format: (v) => `${Math.round(v * 100)}%`,
    },
  ];

  const handleReset = () => {
    onChange({
      filter: 'NONE',
      brightness: 0,
      contrast: 1,
      saturation: 1,
      exposure: 0,
      temperature: 0,
      sharpness: 0,
      vignette: 0,
    });
  };

  return (
    <div className="space-y-3 rounded-2xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] p-3">
      <div className="flex items-center justify-between gap-2">
        <span className="text-xs font-bold text-[#1C1714] dark:text-[#F7F2EA]">{title}</span>
        <button
          type="button"
          onClick={handleReset}
          className="inline-flex items-center gap-1 text-[11px] font-semibold text-[#9E1B1E] dark:text-[#E3BE4B]"
        >
          <RotateCcw className="w-3 h-3" />
          Reset Foto
        </button>
      </div>

      {/* Preset Filters */}
      <div className="flex gap-1.5 overflow-x-auto no-scrollbar pb-1">
        {PHOTO_FILTERS.map((f) => (
          <button
            key={f.id}
            type="button"
            onClick={() => onChange({ ...values, filter: f.id })}
            className={`shrink-0 px-2.5 py-1 rounded-lg text-xs font-semibold border ${
              values.filter === f.id
                ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                : 'bg-white dark:bg-[#1E1916] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
            }`}
          >
            {f.label}
          </button>
        ))}
      </div>

      {/* Sliders */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-x-4 gap-y-2">
        {sliders.map((sl) => (
          <div key={sl.key} className="space-y-0.5">
            <div className="flex justify-between text-[11px]">
              <span className="font-medium text-[#685B52] dark:text-[#B8ACA2]">{sl.label}</span>
              <span className="font-mono tabular-nums text-[#1C1714] dark:text-[#F7F2EA]">
                {sl.format(values[sl.key])}
              </span>
            </div>
            <input
              type="range"
              min={sl.min}
              max={sl.max}
              step={sl.step}
              value={values[sl.key]}
              onChange={(e) => onChange({ ...values, [sl.key]: Number(e.target.value) })}
              className="w-full accent-[#9E1B1E]"
            />
          </div>
        ))}
      </div>
    </div>
  );
};
