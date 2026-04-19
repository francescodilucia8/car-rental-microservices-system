import { useState, useEffect } from "react";
import { MaintenanceDTO } from "../types/MaintenanceDTO";
import { Form, Button } from "react-bootstrap";

interface Props {
    initialData?: MaintenanceDTO;
    onSubmit: (data: Omit<MaintenanceDTO, "id">) => void;
    onCancel: () => void;
}

export default function MaintenanceForm({ initialData, onSubmit, onCancel }: Props) {
    const [formData, setFormData] = useState<Omit<MaintenanceDTO, "id">>({
        description: "",
        isDone: false,
    });

    useEffect(() => {
        if (initialData) {
            const { description, isDone } = initialData;
            setFormData({
                description: description ?? "",
                isDone: isDone ?? false,
            });
        }
    }, [initialData]);

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value, type, checked } = e.target;

        setFormData((prev) => ({
            ...prev,
            [name]: type === "checkbox" ? checked : value,
        }));
    };

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();

        onSubmit({
            description: formData.description.trim(),
            isDone: !!formData.isDone,
        });
    };

    return (
        <Form onSubmit={handleSubmit} className="mt-4">
            <Form.Group className="mb-3">
                <Form.Label>Description</Form.Label>
                <Form.Control
                    name="description"
                    value={formData.description}
                    onChange={handleChange}
                    required
                />
            </Form.Group>

            {initialData && (
            <Form.Group className="mb-3">
                <Form.Check
                    type="checkbox"
                    label="Completed"
                    name="isDone"
                    checked={formData.isDone}
                    onChange={handleChange}
                />
            </Form.Group>
            )}

            <div className="d-flex gap-2">
                <Button type="submit" variant="primary">
                    {initialData ? "Save Changes" : "➕ Add"}
                </Button>
                <Button variant="secondary" onClick={onCancel}>Cancel</Button>
            </div>
        </Form>
    );
}
