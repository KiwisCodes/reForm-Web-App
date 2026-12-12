--liquibase formatted sql

--changeset reform:001-initial-schema
CREATE TABLE users (
    id UUID NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    last_modified_date TIMESTAMP(6),
    version BIGINT NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL CHECK (role IN ('FORM_BUILDER', 'FORM_FILLER', 'ADMIN')),
    username VARCHAR(255) NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uc_user_email UNIQUE (email)
);

CREATE INDEX idx_user_email ON users (email);

CREATE TABLE workspaces (
    id UUID NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    last_modified_date TIMESTAMP(6),
    version BIGINT NOT NULL,
    owner_id UUID NOT NULL,
    description VARCHAR(255),
    name VARCHAR(255) NOT NULL,
    CONSTRAINT pk_workspaces PRIMARY KEY (id),
    CONSTRAINT fk_workspaces_owner FOREIGN KEY (owner_id) REFERENCES users (id)
);

CREATE TABLE workspace_members (
    member_id UUID NOT NULL,
    workspace_id UUID NOT NULL,
    CONSTRAINT pk_workspace_members PRIMARY KEY (member_id, workspace_id),
    CONSTRAINT fk_workspace_members_member FOREIGN KEY (member_id) REFERENCES users (id),
    CONSTRAINT fk_workspace_members_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id)
);

CREATE INDEX idx_workspace_member ON workspace_members (workspace_id, member_id);

CREATE TABLE forms (
    id UUID NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    last_modified_date TIMESTAMP(6),
    version BIGINT NOT NULL,
    creator_id UUID,
    workspace_id UUID,
    slug VARCHAR(255),
    status VARCHAR(255) CHECK (status IN ('DRAFT', 'PUBLISHED')),
    title VARCHAR(255),
    blocks JSONB,
    CONSTRAINT pk_forms PRIMARY KEY (id)
);

CREATE INDEX idx_form_slug ON forms (slug);

CREATE TABLE form_ai_agent_profiles (
    id UUID NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    last_modified_date TIMESTAMP(6),
    version BIGINT NOT NULL,
    form_id UUID NOT NULL,
    model_key VARCHAR(50) NOT NULL,
    voice_name VARCHAR(50),
    temperature FLOAT4,
    byok_api_key_encrypted VARCHAR(512),
    system_prompt_template TEXT,
    CONSTRAINT pk_form_ai_agent_profiles PRIMARY KEY (id),
    CONSTRAINT uc_form_ai_profile_form_id UNIQUE (form_id),
    CONSTRAINT fk_form_ai_agent_profiles_form FOREIGN KEY (form_id) REFERENCES forms (id)
);

CREATE INDEX idx_form_ai_profile_form_id ON form_ai_agent_profiles (form_id);

CREATE TABLE submission (
    id UUID NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    last_modified_date TIMESTAMP(6),
    version BIGINT NOT NULL,
    form_id UUID NOT NULL,
    user_agent VARCHAR(255),
    answers JSONB,
    transcript JSONB,
    CONSTRAINT pk_submission PRIMARY KEY (id)
);

--rollback DROP TABLE IF EXISTS submission;
--rollback DROP TABLE IF EXISTS form_ai_agent_profiles;
--rollback DROP TABLE IF EXISTS forms;
--rollback DROP TABLE IF EXISTS workspace_members;
--rollback DROP TABLE IF EXISTS workspaces;
--rollback DROP TABLE IF EXISTS users;
