import crypto from "node:crypto";
import type { TableSize } from "./validate-table-size.ts";

const WORDS = ["Apple", "Cherry", "Fig", "Grape", "Kiwi", "Lemon", "Lime", "Mango", "Pear", "Plum"];

export function generateTable({ rows, columns }: TableSize): string[][] {
  return Array.from({ length: rows }, () =>
    Array.from({ length: columns }, () => WORDS[crypto.randomInt(WORDS.length)]),
  );
}
