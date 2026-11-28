# EduPulse Student Management Services

EduPulse is a Spring Boot microservices demo for student, attendance and result records. Eureka provides service discovery, the API gateway provides the public entry point, and the authentication service issues JWTs.

## Services

| Service | Port | Registry name | Main routes |
| --- | ---: | --- | --- |
| Eureka server | 8761 | `eureka-server` | `http://localhost:8761` |
| API gateway | 8080 | `api-gateway` | Routes below |
| Student service | 8081 | `student-service` | `/students` |
| Attendance service | 8082 | `attendance-service` | `/attendance` |
| Result service | 8083 | `result-service` | `/results` |
| Auth service | 8084 | `auth-service` | `/auth/login` |

All six applications are Spring Boot services. The gateway is the public API entry point, Eureka tracks service instances, and the three data services each own a separate PostgreSQL database.

```mermaid
flowchart LR
    Client --> Gateway[API Gateway :8080]
    Gateway --> Auth[Auth Service :8084]
    Gateway --> Student[Student Service :8081]
    Gateway --> Attendance[Attendance Service :8082]
    Gateway --> Result[Result Service :8083]
    Attendance --> Student
    Gateway -. service lookup .-> Eureka[Eureka :8761]
    Attendance -. service lookup .-> Eureka
    Student --> StudentDB[(edupulse_student)]
    Attendance --> AttendanceDB[(edupulse_attendance)]
    Result --> ResultDB[(edupulse_result)]
```

## Run and demo from Spring Tool Suite

For an instructor demo from Spring Tool Suite (STS), run PostgreSQL separately and start each Spring Boot application from its main class.

1. Start your local PostgreSQL server. This project expects `localhost:5432`, username `postgres`, and password `root` by default.
2. In pgAdmin, connect to the server, open Query Tool on the default `postgres` database, and run these statements one at a time:

   ```sql
   CREATE DATABASE edupulse_student;
   CREATE DATABASE edupulse_attendance;
   CREATE DATABASE edupulse_result;
   ```

   If the databases already exist, skip this step. Hibernate creates the service tables when each data service starts.
3. In STS, choose **File → Import → Maven → Existing Maven Projects**. Import these six folders: `eureka-server`, `student-service`, `attendance-service`, `result-service`, `auth-service`, and `api-gateway`. If importing the project root detects more than these six projects, import each service folder separately.
4. Make sure STS uses Java 17. For each project, choose **Maven → Update Project** if STS reports missing dependencies.
5. Start the application main classes in this order using **Run As → Spring Boot App**:

   | Order | Project | Main class | Port |
   | ---: | --- | --- | ---: |
   | 1 | `eureka-server` | `EurekaServerApplication` | 8761 |
   | 2 | `student-service` | `StudentServiceApplication` | 8081 |
   | 3 | `attendance-service` | `AttendanceServiceApplication` | 8082 |
   | 4 | `result-service` | `ResultServiceApplication` | 8083 |
   | 5 | `auth-service` | `AuthServiceApplication` | 8084 |
   | 6 | `api-gateway` | `ApiGatewayApplication` | 8080 |

