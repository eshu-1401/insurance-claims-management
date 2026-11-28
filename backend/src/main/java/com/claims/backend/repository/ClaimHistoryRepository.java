
package com.claims.backend.repository;

import com.claims.backend.model.ClaimHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimHistoryRepository
        extends JpaRepository<ClaimHistory, Long> {

    List<ClaimHistory> findByClaimIdOrderByChangedAtAsc(Long claimId);
}
