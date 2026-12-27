
## Live internship discovery and AI resume analysis

- The Explore and AI Matches endpoints query the documented Youth4work public read-only API for current internship listings, then store/deduplicate the returned opportunities in PostgreSQL. Search requests refresh listings; results older than 36 hours are hidden from the live feed. Applications always open the original listing. The portal does not submit applications to third-party sites.
- Internshala and Unstop are available as direct search links in Explore. This build does **not** scrape those sites: Internshala's terms restrict automated extraction and reuse without written permission, and no official public listing API/feed was configured for Unstop. Add them only through an authorized partner API/feed after obtaining permission.
- Resume upload performs local extraction and matching by default. On the profile page, a student can explicitly opt in to sending resume text to the configured OpenAI API for enhanced structured analysis. The OpenAI key stays on the backend.

### Optional OpenAI resume analysis

Set these environment variables before starting the backend (PowerShell example):
```powershell
$env:OPENAI_API_KEY="your-api-key"
$env:OPENAI_MODEL="gpt-4o-mini"
```
The student must also tick the consent checkbox before uploading. Without a key or consent, local analysis works without sending resume data externally.

### Existing database cleanup

If you already ran an earlier version and see generated `example.com` demo internships, open pgAdmin → `internai` → Query Tool and run `database/upgrade-live-sources.sql` once. This removes only demo listings and their saved/application records. Demo seeding is now disabled by default (`SEED_DEMO=false`). Register a fresh student account in the app.

### Live-source coverage and limits

The live API integration currently covers Youth4work internships only. It is a live source, not a claim to index every internship on the internet. Internshala and Unstop are linked directly until authorized feeds/API access are available. Source listings can expire or be removed; always verify eligibility and deadline on the original source before applying.
