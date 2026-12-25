package com.robotech.academy.web;

import com.robotech.academy.domain.Internship;
import com.robotech.academy.dto.CertificateDto;
import com.robotech.academy.dto.InternshipEligibilityDto;
import com.robotech.academy.service.InternshipService;
import com.robotech.academy.service.StudentService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** Internship eligibility and certificate endpoints. */
@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class InternshipController {

    @Inject
    InternshipService internships;

    @Inject
    StudentService students;

    @GET
    @Path("/me/internship/eligibility")
    public InternshipEligibilityDto eligibility(@Context HttpServletRequest req) {
        Long studentId = students.requireByEmail(SecurityFilter.getStudentEmail(req)).getId();
        InternshipService.Eligibility e = internships.check(studentId);
        return new InternshipEligibilityDto(e.eligible(), e.basisCourseId(), e.basisScore(), e.message());
    }

    @POST
    @Path("/me/internship")
    public CertificateDto claim(@Context HttpServletRequest req) {
        Long studentId = students.requireByEmail(SecurityFilter.getStudentEmail(req)).getId();
        Internship internship = internships.claim(studentId);
        return internships.certificate(internship);
    }

    @GET
    @Path("/me/internship")
    public CertificateDto certificate(@Context HttpServletRequest req) {
        Long studentId = students.requireByEmail(SecurityFilter.getStudentEmail(req)).getId();
        return internships.certificate(internships.get(studentId));
    }
}
