# Changelog

All notable changes to this project will be documented in this file.


---

## [1.0.0] – 04-01-2026
### Stage 1 –  LMS  (Spring Boot)

### Added
- Core domain models:
    - Student
    - Course
    - Lesson
    - CourseSettings
- Student–Course many-to-many relationship via join table
- Coin-based enrollment and payment system
- Transaction-safe enrollment logic
- Daily scheduled job to detect courses starting tomorrow
- Asynchronous email notification system using a custom thread pool
- Email delivery via JavaMailSender with Mailtrap SMTP integration
- Automated reminder emails sent to enrolled students before course start
- REST APIs:
    - Students (CRUD)
    - Courses (CRUD)
    - Course settings (GET / PUT)
    - Lessons (CRUD)
    - Enrollment with payment transaction
- Custom async executor configuration for email sending
- Swagger / OpenAPI documentation
- H2 database support for local development
- Liquibase-based database schema migrations

### Changed
- Course start date moved from Course entity to CourseSettings
- Enrollment flow refactored to a single transactional operation
- Coins and pricing standardized using BigDecimal
- Email sending upgraded from log-only simulation to real SMTP delivery

### Fixed
- Prevented duplicate student enrollments
- Prevented double-spending using pessimistic database locking
- Proper validation and error handling for missing entities
- Correct handling of insufficient coin balance during enrollment
- Deduplication of student email addresses during notifications

### Security
- Transaction-level locking for payment consistency
- Email uniqueness enforcement for students
- Validation of all enrollment and update operations

### Testing
- Unit tests implemented for:
    - EnrollmentServiceImpl
    - CourseSettingsServiceImpl
    - CourseNotificationService
    - StudentServiceImpl
    - CourseServiceImpl
    - LessonServiceImpl
- Integration tests for REST controllers
- Achieved up to 80% coverage for core business logic

### Infrastructure
- Spring Boot 3.2.0
- Java 21
- Maven build system
- Custom async executor configuration
- Mailtrap SMTP for safe email testing


---

## [1.1.0] – 11-02-2026
### Stage 2–3 – Security & Cloud Deployment

### Added
- Basic Authentication for local profile
- In-memory users configurable via application-local.yml
- Role-based authorization (USER / MANAGER)
- Actuator endpoint protection:
  - Local: Basic Auth (MANAGER only)
  - Cloud: Basic Auth (MANAGER only)
- OAuth2 Resource Server configuration for cloud profile
- XSUAA integration for JWT-based authentication
- Separate SecurityFilterChain configurations for:
  - Actuator endpoints
  - Application API endpoints
- Profile-based security separation (local vs cloud)
- SecurityPaths constants class
- SecurityOrder constants class
- Role enum for centralized role management
- PasswordEncoder configuration (BCrypt)

### Changed
- Replaced H2 with PostgreSQL for local development
- Added Docker Compose configuration for PostgreSQL
- Migrated Cloud deployment from manifest.yaml to mta.yaml
- Removed in-memory users from cloud profile
- Actuator authentication in cloud now relies on Spring Boot security user

### Removed
- Hardcoded credentials in Java classes
- CloudActuatorUsersConfig (replaced with property-based user configuration)

### Infrastructure
- PostgreSQL 16 (Docker)
- Cloud Foundry deployment via MTA
- SAP BTP XSUAA integration
- JWT-based authentication in cloud environment

### Security
- Stateless session configuration in cloud
- Proper separation of filter chains using @Order
- CSRF disabled for REST API
- Environment-based credential configuration
