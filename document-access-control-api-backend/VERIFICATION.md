# Backend verification checklist

Run the project against a disposable MongoDB database. Use a test USER account and a separately bootstrapped ADMIN account.

## Build and startup

- [ ] `./mvnw clean verify` (Windows: `.\mvnw.cmd clean verify`) succeeds.
- [ ] Application starts and connects to the configured MongoDB database.
- [ ] Swagger UI opens at `/swagger-ui.html`.

## Authentication and authorization

- [ ] Register creates a USER; response never contains `passwordHash`.
- [ ] Duplicate email registration returns 409.
- [ ] Login sets an HttpOnly `accessToken` cookie and does not return the JWT in JSON.
- [ ] Protected endpoint without a valid cookie returns 401.
- [ ] USER request to `/api/admin/**` returns 403.
- [ ] Logout clears the cookie and revokes the JWT ID; replaying the old cookie returns 401.
- [ ] POST/PATCH/DELETE without a valid `X-XSRF-TOKEN` returns 403.

## Document access business rule (critical)

1. [ ] ADMIN uploads a test PDF; metadata appears in the `documents` collection and file bytes are stored in GridFS.
2. [ ] USER can see the active document in `GET /api/documents`.
3. [ ] USER attempts `GET /api/documents/{id}/download` before requesting access: **403**.
4. [ ] USER submits an access request; it is persisted with `PENDING` status.
5. [ ] USER attempts download while request is PENDING: **403**.
6. [ ] ADMIN approves the request.
7. [ ] USER downloads the same document successfully; downloaded bytes match the uploaded file.
8. [ ] A second USER still receives **403** for that document until their own request is approved.
9. [ ] ADMIN rejects a different USER request; that USER receives **403** on download.
10. [ ] Deactivating a document prevents new requests and downloads.
11. [ ] A USER cannot call admin document or approval endpoints.
12. [ ] A USER cannot submit an access request on behalf of another user because requester identity is derived from the authenticated session.

Do not mark the project fully verified until these checks have been executed against the actual database and running application.
