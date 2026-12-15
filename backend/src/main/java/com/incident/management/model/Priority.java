package com.incident.management.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Incident priority level. Once set, priority can only stay the same or increase (LOW < MEDIUM < HIGH < CRITICAL).")
public enum Priority {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    private final int level;

    Priority(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    public boolean isLowerThan(Priority other) {
        return other != null && this.level < other.level;
    }
}
