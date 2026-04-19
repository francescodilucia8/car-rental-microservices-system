import { Card, Row, Col, Button, Container } from "react-bootstrap";
import { ModelDTO } from "../types/Model";
import { useNavigate } from "react-router-dom";
import {useUser} from "../context/UserContext.tsx";

interface Props {
    models: ModelDTO[];
    onDelete: (id: string) => void;
}

export default function ModelsList({ models, onDelete}: Props) {
    const navigate = useNavigate();
    const { user } = useUser();

    const canEditModels = user?.roles.some(role =>
        [ "MANAGER", "FLEET_MANAGER" ].includes(role)
    );

    if (!models.length) {
        return(<>
        <Container className="mt-4">
            <p className="text-muted mt-5">No models available.</p>
            <div className="d-flex justify-content-between mt-5">
                <Button variant="secondary" onClick={() => navigate("/")}>
                    🏠 Back to HomePage
                </Button>
                {canEditModels && (
                    <Button
                    variant="success"
                    onClick={() => navigate(`/models/new`)}
                >
                    ➕ Add new model
                </Button>
                )}
            </div>
            </Container>
            </>)
    }

    return (
        <Container className="mt-4">
            <h1>Model List: </h1>
            <Row xs={1} md={2} lg={3} className="g-4">
                {models.map((m, index) => (
                    <Col key={index}>
                        <Card>
                            <Card.Body>
                                <Card.Title>{m.model ?? "N/A"}</Card.Title>
                                <Card.Subtitle className="mb-2 text-muted">
                                    Manufacturer: {m.manufacturer ?? "N/A"}
                                </Card.Subtitle>
                                <Card.Text>
                                    Year: {m.modelYear} <br />
                                    Segment: {m.segment} <br />
                                    Doors: {m.numberOfDoors} <br />
                                    Seats: {m.seatingCapacity} <br />
                                    Luggage Capacity: {m.luggageCapacity} L <br />
                                    Category: {m.category} <br />
                                    Cost per day: {m.pricing?.costPerDay ?? "Not available"}€
                                </Card.Text>

                                <div className="d-flex justify-content-between">
                                    {canEditModels && (
                                    <Button
                                        variant="outline-primary"
                                        size="sm"
                                        onClick={() => navigate(`/models/edit/${m.id}`)}
                                    >
                                        Edit
                                    </Button>
                                    )}
                                    {canEditModels && (
                                    <Button
                                        variant="outline-danger"
                                        size="sm"
                                        onClick={() => onDelete(m.id)}
                                    >
                                        Delete
                                    </Button>
                                    )}
                                </div>
                            </Card.Body>
                        </Card>
                    </Col>
                ))}
            </Row>

            <div className="d-flex justify-content-between mt-5 mb-4">
                <Button variant="secondary" onClick={() => navigate("/")}>
                    🏠 Back to HomePage
                </Button>
                {canEditModels && (
                <Button
                    variant="success"
                    onClick={() => navigate(`/models/new`)}
                >
                    ➕ Add new model
                </Button>
                )}
            </div>
        </Container>
    );
}
