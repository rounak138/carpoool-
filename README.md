# 🚗 Carpool Matching Backend

A production-grade **Carpool Matching REST API** built with Java 21, Spring Boot 3, and PostgreSQL. The system matches drivers who post daily commute rides with passengers seeking nearby pickup and drop-off points, using a custom route-projection matching engine powered by the Haversine formula.

---

## 📋 Problem Statement

Daily commuters face two problems:
- **Drivers** travel with empty seats and bear the full fuel cost alone.
- **Passengers** struggle to find reliable, affordable transportation that matches their route and schedule.

Existing solutions rely on expensive GPS APIs or opaque matching algorithms. This project implements a **transparent, formula-based matching engine** that quantifies how well a passenger's pickup and drop points align with a driver's route — using only latitude/longitude mathematics.

---

## ✨ Features

| Module | Features |
|---|---|
| **Authentication** | JWT-based register/login, BCrypt password hashing, role-based access (DRIVER / RIDER / BOTH) |
| **Vehicle** | Add, update, delete vehicles; unique registration number enforcement |
| **Ride Management** | Post rides with waypoints, update status, cancel, search by destination and date |
| **Recurring Rides** | Weekly schedule creation, automatic daily ride generation via Spring Scheduler |
| **Matching Engine** | Haversine distance, cross-track projection onto polylines, directional validation, composite scoring |
| **Booking Requests** | Passengers request seats; pessimistic locking prevents concurrent overbooking |
| **Auto-Expiry** | Scheduled worker expires unanswered requests after 15-minute SLA |
| **Fare Calculation** | Distance-based fare formula with configurable base fare and per-km rate |
| **API Documentation** | Full Swagger/OpenAPI UI at `/swagger-ui.html` |
| **Docker** | Multi-stage Dockerfile, Docker Compose with health checks |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 (Records, Text Blocks, Switch Expressions) |
| Framework | Spring Boot 3.3.5 |
| Build | Apache Maven 3.9 |
| Security | Spring Security 6, JJWT 0.12.6 |
| Persistence | Spring Data JPA, Hibernate 6, PostgreSQL 16 |
| Concurrency | `@Lock(PESSIMISTIC_WRITE)`, `@Version` (Optimistic Lock), `@Transactional` |
| Scheduling | Spring `@Scheduled` (request expiry, recurring ride generation) |
| Testing | JUnit 5, Mockito, MockMvc, Spring Boot Test |
| Integration Tests | Spring Boot Test (`@SpringBootTest`) + H2 (PostgreSQL-compat mode) |
| Documentation | SpringDoc OpenAPI 2.6 (Swagger UI) |
| Containerization | Docker (multi-stage build), Docker Compose |

---

## 🏗️ Architecture

```
┌───────────────────────────────────────────────────────────────┐
│                       Client (REST API)                        │
└──────────────────────────┬────────────────────────────────────┘
                           │  HTTP + JWT Bearer Token
┌──────────────────────────▼────────────────────────────────────┐
│              Spring Security Filter Chain                      │
│         JwtAuthenticationFilter → UserDetailsService          │
└──────────────────────────┬────────────────────────────────────┘
                           │
       ┌───────────────────┼───────────────────────┐
       │                   │                       │
  ┌────▼────┐        ┌─────▼────┐           ┌──────▼─────┐
  │  Auth   │        │  Ride    │           │  Matching  │
  │Controller│       │Controller│           │Controller  │
  └────┬────┘        └─────┬────┘           └──────┬─────┘
       │                   │                       │
  ┌────▼────┐        ┌─────▼────┐           ┌──────▼─────┐
  │  Auth   │        │  Ride    │           │  Matching  │
  │Service  │        │Service   │           │Service     │
  └────┬────┘        └─────┬────┘           └──────┬─────┘
       │                   │                       │
       │            ┌──────▼──────┐         ┌──────▼─────┐
       │            │RideRepository│        │RouteMatching│
       │            │(JPA+Lock)   │        │Service      │
       │            └─────────────┘        └──────┬─────┘
       │                                          │
       │                                   ┌──────▼─────┐
       │                                   │DistanceCalc│
       │                                   │(Haversine) │
       │                                   └────────────┘
       │
  ┌────▼──────────────────────────────────────────────┐
  │                 PostgreSQL Database                 │
  │  users / vehicles / rides / ride_requests / fares  │
  └────────────────────────────────────────────────────┘
```

