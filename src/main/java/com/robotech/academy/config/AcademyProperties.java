package com.robotech.academy.config;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Reads the {@code academy.*} settings from {@code application.properties}.
 * Only the pass mark is consumed by the application today (by {@link ExamService});
 * the remaining keys are kept for configuration parity with the former Spring Boot app.
 */
@ApplicationScoped
public class AcademyProperties {

    public static final String PASS_MARK_KEY = "academy.pass-mark";

    @ConfigProperty(name = PASS_MARK_KEY, defaultValue = "70")
    int passMark;

    public int passMark() {
        return passMark;
    }

    public String name() {
        return config("academy.name", "RoboTech Academy");
    }

    public String currency() {
        return config("academy.currency", "USD");
    }

    public String contact() {
        return config("academy.contact", "info@yourdomain.com");
    }

    private String config(String key, String defaultValue) {
        return org.eclipse.microprofile.config.ConfigProvider.getConfig()
                .getOptionalValue(key, String.class)
                .orElse(defaultValue);
    }
}
