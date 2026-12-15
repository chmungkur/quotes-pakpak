import {
  argbToCssRgba,
  colorLuminance,
  createDesignProject,
  createOrnamentLayer,
  createTextLayer,
  getCanvasRatioMeta,
  getCreatorFontMeta,
  getPosterTemplateMeta,
  POSTER_TEXT_COLORS,
  type CanvasBackground,
  type CanvasRatioId,
  type CreatorBlendMode,
  type CreatorFontId,
  type CreatorPhotoFilter,
  type DesignLayer,
  type DesignProject,
  type ImageLayer,
  type OrnamentLayer,
  type PosterRenderConfig,
  type PosterTemplateMeta,
  type TextLayer,
} from '../types/design';
import { getMainCategoryMeta, type QuoteEntity } from '../types/pakpak';
import { getCachedImageSync } from '../data/designProjectsStore';
import {
  drawCircularEmblemCanvas,
  drawPakpakOrnamentCanvas,
  drawTextureOverlayCanvas,
} from './ornamentsRenderer';
import { drawTextWithSpacing, layoutWrappedText } from './textLayout';

const MAX_EXPORT_PIXELS = 4_800_000;

export function computeSafeExportScale(ratioId: CanvasRatioId, requestedScale: number): number {
  const ratio = getCanvasRatioMeta(ratioId);
  const rawPixels = ratio.widthPx * requestedScale * (ratio.heightPx * requestedScale);
  if (rawPixels <= MAX_EXPORT_PIXELS) return requestedScale;
  const clampFactor = Math.sqrt(MAX_EXPORT_PIXELS / (ratio.widthPx * ratio.heightPx));
  return Math.min(requestedScale, clampFactor);
}

function buildCssPhotoFilter(
  filter: CreatorPhotoFilter,
  brightness: number,
  contrast: number,
  saturation: number,
  exposure: number,
  temperature: number,
  blurAmount = 0,
): string {
  const parts: string[] = [];
  if (blurAmount > 0.03) {
    parts.push(`blur(${(blurAmount * 14).toFixed(1)}px)`);
  }
  const expGain = Math.pow(2, Math.max(-1, Math.min(1, exposure)));
  const bri = Math.max(0.2, Math.min(2.4, (1 + brightness) * expGain));
  const con = Math.max(0.4, Math.min(1.9, contrast));
  const sat = Math.max(0, Math.min(2.2, saturation));

  if (Math.abs(bri - 1) > 0.01) parts.push(`brightness(${bri.toFixed(3)})`);
  if (Math.abs(con - 1) > 0.01) parts.push(`contrast(${con.toFixed(3)})`);
  if (Math.abs(sat - 1) > 0.01) parts.push(`saturate(${sat.toFixed(3)})`);

  if (filter === 'BW') parts.push('grayscale(1)');
  else if (filter === 'SEPIA') parts.push('sepia(0.82) contrast(1.04)');
  else if (filter === 'WARM') parts.push('sepia(0.24) saturate(1.15) brightness(1.03)');
  else if (filter === 'COOL') parts.push('hue-rotate(12deg) saturate(0.92) brightness(1.02)');
  else if (filter === 'VIVID') parts.push('saturate(1.38) contrast(1.08)');

  if (temperature > 0.02) {
    parts.push(`sepia(${(temperature * 0.25).toFixed(3)})`);
  } else if (temperature < -0.02) {
    parts.push(`hue-rotate(${(temperature * 16).toFixed(1)}deg)`);
  }

  return parts.length > 0 ? parts.join(' ') : 'none';
}

function toCanvasBlendMode(blendMode: CreatorBlendMode): GlobalCompositeOperation {
  switch (blendMode) {
    case 'MULTIPLY':
      return 'multiply';
    case 'SCREEN':
      return 'screen';
    case 'OVERLAY':
      return 'overlay';
    case 'DARKEN':
      return 'darken';
    case 'LIGHTEN':
      return 'lighten';
    default:
      return 'source-over';
  }
}

