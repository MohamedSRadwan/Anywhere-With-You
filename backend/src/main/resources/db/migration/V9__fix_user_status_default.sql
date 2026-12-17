-- The table default used 'ACTIVE', which the status check constraint rejects.
ALTER TABLE users ALTER COLUMN status SET DEFAULT 'ACTIVATED';
