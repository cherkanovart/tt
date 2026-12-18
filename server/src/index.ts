import { createTableServer } from "./http/index.ts";

const host = process.env.HOST ?? "127.0.0.1";
const port = Number(process.env.PORT ?? "8080");

if (!Number.isInteger(port) || port < 1 || port > 65535) {
  throw new Error("PORT must be an integer from 1 to 65535.");
}

createTableServer().listen(port, host, () => {
  console.log(`Listening on ${host}:${port} (POST /table)`);
});
