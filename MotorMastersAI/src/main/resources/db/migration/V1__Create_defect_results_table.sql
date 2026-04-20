-- Create defect_results table for storing analysis results
CREATE TABLE IF NOT EXISTS defect_results (
    id INT AUTO_INCREMENT PRIMARY KEY,
    request_id VARCHAR(36),
    defect_name VARCHAR(200),
    severity INT,
    impact_eur INT,
    impact_pct DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

