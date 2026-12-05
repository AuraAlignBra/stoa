# BOE Black Forge

**Build what survives.** Black Forge is an offline-first business-building system: discover painful problems, prove demand, model survival economics, acquire customers, build sellable products and retain ownership of the assets.

## Native Android app

The Android app lives in `android/` and is designed to work without an account, server or paid AI key.

- **Opportunity Hunter** — capture problems, buyer context, evidence and validation status.
- **Survival Engine** — calculate contribution per sale, contribution margin and monthly break-even volume in ZAR.
- **Customer Hunter** — manage prospects from new through contact, qualification, proposal and won/lost.
- **Product Foundry** — track offers, MVPs and product milestones.
- **Ownership Vault** — catalogue domains, source, processes, products and IP.

Records are stored locally in SQLite on the device. The app does not silently send customer information to a server. AI is optional; an offline validation coach is included as the provider seam.

### Build the APK with GitHub Actions

1. Open **Actions → Black Forge Android APK**.
2. Choose **Run workflow** on `blackforge/takeover` (or let the branch push trigger it).
3. Download the `blackforge-android-debug` artifact when the workflow succeeds.
4. Install the APK on Android. For a release build, configure signing secrets and create a signed release workflow; do not distribute debug builds as production releases.

### Build locally

Requires JDK 17, Android SDK platform 35, and Gradle 8.9:

```bash
cd android
gradle --no-daemon assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`.

## Web command workspace

The supporting Next.js dashboard is in `dashboard/`. It exposes the same venture workspaces at `/blackforge`, with an authenticated API and a filesystem-backed local workspace. Configure `AUTH_PASSWORD` before use. Filesystem storage is for a single persistent host only; serverless/multi-instance production requires a shared durable database.

## Agent runtime

The former Stoa TypeScript runtime, specialist agents, skill library, mesh, GitHub Actions automation and MCP server are retained as the orchestration layer. The product direction is now venture creation and commercial execution, not autonomous trading. External actions (email, publishing, purchases, wallet signing, live trades) require explicit human approval.

## Development

```bash
npm ci
npm run typecheck
npm test
cd dashboard && npm ci && npm run build
```

See [BLACKFORGE.md](BLACKFORGE.md) for the product architecture, safety model and deployment constraints.

## License

MIT (see [LICENSE](LICENSE)).
