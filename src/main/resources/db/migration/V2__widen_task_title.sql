-- V2: the shared contract allows titles of up to 255 characters.
ALTER TABLE tasks ALTER COLUMN title TYPE VARCHAR(255);
