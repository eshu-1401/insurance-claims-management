
package com.claims.backend.service;

import com.claims.backend.dto.ClaimActionRequest;
import com.claims.backend.dto.ClaimResponse;
import com.claims.backend.model.*;
import com.claims.backend.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ClaimWorkflowServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ClaimHistoryRepository historyRepository;

    @Mock
    private User officer;

    @InjectMocks
    private ClaimWorkflowService workflowService;

    private Claim claim;

    @BeforeEach
    void setUp() {

        User claimant = new User();
        claimant.setName("Test Customer");
        claimant.setRole(Role.CLAIMANT);

        claim = new Claim();
        claim.setClaimant(claimant);
        claim.setClaimType(ClaimType.MOTOR);
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setClaimAmount(new BigDecimal("50000"));
        claim.setCurrency("INR");
        claim.setMarket("India");
    }

    @Test
    void shouldAssignSubmittedClaim() {

        when(officer.getRole())
                .thenReturn(Role.CLAIMS_OFFICER);

        when(userRepository.findByEmail(
                "officer@example.com"))
                .thenReturn(Optional.of(officer));

        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(claim));

        when(claimRepository.saveAndFlush(any(Claim.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ClaimResponse response =
                workflowService.assignClaim(
                        1L, "officer@example.com");

        assertEquals(
                ClaimStatus.UNDER_REVIEW,
                response.status());

        assertSame(officer, claim.getOfficer());

        verify(historyRepository)
                .save(any(ClaimHistory.class));
    }

    @Test
    void shouldRejectSettlementBeforeApproval() {

        claim.setOfficer(officer);
        claim.setStatus(ClaimStatus.UNDER_REVIEW);

        when(officer.getId()).thenReturn(2L);

        when(officer.getRole())
                .thenReturn(Role.CLAIMS_OFFICER);

        when(userRepository.findByEmail(
                "officer@example.com"))
                .thenReturn(Optional.of(officer));

        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(claim));

        ClaimActionRequest request =
                new ClaimActionRequest(
                        "Test settlement", null);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> workflowService.settleClaim(
                                1L,
                                "officer@example.com",
                                request));

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode());

        verify(claimRepository, never())
                .saveAndFlush(any(Claim.class));

        verifyNoInteractions(historyRepository);
    }

    @Test
    void shouldRejectExcessiveApprovedAmount() {

        claim.setOfficer(officer);
        claim.setStatus(ClaimStatus.UNDER_REVIEW);

        when(officer.getId()).thenReturn(2L);

        when(officer.getRole())
                .thenReturn(Role.CLAIMS_OFFICER);

        when(userRepository.findByEmail(
                "officer@example.com"))
                .thenReturn(Optional.of(officer));

        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(claim));

        ClaimActionRequest request =
                new ClaimActionRequest(
                        "Approval test",
                        new BigDecimal("60000"));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> workflowService.approveClaim(
                                1L,
                                "officer@example.com",
                                request));

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verify(claimRepository, never())
                .saveAndFlush(any(Claim.class));

        verifyNoInteractions(historyRepository);
    }

    @Test
    void shouldApproveValidClaimAmount() {

        claim.setOfficer(officer);
        claim.setStatus(ClaimStatus.UNDER_REVIEW);

        when(officer.getId()).thenReturn(2L);

        when(officer.getRole())
                .thenReturn(Role.CLAIMS_OFFICER);

        when(userRepository.findByEmail(
                "officer@example.com"))
                .thenReturn(Optional.of(officer));

        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(claim));

        when(claimRepository.saveAndFlush(any(Claim.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ClaimActionRequest request =
                new ClaimActionRequest(
                        "Claim approved",
                        new BigDecimal("40000"));

        ClaimResponse response =
                workflowService.approveClaim(
                        1L,
                        "officer@example.com",
                        request);

        assertEquals(
                ClaimStatus.APPROVED,
                response.status());

        assertEquals(
                new BigDecimal("40000"),
                response.approvedAmount());

        verify(historyRepository)
                .save(any(ClaimHistory.class));
    }
}
