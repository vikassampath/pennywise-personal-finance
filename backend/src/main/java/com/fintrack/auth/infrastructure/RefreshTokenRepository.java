package com.fintrack.auth.infrastructure;

import com.fintrack.auth.domain.RefreshToken;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from RefreshToken t join fetch t.user where t.tokenHash = :hash")
    Optional<RefreshToken> findForUpdate(@Param("hash") String hash);
    @Modifying @Query("update RefreshToken t set t.revokedAt = CURRENT_TIMESTAMP where t.familyId = :family")
    int revokeFamily(@Param("family") UUID family);
    @Modifying @Query("update RefreshToken t set t.revokedAt = CURRENT_TIMESTAMP where t.user.id = :userId and t.revokedAt is null")
    int revokeAllForUser(@Param("userId") UUID userId);
}
