# BOE BLACK FORGE

Black Forge takes over the Stoa codebase as the venture-building product. Stoa's agent orchestration runtime, workflow automation, skill library and dashboard foundations are retained as infrastructure; its trading-first identity is not the product direction.

## Product system

1. Opportunity Radar: record painful problems, buyer segments, alternatives, urgency and evidence.
2. Survival Engine: model price, variable/fixed cost, contribution margin and break-even volume before committing build effort.
3. Customer Engine: maintain prospect stages, conversations, qualification, next action and revenue outcomes.
4. Validation Lab: define falsifiable hypotheses, low-cost tests, thresholds, results and decisions.
5. Product Foundry: convert validated demand into scoped offers, MVPs, delivery checklists and release milestones.
6. Ownership Vault: catalogue source code, domains, brand assets, prompts, processes, customer relationships and ownership evidence.
7. Command Layer: use specialist agents with explicit permissions, auditable outputs and human approval for external or irreversible actions.

## Implemented in takeover branch

- /blackforge: interactive workspace with Opportunity Radar, Customer Engine, Validation Lab and Ownership Vault.
- /api/blackforge: authenticated GET/POST/PATCH/DELETE record API.
- Local atomic JSON persistence under .blackforge/workspace.json, configurable through BLACKFORGE_DATA_DIR.
- ZAR break-even calculator.
- Signed HttpOnly SameSite session cookie; missing AUTH_PASSWORD fails closed.

## Deployment constraint

Filesystem persistence is suitable only for local or a single persistent host. Vercel/serverless and multi-instance deployments require a durable shared database adapter (Postgres is intended) before production use. Function-local storage is not durable.

## Safety and commercial rules

- No live trades, wallet signing, purchases, emails or public publishing without explicit per-action approval.
- Never fabricate demand, testimonials, validation, revenue or ownership.
- Every opportunity must carry traceable evidence and a next validation step.
- Financial projections must expose assumptions and remain estimates.
- Preserve original Stoa history on main; takeover work stays isolated on blackforge/takeover.
