# PICXY BROWSER
## Complete Firefox-Based Native Windows Browser Engineering Specification

> 📌 **Governing specification — source of truth for this repository.**
> Recorded 2026-12-17. Do not implement anything that contradicts this document. Changes require explicit approval.

You are acting as a senior browser-engineering team, Windows desktop development team, security engineering team, and product design team.

Your mission is to research, architect, develop, test, and deliver a complete independent Windows browser named **PICXY Browser**, powered exclusively by the Mozilla Firefox codebase and Gecko browser engine.

This is a serious browser-engineering project, not a UI prototype or a simple browser wrapper.

The final product must have its own branding, native Windows integration, custom interface, comprehensive browsing capabilities, strong privacy protections, and maintainable source code.

---

# PART 1 — CORE PRODUCT REQUIREMENTS

## 1. Product Identity

Product Name: PICXY Browser

Platform: Windows Desktop

Browser Foundation: Mozilla Firefox Source Code

Browser Engine: Gecko

JavaScript Engine: SpiderMonkey

Rendering Engine: Gecko / WebRender

Styling Engine: Stylo

Networking: Mozilla Necko

Security: Mozilla NSS and Gecko security infrastructure

Primary Development Language: C++ and Rust

Native UI Framework: WinUI 3 / Windows App SDK, subject to successful Gecko integration feasibility testing

UI Language: English by default

Application Typeface: Inter

Design Identity: Modern Native Minimal

Product Philosophy:

- Privacy without hidden tracking.
- Native Windows integration.
- Independent visual identity.
- Fast and reliable browsing.
- Minimalist but complete functionality.
- User-controlled network communication.
- Transparent security architecture.

## 2. Non-Negotiable Engine Requirements

The browser MUST use the actual Mozilla Firefox source code and Gecko engine.

Use the Firefox Desktop codebase as the source foundation.

Do not replace Gecko with another browser engine.

Strictly prohibited:

- Chromium.
- CEF.
- WebView2.
- Electron.
- Tauri.
- Qt WebEngine.
- Any Chromium-based embedded browser.
- Any external browser executable used as a substitute for engine integration.

Do not create a visual imitation of Firefox.

Do not simply launch Firefox in the background and place another interface around it.

PICXY Browser must be an independently branded browser product based on a maintainable Firefox fork.

### Gecko Components

Preserve and use the relevant Firefox technologies:

- Gecko rendering engine.
- SpiderMonkey JavaScript engine.
- Stylo CSS engine.
- WebRender compositor.
- Necko networking.
- NSS security infrastructure.
- XPCOM component architecture.
- IPDL-based inter-process communication.
- Firefox process isolation.
- Gecko storage and browser services.

Do not replace existing security-sensitive engine components with homemade implementations.

---

# PART 2 — CRITICAL ARCHITECTURE FEASIBILITY GATE

## 3. Native Windows UI and Gecko Integration

The most important architectural requirement is a genuinely native Windows interface.

The application interface must not be built using HTML, CSS, JavaScript, Electron, or WebView2.

The preferred UI architecture is:

- WinUI 3.
- Windows App SDK.
- C++/WinRT.
- XAML.
- Native Windows controls.
- Windows HWND integration.

However, Firefox Desktop normally uses Gecko to render both browser content and much of its own browser interface.

GeckoView is primarily an Android integration solution. Do not assume it is a supported Windows embedding SDK.

Before implementing the complete application, perform a technical investigation.

### Required Feasibility Tasks

1. Examine the current Firefox Desktop architecture.
2. Investigate current Gecko embedding capabilities on Windows.
3. Identify supported and maintainable integration interfaces.
4. Investigate the current browser process and compositor architecture.
5. Determine how a native WinUI 3 application could host Gecko-rendered web content.
6. Determine how navigation, input, rendering, browser events, and process management can be exposed safely.
7. Determine whether the approach can follow Firefox security updates without extensive fragile modifications.

### Mandatory Proof of Concept

Build a small working prototype that demonstrates:

- A native WinUI 3 application window.
- A real Gecko-based browser content area.
- Working URL navigation.
- Keyboard and mouse interaction.
- Proper resizing.
- Working process initialization and shutdown.
- No Chromium or WebView2 dependency.

Do not declare this integration successful until the prototype actually builds and runs.

### Strict Fallback Rule

If a supported and maintainable native WinUI-to-Gecko integration cannot be demonstrated:

- Do not fabricate APIs.
- Do not pretend GeckoView is a Windows SDK.
- Do not use obsolete embedding APIs as if they were supported.
- Do not silently replace Gecko with Chromium.
- Do not silently replace native UI with a WebView.
- Document the exact technical limitation.
- Present the available architecture alternatives.

The alternative of modifying Firefox Desktop's own frontend using its native Windows application infrastructure may be investigated, but it must be clearly identified as a Gecko-rendered browser interface rather than a fully WinUI-native interface.

