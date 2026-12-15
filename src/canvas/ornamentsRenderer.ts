import {
  argbToCssRgba,
  type CreatorTexture,
  type PakpakOrnamentElementId,
} from '../types/design';
import { getCachedImageSync } from '../data/designProjectsStore';

export function drawCircularEmblemCanvas(
  ctx: CanvasRenderingContext2D,
  centerX: number,
  centerY: number,
  diameter: number,
  borderColorCss: string,
  borderWidth: number,
  alpha = 1,
): void {
  const radius = diameter / 2;
  const img = getCachedImageSync('/assets/ic_pakpak_emblem.jpg');

  ctx.save();
  ctx.globalAlpha = alpha;
  ctx.beginPath();
  ctx.arc(centerX, centerY, radius, 0, Math.PI * 2);
  ctx.closePath();

  if (img) {
    ctx.save();
    ctx.clip();
    ctx.drawImage(img, centerX - radius, centerY - radius, diameter, diameter);
    ctx.restore();
  } else {
    ctx.fillStyle = '#9E1B1E';
    ctx.fill();
  }

  ctx.strokeStyle = borderColorCss;
  ctx.lineWidth = Math.max(1.5, borderWidth);
  ctx.beginPath();
  ctx.arc(centerX, centerY, radius, 0, Math.PI * 2);
  ctx.stroke();
  ctx.restore();
}

export function drawTextureOverlayCanvas(
  ctx: CanvasRenderingContext2D,
  texture: CreatorTexture,
  alpha: number,
  width: number,
  height: number,
  s: number,
): void {
  if (texture === 'NONE') return;
  const clampedAlpha = Math.max(0.02, Math.min(0.75, alpha));

  ctx.save();
  if (texture === 'PAPER') {
    const step = Math.max(14, 24 * s);
    let y = 0;
    let idx = 0;
    while (y < height) {
      const offset = ((idx * 37) % 19) * s;
      ctx.strokeStyle =
        idx % 2 === 0
          ? `rgba(255, 250, 236, ${(clampedAlpha / 3).toFixed(4)})`
          : `rgba(80, 62, 46, ${(clampedAlpha / 4).toFixed(4)})`;
      ctx.lineWidth = Math.max(1, (idx % 2 === 0 ? 1.4 : 1.2) * s);
      ctx.beginPath();
      ctx.moveTo(0, y);
      ctx.lineTo(width, y + offset * 0.25);
      ctx.stroke();
      y += step;
      idx++;
    }
  } else if (texture === 'CANVAS') {
    const step = Math.max(10, 14 * s);
    ctx.strokeStyle = `rgba(245, 238, 224, ${(clampedAlpha / 3).toFixed(4)})`;
    ctx.lineWidth = Math.max(1, 1.2 * s);
    for (let x = 0; x < width; x += step) {
      ctx.beginPath();
      ctx.moveTo(x, 0);
      ctx.lineTo(x, height);
      ctx.stroke();
    }
    ctx.strokeStyle = `rgba(30, 24, 20, ${(clampedAlpha / 4).toFixed(4)})`;
    for (let y = 0; y < height; y += step) {
      ctx.beginPath();
      ctx.moveTo(0, y);
      ctx.lineTo(width, y);
      ctx.stroke();
    }
  } else if (texture === 'GRAIN') {
    let seed = 0x5eed1234n;
    const mask = (1n << 64n) - 1n;
    const count = Math.max(180, Math.min(1400, Math.floor((width * height) / 900)));
    const dotR = Math.max(0.8, 1.3 * s);
    const aStr = (clampedAlpha / 3).toFixed(4);
    for (let i = 0; i < count; i++) {
      seed = (seed * 6364136223846793005n + 1442695040888963407n) & mask;
      const px = (Number((seed >> 16n) & 0xffffn) / 65535) * width;
      seed = (seed * 6364136223846793005n + 1442695040888963407n) & mask;
      const py = (Number((seed >> 16n) & 0xffffn) / 65535) * height;
      ctx.fillStyle = i % 2 === 0 ? `rgba(255, 255, 255, ${aStr})` : `rgba(18, 16, 15, ${aStr})`;
      ctx.beginPath();
      ctx.arc(px, py, dotR, 0, Math.PI * 2);
      ctx.fill();
    }
  } else if (texture === 'OLES_WEAVE') {
    const step = Math.max(36, 64 * s);
    const aStr = (clampedAlpha / 3).toFixed(4);
    ctx.lineWidth = Math.max(1, 1.6 * s);
    let y = step / 2;
    let row = 0;
    while (y < height + step) {
      let x = row % 2 === 0 ? 0 : step / 2;
      ctx.strokeStyle =
        row % 2 === 0 ? `rgba(227, 190, 75, ${aStr})` : `rgba(158, 27, 30, ${aStr})`;
      while (x < width + step) {
        const r = step * 0.34;
        ctx.beginPath();
        ctx.moveTo(x, y - r);
        ctx.lineTo(x + r, y);
        ctx.lineTo(x, y + r);
        ctx.lineTo(x - r, y);
        ctx.closePath();
        ctx.stroke();
        x += step;
      }
      y += step * 0.7;
      row++;
    }
  }
  ctx.restore();
}

