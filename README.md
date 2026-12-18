# Table

A Kotlin and Jetpack Compose tablet app with a Node.js and TypeScript API.

The server generates a fresh table of random strings for each request. Values may repeat. The server stores no tables.

## Run the server

Use Node.js 24 and npm. From the repository root, run

```sh
cd server
npm ci
npm run dev
```

The server listens on `127.0.0.1:8080` by default. Set `HOST` or `PORT` to change the address.

## Run the Android app

With the server running, open `android/` in Android Studio and run `app` on a tablet emulator. See the [Android setup and test instructions](android/README.md) for SDK requirements and command-line steps.

## Generate a table

Send a JSON object with integer `rows` (1–1000) and `columns` (1–6). The request body can contain up to 1024 UTF-8 bytes.

```sh
curl -i http://127.0.0.1:8080/table \
  -H 'Content-Type: application/json' \
  -d '{"rows":2,"columns":3}'
```

An example response for a 2 × 3 table is

```json
{"cells":[["Apple","Pear","Fig"],["Kiwi","Fig","Lime"]]}
```

Invalid dimensions, malformed JSON or invalid UTF-8 return `400`. Oversized requests return `413`. Missing or unsupported content types return `415`. Each error response includes a non-empty `error` string.

## Code and tests

[Startup](server/src/index.ts) reads the environment and opens the listening port. The [HTTP module](server/src/http/index.ts) routes requests, reads JSON and writes responses. The [table module](server/src/table/index.ts) validates dimensions and generates cells independently of HTTP.

Run `npm run check` from `server/` to check lint rules, formatting and types, then run all tests. The [HTTP tests](server/test/table.integration.test.ts) start their own server on a free port. Unit tests live beside the modules they exercise.

| Command | Purpose |
| --- | --- |
| `npm run lint` | Check the source and tests with Oxlint |
| `npm run lint:fix` | Apply automatic lint fixes |
| `npm run format:check` | Check formatting with Prettier |
| `npm run format` | Apply Prettier formatting |
| `npm test` | Run both suites |
| `npm run test:unit` | Run the generator and JSON reader tests |
| `npm run test:integration` | Run the HTTP tests |
| `npm run typecheck` | Check TypeScript types |
| `npm run test:coverage` | Run both suites and report coverage of the application code |
