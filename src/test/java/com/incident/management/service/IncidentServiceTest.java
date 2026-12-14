package com.incident.management.service;

import com.incident.management.dto.IncidentRequest;
import com.incident.management.dto.IncidentUpdateRequest;
import com.incident.management.exception.ResourceNotFoundException;
import com.incident.management.model.Incident;
import com.incident.management.model.IncidentStatus;
import com.incident.management.model.Priority;
import com.incident.management.model.Role;
import com.incident.management.model.User;
import com.incident.management.repository.IncidentRepository;
import com.incident.management.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private IncidentService incidentService;

    private User reporter;
    private User otherReporter;
    private User resolver;

    @BeforeEach
    void setUp() {
        reporter = new User("Alice", "reporter@example.com", "hashed", Role.REPORTER);
        reporter.setId("rep-1");

        otherReporter = new User("Eve", "other@example.com", "hashed", Role.REPORTER);
        otherReporter.setId("rep-2");

        resolver = new User("Bob", "resolver@example.com", "hashed", Role.RESOLVER);
        resolver.setId("res-1");
    }

    @Test
    void createIncidentSetsOpenStatusAndReporterMetadata() {
        when(userRepository.findByEmail("reporter@example.com")).thenReturn(Optional.of(reporter));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident created = incidentService.createIncident(
                new IncidentRequest("API Latency", "Endpoint takes 12s to respond", Priority.MEDIUM),
                "reporter@example.com"
        );

        assertEquals(IncidentStatus.OPEN, created.getStatus());
        assertEquals(Priority.MEDIUM, created.getPriority());
        assertEquals("rep-1", created.getReporterId());
        assertEquals("reporter@example.com", created.getReporterEmail());
    }

    @Test
    void updateIncidentAllowsPriorityEscalationAndSamePriority() {
        Incident existing = new Incident();
        existing.setId("inc-1");
        existing.setPriority(Priority.LOW);
        existing.setStatus(IncidentStatus.OPEN);

        when(incidentRepository.findById("inc-1")).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("resolver@example.com")).thenReturn(Optional.of(resolver));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));

        Incident escalated = incidentService.updateIncident(
                "inc-1",
                new IncidentUpdateRequest(null, null, Priority.MEDIUM, IncidentStatus.IN_PROGRESS, "Investigating"),
                "resolver@example.com"
        );
        assertEquals(Priority.MEDIUM, escalated.getPriority());
        assertEquals(IncidentStatus.IN_PROGRESS, escalated.getStatus());

        Incident same = incidentService.updateIncident(
                "inc-1",
                new IncidentUpdateRequest(null, null, Priority.MEDIUM, IncidentStatus.RESOLVED, "Fixed"),
                "resolver@example.com"
        );
        assertEquals(Priority.MEDIUM, same.getPriority());
        assertEquals(IncidentStatus.RESOLVED, same.getStatus());
    }

    @Test
    void updateIncidentRejectsPriorityDowngrade() {
        Incident existing = new Incident();
        existing.setId("inc-2");
        existing.setPriority(Priority.CRITICAL);
        existing.setStatus(IncidentStatus.IN_PROGRESS);

        when(incidentRepository.findById("inc-2")).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> incidentService.updateIncident(
                        "inc-2",
                        new IncidentUpdateRequest(null, null, Priority.HIGH, null, null),
                        "resolver@example.com"
                )
        );

        assertTrue(ex.getMessage().contains("CRITICAL"));
        assertTrue(ex.getMessage().contains("HIGH"));
        verify(incidentRepository, never()).save(any());
    }

    @Test
    void getIncidentByIdEnforcesOwnershipForReporterAndAllowsResolver() {
        Incident existing = new Incident();
        existing.setId("inc-3");
        existing.setReporterId("rep-1");

        when(incidentRepository.findById("inc-3")).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("reporter@example.com")).thenReturn(Optional.of(reporter));
        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(otherReporter));
        when(userRepository.findByEmail("resolver@example.com")).thenReturn(Optional.of(resolver));

        assertSame(existing, incidentService.getIncidentById("inc-3", "reporter@example.com"));
        assertSame(existing, incidentService.getIncidentById("inc-3", "resolver@example.com"));
        assertThrows(AccessDeniedException.class,
                () -> incidentService.getIncidentById("inc-3", "other@example.com"));
    }

    @Test
    void getIncidentByIdThrowsWhenMissing() {
        when(incidentRepository.findById("missing")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> incidentService.getIncidentById("missing", "resolver@example.com"));
    }
}
