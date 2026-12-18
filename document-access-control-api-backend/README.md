# Document Access Control API Backend

A backend-only implementation of the T.I.M.E. FSD-16 **Document Access Control System** assignment. The backend lets users register, sign in, view available documents, request access and download a file only after an administrator approves that user's request.

## Assignment scope

This repository contains the backend API only. The React/frontend work is intentionally deferred. The PDF's critical rule is enforced on the server: **a USER cannot download a document unless an APPROVED access request exists for that same user and document**. Hiding a download button in a future frontend is not treated as security.

## Technology

- Java 21
- Spring Boot 3.5.7
- Spring Web, Spring Security, Spring Data MongoDB, Bean Validation
- MongoDB for users, document metadata and access requests
- MongoDB GridFS for uploaded file content
- JWT (JJWT 0.12.6) in an HttpOnly cookie
- CSRF protection using `XSRF-TOKEN` cookie and `X-XSRF-TOKEN` request header
- Springdoc OpenAPI / Swagger UI
- Maven Wrapper

## Roles and permissions

| Action | USER | ADMIN |
|---|---:|---:|
| Register an account | Yes (new accounts always receive USER) | Not through public registration |
| Log in / log out | Yes | Yes |
| View active documents | Yes | Yes |
| Upload / update / deactivate documents | No | Yes |
| Request access to a document | Yes | No |
| View own access requests | Yes | No |
| View pending requests and approve/reject | No | Yes |
| Download a document | Only after their own request is APPROVED | Not exposed as a user download action |

An administrator account is created on application startup only when `APP_ADMIN_EMAIL` and a strong `APP_ADMIN_PASSWORD` are configured. Public registration never accepts a role field and cannot create an ADMIN.

## API endpoints

All paths are relative to `http://localhost:8080`.

### Authentication

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/auth/csrf` | Obtain a CSRF token before a state-changing request |
| POST | `/api/auth/register` | Register a USER |
| POST | `/api/auth/login` | Authenticate and set the HttpOnly `accessToken` cookie |
| POST | `/api/auth/logout` | Revoke the current token and clear the cookie |
| GET | `/api/auth/me` | Return the signed-in user's safe profile |

### Documents and USER access

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/documents` | List active document metadata |
| POST | `/api/documents/{id}/access-requests` | Submit an access request |
| GET | `/api/access-requests/my` | List the signed-in USER's requests |
| GET | `/api/documents/{id}/download` | Download only when this USER has an APPROVED request |

### ADMIN operations

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/admin/documents` | Upload a document and metadata (`multipart/form-data`: title, optional description/category, file) |
| GET | `/api/admin/documents` | List all documents, including inactive ones |
| PATCH | `/api/admin/documents/{id}` | Update metadata and/or active status |
| DELETE | `/api/admin/documents/{id}` | Deactivate a document without deleting its audit-relevant metadata |
| GET | `/api/admin/access-requests?status=PENDING` | List pending requests |
| PATCH | `/api/admin/access-requests/{id}/decision` | Approve or reject a pending request |

Decision body example:

```json
{
  "status": "APPROVED",
  "reviewComment": "Access granted for the project."
}
```

For rejection, set `status` to `REJECTED` and include an explanation in `reviewComment`.

## Database collections

- `users`: name, unique email, BCrypt password hash, role, active state, timestamps. Password hashes are never returned by API responses.
- `documents`: title, description, category, original filename, MIME type, size, GridFS file ID, uploader, active state and timestamps.
- `access_requests`: document/user references and display snapshots, reason, `PENDING` / `APPROVED` / `REJECTED` status, reviewer and decision timestamps/comments.
- `fs.files` and `fs.chunks`: binary document contents managed by MongoDB GridFS.
- `revoked_tokens`: revoked JWT IDs with an expiry TTL index; expired revocation records are automatically cleaned up by MongoDB.

## Configuration

Copy `.env.example` values into your environment. Do not commit `.env`, database credentials, JWT secrets or real admin passwords.

Required for an Atlas deployment:

- `MONGODB_URI`: MongoDB Atlas connection string, including the database name.
- `JWT_SECRET`: Base64-encoded random secret decoding to at least 32 bytes.

Optional:

- `PORT` (default `8080`)
- `JWT_EXPIRATION_MS` (default `3600000`)
- `COOKIE_SECURE` (set `true` behind HTTPS; leave `false` for local HTTP)
- `COOKIE_SAME_SITE` (default `Lax`)
- `CORS_ALLOWED_ORIGIN` (default `http://localhost:5173`)
- `APP_ADMIN_NAME`, `APP_ADMIN_EMAIL`, `APP_ADMIN_PASSWORD` (bootstrap the first ADMIN; password must be at least 12 characters)
- `MAX_FILE_SIZE` (default `20MB`)
- `MAX_REQUEST_SIZE` (default `22MB`)

