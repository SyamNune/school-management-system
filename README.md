# School Management System - Microservices Architecture

Complete, cloud-ready **Spring Boot 3.3.4** & **Spring Cloud (2023.0.3)** microservices backend for School Management, featuring **Service Discovery (Eureka)**, **API Gateway with JWT + RBAC**, **OpenFeign Inter-Service Communication**, **Jakarta Bean Validation**, **Docker & Docker Compose**, **Terraform IaC**, and **JUnit 5 + AssertJ + Spring Boot Test** suites.

---

## 1. Microservices & Port Matrix

| Service | Port | Database | Description |
|:---|:---:|:---|:---|
| **`eureka-server`** | `8761` | None | Netflix Eureka Service Discovery Registry |
| **`api-gateway`** | `8080` | None | Single entry point, JWT & expiration verification, RBAC filter, `lb://` routing |
| **`auth-service`** | `8083` | `school_auth_db` | User registration, login, BCrypt hashing, HS256 JWT generation |
| **`student-service`** | `8081` | `school_student_db` | Student CRUD, validation, search by name, filter by class |
| **`attendance-service`**| `8082` | `school_attendance_db` | Attendance tracking, OpenFeign student check, percentage summary |
| **`result-service`** | `8084` | `school_result_db` | Marks recording, OpenFeign student check, automated grade (`A+`–`F`) & summary |
| **`report-service`** *(New)* | `8085` | `school_report_db` | **Academic Report & Exam Eligibility Aggregator** (calls Student, Attendance & Result via OpenFeign) |

---

## 2. New Feature: Academic Report & Exam Eligibility (`report-service`)

* Aggregates data across **3 microservices** (`STUDENT-SERVICE`, `ATTENDANCE-SERVICE`, `RESULT-SERVICE`) using declarative OpenFeign clients.
* Automatically computes:
  * **Exam Eligibility:** `ELIGIBLE` (`attendance >= 75%`) vs `DETAINED` (`attendance < 75%`).
  * **Academic Standing:** `MERIT_SCHOLARSHIP` (`marks >= 85%` and `attendance >= 85%`), `GOOD_STANDING`, `REGULAR`, or `AT_RISK`.
* Protected by API Gateway RBAC (`POST/DELETE` restricted to `ADMIN` and `TEACHER`; `GET` allowed for all authenticated roles).

---

## 3. Cloud Deployment (Docker & Terraform IaC)

### Option A: Local / Server Docker Compose
```bash
docker compose up -d --build
```
* Launches MySQL 8.0 (auto-initializing all 5 databases via [`init-databases.sql`](file:///c:/SOA/school-management-system/init-databases.sql)), Eureka Server, all 6 business/gateway containers, and exposes the API Gateway on port `8080`.

### Option B: AWS Infrastructure via Terraform (`terraform/`)
```bash
cd terraform
terraform init
terraform plan
terraform apply
```
* Provisions an AWS VPC, Public Subnet, Internet Gateway, Security Group (`8080`, `8761`, `22`), and Ubuntu EC2 host that automatically clones and boots the full Docker Compose stack.
* Outputs accessible `api_gateway_url` and `eureka_dashboard_url`.

---

## 4. Testing & Validation

* **Unit, Integration & Contract Tests:** Every service includes JUnit 5 + Mockito + AssertJ unit tests, `@SpringBootTest` + `@AutoConfigureMockMvc` + H2 integration tests, and OpenFeign `StudentClientContractTest` suites.
* **Postman Collection:** Import [`School_Management_System.postman_collection.json`](file:///c:/SOA/school-management-system/School_Management_System.postman_collection.json) (40 automated requests covering Auth, CRUD, OpenFeign integration, Report Card & Eligibility, RBAC `403`, Expired JWT `401`, and Bean Validation `400`).
