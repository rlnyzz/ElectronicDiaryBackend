CREATE TABLE grade_notes (
    id UUID PRIMARY KEY,
    grade_id UUID NOT NULL,
    text VARCHAR(1000) NOT NULL,
    author_email VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_note_grade FOREIGN KEY (grade_id) REFERENCES grades(id) ON DELETE CASCADE
);