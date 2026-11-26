CREATE TABLE students (
    id UUID PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    archived BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE grades (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL,
    subject VARCHAR(255) NOT NULL,
    grade_value INT NOT NULL CHECK (grade_value BETWEEN 1 AND 5),
    grade_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    archived BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_student FOREIGN KEY (student_id) REFERENCES students(id)
);

-- Индексы для поиска (как требует задание)
CREATE INDEX idx_grades_subject ON grades(subject);
CREATE INDEX idx_grades_status ON grades(status);
CREATE INDEX idx_students_email ON students(email);