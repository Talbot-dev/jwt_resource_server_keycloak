# Docker local

Este proyecto queda autocontenido con Docker Compose para desarrollo local.

## Levantar todo

```bash
docker compose --env-file .env.docker up --build
```

Servicios expuestos:

- App Spring Boot: `http://localhost:9090`
- Keycloak: `http://localhost:8090`

## Credenciales incluidas

Consola de administración de Keycloak:

- Usuario: `glud_web_admin`
- Contraseña: `gludadmin2026`

Cliente OIDC del proyecto:

- Realm: `glud_webpage_authentication`
- Client ID: `glud_auth`
- Client Secret: `JilQh87Y2e2gENOdNSYazD6x4ONQI6Ih`

Usuarios de prueba:

- Usuario normal: `local_user` / `user`
- Usuario admin: `local_admin` / `admin`

## Obtener token

Token para usuario normal:

```bash
curl --request POST \
  --url http://localhost:8090/realms/glud_webpage_authentication/protocol/openid-connect/token \
  --header "Content-Type: application/x-www-form-urlencoded" \
  --data "grant_type=password" \
  --data "client_id=glud_auth" \
  --data "client_secret=JilQh87Y2e2gENOdNSYazD6x4ONQI6Ih" \
  --data "username=gluduser" \
  --data "password=gluduser123"
```

Token para admin:

```bash
curl --request POST \
  --url http://localhost:8090/realms/glud_webpage_authentication/protocol/openid-connect/token \
  --header "Content-Type: application/x-www-form-urlencoded" \
  --data "grant_type=password" \
  --data "client_id=glud_auth" \
  --data "client_secret=JilQh87Y2e2gENOdNSYazD6x4ONQI6Ih" \
  --data "username=gludadmin" \
  --data "password=gludadmin123"
```

## Probar la API

Usa el `access_token` que devuelve Keycloak:

```bash
curl http://localhost:9090/api/public/status
```

```bash
curl --header "Authorization: Bearer TU_ACCESS_TOKEN" \
  http://localhost:9090/api/user/me
```

```bash
curl --header "Authorization: Bearer TU_ACCESS_TOKEN" \
  http://localhost:9090/api/user/email-scope
```

```bash
curl --header "Authorization: Bearer TU_ACCESS_TOKEN" \
  http://localhost:9090/api/admin/panel
```

## Reiniciar desde cero

```bash
docker compose down -v
docker compose --env-file .env.docker up --build
```

Eso borra la base de datos de Keycloak y vuelve a importar el realm con los usuarios y credenciales definidos en `docker/keycloak/import/glud_webpage_authentication-realm.json`.
