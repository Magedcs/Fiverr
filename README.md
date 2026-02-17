# Spring Boot Hello World with MySQL

A simple Spring Boot web application with MySQL database integration, ready for development and deployment.

## Features

- Spring Boot 3.2.0 with Java 17
- REST API endpoint returning "Hello World!"
- MySQL 8.0 database via Docker
- JPA/Hibernate integration
- Ready for Git version control

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Docker and Docker Compose
- Git (for version control)

## Quick Start

### 1. Start MySQL Database

```bash
docker-compose up -d
```

This will start a MySQL container with:
- Database: `helloworld_db`
- Username: `root`
- Password: `rootpassword`
- Port: `3306`

### 2. Run the Spring Boot Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 3. Test the Endpoints

- **Root endpoint**: `http://localhost:8080/`
- **Hello World endpoint**: `http://localhost:8080/hello`

You can test with curl:

```bash
curl http://localhost:8080/hello
# Returns: Hello World!
```

## Project Structure

```
.
├── pom.xml                          # Maven configuration
├── docker-compose.yml               # MySQL Docker configuration
├── README.md                        # This file
├── .gitignore                       # Git ignore file
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/example/springboothelloworld/
    │   │       ├── SpringBootHelloWorldApplication.java  # Main application class
    │   │       └── controller/
    │   │           └── HelloController.java              # REST controller
    │   └── resources/
    │       └── application.properties   # Application configuration
    └── test/
        └── java/
            └── com/example/springboothelloworld/
                └── SpringBootHelloWorldApplicationTests.java
```

## Database Configuration

The application is configured to connect to MySQL with the following settings:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/helloworld_db
spring.datasource.username=root
spring.datasource.password=rootpassword
```

You can modify these settings in `src/main/resources/application.properties`.

## Development

### Build the Project

```bash
mvn clean install
```

### Run Tests

```bash
mvn test
```

### Package the Application

```bash
mvn package
```

This will create a JAR file in the `target` directory.

### Stop MySQL Container

```bash
docker-compose down
```

### Remove MySQL Data (if needed)

```bash
docker-compose down -v
```

## Git Setup

1. Initialize Git repository:
```bash
git init
```

2. Add remote repository:
```bash
git remote add origin <your-repository-url>
```

3. Add files and commit:
```bash
git add .
git commit -m "Initial commit: Spring Boot Hello World with MySQL"
```

4. Push to remote:
```bash
git push -u origin main
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/` | Returns application status message |
| GET | `/hello` | Returns "Hello World!" message |

## Technologies Used

- **Spring Boot 3.2.0** - Application framework
- **Spring Web** - REST API framework
- **Spring Data JPA** - Database ORM
- **MySQL 8.0** - Database
- **Docker** - Containerization
- **Maven** - Build tool
- **Java 17** - Programming language

## License

This project is open source and available under the [MIT License](LICENSE).
