package com.robotech.academy.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.security.MessageDigest;
import java.util.UUID;

/**
 * Session authentication + CSRF protection for the JSON API, replacing the former
 * Spring Security filter chain.
 *
 * <p>Implemented as a JAX-RS {@link PreMatching} request filter so that it runs for
 * every request that can reach the API, including paths that would otherwise be
 * answered with a bare 404. It produces exactly the same responses as the former
 * servlet filter:</p>
 *
 * <ul>
 *   <li>CSRF: a random token is kept in the {@code XSRF-TOKEN} cookie
 *   (non-HttpOnly, readable by the SPA) and re-sent by the client in the
 *   {@code X-XSRF-TOKEN} header on state-changing calls. Only
 *   {@code POST /api/auth/login} is exempt, matching the former config.
 *   The check runs <em>before</em> authentication so a mutating call
 *   without a valid cookie is rejected with 403 even when logged out.
 *   The cookie always mirrors the token of the current session: when the
 *   browser presents a cookie that belongs to a different (lost, expired
 *   or restarted) session, the filter refreshes it instead of letting the
 *   client carry a permanently stale token.</li>
 *   <li>Authentication: any {@code /api/**} call other than
 *   {@code GET /api/courses/**}, {@code GET /api/content},
 *   {@code GET /api/health}, {@code GET /api/agent},
 *   {@code POST /api/assistant},
 *   {@code POST /api/auth/register} and {@code POST /api/auth/login}
 *   must carry a session that contains the student email
 *   ({@link #STUDENT_EMAIL_SESSION_KEY}), otherwise 401.</li>
 *   <li>{@code POST /api/assistant} is a stateless, read-only Q&amp;A helper
 *   offered to anonymous visitors; it still requires the CSRF cookie, which
 *   any public GET the SPA performs first sets.</li>
 *   <li>{@code POST /api/auth/logout} needs the CSRF cookie but not a
 *   session, so anonymous logouts simply return 204.</li>
 * </ul>
 */
@Provider
@PreMatching
@ApplicationScoped
public class SecurityFilter implements ContainerRequestFilter {

    public static final String STUDENT_EMAIL_SESSION_KEY = "com.robotech.academy.STUDENT_EMAIL";
    public static final String XSRF_COOKIE = "XSRF-TOKEN";
    public static final String XSRF_HEADER = "X-XSRF-TOKEN";
    private static final String XSRF_SESSION_KEY = "com.robotech.academy.XSRF";

    @Inject
    ObjectMapper mapper;

    @Context
    HttpServletRequest http;

    @Context
    HttpServletResponse httpResponse;

    @Override
    public void filter(ContainerRequestContext context) {
        String path = http.getRequestURI();

        if (!path.startsWith("/api/") && !"/api".equals(path)) {
            return;
        }

        // Keep the XSRF-TOKEN cookie mirroring this session's token. The SPA
        // always echoes it back, so a cookie that belongs to a *different*
        // session (lost, expired, or from a restarted server) must be
        // refreshed here — otherwise every mutating call 403s until the user
        // clears cookies. Only the browser learns the fresh value, which a
        // cross-origin attacker cannot read (SameSite + non-HttpOnly), so
        // this is safe and self-heals stale jars.
        HttpSession session = http.getSession(true);
        String token = (String) session.getAttribute(XSRF_SESSION_KEY);
        if (token == null) {
            token = UUID.randomUUID().toString().replace("-", "");
            session.setAttribute(XSRF_SESSION_KEY, token);
        }
        String staleCookie = cookieValue(http, XSRF_COOKIE);
        if (staleCookie == null || !staleCookie.equals(token)) {
            httpResponse.addCookie(newCookie(token));
        }

        String method = http.getMethod();
        boolean mutating = "POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method);

        if (mutating && !loginPath(http, path)) {
            String sent = http.getHeader(XSRF_HEADER);
            if (sent == null || !constantTimeEquals(sent, token)) {
                context.abortWith(errorResponse(403, ApiError.of("FORBIDDEN", "Invalid or missing CSRF token.")));
                return;
            }
        }

        boolean publicGet = "GET".equalsIgnoreCase(method)
                && (path.startsWith("/api/courses") || "/api/content".equals(path)
                        || "/api/health".equals(path) || "/api/agent".equals(path));
        boolean publicPost = "POST".equalsIgnoreCase(method)
                && ("/api/auth/register".equals(path) || loginPath(http, path)
                        || "/api/auth/logout".equals(path) || "/api/assistant".equals(path));
        if (!publicGet && !publicPost) {
            String email = (String) session.getAttribute(STUDENT_EMAIL_SESSION_KEY);
            if (email == null) {
                context.abortWith(errorResponse(401, ApiError.of("UNAUTHORIZED", "Authentication required.")));
                return;
            }
        }
    }

    /** Builds the JSON error response the former filter wrote directly. */
    private static Response errorResponse(int status, ApiError body) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }

    private static jakarta.servlet.http.Cookie newCookie(String token) {
        jakarta.servlet.http.Cookie cookie = new jakarta.servlet.http.Cookie(XSRF_COOKIE, token);
        cookie.setPath("/");
        cookie.setHttpOnly(false);
        return cookie;
    }

    /** True for {@code POST /api/auth/login}, the only CSRF-exempt path. */
    private static boolean loginPath(HttpServletRequest req, String path) {
        return "/api/auth/login".equals(path) && "POST".equalsIgnoreCase(req.getMethod());
    }

    /** Value of the first cookie with the given name, or null when absent. */
    private static String cookieValue(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }

    private static boolean constantTimeEquals(String a, String b) {
        byte[] x = a.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] y = b.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return MessageDigest.isEqual(x, y);
    }

    /**
     * Invalidates the session and drops the CSRF cookie. Used by
     * {@link AuthController#logout}; anonymous logouts simply get 204.
     */
    public static void logout(HttpServletRequest http, HttpServletResponse httpResponse) {
        HttpSession session = http.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        Cookie[] cookies = http.getCookies();
        if (cookies == null) {
            return;
        }
        for (Cookie c : cookies) {
            if (XSRF_COOKIE.equals(c.getName())) {
                c.setValue("");
                c.setPath("/");
                c.setMaxAge(0);
                httpResponse.addCookie(c);
            }
        }
    }

    /** The student email stored in the session by the login endpoint. */
    public static String getStudentEmail(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (String) session.getAttribute(STUDENT_EMAIL_SESSION_KEY);
    }
}