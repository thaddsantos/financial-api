# Postman Collection - Financial API

This folder contains the Postman collection and environment files for testing the Financial API.

## Quick Start

1. Open Postman
2. Click "Import" (Ctrl+O or Cmd+O)
3. Select both files:
   - `Financial-API.postman_collection.json`
   - `Financial-API-Environment.postman_environment.json`
4. Select the environment from the dropdown (top right)
5. Start testing

## Workflow

Recommended sequence:

1. **Generate OAuth2 Access Token** - Authenticate against `ms-auth` using `client_credentials`
2. **Encrypt Client Code** - Encrypt `CLI001` for testing
3. **Get Client with Products** - Retrieve unified data using the encrypted code and `access_token`
4. **Direct Service Checks** - Test individual microservices with the same access token

## Notes

- OAuth2 access tokens are generated from `ms-auth`
- `GET /api/cliente-productos/{{encrypted_code}}` returns `403` when the `Authorization` header is missing, empty, or invalid
- Environment variables (`access_token`, `encrypted_code`) are auto-populated by test scripts
- Ensure Docker containers are running before testing

## Recommended environments

- Local: `localhost:8080` for BFF and `localhost:8083` for `ms-auth`
- Docker: same URLs from the host machine, but internal service-to-service calls happen through Docker DNS
