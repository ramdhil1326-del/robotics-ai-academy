package com.robotech.academy.web;

import com.robotech.academy.dto.EnrollmentDto;
import com.robotech.academy.dto.EnrollRequest;
import com.robotech.academy.dto.StudentDto;
import com.robotech.academy.service.CourseService;
import com.robotech.academy.service.EnrollmentService;
import com.robotech.academy.service.StudentService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.net.URI;
import java.util.List;

/**
 * Authenticated endpoints. The current student is derived from the session
 * ({@link SecurityFilter}), so a caller cannot act on someone else's account.
 */
@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class StudentController {

    @Inject
    StudentService students;

    @Inject
    EnrollmentService enrollments;

    @Inject
    CourseService courses;

    @GET
    @Path("/me")
    public StudentDto me(@Context HttpServletRequest req) {
        return students.dtoForEmail(SecurityFilter.getStudentEmail(req));
    }

    @GET
    @Path("/me/enrollments")
    public List<EnrollmentDto> myEnrollments(@Context HttpServletRequest req) {
        Long studentId = students.requireByEmail(SecurityFilter.getStudentEmail(req)).getId();
        return enrollments.listForStudent(studentId);
    }

    @POST
    @Path("/me/enrollments")
    @Consumes(MediaType.APPLICATION_JSON)
    public jakarta.ws.rs.core.Response enroll(@Context HttpServletRequest req, @Valid EnrollRequest request) {
        Long studentId = students.requireByEmail(SecurityFilter.getStudentEmail(req)).getId();
        var created = enrollments.enroll(studentId, request.courseId(), request.payment());
        return jakarta.ws.rs.core.Response.created(URI.create("/api/me/enrollments/" + created.getId()))
                .entity(EnrollmentDto.from(created, courses.require(created.getCourseId()).title()))
                .build();
    }

    @POST
    @Path("/me/enrollments/{courseId}/mark-paid")
    @Consumes(MediaType.APPLICATION_JSON)
    public EnrollmentDto markPaid(@Context HttpServletRequest req, @PathParam("courseId") String courseId) {
        Long studentId = students.requireByEmail(SecurityFilter.getStudentEmail(req)).getId();
        enrollments.markPaid(studentId, courseId);
        return enrollments.listForStudent(studentId).stream()
                .filter(e -> e.courseId().equals(courseId))
                .findFirst()
                .orElseThrow();
    }
}