function drawVignette(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  w: number,
  h: number,
  intensity: number,
): void {
  const clamped = Math.max(0, Math.min(1, intensity));
  if (clamped < 0.02) return;
  const cx = x + w / 2;
  const cy = y + h / 2;
  const maxR = Math.max(10, Math.max(w, h) * 0.72);
  const edgeAlpha = (clamped * 225) / 255;
  const grad = ctx.createRadialGradient(cx, cy, 0, cx, cy, maxR);
  grad.addColorStop(0.42, 'rgba(8, 6, 6, 0)');
  grad.addColorStop(0.72, `rgba(8, 6, 6, ${(edgeAlpha * 0.25).toFixed(4)})`);
  grad.addColorStop(1, `rgba(8, 6, 6, ${edgeAlpha.toFixed(4)})`);
  ctx.fillStyle = grad;
  ctx.fillRect(x, y, w, h);
}

function drawBackground(
  ctx: CanvasRenderingContext2D,
  bg: CanvasBackground,
  width: number,
  height: number,
): void {
  if (bg.mode === 'SOLID') {
    ctx.fillStyle = argbToCssRgba(bg.solidColorArgb);
    ctx.fillRect(0, 0, width, height);
    return;
  }

  if (bg.mode === 'GRADIENT') {
    const rad = (bg.gradientAngleDeg * Math.PI) / 180;
    const dx = Math.cos(rad) * width * 0.5;
    const dy = Math.sin(rad) * height * 0.5;
    const cx = width / 2;
    const cy = height / 2;
    const grad = ctx.createLinearGradient(cx - dx, cy - dy, cx + dx, cy + dy);
    grad.addColorStop(0, argbToCssRgba(bg.gradientStartArgb));
    grad.addColorStop(1, argbToCssRgba(bg.gradientEndArgb));
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, width, height);
    return;
  }

  // IMAGE mode
  const img = bg.imageLocalPath ? getCachedImageSync(bg.imageLocalPath) : null;
  if (img) {
    const iw = img.naturalWidth || img.width;
    const ih = img.naturalHeight || img.height;
    const scale =
      Math.max(width / iw, height / ih) * Math.max(1, Math.min(3, bg.imageScale));
    const drawW = iw * scale;
    const drawH = ih * scale;
    const offsetX = Math.max(-0.45, Math.min(0.45, bg.imageOffsetXFraction)) * width;
    const offsetY = Math.max(-0.45, Math.min(0.45, bg.imageOffsetYFraction)) * height;

    ctx.save();
    ctx.translate(width / 2 + offsetX, height / 2 + offsetY);
    if (bg.imageRotationDeg !== 0) {
      ctx.rotate((bg.imageRotationDeg * Math.PI) / 180);
    }
    ctx.filter = buildCssPhotoFilter(
      bg.imageFilter,
      bg.imageBrightness,
      bg.imageContrast,
      bg.imageSaturation,
      bg.imageExposure,
      bg.imageTemperature,
      bg.imageBlurAmount,
    );
    ctx.drawImage(img, -drawW / 2, -drawH / 2, drawW, drawH);
    ctx.filter = 'none';
    ctx.restore();
  } else {
    ctx.fillStyle = argbToCssRgba(bg.solidColorArgb);
    ctx.fillRect(0, 0, width, height);
  }

  if (bg.imageDimmerAlpha > 0.01) {
    ctx.fillStyle = `rgba(14, 11, 10, ${Math.max(0, Math.min(0.9, bg.imageDimmerAlpha)).toFixed(4)})`;
    ctx.fillRect(0, 0, width, height);
  }

  if (bg.imageVignette > 0.02) {
    drawVignette(ctx, 0, 0, width, height, bg.imageVignette);
  }
}

