
# AI Working Journal

## Entry 1 - Requirement Analysis

AI Request:
Understand the insurance claims assessment and
recommend a suitable implementation approach.

Accepted:
- Java 17 and Spring Boot for the backend.
- Angular 20 for the frontend.
- H2 database for local development.
- Layered monolithic architecture.
- REST APIs for synchronous communication.

Reason:
Prioritize core claims functionality and reduce
development complexity within the assessment time.

Trade-off:
Kafka integration is deferred to a future enhancement
for asynchronous claim events and notifications.

## Entry 2 - Project Initialization

AI Request:
Guide me through Spring Boot project creation,
dependency configuration and local execution.

Accepted:
- Spring Web
- Spring Data JPA
- H2 Database
- Validation

Adjustment:
Selected Spring Boot 4.2.0 because the previously
recommended 3.5.x version was not available
in Spring Initializr.

## Entry 3 - Environment Troubleshooting

Issue:
Maven failed because JAVA_HOME was pointing
to an incorrect Java 20 installation path.

AI Recommendation:
Identify the actual Java 17 installation path
and correct the JAVA_HOME environment variable.

Result:
Resolved the issue and successfully started
Spring Boot on port 8080.

## Entry 4 - Health Check API

AI Request:
Generate a basic health-check REST API.

Accepted:
Created HealthController with GET /api/health.

Verification:
- Successfully tested through Chrome.
- Successfully tested through Postman.
- Received HTTP 200 OK.
- Application status returned as UP.


## Entry 5 - Database and Domain Modeling

AI Request:
Design the database entities, relationships
and claim lifecycle statuses.

Accepted:
- User, Claim and ClaimHistory entities.
- Enum-based roles, claim types and statuses.
- BigDecimal for financial amounts.
- Optimistic locking using @Version.
- Currency and market fields for APAC claims.
- Automatic creation and update timestamps.

Design Decision:
Use file-based H2 instead of in-memory H2
to retain claim data after application restarts.

Trade-off:
H2 and automatic schema updates are suitable
for local demonstration. Production would use
a managed database and versioned migrations.

Pending:
Authentication, authorization, claim transition
validation and currency-based liability reporting.

## Entry 6 - Claim Submission APIs

AI Request:
Generate repositories, DTOs, service logic
and REST APIs for insurance claims.

Accepted:
- Spring Data JPA repositories.
- Java records for DTOs.
- Constructor dependency injection.
- Transactional claim and history creation.
- Bean validation for request data.

Issue:
GET /api/claims returned 405 Method Not Allowed.

Resolution:
Used POST /api/claims for claim submission
and GET /api/claims/my for claim retrieval.

Verification:
- Claim ID 1 stored successfully.
- Customer claims retrieved with HTTP 200 OK.
- Individual claim retrieval tested.
- Negative claim amount validation tested.

Temporary Limitation:
Fixed demo claimant identity is used.
Authentication and authorization are pending.

## Entry 7 - Claims Officer Workflow

AI Request:
Implement the complete insurance claim lifecycle,
officer assignment, information requests,
approval, rejection and settlement.

Accepted:
- Separate ClaimWorkflowService.
- PATCH endpoints for claim status changes.
- Business rules for valid status transitions.
- Assigned officer and claim ownership checks.
- Transactional status updates and history records.

Design Decision:
Use action-specific API endpoints instead of
allowing unrestricted status modifications.

Reason:
Each claim operation has different business rules
and validation requirements.

Verification:
- Officer assignment tested.
- Additional information request tested.
- Customer information response tested.
- Claim approval and settlement tested.
- Claim history retrieved successfully.
- Invalid status transition returned HTTP 409.
- Property claim rejection tested.

Limitations:
Demo identities are still used.
Settlement records the decision but does not
initiate a real financial payment.
Authentication and authorization are pending.

## Entry 8 - Management Dashboard

AI Request:
Implement a dashboard for claim status counts,
officer workload and outstanding financial liability.

Accepted:
- Dedicated dashboard controller and service.
- Currency-based financial aggregation.
- Active and completed officer workload counts.
- Read-only database transactions.

Design Decision:
Use claimed amounts for pending claims and approved
amounts for approved but unsettled claims.

Reason:
Provide an estimated view of outstanding exposure
without mixing different currencies.

