# Document Access Control System — Backend

Backend REST API for the FSD-16 Document Access Control System assignment.

## 1. Project overview

The application provides role-based document management. Users can register and log in, browse active documents, request access, and download documents only after an administrator approves the request. Administrators can upload and manage documents and review access requests.

**Critical business rule:** a USER can download a document only when their access request for that document has the `APPROVED` status. The backend checks this before returning the file.

## 2. Technology stack

- Java 21
- Spring Boot 3.5.7
- Maven
- Spring Security and role-based authorization
- JWT authentication in an HttpOnly cookie
- CSRF protection (`XSRF-TOKEN` cookie and `X-XSRF-TOKEN` header)
- BCrypt password hashing
- MongoDB Atlas
- MongoDB GridFS for document file storage
- Springdoc OpenAPI / Swagger UI

## 3. Repository structure

The backend and frontend are maintained in separate repositories.

```text
document-access-control-app/
└── document-access-control-api-backend/
    ├── .github/
    ├── .mvn/
    ├── src/
    ├── .env.example
    ├── .gitignore
    ├── Dockerfile
    ├── mvnw
    ├── mvnw.cmd
    ├── pom.xml
    └── README.md
```

## 4. User roles and permissions

| Feature | USER | ADMIN |
|---|---:|---:|
| Register an account | Yes | Not through public registration |
| Log in / log out | Yes | Yes |
| View active documents | Yes | Yes |
| Submit an access request | Yes | No |
| View own access requests | Yes | No |
| Download a document | Only after approval | No USER download route |
| Upload documents | No | Yes |
| View all documents, including inactive ones | No | Yes |
| Update or deactivate documents | No | Yes |
| View pending access requests | No | Yes |
| Approve or reject access requests | No | Yes |

Public registration creates a `USER` account. Administrative access is controlled by the backend's configured administrator account.

## 5. API reference

**Base path:** `/api`

Protected endpoints require a valid authentication cookie. CSRF protection is enabled for state-changing requests. First call `GET /api/auth/csrf`, then send the returned token in the `X-XSRF-TOKEN` header along with the CSRF cookie.

### 5.1 Authentication

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/auth/csrf` | Public | Returns a CSRF token and the header name to use. |
| POST | `/api/auth/register` | Public | Registers a USER account. |
| POST | `/api/auth/login` | Public | Authenticates a user and sets the JWT cookie. |
| POST | `/api/auth/logout` | Authenticated | Revokes the current token and clears the authentication cookie. |
| GET | `/api/auth/me` | Authenticated | Returns the currently authenticated user's details. |

**Registration request body**

```json
{
  "name": "Example User",
  "email": "user@example.com",
  "password": "password123"
}
```

Name: maximum 80 characters. Email: maximum 160 characters. Password: 8–72 characters.

**Login request body**

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

### 5.2 Documents — USER and ADMIN

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/documents` | USER, ADMIN | Lists active documents. |

### 5.3 Access requests — USER

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/documents/{id}/access-requests` | USER | Submits an access request for the specified document. |
| GET | `/api/access-requests/my` | USER | Lists the authenticated user's access requests. |

**Create access request body**

```json
{
  "reason": "I need this document for my project."
}
```

A newly created request has the `PENDING` status.

### 5.4 Document download — USER

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/documents/{id}/download` | USER with approved access | Downloads the specified document. |

The backend checks the authenticated user's request before returning the file. A request without an `APPROVED` access request is rejected.