function drawRoundedClip(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  w: number,
  h: number,
  r: number,
): void {
  const rad = Math.max(0, Math.min(r, w / 2, h / 2));
  ctx.beginPath();
  ctx.moveTo(x + rad, y);
  ctx.lineTo(x + w - rad, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + rad);
  ctx.lineTo(x + w, y + h - rad);
  ctx.quadraticCurveTo(x + w, y + h, x + w - rad, y + h);
  ctx.lineTo(x + rad, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - rad);
  ctx.lineTo(x, y + rad);
  ctx.quadraticCurveTo(x, y, x + rad, y);
  ctx.closePath();
}

function drawImageLayer(
  ctx: CanvasRenderingContext2D,
  layer: ImageLayer,
  canvasWidth: number,
  s: number,
): void {
  const img = getCachedImageSync(layer.localPath);
  if (!img) return;
  const iw = img.naturalWidth || img.width;
  const ih = img.naturalHeight || img.height;
  if (iw <= 0 || ih <= 0) return;

  const targetW = Math.max(48 * s, canvasWidth * layer.widthFraction);
  const leftPx = Math.max(0, Math.min(0.85, layer.cropLeft)) * iw;
  const topPx = Math.max(0, Math.min(0.85, layer.cropTop)) * ih;
  const rightPx = Math.max(leftPx + 1, Math.max(0.15, Math.min(1, layer.cropRight)) * iw);
  const bottomPx = Math.max(topPx + 1, Math.max(0.15, Math.min(1, layer.cropBottom)) * ih);
  const srcW = rightPx - leftPx;
  const srcH = bottomPx - topPx;
  const cropAspect = Math.max(0.25, Math.min(4, srcW / Math.max(1, srcH)));
  const targetH = targetW / cropAspect;
  const halfW = targetW / 2;
  const halfH = targetH / 2;
  const cornerPx = Math.min(halfW, halfH) * 2 * Math.max(0, Math.min(0.5, layer.cornerRadiusFraction));

  ctx.save();
  ctx.globalCompositeOperation = toCanvasBlendMode(layer.blendMode);
  drawRoundedClip(ctx, -halfW, -halfH, targetW, targetH, cornerPx);
  ctx.clip();

  ctx.save();
  if (layer.flipHorizontal || layer.flipVertical) {
    ctx.scale(layer.flipHorizontal ? -1 : 1, layer.flipVertical ? -1 : 1);
  }
  ctx.globalAlpha = Math.max(0.05, Math.min(1, layer.opacity));
  ctx.filter = buildCssPhotoFilter(
    layer.filter,
    layer.brightness,
    layer.contrast,
    layer.saturation,
    layer.exposure,
    layer.temperature,
  );
  ctx.drawImage(img, leftPx, topPx, srcW, srcH, -halfW, -halfH, targetW, targetH);
  ctx.filter = 'none';
  ctx.restore();

  if (layer.vignetteAmount > 0.02) {
    drawVignette(
      ctx,
      -halfW,
      -halfH,
      targetW,
      targetH,
      layer.vignetteAmount * Math.max(0.1, Math.min(1, layer.opacity)),
    );
  }
  ctx.restore();
}

function drawOrnamentLayer(
  ctx: CanvasRenderingContext2D,
  layer: OrnamentLayer,
  canvasWidth: number,
  canvasHeight: number,
  s: number,
): void {
  const boxSize = Math.min(canvasWidth, canvasHeight) * Math.max(0.06, Math.min(0.96, layer.sizeFraction));
  drawPakpakOrnamentCanvas(
    ctx,
    layer.element,
    boxSize,
    boxSize,
    layer.primaryColorArgb,
    layer.secondaryColorArgb,
    Math.max(0.05, Math.min(1, layer.opacity)),
    s,
  );
}

