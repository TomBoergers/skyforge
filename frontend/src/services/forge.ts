import type { ProfitResult } from '../types';

export async function getSampleProfit(): Promise<ProfitResult> {
    const res = await fetch('/api/forge/sample');
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return res.json();
}
