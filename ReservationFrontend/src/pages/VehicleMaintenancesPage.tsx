import { useEffect, useState } from "react";
import {Link, useParams} from "react-router-dom";
import {
    fetchVehicleMaintenances,
    createVehicleMaintenance,
    updateMaintenance,
} from "../API/api";
import { MaintenanceDTO } from "../types/MaintenanceDTO";
import { Table, Alert, Spinner, Button } from "react-bootstrap";
import MaintenanceForm from "../components/MaintenanceForm";
import {useUser} from "../context/UserContext.tsx";

export default function VehicleMaintenancesPage() {
    const { user } = useUser();
    const { vehicleId } = useParams<{ vehicleId: string }>();
    const [maintenances, setMaintenances] = useState<MaintenanceDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);
    const [editingMaintenance, setEditingMaintenance] = useState<MaintenanceDTO | null>(null);
    const [isFormVisible, setIsFormVisible] = useState<boolean>(false);

    const canEditMaintenances = user?.roles.some(role =>
        ["FLEET_MANAGER", "MANAGER"].includes(role)
    );


    // Initial loading of maintenances
    useEffect(() => {
        if (vehicleId) {
            fetchVehicleMaintenances(vehicleId)
                .then(setMaintenances)
                .catch((err) => {
                    if (err.message.includes("404")) {
                        setMaintenances([]); // fallback: no maintenance found
                    } else {
                        setError("Error retrieving maintenances.");
                    }
                })
                .finally(() => setLoading(false));
        }
    }, [vehicleId]);

    // Loading or error states
    if (loading) {
        return (
            <div className="text-center mt-5">
                <Spinner animation="border" role="status">
                    <span className="visually-hidden">Loading...</span>
                </Spinner>
            </div>
        );
    }

    if (error) return <Alert variant="danger" dismissible onClose={() => setError(null)}>{error}</Alert>;

    return (
        <div className="container mt-4">
            <h2>Vehicle Maintenances</h2>

            {maintenances.length === 0 ? (
                <p className="text-muted">No maintenance records found for this vehicle.</p>
            ) : (
                <Table striped bordered hover responsive className="mt-3">
                    <thead>
                    <tr>
                        <th>ID</th>
                        {/*<th>Description</th>*/}
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {maintenances.map((maintenance) => (
                        <tr key={maintenance.id}>
                            <td>{maintenance.id}</td>
                            {/*<td>{maintenance.description}</td>*/}
                            <td>{maintenance.isDone ? "Completed" : "Pending"}</td>
                            <td>
                                <div className="d-flex gap-2">
                                    {canEditMaintenances && (
                                <Button
                                    size="sm"
                                    variant="warning"
                                    onClick={() => {
                                        setEditingMaintenance(maintenance);
                                        setIsFormVisible(true);
                                    }}
                                >
                                    Edit
                                </Button>
                                    )}

                                <Link to={`/vehicles/${vehicleId}/maintenances/${maintenance.id}`}>
                                    <Button size="sm" variant="info" >ℹ️ Details</Button>
                                </Link>
                                </div>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </Table>
                )}

            <div className="d-flex gap-3 mt-3">
                {canEditMaintenances && (
                <Button
                    variant="success"
                    onClick={() => {
                        setEditingMaintenance(null);
                        setIsFormVisible(true);
                    }}
                >
                    ➕ Add maintenance
                </Button>
                )}
                <Button variant="secondary" onClick={() => window.history.back()}>
                    🔙 Go Back
                </Button>
            </div>

            {isFormVisible && canEditMaintenances &&(
                <MaintenanceForm
                    initialData={editingMaintenance ?? undefined}
                    onCancel={() => {
                        setIsFormVisible(false);
                        setEditingMaintenance(null);
                    }}
                    onSubmit={async (form) => {
                        try {
                            if (!vehicleId) return;

                            if (editingMaintenance) {
                                await updateMaintenance(vehicleId, editingMaintenance.id, {
                                    ...form,
                                    id: editingMaintenance.id,
                                }, user?.csrf || "");
                            } else {
                                await createVehicleMaintenance(vehicleId, form, user?.csrf || "");
                            }

                            const updated = await fetchVehicleMaintenances(vehicleId);
                            setMaintenances(updated);
                            setIsFormVisible(false);
                            setEditingMaintenance(null);
                        } catch (err) {
                            setError("Error while saving maintenance.");
                        }
                    }}
                />
            )}
        </div>
    );
}
