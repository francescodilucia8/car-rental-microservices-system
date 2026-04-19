import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { fetchVehicleNotes } from "../API/api";
import { NoteDTO } from "../types/NoteDTO";
import { Table, Alert, Spinner, Button } from "react-bootstrap";

export default function VehicleNotesPage() {
    const { vehicleId } = useParams<{ vehicleId: string }>();
    const [notes, setNotes] = useState<NoteDTO[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const navigate = useNavigate();

    useEffect(() => {
        const fetchNotes = async () => {
            if (!vehicleId) return;
            setLoading(true);
            try {
                const data = await fetchVehicleNotes(vehicleId);
                setNotes(data);
                setError(null);
                // eslint-disable-next-line @typescript-eslint/no-unused-vars
            } catch (err) {
                setError("Error retrieving notes.");
            } finally {
                setLoading(false);
            }
        };

        fetchNotes();
    }, [vehicleId]);

    return (
        <div className="container mt-4">
            <h2>📝 Additional Vehicle Notes</h2>

            {loading ? (
                <Spinner animation="border" />
            ) : error ? (
                <Alert variant="danger" dismissible onClose={() => setError(null)}>{error}</Alert>
            ) : notes.length === 0 ? (
                <p className="text-muted">No notes found for this vehicle.</p>
            ) : (
                <Table striped bordered hover>
                    <thead>
                    <tr>
                        <th>Content</th>
                        <th>Date</th>
                    </tr>
                    </thead>
                    <tbody>
                    {notes.map((note) => (
                        <tr key={note.id}>
                            <td>{note.note}</td>
                            <td>{note.date ? new Date(note.date).toLocaleString() : "N/A"}</td>
                        </tr>
                    ))}
                    </tbody>
                </Table>
            )}

            <Button
                variant="success"
                className="mt-3 me-2"
                onClick={() => navigate(`/vehicles/${vehicleId}/notes/new`)}
            >
                ➕ Add Note
            </Button>

            <Button variant="secondary" className="mt-3" onClick={() => navigate('/vehicles')}>
                🔙 Go Back
            </Button>
        </div>
    );
}
