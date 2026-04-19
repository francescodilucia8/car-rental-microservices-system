export interface UserDTO {
    id: string;
    firstName: string;
    lastName: string;
    email: string;
    phoneNumber: string;
    eligible: boolean;
    role: 'CUSTOMER' | 'STAFF' | 'FLEET_MANAGER' | 'MANAGER';
}
