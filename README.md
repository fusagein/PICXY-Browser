# PICXY Browser

> 🖤 One identity, two tracks — both powered by the **real Mozilla Gecko engine**.

| | |
|---|---|
| **Design identity** | Modern Native Minimal — black & off-white |
| **Palette** | `#080808` · `#151515` · `#1B1B1B` · `#202020` · `#F4F4F0` · `#EDEDE8` · `#E3E3DC` |
| **Typography** | Inter (SIL OFL) |
| **Engine rule** | Gecko everywhere — no WebView, no Chromium, no Electron (SPEC §2) |

---

## 🤖 Track 1 — Android · **v1.0.0 (released)**

Part of the **PICXY Suite** (`Internet`) — a 100% native minimalist Android app crafted with **Kotlin** & **Jetpack Compose**.

### Features
- **Liquid Glass UI** powered by [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) + PICXY color palette (`#080808` → `#F4F4F0`)
- Bundled **Inter** typography + 100% official **Tabler Icons**
- **GeckoView engine** — the real Firefox engine (`org.mozilla.geckoview`), not a WebView
- **Multi-tab browsing** with a glass tab strip & per-tab state
- **History & bookmarks** — local, capped, deduped, atomic writes
- **Glass URL bar** with live progress, back/forward & reload controls
- Tracking protection on by default (`useTrackingProtection`)
- Minimalist **PICXY Liquid Glass** chrome, 100% native Kotlin + Jetpack Compose
- Built, tested, linted, and signed 100% on GitHub Actions (`.github/workflows/build.yml`)
- **Private tabs, session restore & find-in-page** — GeckoView private mode, reopen last page, in-page search

---

## 🖥️ Track 2 — Windows · Gecko desktop (SPEC track)

An independent, privacy-first **Windows browser** built from the official Firefox/Gecko source.

- 📜 Governing specification: **[`docs/SPEC.md`](docs/SPEC.md)** — Gecko mandatory, Chromium/CEF/WebView2/Electron prohibited, no fabricated architecture claims
- 🗺️ Source tree: `picxy/` (branding · native-ui · privacy · theme), `docs/`, `tests/`, `scripts/`
- 🛠️ CI pipelines (GitHub-hosted Windows runner):
  | Workflow | Purpose |
  |---|---|
  | `phase0-environment.yml` | ✅ Runner feasibility inventory |
  | `phase0-poc-winui.yml` | WinUI 3 shell PoC + source-level Gecko embedding evidence |
  | `phase1-build-release.yml` | MozillaBuild → Firefox fetch → PICXY layer → `mach build` → verify → package → **Release v0.1.0-alpha** |
- 🔒 Privacy defaults: telemetry/sponsored/external-suggestions **OFF** (`picxy/privacy/picxy-defaults.js`)
- 🎨 Chrome theme: monochrome `#080808` layer (`picxy/native-ui/theme/picxy-chrome.css`)
- Status: **Phase 0/1 — feasibility + first engineering release pipeline**

---

## 🎨 Color Palette (shared by both tracks)

| Role | Hex |
| :--- | :--- |
| Main Background | `#080808` |
| Secondary Background | `#151515` |
| Cards & Panels | `#1B1B1B` |
| Inner Surface | `#202020` |
| Primary White | `#F4F4F0` |
| Secondary White | `#EDEDE8` |
| Soft White | `#E3E3DC` |

---

⚠️ Unofficial project. Not affiliated with, endorsed by, or sponsored by Mozilla.
Firefox, GeckoView and related trademarks belong to the Mozilla Foundation.

## 🏗 Architecture
Single-Activity GeckoView (Mozilla engine, never WebView) with a Compose chrome: tab strip, address bar, history/bookmarks overlays. Pure URL/history logic in `BrowserLogic` (unit-tested); persistence in `BrowserStore`.

## 🔐 Permissions
- `android.permission.INTERNET`
- `android.permission.POST_NOTIFICATIONS`

All permissions are requested at runtime with an explanation; nothing is uploaded — every operation is local to the device.

## ✅ Testing
- `./gradlew testDebugUnitTest` — URL normalization, history/bookmark round-trips — pure JVM, no device needed.
- CI on every push: debug + release assemble, `bundleRelease`, non-blocking osv-scanner dependency report, and SHA-256 checksums published with the GitHub release.

## Liquid Glass UI

Safari-like identity: glass address bar and chrome over the **untouched GeckoView engine** (no WebView, no fake tabs).

- Shared design system in `ui/theme/` (`PicxyColors`, `PicxyTypography`, `PicxyShapes`, `PicxyDimensions`, `PicxyMotion`) and `ui/glass/PicxyGlass.kt` (`GlassSurface`, `GlassButton` variants, `GlassIconButton`, `GlassToggle`, `GlassChip`, `GlassProgress`, `GlassToolbar`, `GlassTabBar`, `GlassDialog`, `glassSheet`, `GlassScrim`).
- Real backdrop rendering via [Kyant0/AndroidLiquidGlass `backdrop` 1.0.0](https://github.com/Kyant0/AndroidLiquidGlass): one `rememberLayerBackdrop` host per activity, `drawBackdrop { vibrancy + blur + lens }` in every glass component — no fake translucency, no generic blur rectangles.
- Every control keeps a **functional opaque fallback** when no backdrop is present; 48dp touch targets, TalkBack roles, reduced-motion springs.
- Monochrome 9-hex palette, Inter typeface, Tabler Outline icons only (see `STANDARDS.md` in the suite).

## License

Licensed under the [GNU General Public License v3.0](LICENSE) — see [LICENSE](LICENSE) for the full text.
