/* eslint-disable  @typescript-eslint/no-explicit-any */
import { useEffect } from "react";
import {capturePaymentOrder, createPaymentOrder, dropoffReservation} from "../API/api";
import { ReservationDTO } from "../types/CreateReservationDTO";
import {useUser} from "../context/UserContext.tsx";

interface PayNowButtonProps {
    reservationData: ReservationDTO;
}

declare global {
    interface Window {
        paypal: any;
    }
}

export default function PayNowButton({ reservationData }: PayNowButtonProps) {
    const { user } = useUser();

    useEffect(() => {
        const containerId = `paypal-button-container-${reservationData.id}`;
        if (document.getElementById(containerId)?.children.length) return;

        if (window.paypal) {
            let orderInternalId: string;

            window.paypal.Buttons({
                createOrder: async () => {
                    const reservationId = reservationData.id!;
                    const { orderId, orderInternalId: internalId } = await createPaymentOrder(reservationId);

                    orderInternalId = internalId;
                    return orderId;
                },

                onApprove: async (data: any) => {
                    const { payerID, token } = data;

                    try {
                        await capturePaymentOrder(orderInternalId, token, payerID, user?.csrf || "");
                    } catch (err) {
                        console.error("❌ Errore nella cattura del pagamento:", err);
                        window.location.href = `${window.location.origin}/ui/cancel`;
                        return;
                    }

                    try {
                        await dropoffReservation(reservationData.id!, user?.csrf || "");
                        window.location.href = `${window.location.origin}/ui/success?orderId=${orderInternalId}`;
                    } catch (err) {
                        console.error("⚠️ Pagamento effettuato ma errore nella dropoff:", err);
                        window.location.href = `${window.location.origin}/ui/success?orderId=${orderInternalId}&warning=dropoff`;
                    }
                },

                onCancel: () => {
                    window.location.href = `${window.location.origin}/ui/cancel`;
                }
            }).render(`#${containerId}`);
        }
    }, [reservationData]);

    return (
        <div className="p-4 bg-light rounded shadow-sm text-center my-4">
            <p className="mb-3 fs-5 fw-medium">Pay safely with PayPal</p>
            <div className="d-flex justify-content-center">
                <div
                    id={`paypal-button-container-${reservationData.id}`}
                    style={{ maxWidth: "600px", width: "100%" }}
                ></div>
            </div>
        </div>
    );
}
