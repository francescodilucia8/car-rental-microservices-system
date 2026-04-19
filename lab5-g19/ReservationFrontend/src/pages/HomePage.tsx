import { Container, Button, Card } from "react-bootstrap";
import { useNavigate } from "react-router-dom";
import { useUser } from "../context/UserContext.tsx";

export default function HomePage() {
    const navigate = useNavigate();
    const { user } = useUser();

    const roles = user?.roles ?? [];

    const isCustomer = roles.includes("CUSTOMER");
    const isStaff = roles.includes("STAFF");
    const isManager = roles.includes("MANAGER");
    const isFleetManager = roles.includes("FLEET_MANAGER");

    return (
        <Container className="mt-5">
            <Card className="text-center shadow p-4">
                <Card.Body>
                    <Card.Title as="h1" className="mb-4">
                        Welcome to the Car Reservation System
                    </Card.Title>

                    {!user && (
                        <>
                            <Card.Text className="mb-3">
                                As a guest, you can browse <strong>car models</strong> and <strong>vehicles</strong> available in our fleet.
                            </Card.Text>
                            <Card.Text className="text-center fw-bold mb-4">
                                To start using the app, please click the <strong>Login</strong> button at the top.
                            </Card.Text>
                        </>
                    )}

                    {isManager && (
                        <>
                            <Card.Text>
                                As a Manager, you have full control over the system's resources.
                            </Card.Text>

                            <ol className="text-md-start d-inline-block">
                                <li>View, add, update, and delete <strong>car models</strong></li>
                                <li>View, add, update, and delete <strong>vehicles</strong></li>
                                <li>View and add <strong>notes</strong> on vehicles</li>
                                <li>View and update <strong>maintenances</strong> for vehicles</li>
                                <li>Create <strong>reservations</strong> for customers</li>
                                <li>View and delete <strong>customer reservations</strong></li>
                            </ol>

                            <Card.Text>
                                Use the navigation buttons below or the top menu to explore and manage the system.
                            </Card.Text>
                        </>
                    )}


                    {isFleetManager && !isManager && (
                        <>
                            <Card.Text>
                                As a Fleet Manager, you can:
                            </Card.Text>
                            <ol className="text-md-start d-inline-block">
                                <li>View, add, update, and delete <strong>models</strong></li>
                                <li>View, add, update, and delete <strong>vehicles</strong></li>
                                <li>View, add, and update <strong>maintenances</strong></li>
                                <li>View and add <strong>notes</strong> to vehicles</li>
                            </ol>
                            <Card.Text>
                                Use the navigation buttons below to explore and manage the system.
                            </Card.Text>
                        </>
                    )}

                    {isStaff && !isManager && !isFleetManager && (
                        <>
                            <Card.Text>
                                As Staff, you can:
                            </Card.Text>
                            <ol className="text-md-start d-inline-block">
                                <li>View <strong>models</strong> and <strong>vehicles</strong></li>
                                <li>View and add <strong>notes</strong> to vehicles</li>
                                <li>View <strong>maintenances</strong> of veichles</li>
                                <li>Create reservations <strong>for customers</strong></li>
                                <li>View <strong>customer reservations</strong></li>
                            </ol>
                            <Card.Text>
                                Use the navigation buttons below or the top menu to explore and manage the system.
                            </Card.Text>
                        </>
                    )}

                    {isCustomer && !isManager && !isFleetManager && !isStaff && (
                        <>
                            <Card.Text>
                                As a Customer, you can:
                            </Card.Text>
                            <ol className="text-md-start d-inline-block">
                                <li>View available <strong>models</strong> and <strong>vehicles</strong></li>
                                <li>View <strong>maintenances</strong> of vehicles</li>
                                <li>View and add <strong>notes</strong> to vehicles</li>
                                <li>Create a <strong>reservation</strong></li>
                                <li>View your <strong>reservations</strong></li>
                                <li>Complete the <strong>payment</strong> for a reservation</li>
                            </ol>
                            <Card.Text>
                                Use the navigation buttons below or the top menu to browse available vehicles, models, and manage your reservations.                            </Card.Text>
                        </>
                    )}

                    <div className="d-flex justify-content-center gap-3 mt-4">
                        <Button variant="primary" size="lg" onClick={() => navigate("/models")}>
                            View Models
                        </Button>
                        <Button variant="success" size="lg" onClick={() => navigate("/vehicles")}>
                            View Vehicles
                        </Button>
                    </div>
                </Card.Body>
            </Card>
        </Container>
    );
}
