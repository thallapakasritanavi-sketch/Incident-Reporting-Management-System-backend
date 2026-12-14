package com.incident.management.controller;

import com.incident.management.config.SecurityConfig;
import com.incident.management.model.Incident;
import com.incident.management.model.IncidentStatus;
import com.incident.management.model.Priority;
import com.incident.management.security.CustomUserDetailsService;
import com.incident.management.security.JwtAuthenticationFilter;
import com.incident.management.security.JwtService;
import com.incident.management.service.IncidentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IncidentController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class IncidentControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IncidentService incidentService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Test
    void unauthenticatedAccessReturns401() throws Exception {
        mockMvc.perform(get("/api/incidents/my"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithMockUser(username = "reporter@example.com", roles = "REPORTER")
    void reporterCanCreateAndViewOwnButCannotListAllOrUpdate() throws Exception {
        Incident incident = new Incident();
        incident.setId("inc-10");
        incident.setTitle("Outage");
        incident.setPriority(Priority.HIGH);
        incident.setStatus(IncidentStatus.OPEN);

        when(incidentService.createIncident(any(), eq("reporter@example.com"))).thenReturn(incident);
        when(incidentService.getMyIncidents("reporter@example.com")).thenReturn(List.of(incident));

        mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Outage\",\"description\":\"Service unreachable\",\"priority\":\"HIGH\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("inc-10"));

        mockMvc.perform(get("/api/incidents/my"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("inc-10"));

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/incidents/inc-10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"CRITICAL\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "resolver@example.com", roles = "RESOLVER")
    void resolverCanListAllAndUpdateAndGets400OnDowngrade() throws Exception {
        when(incidentService.getAllIncidents()).thenReturn(List.of());
        when(incidentService.updateIncident(eq("inc-10"), any(), eq("resolver@example.com")))
                .thenThrow(new IllegalArgumentException("Incident priority cannot be downgraded from HIGH to LOW"));

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/incidents/inc-10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"LOW\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Incident priority cannot be downgraded from HIGH to LOW"));

        mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Outage\",\"description\":\"Service unreachable\",\"priority\":\"HIGH\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "other@example.com", roles = "REPORTER")
    void reporterCannotViewAnotherUsersIncident() throws Exception {
        when(incidentService.getIncidentById("inc-10", "other@example.com"))
                .thenThrow(new AccessDeniedException("Reporters can only view incidents they reported"));

        mockMvc.perform(get("/api/incidents/inc-10"))
                .andExpect(status().isForbidden());
    }
}