Never misrepresent the architecture.

**The Gecko engine requirement and transparency about native UI compatibility are mandatory.**

---

# PART 3 — DEVELOPMENT ENVIRONMENT

## 4. Development Stack

Use the appropriate official development infrastructure for each project layer.

| Component | Technology |
|---|---|
| Browser Source | Firefox |
| Browser Engine | Gecko |
| Main Native Language | C++20+ |
| Systems Language | Rust |
| Windows UI | WinUI 3 |
| Windows Integration | Windows App SDK |
| UI Interoperability | C++/WinRT |
| JavaScript Engine | SpiderMonkey |
| Networking | Necko |
| Security | NSS |
| Storage | SQLite and Firefox storage systems |
| Source Management | Git |
| Firefox Build System | Mozilla mach / mozbuild |
| Windows Build Tools | MSVC and MozillaBuild |
| Testing | Mozilla testing infrastructure and Windows testing tools |

Do not replace Mozilla's build system with CMake.

Use Mozilla's official build infrastructure for the Firefox codebase.

CMake or MSBuild may be used for independent native components where technically appropriate.

### Development Requirements

- Work with a reproducible source revision.
- Track the official upstream Firefox repository.
- Prefer a maintained stable release branch for production.
- Maintain a documented patch series.
- Keep custom PICXY code separated from upstream engine code where possible.
- Record dependency versions.
- Avoid unnecessary modifications to the Gecko engine.
- Preserve upstream security fixes.
- Document every significant architectural modification.

Before development, inspect the actual hardware and software environment.

Verify:

- Available RAM.
- Available disk space.
- CPU architecture.
- Windows version.
- Build tools.
- Required dependencies.

Do not assume that a machine can build Firefox simply because it can build ordinary C++ applications.

---

# PART 4 — VISUAL DESIGN SYSTEM

## 5. Design Philosophy

Create a premium, modern, spacious monochromatic desktop interface.

The design direction should combine:

- Modern Windows 11 design.
- Minimalist professional desktop applications.
- Refined Fluent Design principles.
- Spacious editorial layouts.
- Subtle iOS-inspired surface hierarchy.
- Clear visual hierarchy.
- Calm and restrained visual effects.

PICXY Browser must not resemble a generic Firefox theme.

It needs its own recognizable product identity.

### Essential Design Principles

- Spacious rather than compressed.
- Minimal rather than empty.
- Functional rather than decorative.
- Consistent rather than visually repetitive.
- Comfortable rather than dense.
- Sophisticated without unnecessary complexity.

Do not place every feature inside a card.

Use empty space intentionally.

Avoid overcrowded toolbars, excessively small buttons, dense navigation panels, unnecessary dividers, and excessive borders.

## 6. Exact Color Palette

Use the following palette across the entire application.

| Purpose | Color |
|---|---|
| Main Background | `#080808` |
| Secondary Background | `#151515` |
| Cards and Panels | `#1B1B1B` |
| Inner Surfaces | `#202020` |
| Primary White | `#F4F4F0` |
| Secondary White | `#EDEDE8` |
| Soft White | `#E3E3DC` |

### Color Application

**Main Background — #080808**

Use for the main application canvas and large empty regions.

**Secondary Background — #151515**

Use for secondary navigation regions and toolbar surfaces.

**Cards and Panels — #1B1B1B**

Use for floating panels, dialogs, popovers, and grouped settings surfaces.

**Inner Surfaces — #202020**

Use for input fields, nested controls, selected components, and interactive surfaces.

**Primary White — #F4F4F0**

Use for primary text, important icons, and prominent labels.

**Secondary White — #EDEDE8**

Use for secondary text and supporting information.

**Soft White — #E3E3DC**

Use for restrained highlights and subtle selected states.

Do not introduce unnecessary colors, saturated accents, colorful gradients, or artificial gray layers.

Native Windows system warning and accessibility indicators may retain appropriate semantic treatment when required.

## 7. Typography

Use Inter throughout the application.

Typography hierarchy:

| Purpose | Font |
|---|---|
| Main Headings | Inter SemiBold |
| Section Headings | Inter Medium |
| Body Text | Inter Regular |
| Buttons | Inter Medium |
| Navigation Labels | Inter Medium |
| Small Descriptions | Inter Regular |
| Numeric Indicators | Inter Medium |

Package the required font files appropriately and comply with the Inter SIL Open Font License.

Avoid overly small typography.

Maintain consistent line height and visual rhythm.

## 8. Spacing System

Use an 8-point spacing system.

| Component | Recommended Spacing |
|---|---|
| Main Window Padding | 24–32px |
| Major Section Spacing | 32–40px |
| Panel Padding | 20–24px |
| Toolbar Spacing | 12–16px |
| Control Spacing | 8–12px |
| Sidebar Padding | 20px |
| Tab Horizontal Padding | 14–18px |
| Button Height | 38–44px |
| Input Height | 42–48px |
| Card Radius | 12–16px |
| Panel Radius | 16–20px |

