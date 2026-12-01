package fr.miage.collectivit.usersservice.service.impl;

import static java.util.Locale.ROOT;

import fr.miage.collectivit.usersservice.dto.AdminRevokeUserRequest;
import fr.miage.collectivit.usersservice.dto.AdminUserUpdateRequest;
import fr.miage.collectivit.usersservice.dto.PageResponse;
import fr.miage.collectivit.usersservice.dto.UserResponse;
import fr.miage.collectivit.usersservice.entity.AdminAuditLog;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.entity.UserRole;
import fr.miage.collectivit.usersservice.exception.EmailAlreadyExistsException;
import fr.miage.collectivit.usersservice.exception.ForbiddenException;
import fr.miage.collectivit.usersservice.exception.UserNotFoundException;
import fr.miage.collectivit.usersservice.repository.AdminAuditLogRepository;
import fr.miage.collectivit.usersservice.repository.UserRepository;
import fr.miage.collectivit.usersservice.repository.UserSpecifications;
import fr.miage.collectivit.usersservice.repository.UserStoreRepository;
import fr.miage.collectivit.usersservice.service.AdminUserService;
import fr.miage.collectivit.usersservice.service.UserRoleTransitionService;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@SuppressWarnings({
  "PMD.ExcessiveImports",
  "PMD.GodClass",
  "PMD.TooManyMethods",
  "PMD.AvoidDuplicateLiterals"
})
public class AdminUserServiceImpl implements AdminUserService {

  private final UserRepository userRepository;
  private final UserStoreRepository userStoreRepository;
  private final UserRoleTransitionService userRoleTransitionService;
  private final AdminAuditLogRepository adminAuditLogRepository;

