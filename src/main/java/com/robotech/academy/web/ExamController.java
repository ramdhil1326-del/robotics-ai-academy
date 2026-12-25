package com.robotech.academy.web;

import com.robotech.academy.dto.ExamPaperDto;
import com.robotech.academy.dto.ExamResultDto;
import com.robotech.academy.dto.ExamSubmission;
import com.robotech.academy.service.ExamService;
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

import java.util.List;

/** Exam endpoints: paper retrieval (answers stripped) and graded submission. */
@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class ExamController {

    @Inject
    ExamService exams;

    @Inject
    StudentService students;

    @GET
    @Path("/me/exam/papers")
    public List<ExamPaperDto> myPapers(@Context HttpServletRequest req) {
        Long studentId = students.requireByEmail(SecurityFilter.getStudentEmail(req)).getId();
        return exams.papersForStudent(studentId);
    }

    @GET
    @Path("/me/exam/{courseId}")
    public ExamPaperDto paper(@Context HttpServletRequest req, @PathParam("courseId") String courseId) {
        Long studentId = students.requireByEmail(SecurityFilter.getStudentEmail(req)).getId();
        return exams.papersForEnrollment(studentId, courseId).get(0);
    }

    @POST
    @Path("/me/exam/{courseId}")
    @Consumes(MediaType.APPLICATION_JSON)
    public ExamResultDto submit(@Context HttpServletRequest req,
                               @PathParam("courseId") String courseId,
                               @Valid ExamSubmission submission) {
        Long studentId = students.requireByEmail(SecurityFilter.getStudentEmail(req)).getId();
        return exams.submit(studentId, courseId, submission.answers());
    }
}
