package com.robotech.academy.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.robotech.academy.config.AcademyProperties;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.LinkedHashMap;
import java.util.Map;

/** Machine-readable API manifest for LLMs & agents. */
@Path("/api/agent")
@Produces(MediaType.APPLICATION_JSON)
public class AgentController {

    private final ObjectMapper mapper;
    private final AcademyProperties academy;

    @Inject
    public AgentController(ObjectMapper mapper, AcademyProperties academy) {
        this.mapper = mapper;
        this.academy = academy;
    }

    @GET
    public JsonNode index() {
        ObjectNode root = mapper.createObjectNode();

        ObjectNode academyMeta = mapper.createObjectNode();
        academyMeta.put("name", academy.name());
        academyMeta.put("currency", academy.currency());
        academyMeta.put("passMark", academy.passMark());
        academyMeta.put("contact", academy.contact());
        academyMeta.put("internshipMinScore", academy.internshipMinScore());
        academyMeta.put("internshipDurationWeeks", academy.internshipDurationWeeks());
        academyMeta.put("internshipStipendNote", academy.internshipStipendNote());
        root.set("academy", academyMeta);

        ObjectNode apiNode = mapper.createObjectNode();

        // GET endpoints
        Map<String, String> getEndpoints = new LinkedHashMap<>();
        getEndpoints.put("/api/courses", "List all courses");
        getEndpoints.put("/api/courses/{id}", "Get a single course");
        getEndpoints.put("/api/content", "Full content catalogue with fees, exam config, internship");
        getEndpoints.put("/api/health", "Health check");
        getEndpoints.put("/api/agent", "This machine-readable manifest (this endpoint)");

        ObjectNode getApi = mapper.createObjectNode();
        getApi.put("method", "GET");
        ArrayNode getArray = mapper.createArrayNode();
        for (Map.Entry<String, String> e : getEndpoints.entrySet()) {
            ObjectNode entry = mapper.createObjectNode();
            entry.put("path", e.getKey());
            entry.put("description", e.getValue());
            getArray.add(entry);
        }
        getApi.set("endpoints", getArray);

        // POST endpoints
        Map<String, String> postEndpoints = new LinkedHashMap<>();
        postEndpoints.put("/api/assistant", "Live AI assistant Q&A (public, stateless): {\"message\": \"...\"} -> {\"answer\": \"...\", \"followUps\": [...] }");
        postEndpoints.put("/api/auth/register", "Register a new student account");
        postEndpoints.put("/api/auth/login", "Login; creates session + CSRF cookie");
        postEndpoints.put("/api/auth/logout", "Logout; invalidates session + CSRF cookie");
        postEndpoints.put("/api/me/enrollments", "Enroll in a course (pay-later or pay-now)");
        postEndpoints.put("/api/me/enrollments/{id}/mark-paid", "Mark enrollment as paid");
        postEndpoints.put("/api/me/exam/{courseId}", "Submit exam answers");

        ObjectNode postApi = mapper.createObjectNode();
        postApi.put("method", "POST");
        ArrayNode postArray = mapper.createArrayNode();
        for (Map.Entry<String, String> e : postEndpoints.entrySet()) {
            ObjectNode entry = mapper.createObjectNode();
            entry.put("path", e.getKey());
            entry.put("description", e.getValue());
            postArray.add(entry);
        }
        postApi.set("endpoints", postArray);

        apiNode.set("get", getApi);
        apiNode.set("post", postApi);
        root.set("api", apiNode);
        return root;
    }
}