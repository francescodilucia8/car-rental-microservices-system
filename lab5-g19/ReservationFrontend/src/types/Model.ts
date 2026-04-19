// --- Pricing DTO ---
export interface PricingDTO {
    id?: string;
    costPerDay: number;
    model?: ModelDTO | null;
}

// --- Model DTO ---
export interface ModelDTO {
    id: string;
    model: string;
    manufacturer: string;
    modelYear: number;
    segment: "COMPACT" | "SUV" | "SPORTS" | "BUS" | string;
    numberOfDoors?: number;
    seatingCapacity?: number;
    luggageCapacity?: number;
    category: "BASIC" | "SPORTS" | "LUXURY" | string;
    pricing: PricingDTO;
    vehicle?: (string | null)[] | null;
}
