import React, { useEffect, useMemo, useState } from 'react';
import { getSampleProfit } from '../../services/forge';
import type { UiItem } from '../../types';

const ItemList: React.FC = () => {
    const [items, setItems] = useState<UiItem[]>([]);
    const [searchTerm, setSearchTerm] = useState('');
    const [selectedCategory, setSelectedCategory] = useState<string>('all');
    const [sortBy, setSortBy] = useState<'profitPerHour'|'duration'|'costs'|'lbin'>('profitPerHour');
    const [loading, setLoading] = useState(false);
    const [error, setError]     = useState<string | null>(null);

    // Beim ersten Rendern die echten Daten laden
    useEffect(() => {
        (async () => {
            try {
                setLoading(true); setError(null);
                const p = await getSampleProfit();

                // Dauer schätzen: profit / profitPerHour = Stunden
                const duration = p.profitPerHour > 0 ? Number((p.profit / p.profitPerHour).toFixed(2)) : 0;

                // Achtung: im Sample ist outputQty=1 → lbin ≈ revenue
                const ui: UiItem = {
                    id: 1,
                    name: 'Refined Mithril',     // bis Backend Namen/Output-Item liefert
                    category: 'Forge',
                    duration,
                    costs: p.cost,
                    lbin: p.revenue,
                    profitPerHour: p.profitPerHour,
                    image: '⛏️',
                };

                setItems([ui]);
            } catch (e: any) {
                setError(e.message ?? 'Fehler beim Laden');
            } finally {
                setLoading(false);
            }
        })();
    }, []);

    const categories = useMemo(() => ['all', ...Array.from(new Set(items.map(i => i.category)))], [items]);

    const formatCurrency = (amount: number) =>
        new Intl.NumberFormat('de-DE', { style: 'currency', currency: 'EUR' }).format(amount);

    const sortedItems = useMemo(() => {
        return [...items].sort((a, b) => {
            switch (sortBy) {
                case 'profitPerHour': return b.profitPerHour - a.profitPerHour;
                case 'duration':      return a.duration - b.duration;
                case 'costs':         return a.costs - b.costs;
                case 'lbin':          return b.lbin - a.lbin;
                default:              return b.profitPerHour - a.profitPerHour;
            }
        });
    }, [items, sortBy]);

    const filteredItems = useMemo(() => {
        return sortedItems.filter(item => {
            const matchesSearch   = item.name.toLowerCase().includes(searchTerm.toLowerCase());
            const matchesCategory = selectedCategory === 'all' || item.category === selectedCategory;
            return matchesSearch && matchesCategory;
        });
    }, [sortedItems, searchTerm, selectedCategory]);

    const rankClass = (idx: number) =>
        idx === 0 ? 'rank gold' : idx === 1 ? 'rank silver' : idx === 2 ? 'rank bronze' : 'rank';

    return (
        <div>
            <div className="container">
                <div className="header">
                    <h1>SkyForge</h1>
                </div>

                <div className="card panel">
                    <div className="filters">
                        <input
                            className="input"
                            placeholder="Items suchen…"
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                        />

                        <select
                            className="select"
                            value={selectedCategory}
                            onChange={(e) => setSelectedCategory(e.target.value)}
                        >
                            {categories.map(c => (
                                <option key={c} value={c}>
                                    {c === 'all' ? 'Alle Kategorien' : c}
                                </option>
                            ))}
                        </select>

                        <select
                            className="select"
                            value={sortBy}
                            onChange={(e) => setSortBy(e.target.value as any)}
                        >
                            <option value="profitPerHour">Profit pro Stunde</option>
                            <option value="duration">Dauer (niedrigste)</option>
                            <option value="costs">Kosten (niedrigste)</option>
                            <option value="lbin">LBin (höchste)</option>
                        </select>
                    </div>
                </div>

                {loading && <div className="card panel">Lade Daten…</div>}
                {error &&   <div className="card panel" style={{color:'#b91c1c'}}>Fehler: {error}</div>}

                <div className="list">
                    {filteredItems.map((item, index) => (
                        <div key={item.id} className="card item">
                            <div className="row">
                                <div className="left">
                                    <div className={rankClass(index)}>#{index + 1}</div>
                                    <div className="avatar">{item.image}</div>
                                    <div>
                                        <h3 className="name">{item.name}</h3>
                                        <span className="badge">{item.category}</span>
                                    </div>
                                </div>

                                <div className="metrics">
                                    <div className="metric">
                                        <div className="label">Dauer</div>
                                        <div className="val">{item.duration}h</div>
                                    </div>
                                    <div className="metric">
                                        <div className="label">Kosten</div>
                                        <div className="val negative">{formatCurrency(item.costs)}</div>
                                    </div>
                                    <div className="metric">
                                        <div className="label">LBin</div>
                                        <div className="val">{formatCurrency(item.lbin)}</div>
                                    </div>
                                    <div className="metric">
                                        <div className="label">Pro Stunde</div>
                                        <div className="val positive">{formatCurrency(item.profitPerHour)}</div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    ))}
                </div>

                {(!loading && !error && filteredItems.length === 0) && (
                    <div className="card empty">
                        <div className="big">🔍</div>
                        <p>Keine Items gefunden</p>
                    </div>
                )}
            </div>
        </div>
    );
};

export default ItemList;
