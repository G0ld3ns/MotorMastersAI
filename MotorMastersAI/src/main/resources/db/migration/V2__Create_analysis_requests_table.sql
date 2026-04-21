-- Create analysis_requests table for storing analysis scenarios
CREATE TABLE IF NOT EXISTS analysis_requests (
    request_id VARCHAR(36) PRIMARY KEY,
    vin VARCHAR(50),
    make VARCHAR(100),
    model VARCHAR(100),
    vehicle_year INT,
    mileage INT,
    fuel_type VARCHAR(50),
    defects LONGTEXT,
    average_price INT,
    purchase_price INT,
    repair_costs DOUBLE,
    status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

