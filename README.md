# TaskFlow API

A Spring Boot REST API for task and user management, demonstrating key Java and Spring Boot concepts including multithreading, Java 8 features, dependency injection, and more.

## Tech Stack

- **Java 8+**
- **Spring Boot** (Web, Data JPA, Validation)
- **H2 Database** (dev) / PostgreSQL (prod)
- **Maven**
- **JUnit & Mockito** (testing)

## Features

- ✅ Task and User management with REST APIs
- ✅ Predicate validations using Java 8 functional interfaces
- ✅ Stream API for analytics (no loops)
- ✅ Async audit logging with custom thread pool executor
- ✅ Scheduled job for overdue task management
- ✅ Multiple dependency injection patterns demonstrated
- ✅ Bean scopes (Singleton, Prototype, Request)
- ✅ Spring Profiles (dev/prod)
- ✅ Global exception handling with @ControllerAdvice
- ✅ JPA relationships (One-to-Many, Many-to-One)

## Project Structure

```
src/main/java/com/taskflow/taskflow/
├── controller/         # REST endpoints
├── service/            # Business logic
├── repository/         # Data access
├── domain/             # JPA entities
├── dto/                # Data transfer objects
├── config/             # Configuration classes
├── exception/          # Custom exceptions and handlers
├── util/               # Utility classes (Predicates)
└── scheduler/          # Scheduled jobs
```

## Dependency Injection Patterns

This project demonstrates all three types of dependency injection in Spring:

### 1. Constructor Injection (RECOMMENDED) ✅
**Used in:** `TaskService`, `AnalyticsService`, `AuditLogService`

```java
@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    
    // Constructor injection - immutable, testable, explicit dependencies
    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }
}
```

**Why recommended?**
- Makes dependencies explicit and immutable
- Easier to test (can pass mocks in constructor)
- Prevents NullPointerException
- Supports final fields
- IDE shows all dependencies clearly

### 2. Field Injection (NOT RECOMMENDED) ❌
**Used in:** `UserService` (for demonstration only)

```java
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;  // Field injection
}
```

**Why NOT recommended?**
- Hides dependencies (harder to see what's required)
- Cannot use final fields
- Harder to test (requires reflection or Spring context)
- Can lead to NullPointerException if not initialized properly
- Violates principle of making dependencies explicit

### 3. Setter Injection (OPTIONAL DEPENDENCIES) ⚠️
**Used in:** `AuditLogService`

```java
@Service
public class AuditLogService {
    private Logger optionalLogger;
    
    // Setter injection - for optional dependencies
    @Autowired(required = false)
    public void setOptionalLogger(Logger logger) {
        this.optionalLogger = logger;
    }
}
```

**When to use?**
- Optional dependencies that aren't critical
- Dependencies that might not always be available
- Not recommended for required dependencies

**Summary:** Always prefer **constructor injection** for required dependencies. Only use setter injection for truly optional dependencies.

## Running the Application

### Development Profile (H2 Database)
```bash
mvn spring-boot:run
```

or with explicit profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

H2 Console available at: `http://localhost:8080/h2-console`

### Production Profile (PostgreSQL)
```bash
export DATABASE_URL=jdbc:postgresql://localhost:5432/taskflow
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=yourpassword
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## API Endpoints

### Users
- `POST /api/users` - Create user
- `GET /api/users/{id}` - Get user by ID

### Tasks
- `POST /api/tasks` - Create task
- `GET /api/tasks/{id}` - Get task by ID
- `GET /api/tasks?assignedUserId={id}` - Get tasks by user
- `PUT /api/tasks/{id}/status?status=IN_PROGRESS` - Update task status
- `GET /api/tasks/analytics?assignedUserId={id}` - Get analytics (Streams)
- `GET /api/tasks/high-priority?assignedUserId={id}` - Get high priority tasks

### Debug
- `GET /api/debug/scopes` - Test bean scopes

## Example Requests

### Create User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Kevin",
    "email": "kevin@email.com"
  }'
```

### Create Task
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Finish Spring Boot project",
    "description": "Build TaskFlow API",
    "priority": "HIGH",
    "dueDate": "2026-02-15",
    "assignedUserId": 1
  }'
```

### Get Analytics
```bash
curl http://localhost:8080/api/tasks/analytics?assignedUserId=1
```

Response:
```json
{
  "totalTasks": 5,
  "countByStatus": {
    "TODO": 2,
    "IN_PROGRESS": 2,
    "DONE": 1
  },
  "countByPriority": {
    "HIGH": 3,
    "MEDIUM": 1,
    "LOW": 1
  },
  "nearestDueDate": "2026-02-10"
}
```

### Test Bean Scopes
```bash
curl http://localhost:8080/api/debug/scopes
```

## Key Features Explained

### 1. Predicate Validations (Java 8)
Location: `src/main/java/com/taskflow/taskflow/util/TaskPredicates.java`

```java
public static final Predicate<CreateTaskRequest> hasValidTitle = 
    request -> request.title() != null && !request.title().trim().isEmpty();

public static final Predicate<CreateTaskRequest> hasFutureDueDate = 
    request -> request.dueDate() == null || request.dueDate().isAfter(LocalDate.now());

public static final Predicate<CreateTaskRequest> isValidTask = 
    hasValidTitle.and(hasFutureDueDate).and(hasValidPriority);
```

### 2. Stream API Analytics (No Loops)
Location: `src/main/java/com/taskflow/taskflow/service/AnalyticsService.java`

```java
Map<String, Long> countByStatus = tasks.stream()
    .collect(Collectors.groupingBy(
        task -> task.getStatus().name(),
        Collectors.counting()
    ));
```

### 3. Async Audit Logging
Location: `src/main/java/com/taskflow/taskflow/service/AuditLogService.java`

```java
@Async("auditLogExecutor")
public void logEvent(String eventType, String message) {
    // Runs on separate thread pool
    auditLogRepository.save(auditLog);
}
```

### 4. Scheduled Task
Location: `src/main/java/com/taskflow/taskflow/scheduler/TaskScheduler.java`

Runs every 60 seconds to update overdue tasks:
```java
@Scheduled(fixedRate = 60000)
public void updateOverdueTasks() {
    // Find and update overdue tasks
}
```

## Testing

Run tests:
```bash
mvn test
```

The project includes:
- ✅ Predicate validation tests
- ✅ Stream analytics correctness tests
- ✅ Scheduled job behavior tests

## Error Handling

All errors return consistent JSON format:

```json
{
  "code": "NOT_FOUND",
  "message": "Task not found"
}
```

Error codes:
- `VALIDATION_ERROR` (400) - Invalid input
- `NOT_FOUND` (404) - Resource not found
- `CONFLICT` (409) - Invalid state/operation
- `INTERNAL_ERROR` (500) - Unexpected error

## Database Schema

### Users
- id (PK)
- name
- email
- createdAt

### Tasks
- id (PK)
- title
- description
- status (TODO, IN_PROGRESS, DONE)
- priority (LOW, MEDIUM, HIGH)
- dueDate
- createdAt
- updatedAt
- user_id (FK to users)

### AuditLog
- id (PK)
- eventType
- message
- createdAt
- threadName

## Author

Kevin - Entry-level Spring Boot project demonstrating core Java and Spring concepts.
