package com.robotech.academy.domain;

import java.util.List;

/**
 * Static content catalog: courses (with their exam questions), demo videos,
 * R&D projects and the internship policy. Immutable record, so it is safe to
 * expose anywhere and reference from services.
 */
public record Content(List<Course> courses, List<DemoVideo> videos, List<RndProject> rndProjects,
                     InternshipPolicy internshipPolicy) {
}