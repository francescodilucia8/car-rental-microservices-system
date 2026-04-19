import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import PayNowButton from "../components/PayNowButton";
import { ReservationDTO } from "../types/CreateReservationDTO";
import { fetchVehicleById } from "../API/api";
import { Vehicle } from "../types/Vehicle";
import { Button, Card, Container, Alert } from "react-bootstrap";

export default function DropoffPaymentPage() {
    const location = useLocation();
    const navigate = useNavigate();

    const state = location.state as { reservation: ReservationDTO } | null;
    const reservation = state?.reservation ?? null;

    const [vehicle, setVehicle] = useState<Vehicle | null>(null);

    useEffect(() => {
        if (!reservation) return;

        const loadVehicle = async () => {
            try {
                if (typeof reservation.vehicle === "string") {
                    const data = await fetchVehicleById(reservation.vehicle);
                    setVehicle(data);
                } else {
                    setVehicle(reservation.vehicle);
                }
            } catch (err) {
                console.error("Error loading vehicle", err);
            }
        };

        loadVehicle();
    }, [reservation]);

    if (!reservation) {
        return (
            <Container className="mt-5">
                <Alert variant="danger">
                    ⚠️ No reservation data found. Please return to the reservations page and try again.
                </Alert>
                <div className="d-flex justify-content-center mt-4">
                    <Button variant="secondary" onClick={() => navigate('/ui/reservations')}>
                        Back to Reservations
                    </Button>
                </div>
            </Container>
        );
    }


    return (
        <Container className="mt-5">
            <h2 className="mb-4 text-center">Drop-off & Payment</h2>

            <Card className="mb-4 shadow-sm">
                <Card.Header as="h5">Vehicle Information</Card.Header>
                <Card.Body>
                    {vehicle ? (
                        <>
                            <p><strong>Model:</strong> {vehicle.model?.manufacturer} {vehicle.model?.model}</p>
                            <p><strong>License Plate:</strong> {vehicle.licencePlate}</p>
                            <p><strong>VIN:</strong> {vehicle.vehicleIdentificationNumber ?? "Not available"}</p>
                        </>
                    ) : (
                        <p>Loading vehicle details...</p>
                    )}
                </Card.Body>
            </Card>

            <Card className="mb-4 shadow-sm">
                <Card.Header as="h5">Reservation Details</Card.Header>
                <Card.Body>
                    <p><strong>Customer ID:</strong> {reservation.userId}</p>
                    <p><strong>From:</strong> {new Date(reservation.reservationDate).toLocaleDateString()}</p>
                    <p><strong>To:</strong> {reservation.expirationDate ? new Date(reservation.expirationDate).toLocaleDateString() : "Not specified"}</p>
                    <p><strong>Total Cost:</strong> {reservation.cost ? `${reservation.cost.toFixed(2)} €` : "Not available"}</p>
                </Card.Body>
            </Card>

            <Card className="mb-4 shadow-sm">
                <Card.Header as="h5">Proceed to Payment</Card.Header>
                <Card.Body>
                    <PayNowButton reservationData={reservation} />
                </Card.Body>
            </Card>

            <div className="d-flex justify-content-between mt-5">
                <Button variant="secondary" onClick={() => navigate('/reservations')}>
                    Back to Reservations
                </Button>
                <Button variant="secondary" onClick={() => navigate("/")}>
                    🏠 Back to HomePage
                </Button>
            </div>
        </Container>
    );
}
