# 🧱 BUILD

**Status:** 🟡 Phase 0 — ✅ environment inventory **passed** (see `PHASE0-ENVIRONMENT.md`); ⏳ WinUI3 PoC + Phase 1 build/release pipeline dispatched.

## Rules

- Firefox code builds with **Mozilla `mach` / mozbuild + MSVC + MozillaBuild** — never CMake.
- CMake/MSBuild only for independent PICXY native components.
- Reproducible source revision; documented patch series; upstream security fixes preserved.

## Phases

See `SPEC.md` §57 (Phase 0 → Phase 7).

## CI

| Workflow | Purpose |
|---|---|
| `phase0-environment.yml` | ✅ Done — Windows runner inventory: RAM, disk, toolchain, upstream source probes (run 50106559927) |
| `phase0-poc-winui.yml` | ⏳ WinUI 3 shell build+launch attempt and source-level Gecko embedding research (evidence artifact) |
| `phase1-build-release.yml` | ⏳ Full pipeline: MozillaBuild → shallow Firefox fetch → PICXY layer → `mach build` → verify → package → **GitHub Release v0.1.0-alpha** |
