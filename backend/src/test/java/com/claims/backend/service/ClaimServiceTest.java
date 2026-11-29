
package com.claims.backend.service;

import com.claims.backend.dto.ClaimRequest;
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
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ClaimHistoryRepository historyRepository;

    @InjectMocks
    private ClaimService claimService;

    private User claimant;
    private ClaimRequest request;

    @BeforeEach
    void setUp() {

        claimant = new User();
        claimant.setName("Test Customer");
        claimant.setEmail("test@example.com");
        claimant.setRole(Role.CLAIMANT);

        request = new ClaimRequest(
                "POL-TEST-001",
                ClaimType.MOTOR,
                "Vehicle accident",
                LocalDate.now().minusDays(1),
                new BigDecimal("50000"),
                "INR",
                "India"
        );
    }

    @Test
    void shouldSubmitClaimSuccessfully() {

        when(userRepository.findByEmail(
                "test@example.com"))
                .thenReturn(Optional.of(claimant));

        when(claimRepository.save(any(Claim.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ClaimResponse response =
                claimService.submitClaim(
                        request, "test@example.com");

        assertEquals(
                ClaimStatus.SUBMITTED,
                response.status());

        assertEquals(
                new BigDecimal("50000"),
                response.claimAmount());

        assertEquals(
                "Test Customer",
                response.claimantName());

        verify(claimRepository)
                .save(any(Claim.class));

        verify(historyRepository)
                .save(any(ClaimHistory.class));
    }

    @Test
    void shouldRejectUnknownClaimant() {

        when(userRepository.findByEmail(
                "unknown@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> claimService.submitClaim(
                                request,
                                "unknown@example.com"));

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode());

        verifyNoInteractions(
                claimRepository,
                historyRepository);
    }

    @Test
    void shouldRejectOfficerSubmittingClaim() {

        claimant.setRole(Role.CLAIMS_OFFICER);

        when(userRepository.findByEmail(
                "test@example.com"))
                .thenReturn(Optional.of(claimant));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> claimService.submitClaim(
                                request,
                                "test@example.com"));

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode());

        verifyNoInteractions(
                claimRepository,
                historyRepository);
    }

    @Test
    void shouldRejectInvalidCurrency() {

        ClaimRequest invalidRequest =
                new ClaimRequest(
                        "POL-TEST-002",
                        ClaimType.MOTOR,
                        "Test accident",
                        LocalDate.now().minusDays(1),
                        new BigDecimal("50000"),
                        "ZZZ",
                        "India");

        when(userRepository.findByEmail(
                "test@example.com"))
                .thenReturn(Optional.of(claimant));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> claimService.submitClaim(
                                invalidRequest,
                                "test@example.com"));

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verifyNoInteractions(
                claimRepository,
                historyRepository);
    }

    @Test
    void shouldReturnNotFoundForMissingClaim() {

        when(claimRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> claimService.getClaimById(
                                999L,
                                "test@example.com"));

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode());
    }
}
