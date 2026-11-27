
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
