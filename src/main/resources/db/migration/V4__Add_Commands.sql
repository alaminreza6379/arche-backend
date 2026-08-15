CREATE TABLE commands (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    device_id UUID REFERENCES devices(id),
    input TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,
    execution_plan TEXT,
    result TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_commands_user_id ON commands(user_id);
