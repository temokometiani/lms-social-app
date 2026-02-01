``# Postman – LMS Cloud External APIs

This folder contains Postman collections and environments used to validate
integration with SAP BTP external services required by the LMS application.

---

## 📦 Collection

### LMS – Cloud External APIs

Postman collection that validates the following external integrations:

1. **Auth – Get XSUAA Token (client_credentials)**
    - Retrieves an OAuth2 access token from XSUAA using the
      `client_credentials` grant type.
    - Used to authenticate requests to SAP BTP platform services.

2. **Feature Flags – Evaluate flag**
    - Evaluates a feature flag using SAP Feature Flags service.
    - Used to control conditional application behavior.
    - Current flag used by the application: `decider`.

3. **Destination – Get destination config**
    - Retrieves destination configuration from SAP Destination service.
    - Used to load external system configuration (e.g. SMTP).

``