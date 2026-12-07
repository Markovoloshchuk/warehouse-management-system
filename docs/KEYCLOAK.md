
# Keycloak Configuration

## Realm

The application uses the `warehouse` realm.

- Realm name: `warehouse`
- Issuer URI: `http://localhost:8180/realms/warehouse`
- OIDC client: `warehouse-backend`
- Client authentication: enabled
- Standard Flow: enabled
- Realm roles: `USER`, `ADMIN`

The application uses Keycloak for OIDC authentication and JWT-based API authorization.

## Environment Variables

Copy `.env.example` to `.env` and configure the local values.

Required variables:

- `KEYCLOAK_ADMIN_USERNAME`
- `KEYCLOAK_ADMIN_PASSWORD`
- `KEYCLOAK_CLIENT_SECRET`
- `DB_PASSWORD`

Never commit `.env` or actual credentials to Git.

## Realm Export

The realm configuration is stored in:

`keycloak/realm-export/warehouse-realm.json`

To export the current realm configuration, stop Keycloak and run:

```bash
mkdir -p keycloak/realm-export

docker compose stop keycloak

docker compose run --rm --no-deps \
  -v "$PWD/keycloak/realm-export:/export" \
  keycloak \
  export --dir /export --realm warehouse --users skip

docker compose up -d keycloak
```

The export intentionally skips user accounts. Test users should be created manually after importing the realm.

Review the exported JSON before committing it. Do not store real client secrets or passwords in the repository.

## Realm Import

To import the realm into a new Keycloak installation:

1. Configure the environment variables in `.env`.
2. Start the database service if the Keycloak configuration uses PostgreSQL.
3. Make sure Keycloak is not running.
4. Execute:

```bash
docker compose run --rm --no-deps \
  -v "$PWD/keycloak/realm-export:/import:ro" \
  keycloak \
  import --dir /import --override false
```

5. Start Keycloak:

```bash
docker compose up -d keycloak
```

The `--override false` option prevents overwriting an existing realm.

After import:

- Open the Keycloak Admin Console.
- Select the `warehouse` realm.
- Open Clients → `warehouse-backend` → Credentials.
- Generate a new client secret if necessary.
- Update `KEYCLOAK_CLIENT_SECRET` in the local `.env`.
- Restart the Spring Boot backend.
- Create test users and assign the appropriate `USER` or `ADMIN` realm role.

## Verification

Verify that the following endpoint is available:

`http://localhost:8180/realms/warehouse/.well-known/openid-configuration`

Then verify:

- OIDC login works.
- `/api/auth/me` returns the authenticated username and authorities.
- A regular USER cannot delete products.
- An ADMIN can delete products.
- JWT authentication works for protected API endpoints.
