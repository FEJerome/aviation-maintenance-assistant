# Review Observation Cleanup — Evidence & Disposition Report — 2026-12-03

> Scope: the eight open observation items registered in `independent-review-2026-11-13.md` §六 (items 1–7) and `independent-review-2026-11-15.md` §六 (item O2, numbered 8 below).
> All numbers in this report come from executions performed on 2026-12-03 on the cleanup branch (baseline `daf1229`). Loopback-only; no real provider, no real model, no paid API was touched. No UI/visual, dependency, lockfile, or evaluation-asset change was made.

## Disposition summary

| # | Observation (source) | Disposition |
|---|----------------------|-------------|
| 1 | Unlocalized `String.toUpperCase()` in `RateLimitFilter.parsePeriod` / `RateLimitProperties.validate` (11-13 §6.1) | **Fixed** — `Locale.ROOT` + Turkish-locale regression tests; see evidence note below |
| 2 | Unbounded per-IP bucket map (11-13 §6.2) | **Kept, deferred** — documented single-instance demo semantics; TTL/cleanup deferred to a future product decision |
| 3 | `processStream` prepare-phase SSE error uses an unrelated random traceId (11-13 §6.3) | **Fixed** — one traceId per stream request, reused on prepare failure; mutation-verified test |
| 4 | Project-guide panel does not auto-close after first message (11-13 §6.4) | **Pending owner decision** — UX trade-off, not a defect; no change |
| 5 | Historical dependency vulnerabilities (1 critical + 7 high, later counted 5 high) (11-13 §6.5) | **Resolved** — `npm audit --json` today reports 0 vulnerabilities; see evidence note below |
| 6 | README Quick Start led with `DEEPSEEK_API_KEY` instead of generic trio (11-13 §6.6) | **Fixed** — generic-first Quick Start in both README versions |
| 7 | Historical ADR/FEATURE docs reference retired paths/classes/config keys (11-13 §6.7) | **Addressed by index** — new `docs/README.md` separates current contractual docs from historical design snapshots; snapshots not rewritten |
| 8 | `isInternalIp` not recognizing IPv4-mapped IPv6 (`::ffff:127.0.0.1`) (11-15 §6 O2) | **Closed as not reproducible** — JDK 21 normalizes mapped addresses to `Inet4Address`; regression tests added; IP logic untouched |

## Evidence notes

### Item 1 — `Locale.ROOT` uppercase (fixed)

- Fix: `RateLimitFilter.parsePeriod` and `RateLimitProperties.validate` now use `toUpperCase(Locale.ROOT)`.
- Regression tests (default locale switched to Turkish inside the test and restored afterwards): `RateLimitPropertiesTest.turkishLocaleStillParsesMinuteRefillPeriods` and `RateLimitFilterTest.turkishLocaleStillParsesCustomMinutePeriods` (end-to-end bucket enforcement under `tr` locale).
- **Correction to the original observation, verified empirically on 2026-12-03** (standalone JDK 21 probe): the review's example value `30min` is not parseable by `java.time.Duration` in **any** locale — `"PT30MIN"` fails because `MIN` is not a valid ISO-8601 duration unit (`30m`→`PT30M`, `24h`, `1h` all parse fine under both `tr` default and `Locale.ROOT`). Consequently no accepted refill-period value contains the letter `i`, and the Turkish-`İ` failure mode described in the review has no reachable trigger. The `Locale.ROOT` fix is retained as locale-independent hygiene; the regression tests lock locale-independence for accepted period values.

### Item 3 — prepare-phase traceId (fixed, mutation-verified)

- Fix: `MaintenanceChatService.processStream` generates the traceId once per request and passes it into `prepare`; a prepare-phase exception is reported to the SSE error event with that same traceId instead of a fresh random one. The blocking path is unchanged. Public error contract unchanged: `INTERNAL_ERROR` + fixed safe message + traceId, no internal detail leakage.
- Test: `MaintenanceChatServiceTest.prepareFailureReportsThePrepareTraceIdWithoutInternalDetails` — failing validation mock + fixed trace-id supplier; asserts the emitted SSE error carries `INTERNAL_ERROR`, the fixed message `The request could not be completed.`, `traceId: "prepare-trace-id"`, and does not contain the thrown internal detail.
- Mutation check (2026-12-03): temporarily reverting the catch block to `UUID.randomUUID().toString()` turns the test red (observed random traceId `d97dccfe-a01b-4343-a99b-729bdcf43a39` in the emitted event); the fix was restored and the test is green again.

### Item 5 — historical dependency vulnerabilities (resolved)

- `npm ci` followed by `npm audit --json` on 2026-12-03 in this checkout: `vulnerabilities {info: 0, low: 0, moderate: 0, high: 0, critical: 0, total: 0}` across 158 resolved dependencies. The previously registered critical/high items are gone from the current audit output.
- The original advisory texts (titles/IDs behind the historical counts) could not be retrieved today and are **not** reproduced here; only the zero-vulnerability outcome of today's audit is registered.

### Item 8 — IPv4-mapped IPv6 (closed as not reproducible, regression tests added)

- On JDK 21, `InetAddress.getByName("::ffff:127.0.0.1")` is normalized to an `Inet4Address`, so the existing `isLoopbackAddress()` / private-range checks in `RateLimitFilter.isInternalIp` already classify mapped addresses correctly. The original "not recognized" judgment does not reproduce; the item is closed. No IP-handling logic was rewritten.
- Regression tests added to `RateLimitFilterTest`: `ipv4MappedLoopbackIsTreatedAsInternal` (`::ffff:127.0.0.1` → allowed), `ipv4MappedPrivateNetworkIsTreatedAsInternal` (`::ffff:10.0.0.1` → allowed), `ipv4MappedPublicAddressIsNotTreatedAsInternal` (`::ffff:203.0.113.10` → 403 `ADMIN_FORBIDDEN`).

## Verification matrix (all executed on 2026-12-03)

| Check | Command | Result |
|-------|---------|--------|
| Backend full suite | `./mvnw.cmd clean test` | **Tests run: 171, Failures: 0, Errors: 0** — BUILD SUCCESS |
| Targeted suite (items 1/3/8) | `./mvnw.cmd test -Dtest=RateLimitFilterTest,RateLimitPropertiesTest,MaintenanceChatServiceTest` | **22/22** (RateLimitFilterTest 13, RateLimitPropertiesTest 1, MaintenanceChatServiceTest 8) |
| Mutation check (item 3) | temporary revert of the traceId fix | test red with random traceId → fix restored → green |
| Locale probe (item 1) | standalone `javac`/`java` probe under `tr` default locale | `30min` fails under both ROOT and `tr`; `30m`/`24h`/`1h` pass under both |
| Frontend unit tests | `npm test` (after `npm ci`) | **Test Files 5 passed (5), Tests 89 passed (89)** (vitest) |
| Frontend build | `npm run build` | success — dist JS **259.36 kB** (gzip 94.45 kB), CSS 12.87 kB |
| Frontend audit | `npm audit --json` | **0 vulnerabilities** (158 deps) |
| Whitespace check | `git diff --check` | clean |

## Remaining items pending owner decision

- Item 2: bucket map TTL/cleanup for long-running public deployments (product decision; single-instance demo semantics are documented as-is).
- Item 4: project-guide auto-close UX trade-off.
