# Auth API

Spring Boot (Java 17) REST API for user registration and login. Users are stored in memory, so they are lost on restart. Passwords are hashed with BCrypt.

## Run

```bash
mvn spring-boot:run   # starts on http://localhost:8080
mvn test
```

## Endpoints

Both endpoints take `application/x-www-form-urlencoded` with `email` and `password`, and return JSON.

Rules: `email` must be a valid address with a TLD (trimmed and lowercased). `password` must be 8 to 72 characters.

Any other `Content-Type` (e.g. JSON) returns `415 {"message":"Content-Type must be application/x-www-form-urlencoded"}`.

### POST /register

```bash
curl -i -X POST localhost:8080/register -d "email=xx@xx.com" -d "password=mypassword"
```

| Case | Status | Body |
|---|---|---|
| Success | 201 | `{"message":"Registration successful","email":"xx@xx.com"}` |
| Invalid input | 400 | `{"message":"Validation failed","errors":{"email":"Email must be a valid email address"}}` |
| Email taken | 409 | `{"message":"Email already registered"}` |

### POST /login

```bash
curl -i -X POST localhost:8080/login -d "email=xx@xx.com" -d "password=mypassword"
```

| Case | Status | Body |
|---|---|---|
| Success | 200 | `{"message":"Login successful","email":"xx@xx.com"}` |
| Invalid input | 400 | `{"message":"Validation failed","errors":{...}}` |
| Wrong email or password | 401 | `{"message":"Invalid email or password"}` |
