/// <reference types="cypress" />
/// <reference lib="dom" />

describe('PayPal Payment Flow', () => {
    it('Should show fallback message when reservation is missing', () => {
        cy.visit('/ui/dropoff-payment');
        cy.contains('No reservation data found').should('be.visible');
        cy.contains('Back to Reservations').should('be.visible');
    });

    it('Should handle a successful payment redirect', () => {
        cy.visit('/ui/success?orderId=TEST_ORDER_ID');
        cy.contains('✅ Payment completed successfully').should('be.visible');
        cy.contains('Back to HomePage').should('be.visible');
    });

    it('Should handle a failed or missing orderId', () => {
        cy.visit('/ui/success');
        cy.contains('❌ There was an error confirming your payment.').should('be.visible');
        cy.contains('Back to HomePage').should('be.visible');
    });

    it('Should handle a payment cancellation', () => {
        cy.visit('/ui/cancel');
        cy.contains('❌ Payment Cancelled').should('be.visible');
        cy.contains('Back to HomePage').should('be.visible');
    });

    it('Should allow navigation back to reservations from fallback', () => {
        cy.visit('/ui/dropoff-payment');
        cy.contains('Back to Reservations').click();
        cy.url().should('include', '/ui/reservations');
    });

    it('Should navigate to homepage from success page', () => {
        cy.visit('/ui/success?orderId=1234');
        cy.contains('Back to HomePage').click();
        cy.url().should('match', /\/ui\/?$/);
    });

    it('Should navigate to homepage from cancel page', () => {
        cy.visit('/ui/cancel');
        cy.contains('Back to HomePage').click();
        cy.url().should('match', /\/ui\/?$/);
    });

    it('Should reflect the correct order ID in the URL after payment', () => {
        const fakeOrderId = 'ORDER_XYZ_999';
        cy.visit(`/ui/success?orderId=${fakeOrderId}`);

        cy.url().should('include', fakeOrderId);
        cy.contains('✅ Payment completed successfully').should('be.visible');
    });

    it('Should show PayPal button when clicking from real reservation', () => {
        // Vai nella pagina delle prenotazioni
        cy.visit('/ui/reservations');

        // Inserisci l’ID utente reale
        cy.get('input[placeholder="Enter customer ID"]').type('fcc379bd-8312-4fa0-8e8c-8cf5c9161edc');
        cy.contains('Load Reservations').click();

        // Attendi che compaia il bottone, basato su dati reali
        cy.contains('Drop-off and Pay', { timeout: 8000 }).click();

        // Verifica che la pagina successiva mostri il bottone PayPal
        cy.contains('Drop-off & Payment').should('be.visible');
        cy.get('[id^="paypal-button-container"]').should('be.visible');
    });


    it('Should go back to reservations from fallback error', () => {
        cy.visit('/ui/dropoff-payment'); // senza `state`
        cy.contains('Back to Reservations').click();
        cy.url().should('include', '/ui/reservations');
    });


    it('Should go to homepage from success page', () => {
        cy.visit('/ui/success?orderId=123');
        cy.contains('Back to HomePage').click();
        cy.url().should('match', /\/ui\/?$/);
    });


    it('Should show error on success page if orderId is missing', () => {
        cy.visit('/ui/success'); // nessun orderId
        cy.contains('❌ There was an error confirming your payment.').should('be.visible');
    });


    it('Should show cancel message and go to homepage', () => {
        cy.visit('/ui/cancel');
        cy.contains('❌ Payment Cancelled').should('be.visible');
        cy.contains('Back to HomePage').click();
        cy.url().should('match', /\/ui\/?$/);
    });

    it('Should include confirmation text on payment success', () => {
        cy.visit('/ui/success?orderId=ANY123');
        cy.contains('Thank you for your reservation!').should('exist');
    });


    it('Should include retry instruction on cancel page', () => {
        cy.visit('/ui/cancel');
        cy.contains('You can return to your reservation and retry').should('exist');
    });

    ['/ui/success', '/ui/cancel'].forEach((path) => {
        it(`Should always have Back to HomePage on ${path}`, () => {
            cy.visit(path);
            cy.contains('Back to HomePage').should('be.visible');
        });
    });


});

