package fr.miage.collectivit.usersservice.repository;

import static java.util.Locale.ROOT;

import fr.miage.collectivit.usersservice.dto.AdminUserFilterCriteria;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.entity.UserRole;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class UserSpecifications {

  private static final String FIELD_LOCKED_UNTIL = "lockedUntil";
  private static final String FIELD_REVOKED_AT = "revokedAt";
  private static final String FIELD_CREATED_AT = "createdAt";

  private UserSpecifications() {}

  public static Specification<User> withFilters(AdminUserFilterCriteria criteria) {
    return (root, criteriaQuery, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (criteria != null) {
        addQueryPredicate(predicates, cb, root, criteria.query());
        addRolePredicate(predicates, cb, root, criteria.role());
        addLockedPredicate(predicates, cb, root, criteria.locked());
        addRevokedPredicate(predicates, cb, root, criteria.revoked());
        addEligibleForStorePredicate(predicates, cb, root, criteria.eligibleForStore());
        addDatePredicates(predicates, cb, root, criteria.from(), criteria.to());
      }
      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }

  public static Specification<User> withFilters(
      String query,
      UserRole role,
      Boolean locked,
      Boolean eligibleForStore,
      Instant from,
      Instant to) {
    return withFilters(
        new AdminUserFilterCriteria(query, role, locked, null, eligibleForStore, from, to));
  }

  private static void addQueryPredicate(
      List<Predicate> predicates, CriteriaBuilder cb, Root<User> root, String query) {
    if (query != null && !query.isBlank()) {
      String escaped =
          query
              .trim()
              .toLowerCase(ROOT)
              .replace("\\", "\\\\")
              .replace("%", "\\%")
              .replace("_", "\\_");
      String pattern = "%" + escaped + "%";
      predicates.add(
          cb.or(
              cb.like(cb.lower(root.get("firstName")), pattern, '\\'),
              cb.like(cb.lower(root.get("lastName")), pattern, '\\'),
              cb.like(cb.lower(root.get("email")), pattern, '\\')));
    }
  }

  private static void addRolePredicate(
      List<Predicate> predicates, CriteriaBuilder cb, Root<User> root, UserRole role) {
    if (role != null) {
      predicates.add(cb.equal(root.get("role"), role));
    }
  }

  private static void addLockedPredicate(
      List<Predicate> predicates, CriteriaBuilder cb, Root<User> root, Boolean locked) {
    if (locked != null) {
      Instant now = Instant.now();
      Path<Instant> lockedUntil = root.get(FIELD_LOCKED_UNTIL);
      if (Boolean.TRUE.equals(locked)) {
        predicates.add(cb.and(cb.isNotNull(lockedUntil), cb.greaterThan(lockedUntil, now)));
      } else {
        predicates.add(cb.or(cb.isNull(lockedUntil), cb.lessThanOrEqualTo(lockedUntil, now)));
      }
    }
  }

  private static void addRevokedPredicate(
      List<Predicate> predicates, CriteriaBuilder cb, Root<User> root, Boolean revoked) {
    if (revoked != null) {
      Path<Instant> revokedAt = root.get(FIELD_REVOKED_AT);
      if (Boolean.TRUE.equals(revoked)) {
        predicates.add(cb.isNotNull(revokedAt));
      } else {
        predicates.add(cb.isNull(revokedAt));
      }
    }
  }

  private static void addEligibleForStorePredicate(
      List<Predicate> predicates, CriteriaBuilder cb, Root<User> root, Boolean eligibleForStore) {
    if (Boolean.TRUE.equals(eligibleForStore)) {
      predicates.add(cb.notEqual(root.get("role"), UserRole.ADMIN));
      Instant now = Instant.now();
      Path<Instant> lockedUntil = root.get(FIELD_LOCKED_UNTIL);
      predicates.add(cb.or(cb.isNull(lockedUntil), cb.lessThanOrEqualTo(lockedUntil, now)));
    }
  }

  private static void addDatePredicates(
      List<Predicate> predicates, CriteriaBuilder cb, Root<User> root, Instant from, Instant to) {
    if (from != null) {
      predicates.add(cb.greaterThanOrEqualTo(root.get(FIELD_CREATED_AT), from));
    }
    if (to != null) {
      predicates.add(cb.lessThanOrEqualTo(root.get(FIELD_CREATED_AT), to));
    }
  }
}