---

## 🗄️ Database ER Diagram

```
┌──────────────┐       ┌──────────────────┐       ┌──────────────┐
│    users     │       │     vehicles     │       │    rides     │
│──────────────│       │──────────────────│       │──────────────│
│ id (PK)      │◄──┐   │ id (PK)          │◄──┐   │ id (PK)      │
│ email        │   │   │ owner_id (FK)    │   │   │ driver_id FK)│
│ password     │   └───│ registration_num │   └───│ vehicle_id(FK│
│ full_name    │       │ model            │       │ schedule_id  │
│ phone        │       │ total_seats      │       │ start_lat    │
│ role         │       │ color            │       │ start_lon    │
└──────────────┘       └──────────────────┘       │ dest_lat     │
       ▲                                           │ dest_lon     │
       │                                           │ departure_at │
       │          ┌────────────────────┐           │ avail_seats  │
       │          │    ride_requests   │           │ status       │
       │          │────────────────────│           │ version      │
       │          │ id (PK)            │           └──────┬───────┘
       │          │ ride_id (FK)   ────┼────────────────►│
       └──────────│ passenger_id (FK)  │                  │
                  │ seats_requested    │       ┌──────────▼───────┐
                  │ status             │       │  route_points     │
                  │ pickup_lat/lon     │       │──────────────────│
                  │ drop_lat/lon       │       │ ride_id (FK)     │
                  │ expires_at         │       │ latitude         │
                  │ version            │       │ longitude        │
                  └────────┬───────────┘       │ sequence_order   │
                           │                   └──────────────────┘
                           ▼
                  ┌────────────────────┐
                  │       fares        │       ┌────────────────────┐
                  │────────────────────│       │   ride_schedules   │
                  │ id (PK)            │       │────────────────────│
                  │ request_id (FK)    │       │ driver_id (FK)     │
                  │ ride_id (FK)       │       │ vehicle_id (FK)    │
                  │ passenger_id (FK)  │       │ start_lat/lon      │
                  │ distance_km        │       │ dest_lat/lon       │
                  │ total_amount       │       │ departure_time     │
                  │ payment_status     │       │ recurring_days     │
                  └────────────────────┘       │ active             │
                                               └────────────────────┘
```

---

## 📡 API Endpoints

### Authentication
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register new user |
| `POST` | `/api/auth/login` | Public | Login and receive JWT |

### Users
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/users/me` | Authenticated | Get own profile |

### Vehicles
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/vehicles` | DRIVER | Add vehicle |
| `GET` | `/api/vehicles` | DRIVER | List own vehicles |
| `PUT` | `/api/vehicles/{id}` | DRIVER (owner) | Update vehicle |
| `DELETE` | `/api/vehicles/{id}` | DRIVER (owner) | Delete vehicle |

### Rides
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/rides` | DRIVER | Post a new ride |
| `GET` | `/api/rides/my-rides` | DRIVER | List own rides |
| `GET` | `/api/rides/{id}` | Authenticated | Get ride details |
| `GET` | `/api/rides/search` | Authenticated | Search by destination and date |
| `PUT` | `/api/rides/{id}` | DRIVER (owner) | Update ride |
| `DELETE` | `/api/rides/{id}` | DRIVER (owner) | Cancel ride |

### Recurring Schedules
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/schedules` | DRIVER | Create recurring schedule |
| `GET` | `/api/schedules` | DRIVER | List own schedules |
| `PUT` | `/api/schedules/{id}/pause` | DRIVER | Pause schedule |
| `PUT` | `/api/schedules/{id}/resume` | DRIVER | Resume schedule |
| `DELETE` | `/api/schedules/{id}` | DRIVER | Delete schedule |

### Matching Engine
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/matching/search` | Authenticated | Find matching rides ranked by score |

### Booking Requests
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/requests` | RIDER | Submit booking request |
| `PUT` | `/api/requests/{id}/accept` | DRIVER (owner) | Accept request (deducts seat) |
| `PUT` | `/api/requests/{id}/reject` | DRIVER (owner) | Reject request |
| `DELETE` | `/api/requests/{id}` | RIDER (requester) | Cancel request |
| `GET` | `/api/requests/my-requests` | RIDER | View own requests |
| `GET` | `/api/requests/ride/{rideId}` | DRIVER (owner) | View all requests for ride |

