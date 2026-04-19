import { ModelDTO } from "./Model";
import {MaintenanceDTO} from "./MaintenanceDTO.ts";

// --- Status Tracking DTO ---
export interface StatusTrackingDTO {
    id?: string;
    status: "AVAILABLE" | "RENTED" | "UNDER_MAINTENANCE" | string;
    kilometersTravelled: number;
    date?: string; // LocalDateTime
    maintenance?: MaintenanceDTO | null;
    vehicle?: string | null;
}

// --- Additional Note DTO ---
export interface AdditionalNoteDTO {
    id?: string;
    note: string;
    date?: string;
    vehicle?: string | null;
}

// --- Feature DTO ---
export interface FeatureDTO {
    id?: string;
    name: string;
    vehicle?: string | null;
}

// --- Technical Spec DTO ---
export interface TechnicalSpecDTO {
    id: string;
    driveTrain: "AWD" | "RWD" | "FWD" | string;
    engineType: "GASOLINE" | "DIESEL" | "ELECTRIC" | string;
    motorDisplacement: number;
    transmission: "MANUAL" | "AUTOMATIC" | string;
    vehicle?: string | null;
}

// --- Vehicle Full DTO ---
export interface Vehicle {
    id: string;
    licencePlate: string;
    vehicleIdentificationNumber: string;
    model: ModelDTO | null;
    technicalSpec: TechnicalSpecDTO | null;
    statusTracking: StatusTrackingDTO[];
    additionalNotes: AdditionalNoteDTO[];
    features: FeatureDTO[];
}

export interface VehiclePostDTO {
    licencePlate: string;
    vehicleIdentificationNumber: string;
    model:
        | { id: string }
        | {
        model: string;
        manufacturer: string;
        category: string;
    };
    technicalSpec: {
        engineType: string;
        transmission: string;
        driveTrain: string;
        motorDisplacement: number;
    };/*
    additionalNote: {
        note: string;
    };*/
    feature: {
        name: string;
    };
}
