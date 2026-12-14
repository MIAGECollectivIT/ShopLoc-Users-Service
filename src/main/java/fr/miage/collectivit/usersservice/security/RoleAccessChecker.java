package fr.miage.collectivit.usersservice.security;

import fr.miage.collectivit.usersservice.exception.ForbiddenException;
import fr.miage.collectivit.usersservice.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;

/** Utility helper for enforcing role-based access checks on controller requests. */
public final class RoleAccessChecker {

  private static final String ROLE_ADMIN = "ADMIN";
  private static final String ROLE_MERCHANT = "MERCHANT";
  private static final String ROLE_SERVICE = "SERVICE";
  private static final String ADMIN_RESTRICTED_MSG = "Access restricted to administrators";
  private static final String AUTH_REQUIRED_MSG = "Authentication context is required.";

  private RoleAccessChecker() {}

  /**
   * Ensures the authenticated caller has the {@code ADMIN} role, otherwise throws {@link
   * ForbiddenException}.
   */
  public static void requireAdmin(HttpServletRequest request) {
    if (!isAdmin(request)) {
      throw new ForbiddenException(ADMIN_RESTRICTED_MSG);
    }
  }

  /** Returns {@code true} if the request has the {@code ADMIN} role attribute. */
  public static boolean isAdmin(HttpServletRequest request) {
    if (request == null) {
      return false;
    }
    String role = (String) request.getAttribute(JwtAuthInterceptor.ATTR_USER_ROLE);
    return ROLE_ADMIN.equalsIgnoreCase(role);
  }

  /**
   * Ensures the authenticated caller has either {@code MERCHANT} or {@code ADMIN} role, otherwise
   * throws {@link ForbiddenException}.
   */
  public static void requireMerchantOrAdmin(HttpServletRequest request, String forbiddenMessage) {
    if (request == null) {
      throw new ForbiddenException(forbiddenMessage);
    }
    String role = (String) request.getAttribute(JwtAuthInterceptor.ATTR_USER_ROLE);
    if (!ROLE_MERCHANT.equalsIgnoreCase(role) && !ROLE_ADMIN.equalsIgnoreCase(role)) {
      throw new ForbiddenException(forbiddenMessage);
    }
  }

  /**
   * Ensures the authenticated caller is an {@code ADMIN} or internal {@code SERVICE}, otherwise
   * throws {@link UnauthorizedException} or {@link ForbiddenException}.
   */
  public static void requirePrivileged(HttpServletRequest request, String forbiddenMessage) {
    if (request == null) {
      throw new UnauthorizedException(AUTH_REQUIRED_MSG);
    }
    String role = (String) request.getAttribute(JwtAuthInterceptor.ATTR_USER_ROLE);
    String userId = AuthenticatedCallerResolver.resolveAuthId(null, request);
    if (role == null && userId == null) {
      throw new UnauthorizedException(AUTH_REQUIRED_MSG);
    }
    if (!isPrivilegedRole(role)) {
      throw new ForbiddenException(forbiddenMessage);
    }
  }

  static boolean isPrivilegedRole(String role) {
    return ROLE_ADMIN.equalsIgnoreCase(role) || ROLE_SERVICE.equalsIgnoreCase(role);
  }
}