  @Override
  @Transactional(readOnly = true)
  public PageResponse<UserResponse> getUsers(
      String query,
      UserRole role,
      Boolean locked,
      Boolean eligibleForStore,
      Instant from,
      Instant to,
      Pageable pageable) {
    Specification<User> spec =
        UserSpecifications.withFilters(query, role, locked, eligibleForStore, from, to);
    Page<User> page = userRepository.findAll(spec, pageable);
    List<User> users = page.getContent();
    Map<Long, Integer> storeCounts = fetchStoreCounts(users);
    List<UserResponse> responses =
        users.stream()
            .map(u -> UserResponse.fromEntity(u, storeCounts.getOrDefault(u.getId(), 0)))
            .toList();
    return PageResponse.of(
        responses, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
  }

  private Map<Long, Integer> fetchStoreCounts(List<User> users) {
    Map<Long, Integer> counts = new HashMap<>();
    if (users.isEmpty()) {
      return counts;
    }
    List<Long> userIds = users.stream().map(User::getId).toList();
    for (Object[] row : userStoreRepository.countStoresByUserIds(userIds)) {
      if (row != null
          && row.length >= 2
          && row[0] instanceof Number uId
          && row[1] instanceof Number count) {
        counts.put(uId.longValue(), count.intValue());
      }
    }
    return counts;
  }

  @Override
  @Transactional(readOnly = true)
  public UserResponse getUserById(UUID id) {
    User user = findUserOrThrow(id);
    return UserResponse.fromEntity(user);
  }

  @Override
  @Transactional
  @CacheEvict(value = "userProfiles", key = "#id")
  public UserResponse updateUser(UUID id, AdminUserUpdateRequest request) {
    User user = findUserOrThrow(id);
    applyProfileUpdates(user, request);

    User saved = userRepository.save(user);

    if (request.role() != null && request.role() != saved.getRole()) {
      userRoleTransitionService.changeUserRole(saved.getId(), request.role());
      saved = findUserOrThrow(id);
    }

    if (log.isInfoEnabled()) {
      log.info(
          "Admin updated user id={} (publicId={}, role={})",
          saved.getId(),
          saved.getPublicId(),
          saved.getRole());
    }
    return UserResponse.fromEntity(saved);
  }

  private void applyProfileUpdates(User user, AdminUserUpdateRequest request) {
    updateEmailIfChanged(user, request.email());
    updateNamesIfPresent(user, request.firstName(), request.lastName());
  }

  private void updateEmailIfChanged(User user, String email) {
    if (email != null && !email.isBlank()) {
      String newEmail = email.trim().toLowerCase(ROOT);
      if (!newEmail.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
        throw new EmailAlreadyExistsException(newEmail);
      }
      user.setEmail(newEmail);
    }
  }

  private void updateNamesIfPresent(User user, String firstName, String lastName) {
    if (firstName != null && !firstName.isBlank()) {
      user.setFirstName(firstName.trim());
    }
    if (lastName != null && !lastName.isBlank()) {
      user.setLastName(lastName.trim());
    }
  }

  @Override
  @Transactional
  @CacheEvict(value = "userProfiles", key = "#id")
  public UserResponse unlockUser(UUID id) {
    User user = findUserOrThrow(id);
    user.resetLockout();
    User saved = userRepository.save(user);
    if (log.isInfoEnabled()) {
      log.info("Admin unlocked user id={} (publicId={})", saved.getId(), saved.getPublicId());
    }
    return UserResponse.fromEntity(saved);
  }

  @Override
  @Transactional
  @CacheEvict(value = "userProfiles", key = "#id")
  public UserResponse revokeUser(UUID id, AdminRevokeUserRequest request, String actorEmail) {
    User user = findUserOrThrow(id);
    validateRevocable(user);

    boolean force = request != null && Boolean.TRUE.equals(request.force());
    var remainingStores = userStoreRepository.findByUserId(user.getId());
    if (!remainingStores.isEmpty() && !force) {
      throw new IllegalStateException(
          "Ce commerçant possède encore "
              + remainingStores.size()
              + " commerce(s) actif(s). Veuillez les réassigner ou les révoquer avant de révoquer le compte.");
    }

    String reason = resolveRevocationReason(request);
    String actor = resolveActorEmail(actorEmail);

    user.setRevokedAt(Instant.now());
    user.setRevokedBy(actor);
    user.setRevocationReason(reason);
    User saved = userRepository.save(user);

    adminAuditLogRepository.save(
        AdminAuditLog.builder()
            .action("REVOKE_USER")
            .targetUserId(saved.getPublicId())
            .actorEmail(actor)
            .reason(reason)
            .details(request == null ? null : request.storeResolutionSummary())
            .build());

    logRevocation(actor, saved, reason);
    return UserResponse.fromEntity(saved, remainingStores.size());
  }

  @Override
  @Transactional
  @CacheEvict(value = "userProfiles", key = "#id")
  public UserResponse restoreUser(UUID id, String actorEmail) {
    User user = findUserOrThrow(id);
    if (!user.isRevoked()) {
      throw new IllegalStateException("Ce compte utilisateur n'est pas révoqué.");
    }

    String actor = resolveActorEmail(actorEmail);
    String previousReason = user.getRevocationReason();
    user.setRevokedAt(null);
    user.setRevokedBy(null);
    user.setRevocationReason(null);
    User saved = userRepository.save(user);

    adminAuditLogRepository.save(
        AdminAuditLog.builder()
            .action("RESTORE_USER")
            .targetUserId(saved.getPublicId())
            .actorEmail(actor)
            .reason("Annulation de la révocation")
            .details(previousReason)
            .build());

    if (log.isInfoEnabled()) {
      log.info(
          "Admin {} restored user id={} (publicId={})", actor, saved.getId(), saved.getPublicId());
    }
    return UserResponse.fromEntity(saved);
  }

  private void logRevocation(String actor, User saved, String reason) {
    if (log.isInfoEnabled()) {
      log.info(
          "Admin {} revoked user id={} (publicId={}) reason='{}'",
          actor,
          saved.getId(),
          saved.getPublicId(),
          reason);
    }
  }

  private void validateRevocable(User user) {
    if (user.getRole() == UserRole.ADMIN) {
      throw new ForbiddenException("Impossible de révoquer un compte administrateur.");
    }
    if (user.isRevoked()) {
      throw new IllegalStateException("Ce compte utilisateur est déjà révoqué.");
    }
  }

  private String resolveRevocationReason(AdminRevokeUserRequest request) {
    if (request != null && request.reason() != null && !request.reason().isBlank()) {
      return request.reason().trim();
    }
    return "Révocation administrative";
  }

  private String resolveActorEmail(String actorEmail) {
    if (actorEmail != null && !actorEmail.isBlank()) {
      return actorEmail.trim();
    }
    return "ADMIN";
  }

  private User findUserOrThrow(UUID id) {
    if (id == null) {
      throw new UserNotFoundException("User identifier must not be empty");
    }
    return userRepository.findByPublicId(id).orElseThrow(() -> new UserNotFoundException(id));
  }
}
