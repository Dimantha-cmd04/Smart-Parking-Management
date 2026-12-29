# Smart Parking Management System – REST API

A Java-based Smart Parking Management System developed using Spring Boot, Spring Data JPA, and MySQL.

This project provides RESTful APIs to manage vehicles, parking slots, parking entries, parking exits, parking history, and parking fee calculations.

The system is designed to simplify parking operations through a structured backend architecture and database integration.

## Technologies Used

- **Java 21** – Backend programming language
- **Spring Boot 4.2.0** – REST API development
- **Spring Data JPA** – Database operations
- **Hibernate** – ORM framework
- **MySQL** – Relational database
- **Maven** – Dependency management and build tool
- **JUnit 5** – Unit testing
- **Mockito** – Mocking dependencies during testing
- **Swagger / OpenAPI** – API documentation and testing
- **IntelliJ IDEA** – Development environment

## Key Features

- Vehicle management (Create, Read, Update, Delete).
- View all registered vehicles.
- Manage parking slots.
- Check available parking slots.
- Park vehicles using vehicle registration numbers.
- Record vehicle entry and exit times.
- Automatically assign available parking slots.
- Calculate parking fees based on parking duration.
- Maintain parking history.
- Track currently parked vehicles.
- Calculate total parking revenue.
- Handle application errors using a global exception handler.
- Interactive API documentation using Swagger UI.

## Project Structure

```text
smart-parking-api/
│
├── src/
│   ├── main/
│   │   ├── java/com/dimantha/smart_parking_api/
│   │   │   ├── controller/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── SmartParkingApiApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/com/dimantha/smart_parking_api/
│
├── .gitignore
├── pom.xml
├── mvnw
└── README.md
```

## Database Configuration

The application uses MySQL as its relational database.

**Database name:** `smart_parking_db`

The database connection is configured in:

`src/main/resources/application.properties`

Database credentials are managed using environment variables to avoid exposing sensitive information.

Example configuration:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_parking_db
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
```

## API Documentation

This project uses Swagger UI and OpenAPI to provide interactive REST API documentation.

After starting the application, access Swagger UI at:

http://localhost:8080/swagger-ui/index.html

Swagger allows developers to:

- View available REST API endpoints.
- Understand request parameters and response formats.
- Execute API requests.
- Test application functionality interactively.

### Swagger UI – API Endpoints

The following screenshot shows the available REST API endpoints documented using Swagger UI.

![Swagger API Endpoints](screenshots/swagger-api-endpoints.png)

## Installation and Setup

### Prerequisites

- Java JDK 21
- MySQL Server
- IntelliJ IDEA or another Java IDE
- Git

### 1. Clone the Repository

```bash
git clone -b spring-boot-api https://github.com/Dimantha-cmd04/Smart-Parking-Management.git```
```

### 2. Configure the Database
Open MySQL Workbench and execute the following SQL command:

```sql
CREATE DATABASE smart_parking_db;
```

### 3. Configure Environment Variable

The application uses an environment variable named `DB_PASSWORD` to securely manage the MySQL database password.

Open PowerShell and execute:

```powershell
$env:DB_PASSWORD = "your_mysql_password"
```

### 4. Run the Application

On Windows PowerShell, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

### 5. Access Swagger UI

After the application starts successfully, open your browser and visit:

http://localhost:8080/swagger-ui/index.html

## Running Tests

The project uses JUnit 5 and Mockito for automated unit testing.
To run all tests on Windows PowerShell:

```powershell
.\mvnw.cmd test
```
## Application Information

- **Project Name:** Smart Parking Management System
- **Application Type:** RESTful Backend API
- **Programming Language:** Java
- **Framework:** Spring Boot
- **Database:** MySQL
- **API Documentation:** Swagger / OpenAPI
- **Testing Framework:** JUnit 5 and Mockito

## Author
Developed as a personal software development portfolio project.