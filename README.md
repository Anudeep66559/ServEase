# ServEase | Service Booking Platform

**A role-based service booking and management platform built with Java, Spring Boot, MySQL and JavaScript.**

ServEase is a full-stack web application designed to simplify the process of discovering, booking and managing services. It connects customers with service providers through a centralized platform, while providing administrators with tools to manage users, services and bookings.

The application implements role-based access control, secure authentication, service management and appointment booking with validation to prevent scheduling conflicts.

---

## Overview

ServEase provides three dedicated interfaces:

| Role | Responsibilities |
|---|---|
| Customer | Browse services, book appointments and manage bookings. |
| Service Provider | Manage services, handle customer bookings and update booking status. |
| Administrator | Manage users, providers, services and platform bookings. |

## Key Features

### Customer Portal
- Secure registration and login.
- Browse available and active services.
- Book services by selecting a date and time.
- View personal booking history.
- Cancel pending bookings.
- Change account password.
- View booking status and service details.

### Service Provider Portal
- Secure provider authentication.
- Create, update and manage personal services.
- Activate or deactivate service availability.
- View bookings associated with their services.
- Accept or reject pending bookings.
- Mark accepted bookings as completed.
- Change account password.

### Admin Dashboard
- Centralized dashboard with platform statistics.
- View and manage registered users.
- Create and manage service provider accounts.
- Update user roles.
- Manage all platform services.
- Control service availability.
- View and manage customer bookings.
- Monitor booking statuses and platform activity.
- Change administrator password.

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot |
| Backend Architecture | RESTful APIs |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Authentication | Spring Security, JWT |
| Password Security | BCrypt |
| Frontend | HTML5, CSS3, JavaScript |
| Build Tool | Maven |
| Testing | JUnit, Mockito, Spring Boot Test, H2 |
| API Testing | VS Code REST Client |
| Version Control | Git and GitHub |

## Application Architecture

The application follows a layered backend architecture.

```text
                 Frontend
          HTML | CSS | JavaScript
                    |
                    v
               REST APIs
                    |
                    v
               Controllers
                    |
                    v
                Services
             Business Logic
                    |
                    v
               Repositories
                    |
                    v
              MySQL Database
```

**Architecture layers:**

- **Controller:** Handles HTTP requests and API responses.
- **Service:** Implements business logic and validation.
- **Repository:** Handles database operations using Spring Data JPA.
- **Model:** Defines application entities and relationships.
- **DTO:** Transfers structured data between the frontend and backend.
- **Config:** Contains application security and configuration.

## Project Structure

```text
service-booking/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/booking/service_booking/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── exception/
│   │   │       ├── model/
│   │   │       ├── repository/
│   │   │       └── service/
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       ├── java/
│       └── resources/
│
├── frontend/
│   ├── index.html
│   ├── style.css
│   ├── script.js
│   ├── customer-dashboard.html
│   ├── provider-dashboard.html
│   └── admin-dashboard.html
│
├── .gitignore
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Getting Started

Follow these instructions to run ServEase locally.

### Prerequisites

Make sure the following are installed:

- Java Development Kit 21
- MySQL Server and MySQL Workbench
- Visual Studio Code
- Maven (optional, Maven Wrapper is included)
- VS Code Live Server extension

### 1. Clone the Repository

```bash
git clone https://github.com/Anudeep66559/ServEase
cd service-booking
```

### 2. Create the Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE service_booking;
```

### 3. Configure Environment Variables

Configure the following environment variables before running the backend:

| Variable | Description |
|---|---|
| `DB_URL` | MySQL database connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Secret key used for JWT signing |

Example database URL:

```text
jdbc:mysql://localhost:3306/service_booking
```

Use a secure JWT secret of at least 32 bytes.

**Security note:** Never commit actual database credentials, JWT secrets or tokens to the repository.

### 4. Run the Backend

From the project root, execute:

```bash
.\mvnw.cmd spring-boot:run
```

The backend starts at:

```text
http://localhost:8080
```

### 5. Run the Frontend

1. Open the `frontend` folder in Visual Studio Code.
2. Open `index.html`.
3. Right-click and select **Open with Live Server**.
4. The frontend will be available at:

```text
http://127.0.0.1:5500
```

Ensure the backend is running before using the frontend.

## API Overview

The backend exposes RESTful endpoints for the following modules:

| Module | Base Endpoint | Purpose |
|---|---|---|
| Authentication | `/auth` | Registration, login and password management |
| Customers | `/customers` | Customer management |
| Providers | `/providers` | Provider information |
| Services | `/services` | Service creation and management |
| Bookings | `/bookings` | Appointment booking and management |
| Administration | `/admin` | Administrative operations |
| Dashboard | `/admin/dashboard` | Platform statistics |

**Authentication:** Protected endpoints require a valid JWT token in the Authorization header.

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

## Security and Business Logic

ServEase incorporates the following security and business rules:

- JWT-based stateless authentication.
- Role-based access control for Customer, Provider and Admin.
- BCrypt password encryption.
- Request validation using Jakarta Bean Validation.
- Providers can manage only their own services.
- Customers can access only their own bookings.
- Administrators have platform-wide management privileges.
- Duplicate active bookings for the same service, date and time are prevented.
- Inactive services cannot be booked.
- Booking status transitions are validated.
- Service deletion is restricted when booking history exists.
- Password changes require verification of the current password.

## Booking Lifecycle

A booking follows a controlled status transition:

```text
          PENDING
          /     \
         /       \
    ACCEPTED    REJECTED
        |
        |
    COMPLETED

    PENDING
       |
    CANCELLED
```

- Customers can cancel their own pending bookings.
- Providers can accept or reject pending bookings associated with their services.
- Accepted bookings can be marked as completed.
- Rejected, cancelled and completed bookings are terminal states.

## Testing

The backend includes unit and integration tests covering:

- Service and customer operations.
- Booking creation and cancellation.
- Booking status transitions.
- Authentication and authorization.
- Service ownership validation.
- Duplicate booking prevention.
- Role-based access restrictions.

The backend test suite successfully passed **74 tests** during development.

## Future Enhancements

Potential improvements for future versions include:

- Cloud deployment.
- Email and SMS booking notifications.
- Online payment integration.
- Advanced appointment calendar.
- Service ratings and customer reviews.
- Automated database migrations.
- Enhanced monitoring and logging.

---

## Author

**Anudeep Thatipally**

B.Tech – Civil Engineering  
Indian Institute of Technology Hyderabad

GitHub: https://github.com/Anudeep66559

---

*ServEase – Making service booking and management simpler.*
