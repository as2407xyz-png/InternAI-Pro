# InternAI Pro — Full-stack AI Internship Finder

## Stack
- Frontend: React, TypeScript, Vite, Lucide
- Backend: Java 17+, Spring Boot 3.4, Spring Security, JWT, Maven
- Database: PostgreSQL
- Resume parsing: Apache PDFBox
- AI matching: explainable NLP-style skill and keyword matching, with a deterministic local fallback
- Email: optional SMTP integration (works without SMTP; emails are logged/skipped)

## Prerequisites
Install:
1. JDK 17 or newer
2. Maven 3.9+
3. Node.js 20 LTS+ (npm included)
4. PostgreSQL 15+
5. VS Code (recommended: Extension Pack for Java)

Verify in PowerShell:
```powershell
java -version
mvn -version
node -v
npm -v
```

## A. Database setup
Open pgAdmin → Query Tool, or `psql`, and run:
```sql
CREATE DATABASE internai;
```
If the database already exists, do not run CREATE DATABASE again.

## B. Configure backend
Open `backend/src/main/resources/application.properties`.
Set the PostgreSQL username/password for your machine:
```properties
spring.datasource.username=postgres
spring.datasource.password=YOUR_POSTGRES_PASSWORD
```
The default values are for local development only. Never commit real passwords.

The app creates/updates tables using Hibernate (`ddl-auto=update`). Demo data seeding is disabled by default; live listings are fetched from the configured provider.

## C. Start backend
Open PowerShell terminal 1:
```powershell
cd D:\InternAI-Pro\backend
mvn clean spring-boot:run
```
If your folder is elsewhere, use its actual path.
Wait for `Started InternAiApplication`.
Check:
- http://localhost:8080/api/health
- http://localhost:8080/api/internships

## D. Start frontend
Open PowerShell terminal 2:
```powershell
cd D:\InternAI-Pro\frontend
npm.cmd install
npm.cmd run dev
```
Open http://localhost:5173

## Accounts
Register a student account from the login screen. Demo account and demo internship seeding are disabled by default (`SEED_DEMO=false`). For a local demo only, set `SEED_DEMO=true` before starting the backend; never use seeded credentials in a public deployment.

## Main API
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me` (JWT)
- `GET /api/internships`
- `GET /api/internships/{id}`
- `POST /api/admin/internships` (ADMIN)
- `PUT /api/admin/internships/{id}` (ADMIN)
- `DELETE /api/admin/internships/{id}` (ADMIN)
- `GET /api/recommendations` (JWT)
- `POST /api/resume/upload` (JWT, multipart field `file`)
- `GET /api/resume/me` (JWT)
- `GET /api/applications/me` (JWT)
- `POST /api/applications` (JWT)
- `PUT /api/admin/applications/{id}/status` (ADMIN)
- `GET /api/saved` (JWT)
- `POST /api/saved/{internshipId}` (JWT)
- `DELETE /api/saved/{internshipId}` (JWT)
- `GET /api/admin/stats` (ADMIN)

## Email configuration (optional)
To enable SMTP notifications, set environment variables before starting backend:
```powershell
$env:MAIL_HOST="smtp.gmail.com"
$env:MAIL_PORT="587"
$env:MAIL_USERNAME="your-address@gmail.com"
$env:MAIL_PASSWORD="your-Google-App-Password"
$env:MAIL_PROPERTIES_MAIL_SMTP_AUTH="true"
$env:MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE="true"
```
For Gmail, use an App Password, not your normal account password. Email sending is optional; application features still work without it.

## Troubleshooting
- `mvn is not recognized`: install Maven and add its `bin` directory to PATH, then reopen VS Code.
- `java is not recognized`: install JDK 17+ and configure JAVA_HOME/PATH.
- `npm.ps1 cannot be loaded`: use `npm.cmd` as shown above.
- PostgreSQL connection refused: make sure the PostgreSQL Windows service is running and port 5432 is available.
- `password authentication failed`: correct the password in `application.properties`.
- Port 8080/5173 already in use: stop the other process or change `server.port` / Vite port.
- CORS error: run frontend on `http://localhost:5173`, matching the configured allowed origin.
- Login 401: register a student account first, then sign in.
- PDF upload rejected: upload a real, text-based PDF under 5 MB. Scanned image PDFs need OCR, which is not included in this build.

## Honest scope / production hardening
This is a runnable academic/portfolio project. The matching engine uses an explainable local skill/keyword ranking algorithm; optional OpenAI resume analysis requires explicit consent and a backend API key. Live feed coverage is limited to the documented Youth4work API, and direct links are provided for Internshala and Unstop. No scraping of those sites is performed. Before production use, add verified job-provider integrations, OCR for scanned PDFs, refresh-token rotation, account recovery, rate limiting, malware scanning, audit logging, HTTPS, secret management, backups, consent/privacy workflows, and automated tests/deployment pipelines.

## Live internship discovery and AI resume analysis

- Explore and AI Matches query the documented Youth4work public read-only API for current internships and deduplicate returned listings in PostgreSQL. Search requests refresh listings; external results older than 36 hours are hidden from the live feed. Apply opens the original listing; this portal does not submit third-party applications.
- Internshala and Unstop are provided as direct search links. This build does **not** scrape those sites: Internshala's terms restrict automated extraction and reuse without written permission, and no official public listing API/feed is configured for Unstop. Integrate them only after obtaining authorized partner API/feed access.
- Resume upload performs local extraction by default. Students may explicitly opt in to sending resume text to the configured OpenAI API for enhanced structured analysis. API keys remain on the backend.

### Optional OpenAI resume analysis

Set these environment variables before starting the backend (PowerShell):
```powershell
$env:OPENAI_API_KEY="your-api-key"
$env:OPENAI_MODEL="gpt-4o-mini"
```
The student must also tick the consent checkbox before uploading. Without a key or consent, local analysis works without sending resume data externally.

### Existing database cleanup

If you already ran an earlier version and see generated `example.com` demo internships, open pgAdmin → `internai` → Query Tool and run `database/upgrade-live-sources.sql` once. This removes only demo listings and their saved/application records. Demo seeding is now disabled by default (`SEED_DEMO=false`). Register a fresh student account in the app.

### Live-source coverage and limits

The live API integration currently covers Youth4work internships only. It does not claim to index every internship on the internet. Internshala and Unstop are linked directly until authorized feeds/API access are available. Listings can expire or be removed; verify eligibility and deadlines on the original source before applying.
