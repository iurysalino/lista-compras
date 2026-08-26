import { writeFileSync } from "node:fs";

const apiUrl = process.env.VITE_API_URL || "http://localhost:8080/api";
const backendUrl = process.env.VITE_BACKEND_URL || "http://localhost:8080";

const content = `window.__APP_CONFIG__ = ${JSON.stringify({
  VITE_API_URL: apiUrl,
  VITE_BACKEND_URL: backendUrl
})};`;

writeFileSync("dist/env.js", content);
