# Karrman Backend

A modular Spring Boot backend for ride-hailing workflows, focused on the Rider experience with supporting modules for dashboards, drivers, and data pipelines. The primary active service in this repo is `apps/rider-app`.

This README documents:
- API endpoints (paths, methods, and parameters)
- External services (PostgreSQL, Redis, Kafka, S3/Localstack)
- Tools and technologies
- Database schemas and tables
- Project modules and business roles
- Local development and environment tips

## Modules
- apps/rider-app – main Rider-facing API service (Spring Boot)
- apps/rider-dashboard – Spring Boot skeleton for dashboards
- apps/driver-app – placeholder service for driver interactions
- apps/safety-dashboard – placeholder dashboard service
- apps/sdk-event-pipeline – placeholder for event processing
- apps/kafka-consumer – placeholder for Kafka consumer(s)
- libs/* – placeholder shared libraries (auth-core, maps-core, metrics-core, beckn-adapter, kafka-core, utils-core)

See: `settings.gradle:1`.

## Tech Stack
- Java 17+ (Spring Boot 3.x)
- Spring Web, Spring Data JPA, Spring Security, Validation, Cache, Redis
- Flyway for schema migrations
- PostgreSQL (primary DB)
- Redis (caching/flags)
- Apache Kafka (eventing)
- AWS SDK v2 S3 (with local fallback via Localstack or local-file mode)
- Gradle build + Spring Dependency Management
- springdoc-openapi (Swagger UI)

References: `apps/rider-app/build.gradle:1`, `build.gradle:1`.

## Configuration

Primary app config: `apps/rider-app/src/main/resources/application.yml:1`.

- Server: `server.port: 8080`
- Security: all requests permitted by default (no auth enforced)
  - `apps/rider-app/src/main/java/com/karrman/rider/config/SecurityConfig.java:1`
- Database (Postgres):
  - `spring.datasource.url: jdbc:postgresql://localhost:5432/karrman`
  - `spring.datasource.username: postgres`
  - `spring.datasource.password: postgresql`
  - Flyway schemas: `atlas_app`, `atlas_driver_offer_bpp`, `atlas_safety_dashboard`
- Redis: `spring.redis.host: localhost`, `spring.redis.port: 6379`
- Kafka: `spring.kafka.bootstrap-servers: localhost:9092`
- S3: configured for Localstack by default; switch to real AWS by providing keys

Idempotency
- POST/PUT on `/ride/**`, `/booking/**`, `/quote/**` respect the `Idempotency-Key` header
- Interceptor pre-saves an IN_PROGRESS key and can short-circuit returning stored responses for duplicate keys
  - `apps/rider-app/src/main/java/com/karrman/rider/config/WebMvcConfig.java:1`
  - `apps/rider-app/src/main/java/com/karrman/rider/config/IdempotencyInterceptor.java:1`

## External Services

Docker Compose (optional local stack): `docker-compose.yml:1`.

- PostgreSQL 15: `localhost:5432` (volume at `./data/postgres`)
- Redis 7: `localhost:6379`
- Kafka + Zookeeper: `localhost:9092` and `localhost:2181`
- Localstack (S3): `localhost:4566`

## API Reference (Rider App)

Base URL: `http://localhost:8080`
Security: None (permitAll). Add `Idempotency-Key` for POST/PUT on booking, ride, quote where needed.

General response codes: 200 OK, 201 Created, 400 Bad Request (invalid UUID/params), 404 Not Found (entity missing), 500 Internal Server Error.

1) Ride Search
- POST `/rideSearch`
  - Body: `{ riderId: UUID, fromLocation: string, toLocation: string, fromLat: number, fromLon: number, toLat: number, toLon: number, distance?: number }`
  - Returns: `{ searchId: UUID, searchExpiry: timestamp, routeInfo: { distanceKm, from, to } }`
  - Notes: sets a Redis key `SearchRoutesLoaded:{searchId}` for 10 minutes
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/SearchController.java:1`
- GET `/rideSearch/{searchId}/status`
  - Returns: `{ searchId, isRoutesLoaded: boolean, cachedValue: string|null }`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/SearchController.java:1`

2) Estimates and Quotes
- POST `/estimate/{riderId}/{searchId}/select`
  - Generates provider estimates for a search
  - Returns: `{ searchId, count, offers: Estimate[] }`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/EstimateController.java:1`
- GET `/estimate/{searchId}/quotes`
  - Returns: `{ searchId, quotes: Estimate[] }`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/EstimateController.java:1`
- GET `/estimate/{estimateId}/result`
  - Returns: summary `{ estimateId, provider, fare, vehicleType }`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/EstimateController.java:1`
- POST `/quote`
  - Body: `{ requestId: UUID, estimatedFare: number, vehicleServiceTierType: string, providerId: string, providerName: string }`
  - Returns: `{ message, quoteId, provider, fare }`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/QuoteController.java:1`
- GET `/quote/{id}`
  - Returns: `Quote` or 404
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/QuoteController.java:1`

3) Booking
- POST `/booking/create/{quoteId}`
  - Query: `paymentMethodId` (optional)
  - Returns: `BookingResponse` (id, status, provider, fare, currency, pickup/drop, distance, timestamps)
  - Idempotency: `Idempotency-Key` supported
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/BookingController.java:1`
- GET `/booking/{bookingId}`
  - Returns: `BookingResponse` or 404
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/BookingController.java:1`

4) Ride Lifecycle
- POST `/ride/start/{bookingId}`
  - Query: `startLat`, `startLon`
  - Returns: `{ rideId, status, startLat, startLon }`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/RideController.java:1`
- POST `/ride/end/{rideId}`
  - Query: `endLat`, `endLon`, `fare`, `distance`
  - Returns: `{ rideId, status, fare, distance }`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/RideController.java:1`
- GET `/ride/{rideId}`
  - Returns: `Ride`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/RideController.java:1`

5) Rider
- POST `/rider/create`
  - Body: `{ name?: string, phoneNumber?: string, email?: string }`
  - Returns: `{ riderId, name }`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/RiderController.java:1`
- GET `/rider/{riderId}`
  - Returns: `Rider` or 404
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/RiderController.java:1`

6) Issues (Support Chat on a Booking)
- POST `/issue/create`
  - Body: `Issue` (bookingId?, riderId?, driverId?, type, description)
  - Returns: `Issue`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/IssueController.java:1`
- POST `/issue/{issueId}/message?from={who}&text={message}`
  - Appends a chat message to the issue
  - Returns: updated `Issue`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/IssueController.java:1`
- GET `/issue/{issueId}`
  - Returns: `Issue`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/IssueController.java:1`
- GET `/issue/rider/{riderId}`
  - Returns: `Issue[]` for a rider
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/IssueController.java:1`
- POST `/issue/{issueId}/close`
  - Closes an issue
  - Returns: updated `Issue`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/IssueController.java:1`

7) SDK Events
- POST `/sdk/event`
  - Body: `SdkEvent` (eventType, actorType, actorId?, rideId?, bookingId?, payload)
  - Returns: `SdkEvent`
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/SdkEventController.java:1`
- GET `/sdk/event/actor/{actorId}`
  - Returns: `SdkEvent[]` for actor
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/SdkEventController.java:1`
- GET `/sdk/event/booking/{bookingId}`
  - Returns: `SdkEvent[]` for a booking
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/SdkEventController.java:1`

8) Cache Test (local dev helper)
- GET `/test/cache/set/{id}` – marks routes loaded in Redis
- GET `/test/cache/get/{id}` – checks routes-loaded flag
  - `apps/rider-app/src/main/java/com/karrman/rider/controller/CacheTestController.java:1`

**API Reference (Driver App)**

Base URL: `http://localhost:8081`

- POST `/driver/ride/init`
  - Body: `InitRideRequest { bookingId: UUID, driverId: UUID, ... }`
  - Returns: `TripTransaction` (created)
  - `apps/driver-app/src/main/java/com/karrman/driver/api/controller/DriverRideController.java:1`
- POST `/driver/ride/start/{tripId}`
  - Body: `StartRideRequest { startLat, startLon }`
  - Returns: updated `TripTransaction`
- POST `/driver/ride/end/{tripId}`
  - Body: `EndRideRequest { endLat, endLon, distanceMeters, ... }`
  - Returns: updated `TripTransaction`
- POST `/driver/ride/cancel/{bookingId}`
  - Cancels a trip by booking id; returns 204
- GET `/driver/ride/{tripId}`
  - Returns: `TripTransaction`
- POST `/driver/ride/location`
  - Body: `TripLocationUpdate { tripId, lat, lon }`
  - Returns: 200 OK
  - `apps/driver-app/src/main/java/com/karrman/driver/api/controller/DriverLocationController.java:1`
- GET `/driver/trip/all`
  - Returns: `TripTransaction[]`
  - `apps/driver-app/src/main/java/com/karrman/driver/controller/TripController.java:1`

Notes
- Driver App uses schema `atlas_driver_offer_bpp` (see its Flyway migrations) and integrates with Kafka and Redis.

## Database

Migrations: `apps/rider-app/src/main/resources/db/migration`.

Schemas
- atlas_app – primary application schema
- atlas_driver_offer_bpp – provider/driver-offer related schema
- atlas_safety_dashboard – included in Flyway config (no current migrations in repo)

Tables (selected)
- atlas_app.rider: basic rider profile (id, name, phone_number, email, created_at)
- atlas_app.search_request: riderId, from/to, coords, distance, valid_till, created_at
- atlas_app.estimate: request_id, estimated_fare, distance/duration, provider_id/name, vehicle_type, currency, status, valid_till, created_at
- atlas_app.quote: request_id, estimated_fare, vehicle_service_tier_type, valid_till, provider_id/name, created_at
- atlas_app.booking: quote_id, rider_id, transaction_id, status, total_fare, fare, currency, distance, estimated_duration, from/to coords, pickup/drop, start_time, advanced flag, provider_id/name, payment_method_id, created_at/updated_at
- atlas_app.ride: booking_id, status, chargeable/traveled distance, start/end timestamps and coords, fare, currency, provider/driver/vehicle fields, payment fields, otp_code, rating, feedback, created_at
- atlas_app.idempotency_keys: key_id, raw_key, endpoint, response_json, status, error_message, created/last_updated
- atlas_app.issue: booking_id?, rider_id?, driver_id?, type, description, status, messages(jsonb), created_at, updated_at
- atlas_app.sdk_event: event_type, actor_type (RIDER|DRIVER), actor_id, ride_id, booking_id, payload(jsonb), created_at
- atlas_driver_offer_bpp.trip_transaction: trip_code, driver_id, vehicle_id, times, status, created_at

See: `apps/rider-app/src/main/resources/db/migration/V0001__init_full_schema.sql:1`, `apps/rider-app/src/main/resources/db/migration/V0002__add_issue_chat_table.sql:1`, `apps/rider-app/src/main/resources/db/migration/V0003__create_sdk_event_table.sql:1`.

## Business Roles

- Rider – initiates ride searches, receives estimates/quotes, creates bookings, starts/ends rides (client-driven events)
- Driver – receives booking notifications and provides ride fulfillment (placeholder client in this repo)
- Support Agent – manages Issues (create, append messages, close)
- Safety Analyst/Dashboard – future analytics/monitoring (module scaffolded)
- System Services – Kafka consumers/pipelines, provider adapters (modules scaffolded)

Note: No Spring Security roles are enforced in code at present; all endpoints are open by default.

## Development

Prerequisites
- Java 17+
- Docker (optional, for local services)
- Gradle (wrapper provided)

Start local infra (optional)
- `docker compose up -d`  # starts Postgres, Redis, Kafka, Localstack

Database migrations
- Flyway runs on app startup. Manual via Gradle (see `apps/rider-app/build.gradle:1`):
  - `./gradlew :apps:rider-app:flywayMigrate`

Run the Rider App
- `./gradlew :apps:rider-app:bootRun`
- App runs at `http://localhost:8080`

API Docs (Swagger)
- With springdoc, visit `http://localhost:8080/swagger-ui/index.html`

Kafka
- Topic auto-created: `rider-sdk-events` (3 partitions)
  - `apps/rider-app/src/main/java/com/karrman/rider/config/KafkaConfig.java:1`

S3
- Default local mode via Localstack endpoint `http://localhost:4566` or fallback to local-file mode when credentials are missing
  - `apps/rider-app/src/main/java/com/karrman/rider/service/S3Service.java:1`

## Conventions and Notes
- Idempotency: provide `Idempotency-Key` on POST/PUT for booking/ride/quote to deduplicate creates
- UUIDs: most identifiers are UUID strings; invalid formats return 400
- Timestamps: stored/returned as ISO-8601 instants
- Caching: short-lived Redis flags support async UX (e.g., route readiness)
- Logging: Spring + Hibernate SQL logging enabled at DEBUG
  - `apps/rider-app/src/main/resources/application.yml:1`

## Troubleshooting
- Postgres auth errors: ensure credentials in application.yml match your local DB
- Migrations fail on Postgres version mismatches: Flyway pinned in `build.gradle:1`
- Kafka connection refused: ensure `docker compose up` started zookeeper+kafka, or point to your cluster
- S3: use Localstack or real AWS credentials; fallback local-file mode is enabled when keys are missing
- Redis: ensure the port 6379 is open locally

## License
Internal project; no explicit license declared in this repository.
#   k a r r m a n _ b a c k e n d  
 #   k a r r m a n _ b a c k e n d  
 