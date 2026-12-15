package com.incident.management.controller;

import com.incident.management.dto.IncidentRequest;
import com.incident.management.dto.IncidentUpdateRequest;
import com.incident.management.exception.GlobalExceptionHandler.ApiError;
import com.incident.management.model.Incident;
import com.incident.management.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Incidents", description = "Incident creation, retrieval, and resolution endpoints protected by JWT and role checks")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('REPORTER')")
    @Operation(
            summary = "Create an incident (REPORTER)",
            description = "Allows an authenticated REPORTER to submit a new incident. Initial status is OPEN."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Incident created",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Incident.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - REPORTER role required",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            )
    })
    public ResponseEntity<Incident> createIncident(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "New incident details",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"title\":\"Payment gateway timeout\",\"description\":\"Checkout requests fail with 504 errors.\",\"priority\":\"MEDIUM\"}")
                    )
            )
            @Valid @RequestBody IncidentRequest request,
            Authentication authentication
    ) {
        Incident created = incidentService.createIncident(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('REPORTER')")
    @Operation(
            summary = "Get my reported incidents (REPORTER)",
            description = "Returns incidents created by the currently authenticated REPORTER, newest first."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "List of reporter's incidents",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Incident.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - REPORTER role required",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            )
    })
    public ResponseEntity<List<Incident>> getMyIncidents(Authentication authentication) {
        return ResponseEntity.ok(incidentService.getMyIncidents(authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasRole('RESOLVER')")
    @Operation(
            summary = "List all incidents (RESOLVER)",
            description = "Returns all incidents stored in MongoDB, newest first."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "List of all incidents",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Incident.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - RESOLVER role required",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            )
    })
    public ResponseEntity<List<Incident>> getAllIncidents() {
        return ResponseEntity.ok(incidentService.getAllIncidents());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('REPORTER', 'RESOLVER')")
    @Operation(
            summary = "Get incident by ID (Authorized roles)",
            description = "RESOLVER can view any incident; REPORTER can view only incidents they created."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Incident found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Incident.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - Reporter attempting to view another user's incident",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Incident not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            )
    })
    public ResponseEntity<Incident> getIncidentById(
            @Parameter(description = "Incident MongoDB ID", required = true)
            @PathVariable String id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(incidentService.getIncidentById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RESOLVER')")
    @Operation(
            summary = "Update an incident (RESOLVER)",
            description = "Updates incident status, priority, notes, or details. Enforces the rule that priority can never decrease."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Incident updated",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Incident.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error or priority downgrade attempt rejected",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class),
                            examples = @ExampleObject(value = "{\"timestamp\":\"2026-12-14T15:30:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Incident priority cannot be downgraded from HIGH to LOW\"}")
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Missing or invalid JWT",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - RESOLVER role required",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Incident not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))
            )
    })
    public ResponseEntity<Incident> updateIncident(
            @Parameter(description = "Incident MongoDB ID", required = true)
            @PathVariable String id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Fields to update (priority must not be lower than existing priority)",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = {
                                    @ExampleObject(name = "Escalate and Start", value = "{\"priority\":\"HIGH\",\"status\":\"IN_PROGRESS\",\"resolutionNotes\":\"Investigating upstream timeout\"}"),
                                    @ExampleObject(name = "Resolve Incident", value = "{\"status\":\"RESOLVED\",\"resolutionNotes\":\"Connection pool limit adjusted and verified\"}")
                            }
                    )
            )
            @Valid @RequestBody IncidentUpdateRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(incidentService.updateIncident(id, request, authentication.getName()));
    }
}
