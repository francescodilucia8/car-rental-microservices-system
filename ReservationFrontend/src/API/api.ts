/* eslint-disable  @typescript-eslint/no-explicit-any */
import { Vehicle, VehiclePostDTO} from "../types/Vehicle.ts";
import {ModelDTO} from "../types/Model.ts";
import {MaintenanceCreateDTO, MaintenanceDTO} from "../types/MaintenanceDTO.ts";
import {NoteDTO} from "../types/NoteDTO.ts";
import {ReservationDTO} from "../types/CreateReservationDTO.ts";
import {UserDTO} from "../types/UserDTO.ts";

//const BASE_URL = 'http://localhost:8080/api/v1';
const BASE_URL = '/api/v1';

// Standard Answer
async function handleResponse<T> (response: Response): Promise<T>{
    if(!response.ok){
        const error = await response.text();
        throw new Error(`Error. ${response.status} - ${error}`);
    }
    if (response.status === 204) {
        // 204 = No Content, ritorna undefined
        return undefined as unknown as T;
    }

    return response.json();
}

/*---------------------Models----------------------*/

//GET all models
export interface Page<T> {
    content: T[];
    totalPages: number;
    totalElements: number;
    number: number; // current page
    size: number;   // page size
}

export async function fetchModels(
    page = 0,
    size = 2,
    sortBy = "modelYear"
): Promise<Page<ModelDTO>> {
    const response = await fetch(`${BASE_URL}/models?page=${page}&size=${size}&sortBy=${sortBy}`,{
        credentials: 'include'
    });
    return handleResponse<Page<ModelDTO>>(response);
}

export async function fetchAllModels(): Promise<ModelDTO[]> {
    const response = await fetch(`${BASE_URL}/models?size=1000`, {
        credentials: 'include'
    });
    return handleResponse<Page<ModelDTO>>(response).then(data => data.content);
}



// GET single model by ID
export async function fetchModelById(id: string): Promise<ModelDTO>{
    const response = await fetch(`${BASE_URL}/models/${id}`,{
        credentials: "include"
    });
    return handleResponse<ModelDTO>(response)
}