### Fares
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/fares/estimate` | Authenticated | Estimate fare (no DB write) |
| `POST` | `/api/fares/requests/{id}/calculate` | RIDER (requester) | Calculate & persist fare |
| `GET` | `/api/fares/my-fares` | RIDER | View own fares |
| `GET` | `/api/fares/ride/{rideId}` | Authenticated | View fares for a ride |

---

## 🚀 Running Locally

### Prerequisites
- Java 21
- Maven 3.9
- Docker & Docker Compose

### Option 1: Docker Compose (Recommended)

```bash
# Clone the repo
git clone https://github.com/rounak138/carpoool-.git
cd carpoool-

# Build and start both PostgreSQL and the application
docker compose up --build

# Application runs at:  http://localhost:8080
# Swagger UI:           http://localhost:8080/swagger-ui.html
# API Docs JSON:        http://localhost:8080/api-docs
```

### Option 2: Local Maven (requires PostgreSQL running locally)

```bash
# 1. Start PostgreSQL (or use existing installation)
#    Create database: carpool_db with user postgres / password postgres

# 2. Run the application
./mvnw spring-boot:run

# Or on Windows:
mvnw.cmd spring-boot:run
```

### Option 3: Run Tests Only

```bash
# All 92+ unit tests (uses H2 in-memory, no external dependencies)
./mvnw test

# Integration tests only
./mvnw test -Dtest="*IntegrationTest"
```

---

## 🔑 Environment Variables (Docker)

| Variable | Default | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://postgres:5432/carpool_db` | Database connection URL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | Database password |
| `APP_JWT_SECRET` | (see docker-compose.yml) | 256-bit JWT signing key |
| `APP_JWT_EXPIRATION_MS` | `86400000` | JWT expiry (24 hours) |
| `CARPOOL_FARE_BASE_FARE` | `20.0` | Fixed base fare (₹) |
| `CARPOOL_FARE_RATE_PER_KM` | `8.0` | Per-km rate (₹/km) |

---

## 📬 Example API Requests

### 1. Register a Driver

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "rohan@example.com",
    "password": "Password123!",
    "fullName": "Rohan Sharma",
    "phoneNumber": "+919876543210",
    "role": "DRIVER"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "email": "rohan@example.com",
    "fullName": "Rohan Sharma",
    "role": "DRIVER"
  }
}
```

### 2. Post a Ride

```bash
curl -X POST http://localhost:8080/api/rides \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": 1,
    "startLocationName": "Raj Nagar, Ghaziabad",
    "startLatitude": 28.6942,
    "startLongitude": 77.4378,
    "destinationLocationName": "Mayur Vihar, Delhi",
    "destinationLatitude": 28.6083,
    "destinationLongitude": 77.2954,
    "departureTime": "2026-11-20T06:00:00",
    "availableSeats": 3,
    "waypoints": []
  }'
```

### 3. Search Matching Rides (Passenger)

```bash
curl -X POST http://localhost:8080/api/matching/search \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "pickupLatitude": 28.6910,
    "pickupLongitude": 77.4350,
    "dropLatitude": 28.6100,
    "dropLongitude": 77.2970,
    "preferredDepartureTime": "2026-11-20T06:00:00",
    "timeWindowMinutes": 60,
    "seatsNeeded": 1
  }'
```

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "ride": {
        "id": 1,
        "driverName": "Rohan Sharma",
        "startLocationName": "Raj Nagar, Ghaziabad",
        "destinationLocationName": "Mayur Vihar, Delhi",
        "departureTime": "2026-11-20T06:00:00",
        "availableSeats": 3
      },
      "matchScore": 97.4,
      "pickupDistanceKm": 0.38,
      "dropDistanceKm": 0.29,
      "estimatedDetourKm": 0.67,
      "timeDifferenceMinutes": 0,
      "explanation": "Close match along route"
    }
  ]
}
```

### 4. Book a Seat

```bash
curl -X POST http://localhost:8080/api/requests \
  -H "Authorization: Bearer <passenger-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "rideId": 1,
    "seatsRequested": 1,
    "pickupLocationName": "Raj Nagar Gate",
    "pickupLatitude": 28.6910,
    "pickupLongitude": 77.4350,
    "dropLocationName": "Mayur Vihar Ph 1",
    "dropLatitude": 28.6100,
    "dropLongitude": 77.2970
  }'
```

