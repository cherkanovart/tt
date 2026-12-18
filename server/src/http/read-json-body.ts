import type { IncomingMessage } from "node:http";
import { HttpStatus } from "./http-status.ts";

const BODY_LIMIT_BYTES = 1024;
const utf8Decoder = new TextDecoder("utf-8", { fatal: true, ignoreBOM: true });

type JsonRequest = Pick<IncomingMessage, "headers" | "iterator">;
type JsonErrorStatus =
  | typeof HttpStatus.BAD_REQUEST
  | typeof HttpStatus.PAYLOAD_TOO_LARGE
  | typeof HttpStatus.UNSUPPORTED_MEDIA_TYPE;
type JsonBody = { value: unknown } | { status: JsonErrorStatus; error: string };

export async function readJsonBody(request: JsonRequest): Promise<JsonBody> {
  const mediaType = request.headers["content-type"]?.split(";", 1)[0].trim().toLowerCase();
  if (mediaType !== "application/json") {
    return { status: HttpStatus.UNSUPPORTED_MEDIA_TYPE, error: "Expected application/json." };
  }

  const chunks: Buffer[] = [];
  let byteCount = 0;

  for await (const chunk of request.iterator({ destroyOnReturn: false })) {
    byteCount += chunk.length;
    if (byteCount > BODY_LIMIT_BYTES) {
      return { status: HttpStatus.PAYLOAD_TOO_LARGE, error: "Request body is too large." };
    }
    chunks.push(chunk);
  }

  try {
    const json = utf8Decoder.decode(Buffer.concat(chunks));
    return { value: JSON.parse(json) };
  } catch {
    return { status: HttpStatus.BAD_REQUEST, error: "Invalid JSON." };
  }
}