// POST create new model
/*export async function createModel(model: ModelDTO): Promise<ModelDTO> {

    const cookies = new Cookies();
    const csrfToken = cookies.get('XSRF-TOKEN')

    if (!csrfToken) {
        throw new Error("Missing CSRF token");
    }

    const response = await fetch(`${BASE_URL}/models`, {
        method: 'POST',
        headers: {
            'X-XSRF-TOKEN': csrfToken,
            'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify(model),
    });

    return handleResponse<ModelDTO>(response);
}*/
export async function createModel(model: ModelDTO, csrfToken: string): Promise<ModelDTO> {
    const response = await fetch(`${BASE_URL}/models`, {
        method: 'POST',
        headers: {
            'X-XSRF-TOKEN': csrfToken,
            'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify(model),
    });
    return handleResponse<ModelDTO>(response);
}



// PUT update model
export async function updateModel(id: string, model: ModelDTO, csrfToken: string): Promise<ModelDTO> {
    const response = await fetch(`${BASE_URL}/models/${id}`, {
        method: 'PUT',
        headers: {
            'X-XSRF-TOKEN': csrfToken,
            'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify(model),
    });

    return handleResponse<ModelDTO>(response);
}


// DELETE model
export async function deleteModel(id: string, csrfToken: string): Promise<void> {
    const response = await fetch(`${BASE_URL}/models/${id}`, {
        method: 'DELETE',
        headers: {
            'X-XSRF-TOKEN': csrfToken,
        },
        credentials: 'include',
    });

    if (!response.ok) throw new Error("Errore nella cancellazione del modello.");
}



/*---------------------Vehicles----------------------*/

// GET all vehicles
export async function fetchVehicles(page: number = 0, size: number = 2): Promise<Page<Vehicle>> {
    const response = await fetch(`${BASE_URL}/vehicles?page=${page}&size=${size}`, {
        credentials: 'include'
    });
    return handleResponse<Page<Vehicle>>(response);
}

// GET vehicle by ID
export async function fetchVehicleById(id: string): Promise<Vehicle>{
    const response = await fetch(`${BASE_URL}/vehicles/${id}`, {
        credentials: "include"
    });
    return handleResponse<Vehicle>(response)
}

// POST create vehicle
export async function createVehicle(vehicle: VehiclePostDTO, csrfToken: string): Promise<Vehicle> {
    const response = await fetch(`${BASE_URL}/vehicles`, {
        method: 'POST',
        headers: {
            "Content-Type": "application/json",
            "X-XSRF-TOKEN": csrfToken
        },
        credentials: "include",
        body: JSON.stringify(vehicle),
    });
    return handleResponse<Vehicle>(response);
}

// PUT update vehicle
export async function updateVehicle(id: string, vehicle: VehiclePostDTO, csrfToken: string): Promise<Vehicle> {
    const response = await fetch(`${BASE_URL}/vehicles/${id}`, {
        method: 'PUT',
        headers: {
            "Content-Type": "application/json",
            "X-XSRF-TOKEN": csrfToken
        },
        credentials: "include",
        body: JSON.stringify(vehicle),
    });
    return handleResponse<Vehicle>(response);
}

// DELETE vehicle
export async function deleteVehicle(id: string, csrfToken: string): Promise<void> {
    const response = await fetch(`${BASE_URL}/vehicles/${id}`, {
        method: 'DELETE',
        headers: {
            "X-XSRF-TOKEN": csrfToken
        },
        credentials: "include",
    });

    if (!response.ok) {
        const error = await response.text();
        throw new Error(`Errore eliminazione veicolo. ${response.status} - ${error}`);
    }
}

/* -----------------------Maintenances-----------------------*/
// GET All Manintenances
export async function fetchVehicleMaintenances(
    vehicleId: string,
    filters?: {
        type?: string;
        from?: string;
        to?: string;
        limit?: number;
    }
): Promise<MaintenanceDTO[]> {
    const params = new URLSearchParams();

    if (filters?.type) params.append("type", filters.type);
    if (filters?.from) params.append("from", filters.from);
    if (filters?.to) params.append("to", filters.to);
    if (filters?.limit) params.append("limit", filters.limit.toString());

    const url = `${BASE_URL}/vehicles/${vehicleId}/maintenances?${params.toString()}`; //
    const response = await fetch(url, {
        credentials: "include"
    });

    return handleResponse<MaintenanceDTO[]>(response);
}

//GET MaintenanceByID
export async function fetchVehicleMaintenanceById(vehicleId: string, maintenanceId: string): Promise<MaintenanceDTO> {
    const response = await fetch(`${BASE_URL}/vehicles/${vehicleId}/maintenances/${maintenanceId}`, {
        credentials: "include"
    });
    return handleResponse<MaintenanceDTO>(response);
}

// POST new Maintenances for a vehicle
export async function createVehicleMaintenance(
    vehicleId: string,
    data: MaintenanceCreateDTO,
    csrfToken: string
): Promise<MaintenanceDTO> {
    const response = await fetch(`${BASE_URL}/vehicles/${vehicleId}/maintenances`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-XSRF-TOKEN": csrfToken
        },
        credentials: "include",
        body: JSON.stringify(data),
    });
    return handleResponse<MaintenanceDTO>(response);
}

// PUT Maintenance for a vehicle
export async function updateMaintenance(
    vehicleId: string,
    maintenanceId: string,
    updatedData: MaintenanceDTO,
    csrfToken: string
): Promise<MaintenanceDTO> {
    const response = await fetch(`${BASE_URL}/vehicles/${vehicleId}/maintenances/${maintenanceId}`, {
        method: 'PUT',
        headers: {
            "Content-Type": "application/json",
            "X-XSRF-TOKEN": csrfToken
        },
        credentials: "include",
        body: JSON.stringify(updatedData),
    });

    return handleResponse<MaintenanceDTO>(response);
}


/* --------------------------Notes------------------------*/
// GET ALL notes
export async function fetchVehicleNotes(
    vehicleId: string,
    filters?: { fromDate?: string; toDate?: string; limit?: number }
): Promise<NoteDTO[]> {
    const params = new URLSearchParams();
    if (filters?.fromDate) params.append("from", filters.fromDate);
    if (filters?.toDate) params.append("to", filters.toDate);
    if (filters?.limit) params.append("limit", filters.limit.toString());

    const response = await fetch(`${BASE_URL}/vehicles/${vehicleId}/notes?`, {
        credentials: "include"
    }); //${params.toString()}
    return handleResponse<NoteDTO[]>(response);
}