### 5. Estimate Fare

```bash
curl -X POST http://localhost:8080/api/fares/estimate \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "pickupLatitude": 28.6910,
    "pickupLongitude": 77.4350,
    "dropLatitude": 28.6100,
    "dropLongitude": 77.2970,
    "seats": 1
  }'
```

**Response:**
```json
{
  "success": true,
  "data": {
    "distanceKm": 14.21,
    "baseFare": 20.0,
    "ratePerKm": 8.0,
    "seatsBooked": 1,
    "totalAmount": 133.68,
    "breakdown": "Base fare: ₹20.00 + (14.21 km × ₹8.00/km × 1 seat(s)) = ₹133.68"
  }
}
```

---

## 🧪 Testing

### Test Coverage by Module

| Module | Unit Tests | Integration Tests |
|---|---|---|
| Authentication | 8 tests | 6 tests |
| Vehicle | 11 tests | — |
| Ride Management | 13 tests | 2 tests |
| Recurring Schedules | 10 tests | — |
| Matching Engine | 14 tests | 1 test |
| Booking Requests | 15 tests | — |
| Request Expiry | 4 tests | — |
| Fare Calculation | 12 tests | 1 test |
| **Total** | **87 unit** | **10 integration** |

```bash
# Run all tests
./mvnw test

# Run with verbose output
./mvnw test -Dsurefire.failIfNoSpecifiedTests=false
```

> **Testcontainers (Production CI/CD)**
> To run against a real PostgreSQL container, add to `pom.xml`:
> ```xml
> <dependency>
>     <groupId>org.springframework.boot</groupId>
>     <artifactId>spring-boot-testcontainers</artifactId>
>     <scope>test</scope>
> </dependency>
> <dependency>
>     <groupId>org.testcontainers</groupId>
>     <artifactId>postgresql</artifactId>
>     <scope>test</scope>
> </dependency>
> ```
> Then annotate integration tests with `@ServiceConnection` on a `PostgreSQLContainer`.

---

## 🔭 Matching Engine Algorithm

The matching engine uses three layers of evaluation:

1. **Point-to-Route Projection (Haversine)**
   - Each ride's route is a polyline `[Start, Waypoints..., Destination]`
   - For each segment `A → B`, the passenger's pickup point `P` is projected orthogonally onto the segment
   - Minimum distance = perpendicular cross-track distance to the nearest segment

2. **Directional Validation**
   - Pickup progress `t_pickup` must be strictly less than drop progress `t_drop` along the route
   - Prevents matching passengers travelling in the opposite direction

3. **Composite Scoring Formula**
   ```
   Score = 100
           - (4.0 × detourKm)
           - (0.5 × |timeDeltaMinutes|)
           + (2.0 × driverRating)
   ```
   Results are sorted descending — highest score = best match.

---

## 📂 Package Structure

```
src/main/java/com/carpool/
├── CarpoolApplication.java          # @SpringBootApplication + @EnableScheduling
├── common/
│   ├── exception/                   # AppException, GlobalExceptionHandler
│   └── response/                    # ApiResponse<T>, ErrorResponse
├── security/
│   ├── config/                      # SecurityConfig, PasswordEncoderConfig
│   ├── jwt/                         # JwtTokenProvider, JwtAuthenticationFilter
│   └── service/                     # UserPrincipal, CustomUserDetailsService
├── user/                            # User entity, UserService, AuthController
├── vehicle/                         # Vehicle entity, VehicleService, VehicleController
├── ride/                            # Ride, RoutePoint, RideSchedule entities + services
├── matching/                        # DistanceCalculator, RouteMatchingService, MatchScorer
├── request/                         # RideRequest entity, RequestService, ExpiryScheduler
└── fare/                            # Fare entity, FareCalculator, FareService
```

---

## 🔒 Security Design

- Passwords hashed with **BCrypt** (strength 12)
- JWT tokens signed with **HMAC-SHA512** (256-bit key minimum)
- **Stateless** sessions — no server-side session storage
- Endpoints protected via `@AuthenticationPrincipal` and service-layer ownership checks
- Role-based method security via `@EnableMethodSecurity`

---

## 📄 License

This project is licensed under the MIT License.

