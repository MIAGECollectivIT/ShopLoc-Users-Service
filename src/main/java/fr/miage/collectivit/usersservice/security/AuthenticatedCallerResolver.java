package fr.miage.collectivit.usersservice.security;

import fr.miage.collectivit.usersservice.exception.ForbiddenException;
import fr.miage.collectivit.usersservice.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

/** Resolves authenticated caller identity attributes and enforces self-or-privileged access. */
public final class AuthenticatedCallerResolver {

  private static final String AUTH_REQUIRED_MSG = "Authentication context is required.";
  private static final String SELF_OR_ADMIN_DENIED_MSG =
      "Access denied: you are not authorized to access or modify this user's resources.";

  private AuthenticatedCallerResolver() {}

  /**
   * Ensures the caller is privileged ({@code ADMIN}/{@code SERVICE}) or matches {@code
   * targetUserId}.
   */
  public static void requireSelfOrPrivileged(UUID targetUserId, HttpServletRequest request) {
    if (targetUserId == null) {
      throw new UnauthorizedException(AUTH_REQUIRED_MSG);
    }
    CallerContext caller = requireAuthenticatedContext(request);
    if (!RoleAccessChecker.isPrivilegedRole(caller.role())
        && !isTargetUser(targetUserId, caller.userId())) {
      throw new ForbiddenException(SELF_OR_ADMIN_DENIED_MSG);
    }
  }

  private static CallerContext requireAuthenticatedContext(HttpServletRequest request) {
    if (request == null) {
      throw new UnauthorizedException(AUTH_REQUIRED_MSG);
    }
    String role = (String) request.getAttribute(JwtAuthInterceptor.ATTR_USER_ROLE);
    String authUserId = resolveAuthId(null, request);
    if (role == null && authUserId == null) {
      throw new UnauthorizedException(AUTH_REQUIRED_MSG);
    }
    return new CallerContext(role, authUserId);
  }

  private record CallerContext(String role, String userId) {}

  /** Resolves the authenticated user's public UUID from the request attribute. */
  public static UUID requireUserPublicId(HttpServletRequest request) {
    if (request == null) {
      throw new UnauthorizedException(AUTH_REQUIRED_MSG);
    }
    Object attr = request.getAttribute(JwtAuthInterceptor.ATTR_USER_ID);
    if (attr == null || attr.toString().isBlank()) {
      throw new UnauthorizedException("Authentification requise.");
    }
    try {
      return UUID.fromString(attr.toString().trim());
    } catch (IllegalArgumentException ex) {
      UnauthorizedException unauthorized =
          new UnauthorizedException("Identifiant utilisateur invalide.");
      unauthorized.initCause(ex);
      throw unauthorized;
    }
  }

  /** Resolves the authenticated user ID from JWT request attribute or fallback header. */
  public static String resolveAuthId(String headerId, HttpServletRequest servletRequest) {
    if (servletRequest != null) {
      String jwtUserId = (String) servletRequest.getAttribute(JwtAuthInterceptor.ATTR_USER_ID);
      return (jwtUserId != null && !jwtUserId.isBlank()) ? jwtUserId : null;
    }
    return (headerId != null && !headerId.isBlank()) ? headerId : null;
  }

  /** Resolves the authenticated user email from JWT request attribute or fallback header. */
  public static String resolveAuthEmail(String headerEmail, HttpServletRequest servletRequest) {
    if (servletRequest != null) {
      String jwtEmail = (String) servletRequest.getAttribute(JwtAuthInterceptor.ATTR_USER_EMAIL);
      return (jwtEmail != null && !jwtEmail.isBlank()) ? jwtEmail : null;
    }
    return (headerEmail != null && !headerEmail.isBlank()) ? headerEmail : null;
  }

  private static boolean isTargetUser(UUID targetUserId, String authUserId) {
    if (authUserId == null || authUserId.isBlank()) {
      return false;
    }
    try {
      return UUID.fromString(authUserId.trim()).equals(targetUserId);
    } catch (IllegalArgumentException ignored) {
      return false;
    }
  }
}