Trade-off:
In-memory aggregation is sufficient for the small
assessment dataset. Production would use database
aggregation queries and suitable indexes.

Verification:
Verification:
- Dashboard API returned HTTP 200 OK.
- Total claims: 3.
- Outstanding claims: 1.
- Unassigned claims: 1.
- Settled claims: 1.
- Rejected claims: 1.

Limitations:
The exposure calculation is simplified.
Authentication and authorization are pending.

## Entry 9 - Authentication and Authorization

AI Request:
Implement Spring Security with database-backed
authentication and role-based access control.

Accepted:
- BCrypt password encoding.
- HTTP Basic authentication.
- Stateless security configuration.
- Endpoint-level role restrictions.
- Authenticated Principal instead of fixed identities.

Design Decision:
Use HTTP Basic for the local assessment rather
than introducing JWT token management.

Reason:
Reduce implementation complexity while demonstrating
authentication, authorization and ownership checks.

Verification:
Verification:
- Unauthenticated request returned HTTP 401.
- Customer login returned HTTP 200.
- Customer claims retrieval returned HTTP 200.
- Customer accessing officer dashboard returned HTTP 403.
- Officer dashboard access returned HTTP 200.
- Incorrect password returned HTTP 401.

Limitations:
Demo credentials are for local testing only.
Production requires HTTPS, secure credential
management, appropriate CSRF protection and
a production-grade identity solution.

## Entry 10 - Automated Backend Testing

AI Request:
Generate automated tests for claim submission,
claim workflow and business rule validation.

Accepted:
- JUnit 5 for automated testing.
- Mockito for repository dependencies.
- Positive and negative test scenarios.
- Separate in-memory test database.

Design Decision:
Isolate service-level business logic using mocked
repositories to make unit tests fast and repeatable.

Additional Protection:
Use a separate test database to avoid modifying
existing demonstration claims.

Verification:
Verification:
- Executed Maven clean test.
- Total tests executed: 10.
- Failures: 0.
- Errors: 0.
- Skipped: 0.
- BUILD SUCCESS.
- Separate in-memory test database configured.

Limitations:
Full HTTP integration tests, concurrent update
tests and comprehensive security regression
tests remain future improvements.

## Entry 11 - Angular Frontend and Customer Portal

AI Request:
Implement the Angular login page, authenticated
API communication and customer claims portal.

Accepted:
- Angular standalone components.
- Angular HttpClient for REST communication.
- Development proxy for backend integration.
- In-memory authentication credentials.
- Separate authentication and claims services.
- Customer claim submission and tracking UI.

Issue:
PowerShell blocked execution of ng.ps1.

Resolution:
Used ng.cmd without modifying Windows
execution policy settings.

Design Decision:
Use a straightforward component-based UI
to prioritize functional assessment requirements.

Verification:
- Angular application started successfully.
- Customer and officer login verified.

## Entry 12 - Claims Officer Frontend

AI Request:
Implement the officer management dashboard
and frontend claim processing workflow.

Accepted:
- Separate officer component and API service.
- Claim status summary cards.
- Currency-wise financial liability reporting.
- Officer workload reporting.
- Claim search and status filtering.
- Action-specific claim processing forms.
- Claim activity history.

Design Decision:
Display available actions based on claim status
while enforcing business rules and authorization
in the backend.

Verification:
- Officer login successful.
- Officer dashboard loaded successfully.
- Claim assignment completed.
- Additional information requested.
- Customer information submitted.
- Claim approved for INR 60000.
- Claim settlement recorded.
- Claim activity history verified.

Issue:
Browser displayed an HTTP Basic authentication
popup during officer login.

Limitations:
Settlement is simulated and does not initiate
a real financial payment.
Authentication is designed for local demonstration.

## Entry 13 - Final Build and Frontend Testing

AI Request:
Update Angular automated tests to match the
insurance claims application.

Accepted:
- Application initialization test.
- Login page rendering test.
- Empty credentials validation test.
- Logout functionality test.
- Mocked HTTP communication for unit testing.

Verification:
- Angular production build completed successfully.
- Production bundle size: 373.36 kB.
- Backend automated tests: 10 passed.
- Frontend automated tests: 4 passed.

Limitations:
Frontend tests cover basic application behavior.
Comprehensive browser automation and full HTTP
integration testing remain future improvements.