package com.robotech.academy.web;

import com.robotech.academy.config.AcademyProperties;
import com.robotech.academy.config.ContentConfig;
import com.robotech.academy.domain.InternshipPolicy;
import com.robotech.academy.domain.RndProject;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Live AI assistant endpoint that answers client questions about the academy.
 * It is a public, read-only, rule-based helper grounded entirely on the same
 * catalog + config the rest of the app serves ({@link ContentConfig} and
 * {@link AcademyProperties}), so its answers can never drift from the website.
 * No external LLM key is required; it stays fully deployable with the site.
 */
@Path("/api/assistant")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AssistantController {

    public record ChatRequest(String message) {
    }

    private final ContentConfig.Catalog catalog;
    private final AcademyProperties academy;

    @Inject
    public AssistantController(ContentConfig contentConfig, AcademyProperties academy) {
        this.catalog = contentConfig.catalog();
        this.academy = academy;
    }

    @POST
    public Map<String, Object> chat(ChatRequest req) {
        String q = req == null || req.message() == null
                ? "" : req.message().trim().toLowerCase(Locale.ROOT);
        String answer = answer(q);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("answer", answer);
        out.put("followUps", followUpsFor(q));
        return out;
    }

    /**
     * Rule/keyword matching over the single source of truth. First match wins;
     * an empty question gets the greeting, an unknown question gets the fallback.
     */
    private String answer(String q) {
        if (q.isEmpty() || isGreeting(q)) {
            return greeting();
        }
        if (containsAny(q, "price", "fee", "cost", "charge", "how much", "expensive", "afford")) {
            return fees();
        }
        if (containsAny(q, "pass", "grade", "score", "exam", "mark", "certificate", "cert")) {
            return examInfo();
        }
        if (containsAny(q, "internship", "intern", "job", "paid", "stipend")) {
            return internship();
        }
        if (containsAny(q, "register", "enroll", "sign up", "signup", "join", "start")) {
            return registration();
        }
        if (containsAny(q, "research", "rnd", "r & d", "r&d", "lab", "project", "swarm", "solar", "waste")) {
            return rnd();
        }
        if (containsAny(q, "video", "demo", "watch", "youtube")) {
            return videos();
        }
        if (containsAny(q, "eco", "sustain", "green", "recycl", "sdg", "low cost", "budget", "cheap", "waste", "solar")) {
            return eco();
        }
        if (containsAny(q, "level", "basic", "intermediate", "advanced", "course", "curriculum", "module", "week", "duration")) {
            return levels();
        }
        if (containsAny(q, "contact", "email", "reach", "phone", "talk", "speak")) {
            return contact();
        }
        return fallback();
    }

    private List<String> followUpsFor(String q) {
        if (q.isEmpty()) {
            return List.of("What are the course fees?", "How do I pass the exam?", "Tell me about the internship");
        }
        return List.of("How do I register?", "What is the internship program?", "Contact details");
    }

    private String greeting() {
        return "Hi! I'm the " + academy.name()
                + " assistant. I can tell you about our courses, fees, exams, the R&D lab, "
                + "the internship program, and how to get in touch. What would you like to know?";
    }

    private String fees() {
        String joined = catalog.courses().stream()
                .map(c -> c.title() + " – " + academy.currency() + " " + c.fee())
                .collect(Collectors.joining("; "));
        return "Our one-time fees are: " + joined
                + ". We keep costs low so more students can afford hands-on robotics. "
                + "Pay later is available, so you can enroll first and confirm payment in My Account.";
    }

    private String examInfo() {
        String joined = catalog.courses().stream()
                .map(c -> c.title() + " (" + c.exam().size() + " questions)")
                .collect(Collectors.joining("; "));
        return "Each course ends with a short multiple-choice exam: " + joined
                + ". You need " + academy.passMark() + "% or higher to pass, and your certificate is "
                + "issued immediately after a pass. You can retake the exam if you do not make the mark.";
    }

    private String internship() {
        InternshipPolicy p = catalog.internshipPolicy();
        return "Top performers are invited to a paid R&D internship in our lab. Eligibility: pass at least "
                + "one course with a score of " + p.minScore() + "% or higher. The internship runs for "
                + p.durationWeeks() + " weeks. " + p.stipendNote() + ". You accept it from the Internship page.";
    }

    private String registration() {
        return "To start: open the Register page, create your account, pick a course and a payment method "
                + "(bank transfer, card, or pay later), and agree to the terms. Your enrollment is recorded "
                + "right away. You can confirm payment any time from My Account, then take the final exam "
                + "on the Exam & Certificate page.";
    }

    private String rnd() {
        String projects = catalog.rndProjects().stream()
                .map(RndProject::title)
                .collect(Collectors.joining(", "));
        return "Our in-house R&D lab runs real robotics projects in teams of 3–5 under a mentor. Current "
                + "projects: " + projects + ". Facilities include a robotics workshop, motion-capture area, "
                + "3D printing and PCB fabrication, and a GPU workstation for AI training. Enrolled students "
                + "can request lab access after payment is confirmed.";
    }

    private String videos() {
        String joined = catalog.videos().stream()
                .map(v -> v.title() + " – " + v.description())
                .collect(Collectors.joining("; "));
        return "Preview the robots and labs on the Demo Videos page: " + joined + ".";
    }

    private String eco() {
        return "We design everything eco-friendly and low-cost. Every level includes a Sustainable Design "
                + "module (SDG-12 checklist), and capstones use upcycled/recycled materials. R&D focuses on "
                + "energy-efficient perception, solar charging, and waste-sorting robots. This keeps fees low "
                + "and projects relevant to real sustainability problems.";
    }

    private String levels() {
        String joined = catalog.courses().stream()
                .map(c -> c.title() + " (" + c.level() + "), " + c.description())
                .collect(Collectors.joining(" "));
        return "Three levels build on each other: " + joined + ". Basic needs no prior experience.";
    }

    private String contact() {
        return "Reach us at " + academy.contact() + ". We're happy to answer anything not covered here.";
    }

    private String fallback() {
        return "I can help with course fees, the three levels, exam & certificate details, the R&D lab "
                + "projects, the internship program, eco-friendly modules, demo videos, registration steps, "
                + "and how to contact us. Which of those would you like to know about?";
    }

    private static boolean containsAny(String s, String... words) {
        for (String w : words) {
            if (s.contains(w)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Greeting detection on whole words only. Substring matching would let the
     * greeting branch swallow real questions: "hi" is a substring of
     * "internship", so "tell me about the internship" must not greet.
     */
    private boolean isGreeting(String q) {
        return hasWord(q, "hi", "hello", "hey")
                || containsAny(q, "good morning", "good evening", "good afternoon");
    }

    private static boolean hasWord(String s, String... words) {
        for (String w : words) {
            if (Pattern.compile("\\b" + Pattern.quote(w) + "\\b", Pattern.CASE_INSENSITIVE).matcher(s).find()) {
                return true;
            }
        }
        return false;
    }
}
