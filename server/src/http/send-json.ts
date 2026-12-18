import type { ServerResponse } from "node:http";
import { HttpStatus } from "./http-status.ts";

export function sendJson(
  response: ServerResponse,
  status: HttpStatus,
  body: Record<string, unknown>,
) {
  if (status === HttpStatus.PAYLOAD_TOO_LARGE) response.setHeader("Connection", "close");
  response.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Cache-Control": "no-store",
  });
  response.end(JSON.stringify(body));
}
