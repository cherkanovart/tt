import assert from "node:assert/strict";
import { Readable } from "node:stream";
import { test } from "node:test";
import { readJsonBody } from "./read-json-body.ts";

function readChunks(...chunks: Buffer[]) {
  const request = Object.assign(Readable.from(chunks), {
    headers: { "content-type": "application/json" },
  });
  return readJsonBody(request);
}

test("reads split UTF-8 characters and enforces the byte limit across chunks", async () => {
  const value = { rows: 1, columns: 1, label: "é" };
  const json = Buffer.from(JSON.stringify(value));
  const split = json.indexOf("é") + 1;
  const padding = Buffer.alloc(1024 - json.length, " ");
  const chunks = [json.subarray(0, split), json.subarray(split), padding];

  const accepted = await readChunks(...chunks);
  assert.deepEqual(accepted, { value });

  const rejected = await readChunks(...chunks, Buffer.from(" "));
  assert.ok("status" in rejected);
  assert.equal(rejected.status, 413);
});
