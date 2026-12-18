import { generateTable } from "./generate-table.ts";
import { validateTableSize } from "./validate-table-size.ts";

export function handleTableRequest(input: unknown) {
  const size = validateTableSize(input);
  if ("error" in size) return size;

  return { cells: generateTable(size) };
}
