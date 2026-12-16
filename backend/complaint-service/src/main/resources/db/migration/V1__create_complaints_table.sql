CREATE TABLE complaints (
    id                          UUID PRIMARY KEY,
    complaint_number            VARCHAR(30) NOT NULL UNIQUE,
    complainant_user_id         UUID NOT NULL,
    title                       VARCHAR(300) NOT NULL,
    description                 TEXT NOT NULL,
    category                    VARCHAR(40) NOT NULL,
    priority                    VARCHAR(20) NOT NULL,
    status                      VARCHAR(40) NOT NULL,
    location                    VARCHAR(300) NOT NULL,
    incident_date               DATE NOT NULL,
    assigned_investigator_id    UUID,
    created_at                  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at                  TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_complaints_complainant ON complaints(complainant_user_id);
CREATE INDEX idx_complaints_status ON complaints(status);
CREATE INDEX idx_complaints_category ON complaints(category);
CREATE INDEX idx_complaints_priority ON complaints(priority);
CREATE INDEX idx_complaints_investigator ON complaints(assigned_investigator_id);
CREATE INDEX idx_complaints_created ON complaints(created_at);
CREATE UNIQUE INDEX idx_complaints_number ON complaints(complaint_number);
