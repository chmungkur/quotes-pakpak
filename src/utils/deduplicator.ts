import type {
  DeduplicationAuditReport,
  DuplicationStatus,
  QuoteEntity,
  SimilarMeaningWarning,
} from '../types/pakpak';

const NEAR_TEXT_THRESHOLD = 0.72;
const MEANING_SIMILARITY_THRESHOLD = 0.8;

export function normalizeText(raw: string): string {
  return raw
    .toLowerCase()
    .replace(/[^\p{L}\p{N}\s]/gu, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

function tokenizeWords(normalized: string): Set<string> {
  if (!normalized) return new Set();
  const parts = normalized.split(' ');
  const out = new Set<string>();
  for (const part of parts) {
    if (part) out.add(part);
  }
  return out;
}

function jaccardSets(a: Set<string>, b: Set<string>): number {
  if (a.size === 0 || b.size === 0) return 0;
  const [smaller, larger] = a.size <= b.size ? [a, b] : [b, a];
  let intersection = 0;
  for (const token of smaller) {
    if (larger.has(token)) intersection++;
  }
  if (intersection === 0) return 0;
  const union = a.size + b.size - intersection;
  return intersection / union;
}

export function tokenJaccard(a: string, b: string): number {
  return jaccardSets(tokenizeWords(a), tokenizeWords(b));
}

export function levenshteinSimilarity(a: string, b: string): number {
  const maxLen = Math.max(a.length, b.length);
  if (maxLen === 0) return 1.0;
  const dp = new Int32Array(b.length + 1);
  for (let j = 0; j <= b.length; j++) dp[j] = j;
  for (let i = 1; i <= a.length; i++) {
    let prev = dp[0];
    dp[0] = i;
    for (let j = 1; j <= b.length; j++) {
      const temp = dp[j];
      const cost = a.charCodeAt(i - 1) === b.charCodeAt(j - 1) ? 0 : 1;
      dp[j] = Math.min(dp[j] + 1, dp[j - 1] + 1, prev + cost);
      prev = temp;
    }
  }
  return 1.0 - dp[b.length] / maxLen;
}

export function combinedSentenceSimilarity(a: string, b: string): number {
  if (!a || !b) return 0;
  if (a === b) return 1.0;
  const jaccard = tokenJaccard(a, b);
  const lev = levenshteinSimilarity(a, b);
  return jaccard * 0.55 + lev * 0.45;
}

export function checkCandidate(
  pakpakText: string,
  indonesianMeaning: string,
  existingQuotes: QuoteEntity[],
): DuplicationStatus {
  const trimmedRaw = pakpakText.trim();
  const normalizedCandidate = normalizeText(pakpakText);
  const normalizedMeaning = normalizeText(indonesianMeaning);
  const existingNorms: string[] = [];

  for (const existing of existingQuotes) {
    const existingTrimmed = existing.pakpakText.trim();
    if (existingTrimmed === trimmedRaw) {
      return {
        type: 'EXACT_DUPLICATE',
        matchedQuoteId: existing.id,
        reason: `Teks Pakpak sama persis dengan entri ${existing.id}`,
      };
    }
    if (existingTrimmed.toLowerCase() === trimmedRaw.toLowerCase()) {
      return {
        type: 'EXACT_DUPLICATE',
        matchedQuoteId: existing.id,
        reason: `Teks Pakpak sama (hanya berbeda huruf besar/kecil) dengan ${existing.id}`,
      };
    }
    const existingNorm = existing.normalizedKey || normalizeText(existing.pakpakText);
    if (existingNorm === normalizedCandidate && normalizedCandidate.length > 0) {
      return {
        type: 'EXACT_DUPLICATE',
        matchedQuoteId: existing.id,
        reason: `Teks Pakpak sama setelah normalisasi spasi & tanda baca dengan ${existing.id}`,
      };
    }
    existingNorms.push(existingNorm);
  }

  const candTokens = tokenizeWords(normalizedCandidate);
  for (let i = 0; i < existingQuotes.length; i++) {
    const existing = existingQuotes[i];
    const existingNorm = existingNorms[i];
    const lenMax = Math.max(normalizedCandidate.length, existingNorm.length);
    const levUpperBound =
      lenMax === 0 ? 1.0 : 1.0 - Math.abs(normalizedCandidate.length - existingNorm.length) / lenMax;
    if (0.55 + levUpperBound * 0.45 < NEAR_TEXT_THRESHOLD) continue;

    const existingTokens = tokenizeWords(existingNorm);
    const jaccard = jaccardSets(candTokens, existingTokens);
    if (jaccard * 0.55 + levUpperBound * 0.45 >= NEAR_TEXT_THRESHOLD) {
      const lev = levenshteinSimilarity(normalizedCandidate, existingNorm);
      const textSim = jaccard * 0.55 + lev * 0.45;
      if (textSim >= NEAR_TEXT_THRESHOLD) {
        return {
          type: 'NEAR_TEXT_DUPLICATE',
          matchedQuoteId: existing.id,
          similarity: textSim,
          reason: `Kemiripan kalimat Pakpak ${Math.floor(textSim * 100)}% dengan ${existing.id}`,
        };
      }
    }
  }

  if (normalizedMeaning.length > 0) {
    const candMeaningTokens = tokenizeWords(normalizedMeaning);
    for (const existing of existingQuotes) {
      const existingMeaningNorm = normalizeText(existing.indonesianTranslation);
      const meaningSim = jaccardSets(candMeaningTokens, tokenizeWords(existingMeaningNorm));
      if (meaningSim >= MEANING_SIMILARITY_THRESHOLD) {
        return {
          type: 'SIMILAR_MEANING_WARNING',
          matchedQuoteId: existing.id,
          similarity: meaningSim,
          reason: `Kemiripan makna terjemahan ${Math.floor(meaningSim * 100)}% dengan ${existing.id} (perlu pemeriksaan manual)`,
        };
      }
    }
  }

  return { type: 'UNIQUE' };
}

interface IndexedAccepted {
  id: string;
  normalizedText: string;
  textTokens: Set<string>;
  meaningTokens: Set<string>;
}

export function deduplicateBatch(
  candidates: QuoteEntity[],
): { accepted: QuoteEntity[]; report: DeduplicationAuditReport } {
  const accepted: QuoteEntity[] = [];
  const acceptedMeta: IndexedAccepted[] = [];
  const seenRaw = new Set<string>();
  const seenLower = new Set<string>();
  const seenNorm = new Set<string>();
  let rejectedExact = 0;
  let rejectedNear = 0;
  const warnings: SimilarMeaningWarning[] = [];

  for (const candidate of candidates) {
    const trimmedRaw = candidate.pakpakText.trim();
    const lowerRaw = trimmedRaw.toLowerCase();
    const normalizedCandidate = candidate.normalizedKey || normalizeText(trimmedRaw);

    if (
      seenRaw.has(trimmedRaw) ||
      seenLower.has(lowerRaw) ||
      (normalizedCandidate.length > 0 && seenNorm.has(normalizedCandidate))
    ) {
      rejectedExact++;
      continue;
    }

    const candTokens = tokenizeWords(normalizedCandidate);
    let isNearDup = false;
    for (const meta of acceptedMeta) {
      const lenMax = Math.max(normalizedCandidate.length, meta.normalizedText.length);
      const levUpperBound =
        lenMax === 0 ? 1.0 : 1.0 - Math.abs(normalizedCandidate.length - meta.normalizedText.length) / lenMax;
      if (0.55 + levUpperBound * 0.45 < NEAR_TEXT_THRESHOLD) continue;

      const jaccard = jaccardSets(candTokens, meta.textTokens);
      if (jaccard * 0.55 + levUpperBound * 0.45 >= NEAR_TEXT_THRESHOLD) {
        const lev = levenshteinSimilarity(normalizedCandidate, meta.normalizedText);
        const textSim = jaccard * 0.55 + lev * 0.45;
        if (textSim >= NEAR_TEXT_THRESHOLD) {
          isNearDup = true;
          break;
        }
      }
    }

    if (isNearDup) {
      rejectedNear++;
      continue;
    }

    const normalizedMeaning = normalizeText(candidate.indonesianTranslation);
    const meaningTokens = tokenizeWords(normalizedMeaning);
    if (meaningTokens.size > 0) {
      for (const meta of acceptedMeta) {
        if (meta.meaningTokens.size === 0) continue;
        const meaningSim = jaccardSets(meaningTokens, meta.meaningTokens);
        if (meaningSim >= MEANING_SIMILARITY_THRESHOLD) {
          warnings.push({
            matchedQuoteId: meta.id,
            similarity: meaningSim,
            reason: `Kemiripan makna terjemahan ${Math.floor(meaningSim * 100)}% dengan ${meta.id} (perlu pemeriksaan manual)`,
          });
          break;
        }
      }
    }

    seenRaw.add(trimmedRaw);
    seenLower.add(lowerRaw);
    if (normalizedCandidate.length > 0) seenNorm.add(normalizedCandidate);
    accepted.push(candidate);
    acceptedMeta.push({
      id: candidate.id,
      normalizedText: normalizedCandidate,
      textTokens: candTokens,
      meaningTokens,
    });
  }

  return {
    accepted,
    report: {
      totalInput: candidates.length,
      acceptedCount: accepted.length,
      rejectedExactCount: rejectedExact,
      rejectedNearTextCount: rejectedNear,
      meaningWarnings: warnings,
    },
  };
}
