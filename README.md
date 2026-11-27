# CarePoint OPD Management System

CarePoint is a demo-ready outpatient department (OPD) management MVP for a Java Developer Intern assignment. It provides a dashboard and workflows for registering patients, booking appointments, recording consultations, and reviewing a patient's completed consultation history.

> **Assignment/demo use only.** The application does not include authentication or authorization and is not designed for real patient data or clinical use. Use fictional data for demonstrations.

## Problem statement

Small outpatient clinics need a simple way to keep patient contact details, appointment schedules, and consultation notes together. Separate paper or spreadsheet records can make it difficult to find a patient's information and follow a visit from booking through consultation. This MVP provides a single interface for those basic workflows and stores the records in MySQL.

## Key features

- **Dashboard:** Live counts for registered patients, today's appointments, and appointments awaiting consultation, plus today's schedule and links to the main tasks.
- **Patient management:** Register patients with name, gender, age, and phone number; view the patient directory; search by name or phone number.
- **Appointment management:** Book an appointment for a registered patient with a doctor name and future date/time; view today's appointments.
- **Consultation management:** Select an appointment that does not already have a consultation; record blood pressure, temperature, and notes; mark the consultation complete.
- **Consultation history:** Select a patient and view their completed consultations.
- **Validation and feedback:** Reactive Forms, required-field and range validation, loading indicators, and success/error messages.
- **REST API:** Patient CRUD and search, appointment listing and scheduling, and consultation completion and history endpoints. Some API operations (such as updating/deleting patients) are not exposed as UI controls.

## Technology stack

| Area | Technologies |
|---|---|
| Backend | Java 17 source compatibility, Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA, Jakarta Bean Validation |
| Persistence | MySQL 8+, MySQL Connector/J |
| Frontend | Angular 20, TypeScript, RxJS, Angular Reactive Forms, `HttpClient` |
| Build and tests | Maven Wrapper, npm, H2 for backend integration tests, Vitest for frontend unit tests |

## System architecture

```text
Browser (Angular)
  Dashboard and feature components
       │ Angular services / HttpClient (JSON)
       ▼
Spring Boot REST API
  Controller → Service → Repository → JPA Entity
       │
       ▼
     MySQL
```

- The Angular standalone application contains Dashboard, Patients, Appointments, and Consultations views. Each module calls the backend through an Angular service.
- The Spring Boot backend separates controllers, DTOs, services, repositories, entities, configuration, and exception handling.
- JPA maps appointments to patients and consultations to appointments. A consultation is unique to an appointment.
- Request DTOs validate incoming data. A global exception handler returns structured errors for validation failures, missing records, and conflicts.
- The development API base URL is `http://localhost:8081/api`. CORS allows the Angular development origins `http://localhost:4200` and `http://127.0.0.1:4200`.

## Prerequisites

- JDK 17 or newer. The project compiles for Java 17.
- Node.js 20.19+ or 22.12+ with npm.
- MySQL Server 8+ and MySQL Workbench (or an equivalent SQL client).
- Internet access for the first Maven Wrapper and npm dependency downloads.

Global Maven and Angular CLI installations are not required. The backend includes `mvnw.cmd`, and the frontend uses its local Angular CLI.

## Database setup with MySQL Workbench

1. Start the local MySQL Server and open MySQL Workbench.
2. Connect to your local MySQL instance.
3. Open the repository's [`database/setup.sql`](database/setup.sql) in a SQL tab.
4. Execute the script using Workbench's lightning-bolt **Execute** control.
5. Refresh the **SCHEMAS** panel and confirm that `opd_management` exists.
6. Use a MySQL account that can access this database. Configure its username and password in the backend terminal environment; do not commit credentials to source control.

The backend's datasource settings are in [`backend/src/main/resources/application.properties`](backend/src/main/resources/application.properties). `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `SERVER_PORT` can be supplied as environment variables. The default JDBC URL targets `localhost:3306/opd_management`; Hibernate uses `ddl-auto=update` to update the application's tables at startup.

## Run locally (Windows PowerShell)

Open two PowerShell terminals at the project root.

### Backend

```powershell
Set-Location .\backend
$env:DB_URL = 'jdbc:mysql://localhost:3306/opd_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = 'REPLACE_WITH_YOUR_LOCAL_MYSQL_PASSWORD'
.\mvnw.cmd spring-boot:run
```

