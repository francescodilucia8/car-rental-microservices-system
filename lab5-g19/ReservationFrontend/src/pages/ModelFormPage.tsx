import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import CarModelForm from "../components/CarModelForm";
import { fetchModelById } from "../API/api";
import { ModelDTO } from "../types/Model";
import { Container, Spinner } from "react-bootstrap";

export default function ModelFormPage() {
    const { id } = useParams();

    const [model, setModel] = useState<ModelDTO | null>(null);
    const [loading, setLoading] = useState<boolean>(!!id);

    useEffect(() => {
        if (!id) {
            setLoading(false);
            return;
        }

        fetchModelById(id)
            .then((data) => {
                setModel(data);
                setLoading(false);
            })
            .catch((error) => {
                console.error("❌ Error loading model:", error);
                setLoading(false);
            });
    }, [id]);

    if (loading) {
        return (
            <Container className="mt-5 text-center">
                <Spinner animation="border" role="status" />
                <p className="mt-3">Loading model...</p>
            </Container>
        );
    }

    return (
        <Container className="mt-4">
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2>{id ? "Edit Model" : "Add New Model"}</h2>
            </div>

            <CarModelForm initialData={model || undefined} />
        </Container>
    );
}
