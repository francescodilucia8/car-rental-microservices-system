/* eslint-disable  @typescript-eslint/no-explicit-any */
import {useEffect, useState} from "react";
import {ReservationDTO} from "../types/CreateReservationDTO.ts";
import {
    deleteReservation,
    fetchReservationsByCustomer, fetchUsers,
    fetchVehicleById,
    pickupReservation
} from "../API/api.ts";
import {Alert, Badge, Button, Col, Container, Form, ListGroup, Row} from "react-bootstrap";
import {useNavigate} from "react-router-dom";
import {useUser} from "../context/UserContext.tsx";
import {UserDTO} from "../types/UserDTO.ts";

export default function ReservationList(){
    const [customerId, setCustomerId] = useState<string>('');
    const [reservations, setReservations] = useState<ReservationDTO[]>([]);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null> (null);
    const [hasSearched, setHasSearched] = useState(false);
    const { user } = useUser();

    function getEffectiveRole(roles: string[]): string {
        const rolePriority = ['ADMIN', 'MANAGER', 'FLEET_MANAGER', 'STAFF', 'CUSTOMER'];
        return rolePriority.find(role => roles.includes(role)) ?? 'CUSTOMER';
    }

    const effectiveRole = getEffectiveRole(user?.roles || []);
    const [customerOptions, setCustomerOptions] = useState<UserDTO[]>([])

    const canDeleteReservation = effectiveRole === "MANAGER";
    const canPickUpAndDropOffAndPay = effectiveRole === "CUSTOMER";

    const navigate = useNavigate();

    useEffect(() => {
        if (user?.id) {
            setCustomerId(user.id.toString());
        }
    }, [user]);


    const handleSearch = async () => {
        setError(null);
        setSuccess(null);
        setHasSearched(true);

        try {
            const results = await fetchReservationsByCustomer(customerId);

            // Enrich reservations by fetching the vehicle details
            const enrichedReservations = await Promise.all(results.map(async (reservation) => {
                if (typeof reservation.vehicle === "string") {
                    try {
                        const vehicle = await fetchVehicleById(reservation.vehicle);
                        return { ...reservation, vehicle };
                    } catch (vehicleError) {
                        console.error('Error fetching vehicle:', vehicleError);
                        return reservation;
                    }
                }
                return reservation;
            }));

            setReservations(enrichedReservations);

        } catch (err: any) {
            setError(err.message || 'Failed to load reservations');
        }
    };



    const handlePickup = async (reservationId: string) => {
        try{
            await pickupReservation(reservationId, user?.csrf || "");
            setSuccess('Pick-up successful!');
            handleSearch();
        }catch (err: any){
            setError(err.message || 'Pick-up failed');
        }
    }

    const handleDelete = async (reservationId: string) => {
        try {
            await deleteReservation(reservationId, user?.csrf || "");
            setSuccess("Reservation cancelled.");

            setReservations((prev) => prev.filter((r) => r.id !== reservationId ));
        } catch (err: any) {
            setError(err.message || "Unable to cancel reservation.");
        }
    };

    const loadCustomers = async () => {
        try {
            const users = await fetchUsers();
            const customers = users.filter((u: UserDTO) => u.role === "CUSTOMER");
            setCustomerOptions(customers);
        } catch (e) {
            console.error("Errore nel caricamento utenti:", e);
        }
    };

    useEffect(() => {
        if (effectiveRole !== "CUSTOMER") {
            loadCustomers();
        } else if (user?.id) {
            setCustomerId(user.id.toString());
        }
    }, [effectiveRole, user]);



    return (
        <Container className='mt-4'>
            <h2>Customer Reservations</h2>

            <Form className='mb-3'>
                <Row>
                    <Col md={6}>
                        <Form.Group controlId='customerId'>
                            <Form.Label>Customer ID</Form.Label>
                            {effectiveRole === "CUSTOMER" ? (
                                <Form.Control
                                    type='text'
                                    value={customerId}
                                    readOnly
                                />
                            ) : (
                                <Form.Select
                                    value={customerId}
                                    onChange={(e) => setCustomerId(e.target.value)}
                                >
                                    <option value="">-- Select Customer --</option>
                                    {customerOptions.map((c) => (
                                        <option key={c.id} value={c.id}>
                                            {c.firstName} {c.lastName} ({c.email})
                                        </option>
                                    ))}
                                </Form.Select>
                            )}

                        </Form.Group>
                    </Col>
                    <Col md={3} className="d-flex align-items-end">
                        <Button variant="primary" disabled={!customerId} onClick={handleSearch}>
                            Load Reservations
                        </Button>
                    </Col>
                </Row>
            </Form>

            {error && <Alert variant="danger" dismissible onClose={() => setError(null)}>{error}</Alert>}
            {success && <Alert variant="success" dismissible onClose={() => setSuccess(null)}>{success}</Alert>}

            {hasSearched && reservations.length === 0 ? (
                <p>No reservations found.</p>
            ): (
                <ListGroup>
                    {reservations.map((r) => (
                        <ListGroup.Item key={r.id}>
                            <Row>
                                <Col md={8}>
                                    <h5><strong>Vehicle</strong>{" "} <br/></h5>
                                    {typeof r.vehicle !== "string" && r.vehicle ? (
                                        <>
                                            <strong>Model: </strong>
                                            {r.vehicle.model?.manufacturer ?? "Unknown Manufacturer"}{" "}
                                            {r.vehicle.model?.model ?? "Unknown Model"}{" "} <br/>
                                            <strong>Licence Plate:</strong> {r.vehicle.licencePlate ?? "No Plate"}<br/>
                                            <strong>VIN:</strong> {r.vehicle.vehicleIdentificationNumber ?? "No VIN"}
                                        </>
                                    ) : (
                                        "Vehicle not found"
                                    )} <br/>

                                    <strong>From:</strong>{" "}
                                    {r.reservationDate ? new Date(r.reservationDate).toLocaleDateString('en-GB', {
                                        day: '2-digit',
                                        month: 'short',
                                        year: 'numeric'
                                    }) : "N/A"}{" "}
                                    — <strong>To:</strong>{" "}
                                    {r.expirationDate ? new Date(r.expirationDate).toLocaleDateString('en-GB', {
                                        day: '2-digit',
                                        month: 'short',
                                        year: 'numeric'
                                    }) : "N/A"}

                                    <br/>
                                    {r.state && (
                                        <>
                                            <strong>Status:</strong>{" "}
                                            <Badge bg={
                                                r.state === "CREATED" ? "warning"
                                                    : r.state === "ACTIVE" ? "info"
                                                        : r.state === "CLOSE" ? "secondary"
                                                            : "dark"
                                            }>
                                                {r.state}
                                            </Badge>
                                        </>
                                    )}

                                </Col>

                                <Col md={4} className="d-flex flex-column align-items-end gap-2">
                                    {r.state === "CREATED" && canPickUpAndDropOffAndPay &&(
                                        <Button size="sm" variant="outline-success" onClick={() => handlePickup(r.id!)}>
                                            Pick-up
                                        </Button>
                                    )}
                                    {r.state === "ACTIVE" && canPickUpAndDropOffAndPay &&(
                                        <Button
                                            size="sm"
                                            variant="outline-secondary"
                                            onClick={() => navigate("/dropoff-payment", { state: { reservation: r } })}
                                        >
                                            Drop-off and Pay
                                        </Button>
                                    )}
                                    {canDeleteReservation && (
                                    <Button size="sm" variant="outline-danger" onClick={() => handleDelete(r.id!)}>
                                        Cancel
                                    </Button>
                                    )}
                                </Col>

                            </Row>
                        </ListGroup.Item>
                    ))}
                </ListGroup>
            )}

            <div className="d-flex justify-content-between mt-5">
                <Button variant='secondary' onClick={() => navigate('/vehicles')}>
                    <i className='me-2 bi bi-car-front-fill'></i>
                    Back to Vehicle List
                </Button>
                <Button variant="secondary" onClick={() => navigate("/")}>
                    🏠 Back to HomePage
                </Button>
            </div>
        </Container>
    )
}