# Lista Compras

PWA mobile-first para montar listas de compras e estimar o total antes de ir ao mercado.

## Como rodar

```bash
docker compose up --build
```

- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- PostgreSQL: localhost:5432

## Login

O backend já está preparado para OAuth2 com Google e Facebook. Para ambiente local rápido, o frontend usa também o botão **Entrar em modo demo**, que cria um usuário e retorna JWT.

Para usar OAuth real, configure:

```env
GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=
FACEBOOK_CLIENT_ID=
FACEBOOK_CLIENT_SECRET=
JWT_SECRET=
```

## Endpoints principais

- `GET /api/me`
- `PATCH /api/me/onboarding`
- `POST /api/auth/refresh`
- `POST /api/auth/dev-login`
- `GET /api/lists`
- `POST /api/lists`
- `GET /api/lists/{id}`
- `POST /api/lists/{id}/items`
- `PATCH /api/lists/{id}/items/{itemId}`
- `DELETE /api/lists/{id}/items/{itemId}`
- `POST /api/lists/{id}/duplicate`

Todas as operações de listas e itens filtram o `usuario_id` do token JWT na camada de Service.