`application.properties` contains a clearly marked development-only JWT secret so the project can start locally without extra setup. Replace it with a private environment variable before deployment. Never use that development secret in production.

## Run locally (Windows PowerShell)

1. Install JDK 21.
2. Start MongoDB locally or create an Atlas database and set `MONGODB_URI` in the same terminal.
3. (Optional) Set an admin account before first startup:

```powershell
$env:APP_ADMIN_NAME = "System Administrator"
$env:APP_ADMIN_EMAIL = "admin@example.com"
$env:APP_ADMIN_PASSWORD = "Choose-A-Strong-Password-Here"
```

4. From this project directory, run:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

5. Open Swagger UI: `http://localhost:8080/swagger-ui.html`.

For local MongoDB, the default database is `document_access_control_db`. For Atlas, URL-encode special characters in the database password before putting the URI in `MONGODB_URI`.

## Swagger authentication / CSRF flow

1. Execute `GET /api/auth/csrf`.
2. Copy the returned token and click Swagger's **Authorize** button. Paste it into the `X-XSRF-TOKEN` header scheme.
3. Execute `POST /api/auth/register` or `POST /api/auth/login`.
4. Login sets the JWT in an HttpOnly `accessToken` cookie. The browser sends it automatically to protected endpoints; the JWT is not returned in JSON.
5. For POST/PATCH/DELETE calls, keep sending the current CSRF header. If the CSRF token expires or is missing, call the CSRF endpoint again and authorize with the fresh token.

Swagger runs in the same browser origin as the API. For a separate frontend, configure `CORS_ALLOWED_ORIGIN` to that exact frontend origin and send requests with credentials enabled.

## File security and approval enforcement

- Uploads are stored in MongoDB GridFS; document metadata is stored separately in `documents`.
- Only supported document/image MIME types are accepted: PDF, DOC, DOCX, TXT, PNG and JPEG.
- Access requests are associated with the authenticated user's database ID. The client cannot choose the requesting user ID or role.
- Duplicate pending or approved requests for the same user/document are rejected.
- ADMIN decisions can only change a `PENDING` request to `APPROVED` or `REJECTED`.
- The download endpoint loads the authenticated user from the database and checks for an `APPROVED` access request matching both user ID and document ID before reading the GridFS content. Missing approval returns HTTP 403.
- Deactivated documents cannot be requested or downloaded.

## Verification checklist

See [`VERIFICATION.md`](VERIFICATION.md) for the manual end-to-end test cases, including the negative test that an unapproved USER download must return 403.

## Branch workflow

See [`BRANCHING.md`](BRANCHING.md) for the recommended `main` / `develop` workflow and feature, bugfix, hotfix and release branch types. A ZIP file does not contain Git history or remote branches; create the branches in GitHub/Git before uploading commits.

## Important scope note

The assignment PDF also mentions frontend pages and live frontend/backend deployment links. This deliverable intentionally implements the backend only, as requested for the current milestone. Add the frontend and deployment URLs when those parts are completed.

## Live deployment

Backend live URL: https://document-access-control-app.onrender.com
