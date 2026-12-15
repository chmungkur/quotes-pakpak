import React, { useState } from 'react';
import {
  AlignCenter,
  AlignLeft,
  AlignRight,
  ArrowDown,
  ArrowUp,
  Copy,
  Eye,
  EyeOff,
  FlipHorizontal2,
  FlipVertical2,
  Image as ImageIcon,
  Lock,
  Maximize2,
  Plus,
  Quote as QuoteIcon,
  RotateCw,
  Save,
  Sparkles,
  Trash2,
  Type,
  Unlock,
} from 'lucide-react';
import { computeSafeExportScale } from '../../canvas/designRenderer';
import { CategorizedColorPicker, CategorizedFontPicker } from '../ColorAndFontPickers';
import { CreatorPhotoAdjustPanel } from './CreatorPhotoAdjustPanel';
import {
  argbToHex,
  BLEND_MODES,
  CANVAS_RATIOS,
  COLOR_COMBINATIONS,
  CREATOR_TEXTURES,
  CROP_PRESETS,
  DesignProjectOps,
  EXPORT_FORMATS,
  EXPORT_RESOLUTIONS,
  getCanvasRatioMeta,
  GRADIENT_PRESETS,
  ORNAMENT_CATEGORIES,
  PAKPAK_ORNAMENTS,
  type BackgroundMode,
  type CreatorInspectorTab,
  type CreatorTextAlign,
  type DesignLayer,
  type DesignProject,
  type ExportFormatId,
  type ExportResolutionId,
  type ImageLayer,
  type OrnamentCategoryId,
  type OrnamentLayer,
  type PakpakOrnamentElementId,
  type TextLayer,
} from '../../types/design';

