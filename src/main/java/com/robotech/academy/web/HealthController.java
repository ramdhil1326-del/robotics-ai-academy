package com.robotech.academy.web;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.Map;

/**
 * Liveness probe for the JSON API. The SPA's CSRF self-heal (app.js) refreshes
 * the XSRF-TOKEN cookie against this endpoint, and the {@code SecurityFilter}
 * whitelist assumes it exists, so it must return 200 even when logged out.
 */
@Path("/api/health")
@Produces(MediaType.APPLICATION_JSON)
public class HealthController {

    @GET
    public Map<String, String> health() {
        return Map.of("status", "UP", "app", "robotics-academy");
    }
}
