package com.robotech.academy.web;

import com.robotech.academy.config.AcademyProperties;
import com.robotech.academy.config.ContentConfig;
import com.robotech.academy.dto.CourseDto;
import com.robotech.academy.service.CourseService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/** Public, read-only content endpoints. */
@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class ContentController {

    public record VideoDto(String title, String description, String youtubeId) {
    }

    public record InternshipDto(int minScore, int durationWeeks, String stipendNote) {
    }

    public record ContentDto(String academyName, String currency, int passMark, String contact,
                            List<CourseDto> courses, List<VideoDto> videos,
                            List<com.robotech.academy.domain.RndProject> rndProjects, InternshipDto internship) {
    }

    private final CourseService courses;
    private final ContentConfig.Catalog catalog;
    private final AcademyProperties academy;

    @Inject
    public ContentController(CourseService courses, ContentConfig contentConfig, AcademyProperties academy) {
        this.courses = courses;
        this.catalog = contentConfig.catalog();
        this.academy = academy;
    }

    @GET
    @Path("/courses")
    public List<CourseDto> courses() {
        return catalog.courses().stream().map(this::toCourseDto).toList();
    }

    @GET
    @Path("/courses/{id}")
    public CourseDto course(@PathParam("id") String id) {
        return toCourseDto(courses.require(id));
    }

    @GET
    @Path("/content")
    public ContentDto content() {
        var content = catalog;
        return new ContentDto(
                academy.name(),
                academy.currency(),
                academy.passMark(),
                academy.contact(),
                content.courses().stream().map(this::toCourseDto).toList(),
                content.videos().stream()
                        .map(v -> new VideoDto(v.title(), v.description(), v.youtubeId()))
                        .toList(),
                content.rndProjects(),
                new InternshipDto(
                        content.internshipPolicy().minScore(),
                        content.internshipPolicy().durationWeeks(),
                        content.internshipPolicy().stipendNote())
        );
    }

    private CourseDto toCourseDto(com.robotech.academy.domain.Course c) {
        return new CourseDto(c.id(), c.title(), c.level(), c.fee(), c.description(), c.modules());
    }
}