### Layout Rules

- Never crowd controls.
- Maintain comfortable separation between major regions.
- Use alignment to establish structure.
- Preserve generous negative space.
- Avoid excessive nesting.
- Use subtle surface differentiation instead of heavy borders.
- Support 100%, 125%, 150%, and 200% Windows display scaling.
- Support resizing without layout breakage.
- Keep interactive targets accessible.

---

# PART 5 — MAIN BROWSER INTERFACE

## 9. Main Window Structure

Design the application around these regions:

1. Native Windows title bar.
2. Tab management area.
3. Navigation toolbar.
4. Address and search bar.
5. Optional sidebar.
6. Browser content area.
7. Download and notification surfaces.

The browser content area must receive the majority of available screen space.

Do not permanently consume unnecessary horizontal space.

The sidebar must be collapsible.

## 10. Native Window

Implement proper Windows window integration.

Support:

- Minimize.
- Maximize.
- Restore.
- Close.
- Window resizing.
- Snap layouts.
- Multi-monitor support.
- High-DPI rendering.
- Native keyboard behavior.
- Standard Windows focus management.

Do not create fake window controls.

Respect native Windows accessibility and window-management behavior.

## 11. Tab Management

Create a polished, full-featured browser tab system.

Required functionality:

- Multiple tabs.
- New tab.
- Close tab.
- Duplicate tab.
- Pin tab.
- Reorder tabs through dragging.
- Move tabs.
- Restore closed tabs.
- Restore previous sessions.
- Loading indicators.
- Favicon display.
- Tab titles.
- Tab context menus.
- Mute and unmute tabs.
- Close other tabs.
- Close tabs to the right.
- Reopen recently closed tabs.
- Keyboard tab navigation.
- Tab search.
- Tab grouping where supported.

Keyboard shortcuts:

- Ctrl + T: New tab.
- Ctrl + W: Close tab.
- Ctrl + Shift + T: Reopen closed tab.
- Ctrl + Tab: Next tab.
- Ctrl + Shift + Tab: Previous tab.
- Ctrl + L: Focus address bar.
- Ctrl + R: Reload.
- Ctrl + Shift + R: Hard reload where supported.
- Ctrl + 1–8: Select numbered tab.
- Ctrl + 9: Select last tab.

Provide clear active-tab indication.

Do not excessively compress the tab bar.

Support many tabs without causing the entire interface to become unreadable.

## 12. Navigation Toolbar

Include:

- Back.
- Forward.
- Reload.
- Stop.
- Home.
- Address and search field.
- Bookmark control.
- Privacy status.
- Downloads.
- Extensions.
- Sidebar toggle.
- Main menu.

Controls should be visually balanced.

Use consistent monochromatic icons.

Provide tooltips and accessible names.

## 13. Address Bar

Implement a complete address and search experience.

Required features:

- URL navigation.
- Search engine integration.
- Local history suggestions.
- Bookmark suggestions.
- Recently opened pages.
- URL completion.
- Search suggestions as an optional user-controlled feature.
- Paste and go.
- Copy URL.
- Clear field.
- Keyboard selection.
- Search engine switching.
- Search mode indicators.
- HTTPS security indication.
- Site permission indicators.

Suggestions must prioritize locally available information.

Never transmit typed search queries to an external suggestion service without explicit user activation and clear disclosure.

---

# PART 6 — HOME AND NEW TAB EXPERIENCE

## 14. Custom New Tab

Create a dedicated PICXY Browser new-tab experience.

Components:

- PICXY Browser identity.
- Central search field.
- Frequently visited websites.
- User-selected shortcuts.
- Bookmarks.
- Recently visited pages.
- Customizable background options.
- Privacy status.
- Optional bookmark toolbar.

Do not display:

- Advertisements.
- Sponsored content.
- News feeds.
- Automatic recommendation feeds.
- Behavioral recommendations.
- Promotional cards.

Keep the interface spacious and visually calm.

All information must be generated locally unless the user explicitly enables an external service.

## 15. Home Page Customization

Provide settings for:

- Default startup page.
- New-tab page.
- Homepage URL.
- Startup behavior.
- Restore previous session.
- Open specific pages on startup.

Allow users to reset the homepage to the PICXY default.

---

# PART 7 — ESSENTIAL BROWSER FUNCTIONALITY

## 16. Bookmarks

Implement a complete bookmark manager.

Features:

- Add bookmark.
- Edit bookmark.
- Delete bookmark.
- Bookmark folders.
- Nested folders.
- Reordering.
- Search.
- Bookmark toolbar.
- Import bookmarks.
- Export bookmarks.
- Duplicate detection where practical.

Prefer Firefox's existing Places architecture rather than building a disconnected duplicate system.

## 17. Browsing History

Features:

