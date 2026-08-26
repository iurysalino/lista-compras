FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM node:22-alpine
WORKDIR /app
RUN npm install -g serve@14
COPY --from=build /app/dist ./dist
COPY scripts ./scripts
ENV PORT=8080
EXPOSE 8080
CMD ["sh", "-c", "node scripts/write-env.mjs && serve -s dist -l tcp://0.0.0.0:${PORT}"]
