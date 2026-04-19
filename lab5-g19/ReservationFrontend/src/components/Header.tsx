import { Navbar, Container, Button, Nav } from "react-bootstrap";
import { Link, useNavigate } from "react-router-dom";
import { useUser } from "../context/UserContext";

export default function Header() {
    const navigate = useNavigate();
    const { user } = useUser();

    return (
        <Navbar bg="dark" variant="dark" expand="lg">
            <Container className="justify-content-between">

                <Navbar.Brand as={Link} to="/" className="d-flex align-items-center gap-2">
                    <i className="bi bi-car-front-fill"></i>
                    <span>Car Reservation System</span>
                </Navbar.Brand>

                {user && !user.roles.includes("FLEET_MANAGER") &&(
                    <Nav className="mx-auto gap-2">
                        <Button variant="outline-light" onClick={() => navigate("/availability")}>
                            Make Reservations
                        </Button>
                        <Button variant="outline-light" onClick={() => navigate("/reservations")}>
                            View Reservations
                        </Button>
                    </Nav>
                )}

                <div className="d-flex gap-2 align-items-center">
                    {user ? (
                        <>
                            <span className="text-white">Hi, {user.name}</span>
                            <form method="POST" action="/logout">
                                <Button type="submit" variant="outline-light">
                                    Logout
                                </Button>
                            </form>


                        </>
                    ) : (
                        <Button variant="outline-light" onClick={() => window.location.href = "/oauth2/authorization/keycloak"}>
                            Login
                        </Button>
                    )}
                </div>
            </Container>
        </Navbar>
    );
}
