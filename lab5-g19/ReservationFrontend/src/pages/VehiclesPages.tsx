import { useEffect, useState } from "react";
import { fetchVehicles } from "../API/api";
import { Vehicle } from "../types/Vehicle";
import { Container, Button } from "react-bootstrap";
import VehicleList from "./VehicleList";

export default function VehiclesPage() {
    const [vehicles, setVehicles] = useState<Vehicle[]>([]);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const loadVehicles = async (pageNumber = 0) => {
        setLoading(true);
        setError(null);

        try {
            const data = await fetchVehicles(pageNumber); // <-- paginated version
            setVehicles(data.content);
            setTotalPages(data.totalPages);
            setPage(data.number);
        } catch (err) {
            console.error("Error loading vehicles:", err);
            setError("An error occurred while loading the vehicles.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadVehicles();
    }, []);

    const handleNext = () => {
        if (page + 1 < totalPages) loadVehicles(page + 1);
    };

    const handlePrev = () => {
        if (page > 0) loadVehicles(page - 1);
    };

    if (loading) return <p>Loading vehicles...</p>;

    return (
        <Container className="mt-4">
            {error && <p className="text-danger">{error}</p>}
            <VehicleList vehicles={vehicles} />
            <div className="d-flex justify-content-between mt-4">
                <Button onClick={handlePrev} disabled={page === 0}>
                    ⬅️ Previous
                </Button>
                <span className="align-self-center">Page {page + 1} of {totalPages}</span>
                <Button onClick={handleNext} disabled={page + 1 >= totalPages}>
                    Next ➡️
                </Button>
            </div>
        </Container>
    );
}
