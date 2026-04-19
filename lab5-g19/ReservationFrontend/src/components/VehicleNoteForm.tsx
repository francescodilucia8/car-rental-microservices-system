import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { createVehicleNote } from "../API/api";
import { Form, Button, Alert } from "react-bootstrap";
import {useUser} from "../context/UserContext.tsx";

export default function VehicleNoteForm() {
    const { user } = useUser();
    const { vehicleId } = useParams<{ vehicleId: string }>();
    const navigate = useNavigate();
    const [note, setNote] = useState<string>("");
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState(false);

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!vehicleId) return;

        try {
            await createVehicleNote(vehicleId, {
                note: note,
                date: new Date().toISOString(),
                vehicle: vehicleId,
            }, user?.csrf || "");

            setSuccess(true);
            setError(null);
            setTimeout(() => navigate(`/vehicles/${vehicleId}/notes`), 1000);
        } catch (err) {
            setError("Error while adding the note.");
            setSuccess(false);
        }
    };

    return (
        <div className="container mt-4">
            <h3>➕ Add Note</h3>
            <Form onSubmit={handleSubmit}>
                <Form.Group controlId="noteContent" className="mb-3">
                    <Form.Label>Note Content</Form.Label>
                    <Form.Control
                        as="textarea"
                        rows={4}
                        value={note}
                        onChange={(e) => setNote(e.target.value)}
                        required
                    />
                </Form.Group>
                <Button variant="primary" type="submit">Save</Button>
                <Button variant="secondary" className="ms-2" onClick={() => navigate(-1)}>Cancel</Button>

                {success && <Alert variant="success" className="mt-3">Note successfully added!</Alert>}
                {error && <Alert variant="danger" className="mt-3">{error}</Alert>}
            </Form>
        </div>
    );
}
