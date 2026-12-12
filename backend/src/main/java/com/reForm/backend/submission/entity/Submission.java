package com.reForm.backend.submission.entity;

import tools.jackson.databind.JsonNode;
import com.reForm.backend.core.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * SUBMISSION ENTITY (PostgreSQL 'submission' Table)
 * 
 * WHY THIS ENTITY EXISTS:
 * Represents a single completed or in-progress respondent submission for a published form.
 * Serves as the unified persistence model for:
 * 1. Mode 1 (Traditional Form): Structured JSON answers from REST POST /api/v1/submissions/{slug}.
 * 2. Mode 2 / 3 / 4 (Conversational AI Form): Structured answers extracted during live interviews,
 *    PLUS the full chronological user & AI dialogue turns (transcript) for audit review and scoring.
 */
@Entity
@Table(name="submission")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Submission extends BaseEntity {

    @Column(name = "form_id", nullable = false)
    private UUID formId;

    /**
     * Key-value map of validated field answers, e.g. {"fullName": "Jane Doe", "yearsExperience": 5}.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private JsonNode answers;

    /**
     * Complete chronological dialogue turns (user speech + AI speech) captured during AI voice/text interviews.
     * Stored as JSONB array for fast indexing, search, and dashboard audio replay.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private JsonNode transcript;

//    private String submitterIp; // Why do we need this?

    @Column(name = "user_agent")
    private String userAgent;
}
