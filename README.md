# MediQueue — Smart Hospital Appointment & Queue Management System

A full-stack project: **Spring Boot** backend (REST API, JWT auth, JPA/H2) + **React** frontend (Vite).

## Problem it solves
Patients face unpredictable waits because bookings don't account for real-time
availability or emergency walk-ins. This system gives patients live slot booking,
doctors a manageable queue (including safe emergency insertion), and admins
hospital-wide visibility — while preventing double-booking under concurrent requests.

## What's implemented
- JWT authentication with three roles: **PATIENT**, **DOCTOR**, **ADMIN**
- Patients: browse doctors, view live availability, book/cancel appointments, view history
- Doctors: publish availability slots, view today's queue, mark completed/no-show,
  insert an **emergency walk-in** (auto-shifts every later slot that day)
- Admins: hospital-wide analytics dashboard, doctor directory
- **Concurrency safety**: `DoctorSlot` uses `@Version` (optimistic locking) — if two
  patients race to book the same slot, the second request gets a clean 409 Conflict
  instead of a double-booking
- **Idempotent booking**: client sends a UUID `idempotencyKey`; retried requests
  (e.g. from a network timeout) return the original booking instead of creating a duplicate
- Global exception handling with clean JSON error responses

## Tech stack
- **Backend:** Java 17, Spring Boot 3.3 (Web, Security, Data JPA, Validation), JWT (jjwt), H2 in-memory DB, Lombok, Maven
- **Frontend:** React 18, React Router, Axios, Vite

---

## Running the backend

Requires **Java 17+** and **Maven**.

```bash
cd backend
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. An H2 console is available at
`http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:hospitaldb`, user `sa`, no password) —
useful for peeking at the data while testing.

> The database is in-memory and resets every restart. To use PostgreSQL instead, add the
> `postgresql` driver dependency to `pom.xml` and update `application.properties`
> (`spring.datasource.url`, username/password, and set
> `spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect`).

## Running the frontend

Requires **Node.js 18+**.

```bash
cd frontend
npm install
npm run dev
```

Opens on `http://localhost:5173` and proxies `/api/*` calls to the backend at `:8080`
(see `vite.config.js`). Make sure the backend is running first.

---

## Trying it out

1. Register a **Doctor** account (pick a specialization).
2. Log in as that doctor → **Doctor Portal** → add a few availability slots for today/tomorrow.
3. Register a **Patient** account in a separate browser/incognito window.
4. As the patient: **Find Doctors** → open the doctor → book a slot.
5. Back in the doctor portal, mark it **Complete** or insert an **Emergency walk-in**
   and watch the later slots shift.
6. Register an **Admin** account → **Admin Dashboard** to see hospital-wide stats.

### Testing the concurrency guarantee
Open the same slot's booking request from two tabs/clients at nearly the same time
(or script two simultaneous `POST /api/appointments/book` calls with the same `slotId`
but different `idempotencyKey`s). One succeeds; the other receives
`409 Conflict — "This slot was just booked by someone else."`

---

## API overview

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | public | Create account |
| POST | `/api/auth/login` | public | Get JWT |
| GET | `/api/doctors` | public | List/search doctors |
| GET | `/api/doctors/{id}/slots` | public | Doctor's open slots |
| POST | `/api/appointments/book` | patient | Book a slot (idempotent) |
| PATCH | `/api/appointments/{id}/cancel` | patient | Cancel own appointment |
| GET | `/api/appointments/mine` | patient | Booking history |
| POST | `/api/doctor/slots` | doctor | Publish availability |
| GET | `/api/doctor/queue` | doctor | Today's slot queue |
| GET | `/api/doctor/appointments` | doctor | All own appointments |
| PATCH | `/api/doctor/appointments/{id}/complete` | doctor | Mark completed (+ notes) |
| PATCH | `/api/doctor/appointments/{id}/no-show` | doctor | Mark no-show |
| POST | `/api/doctor/emergency-walk-in` | doctor | Insert walk-in, shift later slots |
| GET | `/api/admin/analytics` | admin | Hospital-wide stats |
| GET | `/api/admin/doctors` | admin | Doctor directory |

Send the JWT as `Authorization: Bearer <token>` on protected routes.

---

## Suggested next steps / stretch goals
- Swap H2 for PostgreSQL and containerize with Docker Compose
- Email notifications (Spring Mail) on booking/cancellation
- Doctor "on leave" reassignment flow for admins
- Rate-limit booking endpoints per user
- Swagger/OpenAPI docs (`springdoc-openapi`)
- Unit/integration tests with Testcontainers for the concurrency logic
