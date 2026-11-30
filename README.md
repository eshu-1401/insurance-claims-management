
# Insurance Claims Management System

## Project Overview

A full-stack insurance claims management application
that enables customers to submit and track insurance
claims and claims officers to manage the complete
claim processing lifecycle.

The application demonstrates role-based access,
business rule validation, claim history tracking,
officer workload monitoring and multi-currency
financial liability reporting.

## Technology Stack

### Backend
- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- Hibernate
- H2 Database
- Maven
- JUnit 5
- Mockito

### Frontend
- Angular 20
- TypeScript
- HTML5
- CSS3
- Angular HttpClient
- RxJS
- Jasmine
- Karma

### Development Tools
- IntelliJ IDEA
- Visual Studio Code
- Postman
- Git
- GitHub

## Application Architecture

Angular Frontend
    |
REST API / Development Proxy
    |
Spring Security
    |
REST Controllers
    |
Service Layer
    |
JPA Repository Layer
    |
H2 Database

The application follows a layered architecture
with separate controllers, services, repositories,
entities and DTOs.

## Features

### Customer Portal

- Secure login
- Submit motor and property insurance claims
- View submitted claims
- Track claim status
- View approved amounts
- Provide additional information
- View claim activity history

### Claims Officer Portal

- Secure role-based login
- View all insurance claims
- Search and filter claims
- Assign claims to self
- Request additional information
- Approve or reject claims
- Record claim settlements
- View claim activity history
- Monitor officer workload
- Monitor outstanding financial liability
- View settlement totals by currency

## Claim Lifecycle

SUBMITTED -> UNDER_REVIEW

UNDER_REVIEW -> INFO_REQUIRED
INFO_REQUIRED -> UNDER_REVIEW

UNDER_REVIEW -> APPROVED
UNDER_REVIEW -> REJECTED

APPROVED -> SETTLED

Invalid status transitions are prevented
by the backend business rules.

## Business Rules

- Claim amounts must be positive.
- Incident dates cannot be in the future.
- Customers can access their own claims.
- Only claims officers can perform officer actions.
- Claim processing requires officer assignment.
- Approved amounts cannot exceed claimed amounts.
- Claims must be approved before settlement.
- Rejected and settled claims are closed.
- Claim status changes are recorded in history.

## Financial Liability Calculation

Outstanding liability is calculated separately
for each currency.

- Submitted claims: claimed amount
- Under-review claims: claimed amount
- Information-required claims: claimed amount
- Approved claims: approved amount
- Rejected claims: zero
- Settled claims: zero

This is a simplified estimate of outstanding
financial exposure, not a formal accounting reserve.

## Prerequisites

- Java JDK 17
- Node.js compatible with Angular 20
- npm
- Git
- Chrome for frontend testing

## Running the Backend

Open a terminal in the project root.

    cd backend
    .\mvnw.cmd spring-boot:run

Backend URL:

    http://127.0.0.1:8080

Health check:

    http://127.0.0.1:8080/api/health

The application uses an embedded H2 database.
No separate database installation is required.

## Running the Frontend

Open a separate terminal in the project root.

    cd frontend
    npm.cmd ci
    npx.cmd ng serve --host 127.0.0.1 --proxy-config proxy.conf.json

Frontend URL:

    http://127.0.0.1:4200

Both backend and frontend must be running
for the complete application to work.

## Demo Accounts

Customer:

- Email: customer@example.com
- Password: Customer@123
- Role: CLAIMANT

Claims Officer:

- Email: officer@example.com
- Password: Officer@123
- Role: CLAIMS_OFFICER

These accounts are synthetic demonstration
accounts intended for local testing only.

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/health | Health check |
| GET | /api/auth/me | Authenticated user |
| POST | /api/claims | Submit claim |
| GET | /api/claims/my | Customer claims |
| GET | /api/claims/{id} | Claim details |
| GET | /api/claims/{id}/history | Claim history |
| PATCH | /api/claims/{id}/provide-info | Provide information |
| GET | /api/officer/claims | All claims |
| PATCH | /api/officer/claims/{id}/assign | Assign claim |
| PATCH | /api/officer/claims/{id}/request-info | Request information |
| PATCH | /api/officer/claims/{id}/approve | Approve claim |
| PATCH | /api/officer/claims/{id}/reject | Reject claim |
| PATCH | /api/officer/claims/{id}/settle | Record settlement |
| GET | /api/officer/claims/{id}/history | Officer claim history |
| GET | /api/officer/dashboard | Management dashboard |

Protected endpoints require HTTP Basic authentication.

## Automated Testing

### Backend

    cd backend
    .\mvnw.cmd clean test

Verified results:

- Tests executed: 10
- Failures: 0
- Errors: 0
- Skipped: 0

Backend tests use an isolated in-memory H2 database.

### Frontend

    cd frontend
    npm.cmd ci
    npx.cmd ng test --watch=false

Verified results:

- Tests executed: 4
- Tests passed: 4

### Production Build

    npx.cmd ng build

Angular production build completed successfully.

## Security

- Spring Security authentication
- BCrypt password hashing
- Role-based authorization
- Claim ownership validation
- Authenticated user identity
- Credentials retained in application memory

## AI-Assisted Development

AI assistance was used for implementation guidance,
code generation, troubleshooting and test creation.

Development decisions, accepted suggestions,
verification results and limitations are documented
in AI_JOURNAL.md.

## Known Limitations

- Authentication is designed for localhost demonstration.
- Production requires HTTPS, secure identity management
  and appropriate CSRF protection.
- Settlement is simulated without real payment integration.
- H2 is used instead of a production database.
- Financial aggregation is designed for small datasets.
- Comprehensive HTTP integration and concurrency tests
  remain future improvements.
- Document upload and external insurance policy
  verification are not implemented.

## Future Enhancements

- Production-grade authentication
- PostgreSQL database integration
- Document attachment support
- Pagination and database-level filtering
- Concurrent claim update protection
- Payment gateway integration
- Advanced reporting and analytics
- Expanded automated testing
