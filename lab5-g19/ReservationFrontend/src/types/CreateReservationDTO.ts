import { Vehicle } from "./Vehicle.ts";

export interface ReservationDTO {
    id?: string;
    userId: string;
    reservationDate: string;
    expirationDate?: string;
    isClosing?: boolean;
    cost?: number;
    payedCost?: number;
    vehicle: Vehicle | string;
    state?: string;
}
