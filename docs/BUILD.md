# 🧱 BUILD

**Status:** 🟡 Phase 0 — ✅ environment inventory **passed** (see `PHASE0-ENVIRONMENT.md`), ⏳ PoC + Phase 1 bootstrap pending.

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
| _(next)_ PoC workflow | WinUI3 ↔ Gecko integration proof — only after inventory passes |
| _(next)_ Phase 1 workflow | Unmodified Firefox Windows build attempt |
