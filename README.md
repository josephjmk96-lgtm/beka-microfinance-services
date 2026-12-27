# Beka Microfinance Services

A private-owner microfinance management application built with Next.js, Neon Lakebase Postgres, Neon Managed Auth, and private Neon Object Storage.

## Features
- Borrower and guarantor records with unique IDs
- Individual and group loans, approval/disbursement status, interest and repayment tracking
- Collateral records and borrower/guarantor photo categories
- Private image storage with server-side file signature and size validation
- Owner-only access, audit trail, dashboard summaries and reports

## Stack
- Next.js App Router / TypeScript
- Neon Managed Better Auth
- Neon Postgres with Drizzle ORM
- Neon private Object Storage (S3-compatible)
- Zod validation

## Local setup
1. Install Node.js 20.9+.
2. Install dependencies: `npm install`.
3. Install Neon CLI: `npm i -g neon@latest` (or use `npx neon@latest`).
4. Link the supplied Neon project:
   `neon init -y --org-id org-aged-darkness-45385452 --project-id round-surf-04032109 --branch production --services postgres,object-storage`
5. Ensure the production branch has Neon Auth enabled (it has been enabled for this project) and the private `files` bucket exists.
6. Run `neon deploy` to reconcile `neon.ts` and pull environment variables.
7. Generate a cookie secret: `openssl rand -base64 32`; set it as `NEON_AUTH_COOKIE_SECRET` in `.env.local`.
8. Apply database schema: `npm run db:migrate`.
9. Start locally: `npm run dev`.

Required environment variables are documented in `.env.example`. Never commit `.env.local`, access keys, customer photos, identity documents, or database dumps.

## First owner account
Open `/auth/sign-up` and register the first account. The application atomically grants OWNER access only to the first registered account. Subsequent signups are rejected from the business application. Disable public signups in Neon Auth after the first owner is created.

## Security notes
- Every business API checks the authenticated session and owner profile.
- Uploaded files are accepted only after file-signature detection (JPEG, PNG, WebP), size validation (5 MB), and category/record association checks.
- Objects are stored in the private `files` bucket. Download links are short-lived and are only issued after an owner authorization check.
- GitHub stores application source code only.
- Configure custom SMTP and a production hosting domain before live customer onboarding.

## Build
`npm run build`