function drawRoundedRectPath(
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

export function drawPakpakOrnamentCanvas(
  ctx: CanvasRenderingContext2D,
  element: PakpakOrnamentElementId,
  boxW: number,
  boxH: number,
  primaryArgb: number,
  secondaryArgb: number,
  alphaFactor: number,
  strokeScale: number,
): void {
  const halfW = boxW / 2;
  const halfH = boxH / 2;
  const primary = argbToCssRgba(primaryArgb, alphaFactor);
  const secondary = argbToCssRgba(secondaryArgb, alphaFactor);
  const ivory = argbToCssRgba(0xfffaf6ee, alphaFactor);
  const obsidian = argbToCssRgba(0xff1c1714, alphaFactor);
  const strokeBase = Math.max(1.6, Math.min(boxW, boxH) * 0.032);

  ctx.save();
  switch (element) {
    case 'LOGO_QUOTES_PAKPAK': {
      const diameter = Math.min(boxW, boxH) * 0.72;
      const emblemCY = -halfH * 0.14;
      drawCircularEmblemCanvas(ctx, 0, emblemCY, diameter, primary, Math.max(1.6, strokeBase * 1.15), alphaFactor);
      ctx.fillStyle = primary;
      ctx.font = `700 ${Math.max(9, boxH * 0.14)}px "Playfair Display", Georgia, serif`;
      ctx.textAlign = 'center';
      ctx.textBaseline = 'alphabetic';
      ctx.fillText('QUOTES PAKPAK', 0, emblemCY + diameter / 2 + boxH * 0.19);
      break;
    }

    case 'SAPO_PAKPAK': {
      ctx.fillStyle = primary;
      ctx.beginPath();
      ctx.moveTo(0, -halfH * 0.85);
      ctx.lineTo(halfW * 0.72, -halfH * 0.12);
      ctx.lineTo(halfW * 0.56, -halfH * 0.04);
      ctx.lineTo(-halfW * 0.56, -halfH * 0.04);
      ctx.lineTo(-halfW * 0.72, -halfH * 0.12);
      ctx.closePath();
      ctx.fill();

      ctx.fillStyle = secondary;
      ctx.beginPath();
      ctx.moveTo(0, -halfH * 0.62);
      ctx.lineTo(halfW * 0.36, -halfH * 0.12);
      ctx.lineTo(-halfW * 0.36, -halfH * 0.12);
      ctx.closePath();
      ctx.fill();

      ctx.fillStyle = primary;
      ctx.fillRect(-halfW * 0.42, -halfH * 0.04, halfW * 0.84, halfH * 0.46);
      ctx.fillStyle = secondary;
      ctx.fillRect(-halfW * 0.12, halfH * 0.08, halfW * 0.24, halfH * 0.34);

      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(1.5, strokeBase * 0.9);
      for (const sx of [-halfW * 0.32, 0, halfW * 0.32]) {
        ctx.beginPath();
        ctx.moveTo(sx, halfH * 0.42);
        ctx.lineTo(sx, halfH * 0.72);
        ctx.stroke();
      }
      ctx.beginPath();
      ctx.moveTo(-halfW * 0.52, halfH * 0.72);
      ctx.lineTo(halfW * 0.52, halfH * 0.72);
      ctx.stroke();
      break;
    }

    case 'OLES_PAKPAK_STRIP': {
      const bandH = boxH * 0.24;
      ctx.fillStyle = primary;
      ctx.fillRect(-halfW, -bandH * 0.6, boxW, bandH * 0.35);
      ctx.fillStyle = obsidian;
      ctx.fillRect(-halfW, -bandH * 0.25, boxW, bandH * 0.5);
      ctx.fillStyle = secondary;
      ctx.fillRect(-halfW, bandH * 0.25, boxW, bandH * 0.35);
      const count = 7;
      const step = (boxW * 0.88) / count;
      const startX = -boxW * 0.44 + step / 2;
      const dR = bandH * 0.22;
      for (let i = 0; i < count; i++) {
        const cx = startX + i * step;
        ctx.fillStyle = i % 2 === 0 ? secondary : ivory;
        ctx.beginPath();
        ctx.moveTo(cx, -dR);
        ctx.lineTo(cx + dR * 1.1, 0);
        ctx.lineTo(cx, dR);
        ctx.lineTo(cx - dR * 1.1, 0);
        ctx.closePath();
        ctx.fill();
      }
      break;
    }

    case 'BINTANG_NJUAH': {
      const pts = 8;
      ctx.fillStyle = primary;
      ctx.beginPath();
      for (let i = 0; i < pts * 2; i++) {
        const r = i % 2 === 0 ? halfW * 0.82 : halfW * 0.34;
        const ang = (i * Math.PI) / pts - Math.PI / 2;
        const px = Math.cos(ang) * r;
        const py = Math.sin(ang) * r;
        if (i === 0) ctx.moveTo(px, py);
        else ctx.lineTo(px, py);
      }
      ctx.closePath();
      ctx.fill();

      ctx.fillStyle = secondary;
      ctx.beginPath();
      ctx.arc(0, 0, halfW * 0.2, 0, Math.PI * 2);
      ctx.fill();
      break;
    }

    case 'PUNCAK_SAPO': {
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(2, strokeBase * 1.4);
      ctx.lineCap = 'round';
      ctx.lineJoin = 'round';
      ctx.beginPath();
      ctx.moveTo(-halfW * 0.8, halfH * 0.25);
      ctx.quadraticCurveTo(-halfW * 0.32, halfH * 0.35, 0, -halfH * 0.45);
      ctx.quadraticCurveTo(halfW * 0.32, halfH * 0.35, halfW * 0.8, halfH * 0.25);
      ctx.stroke();

      ctx.fillStyle = secondary;
      ctx.beginPath();
      ctx.arc(0, -halfH * 0.52, Math.max(3, strokeBase * 1.2), 0, Math.PI * 2);
      ctx.fill();
      break;
    }

    case 'STIKER_NJUAH': {
      drawRoundedRectPath(ctx, -halfW * 0.92, -halfH * 0.32, boxW * 0.92, boxH * 0.32, halfH * 0.32);
      ctx.fillStyle = primary;
      ctx.fill();
      ctx.strokeStyle = secondary;
      ctx.lineWidth = Math.max(2, strokeBase);
      ctx.stroke();

      ctx.fillStyle = ivory;
      ctx.font = `700 ${Math.max(12, boxH * 0.21)}px "Plus Jakarta Sans", sans-serif`;
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillText('NJUAH-NJUAH!', 0, 0);
      break;
    }

    case 'STIKER_LIAS_ATE': {
      drawRoundedRectPath(ctx, -halfW * 0.9, -halfH * 0.3, boxW * 0.9, boxH * 0.3, halfH * 0.3);
      ctx.fillStyle = primary;
      ctx.fill();
      ctx.strokeStyle = secondary;
      ctx.lineWidth = Math.max(2, strokeBase);
      ctx.stroke();

      ctx.fillStyle = secondary;
      ctx.font = `700 ${Math.max(12, boxH * 0.21)}px "Plus Jakarta Sans", sans-serif`;
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillText('LIAS ATE!', 0, 0);
      break;
    }

    case 'STIKER_SEGEL_PAKPAK': {
      const outerR = Math.min(halfW, halfH) * 0.85;
      const innerR = outerR * 0.72;
      ctx.fillStyle = primary;
      ctx.beginPath();
      ctx.arc(0, 0, outerR, 0, Math.PI * 2);
      ctx.fill();

      ctx.strokeStyle = secondary;
      ctx.lineWidth = Math.max(2, strokeBase * 1.1);
      ctx.beginPath();
      ctx.arc(0, 0, outerR * 0.9, 0, Math.PI * 2);
      ctx.stroke();

      ctx.setLineDash([8 * strokeScale, 5 * strokeScale]);
      ctx.beginPath();
      ctx.arc(0, 0, innerR, 0, Math.PI * 2);
      ctx.stroke();
      ctx.setLineDash([]);

      ctx.fillStyle = ivory;
      ctx.font = `700 ${Math.max(10, boxH * 0.16)}px "Playfair Display", serif`;
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillText('PAKPAK', 0, 0);
      break;
    }

    case 'BINGKAI_EMAS_GANDA': {
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(2, strokeBase * 1.15);
      ctx.strokeRect(-halfW * 0.96, -halfH * 0.96, boxW * 0.96, boxH * 0.96);

      ctx.strokeStyle = secondary;
      ctx.lineWidth = Math.max(1.2, strokeBase * 0.55);
      ctx.strokeRect(-halfW * 0.9, -halfH * 0.9, boxW * 0.9, boxH * 0.9);
      break;
    }

    case 'BINGKAI_SIKU_KLASIK': {
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(2, strokeBase * 1.25);
      ctx.lineCap = 'square';
      const arm = halfW * 0.34;
      const xL = -halfW * 0.94;
      const xR = halfW * 0.94;
      const yT = -halfH * 0.94;
      const yB = halfH * 0.94;
      const segs: [number, number, number, number][] = [
        [xL, yT, xL + arm, yT],
        [xL, yT, xL, yT + arm],
        [xR, yT, xR - arm, yT],
        [xR, yT, xR, yT + arm],
        [xL, yB, xL + arm, yB],
        [xL, yB, xL, yB - arm],
        [xR, yB, xR - arm, yB],
        [xR, yB, xR, yB - arm],
      ];
      for (const [x1, y1, x2, y2] of segs) {
        ctx.beginPath();
        ctx.moveTo(x1, y1);
        ctx.lineTo(x2, y2);
        ctx.stroke();
      }
      break;
    }

    case 'BINGKAI_GARIS_HALUS': {
      drawRoundedRectPath(ctx, -halfW * 0.94, -halfH * 0.94, boxW * 0.94, boxH * 0.94, 20 * strokeScale);
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(1.4, strokeBase * 0.7);
      ctx.stroke();
      break;
    }

    case 'BINGKAI_POLAROID': {
      drawRoundedRectPath(ctx, -halfW * 0.9, -halfH * 0.9, boxW * 0.9, boxH * 0.9, 12 * strokeScale);
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(4, strokeBase * 2.2);
      ctx.stroke();

      ctx.fillStyle = primary;
      ctx.fillRect(-halfW * 0.9, halfH * 0.56, boxW * 0.9, halfH * 0.34);

      ctx.strokeStyle = secondary;
      ctx.lineWidth = Math.max(1.2, strokeBase * 0.45);
      ctx.strokeRect(-halfW * 0.9, -halfH * 0.9, boxW * 0.9, boxH * 0.9);
      break;
    }

    case 'BINGKAI_EDITORIAL': {
      drawRoundedRectPath(ctx, -halfW * 0.94, -halfH * 0.94, boxW * 0.94, boxH * 0.94, 24 * strokeScale);
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(2, strokeBase * 1.15);
      ctx.stroke();

      ctx.fillStyle = secondary;
      ctx.fillRect(-halfW * 0.28, -halfH * 0.95, halfW * 0.56, halfH * 0.04);
      break;
    }

    case 'KOTAK_ISI': {
      drawRoundedRectPath(ctx, -halfW * 0.85, -halfH * 0.55, boxW * 0.85, boxH * 0.55, 16 * strokeScale);
      ctx.fillStyle = primary;
      ctx.fill();
      break;
    }

    case 'KOTAK_GARIS': {
      drawRoundedRectPath(ctx, -halfW * 0.85, -halfH * 0.55, boxW * 0.85, boxH * 0.55, 16 * strokeScale);
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(2, strokeBase * 1.2);
      ctx.stroke();
      break;
    }

    case 'LINGKARAN_ISI': {
      ctx.fillStyle = primary;
      ctx.beginPath();
      ctx.arc(0, 0, Math.min(halfW, halfH) * 0.78, 0, Math.PI * 2);
      ctx.fill();
      break;
    }

    case 'LINGKARAN_CINCIN': {
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(2, strokeBase * 1.4);
      ctx.beginPath();
      ctx.arc(0, 0, Math.min(halfW, halfH) * 0.78, 0, Math.PI * 2);
      ctx.stroke();
      break;
    }

    case 'BELAH_KETUPAT': {
      ctx.fillStyle = primary;
      ctx.beginPath();
      ctx.moveTo(0, -halfH * 0.82);
      ctx.lineTo(halfW * 0.82, 0);
      ctx.lineTo(0, halfH * 0.82);
      ctx.lineTo(-halfW * 0.82, 0);
      ctx.closePath();
      ctx.fill();
      break;
    }

    case 'SEGITIGA': {
      ctx.fillStyle = primary;
      ctx.beginPath();
      ctx.moveTo(0, -halfH * 0.75);
      ctx.lineTo(halfW * 0.8, halfH * 0.65);
      ctx.lineTo(-halfW * 0.8, halfH * 0.65);
      ctx.closePath();
      ctx.fill();
      break;
    }

    case 'KAPSUL_ISI': {
      drawRoundedRectPath(ctx, -halfW * 0.9, -halfH * 0.34, boxW * 0.9, boxH * 0.34, halfH * 0.34);
      ctx.fillStyle = primary;
      ctx.fill();
      break;
    }

    case 'HEKSAGON': {
      const r = Math.min(halfW, halfH) * 0.82;
      ctx.beginPath();
      for (let i = 0; i < 6; i++) {
        const ang = (i * Math.PI) / 3 - Math.PI / 6;
        const px = Math.cos(ang) * r;
        const py = Math.sin(ang) * r;
        if (i === 0) ctx.moveTo(px, py);
        else ctx.lineTo(px, py);
      }
      ctx.closePath();
      ctx.fillStyle = primary;
      ctx.fill();
      ctx.strokeStyle = secondary;
      ctx.lineWidth = Math.max(1.6, strokeBase * 0.8);
      ctx.stroke();
      break;
    }

    case 'STIKER_PITA_EMAS': {
      ctx.beginPath();
      ctx.moveTo(-halfW * 0.9, -halfH * 0.24);
      ctx.lineTo(halfW * 0.9, -halfH * 0.24);
      ctx.lineTo(halfW * 0.74, 0);
      ctx.lineTo(halfW * 0.9, halfH * 0.24);
      ctx.lineTo(-halfW * 0.9, halfH * 0.24);
      ctx.lineTo(-halfW * 0.74, 0);
      ctx.closePath();
      ctx.fillStyle = primary;
      ctx.fill();
      ctx.strokeStyle = secondary;
      ctx.lineWidth = Math.max(1.6, strokeBase * 0.85);
      ctx.stroke();
      break;
    }

    case 'STIKER_BINTANG_5': {
      const pts = 5;
      const rOuter = Math.min(halfW, halfH) * 0.84;
      const rInner = rOuter * 0.42;
      ctx.beginPath();
      for (let i = 0; i < pts * 2; i++) {
        const r = i % 2 === 0 ? rOuter : rInner;
        const ang = (i * Math.PI) / pts - Math.PI / 2;
        const px = Math.cos(ang) * r;
        const py = Math.sin(ang) * r;
        if (i === 0) ctx.moveTo(px, py);
        else ctx.lineTo(px, py);
      }
      ctx.closePath();
      ctx.fillStyle = primary;
      ctx.fill();
      break;
    }

    case 'STIKER_DELENG': {
      ctx.fillStyle = primary;
      ctx.beginPath();
      ctx.moveTo(-halfW * 0.9, halfH * 0.45);
      ctx.lineTo(-halfW * 0.2, -halfH * 0.48);
      ctx.lineTo(halfW * 0.45, halfH * 0.45);
      ctx.closePath();
      ctx.fill();

      ctx.fillStyle = secondary;
      ctx.beginPath();
      ctx.moveTo(-halfW * 0.15, halfH * 0.45);
      ctx.lineTo(halfW * 0.35, -halfH * 0.26);
      ctx.lineTo(halfW * 0.9, halfH * 0.45);
      ctx.closePath();
      ctx.fill();

      ctx.beginPath();
      ctx.arc(halfW * 0.46, -halfH * 0.46, Math.min(halfW, halfH) * 0.15, 0, Math.PI * 2);
      ctx.fill();
      break;
    }

    case 'GARIS_BERLIAN': {
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(1.8, strokeBase * 0.85);
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.moveTo(-halfW * 0.92, 0);
      ctx.lineTo(-halfW * 0.16, 0);
      ctx.moveTo(halfW * 0.16, 0);
      ctx.lineTo(halfW * 0.92, 0);
      ctx.stroke();

      const r = halfH * 0.14;
      ctx.fillStyle = secondary;
      ctx.beginPath();
      ctx.moveTo(0, -r);
      ctx.lineTo(r * 1.2, 0);
      ctx.lineTo(0, r);
      ctx.lineTo(-r * 1.2, 0);
      ctx.closePath();
      ctx.fill();
      break;
    }

    case 'GARIS_TUNGGAL': {
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(2, strokeBase * 1.1);
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.moveTo(-halfW * 0.92, 0);
      ctx.lineTo(halfW * 0.92, 0);
      ctx.stroke();
      break;
    }

    case 'TANDA_KUTIP': {
      ctx.fillStyle = primary;
      ctx.font = `700 ${Math.max(28, boxH * 0.85)}px "Playfair Display", Georgia, serif`;
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillText('“', 0, boxH * 0.12);
      break;
    }

    case 'LENCANA_PILL': {
      drawRoundedRectPath(ctx, -halfW * 0.92, -halfH * 0.24, boxW * 0.92, boxH * 0.24, halfH * 0.24);
      ctx.fillStyle = primary;
      ctx.fill();
      ctx.strokeStyle = secondary;
      ctx.lineWidth = Math.max(1.5, strokeBase * 0.7);
      ctx.setLineDash([10 * strokeScale, 6 * strokeScale]);
      ctx.stroke();
      ctx.setLineDash([]);
      break;
    }

    case 'SIMBOL_KILAU': {
      ctx.fillStyle = primary;
      ctx.beginPath();
      ctx.moveTo(0, -halfH * 0.85);
      ctx.quadraticCurveTo(0, 0, halfW * 0.85, 0);
      ctx.quadraticCurveTo(0, 0, 0, halfH * 0.85);
      ctx.quadraticCurveTo(0, 0, -halfW * 0.85, 0);
      ctx.quadraticCurveTo(0, 0, 0, -halfH * 0.85);
      ctx.closePath();
      ctx.fill();

      ctx.fillStyle = secondary;
      ctx.beginPath();
      ctx.arc(halfW * 0.56, -halfH * 0.52, Math.max(2, Math.min(halfW, halfH) * 0.11), 0, Math.PI * 2);
      ctx.fill();
      break;
    }

    case 'SIMBOL_HATI': {
      ctx.fillStyle = primary;
      ctx.beginPath();
      ctx.moveTo(0, halfH * 0.72);
      ctx.bezierCurveTo(-halfW * 1.05, halfH * 0.1, -halfW * 0.82, -halfH * 0.82, 0, -halfH * 0.26);
      ctx.bezierCurveTo(halfW * 0.82, -halfH * 0.82, halfW * 1.05, halfH * 0.1, 0, halfH * 0.72);
      ctx.closePath();
      ctx.fill();
      break;
    }

    case 'DEKOR_SUDUT_MODERN': {
      ctx.lineCap = 'round';
      ctx.strokeStyle = primary;
      ctx.lineWidth = Math.max(2.2, strokeBase * 1.4);
      ctx.beginPath();
      ctx.moveTo(-halfW * 0.75, -halfH * 0.75);
      ctx.lineTo(halfW * 0.55, -halfH * 0.75);
      ctx.moveTo(-halfW * 0.75, -halfH * 0.75);
      ctx.lineTo(-halfW * 0.75, halfH * 0.55);
      ctx.stroke();

      ctx.strokeStyle = secondary;
      ctx.lineWidth = Math.max(1.6, strokeBase * 0.8);
      ctx.beginPath();
      ctx.moveTo(-halfW * 0.5, -halfH * 0.5);
      ctx.lineTo(halfW * 0.28, -halfH * 0.5);
      ctx.moveTo(-halfW * 0.5, -halfH * 0.5);
      ctx.lineTo(-halfW * 0.5, halfH * 0.28);
      ctx.stroke();
      break;
    }
  }
  ctx.restore();
}
