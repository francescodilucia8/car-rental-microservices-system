/* eslint-disable  @typescript-eslint/no-explicit-any */
import { useEffect, useState } from "react";
import { Form, Button, Alert, Row, Col } from "react-bootstrap";
import { Vehicle, VehiclePostDTO } from "../types/Vehicle";
import { createVehicle, updateVehicle,  fetchAllModels } from "../API/api";
import { ModelDTO } from "../types/Model";
import { useNavigate } from "react-router-dom";
import {useUser} from "../context/UserContext.tsx";

interface Props {
    initialData?: Vehicle;
    onSuccess?: () => void;
}

export default function VehicleForm({ initialData, onSuccess }: Props) {
    const { user } = useUser();
    const [formData, setFormData] = useState<VehiclePostDTO>({
        licencePlate: "",
        vehicleIdentificationNumber: "",
        model: { id: "" },
        technicalSpec: {
            engineType: "GASOLINE",
            transmission: "MANUAL",
            driveTrain: "FWD",
            motorDisplacement: 0,
        },
        feature: { name: "" },
        //additionalNote: { note: "" },
    });

    const [models, setModels] = useState<ModelDTO[]>([]);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<boolean>(false);
    const [createNewModel, setCreateNewModel] = useState<boolean>(false)
    const navigate = useNavigate();

    const isEditing = !!initialData;

    useEffect(() => {
        fetchAllModels()
            .then(setModels)
            .catch(() => setError("Errore nel caricamento dei modelli."));
    }, []);


    useEffect(() => {
        if (initialData) {
            setFormData({
                licencePlate: initialData.licencePlate,
                vehicleIdentificationNumber: initialData.vehicleIdentificationNumber,
                model: initialData.model?.id
                    ? { id: initialData.model.id }
                    : { model: "", manufacturer: "", category: "BASIC" },
                technicalSpec: initialData.technicalSpec ?? {
                    engineType: "GASOLINE",
                    transmission: "MANUAL",
                    driveTrain: "FWD",
                    motorDisplacement: 0,
                },
                feature: { name: initialData.features?.[0]?.name || "" },
                //additionalNote: { note: initialData.additionalNotes?.[0]?.note || "" },
            });
        }
    }, [initialData]);

    const handleFocus = (e: React.FocusEvent<HTMLInputElement>) =>{
        if(e.target.value === '0'){
            e.target.value = '';
        }
    }

    const handleChange = (
        e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>
    ) => {
        const { name, value } = e.target;

        if (name === "modelId") {
            setFormData((prev) => ({
                ...prev,
                model: { id: value },
            }));
        } else if (["model", "manufacturer", "category"].includes(name)) {
            setFormData((prev) => ({
                ...prev,
                model: {
                    ...(prev.model as any),
                    [name]: value,
                },
            }));
        } else if (name in formData.technicalSpec) {
            setFormData((prev) => ({
                ...prev,
                technicalSpec: {
                    ...prev.technicalSpec,
                    [name]: name === "motorDisplacement" ? Number(value) : value,
                },
            }));
        } else if (name === "note") {
            setFormData((prev) => ({
                ...prev,
                additionalNote: { note: value },
            }));
        } else if (name === "feature") {
            setFormData((prev) => ({
                ...prev,
                feature: { name: value },
            }));
        } else {
            setFormData((prev) => ({ ...prev, [name]: value }));
        }
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();

        if(createNewModel && "model" in formData.model){
            formData.model = {
                ...formData.model,
                category: (formData.model as any).category || "BASIC",
            }
        }
        try {
            if (isEditing && initialData) {
                await updateVehicle(initialData.id, formData, user?.csrf || "");

            } else {
                await createVehicle(formData, user?.csrf || "");
            }

            setSuccess(true);
            onSuccess?.();
        } catch (err: unknown) {
            if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("Unknown error occurred.");
            }
            setSuccess(false);
        }
    };

    return (
        <Form onSubmit={handleSubmit} className="mt-4">
            <Row className="mb-3">
                <Col>
                    <Form.Group controlId="licencePlate">
                        <Form.Label>License Plate</Form.Label>
                        <Form.Control
                            name="licencePlate"
                            value={formData.licencePlate}
                            onChange={handleChange}
                            required
                            disabled={isEditing}
                        />
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group controlId="vehicleIdentificationNumber">
                        <Form.Label>VIN</Form.Label>
                        <Form.Control
                            name="vehicleIdentificationNumber"
                            value={formData.vehicleIdentificationNumber}
                            onChange={handleChange}
                            required
                            disabled={isEditing}
                        />
                    </Form.Group>
                </Col>
            </Row>

            {!createNewModel ? (
                <>
                    <Form.Group controlId="modelId" className="mb-3">
                        <Form.Label>Model</Form.Label>
                        <Form.Select
                            name="modelId"
                            value={"id" in formData.model ? formData.model.id : ""}
                            onChange={handleChange}
                            required
                        >
                            <option value="">Select a model</option>
                            {models.map((m) => (
                                <option key={m.id} value={m.id}>
                                    {m.manufacturer} – {m.model} ({m.category})
                                </option>
                            ))}
                        </Form.Select>
                    </Form.Group>
                    <Button variant="info" onClick={() => setCreateNewModel(true)}>
                        Create new model
                    </Button>
                </>
            ) : (
                <>
                    <Row className="mb-3">
                        <Col>
                            <Form.Group controlId="model">
                                <Form.Label>Model</Form.Label>
                                <Form.Control
                                    name="model"
                                    value={(formData.model as any).model || ""}
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>
                        </Col>
                        <Col>
                            <Form.Group controlId="manufacturer">
                                <Form.Label>Manufacturer</Form.Label>
                                <Form.Control
                                    name="manufacturer"
                                    value={(formData.model as any).manufacturer || ""}
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>
                        </Col>
                        <Col>
                            <Form.Group controlId="category">
                                <Form.Label>Category</Form.Label>
                                <Form.Select
                                    name="category"
                                    value={(formData.model as any).category || "BASIC"}
                                    onChange={handleChange}
                                >
                                    <option value="BASIC">BASIC</option>
                                    <option value="SPORTS">SPORTS</option>
                                    <option value="LUXURY">LUXURY</option>
                                </Form.Select>
                            </Form.Group>
                        </Col>
                    </Row>
                    <Button variant="info" onClick={() => {
                        setCreateNewModel(false);
                        setFormData((prev) => ({ ...prev, model: { id: "" } }));
                    }}>
                        ← Select existing model
                    </Button>
                </>
            )}

            {/* Technical Spec */}
            <Row className="mb-3">
                <Col>
                    <Form.Group controlId="engineType">
                        <Form.Label>Engine Type</Form.Label>
                        <Form.Select
                            name="engineType"
                            value={formData.technicalSpec.engineType}
                            onChange={handleChange}
                        >
                            <option value="GASOLINE">Gasoline</option>
                            <option value="DIESEL">Diesel</option>
                            <option value="ELECTRIC">Electric</option>
                        </Form.Select>
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group controlId="transmission">
                        <Form.Label>Transmission </Form.Label>
                        <Form.Select
                            name="transmission"
                            value={formData.technicalSpec.transmission}
                            onChange={handleChange}
                        >
                            <option value="MANUAL">Manual</option>
                            <option value="AUTOMATIC">Automatic</option>
                        </Form.Select>
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group controlId="driveTrain">
                        <Form.Label>Drive Train</Form.Label>
                        <Form.Select
                            name="driveTrain"
                            value={formData.technicalSpec.driveTrain}
                            onChange={handleChange}
                        >
                            <option value="FWD">FWD</option>
                            <option value="RWD">RWD</option>
                            <option value="AWD">AWD</option>
                        </Form.Select>
                    </Form.Group>
                </Col>
            </Row>

            <Form.Group controlId="motorDisplacement" className="mb-3">
                <Form.Label>Motor Displacement</Form.Label>
                <Form.Control
                    type="number"
                    name="motorDisplacement"
                    value={formData.technicalSpec.motorDisplacement}
                    onChange={handleChange}
                    onFocus={handleFocus}
                    min='0'
                />
            </Form.Group>

            <Row className="mb-3">
                {/*<Col>
                    <Form.Group controlId="note">
                        <Form.Label>Additional Note</Form.Label>
                        <Form.Control
                            as="textarea"
                            name="note"
                            value={formData.additionalNote.note}
                            onChange={handleChange}
                        />
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group controlId="feature">
                        <Form.Label>Feature</Form.Label>
                        <Form.Control
                            name="feature"
                            value={formData.feature.name}
                            onChange={handleChange}
                        />
                    </Form.Group>
                </Col>*/}
            </Row>

            <div className="mt-4 d-flex gap-3">
                <Button type="submit" variant="primary">
                    {isEditing ? "Save Changes" : "➕ Add Vehicle"}
                </Button>
                <Button variant="secondary" onClick={() => navigate("/vehicles")}>Back to list</Button>
            </div>

            {success && <Alert variant="success" className="mt-3">{isEditing ? "Vehicle updated!" : "Vehicle successfully added!"}</Alert>}
            {error && <Alert variant="danger" className="mt-3">Error: {error}</Alert>}
        </Form>
    );
}