- Chronological history.
- Search history.
- Filter by date.
- Delete one entry.
- Delete selected entries.
- Clear all history.
- Configurable retention.
- Automatic cleanup.
- Private browsing exclusion.

All history must remain local by default.

## 18. Download Manager

Build a comprehensive download interface.

Features:

- Download list.
- Download progress.
- Download speed.
- File size.
- Remaining time when available.
- Pause and resume when supported.
- Cancel.
- Retry failed downloads.
- Open downloaded file.
- Open containing folder.
- Remove download record.
- Clear download history.
- Download filtering.
- File type indicators.
- Download failure explanations.

Use native Windows file dialogs.

Never automatically execute downloaded files.

Integrate safe download handling with Windows security mechanisms.

## 19. Password Manager

Provide secure password management using Firefox's maintained security infrastructure.

Features:

- Save passwords.
- Edit passwords.
- Delete passwords.
- Password search.
- Password generation.
- Auto-fill.
- Password visibility controls.
- Password export with explicit confirmation.
- Import support where available.
- Locking and authentication controls.

Use the maintained Mozilla credential and NSS mechanisms.

Investigate Windows DPAPI or Windows Hello integration as an additional security layer where appropriate.

Never invent custom cryptographic storage.

Never store passwords in plaintext.

## 20. Form Autofill

Provide:

- Address autofill.
- Contact information.
- Payment form autofill where supported.
- User-controlled saved data.
- Import and export.
- Field-level permissions.

Never transmit autofill information to PICXY servers.

## 21. PDF Viewer

Integrate Firefox's PDF viewing capabilities.

Support:

- PDF rendering.
- Zoom.
- Search.
- Page navigation.
- Printing.
- Download.
- Save.
- Text selection.
- Full-screen viewing.

Do not replace it with an external Chromium PDF viewer.

## 22. Reading Mode

Implement a clean reading experience where supported.

Features:

- Simplified article layout.
- Adjustable text size.
- Reading width.
- Dark presentation.
- Font adjustment.
- Reduced visual distractions.

## 23. Developer Tools

Preserve Gecko's actual developer tools.

Provide access to:

- Inspector.
- Console.
- Debugger.
- Network monitor.
- Performance tools.
- Storage inspection.
- Accessibility inspection.

Developer tools must remain separate from the normal browser interface unless opened.

---

# PART 8 — EXTENSIONS AND WEB COMPATIBILITY

## 24. Extension Support

Preserve compatibility with Firefox WebExtensions wherever technically supported.

Features:

- Extension installation.
- Extension management.
- Enable and disable extensions.
- Remove extensions.
- Extension permissions.
- Extension updates.
- Toolbar extension controls.
- Extension options.
- Private browsing extension permissions.

Do not disable extension signing or security verification to make unsupported extensions work.

Make all extension network connections transparent.

Do not install extensions automatically without user approval.

## 25. Web Compatibility

Preserve modern web platform compatibility through Gecko.

Support the features offered by the selected Firefox engine version, including:

- Modern HTML.
- CSS.
- JavaScript.
- WebAssembly.
- WebGL.
- WebGPU where supported.
- WebRTC.
- WebSockets.
- HTTP/2.
- HTTP/3.
- Service Workers.
- IndexedDB.
- WebAuthn.
- Passkeys.
- Media playback.
- Modern image formats.
- Hardware-accelerated rendering.

Do not claim support for unsupported APIs.

Maintain compatibility with commonly used websites.

Do not disable important browser security features to make individual websites work.

---

# PART 9 — PRIVACY-FIRST SYSTEM

## 26. Absolute Privacy Principles

Privacy must be a core architectural property.

PICXY Browser must never secretly collect or transmit user information.

Strictly prohibit:

- Telemetry.
- Analytics.
- Usage tracking.
- Behavioral profiling.
- Advertising identifiers.
- Hidden URL reporting.
- Browsing history uploads.
- Hidden search query uploads.
- Hidden crash reporting.
- Hidden cloud synchronization.
- Automatic account creation.
- Unnecessary device identification.
- Third-party tracking SDKs.

Do not collect user information for product growth or monetization.

Do not monetize browsing activity.

## 27. Remove Unnecessary Firefox Services

Audit the actual selected Firefox revision and all included services.

Investigate and disable or remove unnecessary:

- Glean telemetry.
- Firefox Telemetry.
- Usage measurement pings.
- Nimbus experiments.
- Normandy studies.
- Attribution reporting.
- Remote messaging.
- Sponsored recommendations.
- Promotional new-tab content.
- Pocket integration and feeds.
- Automatic content recommendations.
- Unnecessary background service requests.
- Automatic crash uploads.
- Unnecessary remote settings requests.
- Unnecessary Mozilla service connections.

Do not assume one disabled preference disables every data collection channel.

Verify the actual implementation in the source code.

Keep essential browser security functionality intact.

## 28. Network Transparency

Create a strict network communication policy.

Distinguish between:

1. Websites explicitly opened by the user.
2. Search engine requests explicitly initiated by the user.
3. Optional services enabled by the user.
4. Browser update traffic.
5. Security-related network traffic.
6. Unexpected background traffic.

No undisclosed background connection is permitted.

Create a complete external endpoint inventory.

For every endpoint document:

- Destination.
- Purpose.
- Initiating component.
- Trigger.
- Data transmitted.
- Whether it is enabled by default.
- Whether it can be disabled.
- Security relevance.

The browser must not contact PICXY servers to collect user activity.

## 29. Privacy Network Defaults

Default behavior:

- No analytics requests.
- No telemetry requests.
- No automatic search suggestions sent externally.
- No automatic cloud sync.
- No sponsored content requests.
- No advertisement requests.
- No hidden update reporting.
- No remote crash reports.
- No background browsing synchronization.
- No unnecessary Mozilla connections.

Updates should be manually initiated by default or explicitly configured by the user.

Optional automatic security update checks must never contain browsing data, usage identifiers, history, or search queries.

## 30. Tracking Protection

Preserve and configure appropriate Firefox protections.

Implement:

- Enhanced Tracking Protection.
- Total Cookie Protection.
- Third-party cookie restrictions.
- Cross-site tracking prevention.
- Fingerprinting protection.
- Cryptomining protection.
- Tracking redirect protection where supported.
- Secure cookie handling.
- Site permission isolation.

Provide clearly explained protection levels.

## 31. Private Browsing

Implement complete private browsing windows.

Private sessions must not persist ordinary browsing history or regular profile cookies after the session ends.

Provide:

- Private window.
- Private tabs.
- Private downloads handling.
- Private session isolation.
- Clear private-mode indicator.
- Configurable privacy behavior.

Do not falsely describe private browsing as complete anonymity.

## 32. DNS and Network Privacy

Provide:

- DNS-over-HTTPS.
- User-selectable DNS providers.
- Proxy settings.
- SOCKS support where supported.
- WebRTC privacy controls.
- Network permission indicators.
- Optional DNS configuration.
- Clear explanations of DNS limitations.

Do not hardcode a mandatory commercial DNS provider.

Do not send DNS requests through hidden third-party services.

## 33. Privacy Dashboard

Build a native privacy dashboard.

Display:

- Current protection status.
- Trackers blocked where measurable.
- Third-party cookies restricted.
- Permissions granted.
- Stored site data.
- Cookies.
- Local storage.
- Cache.
- Browsing history.

All counters must reflect actual engine events.

Do not create fabricated statistics.

Provide controls for clearing:

- History.
- Cookies.
- Cache.
- Site data.
- Saved sessions.
- Permissions.

---

# PART 10 — SECURITY

## 34. Browser Security

Preserve Gecko's security architecture.

Requirements:

- Content process isolation.
- Fission and site isolation.
- Sandbox.
- IPC security.
- TLS certificate verification.
- HTTPS support.
- HSTS.
- Secure cookie policies.
- Mixed-content protection.
- Safe handling of external protocols.
- Secure permission prompts.
- Secure extension installation.
- Secure downloads.

Do not disable sandboxing for convenience.

Do not bypass TLS certificate verification.

Do not add custom root certificates.

Do not weaken same-origin security.

Do not expose browser profile data to websites.

## 35. Website Permissions

Create a comprehensive permission manager.

Permissions:

- Camera.
- Microphone.
- Location.
- Notifications.
- Clipboard.
- Pop-ups.
- Automatic downloads.
- Autoplay.
- MIDI.
- USB.
- Bluetooth.
- File system access.
- Screen sharing.
- Device access where supported.

Provide:

- Allow.
- Deny.
- Ask every time.
- Temporary permissions where supported.
- Per-site permission management.
- Global permission management.
- Clear permission history.

Every sensitive permission must require clear user interaction.

## 36. Safe Updates

Create a secure update strategy.

Requirements:

- Verified update packages.
- Authenticode signing for Windows application binaries.
- Secure update metadata.
- Integrity checks.
- Version verification.
- Rollback protection.
- Clear update history.
- User-visible update controls.

Do not silently execute arbitrary update packages.

Do not transmit profile information during update checks.

Document the update infrastructure.

---

# PART 11 — WINDOWS NATIVE INTEGRATION

## 37. Windows Integration

Implement proper native Windows functionality.

Include:

- Default browser registration.
- HTTP and HTTPS associations.
- URL protocol handling.
- File association handling where appropriate.
- Native file dialogs.
- Native clipboard.
- Windows notifications.
- Windows taskbar integration.
- Multi-window support.
- Multi-monitor support.
- Native keyboard input.
- Native focus management.
- High-DPI support.
- Windows accessibility.
- Windows dark-mode integration where appropriate.

Use native Windows APIs.

Do not create a fake native desktop experience.

## 38. Installer and Uninstaller

Build a proper Windows installation system.

Support:

