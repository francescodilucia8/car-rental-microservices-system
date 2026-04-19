import { useEffect, useState } from "react";
import { deleteModel, fetchModels } from "../API/api.ts";
import { ModelDTO } from "../types/Model.ts";
import ModelsList from "./ModelsList.tsx";
import { Button } from "react-bootstrap";
import {useUser} from "../context/UserContext.tsx";

export default function ModelsPage() {
    const [models, setModels] = useState<ModelDTO[]>([]);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const { user } = useUser();

    const loadModels = async (pageNumber = 0) => {
        setLoading(true);
        setError(null);

        try {
            const data = await fetchModels(pageNumber);
            setModels(data.content);
            setTotalPages(data.totalPages);
            setPage(data.number);
        } catch (err) {
            console.error("Error loading models:", err);
            setError("An error occurred while loading the models.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadModels();
    }, []);

    const handleDelete = async (id: string) => {
        try {
            await deleteModel(id, user?.csrf || "");

            loadModels(page); // Refresh current page
        } catch (error) {
            console.error("❌ Error during deletion:", error);
            setError("An error occurred during deletion.");
        }
    };

    const handleNext = () => {
        if (page + 1 < totalPages) loadModels(page + 1);
    };

    const handlePrev = () => {
        if (page > 0) loadModels(page - 1);
    };

    if (loading) return <p>Loading models...</p>;
    if (error) return <p className="text-danger">{error}</p>;

    return (
        <>
            <ModelsList models={models} onDelete={handleDelete} />
            <div className="d-flex justify-content-between mt-4">
                <Button onClick={handlePrev} disabled={page === 0}>
                    ⬅️ Previous
                </Button>
                <span className="align-self-center">Page {page + 1} of {totalPages}</span>
                <Button onClick={handleNext} disabled={page + 1 >= totalPages}>
                    Next ➡️
                </Button>
            </div>
        </>
    );
}
