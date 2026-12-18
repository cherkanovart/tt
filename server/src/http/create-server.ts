import { createServer, type IncomingMessage, type ServerResponse } from "node:http";
import { handleTableRequest } from "../table/index.ts";
import { HttpStatus } from "./http-status.ts";
import { readJsonBody } from "./read-json-body.ts";
import { sendJson } from "./send-json.ts";

async function routeRequest(request: IncomingMessage, response: ServerResponse) {
  if (request.url !== "/table") {
    return sendJson(response, HttpStatus.NOT_FOUND, { error: "Endpoint not found." });
  }
  if (request.method !== "POST") {
    response.setHeader("Allow", "POST");
    return sendJson(response, HttpStatus.METHOD_NOT_ALLOWED, { error: "Use POST." });
  }

  const body = await readJsonBody(request);
  if ("error" in body) return sendJson(response, body.status, { error: body.error });

  const result = handleTableRequest(body.value);
  const status = "error" in result ? HttpStatus.BAD_REQUEST : HttpStatus.OK;
  sendJson(response, status, result);
}

export function createTableServer() {
  return createServer(async (request, response) => {
    try {
      await routeRequest(request, response);
    } catch (error) {
      if (request.aborted || response.destroyed) return;
      console.error(error);
      if (response.headersSent) {
        response.destroy();
        return;
      }
      sendJson(response, HttpStatus.INTERNAL_SERVER_ERROR, { error: "Internal server error." });
    }
  });
}