- Per-user installation where practical.
- Machine-wide installation where permitted.
- Uninstaller.
- Start Menu shortcuts.
- Desktop shortcut option.
- File association registration.
- Default-browser registration flow.
- Update handling.
- Repair installation where practical.
- Complete uninstall.

Do not leave unnecessary background services or scheduled tasks after uninstallation.

Do not modify Windows system settings without consent.

---

# PART 12 — ADVANCED BROWSER FEATURES

## 39. Multi-Profile Support

Provide separate browser profiles.

Each profile must maintain separate:

- History.
- Bookmarks.
- Cookies.
- Extensions.
- Permissions.
- Passwords.
- Settings.
- Sessions.

Allow profile creation, renaming, switching, and deletion.

Do not accidentally share sensitive information between profiles.

## 40. Session Management

Support:

- Restore previous session.
- Startup session configuration.
- Session saving.
- Crash recovery.
- Recently closed tabs.
- Window restoration.
- Automatic session recovery.

Use reliable session storage.

Do not persist private browsing sessions in ordinary profile restoration.

## 41. Search Engine Management

Support configurable search engines.

Features:

- Default engine.
- Add search engine.
- Remove search engine.
- Reorder search engines.
- Search aliases.
- Search shortcuts.
- Search from the address bar.

Do not secretly replace the user's selected search provider.

Do not transmit search queries to PICXY.

## 42. Data Import and Export

Provide import support for supported browsers and data formats.

Where technically possible support:

- Firefox.
- Chromium-based browsers.
- Edge.
- Chrome.
- Bookmarks HTML.
- Password import where safely supported.
- Browser settings.
- Download records.
- History where supported.

Provide export options.

Explain unsupported fields rather than silently dropping data.

---

# PART 13 — OPTIONAL FEATURES

## 43. Optional Services

Optional features must never become hidden dependencies.

Consider:

- Built-in translation.
- Spell checking.
- Offline dictionaries.
- Reader mode.
- Picture-in-Picture.
- Video controls.
- Media session integration.
- WebRTC.
- Accessibility enhancements.
- Password generation.
- Portable profile mode.
- Custom themes.

Use local processing when practical.

When external services are required, obtain explicit user consent and explain the network communication.

Do not introduce artificial AI features, online accounts, feeds, or cloud services merely to increase the feature count.

---

# PART 14 — PERFORMANCE AND STABILITY

## 44. Performance Requirements

Prioritize:

- Fast startup.
- Responsive UI.
- Stable navigation.
- Efficient memory usage.
- Low idle CPU usage.
- Efficient background tabs.
- Hardware acceleration.
- Efficient compositor integration.
- Fast tab switching.
- Stable downloads.
- Responsive settings.
- Fast session recovery.

Preserve Gecko's process architecture.

Do not merge security-critical processes to reduce memory usage.

Use appropriate background tab resource controls.

Do not aggressively discard user state.

## 45. Resource Monitoring

Provide an internal diagnostics page.

Display real metrics where available:

- Total browser memory.
- Main browser process usage.
- Content process usage.
- GPU process usage.
- Active tabs.
- Background tabs.
- CPU usage.
- Network activity.

Never fabricate process statistics.

Keep diagnostics local.

---

# PART 15 — SETTINGS AND USER EXPERIENCE

## 46. Complete Settings Structure

Organize settings into these sections:

### General
- Startup.
- Home.
- New tab.
- Default browser.
- Language.
- Profiles.

### Appearance
- Theme.
- Typography.
- Toolbar.
- Tab behavior.
- Sidebar.
- New-tab customization.

### Search
- Search engine.
- Search aliases.
- Suggestions.
- Address-bar behavior.

### Privacy and Security
- Tracking protection.
- Cookies.
- Fingerprinting.
- DNS-over-HTTPS.
- Permissions.
- Private browsing.
- Data clearing.
- Network policy.

### Downloads
- Download folder.
- Ask where to save.
- Download behavior.
- Download notifications.

### Passwords and Autofill
- Password manager.
- Saved credentials.
- Autofill.
- Password generation.

### Extensions
- Installed extensions.
- Permissions.
- Updates.

### Advanced
- Hardware acceleration.
- Process management.
- Developer tools.
- Experimental options where appropriate.

### About PICXY Browser
- Product version.
- Gecko engine version.
- Build information.
- Update status.
- Licenses.
- Privacy documentation.
- Security documentation.

Use clear descriptions and accessible controls.

Do not expose undocumented engine flags as normal settings.

---

# PART 16 — ACCESSIBILITY AND INTERNATIONALIZATION

## 47. Accessibility

Support:

- Keyboard-only navigation.
- Screen readers.
- UI automation.
- Accessible names.
- Accessible tooltips.
- High contrast where supported.
- Windows scaling.
- Reduced motion.
- Focus indicators.
- Appropriate keyboard shortcuts.

Never communicate state using color alone.

## 48. Internationalization

Build the interface to support future localization.

