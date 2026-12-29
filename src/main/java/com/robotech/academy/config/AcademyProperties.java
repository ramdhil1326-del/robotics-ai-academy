package com.robotech.academy.config;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Reads the {@code academy.*} settings from {@code application.properties},
 * which is the single source of truth for academy-wide values: the name,
 * currency, contact, pass mark (consumed by {@link ExamService}) and the
 * internship policy are all read here rather than hard-coded, so the API,
 * the RAG corpus and any deployment override stay consistent.
 */
@ApplicationScoped
public class AcademyProperties {

    @ConfigProperty(name = "academy.name", defaultValue = "RoboTech Academy")
    String academyName;

    @ConfigProperty(name = "academy.currency", defaultValue = "USD")
    String currency;

    @ConfigProperty(name = "academy.pass-mark", defaultValue = "70")
    int passMark;

    @ConfigProperty(name = "academy.contact", defaultValue = "info@yourdomain.com")
    String contact;

    @ConfigProperty(name = "academy.internship.min-score", defaultValue = "80")
    int internshipMinScore;

    @ConfigProperty(name = "academy.internship.duration-weeks", defaultValue = "12")
    int internshipDurationWeeks;

    @ConfigProperty(name = "academy.internship.stipend-note",
            defaultValue = "Stipend details to be confirmed; sustainability-track projects encouraged")
    String internshipStipendNote;

    public int passMark() {
        return passMark;
    }

    public String name() {
        return academyName;
    }

    public String currency() {
        return currency;
    }

    public String contact() {
        return contact;
    }

    public int internshipMinScore() {
        return internshipMinScore;
    }

    public int internshipDurationWeeks() {
        return internshipDurationWeeks;
    }

    public String internshipStipendNote() {
        return internshipStipendNote;
    }
}
