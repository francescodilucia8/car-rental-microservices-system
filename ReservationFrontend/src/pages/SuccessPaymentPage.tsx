import { useSearchParams, useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { Alert, Container, Spinner, Button } from "react-bootstrap";

export default function SuccessPaymentPage() {
    const [searchParams] = useSearchParams();
    const [status, setStatus] = useState<"loading" | "success" | "error">("loading");

    const navigate = useNavigate()

    const orderId = searchParams.get("orderId");
    useEffect(() => {
        if (orderId) {
            const timer = setTimeout(() =>{
                setStatus("success");
            }, 2000);

            return () => clearTimeout(timer);
        } else {
            setStatus("error");
        }
    }, [orderId]);

    return (
        <Container className="mt-5">
            <h2>Payment Confirmation</h2>

            {status === "loading" && (
                <Alert variant="info" className="mt-3 d-flex align-items-center">
                    <Spinner animation="border" size="sm" className="me-2" />
                    Verifying your payment...
                </Alert>
            )}

            {status === "success" && (
                <Alert variant="success" className="mt-3">
                    ✅ Payment completed successfully. Thank you for your reservation!
                </Alert>
            )}

            {status === "error" && (
                <Alert variant="danger" className="mt-3">
                    ❌ There was an error confirming your payment.
                    <br />
                    Please try again or contact support if the issue persists.
                </Alert>
            )}

            <Button variant="secondary" onClick={() => navigate("/")}>
                🏠 Back to HomePage
            </Button>
        </Container>
    );
}
