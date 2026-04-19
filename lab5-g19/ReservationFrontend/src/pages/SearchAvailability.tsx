/* eslint-disable  @typescript-eslint/no-explicit-any */
import {useEffect, useState} from "react";
import { Vehicle } from "../types/Vehicle.ts";
import {createReservation, fetchAvailableVehicles, fetchUsers} from "../API/api.ts";
import { Alert, Button, Col, Container, Form, ListGroup, Row } from "react-bootstrap";
import { useNavigate } from "react-router-dom";
import {ReservationDTO} from "../types/CreateReservationDTO.ts";
import {useUser} from "../context/UserContext.tsx";
import {UserDTO} from "../types/UserDTO.ts";

export default function SearchAvailability() {
    const [startDate, setStartDate] = useState('');
    const [endDate, setEndDate] = useState('');
    const [vehicles, setVehicles] = useState<Vehicle[]>([]);
    const [error, setError] = useState<string | null>(null);

    const [selectedVehicleId, setSelectedVehicleId] = useState('');
    const [bookingSuccess, setBookingSucces] = useState<string | null>(null);
    const [hasSearched, setHasSearched] = useState(false);

    const { user } = useUser();
    const [customerId, setCustomerId] = useState<string>(user?.id?.toString() || '');
    const [customerOptions, setCustomerOptions] = useState<UserDTO[]>([])

    const navigate = useNavigate();

    const handleSearch = async () => {
        if (!startDate || !endDate) {
            setError('Select both dates');
            return;
        }
        try {
            setError(null);
            setHasSearched(true);
            const formattedStart = `${startDate}T00:00:00`;
            const formattedEnd = `${endDate}T00:00:00`;
            const results = await fetchAvailableVehicles(formattedStart, formattedEnd);
            setVehicles(results);
        } catch (err: any) {
            setError(err.message || 'Error during research');
        }
    };

    const handleReservationSubmit = async () => {
        if (!selectedVehicleId || !customerId || !startDate || !endDate) {
            setError('Please fill all fields');
            return;
        }

        try {
            const selectedVehicle = vehicles.find(v => v.id === selectedVehicleId);
            if (!selectedVehicle || !selectedVehicle.model?.pricing?.costPerDay)
            {
                setError('Invalid vehicle or missing cost information');
                return;
            }

            const start = new Date(startDate);
            const end = new Date(endDate);
            const diffTime = Math.abs(end.getTime() - start.getTime());
            const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));

            const cost = selectedVehicle.model.pricing.costPerDay * diffDays;

            const reservationData: ReservationDTO = {
                userId: customerId,
                reservationDate: `${startDate}T00:00:00`,
                expirationDate: `${endDate}T00:00:00`,
                vehicle: selectedVehicleId,
                cost: cost,
            };

            await createReservation(reservationData, user?.csrf || "");
            setBookingSucces('Reservation successful!');
            setError(null);
            setSelectedVehicleId('');
            if(getEffectiveRole(user?.roles || []) !== 'CUSTOMER'){
                setCustomerId('');
            }
            setStartDate('');
            setEndDate('');
            setVehicles([]);
        } catch (err: any) {
            setError(err.message || 'Error creating reservation');
            setBookingSucces(null);
        }
    };

    function getEffectiveRole(roles: string[]): string {
        const rolePriority = ['ADMIN', 'MANAGER', 'FLEET_MANAGER', 'STAFF', 'CUSTOMER'];
        return rolePriority.find(role => roles.includes(role)) ?? 'CUSTOMER';
    }



    const loadCustomers = async () => {
        try {
            const allUsers = await fetchUsers();
            const customers = allUsers.filter((u: any) => u.role === 'CUSTOMER');
            setCustomerOptions(customers);
        } catch (e) {
            console.error("Errore caricamento utenti:", e);
        }
    };


    useEffect(() => {
        const effectiveRole = getEffectiveRole(user?.roles || []);

        if (effectiveRole !== 'CUSTOMER') {
            loadCustomers();
        }
    }, [user]);


    return (
        <Container className='mt-4'>
            <h2>Search Vehicles Availability</h2>

            <Form className='mt-4'>
                <Row>
                    <Col md={4}>
                        <Form.Group controlId='startDate'>
                            <Form.Label>Start Date</Form.Label>
                            <Form.Control
                                type='date'
                                value={startDate}
                                onChange={(e) => setStartDate(e.target.value)}
                                min={new Date().toISOString().split('T')[0]}
                            />
                        </Form.Group>
                    </Col>

                    <Col md={4}>
                        <Form.Group controlId='endDate'>
                            <Form.Label>End Date</Form.Label>
                            <Form.Control
                                type='date'
                                value={endDate}
                                onChange={(e) => setEndDate(e.target.value)}
                                min={startDate || new Date().toISOString().split('T')[0]}
                            />
                        </Form.Group>
                    </Col>

                    <Col md={4} className='d-flex align-items-end'>
                        <Button variant='primary' onClick={handleSearch}>
                            Search
                        </Button>
                    </Col>
                </Row>
            </Form>

            {error && <Alert variant='danger' dismissible onClose={() => setError(null)}>{error}</Alert>}

            {hasSearched && (
                <>
                    <h4 className='mt-4'>Available Vehicles:</h4>
                    {vehicles.length === 0 ? (
                        <p>No Vehicle found</p>
                    ) : (
                        <ListGroup>
                            {vehicles.map((v) => (
                                <ListGroup.Item key={v.id}>
                                    <strong>{v.model?.manufacturer}, {v.model?.model}</strong> - {v.licencePlate}
                                </ListGroup.Item>
                            ))}
                        </ListGroup>
                    )}

                    <h4 className='mt-4'>Make a Reservation</h4>

                    <Form>
                        <Row>
                            <Col md={4}>
                                <Form.Group controlId='vehicleSelect'>
                                    <Form.Label>Select a Vehicle</Form.Label>
                                    <Form.Select
                                        value={selectedVehicleId}
                                        onChange={(e) => setSelectedVehicleId(e.target.value)}
                                    >
                                        <option value=''>-- Select --</option>
                                        {vehicles.map((v) => (
                                            <option key={v.id} value={v.id}>
                                                {v.model?.manufacturer} {v.model?.model} - {v.licencePlate}
                                            </option>
                                        ))}
                                    </Form.Select>
                                </Form.Group>
                            </Col>

                            <Col md={4}>
                                <Form.Group controlId='customerId'>
                                    <Form.Label>Customer ID</Form.Label>
                                    {getEffectiveRole(user?.roles || []) === 'CUSTOMER' ? (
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
                                            <option value=''>-- Select Customer --</option>
                                            {customerOptions.map((cust) => (
                                                <option key={cust.id} value={cust.id}>
                                                    {cust.firstName} {cust.lastName} ({cust.email})
                                                </option>
                                            ))}
                                        </Form.Select>
                                    )}
                                </Form.Group>
                            </Col>

                            <Col md={4} className='d-flex align-items-end'>
                                <Button
                                    variant='success'
                                    onClick={handleReservationSubmit}
                                    disabled={!selectedVehicleId || !customerId || !startDate || !endDate}
                                >
                                    Reserve
                                </Button>
                            </Col>
                        </Row>
                    </Form>
                </>
            )}

            {bookingSuccess && (
                <Alert variant='success' className='mt-3' dismissible onClose={() => setBookingSucces(null)}>
                    {bookingSuccess}
                </Alert>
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
    );
}
