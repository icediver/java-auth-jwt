# CoffeeCoder Auth Service

A secure authentication and authorization service built with **Spring Boot 3**, **Spring Security 6**, **JWT**, **PostgreSQL**, and **Email verification**.  
It provides JWT-based authentication, role-based access control (USER, ADMIN, SUPER_ADMIN), refresh tokens, and email confirmation for new registrations.

## Features

- User registration with email verification (unique email & login)
- JWT Access & Refresh tokens (stateless authentication)
- Role-based access (USER, ADMIN, SUPER_ADMIN)
- Password encoding with BCrypt
- Email verification (Spring Mail + Thymeleaf HTML templates)
- Global exception handling with JSON error responses
- PostgreSQL database (easily run via Docker)
- Ready-to-use REST API for authentication and user management

## Technologies

- Java 17+
- Spring Boot 3.5.x
- Spring Security 6
- Spring Data JPA
- PostgreSQL 15/17
- JWT (jjwt 0.12.x)
- Lombok
- Thymeleaf (for email templates and confirmation page)
- JavaMailSender (SMTP)
- Maven

## Prerequisites

- JDK 17 or later
- Maven 3.8+
- Docker (optional, for PostgreSQL container)
- SMTP account (Gmail, Yandex, Mail.ru, etc.) for sending verification emails

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/your-username/coffeecoder-auth.git
cd coffeecoder-auth
```

### 2. Configure PostgreSQL

Start a PostgreSQL container (or use your own installation):

```bash
docker run --name postgres-auth -p 5433:5432 \
  -e POSTGRES_USER=coffeecoder \
  -e POSTGRES_PASSWORD=12345678 \
  -e POSTGRES_DB=coffeecoder \
  -v postgres-data:/var/lib/postgresql/data \
  -d postgres:17
```

> Adjust the port, credentials and database name if needed.

### 3. Configure application properties

Edit `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5433/coffeecoder
spring.datasource.username=coffeecoder
spring.datasource.password=12345678
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT secrets (base64 encoded keys – generate your own!)
jwt.secret.access=yourBase64EncodedAccessSecret
jwt.secret.refresh=yourBase64EncodedRefreshSecret

# Email configuration (example for Gmail)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Application base URL (used in email confirmation links)
app.base-url=http://localhost:8080

# Logging (optional)
logging.level.org.springframework.security=INFO
logging.level.ru.coffeecoder.auth=DEBUG
```

> **Important:** Replace `jwt.secret.access` and `jwt.secret.refresh` with your own Base64-encoded secrets. You can generate them with:
> ```bash
> openssl rand -base64 32
> ```
> For Gmail, you need an [App Password](https://support.google.com/accounts/answer/185833).  
> For Yandex/Mail.ru/Outlook, use the corresponding SMTP settings.

### 4. Build and run

```bash
mvn clean package
mvn spring-boot:run
```

The application will start at `http://localhost:8080`.

## API Endpoints

All endpoints are prefixed with `/api/auth` except public pages.

### Public endpoints

| Method | URL                     | Description                         |
|--------|-------------------------|-------------------------------------|
| POST   | `/api/auth/register`    | Register a new user                 |
| POST   | `/api/auth/login`       | Login and receive tokens            |
| POST   | `/api/auth/token`       | Get new access token using refresh  |
| POST   | `/api/auth/refresh`     | Refresh both tokens                 |
| GET    | `/api/auth/confirm`     | Email confirmation (GET link)       |
| GET    | `/api/hello/user`       | Example user endpoint (role USER)   |
| GET    | `/api/hello/admin`      | Example admin endpoint (role ADMIN) |

### Protected endpoints (require JWT)

All other endpoints require a valid JWT in the `Authorization` header:

```
Authorization: Bearer <accessToken>
```

### Request / Response examples

#### Register

```http
POST /api/auth/register
Content-Type: application/json

{
  "login": "john_doe",
  "password": "secret",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com"
}
```

**Response:** `201 Created` with a success message.

#### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "login": "john_doe",
  "password": "secret"
}
```

**Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer"
}
```

#### Refresh Access Token

```http
POST /api/auth/token
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
}
```

**Response:**
```json
{
  "accessToken": "newAccessToken...",
  "refreshToken": null,
  "type": "Bearer"
}
```

## Email Verification Flow

1. User registers via `/api/auth/register`.
2. A verification token is saved in the database and an email is sent to the user containing a link:  
   `http://localhost:8080/api/auth/confirm?token=<uuid>`
3. User clicks the link – the email is marked as confirmed.
4. Only users with confirmed email can log in (configurable in `UserDetailsService`).

## Database Schema (simplified)

### Table `users`
- `id` (UUID) – primary key
- `login` (unique)
- `password` (BCrypt hash)
- `email` (unique)
- `first_name`, `last_name`
- `role` (USER, ADMIN, SUPER_ADMIN)
- `email_confirmed` (boolean)

### Table `verification_tokens`
- `id` (bigint)
- `token` (UUID string)
- `user_id` (foreign key to users)
- `expiry_date` (timestamp)

## Project Structure (high-level)

```
src/main/java/ru/coffeecoder/auth
├── config                # SecurityConfig
├── controller            # AuthController, PageController, Controller (demo)
├── domain                # JWT filters, request/response DTOs, JwtAuthentication
├── entity                # User, UserRole, VerificationToken
├── exception             # GlobalExceptionHandler, AuthException, ErrorResponse
├── repository            # UserRepository, VerificationTokenRepository
└── service               # AuthService, UserService, JwtProvider, EmailService, etc.
src/main/resources
├── application.properties
├── templates
│   ├── mail/email-confirmation.html   # HTML email template
│   └── email-confirmation-result.html # Confirmation page
└── static                # favicon, css, etc.
```

## Testing the API

You can use **IntelliJ HTTP Client**, **Postman**, or **cURL**.

Example registration with cURL:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"login":"test","password":"1234","firstName":"Test","lastName":"User","email":"test@example.com"}'
```

## Troubleshooting

- **`TemplateInputException`**: Ensure `email-confirmation-result.html` exists in `src/main/resources/templates/`.
- **`MailAuthenticationException`**: Use an App Password for Gmail; enable less secure apps may not work anymore.
- **`Token expired`**: Access tokens expire in 5 minutes, refresh tokens in 90 minutes (adjustable in `JwtProvider`).
- **403 on `/api/auth/confirm`**: Make sure the URL is permitted in `SecurityConfig` (add `/api/auth/confirm` to `permitAll`).

## Development Tips

- To disable email sending during development, comment out the `emailService.sendVerificationEmail(...)` call in `UserService.register`.
- For testing email locally, you can use [MailHog](https://github.com/mailhog/MailHog) or set `spring.mail.port=1025` with no authentication.

## License

This project is for educational purposes – feel free to adapt for your own needs.

## Acknowledgements

- Spring Boot & Spring Security
- JJWT library
- Thymeleaf
- PostgreSQL
- Lombok
