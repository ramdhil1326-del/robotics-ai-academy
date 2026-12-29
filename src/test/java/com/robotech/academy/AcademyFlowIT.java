package com.robotech.academy;

import com.robotech.academy.repository.AuditLogRepository;
import com.robotech.academy.repository.EnrollmentRepository;
import com.robotech.academy.repository.InternshipRepository;
import com.robotech.academy.repository.StudentRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end flow: register -> login -> enroll -> take exam -> claim internship.
 * Runs against a real Quarkus instance on its random/standard port with an
 * in-memory H2 database.
 *
 * <p>Requests go through a tiny cookie jar so they behave like a browser:
 * the session cookie is sent on every call and the {@code XSRF-TOKEN} cookie
 * is echoed in the {@code X-XSRF-TOKEN} header, exactly like the SPA's
 * {@code fetch} wrapper.
 */
@QuarkusTest
class AcademyFlowIT {

    @jakarta.inject.Inject
    StudentRepository students;

    @jakarta.inject.Inject
    EnrollmentRepository enrollments;

    @jakarta.inject.Inject
    InternshipRepository internships;

    @jakarta.inject.Inject
    AuditLogRepository audit;

    private final Map<String, String> cookies = new LinkedHashMap<>();

    @BeforeEach
    void clean() {
        internships.deleteAll();
        enrollments.deleteAll();
        students.deleteAll();
        audit.deleteAll();
        cookies.clear();
    }

    private void absorb(Response response) {
        for (var e : response.getCookies().entrySet()) {
            cookies.put(e.getKey(), e.getValue());
        }
    }

    private io.restassured.specification.RequestSpecification spec() {
        var b = given().contentType("application/json");
        if (!cookies.isEmpty()) {
            b.header("Cookie", cookies.entrySet().stream()
                    .map(e -> e.getKey() + "=" + e.getValue())
                    .collect(Collectors.joining("; ")));
        }
        String csrf = cookies.get("XSRF-TOKEN");
        if (csrf != null) {
            b.header("X-XSRF-TOKEN", URLDecoder.decode(csrf, StandardCharsets.UTF_8));
        }
        return b;
    }

    private Response get(String url) {
        Response response = given().spec(spec()).get(url);
        absorb(response);
        return response;
    }

    private Response post(String url, Object body) {
        Response response = given().spec(spec()).body(body).post(url);
        absorb(response);
        return response;
    }

    @Test
    void registerLoginEnrollExamInternship() {
        String email = "alice@example.com";

        // 0. Prime the CSRF cookie: the token is lazily created and stored in a cookie.
        assertEquals(200, get("/api/courses").getStatusCode());
        assertTrue(cookies.containsKey("XSRF-TOKEN"));

        // 1. Register
        Response reg = post("/api/auth/register",
                Map.of("name", "Test Student", "email", email, "phone", "5550100", "password", "secret123"));
        assertEquals(201, reg.getStatusCode());

        // 2. Login (creates a session cookie)
        Response login = post("/api/auth/login", Map.of("email", email, "password", "secret123"));
        assertEquals(200, login.getStatusCode());
        assertEquals(email, login.jsonPath().getString("email"));

        // 3. Duplicate registration is rejected
        Response dup = post("/api/auth/register",
                Map.of("name", "Test Student", "email", email, "phone", "5550100", "password", "secret123"));
        assertEquals(409, dup.getStatusCode());

        // 4. Enroll in the basic course (pay later -> pending)
        Response enroll = post("/api/me/enrollments",
                Map.of("courseId", "basic-robotics", "payment", "pay later"));
        assertEquals(201, enroll.getStatusCode());
        assertEquals("PENDING_PAYMENT", enroll.jsonPath().getString("status"));

        // 5. Fetch the exam paper (answers must not be included)
        Response paper = get("/api/me/exam/basic-robotics");
        assertEquals(200, paper.getStatusCode());
        assertFalse(paper.asString().contains("answerIndex"));

        // 6. Submit a failing exam (all wrong answers)
        Response result = post("/api/me/exam/basic-robotics", Map.of("answers", List.of(0, 0, 0, 1, 1, 0, 2)));
        assertEquals(200, result.getStatusCode());
        assertFalse(result.jsonPath().getBoolean("passed"));

        // 7. Not eligible for internship yet
        Response eligibility = get("/api/me/internship/eligibility");
        assertEquals(200, eligibility.getStatusCode());
        assertFalse(eligibility.jsonPath().getBoolean("eligible"));

        // 8. Mark paid, then submit a passing exam (correct indices)
        Response paid = post("/api/me/enrollments/basic-robotics/mark-paid", Map.of());
        assertEquals(200, paid.getStatusCode());
        Response pass = post("/api/me/exam/basic-robotics", Map.of("answers", List.of(1, 1, 1, 0, 0, 1, 0)));
        assertEquals(200, pass.getStatusCode());
        assertTrue(pass.jsonPath().getBoolean("passed"));

        // 9. Internship is now eligible, and claiming works
        Response eligibility2 = get("/api/me/internship/eligibility");
        assertEquals(200, eligibility2.getStatusCode());
        assertTrue(eligibility2.jsonPath().getBoolean("eligible"));

        Response claimed = post("/api/me/internship", Map.of());
        assertEquals(200, claimed.getStatusCode());
        assertEquals("Internship", claimed.jsonPath().getString("type"));

        // 10. Duplicate claim is rejected
        assertEquals(409, post("/api/me/internship", Map.of()).getStatusCode());
    }

