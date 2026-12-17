# 📊 PHASE 0 — Environment Inventory (RUN #50106559927)

> ✅ Executed on the GitHub-hosted Windows runner — `2026-12-17T16:53:16Z`
> Workflow: `.github/workflows/phase0-environment.yml` · conclusion: **success**
> Raw artifact: `phase0-environment-report`

## Runner

- Image: `Windows / win25-vs2026 20261213.340.1`
- OS: Microsoft Windows Server 2025 Datacenter — 10.0.26100 (Build 26100), 64-bit

## Hardware

| Resource | Measured | Verdict |
|---|---|---|
| CPU | AMD EPYC 9V74 — 1 physical / 2 logical cores | ⚠️ 2 cores only → long compile times; use sccache + limited `-j` |
| RAM | **7.99 GB** total / 5.64 GB free at start | ⚠️ Tight for a full Firefox build; watch for OOM, build with reduced parallelism |
| Disk C: | 149.9 GB total / **26.3 GB free** | ⚠️ Too small for objdir |
| Disk D: | 110 GB total / **109.9 GB free** | ✅ All source + objdir must live on `D:\` |

## Toolchain (all probed live)

| Tool | Version |
|---|---|
| git | 2.56.1.windows.2 |
| Python | 3.12.10 (`python`) / 3.15.3 (`py -3`) |
| rustup / rustc / cargo | 1.29.3 / **1.100.1** / 1.100.1 |
| nasm / yasm | 2.16.01 / 1.3.0 |
| clang | 20.1.8 (x86_64-pc-windows-msvc) |
| cmake | 4.5.0 (independent components only) |
| .NET SDK | 8.0.134, 8.0.206 |
| WiX candle | 3.14.1.8722 ✅ (installer tooling present) |
| Visual Studio | **18.13.0 Enterprise** with `VC.Tools.x86.x64` ✅ |
| Windows SDK | 10.0.26100.0 ✅ |
| MozillaBuild | ❌ **absent** — must be bootstrapped in Phase 1 |

## Upstream Firefox source probes (`git ls-remote`)

| Repository | Result |
|---|---|
| `github.com/mozilla-firefox/firefox` | ✅ exists (official upstream mirror; ESR + release branches present) |
| `github.com/mozilla/gecko-dev` | ✅ exists (development mirror) |
| `github.com/mozilla/firefox` | ✅ exists (same refs as official mirror) |

## ✅ Verdict

1. **Build host is viable with constraints**: VS2026 + Windows SDK + Rust + NASM/YASM + WiX are all present; no toolchain blocker.
2. **Layout rule**: everything (mozilla-build, source, objdir) goes to `D:\` — never `C:\`.
3. **RAM is the main risk** (8 GB). Phase 1 must build with constrained parallelism + sccache; if OOM persists, a larger runner (paid/self-hosted) is required — this will be documented honestly, not hidden.
4. **Next**: Phase 0 PoC workflow (WinUI 3 window ↔ real Gecko content) and Phase 1 bootstrap (MozillaBuild + shallow source fetch).
