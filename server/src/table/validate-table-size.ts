const MAX_ROWS = 1000;
const MAX_COLUMNS = 6;

export type TableSize = { rows: number; columns: number };

function isDimension(value: unknown, maximum: number): value is number {
  return typeof value === "number" && Number.isInteger(value) && value >= 1 && value <= maximum;
}

export function validateTableSize(input: unknown): TableSize | { error: string } {
  if (typeof input !== "object" || input === null || !("rows" in input) || !("columns" in input)) {
    return { error: "Both rows and columns are required." };
  }

  const { rows, columns } = input;
  if (!isDimension(rows, MAX_ROWS)) {
    return { error: `rows must be an integer from 1 to ${MAX_ROWS}.` };
  }
  if (!isDimension(columns, MAX_COLUMNS)) {
    return { error: `columns must be an integer from 1 to ${MAX_COLUMNS}.` };
  }
  return { rows, columns };
}
