package com.robotech.academy.web;

import com.robotech.academy.domain.Student;
import com.robotech.academy.dto.LoginRequest;
import com.robotech.academy.dto.RegisterRequest;
import com.robotech.academy.dto.StudentDto;
import com.robotech.academy.service.AuthService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;

/**
 * Register/login/logout endpoints. Credentials are verified against BCrypt
 * hashes; the session is established on the server side by
 * {@link SecurityFilter} (identity is stored as the student email in the
 * HTTP session).
 */
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
public class AuthController {

    @Inject
    AuthService auth;

    /**
     * Not CSRF-exempt in the former app either; anonymous access is allowed.
     */
    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response register(@Valid RegisterRequest request) {
        Student student = auth.register(request);
        return Response.status(Response.Status.CREATED)
                .location(URI.create("/api/auth/register/" + student.getId()))
                .entity(new StudentDto(student.getId(), student.getName(), student.getEmail(), student.getPhone()))
                .build();
    }

    /**
     * Authenticates and creates the session. Not CSRF-protected (login is the
     * only CSRF-exempt path, matching the former security config). The
     * response body is the student DTO, exactly like the former endpoint.
     */
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response login(LoginRequest request, @Context HttpServletRequest http) {
        Student student = auth.authenticate(request.email().trim().toLowerCase(), request.password());
        if (student == null) {
            throw new WebApplicationException(
                    Response.status(Response.Status.UNAUTHORIZED)
                            .type(MediaType.APPLICATION_JSON)
                            .entity(ApiError.of("UNAUTHORIZED", "Invalid email or password."))
                            .build());
        }
        http.getSession().setAttribute(SecurityFilter.STUDENT_EMAIL_SESSION_KEY, student.getEmail());
        return Response.ok(new StudentDto(student.getId(), student.getName(), student.getEmail(), student.getPhone()))
                .build();
    }

    /**
     * Ends the session. CSRF-protected (checked by {@link SecurityFilter}
     * before this resource runs) but not authenticated in the former app, so
     * an anonymous logout simply returns 204.
     */
    @POST
    @Path("/logout")
    public Response logout(@Context HttpServletRequest http, @Context HttpServletResponse httpResponse) {
        SecurityFilter.logout(http, httpResponse);
        return Response.noContent().build();
    }
}
