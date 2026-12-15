package com.incident.management.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User role in the Incident Reporting Management System")
public enum Role {
    REPORTER,
    RESOLVER
}
