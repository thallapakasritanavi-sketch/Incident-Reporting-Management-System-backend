package com.incident.management.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Lifecycle status of an incident")
public enum IncidentStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}
