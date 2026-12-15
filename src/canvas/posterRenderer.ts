import {
  argbToCssRgba,
  getPosterFormatMeta,
  getPosterTemplateMeta,
  POSTER_FONTS,
  POSTER_TEXT_COLORS,
  type PosterOrnamentStyle,
  type PosterRenderConfig,
  type PosterTemplateMeta,
} from '../types/design';
import { getCachedImageSync, loadImageAsset } from '../data/designProjectsStore';
import { drawCircularEmblemCanvas } from './ornamentsRenderer';
import { drawTextWithSpacing, layoutWrappedText, type WrappedTextBlock } from './textLayout';

function drawImageCenterCrop(
  ctx: CanvasRenderingContext2D,
  img: HTMLImageElement,
  width: number,
  height: number,
): void {
  const iw = img.naturalWidth || img.width;
  const ih = img.naturalHeight || img.height;
  if (iw <= 0 || ih <= 0) return;
  const scale = Math.max(width / iw, height / ih);
  const cropW = Math.min(iw, width / scale);
  const cropH = Math.min(ih, height / scale);
  const sx = Math.max(0, (iw - cropW) / 2);
  const sy = Math.max(0, (ih - cropH) / 2);
  ctx.drawImage(img, sx, sy, cropW, cropH, 0, 0, width, height);
}

function drawTemplateBackground(
  ctx: CanvasRenderingContext2D,
  template: PosterTemplateMeta,
  width: number,
  height: number,
): void {
  if (template.id === 'BUDAYA_PAKPAK') {
    const img = getCachedImageSync('/assets/img_poster_oles_dark.jpg');
    if (img) drawImageCenterCrop(ctx, img, width, height);
    else {
      const grad = ctx.createLinearGradient(0, 0, width * 0.45, height);
      grad.addColorStop(0, argbToCssRgba(template.previewBgStartArgb));
      grad.addColorStop(1, argbToCssRgba(template.previewBgEndArgb));
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, width, height);
    }
    ctx.fillStyle = 'rgba(16, 12, 10, 0.37)';
    ctx.fillRect(0, 0, width, height);
  } else if (template.id === 'KELUARGA') {
    const img = getCachedImageSync('/assets/img_poster_ivory_gold.jpg');
    if (img) drawImageCenterCrop(ctx, img, width, height);
    else {
      const grad = ctx.createLinearGradient(0, 0, width * 0.45, height);
      grad.addColorStop(0, argbToCssRgba(template.previewBgStartArgb));
      grad.addColorStop(1, argbToCssRgba(template.previewBgEndArgb));
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, width, height);
    }
  } else if (template.id === 'KEHIDUPAN') {
    const img = getCachedImageSync('/assets/img_poster_nature.jpg');
    if (img) drawImageCenterCrop(ctx, img, width, height);
    else {
      const grad = ctx.createLinearGradient(0, 0, width * 0.45, height);
      grad.addColorStop(0, argbToCssRgba(template.previewBgStartArgb));
      grad.addColorStop(1, argbToCssRgba(template.previewBgEndArgb));
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, width, height);
    }
    ctx.fillStyle = 'rgba(14, 18, 16, 0.48)';
    ctx.fillRect(0, 0, width, height);
  } else {
    const grad = ctx.createLinearGradient(0, 0, width * 0.45, height);
    grad.addColorStop(0, argbToCssRgba(template.previewBgStartArgb));
    grad.addColorStop(1, argbToCssRgba(template.previewBgEndArgb));
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, width, height);
  }

  // Thematic accents
  if (template.id === 'CINTA_ROMANTIS') {
    ctx.save();
    ctx.strokeStyle = 'rgba(248, 215, 218, 0.16)';
    ctx.lineWidth = Math.max(2, width * 0.004);
    ctx.beginPath();
    ctx.arc(width * 0.88, height * 0.14, width * 0.16, 0, Math.PI * 2);
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(width * 0.12, height * 0.86, width * 0.14, 0, Math.PI * 2);
    ctx.stroke();
    ctx.restore();
  } else if (template.id === 'MOTIVASI' || template.id === 'SEMANGAT_PERJUANGAN') {
    ctx.save();
    ctx.strokeStyle = 'rgba(227, 190, 75, 0.10)';
    ctx.lineWidth = Math.max(3, width * 0.012);
    ctx.beginPath();
    ctx.moveTo(0, height * 0.06);
    ctx.lineTo(width, height * 0.06);
    ctx.moveTo(0, height * 0.94);
    ctx.lineTo(width, height * 0.94);
    ctx.stroke();
    ctx.restore();
  } else if (template.id === 'RINDU_KAMPUNG') {
    ctx.save();
    ctx.fillStyle = 'rgba(227, 190, 75, 0.18)';
    ctx.beginPath();
    ctx.moveTo(0, height);
    ctx.lineTo(0, height * 0.82);
    ctx.quadraticCurveTo(width * 0.35, height * 0.72, width * 0.65, height * 0.8);
    ctx.quadraticCurveTo(width * 0.85, height * 0.84, width, height * 0.76);
    ctx.lineTo(width, height);
    ctx.closePath();
    ctx.fill();
    ctx.restore();
  } else if (template.id === 'LUCU_HUMOR') {
    ctx.save();
    ctx.fillStyle = 'rgba(227, 190, 75, 0.15)';
    ctx.beginPath();
    ctx.arc(width * 0.12, height * 0.12, width * 0.045, 0, Math.PI * 2);
    ctx.fill();
    ctx.beginPath();
    ctx.arc(width * 0.89, height * 0.88, width * 0.06, 0, Math.PI * 2);
    ctx.fill();
    ctx.restore();
  }
}

