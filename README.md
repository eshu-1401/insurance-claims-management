
# Insurance Claims Management System

A full-stack application for managing motor
and property insurance claims.

## Objective

Provide a centralized platform for customers
to submit and track insurance claims and for
claims officers to review and process claims.

## Technology Stack

- Java 17
- Spring Boot 4.2.0
- Angular 20 (planned)
- Spring Data JPA
- H2 Database
- Maven
- REST APIs
- Git

## Architecture

Layered monolithic backend with an Angular frontend.

Backend layers:
- Controller
- Service
- Repository
- Entity
- DTO

## Prerequisites

- Java 17
- Node.js
- npm

## Run the Backend

Navigate to the backend directory:

    cd backend

Execute:

    .\mvnw.cmd spring-boot:run

Backend URL:
http://localhost:8080

## Health Check API

Method: GET

Endpoint:
http://localhost:8080/api/health

## Development Status

- Backend project initialized.
- Health-check API implemented.
- API successfully tested using Postman.
- Core claims functionality under development.
