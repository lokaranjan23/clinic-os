<div align="center">

# 🏥 Clinic OS – Healthcare Appointment Booking System

A production-style Healthcare Appointment Booking System built using a **Spring Boot Microservices Architecture**. The application enables secure doctor and patient management, appointment scheduling, online payment processing using Stripe Checkout, JWT-based authentication, secure inter-service communication, and automated slot lifecycle management through scheduled background jobs.

Designed using industry-standard backend principles including **Database-per-Service**, **Role-Based Access Control (RBAC)**, **JWT Authentication**, **OpenFeign**, **Netflix Eureka**, **Stripe Checkout**, **Stripe Webhooks**, and **Spring Scheduler**.

![Java](https://img.shields.io/badge/Java-21-red)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-brightgreen)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-success)
![Microservices](https://img.shields.io/badge/Architecture-Microservices-blue)
![OpenFeign](https://img.shields.io/badge/OpenFeign-REST-orange)
![Netflix Eureka](https://img.shields.io/badge/Netflix-Eureka-purple)
![Stripe](https://img.shields.io/badge/Stripe-Checkout-635BFF)
![MySQL](https://img.shields.io/badge/Database-MySQL-blue)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)

</div>

---

# 📑 Table of Contents

- [Project Overview](#-project-overview)
- [Key Features](#-key-features)
- [Technology Stack](#-technology-stack)
- [Project Statistics](#-project-statistics)
- [Architecture Overview](#-architecture-overview)
- [Microservice Responsibilities](#-microservice-responsibilities)
- [System Workflows](#-system-workflows)
- [Scheduler Design](#-scheduler-design)
- [Security Architecture](#-security-architecture)
- [Database Design](#-database-design)
- [REST API Documentation](#-rest-api-documentation)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Environment Variables](#-environment-variables)
- [Future Enhancements](#-future-enhancements)
- [License](#-license)
- [Acknowledgements](#-acknowledgements)

---

# 📖 Project Overview

Clinic OS is a production-style healthcare appointment booking platform built using a **Spring Boot Microservices Architecture**. The system enables patients to discover doctors, reserve appointment slots, complete secure online payments through Stripe Checkout, and manage bookings while allowing doctors to publish and manage their availability.

The application follows a **Database-per-Service** architecture, where each microservice owns its own data and communicates through secure REST APIs. Service discovery is provided by **Netflix Eureka**, while inter-service communication is implemented using **Spring Cloud OpenFeign**.

Authentication is handled using **JWT** and **Spring Security**. External users authenticate through the Auth Service, while business microservices securely communicate using **short-lived internal JWT tokens** generated independently by each service before invoking protected internal APIs.

The booking workflow follows an orchestration pattern, where the Booking Service coordinates communication between the Doctor Service and the Payment Service. Successful payments are confirmed through **Stripe Webhooks**, while scheduled background jobs automatically maintain appointment slot consistency by releasing expired reservations and updating appointment statuses.

---

# ✨ Key Features

## 🔐 Authentication & Security

- JWT Authentication
- Role-Based Access Control (RBAC)
- Internal Service Authentication
- Token Blacklisting
- Secure Logout
- Protected Internal APIs
- Stripe Webhook Signature Verification

---

## 👨‍⚕️ Doctor Management

- Doctor Profile Management
- Appointment Schedule Management
- Appointment Slot Management
- Slot Reservation
- Slot Confirmation
- Slot Release
- Automated Slot Lifecycle Management

---

## 🧑 Patient Management

- Patient Profile Management
- Doctor Search
- Appointment Booking
- Booking History
- Booking Details

---

## 📅 Appointment Booking

- Appointment Reservation
- Reservation ID Based Booking
- Booking Lifecycle Management
- Booking Confirmation
- Booking Status Synchronization

---

## 💳 Payment Integration

- Stripe Checkout Session
- Secure Online Payments
- Stripe Webhook Processing
- Payment Status Tracking
- Automatic Booking Confirmation

---

## ⏰ Scheduler Automation

- Release Expired Reservations
- Update Appointment Status
- Synchronize Booking Status
- Automated Background Processing

---

## 🔗 Microservices

- Netflix Eureka Service Discovery
- OpenFeign Communication
- Independent Databases
- Database-per-Service Architecture

---

# 🛠 Technology Stack

| Category | Technology                       |
|-----------|----------------------------------|
| Programming Language | Java 21                          |
| Framework | Spring Boot                      |
| Security | Spring Security, JWT             |
| Architecture | Microservices                    |
| Service Discovery | Netflix Eureka                   |
| Communication | OpenFeign                        |
| ORM | Spring Data JPA, Hibernate       |
| Database | MySQL                            |
| Payment | Stripe Checkout, Stripe Webhooks |
| Scheduler | Spring Scheduler                 |
| Build Tool | Maven                            |
| Version Control | Git & GitHub                     |

---

# 📊 Project Statistics

| Metric |          Value |
|---------|---------------:|
| Microservices |              6 |
| Independent Databases |              5 |
| Architecture Diagrams |             13 |
| JWT Authentication |              ✅ |
| Internal JWT Authentication |              ✅ |
| Token Blacklisting |              ✅ |
| Stripe Checkout |              ✅ |
| Stripe Webhooks |              ✅ |
| Service Discovery | Netflix Eureka |
| Inter-Service Communication |      OpenFeign |
| Scheduler Jobs |              2 |
| Java Version |             21 |

---

# 🏗 Architecture Overview

The application follows a **Database-per-Service Microservices Architecture**, where every microservice owns its own database and business logic.

The Booking Service acts as the orchestration layer by coordinating interactions between the Doctor Service and the Payment Service. Authentication is handled by the Auth Service, while service discovery is provided by Netflix Eureka.

Communication combines:

- Synchronous REST communication using OpenFeign
- Asynchronous Stripe Webhook processing
- Scheduled background processing using Spring Scheduler

<p align="center">
  <img src="docs/architecture/01-system-architecture-overview.png"
       alt="System Architecture"
       width="1000">
</p>

---

# 🏗 Microservice Responsibilities

The application is composed of independent microservices, where each service owns a specific business capability and maintains its own database. Services communicate through secure REST APIs using OpenFeign, while Netflix Eureka provides service discovery.

---

## 🔐 Auth Service

**Responsibilities**

- User Registration
- User Login
- JWT Generation
- JWT Validation
- Token Blacklisting
- Blacklisted Token Verification

---

## 👨‍⚕️ Doctor Service

**Responsibilities**

- Doctor Profile Management
- Appointment Schedule Management
- Appointment Slot Management
- Slot Reservation
- Slot Confirmation
- Slot Release
- JWT validation and role-based authorization
- Automated Slot Lifecycle Management

---

## 🧑 Patient Service

**Responsibilities**

- Patient Profile Management
- Patient Information Retrieval
- Provide Patient Information to Authorized Internal Services
- JWT validation and role-based authorization

---

## 📅 Booking Service

**Responsibilities**

- Appointment Booking
- Booking Lifecycle Management
- Reservation Management
- Booking Confirmation
- Booking Status Management
- JWT validation and role-based authorization
- Orchestrate Communication Between Doctor Service and Payment Service

---

## 💳 Payment Service

**Responsibilities**

- Stripe Checkout Session Creation
- Stripe Webhook Processing
- Persist Payment Records
- Payment Status Management
- Trigger Booking Confirmation

---

## 🔍 Eureka Server

**Responsibilities**

- Service Registration
- Service Discovery
- Dynamic Service Lookup

---

# 🔄 System Workflows

The following workflow diagrams illustrate the complete appointment booking lifecycle implemented across the microservices.

---

# 1️⃣ Booking Orchestration Flow

The Booking Service acts as the orchestration layer by coordinating interactions between the Doctor Service and the Payment Service.

### Highlights

- Patient initiates appointment booking.
- Doctor Service reserves the appointment slot.
- Booking Service creates the booking.
- Reservation ID is stored by both the Doctor Service and the Booking Service.
- Payment Service creates the Stripe Checkout Session.

<p align="center">
  <img src="docs/architecture/02-booking-orchestration-flow.png"
       alt="Booking Orchestration Flow"
       width="1000">
</p>

---

# 2️⃣ Payment Success Flow

After a successful payment, Stripe sends a webhook event to the Payment Service, which initiates booking confirmation.

### Highlights

- Stripe Webhook received.
- Payment Service initiates booking confirmation.
- Booking Service initiates slot confirmation.
- Doctor Service confirms the reserved appointment slot.
- Booking Service updates the booking status to **CONFIRMED**.
- Slot status becomes **BOOKED**.

<p align="center">
  <img src="docs/architecture/03-payment-success-flow.png"
       alt="Payment Success Flow"
       width="1000">
</p>

---

# 3️⃣ Payment Confirmation Failure Flow

If booking confirmation fails after a successful payment, the system performs compensation to maintain consistency.

### Highlights

- Booking confirmation fails.
- Booking Service requests Doctor Service to release the reserved slot.
- Doctor Service releases the appointment slot.
- Booking status becomes **FAILED**.
- Slot status becomes **AVAILABLE**.

<p align="center">
  <img src="docs/architecture/04-payment-confirmation-failure-flow.png"
       alt="Payment Confirmation Failure Flow"
       width="1000">
</p>

---

# 4️⃣ Reservation Timeout Scheduler

If payment is not completed before the reservation timeout expires, the scheduler automatically releases the reserved appointment slot.

### Highlights

- Scheduler identifies expired blocked slots.
- Slot status changes from **BLOCKED → AVAILABLE**.
- Doctor Service invokes Booking Service's internal `statusUpdate(reservationId)` API.
- Booking status becomes **FAILED**.

<p align="center">
  <img src="docs/architecture/05-reservation-timeout-scheduler.png"
       alt="Reservation Timeout Scheduler"
       width="1000">
</p>


# ⏰ Scheduler Design

The application uses **Spring Scheduler** to automate time-dependent operations that maintain appointment slot consistency and booking integrity. These background jobs execute independently of user requests and ensure that slot and booking statuses remain synchronized across microservices.

The Doctor Service implements two scheduled operations.

| Scheduler | Purpose |
|-----------|---------|
| `releaseBlockedSlots()` | Releases reserved appointment slots whose reservation timeout has expired. |
| `updateSlotStatus()` | Updates appointment slot status after the scheduled appointment time has passed. |

---

# 5️⃣ Reservation Status Update (AVAILABLE → EXPIRED)

The `updateSlotStatus()` scheduler automatically marks appointment slots as **EXPIRED** when their scheduled time has passed without being booked.

### Highlights

- Scheduler identifies expired available appointment slots.
- Slot status changes from **AVAILABLE → EXPIRED**.
- No inter-service communication is required.
- Expired slots are no longer available for booking.

<p align="center">
  <img src="docs/architecture/06A-appointment-expiry-available-expired.png"
       alt="AVAILABLE to EXPIRED Scheduler"
       width="1000">
</p>

---

# 6️⃣ Reservation Status Update (BOOKED → COMPLETED)

The `updateSlotStatus()` scheduler automatically marks completed appointments after their scheduled appointment time has passed.

### Highlights

- Scheduler identifies completed appointments.
- Slot status changes from **BOOKED → COMPLETED**.
- Doctor Service invokes Booking Service's internal `statusUpdate(reservationId)` API.
- Booking status becomes **COMPLETED**.

<p align="center">
  <img src="docs/architecture/06B-appointment-expiry-booked-completed.png"
       alt="BOOKED to COMPLETED Scheduler"
       width="1000">
</p>

---

# 🔐 Security Architecture

Security is implemented using **Spring Security** and **JSON Web Tokens (JWT)**. The application differentiates between **external user authentication** and **internal service-to-service authentication**, ensuring secure communication while maintaining a stateless architecture.

---

# 7️⃣ External JWT Authentication

Patients and doctors authenticate through the **Auth Service**.

### Authentication Flow

1. User logs in through the Auth Service.
2. Auth Service generates a JWT containing the user's identity and role.
3. The client sends the JWT in the `Authorization` header.
4. The receiving microservice validates the JWT locally using the shared secret.
5. If the token does **not** contain `ROLE_INTERNAL_SERVICE`, the microservice calls the Auth Service's internal `/checkBlacklist` API.
6. If the token is valid and not blacklisted, the request is authorized according to the user's role.

<p align="center">
  <img src="docs/architecture/07A-external-jwt-authentication.png"
       alt="External JWT Authentication"
       width="1000">
</p>

---

# 8️⃣ Internal Service Authentication

Communication between microservices is secured using **short-lived internal JWTs**.

Each business microservice independently generates an internal JWT before invoking another protected microservice through OpenFeign.

### Authentication Flow

1. A microservice initiates an internal request using OpenFeign.
2. A `RequestInterceptor` generates a short-lived internal JWT.
3. The JWT contains the authority `ROLE_INTERNAL_SERVICE`.
4. The token is automatically attached to the outgoing request.
5. The receiving microservice validates the JWT locally.
6. Since the token contains `ROLE_INTERNAL_SERVICE`, blacklist verification is skipped.
7. The request is authorized to access protected internal APIs.

<p align="center">
  <img src="docs/architecture/07B-internal-service-authentication.png"
       alt="Internal JWT Authentication"
       width="1000">
</p>

---

# 9️⃣ User Logout Flow

The application supports secure logout through **token blacklisting**.

### Logout Flow

1. User requests logout.
2. Auth Service stores the JWT in the blacklist repository.
3. Logout completes successfully.

Any future request using the same external JWT will be rejected during blacklist verification.

<p align="center">
  <img src="docs/architecture/08A-logout-token-blacklisting.png"
       alt="User Logout Flow"
       width="1000">
</p>

---

# 🔟 Blacklisted Token Verification

Before processing requests authenticated with an external JWT, protected microservices verify whether the token has been blacklisted.

### Verification Flow

1. JWT is validated locally.
2. Since the token is an external user token, the microservice invokes Auth Service's internal `/checkBlacklist` API.
3. If the token exists in the blacklist repository:
    - Auth Service returns **401 Unauthorized**.
    - The protected microservice immediately returns **401 Unauthorized** to the client.
4. If the token is not blacklisted, request processing continues.

Internal JWTs (`ROLE_INTERNAL_SERVICE`) are **not** checked against the blacklist because they are generated only by trusted microservices and are never issued to external users.

<p align="center">
  <img src="docs/architecture/08B-blacklist-check-failure.png"
       alt="Blacklisted Token Verification"
       width="1000">
</p>

# 🗄️ Database Design

The Healthcare Appointment Booking System follows the **Database-per-Service** pattern, where each microservice owns and manages its own database schema. Services never access another service's database directly. Instead, they communicate through secure REST APIs using OpenFeign.

This architecture promotes:

- Loose coupling
- Independent deployment
- Better scalability
- Clear ownership of business data
- Independent database evolution

---

## 🔐 Auth Service Database

**Database**

`auth_service_db`

### Primary Entities

- User
- BlacklistedToken

### Responsibilities

- Store user credentials
- Authenticate users
- Generate JWTs
- Store blacklisted tokens
- Verify blacklisted tokens

---

## 👨‍⚕️ Doctor Service Database

**Database**

`doctor_service_db`

### Primary Entities

- Doctor
- DoctorAppointmentSchedule
- TimeSlot
- State
- City
- Area

### Responsibilities

- Store doctor profiles
- Manage appointment schedules
- Manage appointment slots
- Maintain slot lifecycle

---

## 🧑 Patient Service Database

**Database**

`patient_service_db`

### Primary Entities

- Patient
- State
- City
- Area

### Responsibilities

- Store patient profiles
- Store location hierarchy
- Manage patient address information
- Provide patient details to authorized internal services

---

## 📅 Booking Service Database

**Database**

`booking_service_db`

### Primary Entities

- Booking

### Responsibilities

- Store bookings
- Maintain booking lifecycle
- Store reservation IDs
- Coordinate appointment booking workflow

---

## 💳 Payment Service Database

**Database**

`payment_service_db`

### Primary Entities

- Payment

### Responsibilities

- Store payment records
- Maintain payment status
- Store Stripe payment information

---

# Database Communication

Every microservice owns its own database.

Services communicate **only through protected REST APIs**.

```text

Booking Service
        │
        ├────────► Doctor Service
        │
        ├────────► Patient Service
        │
        ├────────► Payment Service

```

No microservice directly accesses another service's database.

---

# 📚 REST API Documentation

The application exposes RESTful APIs for authentication, doctor management, patient management, appointment booking, payment processing, and secure inter-service communication.

---

# 🔐 Auth Service

## Public APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/auth/register` | Register a new user | Public |
| POST | `/api/v1/auth/login` | Authenticate user and generate JWT | Public |
| POST | `/api/v1/auth/logout` | Logout user and blacklist JWT | Authenticated |

### Internal APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/internal/auth/checkBlacklist` | Verify whether a JWT has been blacklisted | Internal Service |

---

# 👨‍⚕️ Doctor Service

## Doctor APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/doctor` | Create doctor profile | Doctor |
| GET | `/api/v1/doctor/me` | Get logged-in doctor profile | Doctor |
| PUT | `/api/v1/doctor/update/{id}` | Update doctor profile | Doctor |
| PUT | `/api/v1/doctor/addSlots` | Add appointment slots | Doctor |

## Patient APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/v1/doctor/search` | Search doctors | Patient |
| GET | `/api/v1/doctor/{id}` | Get doctor details | Patient, Doctor |
| GET | `/api/v1/doctor/{id}/schedules` | Get doctor's schedules | Patient, Doctor |

### Internal APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/v1/internal/doctor/{id}` | Get doctor by doctor ID | Internal Service |
| GET | `/api/v1/internal/doctor/booking/{userId}` | Get doctor by user ID | Internal Service |
| PUT | `/api/v1/internal/doctor/reserve` | Reserve appointment slot | Internal Service |
| PUT | `/api/v1/internal/doctor/confirm` | Confirm appointment slot | Internal Service |
| PUT | `/api/v1/internal/doctor/release` | Release appointment slot | Internal Service |

---

# 🧑 Patient Service

## Patient APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/patient` | Create patient profile | Patient |
| GET | `/api/v1/patient/me` | Get logged-in patient profile | Patient |
| PUT | `/api/v1/patient/{id}` | Update patient profile | Patient |

### Internal APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/v1/internal/patient/{id}` | Get patient by patient ID | Internal Service |
| GET | `/api/v1/internal/patient/booking/{userId}` | Get patient by user ID | Internal Service |

---

# 📅 Booking Service

## Patient APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/booking` | Reserve appointment and initiate payment | Patient |
| GET | `/api/v1/booking/myBookings` | Get patient's bookings | Patient |
| GET | `/api/v1/booking/{bookingId}` | Get booking details | Patient |

## Doctor APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/v1/booking/doctor/mySchedules` | Get doctor's scheduled appointments | Doctor |

### Internal APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/internal/booking/confirm` | Confirm booking | Internal Service |
| PUT | `/api/v1/internal/booking/statusUpdate` | Update booking status using reservation ID | Internal Service |

---

# 💳 Payment Service

## APIs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/payment/create` | Create Stripe Checkout Session | Internal Service |
| GET | `/api/v1/payment/status` | Get payment status | Internal Service |
| POST | `/api/v1/payment/webhook` | Process Stripe Webhook events | Stripe |

---

# 📂 Project Structure

```text
Clinic-OS/
│
├── auth-service/
├── booking-service/
├── doctor-service/
├── patient-service/
├── payment-service/
├── eureka-server/
│
├── docs/
│   ├── architecture/
│   └── screenshots/
│
├── README.md
├── LICENSE
└── .gitignore
```

Each microservice follows a layered architecture.

```text
Controller
    │
    ▼
Service
    │
    ▼
Repository
    │
    ▼
Database
```

### Common Packages

- controller
- service
- repository
- entity
- requestDto
- responseDto
- security
- config
- exception
- response

### Additional Packages (Where Applicable)

- client
- scheduler
- dto
- enums

# 🚀 Getting Started

Follow the steps below to set up and run the Healthcare Appointment Booking System locally.

---

## Prerequisites

Ensure the following software is installed before starting the application.

- Java 21
- Maven
- MySQL 8.x
- Git
- Stripe CLI (for webhook testing)

---

## Clone the Repository

```bash
git clone https://github.com/lokaranjan23/clinic-os.git

cd clinic-os
```

---

## Create Databases

Create separate MySQL databases for each microservice.

```text
auth_service_db

doctor_service_db

patient_service_db

booking_service_db

payment_service_db
```

---

## Configure Environment Variables

Configure the required environment variables for each microservice before starting the application.

Refer to the **Environment Variables** section below.

---

## Start the Services

Start the services in the following order.

1. Eureka Server
2. Auth Service
3. Doctor Service
4. Patient Service
5. Booking Service
6. Payment Service

After startup, verify that every service has successfully registered with Eureka.

---

## Configure Stripe Webhooks

Start the Stripe CLI.

```bash
stripe listen --forward-to http://localhost:<payment-service-port>/api/v1/payment/webhook
```

Copy the generated webhook signing secret and configure it as the Payment Service's `STRIPE_WEBHOOK_SECRET` environment variable.

---

## Verify Service Registration

Open the Eureka Dashboard.

```text
http://localhost:8761
```

Ensure every registered microservice is in the **UP** state.

---

## Test the Application

Typical application workflow:

1. Register a new user.
2. Login to obtain a JWT.
3. Create either a Doctor profile or a Patient profile based on the logged-in user's role.
4. Login using a Doctor account and add appointment slots.
5. Login using a Patient account.
6. Search for doctors.
7. View the selected doctor's available schedules.
8. Reserve an appointment.
9. Complete payment through Stripe Checkout.
10. Verify booking confirmation.
11. Test logout and token blacklisting.

---

# 🌍 Environment Variables

The application externalizes sensitive configuration using environment variables to keep secrets out of the source code and support different deployment environments.

---

## 🔐 Auth Service

| Variable | Description |
|----------|-------------|
| `DB_URL` | Database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET_KEY` | Secret key used for JWT generation and validation |

---

## 👨‍⚕️ Doctor Service

| Variable | Description |
|----------|-------------|
| `DB_URL` | Database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET_KEY` | Shared JWT secret key |

---

## 🧑 Patient Service

| Variable | Description |
|----------|-------------|
| `DB_URL` | Database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET_KEY` | Shared JWT secret key |

---

## 📅 Booking Service

| Variable | Description |
|----------|-------------|
| `DB_URL` | Database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET_KEY` | Shared JWT secret key |

---

## 💳 Payment Service

| Variable | Description |
|----------|-------------|
| `DB_URL` | Database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET_KEY` | Shared JWT secret key |
| `STRIPE_SECRET_KEY` | Stripe Secret API Key |
| `STRIPE_WEBHOOK_SECRET` | Stripe Webhook Signing Secret |

---

## Security Notes

- Never commit secrets or credentials to version control.
- Store sensitive configuration using environment variables.
- Use the same `JWT_SECRET_KEY` across all microservices.
- Configure Stripe credentials only in the Payment Service.
- Maintain separate databases for each microservice.

---

# 🚀 Future Enhancements

The following enhancements are planned to further improve scalability, resilience, maintainability, and user experience.

---

## 🔔 Notification Service

Introduce a dedicated Notification Service.

### Planned Features

- Booking confirmation notifications
- Appointment reminder notifications
- Appointment cancellation notifications
- Payment success notifications
- Payment failure notifications
- Email notifications
- SMS notifications

---

## 📡 Apache Kafka Integration

Introduce event-driven communication between microservices.

### Planned Use Cases

- Booking Created events
- Payment Success events
- Payment Failure events
- Booking Confirmed events
- Appointment Completed events
- Notification events

---

## ⚡ Redis Integration

Improve application performance through distributed caching.

### Planned Use Cases

- Cache doctor search results
- Cache doctor profiles
- Cache appointment schedules
- Cache frequently accessed location data (State, City, Area)

---

## 🌐 API Gateway

Introduce an API Gateway as the single entry point for client requests.

### Planned Features

- Centralized request routing
- Authentication
- Rate limiting
- Request logging
- CORS management

---

## 🐳 Docker Support

- Dockerize each microservice
- Docker Compose for local development

---

## ☸️ Kubernetes Deployment

- Kubernetes Deployments
- Services
- ConfigMaps
- Secrets
- Horizontal Pod Autoscaling

---

## 📊 Monitoring & Observability

- Micrometer Metrics
- Centralized Logging
- Distributed Tracing
- Health Monitoring Dashboards

---

## 🧹 Blacklisted Token Cleanup

Implement automatic cleanup of expired blacklisted tokens.

---

## ⚡ Scheduler Optimization

Optimize scheduler communication by batching reservation status updates between the Doctor Service and Booking Service.

---

## 🏗️ Booking Ownership Refinement

Move reservation expiration ownership from the Doctor Service to the Booking Service to improve domain ownership and reduce inter-service coordination.

---

## 🧪 Testing & Quality Assurance

- Unit Testing
- Integration Testing
- API Testing
- Performance Testing
- Increased Code Coverage

---

# 📄 License

This project is licensed under the **MIT License**.

See the `LICENSE` file for more details.

---

#  Acknowledgements

This project was built using the following technologies and frameworks:

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Spring Cloud OpenFeign
- Netflix Eureka
- Stripe Checkout
- Stripe Webhooks
- MySQL
- Maven

Special thanks to the open-source community for providing the tools and frameworks that made this project possible.