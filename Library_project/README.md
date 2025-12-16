# Smart Library Management System

Java 17 + Maven layered application that demonstrates core library workflows (book and user management, circulation, and fines) with in-memory storage and GitHub Actions CI.

## Architecture
- Controller layer routes user intent to services.
- Service layer holds business rules (availability, validation, fines).
- Repository layer stores data in thread-safe in-memory maps.
- Model layer defines `Book`, `LibraryUser`, and `IssueRecord`.

## Features
- Book management: add, update, delete, search by title/author, availability tracking.
- User management: add, update, delete, list.
- Issue/return: enforce availability, capture issue/due dates, record returns.
- Fine calculation: 10 INR per late day based on return vs due date.
- Simple demo runner in `LibraryApplication` with SLF4J logging.

## Project Layout
```
src/main/java/com/library/
  controller/ (entry points)
  service/    (business logic)
  repository/ (in-memory data)
  model/      (entities)
  utils/      (helpers)
src/test/java/com/library/ (JUnit 5 tests)
pom.xml
```

## Getting Started
```bash
# From repo root
mvn clean test
mvn clean package

# Run API + HTML UI (http://localhost:8080)
java -jar target/smart-library-1.0.0-jar-with-dependencies.jar

# Alternatively run the CLI demo flow
mvn exec:java -Dexec.mainClass="com.library.controller.LibraryApplication"
```

## API Quick Reference
- `GET /api/health` – service check
- `GET /api/books` – list books
- `POST /api/books` – `{ "title","author","isbn","totalCopies" }`
- `GET /api/users` – list users
- `POST /api/users` – `{ "name","email" }`
- `GET /api/issues` – list issues
- `POST /api/issues` – `{ "bookId","userId" }` (issue date = now)
- `POST /api/returns` – `{ "issueId" }` (return date = now) -> `{ fine }`

## CI/CD
GitHub Actions workflow `.github/workflows/maven-ci.yml` runs on pushes/PRs:
- checkout + JDK 17
- `mvn -B verify`
- archives the built JAR as an artifact

## Notes
- Storage is in-memory for simplicity; swap repositories for persistent stores.
- Adjust loan length or fine rate by changing `IssueService` constructor arguments.

