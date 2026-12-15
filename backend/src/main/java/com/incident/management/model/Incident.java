package com.incident.management.model;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "incidents")
@Schema(description = "Incident record stored in MongoDB")
public class Incident {

    @Id
    @Schema(description = "Unique incident identifier", example = "675d4a1b2f3c4d5e6f7a8b9c")
    private String id;

    @Schema(description = "Short incident title", example = "Database connection pool exhausted")
    private String title;

    @Schema(description = "Detailed incident description", example = "Production checkout API returns HTTP 500 due to DB connection timeouts.")
    private String description;

    @Schema(description = "Current incident priority (never decreases once set)", example = "HIGH")
    private Priority priority;

    @Schema(description = "Current incident lifecycle status", example = "OPEN")
    private IncidentStatus status;

    @Indexed
    @Schema(description = "ID of the REPORTER user who created the incident", example = "675d49aa2f3c4d5e6f7a8b90")
    private String reporterId;

    @Schema(description = "Email of the REPORTER user who created the incident", example = "reporter@example.com")
    private String reporterEmail;

    @Schema(description = "ID of the RESOLVER user who last updated the incident", example = "675d49bb2f3c4d5e6f7a8b91")
    private String resolverId;

    @Schema(description = "Email of the RESOLVER user who last updated the incident", example = "resolver@example.com")
    private String resolverEmail;

    @Schema(description = "Optional notes added by the resolver", example = "Increased connection pool max size and restarted service.")
    private String resolutionNotes;

    @Schema(description = "Timestamp when the incident was created (UTC)")
    private Instant createdAt;

    @Schema(description = "Timestamp when the incident was last updated (UTC)")
    private Instant updatedAt;

    public Incident() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public String getReporterId() {
        return reporterId;
    }

    public void setReporterId(String reporterId) {
        this.reporterId = reporterId;
    }

    public String getReporterEmail() {
        return reporterEmail;
    }

    public void setReporterEmail(String reporterEmail) {
        this.reporterEmail = reporterEmail;
    }

    public String getResolverId() {
        return resolverId;
    }

    public void setResolverId(String resolverId) {
        this.resolverId = resolverId;
    }

    public String getResolverEmail() {
        return resolverEmail;
    }

    public void setResolverEmail(String resolverEmail) {
        this.resolverEmail = resolverEmail;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
