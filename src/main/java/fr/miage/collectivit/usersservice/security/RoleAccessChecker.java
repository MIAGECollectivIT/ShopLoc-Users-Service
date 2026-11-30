package fr.miage.collectivit.usersservice.security;

import fr.miage.collectivit.usersservice.exception.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;

/** Utility helper for enforcing role-based access checks on controller requests. */
public final class RoleAccessChecker {

  private static final String ROLE_ADMIN = "ADMIN";
  private static final String ADMIN_RESTRICTED_MSG = "Access restricted to administrators";

  private RoleAccessChecker() {}

  /**
   * Ensures the authenticated caller has the {@code ADMIN} role, otherwise throws {@link
   * ForbiddenException}.
   */
  public static void requireAdmin(HttpServletRequest request) {
    if (request == null) {
      throw new ForbiddenException(ADMIN_RESTRICTED_MSG);
    }
    String role = (String) request.getAttribute(JwtAuthInterceptor.ATTR_USER_ROLE);
    if (!ROLE_ADMIN.equalsIgnoreCase(role)) {
      throw new ForbiddenException(ADMIN_RESTRICTED_MSG);
    }
  }
}
