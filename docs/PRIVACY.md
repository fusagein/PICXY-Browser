# 🔒 PRIVACY

**Status:** 🟡 Baseline — policy locked, audit pending (Phase 5).

## Principles (from SPEC §26–33)

- ❌ No telemetry, analytics, profiling, sponsored content, hidden crash/report uploads, hidden sync.
- ✅ All background communication must be inventoried in `NETWORK-ENDPOINTS.md`.
- ✅ Search suggestions / DoH / updates are user-initiated or explicitly configured.
- ✅ Enhanced Tracking Protection + Total Cookie Protection preserved from Gecko.

## Audit method

Wireshark + Windows network inspection + request logging across: first launch, idle, new tab, settings, private browsing, regular browsing, downloads, shutdown, update check, extension install.

Any unexpected external connection ⇒ **privacy audit fails** until reviewed.