6. Wait until each STS Console shows `Started ...Application`. Open `http://localhost:8761` and show Eureka has registered the gateway and four backend services.
7. Use Postman at `http://localhost:8080` to log in, create a student, look up the student through attendance, then add attendance and result records. The full request flow is in [Example gateway flow](#example-gateway-flow).

While presenting from STS, don't also start Docker Compose; both launch the same applications and use the same ports.

## Optional: run the complete system with Docker Compose

Docker Compose starts PostgreSQL, Eureka, all services, and the gateway. It waits for database and application health checks before starting dependent services.

```powershell
docker compose up --build
```

Open `http://localhost:8080` for the gateway and `http://localhost:8761` for the Eureka dashboard. Compose uses the requested local PostgreSQL settings (`postgres` / `root`) and creates the three databases on the first start. Set `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and auth credential variables before starting to override the demo defaults. The SQL initializer runs only when PostgreSQL creates a new data volume.

To stop the services while retaining database data, run `docker compose down`. To also erase the local PostgreSQL volume and its records, run `docker compose down --volumes`.

To demonstrate Eureka registration and load balancing across two student-service instances, run `docker compose up --build --scale student-service=2`. The gateway continues to use `http://localhost:8080`; Compose assigns each backend instance an available host port.

## Deploy on Render

The root [`render.yaml`](render.yaml) defines the Render Blueprint for this project. Push the repository to GitHub or another Git provider, then in Render choose **New → Blueprint** and connect that repository. Review the resources and costs before applying the Blueprint. It places the API gateway on a public URL and keeps Eureka, auth, and the three data services private. All services and databases are placed in Singapore.

The Blueprint creates three managed PostgreSQL databases and uses Render-generated database credentials. Render also generates a shared JWT secret. During the first Blueprint setup, provide values for `ADMIN_PASSWORD` and `USER_PASSWORD` when prompted. After deployment, use the gateway service's Render URL for API requests. The gateway uses Render's Free plan and can sleep after 15 minutes without traffic. The five private services and three persistent databases use paid plans; at current rates the configured plans total about $53 USD per month before any usage overages. See [Render pricing](https://render.com/pricing) for current rates.

## Local configuration

The checked-in defaults are for a local classroom demo. Set these environment variables before starting services if you need different credentials or are running beyond a local demo:

| Variable | Used by | Local default |
| --- | --- | --- |
| `JWT_SECRET` | Auth service and gateway | `EduPulseDevOnlySecretChangeMe2026-32bytes` |
| `ADMIN_USERNAME` | Auth service | `admin` |
| `ADMIN_PASSWORD` | Auth service | `admin123` |
| `USER_USERNAME` | Auth service | `user` |
| `USER_PASSWORD` | Auth service | `user123` |
| `EUREKA_SERVER_HOST` | Eureka clients | `localhost` |
| `EUREKA_SERVER_PORT` | Eureka clients | `8761` |
| `DB_HOST` | Student, attendance, result services | `localhost` |
| `DB_PORT` | Student, attendance, result services | `5432` |
| `DB_NAME` | Each data service | Service-specific database name |
| `DB_USERNAME` | Student, attendance, result services | `postgres` |
| `DB_PASSWORD` | Student, attendance, result services | `root` |

`JWT_SECRET` must be the same for auth and gateway and contain at least 32 UTF-8 bytes. Use a unique secret and database credentials for any shared or deployed environment. The student, attendance and result services use PostgreSQL databases named `edupulse_student`, `edupulse_attendance` and `edupulse_result`. Create those databases in PostgreSQL before starting the services; `scripts/postgres-init.sql` contains the database creation statements. The application tables are created or updated by Hibernate. Each service URL can be changed in that service's `application.properties`.

## Example gateway flow

1. Request a token from `POST http://localhost:8080/auth/login` with JSON `{"username":"admin","password":"admin123"}`.
2. Send the returned token as `Authorization: Bearer <token>` on requests to `/students`, `/attendance` and `/results`.
3. The gateway allows reads for valid tokens. `POST`, `PUT`, `PATCH` and `DELETE` require the `ADMIN` role claim. The local `admin` account receives `ADMIN`; the local `user` account receives `USER` and can only read.
4. For a cross-service discovery demonstration, call `GET /attendance/student-details/{studentId}` through the gateway. Attendance resolves `student-service` through Eureka and the Spring Cloud LoadBalancer.

Invalid or expired tokens receive `401`; valid tokens without permission for a write receive `403`; request validation errors receive `400`; missing records receive `404`. Unexpected server errors are logged by the service and return a generic message.

## API route summary

| Service | Route | Operations |
| --- | --- | --- |
| Auth | `/auth/login` | `POST` credentials to receive a JWT |
| Students | `/students` and `/students/{id}` | `POST`, `GET`, `PUT`, `DELETE` |
| Attendance | `/attendance` and `/attendance/{id}` | `POST`, `GET` (optional `date` filter), `PUT`, `DELETE` |
| Attendance | `/attendance/student/{studentId}` | `GET` records for a student |
| Attendance | `/attendance/student-details/{studentId}` | `GET` student details through Eureka |
| Results | `/results` and `/results/{id}` | `POST`, `GET`, `PUT`, `DELETE` |
| Results | `/results/student/{studentId}` | `GET` results for a student |

## Tests

Run `powershell -ExecutionPolicy Bypass -File .\scripts\test-all.ps1` to execute all six test suites, or run `mvnw.cmd test` from an individual service directory. Tests cover application startup, student/attendance/result API behavior, validation, auth outcomes, JWT role checks, public health checks, and the attendance service's response when student-service is unavailable. Unit tests use H2 in-memory databases and disable Eureka registration. Run the end-to-end smoke check below with the full Compose stack running to verify real service registration, gateway routing, and database-backed requests.

## Design and reliability notes

- Each data service owns its schema and database. Attendance stores a student ID and resolves student details through the student-service API instead of reaching into the student database.
- Eureka keeps service locations out of API routes. Each replica registers with a unique instance ID; the gateway and attendance client use service names, so Spring Cloud LoadBalancer can choose a registered instance when a service has multiple replicas.
- The gateway checks signed JWTs and requires the `ADMIN` role for writes. Health endpoints are available without a token so Docker and operators can check service readiness.
- The attendance-to-student HTTP call has a 3-second connection timeout and a 5-second response timeout. A failed downstream call returns `503 Service Unavailable`, and the application logs avoid exposing internal exception details to clients.
- Health checks and graceful shutdown improve restart behavior. Compose currently starts one instance of each service; Eureka and the load balancer support scaling the stateless services when capacity is needed.
- Hibernate creates or updates tables for this local demo. For a production deployment, use versioned schema migrations and external secret management. Switching the connection settings does not copy any existing MySQL records.

## Review demonstration

Start PostgreSQL and all six Spring applications, then run `powershell -ExecutionPolicy Bypass -File .\scripts\review2-smoke.ps1` from the project folder. The script checks that the gateway blocks unauthenticated requests, logs in, creates student/attendance/result records through the gateway, and verifies that attendance discovers the student service through Eureka. It uses the local demo credentials unless `-Username` and `-Password` are supplied. The created demo records remain in the configured databases.
