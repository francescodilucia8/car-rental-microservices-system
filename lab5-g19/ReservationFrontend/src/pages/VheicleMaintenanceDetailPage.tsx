import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { fetchVehicleMaintenanceById } from "../API/api";
import { MaintenanceDTO } from "../types/MaintenanceDTO";
import { Container, Alert, Spinner, Card, Button } from "react-bootstrap";

export default function VehicleMaintenanceDetailPage() {
    const { vehicleId, maintenanceId } = useParams<{ vehicleId: string; maintenanceId: string }>();
    const [maintenance, setMaintenance] = useState<MaintenanceDTO | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);
    const navigate = useNavigate();

    useEffect(() => {
        if (vehicleId && maintenanceId) {
            fetchVehicleMaintenanceById(vehicleId, maintenanceId)
                .then(setMaintenance)
                .catch(() => setError("Error retrieving maintenance."))
                .finally(() => setLoading(false));
        }
    }, [vehicleId, maintenanceId]);

    if (loading) return <Spinner animation="border" className="mt-5" />;
    if (error) return <Alert variant="danger" className="mt-3" dismissible onClose={() => setError(null)}>{error}</Alert>;
    if (!maintenance) return <Alert variant="warning">No maintenance found.</Alert>;

    return (
        <Container className="mt-4">
            <h2>Maintenance Details</h2>
            <Card>
                <Card.Body>
                    <Card.Title>ID: {maintenance.id}</Card.Title>
                    <Card.Text>
                        <strong>Description:</strong> {maintenance.description} <br />
                        <strong>Status:</strong> {maintenance.isDone ? "Completed" : "Pending"}
                    </Card.Text>
                </Card.Body>
            </Card>
            <Button variant="secondary" className="mt-3" onClick={() => navigate(-1)}>
                🔙 Go Back
            </Button>
        </Container>
    );
}
