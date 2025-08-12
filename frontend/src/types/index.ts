export type ProfitResult = {
    recipeId: string;
    cost: number;
    revenue: number;
    profit: number;
    profitPerHour: number;
    roiPercent: number;
};

// UI-Item (nur fürs Frontend)
export type UiItem = {
    id: number;
    name: string;
    category: string;
    duration: number;      // in Stunden
    costs: number;
    lbin: number;          // hier: vereinfacht = revenue (Sample hat outputQty=1)
    profitPerHour: number;
    image: string;
};