    @Test
    void loginWithWrongPasswordReturns401() {
        assertEquals(200, get("/api/courses").getStatusCode());
        post("/api/auth/register",
                Map.of("name", "Bob", "email", "bob@example.com", "phone", "5550101", "password", "secret123"));
        Response bad = post("/api/auth/login", Map.of("email", "bob@example.com", "password", "wrongpass"));
        assertEquals(401, bad.getStatusCode());
    }

    @Test
    void unauthenticatedEndpointIs401() {
        assertEquals(401, get("/api/me").getStatusCode());
    }

    @Test
    void agentManifestIsPublicAndGrounded() {
        // No auth required, and the manifest reflects the live academy config
        Response agent = get("/api/agent");
        assertEquals(200, agent.getStatusCode());
        assertEquals(70, agent.jsonPath().getInt("academy.passMark"));
        assertEquals("USD", agent.jsonPath().getString("academy.currency"));
        assertEquals(80, agent.jsonPath().getInt("academy.internshipMinScore"));
        assertEquals(12, agent.jsonPath().getInt("academy.internshipDurationWeeks"));
        assertTrue(agent.jsonPath().getList("api.get.endpoints").size() >= 5);

        // llms.txt is served as a static file
        assertEquals(200, get("/llms.txt").getStatusCode());
    }

    @Test
    void assistantAnswersAreGroundedOnCatalog() {
        // Prime the CSRF cookie, then ask as an anonymous visitor.
        assertEquals(200, get("/api/health").getStatusCode());
        assertTrue(cookies.containsKey("XSRF-TOKEN"));

        Response fees = post("/api/assistant", Map.of("message", "how much are the courses?"));
        assertEquals(200, fees.getStatusCode());
        String feeAnswer = fees.jsonPath().getString("answer");
        assertTrue(feeAnswer.contains("149"), "fee answer must quote the Basic fee");
        assertTrue(feeAnswer.contains("USD"), "fee answer must quote the configured currency");
        assertTrue(fees.jsonPath().getList("followUps").size() > 0, "follow-up chips are returned");

        Response intern = post("/api/assistant", Map.of("message", "tell me about the internship"));
        assertEquals(200, intern.getStatusCode());
        String internAnswer = intern.jsonPath().getString("answer");
        assertTrue(internAnswer.contains("80"), "internship answer must quote the min score");
        assertTrue(internAnswer.contains("12"), "internship answer must quote the duration");

        // A blank message still returns the greeting, not an error.
        Response hi = post("/api/assistant", Map.of("message", "hi"));
        assertEquals(200, hi.getStatusCode());
        assertTrue(hi.jsonPath().getString("answer").toLowerCase().contains("hi"));
    }
}