Requirements:

- Externalized interface strings.
- Unicode support.
- Right-to-left layouts.
- Correct bidirectional text.
- Localized date and number formatting.
- Language selection.
- Browser content locale support.

English is the default interface language.

Do not hardcode text throughout UI implementations.

---

# PART 17 — DATABASE AND USER DATA

## 49. Storage Architecture

Reuse Firefox's existing storage infrastructure wherever possible.

Avoid unnecessary parallel databases.

Maintain structured local storage for:

- User preferences.
- Bookmarks.
- History.
- Downloads.
- Sessions.
- Site permissions.
- Profiles.
- Extension metadata.

Implement proper database migrations.

Protect sensitive information.

Provide data backup and restore functionality.

## 50. User Data Management

Allow users to:

- Export profile information.
- Import profile information.
- Clear browsing information.
- Reset application settings.
- Delete browser profiles.
- Manage stored permissions.
- Manage cookies.
- Manage passwords.

Provide clear confirmation for destructive actions.

Do not upload user profile backups to PICXY servers.

---

# PART 18 — SOURCE CODE STRUCTURE

## 51. Repository Organization

Preserve the official Firefox source structure.

Do not copy the entire Firefox project into a new unrelated C++ application.

Maintain PICXY-specific changes as clearly identifiable modules and patches.

Suggested organization for custom additions:

PICXY-Browser/
- upstream/
  - firefox-source/
- picxy/
  - branding/
  - native-ui/
  - native-bridge/
  - application/
  - privacy/
  - security/
  - settings/
  - installer/
  - update/
- assets/
  - icons/
  - fonts/
  - wallpapers/
- docs/
  - ARCHITECTURE.md
  - INTEGRATION.md
  - PRIVACY.md
  - SECURITY.md
  - NETWORK-ENDPOINTS.md
  - BUILD.md
  - RELEASE.md
  - THIRD-PARTY-NOTICES.md
- tests/
  - unit/
  - integration/
  - ui/
  - privacy/
  - security/
  - performance/

Adapt the actual folder structure to the proven integration design.

Do not invent a project structure that conflicts with Mozilla's build system.

---

# PART 19 — TESTING

## 52. Functional Testing

Test every essential feature.

Test cases:

- Clean startup.
- Clean shutdown.
- Tab management.
- URL navigation.
- Search.
- Browser history.
- Bookmarks.
- Downloads.
- Extensions.
- Password management.
- Autofill.
- Private browsing.
- Multi-profile support.
- Session recovery.
- PDF viewing.
- Website permissions.
- Print functionality.
- Data import and export.
- Browser resizing.
- Multi-monitor behavior.
- High-DPI rendering.
- Accessibility.

## 53. Gecko Integration Testing

Test:

- Engine initialization.
- Navigation lifecycle.
- Input dispatch.
- Focus management.
- Composition and IME behavior.
- Rendering updates.
- Hardware acceleration.
- Process separation.
- Content process recovery.
- IPC failure handling.
- Network error handling.
- Engine shutdown.
- Browser crash recovery.

The application must never depend on an unstable internal API without documenting the maintenance implications.

## 54. Privacy Testing

Use Wireshark, Windows network inspection, and application-level request logging.

Perform tests in these conditions:

1. First launch.
2. Idle state.
3. Empty new tab.
4. Opening settings.
5. Private browsing.
6. Regular browsing.
7. Downloading files.
8. Browser shutdown.
9. Update checking.
10. Extension installation.

Identify all application-generated external communication.

Separate user-requested website traffic from browser background traffic.

Verify that telemetry, analytics, tracking, and undisclosed data transmissions do not occur.

Create automated regression tests for network communication.

Any new unexpected external connection must fail the privacy audit until reviewed.

## 55. Security Testing

Test:

- Sandbox operation.
- Site isolation.
- Certificate handling.
- HTTPS.
- Cross-origin boundaries.
- Extension permissions.
- Local file access.
- Download security.
- External protocol handling.
- Database permissions.
- Profile isolation.
- Update integrity.

Do not claim security certification without an actual independent review.

## 56. Performance Testing

Measure:

- Cold startup.
- Warm startup.
- Memory usage.
- CPU usage.
- Idle resource consumption.
- Tab switching.
- Page navigation.
- Rendering performance.
- Background tab behavior.
- Large download behavior.
- Session restoration.

Run comparable workloads against the selected upstream Firefox revision.

Do not invent performance improvements.

---

# PART 20 — BUILD AND RELEASE

## 57. Build Workflow

### Phase 0 — Technical Feasibility

Investigate Firefox architecture and native Gecko integration.

Produce an actual running proof of concept.

Document any limitations.

Do not skip this phase.

### Phase 1 — Source Foundation

- Obtain the official Firefox source.
- Select an appropriate stable source revision.
- Set up MozillaBuild.
- Bootstrap dependencies.
- Produce an unmodified successful Windows build.
- Verify the executable.
- Record the source revision.

