// --- Maintenance DTOs ---
export interface MaintenanceDTO {
    id: string;
    description: string;
    isDone: boolean;
}

export interface MaintenanceCreateDTO {
    description: string;
    isDone: boolean;
}
