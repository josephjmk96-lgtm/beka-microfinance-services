import { eq, sql } from "drizzle-orm";
import { auth } from "@/lib/auth/server";
import { db } from "@/lib/db";
import { appUsers } from "@/lib/db/schema";

export async function currentOwner() {
  const { data, error } = await auth.getSession();
  if (error || !data?.user) return null;

  const user = data.user;
  const existing = await db.select().from(appUsers).where(eq(appUsers.id, user.id)).limit(1);
  if (existing[0]?.role === "OWNER") return { ...user, fullName: existing[0].fullName };

  if (!existing[0]) {
    const name = user.name?.trim() || user.email;
    await db.execute(sql`
      INSERT INTO app_users (id, email, full_name, role)
      SELECT ${user.id}, ${user.email}, ${name}, 'OWNER'
      WHERE NOT EXISTS (SELECT 1 FROM app_users WHERE role = 'OWNER')
      ON CONFLICT DO NOTHING
    `);
  }

  const profile = await db.select().from(appUsers).where(eq(appUsers.id, user.id)).limit(1);
  return profile[0]?.role === "OWNER" ? { ...user, fullName: profile[0].fullName } : null;
}

export async function requireOwner() {
  const owner = await currentOwner();
  if (!owner) throw new Error("UNAUTHORIZED");
  return owner;
}
