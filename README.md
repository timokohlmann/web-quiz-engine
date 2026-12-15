# Web Quiz Engine

A RESTful backend application built with Java 21 and Spring Boot that allows users to create, solve and manage multiple-choice quizzes.

## Tech Stack

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA & Hibernate
- H2 Database
- Jakarta Bean Validation
- Gradle

## Features

- User registration and HTTP Basic Authentication
- BCrypt password hashing
- Quiz creation, retrieval and deletion
- Automatic answer evaluation
- Ownership-based authorization
- Quiz completion history
- Pagination and sorting
- Database persistence and input validation

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/register` | Register a user |
| GET | `/api/quizzes` | Get all quizzes |
| GET | `/api/quizzes/{id}` | Get a quiz |
| POST | `/api/quizzes` | Create a quiz |
| POST | `/api/quizzes/{id}/solve` | Solve a quiz |
| DELETE | `/api/quizzes/{id}` | Delete a quiz |
| GET | `/api/quizzes/completed` | Get completed quizzes |

## Getting Started

Requires JDK 21.

```bash
git clone https://github.com/timokohlmann/web-quiz-engine.git
cd web-quiz-engine
./gradlew :Web_Quiz_Engine_with_Java-task:bootRun
```

The API runs on `http://localhost:8889`.

## Background

Developed as part of the Hyperskill Java Backend Developer learning path.

## License

[MIT License](LICENSE)
