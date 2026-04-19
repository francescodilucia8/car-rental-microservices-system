/* eslint-disable  @typescript-eslint/no-explicit-any */
/// <reference types="cypress" />

describe('Reservation Creation Flow (with real backend)', () => {
    const CUSTOMER_ID = '3aaf8d38-3d47-4f3e-bf7b-bc5f3856a536';

    function getTodayPlus(days: number): string {
        const date = new Date();
        date.setDate(date.getDate() + days);
        return date.toISOString().split('T')[0];
    }

    it('Creates a reservation with valid data', () => {
        cy.visit('/ui/availability');

        const today = getTodayPlus(0);
        const tomorrow = getTodayPlus(1);

        cy.get('input#startDate').clear().type(today);
        cy.get('input#endDate').clear().type(tomorrow);
        cy.contains('button', 'Search').click();

        cy.contains('Available Vehicles:', { timeout: 10000 }).should('be.visible');

        cy.get('select#vehicleSelect', { timeout: 10000 }).should('exist');
        cy.get('select#vehicleSelect option')
            .should('have.length.greaterThan', 1)
            .eq(1)
            .then((option) => {
                const value = option.val();
                cy.get('select#vehicleSelect').select(value as string);
            });

        cy.get('input#customerId').type(CUSTOMER_ID);
        cy.contains('Reserve').click();

        cy.contains('Reservation successful!', { timeout: 10000 }).should('be.visible');
    });

    it('Disables the Reserve button if the form is incomplete', () => {
        cy.visit('/ui/availability');

        const today = new Date().toISOString().split('T')[0];
        const tomorrow = new Date(Date.now() + 86400000).toISOString().split('T')[0];

        cy.get('input#startDate').type(today);
        cy.get('input#endDate').type(tomorrow);
        cy.contains('button', 'Search').click();

        cy.contains('Make a Reservation', { timeout: 3000 }).should('be.visible');

        cy.get('input#customerId').type('1234');

        cy.get('button').contains('Reserve').should('be.disabled');
    });

    it('Shows an error if Search is clicked without selecting dates', () => {
        cy.visit('/ui/availability');
        cy.contains('button', 'Search').click();
        cy.contains('Select both dates').should('be.visible');
    });

    it('Shows message when no vehicles are available', () => {
        const start = '2030-01-01T00:00:00';
        const end = '2030-01-02T00:00:00';
        const startDate = '2030-01-01';
        const endDate = '2030-01-02';

        cy.request(`/api/v1/reservations/availability?start=${start}&end=${end}`).then((res) => {
            const vehicles = res.body;

            vehicles.forEach((v: any) => {
                const reservation = {
                    userId: CUSTOMER_ID,
                    reservationDate: start,
                    expirationDate: end,
                    vehicle: v.id
                };

                cy.request('POST', '/api/v1/reservations', reservation);
            });

            cy.visit('/ui/availability');

            cy.get('#startDate').type(startDate);
            cy.get('#endDate').type(endDate);
            cy.contains('button', 'Search').click();

            cy.contains('No Vehicle found', { timeout: 10000 }).should('be.visible');

            cy.request(`/api/v1/reservations?userId=${CUSTOMER_ID}`).then((res2) => {
                const reservations = res2.body.content || res2.body;
                const toDelete = reservations.filter((r: any) => r.reservationDate?.startsWith(startDate));

                toDelete.forEach((r: any) => {
                    cy.request('DELETE', `/api/v1/reservations/${r.id}`);
                });
            });
        });
    });

    it('Resets the form after successful reservation', () => {
        cy.visit('/ui/availability');

        const today = getTodayPlus(0);
        const tomorrow = getTodayPlus(1);

        cy.get('#startDate').clear().type(today);
        cy.get('#endDate').clear().type(tomorrow);
        cy.contains('button','Search').click();

        cy.contains('Available Vehicles:', { timeout: 10000 }).should('be.visible');

        cy.get('select#vehicleSelect option')
            .should('have.length.greaterThan', 1)
            .eq(1)
            .then((option) => {
                const value = option.val();
                cy.get('select#vehicleSelect').select(value as string);
            });

        cy.get('#customerId').type(CUSTOMER_ID);
        cy.contains('Reserve').click();

        cy.contains('Reservation successful!', { timeout: 10000 }).should('be.visible');

        cy.get('#startDate', { timeout: 3000 }).should('have.value', '');
        cy.get('#endDate', { timeout: 3000 }).should('have.value', '');
        cy.get('#customerId', { timeout: 3000 }).should('have.value', '');
        cy.get('#vehicleSelect', { timeout: 3000 }).should('have.value', '');
    });

    it('🔚 Cleanup: deletes test reservations created today', () => {
        const today = new Date().toISOString().split('T')[0];

        cy.request(`/api/v1/reservations?userId=${CUSTOMER_ID}`).then((res) => {
            const reservations = res.body.content || res.body;

            const toDelete = reservations.filter((r: any) => r.reservationDate?.startsWith(today));

            if (!toDelete.length) {
                cy.log('✅ No reservations to delete');
                return;
            }

            toDelete.forEach((r: any) => {
                cy.request('DELETE', `/api/v1/reservations/${r.id}`).then(() => {
                    cy.log(`🧹 Deleted reservation ${r.id}`);
                });
            });
        });
    });
});