function drawGeometricStrip(ctx: CanvasRenderingContext2D, width: number, topY: number, s: number): void {
  const step = 52 * s;
  let x = 60 * s;
  let idx = 0;
  while (x < width - 60 * s) {
    const cx = x + step / 2;
    const cy = topY + 12 * s;
    const halfW = 16 * s;
    const halfH = 10 * s;
    ctx.fillStyle = idx % 2 === 0 ? '#9E1B1E' : '#D4AF37';
    ctx.beginPath();
    ctx.moveTo(cx, cy - halfH);
    ctx.lineTo(cx + halfW, cy);
    ctx.lineTo(cx, cy + halfH);
    ctx.lineTo(cx - halfW, cy);
    ctx.closePath();
    ctx.fill();

    ctx.fillStyle = '#FAF6EE';
    ctx.beginPath();
    ctx.arc(cx, cy, Math.max(1.5, 3 * s), 0, Math.PI * 2);
    ctx.fill();
    x += step;
    idx++;
  }
}

function drawPosterOrnament(
  ctx: CanvasRenderingContext2D,
  style: PosterOrnamentStyle,
  width: number,
  height: number,
  s: number,
  template: PosterTemplateMeta,
): void {
  const accent = template.isLightBackground ? '#9E1B1E' : '#D4AF37';
  if (style === 'NONE') return;
  if (style === 'MINIMAL_LINE') {
    const pad = 34 * s;
    ctx.strokeStyle = accent;
    ctx.lineWidth = Math.max(1.5, 3 * s);
    ctx.strokeRect(pad, pad, width - pad * 2, height - pad * 2);
  } else if (style === 'GOLD_FRAME') {
    const outer = 36 * s;
    ctx.strokeStyle = '#D4AF37';
    ctx.lineWidth = Math.max(2, 7 * s);
    ctx.strokeRect(outer, outer, width - outer * 2, height - outer * 2);
    const inner = 54 * s;
    ctx.lineWidth = Math.max(1.2, 2.5 * s);
    ctx.strokeRect(inner, inner, width - inner * 2, height - inner * 2);
  } else if (style === 'GEOMETRIC_PAKPAK') {
    drawGeometricStrip(ctx, width, 46 * s, s);
    drawGeometricStrip(ctx, width, height - 62 * s, s);
  }
}

