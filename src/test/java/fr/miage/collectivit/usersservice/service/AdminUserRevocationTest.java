package fr.miage.collectivit.usersservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.miage.collectivit.usersservice.dto.AdminRevokeUserRequest;
import fr.miage.collectivit.usersservice.dto.UserResponse;
import fr.miage.collectivit.usersservice.entity.AdminAuditLog;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.entity.UserRole;
import fr.miage.collectivit.usersservice.entity.UserStore;
import fr.miage.collectivit.usersservice.exception.ForbiddenException;
import fr.miage.collectivit.usersservice.repository.AdminAuditLogRepository;
import fr.miage.collectivit.usersservice.repository.UserRepository;
import fr.miage.collectivit.usersservice.repository.UserStoreRepository;
import fr.miage.collectivit.usersservice.service.impl.AdminUserServiceImpl;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminUserRevocationTest {

  @Mock private UserRepository userRepository;
  @Mock private UserStoreRepository userStoreRepository;
  @Mock private UserRoleTransitionService userRoleTransitionService;
  @Mock private AdminAuditLogRepository adminAuditLogRepository;

  @InjectMocks private AdminUserServiceImpl adminUserService;

  @Test
  void shouldRejectRevokingMerchantWithRemainingStoresUnlessForced() {
    UUID publicId = UUID.randomUUID();
    User merchant =
        User.builder()
            .id(10L)
            .publicId(publicId)
            .email("merchant@shop-loc.fr")
            .passwordHash("hash")
            .firstName("Suzanne")
            .lastName("Morel")
            .birthDate(LocalDate.of(1990, 1, 1))
            .role(UserRole.MERCHANT)
            .build();
    when(userRepository.findByPublicId(publicId)).thenReturn(Optional.of(merchant));
    when(userStoreRepository.findByUserId(10L))
        .thenReturn(List.of(UserStore.builder().userId(10L).storeUid(UUID.randomUUID()).build()));

    AdminRevokeUserRequest request = new AdminRevokeUserRequest("Fermeture", null, false);
    assertThatThrownBy(() -> adminUserService.revokeUser(publicId, request, "admin@shop-loc.fr"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("commerce(s) actif(s)");
  }

  @Test
  void shouldRevokeMerchantAndWriteAuditLogWhenNoStoresRemain() {
    UUID publicId = UUID.randomUUID();
    User merchant =
        User.builder()
            .id(11L)
            .publicId(publicId)
            .email("merchant@shop-loc.fr")
            .passwordHash("hash")
            .firstName("Suzanne")
            .lastName("Morel")
            .birthDate(LocalDate.of(1990, 1, 1))
            .role(UserRole.MERCHANT)
            .build();
    when(userRepository.findByPublicId(publicId)).thenReturn(Optional.of(merchant));
    when(userStoreRepository.findByUserId(11L)).thenReturn(List.of());
    when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

    AdminRevokeUserRequest request =
        new AdminRevokeUserRequest("Fin de partenariat", "Boulangerie -> Marc Lambert", false);
    UserResponse response = adminUserService.revokeUser(publicId, request, "admin@shop-loc.fr");

    assertThat(response.isRevoked()).isTrue();
    assertThat(response.revocationReason()).isEqualTo("Fin de partenariat");

    ArgumentCaptor<AdminAuditLog> auditCaptor = ArgumentCaptor.forClass(AdminAuditLog.class);
    verify(adminAuditLogRepository).save(auditCaptor.capture());
    assertThat(auditCaptor.getValue().getAction()).isEqualTo("REVOKE_USER");
    assertThat(auditCaptor.getValue().getTargetUserId()).isEqualTo(publicId);
    assertThat(auditCaptor.getValue().getActorEmail()).isEqualTo("admin@shop-loc.fr");
    assertThat(auditCaptor.getValue().getDetails()).isEqualTo("Boulangerie -> Marc Lambert");
  }

  @Test
  void shouldForbidRevokingAdminAccount() {
    UUID publicId = UUID.randomUUID();
    User admin =
        User.builder()
            .id(1L)
            .publicId(publicId)
            .email("admin@shop-loc.fr")
            .passwordHash("hash")
            .firstName("Marius")
            .lastName("Vasseur")
            .birthDate(LocalDate.of(1990, 1, 1))
            .role(UserRole.ADMIN)
            .build();
    when(userRepository.findByPublicId(publicId)).thenReturn(Optional.of(admin));

    AdminRevokeUserRequest request = new AdminRevokeUserRequest("Test", null, false);
    assertThatThrownBy(() -> adminUserService.revokeUser(publicId, request, "admin@shop-loc.fr"))
        .isInstanceOf(ForbiddenException.class);
  }

  @Test
  void shouldRestoreRevokedUserAndWriteAuditLog() {
    UUID publicId = UUID.randomUUID();
    User revokedUser =
        User.builder()
            .id(12L)
            .publicId(publicId)
            .email("suzanne.morel@shop-loc.fr")
            .passwordHash("hash")
            .firstName("Suzanne")
            .lastName("Morel")
            .birthDate(LocalDate.of(1990, 1, 1))
            .role(UserRole.MERCHANT)
            .revokedAt(java.time.Instant.now())
            .revokedBy("admin@shop-loc.fr")
            .revocationReason("Fin de partenariat")
            .build();
    when(userRepository.findByPublicId(publicId)).thenReturn(Optional.of(revokedUser));
    when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

    UserResponse response = adminUserService.restoreUser(publicId, "admin@shop-loc.fr");

    assertThat(response.isRevoked()).isFalse();
    assertThat(response.revokedAt()).isNull();
    assertThat(response.revocationReason()).isNull();

    ArgumentCaptor<AdminAuditLog> auditCaptor = ArgumentCaptor.forClass(AdminAuditLog.class);
    verify(adminAuditLogRepository).save(auditCaptor.capture());
    assertThat(auditCaptor.getValue().getAction()).isEqualTo("RESTORE_USER");
    assertThat(auditCaptor.getValue().getTargetUserId()).isEqualTo(publicId);
    assertThat(auditCaptor.getValue().getDetails()).isEqualTo("Fin de partenariat");
  }
}
