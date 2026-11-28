
package com.claims.backend.repository;

import com.claims.backend.model.Claim;
import com.claims.backend.model.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByClaimantId(Long claimantId);

    List<Claim> findByOfficerId(Long officerId);

    List<Claim> findByStatus(ClaimStatus status);
}
