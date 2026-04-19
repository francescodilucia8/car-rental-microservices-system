import { useState, useEffect } from 'react';
import { ModelDTO } from '../types/Model';
import { createModel, updateModel } from '../API/api';
import { Form, Button, Row, Col, Alert } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { useUser } from "../context/UserContext";

interface CarModelFormProps {
    initialData?: Partial<ModelDTO>;
}

export default function CarModelForm({ initialData = {} }: CarModelFormProps) {
    const { user } = useUser();

    const navigate = useNavigate();

    const [formData, setFormData] = useState<ModelDTO>({
        id: '',
        model: '',
        manufacturer: '',
        modelYear: new Date().getFullYear(),
        segment: '',
        numberOfDoors: 0,
        seatingCapacity: 0,
        luggageCapacity: 0,
        category: '',
        pricing: {
            costPerDay: 0,
        },
    });

    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<boolean>(false);

    useEffect(() => {
        if (initialData && initialData.model && initialData.manufacturer) {
            const updated: ModelDTO = {
                id: initialData.id || '',
                model: initialData.model,
                manufacturer: initialData.manufacturer,
                modelYear: initialData.modelYear || new Date().getFullYear(),
                segment: initialData.segment || '',
                numberOfDoors: initialData.numberOfDoors || 0,
                seatingCapacity: initialData.seatingCapacity || 0,
                luggageCapacity: initialData.luggageCapacity || 0,
                category: initialData.category || '',
                pricing: {
                    costPerDay: initialData.pricing?.costPerDay || 0,
                },
            };
            setFormData(updated);
        }
    }, [initialData]);

    const isEditing = !!formData.id;

    const handleFocus = (e: React.FocusEvent<HTMLInputElement>) =>{
        if(e.target.value === '0'){
            e.target.value = '';
        }
    }

    const handleChange = (
        e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>
    ) => {
        const {name, value} = e.target;

        setFormData((prev) => {
            if (name === 'costPerDay') {
                return {...prev, pricing: {costPerDay: Number(value)}};
            }

            const numericFields = ['modelYear', 'numberOfDoors', 'seatingCapacity', 'luggageCapacity'];

            return {
                ...prev,
                [name]: numericFields.includes(name) ? Number(value) : value,
            };
        });
    };


    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            setError(null);

            if (isEditing) {
                await updateModel(
                    formData.id,
                    {
                        ...formData,
                        pricing: { costPerDay: Number(formData.pricing?.costPerDay || 0) },
                        vehicle: formData.vehicle || null
                    },
                    user?.csrf || ""
                );
            } else {
                await createModel({
                    ...formData,
                    pricing: { costPerDay: Number(formData.pricing?.costPerDay || 0) },
                    vehicle: formData.vehicle || null,
                }, user?.csrf || "");
            }

            setSuccess(true);
            navigate('/models');
        } catch (err: unknown) {
            if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("Errore sconosciuto.");
            }
            setSuccess(false);
        }
    }

    return (
        <Form onSubmit={handleSubmit} className="mt-4">
            <Row className="mb-3">
                <Col>
                    <Form.Group controlId="manufacturer">
                        <Form.Label>Manufacturer</Form.Label>
                        <Form.Control name="manufacturer" value={formData.manufacturer} onChange={handleChange} disabled={isEditing}
                                      required/>
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group controlId="model">
                        <Form.Label>Model</Form.Label>
                        <Form.Control name="model" value={formData.model} onChange={handleChange} required disabled={isEditing}/>
                    </Form.Group>
                </Col>
            </Row>

            <Row className="mb-3">
                <Col>
                    <Form.Group controlId="modelYear">
                        <Form.Label>Model Year</Form.Label>
                        <Form.Control type="number" name="modelYear" value={formData.modelYear} onFocus={handleFocus}
                                      onChange={handleChange} required min="0"/>
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group controlId="segment">
                        <Form.Label>Segment</Form.Label>
                        <Form.Select name="segment" value={formData.segment} onChange={handleChange} required>
                            <option value="">Select...</option>
                            <option value="COMPACT">COMPACT</option>
                            <option value="SUV">SUV</option>
                            <option value="SPORTS">SPORTS</option>
                            <option value="BUS">BUS</option>
                        </Form.Select>
                    </Form.Group>
                </Col>
            </Row>

            <Row className="mb-3">
                <Col>
                    <Form.Group controlId="numberOfDoors">
                        <Form.Label>Number of Doors</Form.Label>
                        <Form.Control type="number" name="numberOfDoors" value={formData.numberOfDoors} onFocus={handleFocus}
                                      onChange={handleChange} min='0' />
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group controlId="seatingCapacity">
                        <Form.Label>Seating Capacity</Form.Label>
                        <Form.Control type="number" name="seatingCapacity" value={formData.seatingCapacity} onFocus={handleFocus}
                                      onChange={handleChange} min="0"/>
                    </Form.Group>
                </Col>
            </Row>

            <Row className="mb-3">
                <Col>
                    <Form.Group controlId="luggageCapacity">
                        <Form.Label>Luggage Capacity</Form.Label>
                        <Form.Control type="number" name="luggageCapacity" value={formData.luggageCapacity} onFocus={handleFocus}
                                      onChange={handleChange} min="0"/>
                    </Form.Group>
                </Col>
                <Col>
                    <Form.Group controlId="category">
                        <Form.Label>Category</Form.Label>
                        <Form.Select name="category" value={formData.category} onChange={handleChange} required>
                            <option value="">Select...</option>
                            <option value="BASIC">BASIC</option>
                            <option value="SPORTS">SPORTS</option>
                            <option value="LUXURY">LUXURY</option>
                        </Form.Select>
                    </Form.Group>
                </Col>
            </Row>

            <Form.Group controlId="costPerDay" className="mb-3">
                <Form.Label>Cost Per Day</Form.Label>
                <Form.Control
                    type="number"
                    name="costPerDay"
                    value={formData.pricing?.costPerDay ?? ""}
                    onChange={handleChange}
                    required
                    min="0"
                    onFocus={handleFocus}
                />
            </Form.Group>

            <div className="d-flex gap-3 mt-4">
                <Button type="submit" variant="primary">
                    {isEditing ? 'Update Model' : 'Create Model'}
                </Button>
                <Button variant="secondary" onClick={() => navigate('/models')}>
                    Back to List
                </Button>
            </div>

            {success && <Alert variant="success" className="mt-3">Model saved successfully!</Alert>}
            {error && <Alert variant="danger" className="mt-3">Error: {error}</Alert>}
        </Form>

    );
}