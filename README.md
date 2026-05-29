# ⚙️ G.One Backend — Spring Boot REST API

<div align="center">

![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=JSON%20web%20tokens&logoColor=white)
![H2](https://img.shields.io/badge/H2_Database-1316BF?style=for-the-badge&logo=h2&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)

**The core REST API powering the G.One waste management platform**

</div>

---

## 📌 Overview

This is the Spring Boot backend for G.One. It handles all business logic — user authentication, report management, pickup scheduling, gamification, and admin operations. Both the citizen app and admin dashboard consume this API.

---

🚀 Live Demo

Citizen App (Flutter)

🔗 https://appetize.io/app/b_kzda4v4gp5lws7xesndomvbljm

Admin Dashboard

🔗 https://gone-admin.vercel.app

Backend API

🔗 https://gonebackend-production.up.railway.app

---

## 🗄️ Database Schema

4 JPA entities mapped to H2 tables:

| Table | Key Fields |
|---|---|
| `User` | id, username, password (BCrypt), points, level, streak, role |
| `Report` | id, description, photoPath, latitude, longitude, status, assignedWorker, user_id |
| `PickupRequest` | id, address, pickupDate, timeSlot, status, driver, user_id |
| `WasteCenter` | id, name, latitude, longitude, address |

---

## 🔗 API Endpoints

### Auth (Public)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register new citizen user |
| POST | `/api/auth/login` | Login → returns JWT token |

### Reports (Protected)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reports` | Get all reports |
| POST | `/api/reports` | Submit report (text only) |
| POST | `/api/reports/with-photo` | Submit report with photo (multipart) |
| GET | `/api/user/reports` | Get logged-in user's reports |

### Pickups (Protected)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/pickups` | Get all pickups |
| POST | `/api/pickups` | Schedule a new pickup |
| PATCH | `/api/pickups/{id}/status` | Update pickup status |
| DELETE | `/api/pickups/{id}` | Delete a pickup |

### Centers (Protected)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/centers` | Get all waste centers |
| GET | `/api/centers/nearest` | Get nearest centers by lat/lng |

### Profile (Protected)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/profile` | Get logged-in user profile |
| PUT | `/api/profile` | Update profile |

### Admin (Protected — ROLE_ADMIN)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/users` | Get all users (leaderboard) |

---

## 🔐 Security

- **JWT Authentication** — every protected request requires `Authorization: Bearer <token>`
- **BCrypt** — passwords are hashed before storage, never stored as plain text
- **Spring Security** — `SecurityFilterChain` with custom `JwtAuthFilter`
- **CORS** — configured to allow Flutter app origins

---

## ⚙️ Tech Stack

- Java 17
- Spring Boot 3.2.3
- Spring Security 6.2.2
- Spring Data JPA + Hibernate 6.4.4
- H2 Database (file-based: `jdbc:h2:file:./smartwaste-db`)
- jjwt 0.11.5 (JWT)
- BCrypt
- Lombok
- Maven

---

## 🚀 Running Locally

**Prerequisites:** Java 17, Maven

```bash
# Clone the repo
git clone https://github.com/GOne-App/gone-backend
cd gone-backend

# Build and run
mvn spring-boot:run
```

Backend starts on **http://localhost:8080**

H2 Console available at **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:file:./smartwaste-db`
- Username: `SA`
- Password: *(leave blank)*

---

## 📁 Project Structure

```
src/main/java/com/smartwaste/
├── controller/       # REST controllers
├── service/          # Business logic
├── repository/       # JPA repositories
├── model/            # Entity classes
├── dto/              # Request/Response DTOs
├── security/         # JWT filter, security config
└── SmartWasteApplication.java
```

---

## 🔗 Related Repositories

- [gone-citizen](../gone-citizen) — Citizen Flutter app
- [gone-admin](../gone-admin) — Admin Flutter dashboard
