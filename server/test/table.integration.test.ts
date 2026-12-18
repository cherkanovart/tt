import assert from "node:assert/strict";
import { once } from "node:events";
import { after, before, test } from "node:test";
import { createTableServer } from "../src/http/index.ts";

const server = createTableServer();
const validBody = JSON.stringify({ rows: 1, columns: 1 });
let baseUrl: string;

before(async () => {
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const address = server.address();
  assert.ok(address && typeof address === "object");
  baseUrl = `http://127.0.0.1:${address.port}`;
});

after(async () => {
  if (server.listening) {
    await new Promise<void>((resolve, reject) => {
      server.close((error) => (error ? reject(error) : resolve()));
    });
  }
});

type PostOptions = { path?: string; contentType?: string | null };

function post(
  body: string | Buffer<ArrayBuffer>,
  { path = "/table", contentType = "application/json" }: PostOptions = {},
) {
  return fetch(`${baseUrl}${path}`, {
    method: "POST",
    headers: contentType === null ? {} : { "content-type": contentType },
    body: typeof body === "string" ? Buffer.from(body) : body,
    signal: AbortSignal.timeout(3000),
  });
}

async function assertError(response: Response, status: number, message?: string) {
  assert.equal(response.status, status, message);
  assert.match(response.headers.get("content-type") ?? "", /^application\/json\b/);
  const payload: { error: unknown } = await response.json();
  assert.ok(typeof payload.error === "string", message);
  assert.ok(payload.error.trim().length > 0, message);
}

async function assertTable(response: Response, rows: number, columns: number) {
  assert.equal(response.status, 200);
  assert.match(response.headers.get("content-type") ?? "", /^application\/json\b/);

  const payload: { cells: unknown } = await response.json();

  assert.ok(Array.isArray(payload.cells));
  assert.equal(payload.cells.length, rows);

  for (const row of payload.cells) {
    assert.ok(Array.isArray(row));
    assert.equal(row.length, columns);

    for (const cell of row) {
      assert.equal(typeof cell, "string");
      assert.ok(cell.length > 0);
    }
  }
}

for (const [rows, columns, contentType] of [
  [1, 1, "application/json"],
  [2, 3, "application/json; charset=utf-8"],
  [1000, 6, "application/json"],
] as const) {
  test(`returns a ${rows} × ${columns} table of strings`, async () => {
    const response = await post(JSON.stringify({ rows, columns }), { contentType });
    await assertTable(response, rows, columns);
  });
}

test("rejects dimensions above either maximum", async () => {
  for (const dimensions of [
    { rows: 1001, columns: 1 },
    { rows: 1, columns: 7 },
  ]) {
    const body = JSON.stringify(dimensions);
    await assertError(await post(body), 400, body);
  }
});

test("rejects missing, non-positive, fractional, and non-numeric dimensions", async () => {
  for (const value of [undefined, 0, -1, 1.5, "2", true, null]) {
    for (const dimensions of [
      { rows: value, columns: 1 },
      { rows: 1, columns: value },
    ]) {
      const body = JSON.stringify(dimensions);
      await assertError(await post(body), 400, body);
    }
  }
});

test("rejects invalid UTF-8, empty or malformed JSON and non-object values", async () => {
  for (const body of ["", "{", "null", "[]", "42"]) {
    await assertError(await post(body), 400, body);
  }

  const invalidUtf8 = Buffer.concat([
    Buffer.from('{"rows":1,"columns":1,"label":"'),
    Buffer.from([0xc3]),
    Buffer.from('"}'),
  ]);
  await assertError(await post(invalidUtf8), 400, "invalid UTF-8 inside a JSON string");
});

test("rejects unsupported and missing Content-Type headers", async () => {
  await assertError(await post(validBody, { contentType: "text/plain" }), 415, "text/plain");
  await assertError(await post(validBody, { contentType: null }), 415, "missing Content-Type");
});

test("accepts 1024 UTF-8 bytes of JSON and rejects 1025", async () => {
  const json = JSON.stringify({ rows: 2, columns: 2, padding: "é" });
  const atLimit = json + " ".repeat(1024 - Buffer.byteLength(json));

  await assertTable(await post(atLimit), 2, 2);
  await assertError(await post(atLimit + " "), 413);
});

test("advertises POST when the method is not allowed", async () => {
  const response = await fetch(`${baseUrl}/table`);

  assert.equal(response.headers.get("allow"), "POST");
  await assertError(response, 405);
});

test("returns 404 for a valid POST to an unknown path", async () => {
  await assertError(await post(validBody, { path: "/missing" }), 404);
});
