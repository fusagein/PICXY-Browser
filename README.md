# PICXY Browser

> 🖤 An independent, privacy-first **Windows browser** built on the real **Mozilla Firefox / Gecko** codebase.
> Black & off-white · Spacious · Native · No hidden telemetry.

| | |
|---|---|
| **Product** | PICXY Browser |
| **Platform** | Windows 10 / 11 |
| **Engine** | Gecko + SpiderMonkey + Stylo + WebRender (actual Firefox source) |
| **Languages** | C++ / Rust |
| **Preferred UI** | WinUI 3 / Windows App SDK / C++/WinRT — *subject to Phase 0 feasibility proof* |
| **Typography** | Inter (SIL OFL) |
| **Identity** | Modern Native Minimal — `#080808` / `#F4F4F0` |
| **Status** | 🟡 **Phase 0 — Technical Feasibility** |

> ⚠️ Unofficial project. Not affiliated with, endorsed by, or sponsored by Mozilla.
> Firefox and related trademarks belong to the Mozilla Foundation. All third-party license notices are preserved.

## 📚 Specification (source of truth)

The complete engineering specification lives in **[`docs/SPEC.md`](docs/SPEC.md)**.
Nothing may be implemented that contradicts it. In particular: **Gecko is mandatory, Chromium/CEF/WebView2/Electron/Tauri are prohibited, and architecture claims must never be fabricated.**

## 🗺️ Repository map

```
PICXY-Browser/
├── upstream/            # Firefox source is FETCHED by the build system, never committed
├── picxy/               # All PICXY-specific code (clearly separated from upstream)
│   ├── branding/        # Icons, splash, product identity
│   ├── native-ui/       # WinUI 3 / C++/WinRT application layer (if proven feasible)
│   ├── native-bridge/   # Gecko <-> native UI integration boundary
│   ├── application/     # Process lifecycle, window management
│   ├── privacy/         # Telemetry removal, network policy enforcement
│   ├── security/        # Hardening layers (never replacing Gecko security)
│   ├── settings/        # Native settings surface
│   ├── installer/       # Windows installer / uninstaller
│   └── update/          # Signed update machinery
├── assets/              # icons / fonts (Inter) / wallpapers
├── docs/                # SPEC, ARCHITECTURE, PRIVACY, SECURITY, NETWORK-ENDPOINTS, BUILD, RELEASE…
├── tests/               # unit / integration / ui / privacy / security / performance
└── .github/workflows/   # Runner-executed feasibility, build, test and privacy-audit pipelines
```

## 🛣️ Build phases

| Phase | Goal | Status |
|---|---|---|
| **0** | Technical feasibility investigation + **running** proof of concept | 🟡 in progress |
| **1** | Source foundation — unmodified successful Windows build | ⬜ |
| **2** | Application architecture + integration boundary | ⬜ |
| **3** | User interface (design tokens, Inter, window, tabs, address bar) | ⬜ |
| **4** | Browser features (bookmarks → extensions) | ⬜ |
| **5** | Privacy & security (telemetry removal, network policy, audits) | ⬜ |
| **6** | Optimization (startup, memory, multiprocess) | ⬜ |
| **7** | Release (installer, signing, documentation) | ⬜ |

## 🔒 Privacy model

No telemetry · No analytics · No hidden background connections · No sponsored content.
Every external endpoint must be inventoried in [`docs/NETWORK-ENDPOINTS.md`](docs/NETWORK-ENDPOINTS.md) before it may exist.

## 📄 License

Project license: TBD — see [`docs/THIRD-PARTY-NOTICES.md`](docs/THIRD-PARTY-NOTICES.md).
Firefox/Gecko code remains under its upstream licenses (MPL-2.0 and others).