### 5.5 Administration — ADMIN only

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/admin/documents` | ADMIN | Uploads a document using multipart form data. |
| GET | `/api/admin/documents` | ADMIN | Lists all documents, including inactive documents. |
| PATCH | `/api/admin/documents/{id}` | ADMIN | Updates document metadata and/or its active state. |
| DELETE | `/api/admin/documents/{id}` | ADMIN | Deactivates a document; it is not a hard delete. |
| GET | `/api/admin/access-requests` | ADMIN | Lists pending access requests. |
| PATCH | `/api/admin/access-requests/{id}/decision` | ADMIN | Approves or rejects an access request. |

**Upload document form fields** (`multipart/form-data`):

- `title` — required
- `file` — required file part
- `description` — optional
- `category` — optional

**Update document request body**

```json
{
  "title": "Updated document title",
  "description": "Updated description",
  "category": "General",
  "active": true
}
```

The `title` field is required for this update request.

**List access requests**

`GET /api/admin/access-requests` accepts a `status` query parameter. The current implementation supports `PENDING` only; other values return a bad-request response.

Example: `/api/admin/access-requests?status=PENDING`

**Review an access request body**

Use `APPROVED` or `REJECTED` as the status.

```json
{
  "status": "APPROVED",
  "reviewComment": "Access approved."
}
```

`reviewComment` is optional.

### 5.6 HTTP status and authorization notes

- `201 Created` is used for successful registration, access-request creation, and document upload.
- `401 Unauthorized` indicates missing or invalid authentication.
- `403 Forbidden` indicates insufficient role permissions or a download attempt without approval.
- `400 Bad Request` may indicate invalid input or an unsupported access-request status.
- Exact response details depend on the API response/error handler.

## 6. Database collections and file storage

The application uses MongoDB for persistent data.

| Collection / storage | Purpose | Main data |
|---|---|---|
| `users` | User accounts | Name, unique email, BCrypt password hash, role, active state, creation and last-login timestamps |
| `documents` | Document metadata | Title, description, category, original filename, content type, size, GridFS file ID, uploader, active state and timestamps |
| `access_requests` | Access requests and decisions | Document/user references and details, reason, status, reviewer, review comment and request/review timestamps |
| GridFS `fs.files` and `fs.chunks` | Document binary storage | File metadata and binary chunks |

Access request statuses are `PENDING`, `APPROVED`, and `REJECTED`.

The `users.email` field has a unique index. Access requests have a compound index on user, document, and status. Document files are stored in MongoDB GridFS.

## 7. Environment variables

Keep secrets and environment-specific values outside source control. Never commit `.env` or real credentials.

| Variable | Purpose |
|---|---|
| `MONGODB_URI` | MongoDB connection string |
| `JWT_SECRET` | Secret used to sign JWTs |
| `JWT_EXPIRATION_MS` | JWT lifetime in milliseconds |
| `COOKIE_SECURE` | Whether the authentication cookie requires HTTPS |
| `COOKIE_SAME_SITE` | SameSite cookie setting |
| `CORS_ALLOWED_ORIGIN` | Allowed frontend origin |
| `APP_ADMIN_NAME` | Optional configured administrator name |
| `APP_ADMIN_EMAIL` | Optional configured administrator email |
| `APP_ADMIN_PASSWORD` | Optional configured administrator password |
| `PORT` | Server port; defaults to `8080` |
| `MAX_FILE_SIZE` | Maximum uploaded file size; defaults to `20MB` |
| `MAX_REQUEST_SIZE` | Maximum multipart request size; defaults to `22MB` |

Use `.env.example` as a template for local configuration. Provide strong private values for database credentials and JWT secrets. The development fallback JWT secret in `application.properties` must be overridden in deployed environments.

## 8. Run locally

### Prerequisites

- Java 21
- MongoDB Atlas or a local MongoDB instance
- Git

### Steps

1. Clone the backend repository:

   ```bash
   git clone https://github.com/om292/document-access-control-app.git
   ```

2. Open the backend directory:

   ```bash
   cd document-access-control-app/document-access-control-api-backend
   ```

3. Set the required environment variables in your PowerShell session or IDE run configuration. `.env.example` documents the variable names. A plain `.env` file is not automatically loaded by Spring Boot unless a separate dotenv loader is configured.

4. Keep real credentials out of source control. The `.env` file, if you use a tool that loads it, must remain private and untracked.

5. Build:

   ```powershell
   .\mvnw.cmd clean package
   ```

6. Run:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

The default local backend address is `http://localhost:8080`.

## 9. Swagger / OpenAPI

When the backend is running:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html` (the `/swagger-ui.html` alias may redirect)
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

For the deployed backend, replace `localhost:8080` with the Render service hostname.

## 10. Deployment

The backend is deployed as a Render Web Service and connects to MongoDB Atlas.

- Backend repository: https://github.com/om292/document-access-control-app
- Render service: https://document-access-control-app.onrender.com
- Swagger UI: https://document-access-control-app.onrender.com/swagger-ui/index.html
- Compatibility URL supplied in the evaluation mail: https://document-access-control-app.onrender.com/swagger-ui.html

Configure the production environment variables in Render. In particular, set `MONGODB_URI`, a strong `JWT_SECRET`, `COOKIE_SECURE=true`, an appropriate `COOKIE_SAME_SITE` value, and `CORS_ALLOWED_ORIGIN` to the deployed frontend origin.

Render free instances may spin down after inactivity, so the first request after inactivity can take longer.

## 11. Security and business rules

- Passwords are stored as BCrypt hashes, not plaintext.
- Authentication uses JWT cookies configured by the backend.
- CSRF protection is enabled for state-changing requests.
- ADMIN endpoints require the ADMIN role.
- User access-request and download endpoints require the USER role.
- A document download is allowed only if the authenticated user has an `APPROVED` request for that document.
- Document deactivation makes the document inactive.
- Secrets and credentials must be supplied through environment variables and must not be committed to Git.

## 12. Frontend and submission links

The frontend is maintained separately in the repository `document-access-control-app-frontend`, in the project folder `document-access-control-frontend`.

- Frontend GitHub repository: https://github.com/om292/document-access-control-app-frontend
- Frontend live URL: https://document-access-control-app-fronten.vercel.app
- Backend GitHub repository: https://github.com/om292/document-access-control-app
- Backend live URL: https://document-access-control-app.onrender.com
- Backend Swagger UI: https://document-access-control-app.onrender.com/swagger-ui/index.html

The frontend calls this backend API using the deployed backend base URL and includes cookies/credentials and CSRF headers as required by the authentication configuration. These are the project URLs to enter in the trainer's submission form; updating this README does not submit that form automatically.
