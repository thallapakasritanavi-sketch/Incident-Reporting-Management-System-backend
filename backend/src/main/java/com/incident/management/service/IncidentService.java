package com.incident.management.service;

import com.incident.management.dto.IncidentRequest;
import com.incident.management.dto.IncidentUpdateRequest;
import com.incident.management.exception.ResourceNotFoundException;
import com.incident.management.model.Incident;
import com.incident.management.model.IncidentStatus;
import com.incident.management.model.Role;
import com.incident.management.model.User;
import com.incident.management.repository.IncidentRepository;
import com.incident.management.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;

    public IncidentService(IncidentRepository incidentRepository, UserRepository userRepository) {
        this.incidentRepository = incidentRepository;
        this.userRepository = userRepository;
    }

    public Incident createIncident(IncidentRequest request, String reporterEmail) {
        User reporter = findUserByEmail(reporterEmail);
        Instant now = Instant.now();

        Incident incident = new Incident();
        incident.setTitle(request.title().trim());
        incident.setDescription(request.description().trim());
        incident.setPriority(request.priority());
        incident.setStatus(IncidentStatus.OPEN);
        incident.setReporterId(reporter.getId());
        incident.setReporterEmail(reporter.getEmail());
        incident.setCreatedAt(now);
        incident.setUpdatedAt(now);

        return incidentRepository.save(incident);
    }

    public List<Incident> getMyIncidents(String reporterEmail) {
        User reporter = findUserByEmail(reporterEmail);
        return incidentRepository.findByReporterIdOrderByCreatedAtDesc(reporter.getId());
    }

    public List<Incident> getAllIncidents() {
        return incidentRepository.findAllByOrderByCreatedAtDesc();
    }

    public Incident getIncidentById(String id, String requesterEmail) {
        Incident incident = findIncidentById(id);
        User requester = findUserByEmail(requesterEmail);

        if (requester.getRole() == Role.REPORTER && !incident.getReporterId().equals(requester.getId())) {
            throw new AccessDeniedException("Reporters can only view incidents they reported");
        }

        return incident;
    }

    public Incident updateIncident(String id, IncidentUpdateRequest request, String resolverEmail) {
        Incident incident = findIncidentById(id);

        if (request.priority() != null && request.priority().isLowerThan(incident.getPriority())) {
            throw new IllegalArgumentException(
                    "Incident priority cannot be downgraded from " + incident.getPriority() + " to " + request.priority()
            );
        }

        if (request.title() != null) {
            String trimmedTitle = request.title().trim();
            if (trimmedTitle.isEmpty()) {
                throw new IllegalArgumentException("Title cannot be blank");
            }
            incident.setTitle(trimmedTitle);
        }

        if (request.description() != null) {
            String trimmedDesc = request.description().trim();
            if (trimmedDesc.isEmpty()) {
                throw new IllegalArgumentException("Description cannot be blank");
            }
            incident.setDescription(trimmedDesc);
        }

        if (request.priority() != null) {
            incident.setPriority(request.priority());
        }

        if (request.status() != null) {
            incident.setStatus(request.status());
        }

        if (request.resolutionNotes() != null) {
            incident.setResolutionNotes(request.resolutionNotes().trim());
        }

        User resolver = findUserByEmail(resolverEmail);
        incident.setResolverId(resolver.getId());
        incident.setResolverEmail(resolver.getEmail());
        incident.setUpdatedAt(Instant.now());

        return incidentRepository.save(incident);
    }

    private Incident findIncidentById(String id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found with id: " + id));
    }

    private User findUserByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + normalizedEmail));
    }
}
