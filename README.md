# 🏫 School Management System (Backend-Only Microservices)

A complete, production-grade **Backend-Only School Management System** developed using **Spring Boot 3.x, Spring Cloud, Netflix Eureka, Spring Cloud API Gateway, OpenFeign, Spring Security with JWT, and MySQL**.

---

## 📌 Architecture Overview

```
                         POSTMAN / CLIENT
                                |
                                v
                       API GATEWAY (:8080)
                                |
                                v
                       EUREKA SERVER (:8761)
                                |
          +---------------------+---------------------+
          |                     |                     |
          v                     v                     v
    AUTH SERVICE         STUDENT SERVICE       ATTENDANCE SERVICE
       (:8083)               (:8081)               (:8082)
          |                     |                     |
          v                     v                     |
       Auth DB              Student DB                |
                                                      |
                                                      | OpenFeign
                                                      |
                                                      +-------> Student Service
                         RESULT SERVICE
                             (:8084)
                                |
                                | OpenFeign
                                v
                         Student Service
                                |
                                v
                            Student DB
```

### 🗄️ Database Per Service Pattern
Each microservice owns its data exclusively. Services never touch other service databases directly:

* **Auth Service** ➔ `school_auth_db`
* **Student Service** ➔ `school_student_db`
* **Attendance Service** ➔ `school_attendance_db`
* **Result Service** ➔ `school_result_db`

---

## 🚀 Port Reference

| Service | Port | Database Schema | Description |
|---|---|---|---|
| **Eureka Server** | `8761` | — | Service discovery and registration registry |
| **API Gateway** | `8080` | — | Central gateway, route dispatcher, and JWT security filter |
| **Auth Service** | `8083` | `school_auth_db` | User registration, login, and JWT generation |
| **Student Service** | `8081` | `school_student_db` | Core student record management (CRUD, search, filters) |
| **Attendance Service**| `8082` | `school_attendance_db` | Attendance tracking & summaries (validates student via Feign) |
| **Result Service** | `8084` | `school_result_db` | Grade management & summary calculation (validates via Feign) |

---

## 🛠️ Step 1: MySQL Database Setup

Before running the services, open MySQL Workbench or command line and execute:

```sql
CREATE DATABASE IF NOT EXISTS school_auth_db;
CREATE DATABASE IF NOT EXISTS school_student_db;
CREATE DATABASE IF NOT EXISTS school_attendance_db;
CREATE DATABASE IF NOT EXISTS school_result_db;
```

---

## 🏃 Step 2: Running the Microservices in STS / Terminal

Always start the services in this specific sequence:

1. **`eureka-server`** (Wait until `http://localhost:8761` is accessible)
2. **`auth-service`**
3. **`student-service`**
4. **`attendance-service`**
5. **`result-service`**
6. **`api-gateway`**

After starting all services, visit [http://localhost:8761](http://localhost:8761). You should see all 5 instances registered with Eureka.

---

## 📮 Step 3: Testing with Postman

1. Open Postman.
2. Click **Import** and select `School_Management_System.postman_collection.json`.
3. Collection Variables are preconfigured for `baseUrl` (`http://localhost:8080`).

### Quick Testing Sequence:
1. **Register**: `POST /api/auth/register` (create an Admin or Teacher user).
2. **Login**: `POST /api/auth/login` (the test script automatically sets `{{token}}` variable).
3. **Create Student**: `POST /api/students` (uses Bearer Token).
4. **Mark Attendance**: `POST /api/attendance` (automatically validates `studentId` against `student-service` via OpenFeign).
5. **Add Result**: `POST /api/results` (automatically calculates grade: `A+`, `A`, `B+`, etc. and verifies `studentId`).
6. **Summaries**:
   - `GET /api/attendance/student/1/summary`
   - `GET /api/results/student/1/summary`

---

## 📋 Review 1 Deliverables
* [DTI Documentation (Empathy Map, Persona, Journey Map)](./DTI_DOCUMENTATION.md)
* [Viva Questions & Answers Preparation](./VIVA_PREPARATION.md)
* [Postman Test Collection](./School_Management_System.postman_collection.json)