function drawTextLayer(
  ctx: CanvasRenderingContext2D,
  layer: TextLayer,
  canvasWidth: number,
  s: number,
): void {
  const rawText = (layer.isUppercase ? layer.text.toUpperCase() : layer.text).trim();
  if (!rawText) return;

  const alphaFactor = Math.max(0.05, Math.min(1, layer.opacity));
  const fontMeta = getCreatorFontMeta(layer.font);
  const weight = layer.isBold ? '700' : '400';
  const style = layer.isItalic ? 'italic' : 'normal';
  const fontSizePx = Math.max(12, layer.fontSizeSp * s);
  const maxWidthPx = Math.max(80, canvasWidth * Math.max(0.3, Math.min(0.94, layer.widthFraction)));

  ctx.save();
  ctx.font = `${style} ${weight} ${fontSizePx}px ${fontMeta.cssFamily}`;
  ctx.textBaseline = 'top';

  const wrapped = layoutWrappedText(
    ctx,
    layer.isUppercase ? layer.text.toUpperCase() : layer.text,
    maxWidthPx,
    fontSizePx,
    layer.lineHeightMultiplier,
    layer.letterSpacingEm,
    layer.alignment,
  );

  const localLeft = wrapped.minLeft - maxWidthPx / 2;
  const localRight = wrapped.maxRight - maxWidthPx / 2;
  const blockH = wrapped.totalHeight;

  if (layer.backgroundColorArgb != null) {
    const padX = 24 * s;
    const padY = 16 * s;
    const bgAlpha = Math.max(0.05, Math.min(1, layer.backgroundAlpha * alphaFactor));
    ctx.fillStyle = argbToCssRgba(layer.backgroundColorArgb, bgAlpha);
    const r = Math.max(0, Math.min(48, layer.backgroundCornerRadiusDp)) * s;
    drawRoundedClip(
      ctx,
      localLeft - padX,
      -blockH / 2 - padY,
      localRight - localLeft + padX * 2,
      blockH + padY * 2,
      r,
    );
    ctx.fill();
  }

  const anchorX =
    layer.alignment === 'LEFT'
      ? -maxWidthPx / 2
      : layer.alignment === 'RIGHT'
        ? maxWidthPx / 2
        : 0;
  const startY = -blockH / 2;
  const letterSpacingPx = fontSizePx * layer.letterSpacingEm;

  if (layer.outlineWidthPx > 0.3) {
    ctx.strokeStyle = argbToCssRgba(layer.outlineColorArgb, alphaFactor);
    ctx.lineWidth = layer.outlineWidthPx * s;
    ctx.lineJoin = 'round';
    wrapped.lines.forEach((line, idx) => {
      drawTextWithSpacing(
        ctx,
        line.text,
        anchorX,
        startY + idx * wrapped.lineHeightPx,
        layer.alignment,
        letterSpacingPx,
        true,
      );
    });
  }

  if (layer.shadowRadius > 0.5) {
    ctx.shadowBlur = layer.shadowRadius * s;
    ctx.shadowOffsetX = layer.shadowOffsetX * s;
    ctx.shadowOffsetY = layer.shadowOffsetY * s;
    ctx.shadowColor = argbToCssRgba(layer.shadowColorArgb, alphaFactor);
  }
  ctx.fillStyle = argbToCssRgba(layer.colorArgb, alphaFactor);
  wrapped.lines.forEach((line, idx) => {
    drawTextWithSpacing(
      ctx,
      line.text,
      anchorX,
      startY + idx * wrapped.lineHeightPx,
      layer.alignment,
      letterSpacingPx,
      false,
    );
  });

  ctx.restore();
}

export interface LocalBox {
  left: number;
  top: number;
  right: number;
  bottom: number;
}

