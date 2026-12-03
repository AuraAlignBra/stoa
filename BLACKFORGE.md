# BOE BLACK FORGE — Product specification

## North star
A user should be able to move from a raw business idea to a validated offer with a measurable path to revenue, while retaining control of data, decisions and intellectual property.

## Core operating loop
1. **Opportunity Hunter:** identify a narrowly defined buyer, expensive problem, current workaround, frequency, urgency, reachable market and source evidence.
2. **Survival Engine:** calculate price, variable cost, contribution, gross margin, fixed costs, break-even units, cash runway and downside scenarios. Show assumptions; never invent market inputs.
3. **Customer Hunter:** track prospect, source, contact permission, stage, last touch, next action, expected value and outcome. No outreach is sent automatically.
4. **Validation Lab:** write a falsifiable hypothesis, cheapest test, sample, success/failure threshold, observed result and decision.
5. **Product Foundry:** turn validated demand into offer, MVP scope, build tasks, QA, fulfilment, pricing and release checklist.
6. **Ownership Vault:** register source repositories, domains, brand files, prompts, workflows, customer relationships, licenses and proof of ownership.
7. **Command Layer:** Stoa's agent runtime supplies research, analysis, writing and operations skills with human approval gates for external actions.

## Platforms
- Native Android is the primary user product. It is offline-first, account-free and stores user records in local SQLite.
- Next.js dashboard is a companion web command surface.
- Stoa runtime remains the automation/agent engine.

## Current Android scope
- Opportunity, customer, product and asset ledgers with local SQLite persistence.
- Stage progression and record deletion.
- ZAR unit-economics calculator.
- Optional AI provider interface with offline coach implementation.
- GitHub Actions debug APK build artifact.

## Current web scope
- Opportunity, customer, experiment and asset workspace CRUD API.
- Filesystem JSON storage for a persistent single-host deployment.
- HMAC-signed HttpOnly session cookie and API middleware. AUTH_PASSWORD is mandatory.
- ZAR break-even calculator.
- Stoa runtime overview and skill execution dispatch, with skill-to-agent validation.

## Production gates still required
- Android export/restore flow and signed release build.
- Automated unit/UI tests on Android, real-device testing, accessibility and offline lifecycle checks.
- Web database migration to Postgres/SQLite service for multi-instance/serverless deployment.
- Threat model, CSRF review, rate limits, audit logging, dependency audit and authorization review.
- Agent skills, workflow inputs, branch targets and permissions aligned with Black Forge; disable any financial execution workflow unless explicitly configured and approved.
- Product/experiment/evidence fields expanded into structured forms and immutable decision history.

## Safety
No fabricated validation, revenue, testimonials, buyer evidence or asset ownership. No outbound email, publishing, purchases, wallet signing or financial trades without explicit approval. Financial calculations are estimates and must state their assumptions.
