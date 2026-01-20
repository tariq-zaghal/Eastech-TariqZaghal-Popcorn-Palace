# Popcorn Palace - Movie Ticket Booking System

## Project Overview

Popcorn Palace is a RESTful API backend service for a movie ticket booking system built with Java Spring Boot. The system manages movies, showtimes, and ticket bookings.

## Prerequisites

Before running the project, ensure you have the following installed:

- **Java 21** - [Download](https://www.oracle.com/java/technologies/downloads/#java21)
- **Maven 3.8+** (or use the included Maven wrapper)
- **Docker** - [Download](https://www.docker.com/products/docker-desktop/) (for PostgreSQL database)

## Project Structure

```
src/
├── main/
│   ├── java/com/example/eastechtariqzaghal/
│   │   ├── controller/     # REST API controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # JPA entities
│   │   ├── exception/      # Custom exceptions and handlers
│   │   ├── repository/     # Spring Data JPA repositories
│   │   └── service/        # Business logic services
│   └── resources/
│       ├── application.yaml   # Application configuration
│       ├── schema.sql         # Database schema
│       └── data.sql           # Sample data
└── test/                      # Test classes
```

## How to Run the Project

### 1. Start the Database

Start the PostgreSQL database using Docker Compose:

```bash
docker compose up -d db
```

This will start a PostgreSQL container with the following credentials:
- **Host:** localhost
- **Port:** 5432
- **Database:** popcorn-palace
- **Username:** popcorn-palace
- **Password:** popcorn-palace

### 2. Run the Application

Using Maven wrapper (recommended):

```bash
.\mvnw spring-boot:run
```

Or using Maven directly:

The application will start on **http://localhost:8080**

## How to Build the Project

Build the project using Maven:

```bash
# On Windows
.\mvnw clean package
```

This will:
1. Compile the source code
2. Run all tests
3. Package the application as a JAR file in the `target/` directory

To skip tests during build:

```bash
.\mvnw.cmd clean package -DskipTests
```

## How to Test the Project

Run all tests:

```bash
./mvnw test
```

Tests use an in-memory H2 database, so no external database is required for testing.

## API Endpoints

### Movies API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/movies/all` | Get all movies |
| POST | `/movies` | Add a new movie |
| POST | `/movies/update/{movieTitle}` | Update a movie by title |
| DELETE | `/movies/{movieTitle}` | Delete a movie by title |

**Example - Add a movie:**
```json
POST /movies
{
    "title": "The Matrix",
    "genre": "Action",
    "duration": 136,
    "rating": 8.7,
    "releaseYear": 1999
}
```

### Showtimes API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/showtimes/{showtimeId}` | Get showtime by ID |
| POST | `/showtimes` | Add a new showtime |
| POST | `/showtimes/update/{showtimeId}` | Update a showtime |
| DELETE | `/showtimes/{showtimeId}` | Delete a showtime |

**Example - Add a showtime:**
```json
POST /showtimes
{
    "movieId": 1,
    "theater": "Theater A",
    "startTime": "2026-01-20T14:00:00Z",
    "endTime": "2026-01-20T16:16:00Z",
    "price": 12.50
}
```

**Note:** Overlapping showtimes in the same theater are not allowed.

### Bookings API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/bookings` | Book a ticket |

**Example - Book a ticket:**
```json
POST /bookings
{
    "showtimeId": 1,
    "seatNumber": 15,
    "userId": "84438967-f68f-4fa0-b620-0f08217e76af"
}
```

**Note:** The same seat cannot be booked twice for the same showtime.

## Error Handling

The API returns meaningful error messages with appropriate HTTP status codes:

- **400 Bad Request** - Validation errors (missing or invalid fields)
- **404 Not Found** - Resource not found (movie, showtime, etc.)
- **409 Conflict** - Duplicate booking or overlapping showtime
- **500 Internal Server Error** - Unexpected server errors

**Example error response:**
```json
{
    "timestamp": "2026-01-19T10:30:00Z",
    "message": "Validation failed: title: Title is required",
    "status": 400
}
```

## Stopping the Application

To stop the database container:

```bash
docker compose down
```

## Technologies Used

- Java 21
- Spring Boot 3.4.2
- Spring Data JPA
- PostgreSQL (production)
- H2 Database (testing)
- Lombok
- Jakarta Validation
- JUnit 5 & MockMvc (testing)

