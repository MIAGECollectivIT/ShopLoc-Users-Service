package fr.miage.collectivit.usersservice.repository;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.miage.collectivit.usersservice.dto.AdminUserFilterCriteria;
import fr.miage.collectivit.usersservice.entity.User;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

class UserSpecificationsTest {

  @Test
  @SuppressWarnings("unchecked")
  void shouldBuildIsNotNullPredicateWhenRevokedIsTrue() {
    Root<User> root = mock(Root.class);
    CriteriaQuery<?> query = mock(CriteriaQuery.class);
    CriteriaBuilder cb = mock(CriteriaBuilder.class);
    Path<Object> revokedAtPath = mock(Path.class);
    Predicate isNotNullPredicate = mock(Predicate.class);

    when(root.get("revokedAt")).thenReturn(revokedAtPath);
    when(cb.isNotNull(revokedAtPath)).thenReturn(isNotNullPredicate);
    when(cb.and(any(Predicate[].class))).thenReturn(isNotNullPredicate);

    AdminUserFilterCriteria criteria =
        new AdminUserFilterCriteria(null, null, null, true, null, null, null);
    Specification<User> spec = UserSpecifications.withFilters(criteria);
    spec.toPredicate(root, query, cb);

    verify(cb).isNotNull(revokedAtPath);
    verify(cb, never()).isNull(revokedAtPath);
  }

  @Test
  @SuppressWarnings("unchecked")
  void shouldBuildIsNullPredicateWhenRevokedIsFalse() {
    Root<User> root = mock(Root.class);
    CriteriaQuery<?> query = mock(CriteriaQuery.class);
    CriteriaBuilder cb = mock(CriteriaBuilder.class);
    Path<Object> revokedAtPath = mock(Path.class);
    Predicate isNullPredicate = mock(Predicate.class);

    when(root.get("revokedAt")).thenReturn(revokedAtPath);
    when(cb.isNull(revokedAtPath)).thenReturn(isNullPredicate);
    when(cb.and(any(Predicate[].class))).thenReturn(isNullPredicate);

    AdminUserFilterCriteria criteria =
        new AdminUserFilterCriteria(null, null, null, false, null, null, null);
    Specification<User> spec = UserSpecifications.withFilters(criteria);
    spec.toPredicate(root, query, cb);

    verify(cb).isNull(revokedAtPath);
    verify(cb, never()).isNotNull(revokedAtPath);
  }
}
