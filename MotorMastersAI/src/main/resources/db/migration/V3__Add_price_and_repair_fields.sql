-- This migration is for backward compatibility
-- If V2 table doesn't exist, these columns ensure the fields are present
ALTER TABLE analysis_requests MODIFY COLUMN average_price INT;
ALTER TABLE analysis_requests MODIFY COLUMN purchase_price INT;
ALTER TABLE analysis_requests MODIFY COLUMN repair_costs DOUBLE;

