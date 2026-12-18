import assert from "node:assert/strict";
import crypto from "node:crypto";
import { test } from "node:test";
import { generateTable } from "./generate-table.ts";

test("selects a word for each cell in row order and allows repeated words", (t) => {
  const picks = ["first", "last", "last", "first", "first", "last"];
  let next = 0;
  t.mock.method(crypto, "randomInt", (wordCount: number) =>
    picks[next++] === "first" ? 0 : wordCount - 1,
  );

  const cells = generateTable({ rows: 2, columns: 3 });
  const [first, last] = cells[0];
  assert.ok(first && last);
  assert.notEqual(first, last);
  assert.deepEqual(cells, [
    [first, last, last],
    [first, first, last],
  ]);
});
