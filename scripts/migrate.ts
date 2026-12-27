import { readFile } from "node:fs/promises";
import { neon } from "@neondatabase/serverless";
async function main() {
  if (!process.env.DATABASE_URL) throw new Error("DATABASE_URL is required");
  const sql = neon(process.env.DATABASE_URL);
  const source = await readFile("drizzle/0001_initial.sql", "utf8");
  const statements = source.split(";").map((s) => s.trim()).filter(Boolean);
  for (const statement of statements) await sql.query(statement);
  console.log(`Applied ${statements.length} database statements.`);
}
main().catch((error) => { console.error(error); process.exit(1); });
