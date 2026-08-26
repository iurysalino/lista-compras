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
GOOGLE_CLIENT_ID=seu-google-client-id
GOOGLE_CLIENT_SECRET=seu-google-client-secret
FACEBOOK_CLIENT_ID=seu-facebook-app-id
FACEBOOK_CLIENT_SECRET=seu-facebook-app-secret
```

Se `GOOGLE_CLIENT_ID` ou `FACEBOOK_CLIENT_ID` estiverem criadas em branco no Railway, remova essas variaveis. Client id vazio impede o Spring de iniciar.

No Google Cloud Console, em Authorized redirect URIs, cadastre exatamente:

```text
https://url-publica-do-backend/login/oauth2/code/google
```

Exemplo:

```text
https://backend-production-19b4.up.railway.app/login/oauth2/code/google
```

No Facebook Login, em Valid OAuth Redirect URIs, cadastre:

```text
https://url-publica-do-backend/login/oauth2/code/facebook
```

Depois de gerar o dominio publico do backend, use essa URL no frontend.

## Frontend

Crie outro servico a partir do mesmo repo GitHub e configure:

- Root Directory: `frontend`
- Build Command: `npm ci && npm run build`
- Start Command: `npm run start`
- Public Networking Port: `8080`

Variaveis:

```env
PORT=8080
VITE_API_URL=https://url-publica-do-backend/api
VITE_BACKEND_URL=https://url-publica-do-backend
```

Use a URL publica do backend no frontend. O `npm run start` gera `dist/env.js` na inicializacao para o app React ler essas URLs em runtime. Isso evita o frontend ficar preso em `localhost` quando o build ja foi feito.

O aviso de egress do Railway e importante para comunicacao servidor-servidor, por exemplo backend acessando banco ou outro servico dentro do Railway. Nesses casos, prefira endpoints privados quando disponiveis. Para frontend estatico chamando API pelo navegador, mantenha a URL publica.

Nao adicione porta na URL publica do frontend. Abra apenas `https://seu-frontend.up.railway.app`. A porta e interna ao Railway. Se configurar Public Networking Port como `8081`, o app tambem precisa escutar `8081`; neste projeto o padrao esperado e `8080`.

## Erro comum

Se aparecer:

```text
Railpack could not determine how to build the app
The app contents analyzed contains: backend/, frontend/
```

O servico foi criado apontando para a raiz do repo. Edite o servico e defina o Root Directory correto:

- Backend: `backend`
- Frontend: `frontend`