// POST Create Notes for Vehicle
export async function createVehicleNote(
    vehicleId: string,
    note: Omit<NoteDTO, "id">,
    csrfToken: string
): Promise<NoteDTO> {
    const response = await fetch(`${BASE_URL}/vehicles/${vehicleId}/notes`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-XSRF-TOKEN": csrfToken,
        },
        credentials: "include",
        body: JSON.stringify(note),
    });
    return handleResponse<NoteDTO>(response);
}

/*------------------SearchAvailability-----------------*/
export async function fetchAvailableVehicles(start: string, end: string): Promise<Vehicle[]>{
    const response = await fetch(`/api/v1/reservations/availability?start=${start}&end=${end}`, {
        credentials: "include"
    });
    return handleResponse<Vehicle[]>(response);
}

/*-------------------Reservation---------------------*/
//POST create reservation
export async function createReservation(data: ReservationDTO, csrfToken: string): Promise<void> {
    const response = await fetch(`/api/v1/reservations`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-XSRF-TOKEN': csrfToken,
        },
        credentials: 'include',
        body: JSON.stringify(data),
    });

    return handleResponse(response);
}

// GET all reservation by customer
export async function fetchReservationsByCustomer(customerId: string): Promise<ReservationDTO[]>{
    const response = await fetch(`/api/v1/reservations?userId=${customerId}`, {
        credentials: "include"
    });
    const data = await handleResponse(response)
    // eslint-disable-next-line @typescript-eslint/ban-ts-comment
    // @ts-expect-error
    return data.content;
}

// PUT pick-up
export async function pickupReservation(reservationId: string, csrfToken: string): Promise<void> {
    const response = await fetch(`/api/v1/reservations/${reservationId}/pickup`, {
        method: 'PUT',
        headers: {
            'X-XSRF-TOKEN': csrfToken,
        },
        credentials: 'include',
    });

    return handleResponse(response);
}

// PUT drop-off
export async function dropoffReservation(reservationId: string, csrfToken: string): Promise<void> {
    const response = await fetch(`/api/v1/reservations/${reservationId}/dropoff`, {
        method: 'PUT',
        headers: {
            'X-XSRF-TOKEN': csrfToken,
        },
        credentials: 'include',
    });

    return handleResponse(response);
}

// DELETE reservation
export async function deleteReservation(reservationId: string, csrfToken: string): Promise<void> {
    const response = await fetch(`/api/v1/reservations/${reservationId}`, {
        method: 'DELETE',
        headers: {
            'X-XSRF-TOKEN': csrfToken,
        },
        credentials: 'include',
    });

    if (!response.ok) {
        const error = await response.text();
        throw new Error(error || 'Failed to delete reservation');
    }
}


/* --------------------------Payment-----------------------*/


export async function createPaymentOrder(reservationId: string): Promise<{ orderId: string; orderInternalId: string }> {
    const response = await fetch(`/api/v1/reservations/${reservationId}/payment-order`,{
        credentials:'include'
    });
    const json = await handleResponse<{ approvalLink: string; id: string }>(response);

    return {
        orderId: new URL(json.approvalLink).searchParams.get("token")!,
        orderInternalId: json.id
    };
}


export async function capturePaymentOrder(
    orderInternalId: string,
    token: string,
    payerId: string,
    csrfToken: string
) {
    const response = await fetch(`/api/v1/reservations/orders/${orderInternalId}/capture?token=${token}&payerId=${payerId}`, {
        method: "PUT",
        headers: {
            'X-XSRF-TOKEN': csrfToken
        },
        credentials: 'include'
    });

    const responseText = await response.text();

    if (!response.ok) {
        throw new Error(`Backend capture failed: ${responseText}`);
    }

    return JSON.parse(responseText || '{}');
}

/*-----------------------------Users-------------------------------*/
export async function fetchUsers(): Promise<UserDTO[]> {
    try {
        const response = await fetch('/api/v1/users', {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
            },
            credentials: "include"
        });

        if (!response.ok) {
            throw new Error(`Failed to fetch users: ${response.statusText}`);
        }

        return await response.json();
    } catch (error: any) {
        console.error('❌ Error fetching users:', error);
        throw error;
    }
}