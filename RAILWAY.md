# Deploy no Railway

Este projeto e um monorepo. Nao faca deploy pela raiz do repositorio como se fosse uma unica aplicacao, porque o Railway/Railpack nao vai saber se deve buildar `backend` ou `frontend`.

## Servicos

Crie 3 servicos no mesmo projeto Railway:

1. PostgreSQL
2. Backend
3. Frontend

## Backend

Crie um servico a partir do repo GitHub e configure:

- Root Directory: `backend`
- Build/Runtime: Dockerfile ou Java/Maven detectado automaticamente

Variaveis:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
SPRING_DATASOURCE_USERNAME=${{Postgres.PGUSER}}
SPRING_DATASOURCE_PASSWORD=${{Postgres.PGPASSWORD}}
JWT_SECRET=troque-por-um-valor-grande-e-seguro
FRONTEND_URL=https://url-publica-do-frontend
GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=
FACEBOOK_CLIENT_ID=
FACEBOOK_CLIENT_SECRET=
```

`JWT_SECRET` nao pode ficar vazio e precisa ter pelo menos 32 caracteres. Exemplo para desenvolvimento:

```env
JWT_SECRET=lista-compras-jwt-secret-railway-2026-super-seguro
```

No Railway, se voce criar a variavel `JWT_SECRET` e deixar o valor em branco, o backend falha ao iniciar.

OAuth fica desligado por padrao para o backend subir sem credenciais Google/Facebook durante o MVP. Para ativar OAuth, configure:

```env
OAUTH_ENABLED=true
SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT_ID=seu-client-id
SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT_SECRET=seu-client-secret
SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_SCOPE=openid,profile,email
SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_FACEBOOK_CLIENT_ID=seu-client-id
SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_FACEBOOK_CLIENT_SECRET=seu-client-secret
SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_FACEBOOK_SCOPE=public_profile,email
```

Se `GOOGLE_CLIENT_ID` ou `FACEBOOK_CLIENT_ID` estiverem criadas em branco no Railway, remova essas variaveis. Client id vazio impede o Spring de iniciar.

Depois de gerar o dominio publico do backend, use essa URL no frontend.

## Frontend

Crie outro servico a partir do mesmo repo GitHub e configure:

- Root Directory: `frontend`
- Build Command: `npm ci && npm run build`
- Start Command: `npm run start`

Variaveis:

```env
VITE_API_URL=https://url-publica-do-backend/api
VITE_BACKEND_URL=https://url-publica-do-backend
```

Use a URL publica do backend no frontend. Variaveis `VITE_*` sao embutidas no app React e usadas pelo navegador do usuario, que nao consegue acessar dominios privados internos do Railway.

O aviso de egress do Railway e importante para comunicacao servidor-servidor, por exemplo backend acessando banco ou outro servico dentro do Railway. Nesses casos, prefira endpoints privados quando disponiveis. Para frontend estatico chamando API pelo navegador, mantenha a URL publica.

## Erro comum

Se aparecer:

```text
Railpack could not determine how to build the app
The app contents analyzed contains: backend/, frontend/
```

O servico foi criado apontando para a raiz do repo. Edite o servico e defina o Root Directory correto:

- Backend: `backend`
- Frontend: `frontend`
