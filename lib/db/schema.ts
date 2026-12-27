import { pgTable, pgEnum, uuid, text, varchar, numeric, integer, boolean, timestamp, date, index } from "drizzle-orm/pg-core";

export const borrowerType = pgEnum("borrower_type", ["INDIVIDUAL", "GROUP"]);
export const loanStatus = pgEnum("loan_status", ["PENDING", "APPROVED", "REJECTED", "DISBURSED", "COMPLETED", "DEFAULTED"]);
export const paymentMethod = pgEnum("payment_method", ["CASH", "BANK", "MOBILE_MONEY"]);
export const documentType = pgEnum("document_type", ["BORROWER_PASSPORT", "BORROWER_FULL_PHOTO", "GUARANTOR_PASSPORT", "GUARANTOR_FULL_PHOTO", "COLLATERAL_PHOTO", "OTHER"]);

export const appUsers = pgTable("app_users", {
  id: text("id").primaryKey(),
  email: text("email").notNull(),
  fullName: text("full_name").notNull(),
  role: varchar("role", { length: 20 }).notNull().default("OWNER"),
  createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
});

export const borrowers = pgTable("borrowers", {
  id: uuid("id").defaultRandom().primaryKey(),
  borrowerId: varchar("borrower_id", { length: 30 }).notNull().unique(),
  type: borrowerType("type").notNull().default("INDIVIDUAL"),
  fullName: varchar("full_name", { length: 180 }).notNull(),
  phone: varchar("phone", { length: 30 }).notNull(),
  email: varchar("email", { length: 180 }),
  nationalId: varchar("national_id", { length: 80 }),
  address: text("address"),
  occupation: varchar("occupation", { length: 120 }),
  groupName: varchar("group_name", { length: 180 }),
  notes: text("notes"),
  createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
}, (t) => [index("borrowers_name_idx").on(t.fullName), index("borrowers_phone_idx").on(t.phone)]);

export const guarantors = pgTable("guarantors", {
  id: uuid("id").defaultRandom().primaryKey(),
  guarantorId: varchar("guarantor_id", { length: 30 }).notNull().unique(),
  borrowerId: uuid("borrower_id").notNull().references(() => borrowers.id, { onDelete: "cascade" }),
  fullName: varchar("full_name", { length: 180 }).notNull(),
  phone: varchar("phone", { length: 30 }).notNull(),
  nationalId: varchar("national_id", { length: 80 }),
  relationship: varchar("relationship", { length: 100 }),
  address: text("address"),
  createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
}, (t) => [index("guarantors_borrower_idx").on(t.borrowerId)]);

export const loans = pgTable("loans", {
  id: uuid("id").defaultRandom().primaryKey(),
  loanNumber: varchar("loan_number", { length: 30 }).notNull().unique(),
  borrowerId: uuid("borrower_id").notNull().references(() => borrowers.id),
  principal: numeric("principal", { precision: 14, scale: 2 }).notNull(),
  interestRate: numeric("interest_rate", { precision: 7, scale: 3 }).notNull(),
  interestType: varchar("interest_type", { length: 20 }).notNull().default("FLAT"),
  termMonths: integer("term_months").notNull(),
  totalDue: numeric("total_due", { precision: 14, scale: 2 }).notNull(),
  purpose: text("purpose"),
  status: loanStatus("status").notNull().default("PENDING"),
  applicationDate: date("application_date").notNull().defaultNow(),
  dueDate: date("due_date"),
  disbursedAt: timestamp("disbursed_at", { withTimezone: true }),
  createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
}, (t) => [index("loans_borrower_idx").on(t.borrowerId), index("loans_status_idx").on(t.status)]);

export const repayments = pgTable("repayments", {
  id: uuid("id").defaultRandom().primaryKey(),
  receiptNumber: varchar("receipt_number", { length: 35 }).notNull().unique(),
  loanId: uuid("loan_id").notNull().references(() => loans.id),
  amount: numeric("amount", { precision: 14, scale: 2 }).notNull(),
  method: paymentMethod("method").notNull().default("CASH"),
  reference: varchar("reference", { length: 120 }),
  receivedAt: timestamp("received_at", { withTimezone: true }).notNull().defaultNow(),
  notes: text("notes"),
}, (t) => [index("repayments_loan_idx").on(t.loanId)]);

export const collaterals = pgTable("collaterals", {
  id: uuid("id").defaultRandom().primaryKey(),
  borrowerId: uuid("borrower_id").notNull().references(() => borrowers.id),
  loanId: uuid("loan_id").references(() => loans.id),
  description: text("description").notNull(),
  estimatedValue: numeric("estimated_value", { precision: 14, scale: 2 }),
  serialNumber: varchar("serial_number", { length: 120 }),
  createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
});

export const documents = pgTable("documents", {
  id: uuid("id").defaultRandom().primaryKey(),
  documentType: documentType("document_type").notNull(),
  borrowerId: uuid("borrower_id").references(() => borrowers.id, { onDelete: "cascade" }),
  guarantorId: uuid("guarantor_id").references(() => guarantors.id, { onDelete: "cascade" }),
  collateralId: uuid("collateral_id").references(() => collaterals.id, { onDelete: "cascade" }),
  objectKey: text("object_key").notNull().unique(),
  originalName: varchar("original_name", { length: 255 }).notNull(),
  mimeType: varchar("mime_type", { length: 50 }).notNull(),
  sizeBytes: integer("size_bytes").notNull(),
  createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
});

export const auditLogs = pgTable("audit_logs", {
  id: uuid("id").defaultRandom().primaryKey(),
  actorId: text("actor_id").notNull(),
  action: varchar("action", { length: 100 }).notNull(),
  entityType: varchar("entity_type", { length: 80 }).notNull(),
  entityId: text("entity_id"),
  details: text("details"),
  createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
}, (t) => [index("audit_logs_created_idx").on(t.createdAt)]);
