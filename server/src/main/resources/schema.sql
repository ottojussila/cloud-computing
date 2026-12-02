DROP TABLE IF EXISTS support_tickets CASCADE;
DROP TABLE IF EXISTS support_agreements CASCADE;
DROP TABLE IF EXISTS laptops CASCADE;
DROP TABLE IF EXISTS customers CASCADE;
DROP TABLE IF EXISTS support_guides CASCADE;

CREATE TABLE customers (
    customer_id        VARCHAR(64) PRIMARY KEY,
    organisation_name  VARCHAR(255) NOT NULL,
    support_email      VARCHAR(255) NOT NULL,
    site               VARCHAR(255) NOT NULL
);

CREATE TABLE laptops (
    device_id          VARCHAR(64) PRIMARY KEY,
    customer_id        VARCHAR(64) NOT NULL
                       REFERENCES customers(customer_id)
                       ON DELETE RESTRICT ON UPDATE CASCADE,
    manufacturer       VARCHAR(120) NOT NULL,
    model              VARCHAR(120) NOT NULL,
    serial_number      VARCHAR(120) NOT NULL UNIQUE,
    operating_system   VARCHAR(120) NOT NULL,
    site               VARCHAR(255) NOT NULL,
    status             VARCHAR(64) NOT NULL
);

CREATE TABLE support_agreements (
    agreement_id       VARCHAR(64) PRIMARY KEY,
    customer_id        VARCHAR(64) NOT NULL
                       REFERENCES customers(customer_id)
                       ON DELETE RESTRICT ON UPDATE CASCADE,
    title              VARCHAR(255) NOT NULL,
    support_plan       VARCHAR(64) NOT NULL,
    valid_from         DATE NOT NULL,
    valid_until        DATE NOT NULL,
    pdf_path           TEXT NOT NULL,
    pdf_data           BYTEA NOT NULL,
    CONSTRAINT chk_agreement_dates CHECK (valid_until >= valid_from)
);

CREATE TABLE support_tickets (
    ticket_id          VARCHAR(64) PRIMARY KEY,
    customer_id        VARCHAR(64) NOT NULL
                       REFERENCES customers(customer_id)
                       ON DELETE RESTRICT ON UPDATE CASCADE,
    device_id          VARCHAR(64)
                       REFERENCES laptops(device_id)
                       ON DELETE SET NULL ON UPDATE CASCADE,
    opened_at          TIMESTAMPTZ NOT NULL,
    title              VARCHAR(255) NOT NULL,
    description        TEXT NOT NULL,
    status             VARCHAR(64) NOT NULL,
    resolution         TEXT
);

CREATE TABLE support_guides (
    guide_id           VARCHAR(64) NOT NULL,
    version            VARCHAR(32) NOT NULL DEFAULT 'v1',
    status             VARCHAR(32) NOT NULL DEFAULT 'current',
    slug               VARCHAR(160) NOT NULL UNIQUE,
    title              VARCHAR(255) NOT NULL,
    markdown_content   TEXT NOT NULL,
    search_vector      TSVECTOR GENERATED ALWAYS AS (
                           setweight(to_tsvector('simple', COALESCE(title, '')), 'A') ||
                           setweight(to_tsvector('simple', COALESCE(markdown_content, '')), 'B')
                       ) STORED,
    PRIMARY KEY (guide_id, version)
);

CREATE INDEX idx_customers_org_name_lower ON customers (LOWER(organisation_name));
CREATE INDEX idx_laptops_customer_id ON laptops (customer_id);
CREATE INDEX idx_agreements_customer_id ON support_agreements (customer_id);
CREATE INDEX idx_tickets_customer_id ON support_tickets (customer_id);
CREATE INDEX idx_tickets_device_id ON support_tickets (device_id) WHERE device_id IS NOT NULL;
CREATE INDEX idx_tickets_opened_at ON support_tickets (opened_at DESC);
CREATE INDEX idx_guides_status ON support_guides (status);
CREATE INDEX idx_guides_search_vector ON support_guides USING GIN (search_vector);