export function measureLayerLocalBox(
  ctx: CanvasRenderingContext2D,
  layer: DesignLayer,
  canvasWidth: number,
  canvasHeight: number,
  s: number,
): LocalBox {
  if (layer.type === 'IMAGE') {
    const img = getCachedImageSync(layer.localPath);
    const cropW = Math.max(0.05, layer.cropRight - layer.cropLeft);
    const cropH = Math.max(0.05, layer.cropBottom - layer.cropTop);
    const nativeAspect = img
      ? (img.naturalWidth || img.width) / Math.max(1, img.naturalHeight || img.height)
      : layer.aspectRatio;
    const cropAspect = Math.max(0.25, Math.min(4, nativeAspect * (cropW / cropH)));
    const w = Math.max(48 * s, canvasWidth * layer.widthFraction);
    const h = w / cropAspect;
    return { left: -w / 2, top: -h / 2, right: w / 2, bottom: h / 2 };
  }
  if (layer.type === 'ORNAMENT') {
    const box = Math.min(canvasWidth, canvasHeight) * Math.max(0.06, Math.min(0.96, layer.sizeFraction));
    return { left: -box / 2, top: -box / 2, right: box / 2, bottom: box / 2 };
  }
  // TEXT
  const rawText = (layer.isUppercase ? layer.text.toUpperCase() : layer.text) || ' ';
  const fontMeta = getCreatorFontMeta(layer.font);
  const weight = layer.isBold ? '700' : '400';
  const style = layer.isItalic ? 'italic' : 'normal';
  const fontSizePx = Math.max(12, layer.fontSizeSp * s);
  const maxWidthPx = Math.max(80, canvasWidth * Math.max(0.3, Math.min(0.94, layer.widthFraction)));

  ctx.save();
  ctx.font = `${style} ${weight} ${fontSizePx}px ${fontMeta.cssFamily}`;
  const wrapped = layoutWrappedText(
    ctx,
    rawText,
    maxWidthPx,
    fontSizePx,
    layer.lineHeightMultiplier,
    layer.letterSpacingEm,
    layer.alignment,
  );
  ctx.restore();

  const padX = layer.backgroundColorArgb != null ? 24 * s : 14 * s;
  const padY = layer.backgroundColorArgb != null ? 16 * s : 10 * s;
  const halfH = wrapped.totalHeight / 2;
  return {
    left: wrapped.minLeft - maxWidthPx / 2 - padX,
    top: -halfH - padY,
    right: wrapped.maxRight - maxWidthPx / 2 + padX,
    bottom: halfH + padY,
  };
}

export function renderProjectToCanvas(
  canvas: HTMLCanvasElement,
  project: DesignProject,
  requestedScale = 1.0,
): void {
  const ratio = getCanvasRatioMeta(project.canvasRatio);
  const safeScale = computeSafeExportScale(project.canvasRatio, requestedScale);
  const width = Math.max(240, Math.round(ratio.widthPx * safeScale));
  const height = Math.max(240, Math.round(ratio.heightPx * safeScale));
  const s = width / ratio.widthPx;

  canvas.width = width;
  canvas.height = height;
  const ctx = canvas.getContext('2d');
  if (!ctx) return;

  // 1. Background
  drawBackground(ctx, project.background, width, height);

  // 1b. Texture
  drawTextureOverlayCanvas(ctx, project.background.texturePattern, project.background.textureAlpha, width, height, s);

  // 2. Layers
  for (const layer of project.layers) {
    if (!layer.isVisible) continue;
    const cx = layer.xFraction * width;
    const cy = layer.yFraction * height;
    ctx.save();
    ctx.translate(cx, cy);
    ctx.rotate((layer.rotationDeg * Math.PI) / 180);
    ctx.scale(layer.scale, layer.scale);
    if (layer.type === 'IMAGE') drawImageLayer(ctx, layer, width, s);
    else if (layer.type === 'ORNAMENT') drawOrnamentLayer(ctx, layer, width, height, s);
    else drawTextLayer(ctx, layer, width, s);
    ctx.restore();
  }

  // 3. Top Pakpak Crest Logo
  if (project.showTopPakpakLogo) {
    const logoDia = Math.min(width, height) * 0.068;
    const centerY = 34 * s + logoDia / 2;
    drawCircularEmblemCanvas(ctx, width / 2, centerY, logoDia, '#E3BE4B', Math.max(1.5, 2.5 * s));
    const fontPx = Math.max(10, 18 * s);
    ctx.save();
    ctx.fillStyle = '#E3BE4B';
    ctx.font = `600 ${fontPx}px "Cinzel", Georgia, serif`;
    ctx.textBaseline = 'alphabetic';
    ctx.shadowBlur = 4 * s;
    ctx.shadowOffsetY = 1.5 * s;
    ctx.shadowColor = 'rgba(0,0,0,0.55)';
    drawTextWithSpacing(ctx, 'QUOTES PAKPAK', width / 2, centerY + logoDia / 2 + 22 * s, 'CENTER', fontPx * 0.2);
    ctx.restore();
  }

  // 4. Bottom Watermark
  if (project.showBottomWatermark) {
    const isLightSolid =
      project.background.mode === 'SOLID' && colorLuminance(project.background.solidColorArgb) > 0.62;
    const wmColor = isLightSolid ? '#9E1B1E' : '#E3BE4B';
    const fontPx = Math.max(10, 20 * s);
    ctx.save();
    ctx.fillStyle = wmColor;
    ctx.font = `600 ${fontPx}px "Cinzel", Georgia, serif`;
    ctx.textBaseline = 'alphabetic';
    if (!isLightSolid) {
      ctx.shadowBlur = 3 * s;
      ctx.shadowOffsetY = 1 * s;
      ctx.shadowColor = 'rgba(0,0,0,0.51)';
    }
    drawTextWithSpacing(ctx, 'QUOTES PAKPAK', width / 2, height - 34 * s, 'CENTER', fontPx * 0.22);
    ctx.restore();
  }
}

