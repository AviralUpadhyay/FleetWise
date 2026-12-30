# FleetWise – Smart Fleet Management & Logistics Optimization System

## Project Overview

FleetWise is a fleet management and logistics optimization system designed to help businesses manage vehicles, drivers, delivery requests, trips, and vehicle maintenance efficiently.

The project aims to reduce operational costs, prevent scheduling conflicts, improve vehicle utilization, and simplify logistics operations through intelligent resource allocation.

## Problem Statement

Logistics companies often face challenges such as:

- Inefficient vehicle allocation
- Driver scheduling conflicts
- Vehicle capacity mismatches
- Delayed deliveries
- Unplanned vehicle maintenance
- Inefficient delivery routes

FleetWise aims to address these challenges through a centralized management and optimization platform.

## Planned Features

- Vehicle management
- Driver management
- Delivery request management
- Intelligent vehicle allocation
- Trip scheduling and conflict detection
- Alternative scheduling recommendations
- Vehicle maintenance tracking
- Route optimization
- AI-assisted logistics recommendations
- Role-based authentication and authorization
- Fleet analytics dashboard

## Technology Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot |
| Frontend | React.js (Planned) |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT (Planned) |
| Build Tool | Maven |
| API Testing | Postman |
| Version Control | Git, GitHub |

## Database Architecture

The database consists of seven core tables:

1. vehicles
2. users
3. drivers
4. delivery_requests
5. trips
6. maintenance_records
7. trip_stops

Database scripts are available in the `database` directory:

- `schema.sql` – Database structure, constraints and indexes.
- `sample_data.sql` – Sample vehicle records.

## Getting Started

1. Clone the repository.
2. Install Java 21 and MySQL.
3. Execute `database/schema.sql` on a fresh database.
4. Optionally execute `database/sample_data.sql`.
5. Configure the database username in `application.properties`.
6. Set the `DB_PASSWORD` environment variable.
7. Run the Spring Boot application using the Maven Wrapper.

For Windows PowerShell:

```powershell
$env:DB_PASSWORD = "your_mysql_password"
.\mvnw.cmd spring-boot:run
```

The application runs on port 8080 by default.

## Development Roadmap

- [x] Project requirements and planning
- [x] Database design
- [x] Spring Boot initialization
- [x] MySQL integration
- [x] GitHub repository setup
- [ ] Vehicle management module
- [ ] Driver management module
- [ ] Delivery request module
- [ ] Trip scheduling module
- [ ] Maintenance management module
- [ ] Authentication and authorization
- [ ] Intelligent resource allocation
- [ ] Route optimization
- [ ] AI-assisted recommendations
- [ ] React frontend
- [ ] Testing and deployment

## Project Status

Currently under active development.

## Developer

**Aviral Upadhyay**

B.Tech – Computer Science and Engineering

GitHub: https://github.com/AviralUpadhyay