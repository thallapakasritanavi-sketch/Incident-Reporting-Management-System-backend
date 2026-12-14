package com.incident.management.repository;

import com.incident.management.model.Incident;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IncidentRepository extends MongoRepository<Incident, String> {

    List<Incident> findByReporterIdOrderByCreatedAtDesc(String reporterId);

    List<Incident> findAllByOrderByCreatedAtDesc();
}
