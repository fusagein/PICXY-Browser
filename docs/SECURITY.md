# 🛡️ SECURITY

**Status:** 🟡 Baseline — inherits Gecko security; hardening pending (Phase 5).

## Non-negotiables (SPEC §34–36)

- Content-process isolation / fission / sandbox **stays on**.
- TLS certificate verification never bypassed; no custom root certificates.
- Same-origin policy never weakened; no plaintext password storage.
- Updates: verified packages + Authenticode signing + rollback protection.

## Test matrix (Phase 5)

Sandbox · site isolation · certificates · HTTPS · cross-origin · extension permissions · local file access · download safety · external protocols · DB permissions · profile isolation · update integrity.
