package fr.miage.collectivit.usersservice.repository;

import fr.miage.collectivit.usersservice.entity.AdminAuditLog;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminAuditLogRepository extends JpaRepository<AdminAuditLog, Long> {

  List<AdminAuditLog> findByTargetUserIdOrderByCreatedAtDesc(UUID targetUserId);
}
