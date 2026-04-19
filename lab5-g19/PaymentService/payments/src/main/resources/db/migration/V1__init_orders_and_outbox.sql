CREATE TABLE orders (
                        id UUID PRIMARY KEY,
                        state VARCHAR(50) NOT NULL,
                        reservation_id UUID NOT NULL,
                        created_at TIMESTAMP NOT NULL,
                        paypal_order_id VARCHAR(255) NOT NULL,
                        currency VARCHAR(10) NOT NULL,
                        amount DOUBLE PRECISION NOT NULL
);

CREATE TABLE outbox_event (
                              id UUID PRIMARY KEY,
                              aggregate_id UUID NOT NULL,
                              aggregate_type VARCHAR(255) NOT NULL,
                              type VARCHAR(255) NOT NULL,
                              payload TEXT NOT NULL,
                              created_at TIMESTAMP NOT NULL,
                              processed BOOLEAN DEFAULT FALSE
);