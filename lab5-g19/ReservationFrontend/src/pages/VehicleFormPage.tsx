import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { fetchVehicleById } from "../API/api";
import { Vehicle } from "../types/Vehicle";
import VehicleForm from "../components/VehicleForm.tsx";

export default function VehicleFormPage() {
    const { vehicleId } = useParams();
    const navigate = useNavigate();
    const [initialData, setInitialData] = useState<Vehicle | null>(null);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        if (vehicleId) {
            fetchVehicleById(vehicleId)
                .then(setInitialData)
                .catch((err) => {
                    console.error(err);
                    setError("Error retrieving vehicle.");
                });
        }
    }, [vehicleId]);

    const handleSuccess = () => {
        navigate("/vehicles");
    };

    if (error) return <p className="text-danger">{error}</p>;
    if (vehicleId && !initialData) return <p>Loading vehicle data...</p>;

    return (
        <div className="container mt-4">
            <h2>{vehicleId ? "Edit Vehicle" : "New Vehicle"}</h2>
            <VehicleForm initialData={initialData ?? undefined} onSuccess={handleSuccess} />
        </div>
    );
}