export function generateProjectThumbnailDataUrl(project: DesignProject): string {
  const canvas = document.createElement('canvas');
  renderProjectToCanvas(canvas, project, 0.28);
  return canvas.toDataURL('image/png');
}

export function createProjectFromPosterConfig(
  config: PosterRenderConfig,
  importedBgPath: string | null = null,
): DesignProject {
  const tpl = getPosterTemplateMeta(config.template);
  const ratio: CanvasRatioId =
    config.format === 'INSTAGRAM_SQUARE'
      ? 'RATIO_1_1'
      : config.format === 'FACEBOOK_LANDSCAPE'
        ? 'RATIO_16_9'
        : 'RATIO_9_16';

  const background: CanvasBackground = importedBgPath
    ? {
        mode: 'IMAGE',
        solidColorArgb: tpl.previewBgStartArgb,
        gradientStartArgb: tpl.previewBgStartArgb,
        gradientEndArgb: tpl.previewBgEndArgb,
        gradientAngleDeg: 135,
        imageLocalPath: importedBgPath,
        imageDimmerAlpha: 0.42,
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
      }
    : {
        mode: 'GRADIENT',
        solidColorArgb: tpl.previewBgStartArgb,
        gradientStartArgb: tpl.previewBgStartArgb,
        gradientEndArgb: tpl.previewBgEndArgb,
        gradientAngleDeg: 140,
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
      };

  const layers: DesignLayer[] = [];
  const accentHex = !importedBgPath && tpl.isLightBackground ? 0xff9e1b1e : 0xffe3be4b;

  if (config.ornamentStyle === 'MINIMAL_LINE') {
    layers.push(
      createOrnamentLayer('BINGKAI_GARIS_HALUS', {
        name: 'Bingkai Minimalis',
        xFraction: 0.5,
        yFraction: 0.5,
        sizeFraction: 0.9,
        primaryColorArgb: accentHex,
        secondaryColorArgb: 0xff9e1b1e,
      }),
    );
  } else if (config.ornamentStyle === 'GOLD_FRAME') {
    layers.push(
      createOrnamentLayer('BINGKAI_EMAS_GANDA', {
        name: 'Bingkai Emas',
        xFraction: 0.5,
        yFraction: 0.5,
        sizeFraction: 0.9,
        primaryColorArgb: 0xffd4af37,
        secondaryColorArgb: 0xff9e1b1e,
      }),
    );
  } else if (config.ornamentStyle === 'GEOMETRIC_PAKPAK') {
    layers.push(
      createOrnamentLayer('OLES_PAKPAK_STRIP', {
        name: 'Pita Budaya Pakpak',
        xFraction: 0.5,
        yFraction: 0.14,
        sizeFraction: 0.72,
        primaryColorArgb: 0xff9e1b1e,
        secondaryColorArgb: 0xffe3be4b,
      }),
    );
  }

  if (config.layoutStyle === 'EDITORIAL_CARD') {
    const cardColor = tpl.isLightBackground && !importedBgPath ? 0xfffbf8f2 : 0xff14110f;
    layers.push(
      createOrnamentLayer('KOTAK_ISI', {
        name: 'Kartu Editorial',
        xFraction: 0.5,
        yFraction: 0.5,
        sizeFraction: 0.82,
        opacity: 0.78,
        primaryColorArgb: cardColor,
        secondaryColorArgb: accentHex,
      }),
    );
  }

  const mappedFont: CreatorFontId = config.fontOption as CreatorFontId;
  const baseY =
    config.verticalPosition === 'TOP' ? 0.34 : config.verticalPosition === 'BOTTOM' ? 0.64 : 0.48;

  layers.push(
    createTextLayer({
      name: 'Kategori',
      xFraction: 0.5,
      yFraction: Math.max(0.16, baseY - 0.18),
      text: config.categoryLabel.toUpperCase(),
      font: 'JAKARTA',
      fontSizeSp: 22,
      colorArgb: accentHex,
      isBold: true,
      letterSpacingEm: 0.14,
      alignment: config.textAlignment,
    }),
  );

  const primaryBody =
    config.languageMode === 'INDONESIAN_ONLY' ? config.indonesianTranslation : config.pakpakText;
  const textColorMeta =
    POSTER_TEXT_COLORS.find((c) => c.id === config.textColor) ?? POSTER_TEXT_COLORS[0];

  layers.push(
    createTextLayer({
      name: 'Kutipan Utama',
      xFraction: 0.5,
      yFraction: baseY,
      text: `“${primaryBody.trim()}”`,
      font: mappedFont,
      fontSizeSp: Math.max(22, Math.min(72, 44 * config.fontSizeMultiplier)),
      colorArgb: textColorMeta.argb,
      alignment: config.textAlignment,
      shadowRadius: importedBgPath ? 8 : 0,
    }),
  );

  if (config.languageMode === 'PAKPAK_AND_INDONESIAN' && config.indonesianTranslation.trim()) {
    layers.push(
      createTextLayer({
        name: 'Terjemahan Indonesia',
        xFraction: 0.5,
        yFraction: Math.min(0.84, baseY + 0.21),
        text: config.indonesianTranslation.trim(),
        font: 'JAKARTA',
        fontSizeSp: 25,
        colorArgb: textColorMeta.argb,
        opacity: 0.88,
        alignment: config.textAlignment,
      }),
    );
  }

  return createDesignProject({
    title: `Poster ${tpl.label}`,
    canvasRatio: ratio,
    background,
    showTopPakpakLogo: config.showTopLogo,
    showBottomWatermark: config.showAppLogo,
    layers,
  });
}

export function createProjectFromTemplateAndQuote(
  template: PosterTemplateMeta,
  quote: QuoteEntity,
): DesignProject {
  const cfg: PosterRenderConfig = {
    pakpakText: quote.pakpakText,
    indonesianTranslation: quote.indonesianTranslation,
    categoryLabel: getMainCategoryMeta(quote.mainCategory).displayName,
    template: template.id,
    format: 'INSTAGRAM_SQUARE',
    languageMode: 'PAKPAK_AND_INDONESIAN',
    textColor: template.defaultTextColor,
    fontOption: template.defaultFont,
    fontSizeMultiplier: 1.0,
    textAlignment: 'CENTER',
    verticalPosition: 'CENTER',
    ornamentStyle: template.defaultOrnament,
    layoutStyle: template.defaultLayout,
    showTopLogo: false,
    showAppLogo: false,
    customPhotoDataUrl: null,
  };
  return createProjectFromPosterConfig(cfg, null);
}
