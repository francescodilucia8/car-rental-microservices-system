import { Card, Row, Col, Button, Container } from "react-bootstrap";
import { useNavigate } from "react-router-dom";
import { Vehicle } from "../types/Vehicle";
import {deleteVehicle} from "../API/api.ts";
import {useUser} from "../context/UserContext.tsx";

interface Props {
    vehicles: Vehicle[];
}

export default function VehicleList({ vehicles }: Props) {
    const navigate = useNavigate();

    const { user } = useUser();

    const canEditVehicles = user?.roles.some(role =>
        [ "MANAGER", "FLEET_MANAGER" ].includes(role)
    );

    const handleDelete = async (id: string) => {
        try {
            await deleteVehicle(id, user?.csrf || "");
            window.location.reload(); // or you could call a refresh function
        } catch (err) {
            console.error("Vehicle deletion error:", err);
        }
    };

    if (!vehicles.length) {
        return (
            <Container className="mt-4">
                <p className="text-muted">No vehicles available.</p>
                <div className="d-flex justify-content-between mt-5">
                    <Button variant="secondary" onClick={() => navigate("/")}>
                        🏠 Back to HomePage
                    </Button>
                    {canEditVehicles && (
                    <Button variant="success" onClick={() => navigate("/vehicles/new")}>
                        ➕ Add new vehicle
                    </Button>
                    )}
                </div>
            </Container>
        );
    }

    return (
        <Container className="mt-4">
            <h1>Vehicle List</h1>

            <div className="d-flex justify-content-end mb-3">
                {user && !user.roles.includes("FLEET_MANAGER") &&(
                <Button
                    variant="outline-secondary"
                    onClick={() => navigate('/availability')}
                >
                    <i className="bi bi-search me-2"></i>
                    Check Availability
                </Button>
                )}
            </div>

            <Row xs={1} md={2} lg={3} className="g-4">
                {vehicles.map((v) => (
                    <Col key={v.id}>
                        <Card>
                            <Card.Body>
                                <Card.Title>{v.licencePlate}</Card.Title>
                                <Card.Subtitle className="mb-2 text-muted">
                                    VIN: {v.vehicleIdentificationNumber}
                                </Card.Subtitle>
                                <Card.Text>
                                    <strong>Model:</strong> {v.model?.model} <br />
                                    <strong>Manufacturer:</strong> {v.model?.manufacturer} <br />
                                    <strong>Category:</strong> {v.model?.category} <br />
                                    <strong>Engine:</strong> {v.technicalSpec?.engineType} <br />
                                    <strong>Transmission:</strong> {v.technicalSpec?.transmission} <br />
                                    <strong>DriveTrain:</strong> {v.technicalSpec?.driveTrain} <br />
                                    <strong>Motor Displacement:</strong> {v.technicalSpec?.motorDisplacement} cc <br />
                                </Card.Text>

                                <div className="d-flex justify-content-between flex-wrap gap-2">
                                    {canEditVehicles && (
                                    <Button
                                        variant="outline-primary"
                                        size="sm"
                                        onClick={() => navigate(`/vehicles/edit/${v.id}`)}
                                    >
                                        Edit
                                    </Button>
                                    )}
                                    {canEditVehicles && (
                                    <Button
                                        variant="outline-danger"
                                        size="sm"
                                        onClick={() => handleDelete(v.id)}
                                    >
                                        Delete
                                    </Button>
                                    )}
                                    {user?.roles.some(role =>
                                        ["CUSTOMER", "FLEET_MANAGER", "MANAGER"].includes(role)
                                    ) && (
                                    <Button
                                        variant="outline-info"
                                        size="sm"
                                        onClick={() => navigate(`/vehicles/${v.id}/maintenances`)}
                                    >
                                        Maintenances
                                    </Button>
                                    )}
                                    {user &&(
                                    <Button
                                        variant="outline-secondary"
                                        size="sm"
                                        onClick={() => navigate(`/vehicles/${v.id}/notes`)}
                                    >
                                        Notes
                                    </Button>
                                    )}
                                </div>
                            </Card.Body>
                        </Card>
                    </Col>
                ))}
            </Row>

            <div className="d-flex justify-content-between mt-5 mb-4">
                <Button variant="secondary" onClick={() => navigate("/")}>
                    🏠 Back to HomePage
                </Button>
                {canEditVehicles&& (
                <Button variant="success" onClick={() => navigate("/vehicles/new")}>
                    ➕ Add new vehicle
                </Button>
                )}
            </div>
        </Container>
    );
}
