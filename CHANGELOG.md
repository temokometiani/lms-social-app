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
## [1.0.0] – 11-02-2026

### Stage 2 – Cloud Integration, Logging & External Services

#### Cloud Foundry
- Configured `manifest.yaml` for Cloud Foundry deployment
- Created cloud profile
- Created SAP BTP trial account
- Deployed application to SAP BTP
- Bound application to:
  - SAP HANA Cloud (schema plan)
  - Application Logging Service
  - Application Autoscaler
  - Destination Service
  - Feature Flags Service

#### Logging
- Configured plain text logging format locally
  - Added timestamp
  - Added thread name
  - Added application name
  - Added application version
- Configured JSON log encoding for cloud environment (Logstash encoder)

#### Feature: SMTP Integration
- Created User-Provided Service with SMTP credentials
- Created Destination with SMTP credentials
- Implemented retrieval of SMTP credentials via:
  - Destination Service API
  - User-provided service (VCAP)
- Implemented dynamic switching strategy via Feature Flag:
  - Disabled → retrieve from User-provided service
  - Enabled → retrieve from Destination Service

#### Resilience
- Added Caffeine cache for external service calls
- Added Retry mechanism for external API calls

#### Debugging & Tooling
- Enabled remote debugging for Cloud environment
- Prepared Postman requests for:
  - Destination Service API
  - Feature Flags Service API
- Exported and stored Postman collection in project


---

## [1.1.0] – 11-02-2026

### Stage 3 – Security & Local Database Migration

#### Security (Local)
- Implemented Basic Authentication for local profile
- Stored user details in memory for Basic Auth flow
- Secured API endpoints locally (all authenticated users)
- Restricted Actuator endpoints locally to MANAGER role only

#### Security (Cloud)
- Integrated SAP XSUAA (OAuth2 Resource Server)
- Secured API endpoints in cloud using JWT authentication
- Secured Actuator endpoints in cloud using Basic Auth
  - `/actuator/health` publicly accessible
  - Other actuator endpoints require MANAGER role
- Implemented separate SecurityFilterChains for:
  - API endpoints
  - Actuator endpoints
- Introduced centralized `Role` enum
- Introduced `SecurityPaths` and `SecurityOrder` constants
- Stateless session configuration
- CSRF disabled for REST API

#### Database
- Replaced H2 with PostgreSQL for local development
- Configured PostgreSQL via Docker
- Updated datasource configuration

#### Cloud Deployment
- Replaced `manifest.yaml` with `mta.yaml`
- Redeployed application using MTA

---

## 1.2.0] – 19-02-2026

### Stage 4 – Auditing, Localization ,Testing , redeploy via extension

### Auditing
- Introduced AuditableEntity base class for common audit fields
- Enabled Spring Data JPA Auditing
- Added audit fields to all entities:
  - created_at
  - created_by
  - last_changed_at
  - last_changed_by
- Implemented automatic audit field population using:
  - @CreatedDate
  - @CreatedBy
  - @LastModifiedDate
  - @LastModifiedBy

### Localization

- Added locale field to Student entity
- Set default locale value (en) for existing students via Liquibase
- Ensured locale column is NOT NULL in database
- Updated entity mappings to align with database changes

### Cloud Deployment

- Rebuilt MTAR archive
- Redeployed application using cf deploy via extension
- Verified successful startup on SAP BTP with SAP HANA Cloud

#### Testing
- Configured Maven Surefire Plugin for unit tests
- Configured Maven Failsafe Plugin for integration tests
- Separated unit and integration test lifecycle
- Standardized test naming conventions

#### Code Coverage
- Integrated JaCoCo Maven Plugin
- Generated coverage reports during build


---

## [1.3.0] – 04-03-2026

### Stage 5 – SaaS Enablement, Approuter & Tenant Subscription

### Added
- SAP Approuter module as a single entry point for all incoming requests
- `xs-security.json` with:
  - `tenant-mode: "shared"`
  - scopes: USER, MANAGER, ADMIN, CALLBACK
  - role templates: User, Manager, Admin, Callback
- `saas-provisioning.json` to register application in SaaS marketplace (SaaS Registry)
- SaaS Registry service binding in `mta.yaml`
- Subscription callback API:
  - `PUT /callback/v1.0/tenants/{tenantId}` returns tenant-specific Approuter URL
- Unsubscription callback API:
  - `DELETE /callback/v1.0/tenants/{tenantId}`
- XSUAA properties binding via `application-cloud.yml` to expose:
  - token URL
  - client ID
  - client secret
  - 
### Changed
- Added Approuter routes configuration (`xs-app.json`)
  - Set `welcomeFile` to `/api/v1/application-info`
  - Forward auth token to backend destination
- Updated `mta.yaml` to include:
  - approuter module
  - backend API provided dependency (`lms-backend-api`)
  - XSUAA and SaaS Registry resources

### Security
- OAuth2/XSUAA enforced in Approuter routes for `/api/**`
- Defined scopes and role templates in XSUAA configuration for tenant-aware access
- Callback endpoints exposed for SaaS provisioning workflow

### Fixed / Notes
- Ensured subscription response uses tenant subdomain to build URL:
  `https://{tenant-subdomain}-lms-kometiani-approuter.{default-domain}{step2Endpoint}`
- Added TENANT_HOST_PATTERN for tenant routing in Approuter

## [1.4.0] – 22-03-2026

### Stage 6 – Multitenancy & Destination Integration

### Added
- Implemented tenant identification from JWT (`zid`, `subdomain`) with request-scoped `TenantContext`
- Added local fallback using `X-TENANT-ID` header
- Implemented tenant provisioning:
  - Dedicated schema per tenant
  - Service instance and binding via Service Manager (cloud)
  - Cleanup on unsubscription
- Introduced multitenant Liquibase:
  - Separate provider and tenant changelogs
  - Programmatic tenant schema migration
- Implemented dynamic DataSource routing:
  - Custom `AbstractRoutingDataSource`
- Implemented SaaS dependencies endpoint:
  - `GET /callback/v1.0/dependencies` returning Destination `xsappname`

### Changed
- Extended SaaS provisioning flow to include schema and destination provisioning
- Improved error handling with rollback logic for failed provisioning

### Fixed
- Fixed async Service Manager handling (`OperationInProgress`, missing IDs)
- Fixed race condition between instance creation and binding
- Fixed datasource credential mapping

### Security
- Enforced tenant isolation at schema and request levels
- Implemented JWT-based tenant resolution in cloud

### Infrastructure
- Introduced schema-per-tenant architecture
- Enabled per-tenant connection pooling
- Extended Destination Service for multitenant support