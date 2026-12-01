package fr.miage.collectivit.usersservice.service;

import fr.miage.collectivit.usersservice.dto.AdminRevokeUserRequest;
import fr.miage.collectivit.usersservice.dto.AdminUserUpdateRequest;
import fr.miage.collectivit.usersservice.dto.PageResponse;
import fr.miage.collectivit.usersservice.dto.UserResponse;
import fr.miage.collectivit.usersservice.entity.UserRole;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

public interface AdminUserService {

  PageResponse<UserResponse> getUsers(
      String query,
      UserRole role,
      Boolean locked,
      Boolean eligibleForStore,
      Instant from,
      Instant to,
      Pageable pageable);

  UserResponse getUserById(UUID id);

  UserResponse updateUser(UUID id, AdminUserUpdateRequest request);

  UserResponse unlockUser(UUID id);

  UserResponse revokeUser(UUID id, AdminRevokeUserRequest request, String actorEmail);

  UserResponse restoreUser(UUID id, String actorEmail);
}