export const CreatorInspectorPanels: React.FC<{
  activeTab: CreatorInspectorTab;
  project: DesignProject;
  selectedLayer: DesignLayer | null;
  selectedLayerId: string | null;
  exportResolution: ExportResolutionId;
  exportFormat: ExportFormatId;
  jpgQuality: number;
  onChangeProject: (updater: (prev: DesignProject) => DesignProject) => void;
  onSelectLayer: (layerId: string | null) => void;
  onAddTextLayer: () => void;
  onTriggerAddImageLayer: () => void;
  onOpenQuotePicker: () => void;
  onAddOrnamentLayer: (elementId: PakpakOrnamentElementId) => void;
  onTriggerPickBgPhoto: () => void;
  onTriggerReplaceImageLayer: (layerId: string) => void;
  onOpenEditTextModal: (layerId: string) => void;
  onChangeExportResolution: (res: ExportResolutionId) => void;
  onChangeExportFormat: (fmt: ExportFormatId) => void;
  onChangeJpgQuality: (q: number) => void;
  onOpenFullscreen: () => void;
  onOpenSaveDialog: () => void;
}> = ({
  activeTab,
  project,
  selectedLayer,
  selectedLayerId,
  exportResolution,
  exportFormat,
  jpgQuality,
  onChangeProject,
  onSelectLayer,
  onAddTextLayer,
  onTriggerAddImageLayer,
  onOpenQuotePicker,
  onAddOrnamentLayer,
  onTriggerPickBgPhoto,
  onTriggerReplaceImageLayer,
  onOpenEditTextModal,
  onChangeExportResolution,
  onChangeExportFormat,
  onChangeJpgQuality,
  onOpenFullscreen,
  onOpenSaveDialog,
}) => {
  const [ornamentCat, setOrnamentCat] = useState<OrnamentCategoryId>('PAKPAK');

  const updateSelectedLayer = (updater: (layer: DesignLayer) => DesignLayer) => {
    if (!selectedLayerId) return;
    onChangeProject((p) => DesignProjectOps.updateLayer(p, selectedLayerId, updater));
  };

  if (activeTab === 'ADD') {
    const ornaments = PAKPAK_ORNAMENTS.filter((o) => o.category === ornamentCat);
    return (
      <div className="space-y-4">
        <div className="grid grid-cols-3 gap-2.5">
          <button
            type="button"
            onClick={onAddTextLayer}
            className="rounded-2xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] p-3 flex flex-col items-center gap-1.5 hover:border-[#9E1B1E]"
          >
            <Type className="w-5 h-5 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            <span className="text-xs font-bold">+ Teks</span>
          </button>
          <button
            type="button"
            onClick={onTriggerAddImageLayer}
            className="rounded-2xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] p-3 flex flex-col items-center gap-1.5 hover:border-[#9E1B1E]"
          >
            <ImageIcon className="w-5 h-5 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            <span className="text-xs font-bold">+ Foto</span>
          </button>
          <button
            type="button"
            onClick={onOpenQuotePicker}
            className="rounded-2xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] p-3 flex flex-col items-center gap-1.5 hover:border-[#9E1B1E]"
          >
            <QuoteIcon className="w-5 h-5 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            <span className="text-xs font-bold">Kutipan</span>
          </button>
        </div>

        <div className="space-y-2.5">
          <div className="flex items-center gap-1.5 text-xs font-bold">
            <Sparkles className="w-4 h-4 text-[#9E1B1E] dark:text-[#E3BE4B]" />
            Ornamen, Bingkai &amp; Stiker Pakpak (31 Elemen)
          </div>
          <div className="flex gap-1.5 overflow-x-auto no-scrollbar pb-1">
            {ORNAMENT_CATEGORIES.map((cat) => (
              <button
                key={cat.id}
                type="button"
                onClick={() => setOrnamentCat(cat.id)}
                className={`shrink-0 px-3 py-1.5 rounded-xl text-xs font-semibold border ${
                  ornamentCat === cat.id
                    ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                    : 'bg-[#FAF6EE] dark:bg-[#14110F] text-[#685B52] dark:text-[#B8ACA2] border-[#DCD1C2] dark:border-[#3F352E]'
                }`}
              >
                {cat.label}
              </button>
            ))}
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
            {ornaments.map((orn) => (
              <button
                key={orn.id}
                type="button"
                onClick={() => onAddOrnamentLayer(orn.id)}
                className="rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2.5 text-left hover:border-[#9E1B1E] flex items-center gap-2"
              >
                <span
                  className="w-3.5 h-3.5 rounded-full shrink-0 border border-black/20"
                  style={{ backgroundColor: argbToHex(orn.defaultPrimaryColor) }}
                />
                <span className="text-xs font-semibold truncate">{orn.label}</span>
              </button>
            ))}
          </div>
        </div>
      </div>
    );
  }

  if (activeTab === 'BACKGROUND') {
    const bg = project.background;
    return (
      <div className="space-y-4">
        {/* Canvas Ratios */}
        <div className="space-y-1.5">
          <span className="text-xs font-bold">Rasio Kanvas</span>
          <div className="grid grid-cols-4 gap-2">
            {CANVAS_RATIOS.map((r) => (
              <button
                key={r.id}
                type="button"
                onClick={() => onChangeProject((p) => ({ ...p, canvasRatio: r.id }))}
                className={`py-2 rounded-xl text-xs font-bold border ${
                  project.canvasRatio === r.id
                    ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                    : 'bg-[#FAF6EE] dark:bg-[#14110F] border-[#DCD1C2] dark:border-[#3F352E]'
                }`}
              >
                {r.shortLabel}
              </button>
            ))}
          </div>
        </div>

        {/* Color Combinations */}
        <div className="space-y-1.5">
          <span className="text-xs font-bold">Kombinasi Warna Cepat</span>
          <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
            {COLOR_COMBINATIONS.map((combo) => (
              <button
                key={combo.name}
                type="button"
                onClick={() =>
                  onChangeProject((p) => ({
                    ...p,
                    background: {
                      ...p.background,
                      mode: 'GRADIENT',
                      gradientStartArgb: combo.bgStartArgb,
                      gradientEndArgb: combo.bgEndArgb,
                    },
                  }))
                }
                className="shrink-0 w-24 rounded-xl overflow-hidden border border-[#DCD1C2] dark:border-[#3F352E] text-left"
              >
                <div
                  className="h-9"
                  style={{
                    background: `linear-gradient(135deg, ${argbToHex(combo.bgStartArgb)}, ${argbToHex(combo.bgEndArgb)})`,
                  }}
                />
                <div className="p-1.5 bg-[#FAF6EE] dark:bg-[#14110F] text-[10px] font-bold truncate">
                  {combo.name}
                </div>
              </button>
            ))}
          </div>
        </div>

        {/* Mode Selector */}
        <div className="space-y-1.5">
          <span className="text-xs font-bold">Jenis Latar Belakang</span>
          <div className="grid grid-cols-3 gap-2">
            {(
              [
                { id: 'SOLID' as BackgroundMode, label: 'Warna Polos' },
                { id: 'GRADIENT' as BackgroundMode, label: 'Gradasi' },
                { id: 'IMAGE' as BackgroundMode, label: 'Foto Latar' },
              ] as const
            ).map((m) => (
              <button
                key={m.id}
                type="button"
                onClick={() => {
                  if (m.id === 'IMAGE' && !bg.imageLocalPath) {
                    onTriggerPickBgPhoto();
                  } else {
                    onChangeProject((p) => ({ ...p, background: { ...p.background, mode: m.id } }));
                  }
                }}
                className={`py-2 rounded-xl text-xs font-bold border ${
                  bg.mode === m.id
                    ? 'bg-[#1C1714] text-[#FAF6EE] dark:bg-[#E3BE4B] dark:text-[#14110F]'
                    : 'bg-[#FAF6EE] dark:bg-[#14110F] border-[#DCD1C2] dark:border-[#3F352E]'
                }`}
              >
                {m.label}
              </button>
            ))}
          </div>
        </div>

        {bg.mode === 'SOLID' && (
          <CategorizedColorPicker
            title="Warna Latar Polos"
            selectedArgb={bg.solidColorArgb}
            onSelectArgb={(argb) =>
              onChangeProject((p) => ({ ...p, background: { ...p.background, solidColorArgb: argb } }))
            }
          />
        )}

        {bg.mode === 'GRADIENT' && (
          <div className="space-y-3">
            <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
              {GRADIENT_PRESETS.map((gp) => (
                <button
                  key={gp.name}
                  type="button"
                  onClick={() =>
                    onChangeProject((p) => ({
                      ...p,
                      background: {
                        ...p.background,
                        gradientStartArgb: gp.startArgb,
                        gradientEndArgb: gp.endArgb,
                      },
                    }))
                  }
                  className="shrink-0 w-24 rounded-xl overflow-hidden border border-[#DCD1C2] dark:border-[#3F352E] text-left"
                >
                  <div
                    className="h-8"
                    style={{
                      background: `linear-gradient(135deg, ${argbToHex(gp.startArgb)}, ${argbToHex(gp.endArgb)})`,
                    }}
                  />
                  <div className="p-1 text-[10px] font-semibold truncate bg-[#FAF6EE] dark:bg-[#14110F]">
                    {gp.name}
                  </div>
                </button>
              ))}
            </div>
            <div>
              <div className="flex justify-between text-xs mb-1">
                <span className="font-bold">Sudut Gradasi</span>
                <span className="font-mono tabular-nums">{Math.round(bg.gradientAngleDeg)}°</span>
              </div>
              <input
                type="range"
                min={0}
                max={360}
                value={bg.gradientAngleDeg}
                onChange={(e) =>
                  onChangeProject((p) => ({
                    ...p,
                    background: { ...p.background, gradientAngleDeg: Number(e.target.value) },
                  }))
                }
                className="w-full accent-[#9E1B1E]"
              />
            </div>
            <CategorizedColorPicker
              title="Warna Awal Gradasi"
              selectedArgb={bg.gradientStartArgb}
              onSelectArgb={(argb) =>
                onChangeProject((p) => ({ ...p, background: { ...p.background, gradientStartArgb: argb } }))
              }
            />
            <CategorizedColorPicker
              title="Warna Akhir Gradasi"
              selectedArgb={bg.gradientEndArgb}
              onSelectArgb={(argb) =>
                onChangeProject((p) => ({ ...p, background: { ...p.background, gradientEndArgb: argb } }))
              }
            />
          </div>
        )}

        {bg.mode === 'IMAGE' && (
          <div className="space-y-3">
            <button
              type="button"
              onClick={onTriggerPickBgPhoto}
              className="w-full py-2.5 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] text-xs font-bold"
            >
              Ganti Foto Latar
            </button>

            <div className="grid grid-cols-2 gap-3">
              {[
                { label: 'Zoom Foto', key: 'imageScale' as const, min: 1, max: 3, step: 0.05 },
                { label: 'Rotasi Foto', key: 'imageRotationDeg' as const, min: -180, max: 180, step: 1 },
                { label: 'Geser Kiri/Kanan', key: 'imageOffsetXFraction' as const, min: -0.45, max: 0.45, step: 0.02 },
                { label: 'Geser Atas/Bawah', key: 'imageOffsetYFraction' as const, min: -0.45, max: 0.45, step: 0.02 },
                { label: 'Redupkan Latar', key: 'imageDimmerAlpha' as const, min: 0, max: 0.85, step: 0.02 },
                { label: 'Efek Blur', key: 'imageBlurAmount' as const, min: 0, max: 1, step: 0.02 },
              ].map((ctrl) => (
                <div key={ctrl.key}>
                  <div className="flex justify-between text-[11px]">
                    <span className="font-medium">{ctrl.label}</span>
                    <span className="font-mono tabular-nums">{bg[ctrl.key].toFixed(2)}</span>
                  </div>
                  <input
                    type="range"
                    min={ctrl.min}
                    max={ctrl.max}
                    step={ctrl.step}
                    value={bg[ctrl.key]}
                    onChange={(e) =>
                      onChangeProject((p) => ({
                        ...p,
                        background: { ...p.background, [ctrl.key]: Number(e.target.value) },
                      }))
                    }
                    className="w-full accent-[#9E1B1E]"
                  />
                </div>
              ))}
            </div>

            <CreatorPhotoAdjustPanel
              title="Penyesuaian Foto Latar"
              values={{
                filter: bg.imageFilter,
                brightness: bg.imageBrightness,
                contrast: bg.imageContrast,
                saturation: bg.imageSaturation,
                exposure: bg.imageExposure,
                temperature: bg.imageTemperature,
                sharpness: bg.imageSharpness,
                vignette: bg.imageVignette,
              }}
              onChange={(next) =>
                onChangeProject((p) => ({
                  ...p,
                  background: {
                    ...p.background,
                    imageFilter: next.filter,
                    imageBrightness: next.brightness,
                    imageContrast: next.contrast,
                    imageSaturation: next.saturation,
                    imageExposure: next.exposure,
                    imageTemperature: next.temperature,
                    imageSharpness: next.sharpness,
                    imageVignette: next.vignette,
                  },
                }))
              }
            />
          </div>
        )}

        {/* Texture Overlay */}
        <div className="space-y-2 pt-2 border-t border-[#DCD1C2]/60 dark:border-[#3F352E]/60">
          <span className="text-xs font-bold">Tekstur Kanvas</span>
          <div className="flex gap-1.5 overflow-x-auto no-scrollbar pb-1">
            {CREATOR_TEXTURES.map((tex) => (
              <button
                key={tex.id}
                type="button"
                onClick={() =>
                  onChangeProject((p) => ({ ...p, background: { ...p.background, texturePattern: tex.id } }))
                }
                className={`shrink-0 px-3 py-1.5 rounded-xl text-xs font-semibold border ${
                  bg.texturePattern === tex.id
                    ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                    : 'bg-[#FAF6EE] dark:bg-[#14110F] border-[#DCD1C2] dark:border-[#3F352E]'
                }`}
              >
                {tex.label}
              </button>
            ))}
          </div>
          {bg.texturePattern !== 'NONE' && (
            <div>
              <div className="flex justify-between text-[11px]">
                <span>Intensitas Tekstur</span>
                <span className="font-mono tabular-nums">{Math.round(bg.textureAlpha * 100)}%</span>
              </div>
              <input
                type="range"
                min={0.05}
                max={0.6}
                step={0.02}
                value={bg.textureAlpha}
                onChange={(e) =>
                  onChangeProject((p) => ({
                    ...p,
                    background: { ...p.background, textureAlpha: Number(e.target.value) },
                  }))
                }
                className="w-full accent-[#9E1B1E]"
              />
            </div>
          )}
        </div>
      </div>
    );
  }

  if (activeTab === 'OBJECT') {
    if (!selectedLayer) {
      return (
        <div className="py-8 text-center space-y-2">
          <p className="text-sm font-bold text-[#1C1714] dark:text-[#F7F2EA]">
            Belum Ada Objek Dipilih
          </p>
          <p className="text-xs text-[#685B52] dark:text-[#B8ACA2]">
            Ketuk teks, foto, atau ornamen pada kanvas atau tab Layer untuk menyuntingnya.
          </p>
        </div>
      );
    }

    return (
      <div className="space-y-4">
        {/* Layer Header: Rename + Quick Actions */}
        <div className="flex flex-wrap items-center gap-2">
          <input
            type="text"
            value={selectedLayer.name}
            onChange={(e) => updateSelectedLayer((l) => ({ ...l, name: e.target.value }))}
            className="flex-1 min-w-[140px] rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-1.5 text-xs font-bold"
          />
          <button
            type="button"
            onClick={() => onChangeProject((p) => DesignProjectOps.toggleLock(p, selectedLayer.id))}
            title={selectedLayer.isLocked ? 'Buka Kunci' : 'Kunci Layer'}
            className="p-2 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E]"
          >
            {selectedLayer.isLocked ? <Lock className="w-4 h-4 text-[#BA1A1A]" /> : <Unlock className="w-4 h-4" />}
          </button>
          <button
            type="button"
            onClick={() => {
              onChangeProject((p) => {
                const [nextProj, newId] = DesignProjectOps.duplicateLayer(p, selectedLayer.id);
                if (newId) onSelectLayer(newId);
                return nextProj;
              });
            }}
            title="Duplikasi Layer"
            className="p-2 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E]"
          >
            <Copy className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={() => {
              const id = selectedLayer.id;
              onChangeProject((p) => DesignProjectOps.deleteLayer(p, id));
              onSelectLayer(null);
            }}
            title="Hapus Layer"
            className="p-2 rounded-xl border border-[#BA1A1A]/40 text-[#BA1A1A]"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>

        {/* TEXT LAYER CONTROLS */}
        {selectedLayer.type === 'TEXT' && (
          <TextLayerControls
            layer={selectedLayer}
            onOpenEditModal={() => onOpenEditTextModal(selectedLayer.id)}
            onUpdate={(fn) => updateSelectedLayer((l) => (l.type === 'TEXT' ? fn(l) : l))}
          />
        )}

        {/* IMAGE LAYER CONTROLS */}
        {selectedLayer.type === 'IMAGE' && (
          <ImageLayerControls
            layer={selectedLayer}
            onReplace={() => onTriggerReplaceImageLayer(selectedLayer.id)}
            onUpdate={(fn) => updateSelectedLayer((l) => (l.type === 'IMAGE' ? fn(l) : l))}
          />
        )}

        {/* ORNAMENT LAYER CONTROLS */}
        {selectedLayer.type === 'ORNAMENT' && (
          <OrnamentLayerControls
            layer={selectedLayer}
            onUpdate={(fn) => updateSelectedLayer((l) => (l.type === 'ORNAMENT' ? fn(l) : l))}
          />
        )}

        {/* Shared Transform & Alignment */}
        <div className="space-y-3 pt-3 border-t border-[#DCD1C2]/60 dark:border-[#3F352E]/60">
          <span className="text-xs font-bold">Perataan &amp; Transformasi Layer</span>
          <div className="grid grid-cols-6 gap-1.5">
            {(
              [
                { label: 'Kiri', h: 'LEFT' as const },
                { label: 'Tengah H', h: 'CENTER' as const },
                { label: 'Kanan', h: 'RIGHT' as const },
              ] as const
            ).map((b) => (
              <button
                key={b.label}
                type="button"
                onClick={() =>
                  onChangeProject((p) => DesignProjectOps.alignLayer(p, selectedLayer.id, b.h, undefined))
                }
                className="py-1.5 rounded-lg border border-[#DCD1C2] dark:border-[#3F352E] text-[10px] font-semibold"
              >
                {b.label}
              </button>
            ))}
            {(
              [
                { label: 'Atas', v: 'TOP' as const },
                { label: 'Tengah V', v: 'CENTER' as const },
                { label: 'Bawah', v: 'BOTTOM' as const },
              ] as const
            ).map((b) => (
              <button
                key={b.label}
                type="button"
                onClick={() =>
                  onChangeProject((p) => DesignProjectOps.alignLayer(p, selectedLayer.id, undefined, b.v))
                }
                className="py-1.5 rounded-lg border border-[#DCD1C2] dark:border-[#3F352E] text-[10px] font-semibold"
              >
                {b.label}
              </button>
            ))}
          </div>

          <div className="grid grid-cols-3 gap-3">
            <div>
              <div className="flex justify-between text-[11px]">
                <span>Skala</span>
                <span className="font-mono tabular-nums">{selectedLayer.scale.toFixed(2)}x</span>
              </div>
              <input
                type="range"
                min={0.3}
                max={3}
                step={0.05}
                value={selectedLayer.scale}
                onChange={(e) => updateSelectedLayer((l) => ({ ...l, scale: Number(e.target.value) }))}
                className="w-full accent-[#9E1B1E]"
              />
            </div>
            <div>
              <div className="flex justify-between text-[11px]">
                <span>Rotasi</span>
                <span className="font-mono tabular-nums">{Math.round(selectedLayer.rotationDeg)}°</span>
              </div>
              <input
                type="range"
                min={-180}
                max={180}
                step={1}
                value={selectedLayer.rotationDeg}
                onChange={(e) =>
                  updateSelectedLayer((l) => ({ ...l, rotationDeg: Number(e.target.value) }))
                }
                className="w-full accent-[#9E1B1E]"
              />
            </div>
            <div>
              <div className="flex justify-between text-[11px]">
                <span>Opasitas</span>
                <span className="font-mono tabular-nums">{Math.round(selectedLayer.opacity * 100)}%</span>
              </div>
              <input
                type="range"
                min={0.1}
                max={1}
                step={0.02}
                value={selectedLayer.opacity}
                onChange={(e) => updateSelectedLayer((l) => ({ ...l, opacity: Number(e.target.value) }))}
                className="w-full accent-[#9E1B1E]"
              />
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (activeTab === 'LAYERS') {
    const reversed = [...project.layers].reverse();
    return (
      <div className="space-y-2.5">
        <div className="flex items-center justify-between">
          <span className="text-xs font-bold">Susunan Layer ({project.layers.length})</span>
          <button
            type="button"
            onClick={onAddTextLayer}
            className="inline-flex items-center gap-1 text-xs font-bold text-[#9E1B1E] dark:text-[#E3BE4B]"
          >
            <Plus className="w-3.5 h-3.5" />
            Tambah Teks
          </button>
        </div>

        {reversed.length === 0 ? (
          <p className="text-xs text-[#685B52] dark:text-[#B8ACA2] py-6 text-center">
            Kanvas belum memiliki layer. Tambahkan Teks, Foto, atau Ornamen di tab Tambah.
          </p>
        ) : (
          <div className="space-y-2 max-h-72 overflow-y-auto">
            {reversed.map((l) => {
              const selected = l.id === selectedLayerId;
              return (
                <div
                  key={l.id}
                  onClick={() => onSelectLayer(l.id)}
                  className={`cursor-pointer rounded-xl border p-2.5 flex items-center justify-between gap-2 ${
                    selected
                      ? 'border-[#9E1B1E] dark:border-[#E3BE4B] bg-[#FDE8E8]/50 dark:bg-[#5A1114]/40'
                      : 'border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F]'
                  }`}
                >
                  <div className="min-w-0 flex-1">
                    <div className="text-xs font-bold truncate">{l.name}</div>
                    <div className="text-[10px] text-[#685B52] dark:text-[#B8ACA2]">
                      {l.type === 'TEXT' ? 'Teks' : l.type === 'IMAGE' ? 'Foto' : 'Ornamen'}
                    </div>
                  </div>
                  <div className="flex items-center gap-1" onClick={(e) => e.stopPropagation()}>
                    <button
                      type="button"
                      onClick={() => onChangeProject((p) => DesignProjectOps.bringForward(p, l.id))}
                      title="Naikkan Layer"
                      className="p-1.5 rounded-lg hover:bg-black/10 dark:hover:bg-white/10"
                    >
                      <ArrowUp className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() => onChangeProject((p) => DesignProjectOps.sendBackward(p, l.id))}
                      title="Turunkan Layer"
                      className="p-1.5 rounded-lg hover:bg-black/10 dark:hover:bg-white/10"
                    >
                      <ArrowDown className="w-3.5 h-3.5" />
                    </button>
                    <button
                      type="button"
                      onClick={() => onChangeProject((p) => DesignProjectOps.toggleVisibility(p, l.id))}
                      title="Tampilkan / Sembunyikan"
                      className="p-1.5 rounded-lg hover:bg-black/10 dark:hover:bg-white/10"
                    >
                      {l.isVisible ? <Eye className="w-3.5 h-3.5" /> : <EyeOff className="w-3.5 h-3.5 text-[#685B52]" />}
                    </button>
                    <button
                      type="button"
                      onClick={() => onChangeProject((p) => DesignProjectOps.toggleLock(p, l.id))}
                      title="Kunci / Buka"
                      className="p-1.5 rounded-lg hover:bg-black/10 dark:hover:bg-white/10"
                    >
                      {l.isLocked ? <Lock className="w-3.5 h-3.5 text-[#BA1A1A]" /> : <Unlock className="w-3.5 h-3.5" />}
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    );
  }

  // EXPORT TAB
  const ratio = getCanvasRatioMeta(project.canvasRatio);
  return (
    <div className="space-y-4">
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <label className="flex items-center justify-between rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] p-3 text-xs font-semibold cursor-pointer">
          <span>Logo Atas Quotes Pakpak</span>
          <input
            type="checkbox"
            checked={project.showTopPakpakLogo}
            onChange={(e) => onChangeProject((p) => ({ ...p, showTopPakpakLogo: e.target.checked }))}
            className="w-4 h-4 accent-[#9E1B1E]"
          />
        </label>
        <label className="flex items-center justify-between rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] p-3 text-xs font-semibold cursor-pointer">
          <span>Watermark Bawah</span>
          <input
            type="checkbox"
            checked={project.showBottomWatermark}
            onChange={(e) => onChangeProject((p) => ({ ...p, showBottomWatermark: e.target.checked }))}
            className="w-4 h-4 accent-[#9E1B1E]"
          />
        </label>
      </div>

      {/* Format */}
      <div className="space-y-1.5">
        <span className="text-xs font-bold">Format Berkas Ekspor</span>
        <div className="grid grid-cols-2 gap-2">
          {EXPORT_FORMATS.map((f) => (
            <button
              key={f.id}
              type="button"
              onClick={() => onChangeExportFormat(f.id)}
              className={`py-2 px-3 rounded-xl text-xs font-bold border ${
                exportFormat === f.id
                  ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                  : 'bg-[#FAF6EE] dark:bg-[#14110F] border-[#DCD1C2] dark:border-[#3F352E]'
              }`}
            >
              {f.label}
            </button>
          ))}
        </div>
        {exportFormat === 'JPG' && (
          <div className="pt-1">
            <div className="flex justify-between text-[11px]">
              <span>Kualitas JPG</span>
              <span className="font-mono tabular-nums">{jpgQuality}%</span>
            </div>
            <input
              type="range"
              min={75}
              max={100}
              value={jpgQuality}
              onChange={(e) => onChangeJpgQuality(Number(e.target.value))}
              className="w-full accent-[#9E1B1E]"
            />
          </div>
        )}
      </div>

      {/* Resolution */}
      <div className="space-y-1.5">
        <span className="text-xs font-bold">Resolusi Output</span>
        <div className="grid grid-cols-3 gap-2">
          {EXPORT_RESOLUTIONS.map((res) => {
            const safeScale = computeSafeExportScale(project.canvasRatio, res.scaleMultiplier);
            const w = Math.round(ratio.widthPx * safeScale);
            const h = Math.round(ratio.heightPx * safeScale);
            return (
              <button
                key={res.id}
                type="button"
                onClick={() => onChangeExportResolution(res.id)}
                className={`py-2 px-2 rounded-xl border text-center ${
                  exportResolution === res.id
                    ? 'bg-[#1C1714] text-[#FAF6EE] dark:bg-[#E3BE4B] dark:text-[#14110F]'
                    : 'bg-[#FAF6EE] dark:bg-[#14110F] border-[#DCD1C2] dark:border-[#3F352E]'
                }`}
              >
                <div className="text-xs font-bold">{res.label}</div>
                <div className="text-[10px] opacity-80 tabular-nums">
                  {w}×{h}
                </div>
              </button>
            );
          })}
        </div>
      </div>

      <div className="grid grid-cols-2 gap-2.5">
        <button
          type="button"
          onClick={onOpenFullscreen}
          className="min-h-[42px] inline-flex items-center justify-center gap-1.5 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] text-xs font-bold"
        >
          <Maximize2 className="w-4 h-4" />
          Pratinjau Penuh
        </button>
        <button
          type="button"
          onClick={onOpenSaveDialog}
          className="min-h-[42px] inline-flex items-center justify-center gap-1.5 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] text-xs font-bold"
        >
          <Save className="w-4 h-4" />
          Simpan Proyek
        </button>
      </div>
    </div>
  );
};

const TextLayerControls: React.FC<{
  layer: TextLayer;
  onOpenEditModal: () => void;
  onUpdate: (fn: (l: TextLayer) => TextLayer) => void;
}> = ({ layer, onOpenEditModal, onUpdate }) => (
  <div className="space-y-3.5">
    <div className="space-y-1.5">
      <div className="flex items-center justify-between">
        <span className="text-xs font-bold">Isi Teks</span>
        <button
          type="button"
          onClick={onOpenEditModal}
          className="text-xs font-bold text-[#9E1B1E] dark:text-[#E3BE4B]"
        >
          Editor Besar
        </button>
      </div>
      <textarea
        rows={2}
        value={layer.text}
        onChange={(e) => onUpdate((l) => ({ ...l, text: e.target.value }))}
        className="w-full rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] bg-[#FAF6EE] dark:bg-[#14110F] px-3 py-2 text-sm"
      />
    </div>

    <CategorizedFontPicker
      selectedFont={layer.font}
      onSelectFont={(font) => onUpdate((l) => ({ ...l, font }))}
    />

    {/* Bold / Italic / Uppercase + Alignment */}
    <div className="flex flex-wrap items-center justify-between gap-2">
      <div className="flex gap-1.5">
        <button
          type="button"
          onClick={() => onUpdate((l) => ({ ...l, isBold: !l.isBold }))}
          className={`px-3 py-1.5 rounded-lg text-xs font-bold border ${
            layer.isBold ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]' : 'border-[#DCD1C2] dark:border-[#3F352E]'
          }`}
        >
          B
        </button>
        <button
          type="button"
          onClick={() => onUpdate((l) => ({ ...l, isItalic: !l.isItalic }))}
          className={`px-3 py-1.5 rounded-lg text-xs italic font-serif border ${
            layer.isItalic ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]' : 'border-[#DCD1C2] dark:border-[#3F352E]'
          }`}
        >
          I
        </button>
        <button
          type="button"
          onClick={() => onUpdate((l) => ({ ...l, isUppercase: !l.isUppercase }))}
          className={`px-3 py-1.5 rounded-lg text-xs font-bold border ${
            layer.isUppercase ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]' : 'border-[#DCD1C2] dark:border-[#3F352E]'
          }`}
        >
          AA
        </button>
      </div>

      <div className="flex gap-1.5">
        {(
          [
            { id: 'LEFT' as CreatorTextAlign, icon: AlignLeft },
            { id: 'CENTER' as CreatorTextAlign, icon: AlignCenter },
            { id: 'RIGHT' as CreatorTextAlign, icon: AlignRight },
          ] as const
        ).map((al) => {
          const Icon = al.icon;
          return (
            <button
              key={al.id}
              type="button"
              onClick={() => onUpdate((l) => ({ ...l, alignment: al.id }))}
              className={`p-1.5 rounded-lg border ${
                layer.alignment === al.id
                  ? 'bg-[#1C1714] text-[#FAF6EE] dark:bg-[#E3BE4B] dark:text-[#14110F]'
                  : 'border-[#DCD1C2] dark:border-[#3F352E]'
              }`}
            >
              <Icon className="w-4 h-4" />
            </button>
          );
        })}
      </div>
    </div>

    <CategorizedColorPicker
      title="Warna Teks"
      selectedArgb={layer.colorArgb}
      onSelectArgb={(colorArgb) => onUpdate((l) => ({ ...l, colorArgb }))}
    />

    <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
      <div>
        <div className="flex justify-between text-[11px]">
          <span>Ukuran Font</span>
          <span className="font-mono tabular-nums">{Math.round(layer.fontSizeSp)}</span>
        </div>
        <input
          type="range"
          min={14}
          max={96}
          value={layer.fontSizeSp}
          onChange={(e) => onUpdate((l) => ({ ...l, fontSizeSp: Number(e.target.value) }))}
          className="w-full accent-[#9E1B1E]"
        />
      </div>
      <div>
        <div className="flex justify-between text-[11px]">
          <span>Jarak Baris</span>
          <span className="font-mono tabular-nums">{layer.lineHeightMultiplier.toFixed(2)}</span>
        </div>
        <input
          type="range"
          min={0.9}
          max={1.8}
          step={0.04}
          value={layer.lineHeightMultiplier}
          onChange={(e) => onUpdate((l) => ({ ...l, lineHeightMultiplier: Number(e.target.value) }))}
          className="w-full accent-[#9E1B1E]"
        />
      </div>
      <div>
        <div className="flex justify-between text-[11px]">
          <span>Jarak Huruf</span>
          <span className="font-mono tabular-nums">{layer.letterSpacingEm.toFixed(2)}</span>
        </div>
        <input
          type="range"
          min={-0.05}
          max={0.35}
          step={0.01}
          value={layer.letterSpacingEm}
          onChange={(e) => onUpdate((l) => ({ ...l, letterSpacingEm: Number(e.target.value) }))}
          className="w-full accent-[#9E1B1E]"
        />
      </div>
    </div>

    {/* Outline, Shadow & Backdrop Pill */}
    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] p-3">
      <div>
        <div className="flex justify-between text-[11px]">
          <span>Garis Tepi (Outline)</span>
          <span className="font-mono tabular-nums">{layer.outlineWidthPx.toFixed(1)} px</span>
        </div>
        <input
          type="range"
          min={0}
          max={8}
          step={0.5}
          value={layer.outlineWidthPx}
          onChange={(e) => onUpdate((l) => ({ ...l, outlineWidthPx: Number(e.target.value) }))}
          className="w-full accent-[#9E1B1E]"
        />
      </div>
      <div>
        <div className="flex justify-between text-[11px]">
          <span>Bayangan (Shadow)</span>
          <span className="font-mono tabular-nums">{Math.round(layer.shadowRadius)} px</span>
        </div>
        <input
          type="range"
          min={0}
          max={20}
          step={1}
          value={layer.shadowRadius}
          onChange={(e) => onUpdate((l) => ({ ...l, shadowRadius: Number(e.target.value) }))}
          className="w-full accent-[#9E1B1E]"
        />
      </div>
    </div>

    {layer.outlineWidthPx > 0.3 && (
      <CategorizedColorPicker
        title="Warna Outline Teks"
        selectedArgb={layer.outlineColorArgb}
        onSelectArgb={(outlineColorArgb) => onUpdate((l) => ({ ...l, outlineColorArgb }))}
      />
    )}

    <div className="rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] p-3 space-y-2.5">
      <label className="flex items-center justify-between text-xs font-bold cursor-pointer">
        <span>Kotak Latar Belakang Teks</span>
        <input
          type="checkbox"
          checked={layer.backgroundColorArgb != null}
          onChange={(e) =>
            onUpdate((l) => ({
              ...l,
              backgroundColorArgb: e.target.checked ? 0xff14110f : null,
            }))
          }
          className="w-4 h-4 accent-[#9E1B1E]"
        />
      </label>
      {layer.backgroundColorArgb != null && (
        <div className="space-y-2">
          <CategorizedColorPicker
            title="Warna Kotak Teks"
            selectedArgb={layer.backgroundColorArgb}
            onSelectArgb={(backgroundColorArgb) => onUpdate((l) => ({ ...l, backgroundColorArgb }))}
          />
          <div className="grid grid-cols-2 gap-3">
            <div>
              <div className="flex justify-between text-[11px]">
                <span>Opasitas Kotak</span>
                <span className="font-mono tabular-nums">{Math.round(layer.backgroundAlpha * 100)}%</span>
              </div>
              <input
                type="range"
                min={0.1}
                max={1}
                step={0.05}
                value={layer.backgroundAlpha}
                onChange={(e) => onUpdate((l) => ({ ...l, backgroundAlpha: Number(e.target.value) }))}
                className="w-full accent-[#9E1B1E]"
              />
            </div>
            <div>
              <div className="flex justify-between text-[11px]">
                <span>Radius Sudut</span>
                <span className="font-mono tabular-nums">{Math.round(layer.backgroundCornerRadiusDp)}</span>
              </div>
              <input
                type="range"
                min={0}
                max={48}
                step={2}
                value={layer.backgroundCornerRadiusDp}
                onChange={(e) =>
                  onUpdate((l) => ({ ...l, backgroundCornerRadiusDp: Number(e.target.value) }))
                }
                className="w-full accent-[#9E1B1E]"
              />
            </div>
          </div>
        </div>
      )}
    </div>
  </div>
);

const ImageLayerControls: React.FC<{
  layer: ImageLayer;
  onReplace: () => void;
  onUpdate: (fn: (l: ImageLayer) => ImageLayer) => void;
}> = ({ layer, onReplace, onUpdate }) => (
  <div className="space-y-3.5">
    <div className="flex flex-wrap items-center gap-2">
      <button
        type="button"
        onClick={onReplace}
        className="px-3 py-1.5 rounded-xl bg-[#FAF0D4] dark:bg-[#3E300B] text-[#7D5E08] dark:text-[#E3BE4B] text-xs font-bold"
      >
        Ganti Foto
      </button>
      <button
        type="button"
        onClick={() => onUpdate((l) => ({ ...l, rotationDeg: (l.rotationDeg + 90) % 360 }))}
        className="inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl border border-[#DCD1C2] dark:border-[#3F352E] text-xs font-semibold"
      >
        <RotateCw className="w-3.5 h-3.5" /> 90°
      </button>
      <button
        type="button"
        onClick={() => onUpdate((l) => ({ ...l, flipHorizontal: !l.flipHorizontal }))}
        className={`inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl border text-xs font-semibold ${
          layer.flipHorizontal ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]' : 'border-[#DCD1C2] dark:border-[#3F352E]'
        }`}
      >
        <FlipHorizontal2 className="w-3.5 h-3.5" /> Balik H
      </button>
      <button
        type="button"
        onClick={() => onUpdate((l) => ({ ...l, flipVertical: !l.flipVertical }))}
        className={`inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl border text-xs font-semibold ${
          layer.flipVertical ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]' : 'border-[#DCD1C2] dark:border-[#3F352E]'
        }`}
      >
        <FlipVertical2 className="w-3.5 h-3.5" /> Balik V
      </button>
    </div>

    {/* Crop Presets */}
    <div className="space-y-1.5">
      <span className="text-xs font-bold">Pangkas Rasio (Crop)</span>
      <div className="flex flex-wrap gap-1.5">
        {CROP_PRESETS.map((cp) => (
          <button
            key={cp.id}
            type="button"
            onClick={() => onUpdate((l) => DesignProjectOps.applyCropPreset(l, cp.id))}
            className={`px-3 py-1 rounded-lg text-xs font-semibold border ${
              layer.cropPreset === cp.id
                ? 'bg-[#9E1B1E] text-white border-[#9E1B1E]'
                : 'border-[#DCD1C2] dark:border-[#3F352E]'
            }`}
          >
            {cp.label}
          </button>
        ))}
      </div>
    </div>

    <div className="grid grid-cols-2 gap-3">
      <div>
        <div className="flex justify-between text-[11px]">
          <span>Lebar Foto</span>
          <span className="font-mono tabular-nums">{Math.round(layer.widthFraction * 100)}%</span>
        </div>
        <input
          type="range"
          min={0.18}
          max={1.0}
          step={0.02}
          value={layer.widthFraction}
          onChange={(e) => onUpdate((l) => ({ ...l, widthFraction: Number(e.target.value) }))}
          className="w-full accent-[#9E1B1E]"
        />
      </div>
      <div>
        <div className="flex justify-between text-[11px]">
          <span>Sudut Lengkung</span>
          <span className="font-mono tabular-nums">{Math.round(layer.cornerRadiusFraction * 100)}%</span>
        </div>
        <input
          type="range"
          min={0}
          max={0.5}
          step={0.02}
          value={layer.cornerRadiusFraction}
          onChange={(e) => onUpdate((l) => ({ ...l, cornerRadiusFraction: Number(e.target.value) }))}
          className="w-full accent-[#9E1B1E]"
        />
      </div>
    </div>

    {/* Blend Modes */}
    <div className="space-y-1">
      <span className="text-xs font-bold">Mode Campuran (Blend Mode)</span>
      <div className="flex gap-1.5 overflow-x-auto no-scrollbar pb-1">
        {BLEND_MODES.map((bm) => (
          <button
            key={bm.id}
            type="button"
            onClick={() => onUpdate((l) => ({ ...l, blendMode: bm.id }))}
            className={`shrink-0 px-2.5 py-1 rounded-lg text-xs font-semibold border ${
              layer.blendMode === bm.id
                ? 'bg-[#1C1714] text-[#FAF6EE] dark:bg-[#E3BE4B] dark:text-[#14110F]'
                : 'border-[#DCD1C2] dark:border-[#3F352E]'
            }`}
          >
            {bm.label}
          </button>
        ))}
      </div>
    </div>

    <CreatorPhotoAdjustPanel
      title="Penyesuaian Foto Layer"
      values={{
        filter: layer.filter,
        brightness: layer.brightness,
        contrast: layer.contrast,
        saturation: layer.saturation,
        exposure: layer.exposure,
        temperature: layer.temperature,
        sharpness: layer.sharpness,
        vignette: layer.vignetteAmount,
      }}
      onChange={(next) =>
        onUpdate((l) => ({
          ...l,
          filter: next.filter,
          brightness: next.brightness,
          contrast: next.contrast,
          saturation: next.saturation,
          exposure: next.exposure,
          temperature: next.temperature,
          sharpness: next.sharpness,
          vignetteAmount: next.vignette,
        }))
      }
    />
  </div>
);

const OrnamentLayerControls: React.FC<{
  layer: OrnamentLayer;
  onUpdate: (fn: (l: OrnamentLayer) => OrnamentLayer) => void;
}> = ({ layer, onUpdate }) => (
  <div className="space-y-3.5">
    <div>
      <div className="flex justify-between text-xs mb-1">
        <span className="font-bold">Ukuran Elemen Ornamen</span>
        <span className="font-mono tabular-nums">{Math.round(layer.sizeFraction * 100)}%</span>
      </div>
      <input
        type="range"
        min={0.08}
        max={0.96}
        step={0.02}
        value={layer.sizeFraction}
        onChange={(e) => onUpdate((l) => ({ ...l, sizeFraction: Number(e.target.value) }))}
        className="w-full accent-[#9E1B1E]"
      />
    </div>
    <CategorizedColorPicker
      title="Warna Utama Ornamen"
      selectedArgb={layer.primaryColorArgb}
      onSelectArgb={(primaryColorArgb) => onUpdate((l) => ({ ...l, primaryColorArgb }))}
    />
    <CategorizedColorPicker
      title="Warna Sekunder Ornamen"
      selectedArgb={layer.secondaryColorArgb}
      onSelectArgb={(secondaryColorArgb) => onUpdate((l) => ({ ...l, secondaryColorArgb }))}
    />
  </div>
);
