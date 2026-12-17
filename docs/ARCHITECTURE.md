# 🏗️ ARCHITECTURE

**Status:** 🟡 Draft — blocked on Phase 0 feasibility proof.

> Rule: no architectural claim may appear here unless it has been demonstrated by a building, running artifact.

## Integration candidates to be investigated (Phase 0)

| # | Option | Idea | Risk |
|---|---|---|---|
| A | WinUI 3 shell hosting Gecko content | Native WinUI window hosts Gecko-rendered content via HWND/compositor hand-off | ⚠️ No supported Windows embedding SDK exists today; requires deep IPC/compositor work |
| B | Firefox frontend modernization | Keep Firefox's own application infrastructure, re-skin/extend its native Windows UI toward the PICXY design system | ✅ Maintainable, but must be documented as *Gecko-rendered UI*, not fully WinUI-native |
| C | Abandoned embedding APIs (`embedding/`, old XRE embedding) | — | ❌ Obsolete; prohibited by SPEC §3 |

## Decisions

| Date | Decision | Evidence |
|---|---|---|
| 2026-12-17 | Project started; Phase 0 opened | — |

## Open questions

1. Can a WinUI 3 / C++/WinRT window host real Gecko web content with navigation, input, resize, and process lifecycle — building **and running** — with no Chromium/WebView2 dependency?
2. Which upstream branch/revision is the production base?
3. Disk/RAM budget of the build environment (see `PHASE0-ENVIRONMENT.md`).
