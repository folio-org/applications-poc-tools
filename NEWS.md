## Version `4.0.8` (04.12.2026)
### Changes:
* Spring Boot 4.1.3, jwks-rsa 0.24.2, resteasy 6.2.20 fixing vulns ([APPPOCTOOL-115](https://folio-org.atlassian.net/browse/APPPOCTOOL-115))
* Use spring-boot-dependencies `<dependencyManagement>` ([APPPOCTOOL-116](https://folio-org.atlassian.net/jira/browse/APPPOCTOOL-116))
* parsson 1.1.9 fixing CVE-2026-9563 DoS ([APPPOCTOOL-118](https://folio-org.atlassian.net/jira/browse/APPPOCTOOL-118))
* zstd-jni 1.5.7-29 fixing vulns ([APPPOCTOOL-119](https://folio-org.atlassian.net/jira/browse/APPPOCTOOL-119))
* snappy-java 1.1.10.12 fixing vulns ([APPPOCTOOL-120](https://folio-org.atlassian.net/browse/APPPOCTOOL-120))

## Version `4.0.7` (22.10.2026)
### Changes:
* Add Apache APISIX support alongside Kong (MGRENTITLE-173)

## Version `4.0.6` (19.10.2026)
### Changes:
* Generalize Kong configuration to API Gateway in `folio-integration-kong` (EUREKA-887)

## Version `4.0.5` (13.10.2026)
### Changes:
* Upgrade spring-boot to 4.1.1 version (APPPOCTOOL-109)

## Version `4.0.4` (28.07.2026)
### Changes:
* Replace upstream Keycloak container with folio-keycloak in integration tests (APPPOCTOOL-37)
* Register Kong container image in DockerImageRegistry (APPPOCTOOL-37)

## Version `4.0.3` (29.05.2026)
### Changes:
* Upgrade Keycloak testcontainers to 26.6.2, keycloak-admin-client to 26.0.9 (KEYCLOAK-112)

## Version `v4.0.2` (22.05.2026)
### Changes:
* Add Jackson deserialization support to ResourceEvent alongside builder (MODUSERSKC-154)

## Version `v4.0.1` (16.04.2026)
### Changes:
* Auto-configure tenant entitlement client from okapi.url (APPPOCTOOL-85)

## Version `v4.0.0` (14.04.2026)
### Changes:
* Support find topics by name in KafkaAdminService (MGRENTITLE-135)
* Validate semver when getting name or version from artifact id (MGRENTITLE-113)
* Replace confluentinc/cp-kafka with apache/kafka-native:3.8.0 ((APPPOCTOOL-55)[https://folio-org.atlassian.net/browse/APPPOCTOOL-55])
* Retry KafkaContainer startup if it fails ((APPPOCTOOL-57)[https://folio-org.atlassian.net/browse/APPPOCTOOL-57])
* TESTCONTAINERS\_POSTGRES\_IMAGE; PostgreSQL 16 ((APPPOCTOOL-56)[https://folio-org.atlassian.net/browse/APPPOCTOOL-56])
* Support "delete" operation in secure store (FSSP-1)
* SecretStore implementation for folio-secure-store-proxy (APPPOCTOOL-59)
* Fix JWT token decoding
* Fix: `.collection.post` is DATA not PROCEDURAL
* Add wildcard to route's tenant header regex ((APPPOCTOOL-64)[https://folio-org.atlassian.net/browse/APPPOCTOOL-64])
* Use SECURE\_STORE\_ENV, not ENV, for secure store key; drop KeycloakSecretUtils ((APPPOCTOOL-63)[https://folio-org.atlassian.net/browse/APPPOCTOOL-63])
* Add verify dependents module workflow (APPPOCTOOL-70)
* Implement mTLS Client-Side Authentication for FSSP client (APPPOCTOOL-62)
* Add support for custom Keycloak base URL for JWKS endpoint ((MODSIDECAR-148)[https://folio-org.atlassian.net/browse/MODSIDECAR-148])
* Upgrade Keycloak to 26.4.6 (KEYCLOAK-73)
* Register JacksonProvider in ResteasyClient Keycloak for TLS connections (KEYCLOAK-90)
* Upgrade Keycloak testcontainers to 26.5.2, keycloak-admin-client to 26.0.8 (KEYCLOAK-95)
* Upgrade module to SpringBoot4.0 and Spring7.0 (APPPOCTOOL-78)
* Use GitHub Workflows for Maven (APPPOCTOOL-81)
* Bump Spring Boot from 4.0.3 to 4.0.4 fixing Jackson vulns (APPPOCTOOL-83)
* Upgrade Keycloak testcontainers to 26.5.7 (KEYCLOAK-102)
* Support tenant-aware Kafka message filtering (APPPOCTOOL-85)

### Migration:
* Replace KeycloakSecretUtils with SecureStoreKeyProvider, add `application.secret-store.environment=${SECURE_STORE_ENV:folio}` to application.yaml (for Ramsons and Sunflower: add `application.secret-store.environment=${SECURE_STORE_ENV:${ENV:folio}}` to application.yaml).