export async function preloadPosterAssets(
  config: Pick<PosterRenderConfig, 'customPhotoDataUrl'>,
): Promise<void> {
  const jobs: Promise<unknown>[] = [
    loadImageAsset('/assets/ic_pakpak_emblem.jpg'),
    loadImageAsset('/assets/img_poster_oles_dark.jpg'),
    loadImageAsset('/assets/img_poster_ivory_gold.jpg'),
    loadImageAsset('/assets/img_poster_nature.jpg'),
  ];
  if (config.customPhotoDataUrl) {
    jobs.push(loadImageAsset(config.customPhotoDataUrl));
  }
  if (typeof document !== 'undefined' && document.fonts) {
    jobs.push(document.fonts.ready);
  }
  await Promise.all(jobs);
}

export function renderPosterToCanvas(
  canvas: HTMLCanvasElement,
  config: PosterRenderConfig,
  scaleFactor = 1.0,
): void {
  const fmt = getPosterFormatMeta(config.format);
  const tpl = getPosterTemplateMeta(config.template);
  const width = Math.max(240, Math.round(fmt.widthPx * scaleFactor));
  const height = Math.max(240, Math.round(fmt.heightPx * scaleFactor));
  const s = width / fmt.widthPx;

  canvas.width = width;
  canvas.height = height;
  const ctx = canvas.getContext('2d');
  if (!ctx) return;

  // 1. Background
  const customImg = config.customPhotoDataUrl ? getCachedImageSync(config.customPhotoDataUrl) : null;
  if (customImg) {
    drawImageCenterCrop(ctx, customImg, width, height);
    ctx.fillStyle = 'rgba(16, 12, 10, 0.50)';
    ctx.fillRect(0, 0, width, height);
  } else {
    drawTemplateBackground(ctx, tpl, width, height);
  }

  // 2. Ornament
  drawPosterOrnament(ctx, config.ornamentStyle, width, height, s, tpl);

  // 3. Layout Card Backdrop
  const marginX = Math.max(48 * s, width * 0.1);
  const topOrnamentBottom =
    config.ornamentStyle === 'GEOMETRIC_PAKPAK'
      ? 108 * s
      : config.ornamentStyle === 'GOLD_FRAME'
        ? 76 * s
        : config.ornamentStyle === 'MINIMAL_LINE'
          ? 56 * s
          : 40 * s;

  const isLandscape = config.format === 'FACEBOOK_LANDSCAPE';
  const topLogoDiameter = config.showTopLogo ? (isLandscape ? 52 : 68) * s : 0;
  const topBrandTextH = config.showTopLogo ? (isLandscape ? 22 : 26) * s : 0;
  const bottomReserved = (config.showAppLogo ? 128 : 72) * s;

  if (config.layoutStyle === 'EDITORIAL_CARD') {
    const x1 = marginX * 0.65;
    const y1 = Math.max(24 * s, topOrnamentBottom * 0.85);
    const w = width - marginX * 1.3;
    const h = height - bottomReserved * 0.72 - y1;
    const r = 28 * s;
    ctx.fillStyle =
      tpl.isLightBackground && !config.customPhotoDataUrl
        ? 'rgba(255, 252, 246, 0.89)'
        : 'rgba(18, 14, 12, 0.64)';
    ctx.beginPath();
    ctx.moveTo(x1 + r, y1);
    ctx.lineTo(x1 + w - r, y1);
    ctx.quadraticCurveTo(x1 + w, y1, x1 + w, y1 + r);
    ctx.lineTo(x1 + w, y1 + h - r);
    ctx.quadraticCurveTo(x1 + w, y1 + h, x1 + w - r, y1 + h);
    ctx.lineTo(x1 + r, y1 + h);
    ctx.quadraticCurveTo(x1, y1 + h, x1, y1 + h - r);
    ctx.lineTo(x1, y1 + r);
    ctx.quadraticCurveTo(x1, y1, x1 + r, y1);
    ctx.closePath();
    ctx.fill();
  }

  const hasCustomPhoto = Boolean(config.customPhotoDataUrl);
  const accentColor =
    !hasCustomPhoto && (tpl.isLightBackground || config.textColor === 'OBSIDIAN')
      ? '#9E1B1E'
      : '#E3BE4B';

  const primaryFontMeta = POSTER_FONTS.find((f) => f.id === config.fontOption) ?? POSTER_FONTS[0];
  const textColorMeta = POSTER_TEXT_COLORS.find((c) => c.id === config.textColor) ?? POSTER_TEXT_COLORS[0];

  // 4. Optional Top Logo Lockup + Category
  if (config.showTopLogo) {
    const badgeCenterX = width / 2;
    const badgeCenterY = topOrnamentBottom + topLogoDiameter / 2 + 6 * s;
    drawCircularEmblemCanvas(
      ctx,
      badgeCenterX,
      badgeCenterY,
      topLogoDiameter,
      accentColor,
      Math.max(1.5, 3 * s),
    );
    const brandPx = Math.max(10, (isLandscape ? 18 : 22) * s);
    ctx.fillStyle = accentColor;
    ctx.font = `600 ${brandPx}px "Cinzel", Georgia, serif`;
    ctx.textBaseline = 'alphabetic';
    const brandBaselineY = badgeCenterY + topLogoDiameter / 2 + (isLandscape ? 20 : 24) * s;
    drawTextWithSpacing(ctx, 'QUOTES PAKPAK', width / 2, brandBaselineY, 'CENTER', brandPx * 0.2);
  }

  const catPx = Math.max(11, (isLandscape ? 20 : 23) * s);
  ctx.fillStyle = accentColor;
  ctx.font = `600 ${catPx}px "Plus Jakarta Sans", sans-serif`;
  ctx.textBaseline = 'alphabetic';
  const categoryY = config.showTopLogo
    ? topOrnamentBottom + topLogoDiameter + topBrandTextH + 34 * s
    : topOrnamentBottom + 32 * s;
  drawTextWithSpacing(
    ctx,
    config.categoryLabel.toUpperCase(),
    width / 2,
    categoryY,
    'CENTER',
    catPx * 0.14,
  );

  // 5. Auto-fit Primary & Secondary text
  const contentTop = categoryY + 30 * s;
  const contentBottom = height - bottomReserved - 24 * s;
  const availableHeight = Math.max(80, contentBottom - contentTop);
  const maxTextWidth = Math.max(120, width - marginX * 2);

  let primaryText = `“${config.pakpakText.trim()}”`;
  let secondaryText: string | null = null;
  if (config.languageMode === 'INDONESIAN_ONLY') {
    const indo = config.indonesianTranslation.trim();
    primaryText = indo ? `“${indo}”` : `“${config.pakpakText.trim()}”`;
  } else if (config.languageMode === 'PAKPAK_AND_INDONESIAN') {
    secondaryText = config.indonesianTranslation.trim() || null;
  }

  let candidatePrimaryPx = (isLandscape ? 44 : 60) * s * config.fontSizeMultiplier;
  const minPrimaryPx = 13 * s;

  let primaryBlock!: WrappedTextBlock;
  let secondaryBlock: WrappedTextBlock | null = null;
  let secPx = 16 * s;

  while (true) {
    ctx.font = `500 ${candidatePrimaryPx}px ${primaryFontMeta.cssFamily}`;
    primaryBlock = layoutWrappedText(
      ctx,
      primaryText,
      maxTextWidth,
      candidatePrimaryPx,
      1.18,
      0,
      config.textAlignment,
    );

    if (secondaryText) {
      secPx = Math.max(11 * s, Math.min(36 * s, candidatePrimaryPx * 0.58));
      ctx.font = `400 ${secPx}px "Plus Jakarta Sans", sans-serif`;
      secondaryBlock = layoutWrappedText(
        ctx,
        secondaryText,
        maxTextWidth,
        secPx,
        1.16,
        0,
        config.textAlignment,
      );
    } else {
      secondaryBlock = null;
    }

    const dividerGap = secondaryBlock ? 40 * s : 0;
    const totalH = primaryBlock.totalHeight + dividerGap + (secondaryBlock?.totalHeight ?? 0);
    if (totalH <= availableHeight || candidatePrimaryPx <= minPrimaryPx) break;
    candidatePrimaryPx = Math.max(minPrimaryPx, candidatePrimaryPx - 2.5 * s);
  }

  const gap = secondaryBlock ? 40 * s : 0;
  if (primaryBlock.totalHeight + gap + (secondaryBlock?.totalHeight ?? 0) > availableHeight) {
    const maxPrimaryBudget = secondaryBlock ? availableHeight * 0.58 : availableHeight;
    const maxPrimaryLines = Math.max(1, Math.floor(maxPrimaryBudget / primaryBlock.lineHeightPx));
    ctx.font = `500 ${candidatePrimaryPx}px ${primaryFontMeta.cssFamily}`;
    primaryBlock = layoutWrappedText(
      ctx,
      primaryText,
      maxTextWidth,
      candidatePrimaryPx,
      1.18,
      0,
      config.textAlignment,
      maxPrimaryLines,
    );

    if (secondaryText && secondaryBlock) {
      const remBudget = Math.max(20 * s, availableHeight - primaryBlock.totalHeight - gap);
      const maxSecLines = Math.max(1, Math.floor(remBudget / secondaryBlock.lineHeightPx));
      ctx.font = `400 ${secPx}px "Plus Jakarta Sans", sans-serif`;
      secondaryBlock = layoutWrappedText(
        ctx,
        secondaryText,
        maxTextWidth,
        secPx,
        1.16,
        0,
        config.textAlignment,
        maxSecLines,
      );
    }
  }

  const totalBlockH = primaryBlock.totalHeight + gap + (secondaryBlock?.totalHeight ?? 0);
  const startY =
    config.verticalPosition === 'TOP'
      ? contentTop + 12 * s
      : config.verticalPosition === 'CENTER'
        ? contentTop + Math.max(0, (availableHeight - totalBlockH) / 2)
        : Math.max(contentTop, contentBottom - totalBlockH - 12 * s);

  const anchorX =
    config.textAlignment === 'LEFT'
      ? marginX
      : config.textAlignment === 'RIGHT'
        ? width - marginX
        : width / 2;

  ctx.fillStyle = argbToCssRgba(textColorMeta.argb);
  ctx.font = `500 ${candidatePrimaryPx}px ${primaryFontMeta.cssFamily}`;
  ctx.textBaseline = 'top';
  primaryBlock.lines.forEach((line, idx) => {
    drawTextWithSpacing(
      ctx,
      line.text,
      anchorX,
      startY + idx * primaryBlock.lineHeightPx,
      config.textAlignment,
      0,
    );
  });

  if (secondaryBlock) {
    const divY = startY + primaryBlock.totalHeight + 18 * s;
    ctx.strokeStyle = accentColor;
    ctx.lineWidth = Math.max(1.5, 3 * s);
    const divStartX =
      config.textAlignment === 'LEFT'
        ? marginX
        : config.textAlignment === 'RIGHT'
          ? width - marginX - 140 * s
          : width / 2 - 70 * s;
    ctx.beginPath();
    ctx.moveTo(divStartX, divY);
    ctx.lineTo(divStartX + 140 * s, divY);
    ctx.stroke();

    ctx.fillStyle = argbToCssRgba(textColorMeta.argb, 220 / 255);
    ctx.font = `400 ${secPx}px "Plus Jakarta Sans", sans-serif`;
    ctx.textBaseline = 'top';
    const secStartY = divY + 20 * s;
    secondaryBlock.lines.forEach((line, idx) => {
      drawTextWithSpacing(
        ctx,
        line.text,
        anchorX,
        secStartY + idx * secondaryBlock.lineHeightPx,
        config.textAlignment,
        0,
      );
    });
  }

  // 6. Optional Footer Watermark
  if (config.showAppLogo) {
    const footerPx = Math.max(13, 28 * s);
    ctx.fillStyle = accentColor;
    ctx.font = `600 ${footerPx}px "Cinzel", Georgia, serif`;
    ctx.textBaseline = 'alphabetic';
    const footerY = height - (config.ornamentStyle === 'GEOMETRIC_PAKPAK' ? 88 : 56) * s;
    drawTextWithSpacing(ctx, 'QUOTES PAKPAK', width / 2, footerY, 'CENTER', footerPx * 0.22);
  }
}
