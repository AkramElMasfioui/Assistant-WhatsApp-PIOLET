
-- 1. Conversations clients
CREATE TABLE conversations (
                               id BIGSERIAL PRIMARY KEY,
                               customer_phone VARCHAR(30) NOT NULL UNIQUE,
                               created_at TIMESTAMP NOT NULL,
                               updated_at TIMESTAMP NOT NULL
);

-- 2. Devis
CREATE TABLE quotes (
                        id BIGSERIAL PRIMARY KEY,
                        conversation_id BIGINT NOT NULL,
                        quote_number INTEGER NOT NULL,
                        product_code VARCHAR(20) NOT NULL,
                        product_name VARCHAR(150) NOT NULL,
                        quantity INTEGER NOT NULL CHECK (quantity > 0),
                        unit_price NUMERIC(10, 2) NOT NULL,
                        total_price NUMERIC(10, 2) NOT NULL,
                        status VARCHAR(20) NOT NULL,
                        created_at TIMESTAMP NOT NULL,

                        CONSTRAINT fk_quote_conversation
                            FOREIGN KEY (conversation_id)
                                REFERENCES conversations(id),

                        CONSTRAINT uk_quote_conversation_number
                            UNIQUE (conversation_id, quote_number)
);

-- 3. Commandes confirmées
CREATE TABLE customer_orders (
                                 id BIGSERIAL PRIMARY KEY,
                                 quote_id BIGINT NOT NULL UNIQUE,
                                 product_code VARCHAR(20) NOT NULL,
                                 product_name VARCHAR(150) NOT NULL,
                                 quantity INTEGER NOT NULL CHECK (quantity > 0),
                                 unit_price NUMERIC(10, 2) NOT NULL,
                                 total_price NUMERIC(10, 2) NOT NULL,
                                 created_at TIMESTAMP NOT NULL,

                                 CONSTRAINT fk_order_quote
                                     FOREIGN KEY (quote_id)
                                         REFERENCES quotes(id)
);
