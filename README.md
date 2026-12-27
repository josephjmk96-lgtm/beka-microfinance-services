# Beka Microfinance Services
Java 21 / Spring Boot 3 single-owner microfinance management application.

## Access model
- One owner account only. No borrower, employee or public sign-up accounts.
- Credentials are injected using `BEKA_OWNER_USERNAME` and `BEKA_OWNER_PASSWORD`.
- Password must be at least 12 characters. Never commit secrets.
- Spring Security protects all management routes; CSRF protection is enabled for forms.

## Modules currently implemented
- Owner login and dashboard
- Borrower registration and search
- Guarantor registration linked to a borrower
- Loan application, interest calculation and status updates
- Repayment recording with receipt numbers
- Private image upload and view routes for borrower/guarantor photos and collateral images
- Portfolio summary reports and audit log records for key operations

## Technology
Java 21, Spring Boot 3.4, Spring MVC, Thymeleaf, Spring Security, JDBC, PostgreSQL on Neon, Neon private Object Storage through S3-compatible AWS SDK, Apache Tika image validation.

## Environment variables
Set these in your hosting provider (never in GitHub):
```bash
SPRING_DATASOURCE_URL='jdbc:postgresql://YOUR-NEON-HOST/neondb?sslmode=require&currentSchema=beka_app'
SPRING_DATASOURCE_USERNAME='YOUR_DB_ROLE'
SPRING_DATASOURCE_PASSWORD='YOUR_DB_PASSWORD'
BEKA_OWNER_USERNAME='owner'
BEKA_OWNER_PASSWORD='a-unique-strong-password-at-least-12-chars'
AWS_ENDPOINT_URL_S3='YOUR_NEON_S3_ENDPOINT'
AWS_REGION='YOUR_NEON_REGION'
AWS_ACCESS_KEY_ID='YOUR_NEON_STORAGE_ACCESS_KEY'
AWS_SECRET_ACCESS_KEY='YOUR_NEON_STORAGE_SECRET'
NEON_STORAGE_BUCKET='files'
```
The Neon bucket named `files` must stay **private**. Files are stored in private object storage, never in GitHub or a public folder. The `beka_app` Postgres schema isolates this Spring Boot application from earlier prototype tables.

## Run locally
Install JDK 21 and Maven, configure the environment variables above, then:
```bash
mvn spring-boot:run
```
Open http://localhost:8080 and sign in using the owner credentials.

## Build and test
```bash
mvn -B clean verify
```

## Production checklist
- Deploy behind HTTPS.
- Use a unique owner password and rotate it if exposed.
- Keep database and object-storage credentials in host secrets only.
- Configure backups, retention and owner account recovery.
- Validate interest, fee, penalty, receipt and accounting rules before handling real money. This is an initial working foundation, not a certified accounting or regulatory package.
