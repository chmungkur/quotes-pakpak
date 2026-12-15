import type { CreatorTextAlign } from '../types/design';

export interface WrappedLine {
  text: string;
  width: number;
}

export interface WrappedTextBlock {
  lines: WrappedLine[];
  lineHeightPx: number;
  totalHeight: number;
  minLeft: number;
  maxRight: number;
}

export function measureTextWithSpacing(
  ctx: CanvasRenderingContext2D,
  text: string,
  letterSpacingPx: number,
): number {
  if (!text) return 0;
  if (Math.abs(letterSpacingPx) < 0.05) {
    return ctx.measureText(text).width;
  }
  const base = ctx.measureText(text).width;
  return base + Math.max(0, text.length - 1) * letterSpacingPx;
}

export function drawTextWithSpacing(
  ctx: CanvasRenderingContext2D,
  text: string,
  x: number,
  y: number,
  align: CreatorTextAlign,
  letterSpacingPx: number,
  stroke = false,
): void {
  if (!text) return;
  if (Math.abs(letterSpacingPx) < 0.05) {
    ctx.textAlign = align === 'LEFT' ? 'left' : align === 'RIGHT' ? 'right' : 'center';
    if (stroke) ctx.strokeText(text, x, y);
    else ctx.fillText(text, x, y);
    return;
  }

  const totalW = measureTextWithSpacing(ctx, text, letterSpacingPx);
  let cursorX = x;
  if (align === 'CENTER') cursorX = x - totalW / 2;
  else if (align === 'RIGHT') cursorX = x - totalW;

  ctx.textAlign = 'left';
  for (let i = 0; i < text.length; i++) {
    const ch = text[i];
    if (stroke) ctx.strokeText(ch, cursorX, y);
    else ctx.fillText(ch, cursorX, y);
    cursorX += ctx.measureText(ch).width + letterSpacingPx;
  }
}

export function layoutWrappedText(
  ctx: CanvasRenderingContext2D,
  rawText: string,
  maxWidthPx: number,
  fontSizePx: number,
  lineHeightMultiplier: number,
  letterSpacingEm: number,
  align: CreatorTextAlign,
  maxLines?: number,
): WrappedTextBlock {
  const letterSpacingPx = fontSizePx * letterSpacingEm;
  const paragraphs = rawText.split(/\r?\n/);
  const lines: WrappedLine[] = [];

  for (const para of paragraphs) {
    const trimmedPara = para;
    if (!trimmedPara) {
      lines.push({ text: '', width: 0 });
      continue;
    }
    const words = trimmedPara.split(/(\s+)/);
    let currentLine = '';

    for (const part of words) {
      const candidate = currentLine + part;
      const candW = measureTextWithSpacing(ctx, candidate.trimEnd(), letterSpacingPx);
      if (candW <= maxWidthPx || !currentLine.trim()) {
        // Handle single huge word exceeding maxWidth
        if (measureTextWithSpacing(ctx, part, letterSpacingPx) > maxWidthPx && !currentLine) {
          let chunk = '';
          for (const ch of part) {
            const testChunk = chunk + ch;
            if (measureTextWithSpacing(ctx, testChunk, letterSpacingPx) > maxWidthPx && chunk.length > 0) {
              lines.push({ text: chunk, width: measureTextWithSpacing(ctx, chunk, letterSpacingPx) });
              chunk = ch;
            } else {
              chunk = testChunk;
            }
          }
          currentLine = chunk;
        } else {
          currentLine = candidate;
        }
      } else {
        const finalized = currentLine.trimEnd();
        lines.push({ text: finalized, width: measureTextWithSpacing(ctx, finalized, letterSpacingPx) });
        currentLine = part.trimStart();
      }
    }
    if (currentLine.trim().length > 0 || paragraphs.length === 1) {
      const finalized = currentLine.trimEnd();
      lines.push({ text: finalized, width: measureTextWithSpacing(ctx, finalized, letterSpacingPx) });
    }
  }

  if (lines.length === 0) {
    lines.push({ text: '', width: 0 });
  }

  if (maxLines && lines.length > maxLines) {
    lines.length = maxLines;
    const last = lines[maxLines - 1];
    let clipped = last.text;
    while (clipped.length > 1 && measureTextWithSpacing(ctx, `${clipped}…`, letterSpacingPx) > maxWidthPx) {
      clipped = clipped.slice(0, -1).trimEnd();
    }
    const finalLast = `${clipped}…`;
    lines[maxLines - 1] = {
      text: finalLast,
      width: measureTextWithSpacing(ctx, finalLast, letterSpacingPx),
    };
  }

  const lineHeightPx = fontSizePx * Math.max(0.85, Math.min(2.0, lineHeightMultiplier));
  const totalHeight = lines.length * lineHeightPx;

  let minLeft = Infinity;
  let maxRight = -Infinity;
  for (const line of lines) {
    let left = 0;
    let right = line.width;
    if (align === 'CENTER') {
      left = (maxWidthPx - line.width) / 2;
      right = left + line.width;
    } else if (align === 'RIGHT') {
      left = maxWidthPx - line.width;
      right = maxWidthPx;
    }
    minLeft = Math.min(minLeft, left);
    maxRight = Math.max(maxRight, right);
  }
  if (!Number.isFinite(minLeft) || maxRight < minLeft) {
    minLeft = 0;
    maxRight = maxWidthPx;
  }

  return { lines, lineHeightPx, totalHeight, minLeft, maxRight };
}

export function canvasToBlob(
  canvas: HTMLCanvasElement,
  mimeType: string,
  quality = 0.95,
): Promise<Blob> {
  return new Promise((resolve, reject) => {
    canvas.toBlob(
      (blob) => {
        if (blob) resolve(blob);
        else reject(new Error('Gagal menghasilkan berkas gambar.'));
      },
      mimeType,
      quality,
    );
  });
}

export function triggerDownloadBlob(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  setTimeout(() => URL.revokeObjectURL(url), 4000);
}

export async function shareImageBlobOrFallback(
  blob: Blob,
  filename: string,
  title: string,
  text: string,
): Promise<'shared' | 'downloaded'> {
  const file = new File([blob], filename, { type: blob.type || 'image/png' });
  const nav = navigator as Navigator & {
    canShare?: (data?: ShareData) => boolean;
  };
  if (typeof nav.share === 'function' && (!nav.canShare || nav.canShare({ files: [file] }))) {
    try {
      await nav.share({
        title,
        text,
        files: [file],
      });
      return 'shared';
    } catch (err) {
      if (err instanceof DOMException && err.name === 'AbortError') {
        throw err;
      }
      // Fall through to download
    }
  }
  triggerDownloadBlob(blob, filename);
  return 'downloaded';
}
