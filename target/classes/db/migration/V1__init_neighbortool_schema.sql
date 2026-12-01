CREATE TABLE neighbors (
    id UUID PRIMARY KEY,
    handle VARCHAR(80) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    apartment_or_block VARCHAR(80) NOT NULL,
    wallet_balance NUMERIC(12, 2) NOT NULL CHECK (wallet_balance >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tools (
    id UUID PRIMARY KEY,
    tool_code VARCHAR(50) NOT NULL UNIQUE,
    owner_handle VARCHAR(80) NOT NULL REFERENCES neighbors(handle),
    name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    condition_notes VARCHAR(255) NOT NULL,
    daily_fee NUMERIC(12, 2) NOT NULL CHECK (daily_fee >= 0),
    deposit_amount NUMERIC(12, 2) NOT NULL CHECK (deposit_amount >= 0),
    late_fee_per_day NUMERIC(12, 2) NOT NULL CHECK (late_fee_per_day >= 0),
    status VARCHAR(25) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE loan_agreements (
    id UUID PRIMARY KEY,
    loan_code VARCHAR(50) NOT NULL UNIQUE,
    tool_code VARCHAR(50) NOT NULL REFERENCES tools(tool_code),
    owner_handle VARCHAR(80) NOT NULL REFERENCES neighbors(handle),
    borrower_handle VARCHAR(80) NOT NULL REFERENCES neighbors(handle),
    rental_days INT NOT NULL CHECK (rental_days > 0),
    due_at TIMESTAMP WITH TIME ZONE NOT NULL,
    rental_fee_charged NUMERIC(12, 2) NOT NULL,
    deposit_held NUMERIC(12, 2) NOT NULL,
    late_fee_charged NUMERIC(12, 2) NOT NULL DEFAULT 0,
    deposit_refunded NUMERIC(12, 2) NOT NULL DEFAULT 0,
    status VARCHAR(25) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    returned_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_loans_borrower ON loan_agreements(borrower_handle);
CREATE INDEX idx_loans_tool ON loan_agreements(tool_code);