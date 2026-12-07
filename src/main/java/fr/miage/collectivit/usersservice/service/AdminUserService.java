package fr.miage.collectivit.usersservice.service;

import fr.miage.collectivit.usersservice.dto.AdminRevokeUserRequest;
import fr.miage.collectivit.usersservice.dto.AdminUserFilterCriteria;
import fr.miage.collectivit.usersservice.dto.AdminUserUpdateRequest;
import fr.miage.collectivit.usersservice.dto.PageResponse;
import fr.miage.collectivit.usersservice.dto.UserResponse;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

public interface AdminUserService {

  PageResponse<UserResponse> getUsers(AdminUserFilterCriteria criteria, Pageable pageable);

  UserResponse getUserById(UUID id);

  UserResponse updateUser(UUID id, AdminUserUpdateRequest request);

  UserResponse unlockUser(UUID id);

  UserResponse revokeUser(UUID id, AdminRevokeUserRequest request, String actorEmail);

  UserResponse restoreUser(UUID id, String actorEmail);
}