### Phase 2 — Application Architecture

- Establish the PICXY fork.
- Define the integration boundary.
- Implement the native application layer where proven feasible.
- Establish browser process lifecycle.
- Establish secure engine communication.

### Phase 3 — User Interface

- Implement design tokens.
- Integrate Inter.
- Build the primary application window.
- Implement navigation.
- Implement tabs.
- Implement the address bar.
- Build the settings structure.
- Implement the new-tab experience.

### Phase 4 — Browser Features

- Bookmarks.
- History.
- Downloads.
- Passwords.
- Autofill.
- Profiles.
- Permissions.
- Extensions.
- Session management.

### Phase 5 — Privacy and Security

- Remove unnecessary data collection.
- Implement the network policy.
- Validate privacy behavior.
- Test sandbox operation.
- Audit external services.
- Review secure storage.

### Phase 6 — Optimization

- Profile startup.
- Inspect memory usage.
- Test multiprocess behavior.
- Optimize native UI responsiveness.
- Fix defects.

### Phase 7 — Release

Produce complete source code and a working Windows release package.

---

# PART 21 — DELIVERABLES

## 58. Mandatory Final Deliverables

The completed project must contain:

1. Complete PICXY Browser source code.
2. Firefox/Gecko integration source code.
3. Native interface source code if the required integration is proven.
4. Required application assets.
5. Inter font integration and license.
6. Build configuration.
7. Dependency documentation.
8. Working Debug build.
9. Working Release build.
10. Windows installer.
11. Uninstaller.
12. Browser icons.
13. Version information.
14. Privacy documentation.
15. Security documentation.
16. Network endpoint inventory.
17. Third-party license notices.
18. Automated tests.
19. Build instructions.
20. Release instructions.

Do not deliver only a design mockup or a collection of screenshots.

The application must actually work.

---

# PART 22 — STRICT IMPLEMENTATION RULES

## 59. Mandatory Rules

1. Firefox/Gecko must remain the actual browser engine.
2. Never substitute Chromium or CEF.
3. Never substitute WebView2.
4. Never use Electron or Tauri.
5. Never fake native integration.
6. Never claim unsupported Gecko APIs exist.
7. Never disable browser sandboxing.
8. Never disable certificate validation.
9. Never store passwords in plaintext.
10. Never secretly transmit user data.
11. Never add telemetry or analytics.
12. Never create fake privacy statistics.
13. Never add sponsored content.
14. Never include nonfunctional interface controls.
15. Never leave essential features as placeholders.
16. Never compromise accessibility.
17. Never remove upstream security fixes.
18. Never distribute Mozilla branding as if PICXY were an official Mozilla product.
19. Preserve all third-party license notices.
20. Verify every release through actual builds and tests.

If a feature cannot be implemented reliably, document the limitation rather than pretending it is complete.

---

# PART 23 — FINAL DESIGN EXPECTATIONS

## 60. The PICXY Browser Experience

The final product should feel like an independent, premium Windows browser.

It must have:

- A strong and recognizable identity.
- A beautiful black-and-off-white interface.
- Spacious and balanced layouts.
- Inter typography.
- Native Windows interaction.
- A proper tab system.
- A complete navigation experience.
- A comprehensive download manager.
- Full bookmark and history management.
- A complete settings experience.
- Strong tracking protection.
- Transparent network communication.
- Private browsing.
- Secure profile storage.
- Stable Gecko integration.
- Excellent website compatibility.

The product must not look like Firefox with a simple dark theme.

It must look like PICXY Browser.

## 61. Final Product Principles

**Privacy First**

No hidden telemetry, analytics, tracking, or unauthorized data collection.

**Gecko Powered**

Firefox must remain the real foundation of web rendering and browser functionality.

**Native Windows**

Use genuine Windows desktop technologies for application UI and operating-system integration wherever technically proven.

**Spacious Minimalism**

Use the defined monochromatic palette, Inter typography, generous spacing, and carefully controlled visual hierarchy.

**Reliability**

Prioritize stability, maintainability, security, and long-term upstream compatibility.

**Transparency**

Document technical limitations and every external network dependency.

## FINAL PROJECT DEFINITION

Product: PICXY Browser

Engine: Mozilla Gecko

Source Foundation: Firefox Desktop

Language: C++ / Rust

Preferred UI: WinUI 3 / C++/WinRT

Platform: Windows 10 and Windows 11, subject to verified upstream compatibility

Typography: Inter

Visual Identity: Modern Native Minimal

Color Identity: Black and Off-White

Privacy Model: No Hidden Data Collection

Core Objective:

Build an independent, privacy-first, fully featured Windows browser powered by Firefox technology, with a custom PICXY identity, native Windows integration, and a carefully engineered architecture.

**Do not prioritize the appearance of completion over actual engineering correctness.**

**A working, secure, maintainable browser is the only acceptable final result.**