Replace the sample username/password with your local MySQL credentials. The backend listens on port `8081` by default; override it with `SERVER_PORT` if needed.

### Frontend

```powershell
Set-Location .\frontend
npm ci
npm start
```

Open [http://localhost:4200](http://localhost:4200). The frontend calls the API at `http://localhost:8081/api`.

## API endpoints

All endpoints are under `/api`, use JSON request/response bodies, and return ISO-8601 local date-time values for appointments and consultation timestamps. `search` on the patient list matches patient name or phone number.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/patients` | Register a patient (`201 Created`) |
| `GET` | `/api/patients` | List patients |
| `GET` | `/api/patients?search={term}` | Search patients by name or phone |
| `GET` | `/api/patients/{id}` | Get a patient |
| `PUT` | `/api/patients/{id}` | Update a patient |
| `DELETE` | `/api/patients/{id}` | Delete a patient (`204 No Content`; linked records can prevent deletion) |
| `POST` | `/api/appointments` | Book an appointment (`201 Created`) |
| `GET` | `/api/appointments` | List all appointments |
| `GET` | `/api/appointments/today` | List today's appointments |
| `GET` | `/api/appointments/available` | List appointments without a completed consultation |
| `GET` | `/api/appointments/{id}` | Get an appointment |
| `DELETE` | `/api/appointments/{id}` | Delete an appointment without a consultation |
| `POST` | `/api/consultations` | Complete an appointment (`201 Created`) |
| `GET` | `/api/consultations/patient/{patientId}` | List completed consultations for a patient |
| `GET` | `/api/consultations/appointment/{appointmentId}` | Get the consultation for an appointment |

### Request examples

Register a patient:

```json
{
  "name": "Ananya Sharma",
  "gender": "FEMALE",
  "age": 31,
  "phoneNumber": "+91 98765 43210"
}
```

Book an appointment (the date/time must be in the future):

```json
{
  "patientId": 1,
  "doctorName": "Dr. Mehta",
  "appointmentDateTime": "2030-01-15T10:30:00"
}
```

Complete a consultation:

```json
{
  "appointmentId": 1,
  "bloodPressure": "120/80",
  "temperature": 36.7,
  "notes": "Routine follow-up; stable."
}
```

The API validates required fields, gender values, phone number format, future appointment times, temperature range (`30`–`45` °C), and notes length (up to 2,000 characters). Handled errors use `400 Bad Request`, `404 Not Found`, or `409 Conflict` as appropriate.

## Project folder structure

```text
.
├── backend/
│   ├── mvnw.cmd
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/opd/management/
│       │   │   ├── config/       # CORS configuration
│       │   │   ├── controller/   # REST endpoints
│       │   │   ├── dto/          # API request/response records
│       │   │   ├── entity/       # JPA entities and gender enum
│       │   │   ├── exception/    # API errors and exception handling
│       │   │   ├── repository/   # Spring Data JPA repositories
│       │   │   ├── service/      # Business logic
│       │   │   └── OpdBackendApplication.java
│       │   └── resources/
│       │       └── application.properties
│       └── test/
│           ├── java/com/opd/management/OpdApiIntegrationTest.java
│           └── resources/application-test.properties
├── database/
│   └── setup.sql
└── frontend/
    ├── package.json
    ├── angular.json
    └── src/
        └── app/
            ├── appointments/
            ├── consultations/
            ├── core/             # API URL, typed models, error messages
            ├── dashboard/
            └── patients/
```

## Build and testing

### Backend

From the project root:

```powershell
Set-Location .\backend
.\mvnw.cmd clean test
```

The backend integration tests run against an isolated in-memory H2 database and cover patient validation/search/CRUD and the appointment-to-consultation workflow. **Latest verified result: 3 tests passed, 0 failures, 0 errors.**

### Frontend

```powershell
Set-Location .\frontend
npm ci
npm test
npm run build
```

**Latest verified result:** 4 Vitest tests passed; the Angular production build succeeded. The build reports non-blocking component stylesheet budget warnings. Production files are generated under `frontend\dist\frontend\browser`.

## Screenshots

Screenshots are not included yet. For an assignment submission, run the application with fictional data, capture the following screens, and add the actual image files to the repository:

1. Dashboard overview.
2. Patient directory showing registration and search.
3. Today's appointment schedule.
4. Completed consultation form and selected patient's consultation history.

Once added, replace this note with Markdown links to the actual screenshot files.
