export interface SearchHit {
  index: number;
  length: number;
}

export interface SearchPlan {
  hits: SearchHit[][];
  total: number;
}

function escapeRegExp(value: string): string {
  return value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}

export function planSearch(chunks: string[], query: string, cap = 200): SearchPlan {
  const needle = query.trim();
  const hits: SearchHit[][] = [];
  let total = 0;
  if (!needle) {
    return { hits: chunks.map(() => []), total: 0 };
  }
  const re = new RegExp(escapeRegExp(needle), "ig");
  for (const chunk of chunks) {
    const local: SearchHit[] = [];
    re.lastIndex = 0;
    let match: RegExpExecArray | null;
    while (total < cap && (match = re.exec(chunk))) {
      const length = match[0].length;
      local.push({ index: match.index, length });
      total += 1;
      if (length === 0) re.lastIndex += 1;
    }
    hits.push(local);
  }
  return { hits, total };
}
