import { Container, Alert, Button } from "react-bootstrap";
import { useNavigate } from "react-router-dom";

export default function CancelPaymentPage() {
    const navigate = useNavigate();

    return (
        <Container className="mt-5">
            <h2>❌ Payment Cancelled</h2>

            <Alert variant="warning" className="mt-3">
                You cancelled the payment. No charges have been made.
                <br />
                You can return to your reservation and retry the payment at any time.
            </Alert>

            <Button variant="secondary" onClick={() => navigate("/")}>
                🏠 Back to HomePage
            </Button>
        </Container>
    );
}
